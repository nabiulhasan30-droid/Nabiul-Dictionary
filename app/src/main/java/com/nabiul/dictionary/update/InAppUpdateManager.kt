package com.nabiul.dictionary.update

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val versionName: String,
    val notes: String,
    val apkUrl: String,
    val apkSizeBytes: Long
)

class InAppUpdateManager(private val activity: AppCompatActivity) {

    companion object {
        private const val LATEST_RELEASE_API =
            "https://api.github.com/repos/nabiulhasan30-droid/Nabiul-Dictionary/releases/latest"
        private const val UPDATE_DIR = "updates"
        private const val UPDATE_APK_NAME = "NabiulDictionary-update.apk"
    }

    private var pendingInstallFile: File? = null
    private var isChecking = false

    fun checkForUpdate(silent: Boolean) {
        if (isChecking) return
        isChecking = true

        if (!silent) {
            Toast.makeText(activity, "আপডেট চেক করা হচ্ছে...", Toast.LENGTH_SHORT).show()
        }

        activity.lifecycleScope.launch {
            val release = fetchLatestRelease()
            isChecking = false

            if (release == null) {
                if (!silent) {
                    Toast.makeText(
                        activity,
                        "আপডেট তথ্য পাওয়া যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন।",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                return@launch
            }

            val currentVersion = getInstalledVersionName()
            if (compareVersions(release.versionName, currentVersion) > 0) {
                showUpdateDialog(release, currentVersion)
            } else if (!silent) {
                Toast.makeText(
                    activity,
                    "আপনি সর্বশেষ ভার্সন (v$currentVersion) ব্যবহার করছেন।",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun onResume() {
        val file = pendingInstallFile ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (activity.packageManager.canRequestPackageInstalls()) {
                pendingInstallFile = null
                launchApkInstaller(file)
            }
        }
    }

    private fun getInstalledVersionName(): String {
        return try {
            val pInfo = activity.packageManager.getPackageInfo(activity.packageName, 0)
            pInfo.versionName ?: "1.0.0"
        } catch (_: Exception) {
            "1.0.0"
        }
    }

    private suspend fun fetchLatestRelease(): ReleaseInfo? = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "NabiulDictionary-Android")
            }
            if (conn.responseCode != HttpURLConnection.HTTP_OK) return@withContext null

            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name", "").removePrefix("v").trim()
            if (tag.isEmpty()) return@withContext null

            val notes = json.optString("body", "").trim()
            val assets = json.optJSONArray("assets") ?: return@withContext null

            var apkUrl: String? = null
            var apkSize = 0L
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val name = asset.optString("name", "")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = asset.optString("browser_download_url", "")
                    apkSize = asset.optLong("size", 0L)
                    break
                }
            }

            if (apkUrl.isNullOrEmpty()) return@withContext null
            ReleaseInfo(tag, notes, apkUrl, apkSize)
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun compareVersions(remote: String, local: String): Int {
        val rParts = remote.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val lParts = local.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val maxLen = maxOf(rParts.size, lParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val l = lParts.getOrElse(i) { 0 }
            if (r != l) return r.compareTo(l)
        }
        return 0
    }

    private fun showUpdateDialog(release: ReleaseInfo, currentVersion: String) {
        val sizeMb = if (release.apkSizeBytes > 0) {
            String.format("%.1f MB", release.apkSizeBytes / (1024.0 * 1024.0))
        } else {
            ""
        }
        val msg = buildString {
            append("নতুন ভার্সন v${release.versionName} পাওয়া গেছে! (বর্তমান: v$currentVersion)")
            if (sizeMb.isNotEmpty()) append("\nফাইল সাইজ: $sizeMb")
            if (release.notes.isNotEmpty()) {
                append("\n\nপরিবর্তনসমূহ:\n${release.notes}")
            }
        }

        AlertDialog.Builder(activity)
            .setTitle("নতুন আপডেট উপলব্ধ")
            .setMessage(msg)
            .setPositiveButton("ডাউনলোড ও ইন্সটল") { _, _ ->
                startDownloadAndInstall(release)
            }
            .setNegativeButton("পরে", null)
            .show()
    }

    private fun startDownloadAndInstall(release: ReleaseInfo) {
        val density = activity.resources.displayMetrics.density
        val pad = (20 * density).toInt()

        val container = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        val tvStatus = TextView(activity).apply {
            text = "আপডেট ডাউনলোড হচ্ছে... ০%"
            textSize = 14.5f
            gravity = Gravity.START
        }
        val progressBar = ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = false
            max = 100
            progress = 0
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.topMargin = (12 * density).toInt()
            layoutParams = lp
        }
        container.addView(tvStatus)
        container.addView(progressBar)

        val progressDialog = AlertDialog.Builder(activity)
            .setTitle("অ্যাপ আপডেট হচ্ছে")
            .setView(container)
            .setCancelable(false)
            .create()
        progressDialog.show()

        activity.lifecycleScope.launch {
            val apkFile = downloadApkFile(release.apkUrl, release.apkSizeBytes) { percent, downloadedMb, totalMb ->
                withContext(Dispatchers.Main) {
                    if (percent >= 0) {
                        progressBar.isIndeterminate = false
                        progressBar.progress = percent
                        tvStatus.text = if (totalMb > 0.0) {
                            String.format("ডাউনলোড হচ্ছে: %d%% (%.1f / %.1f MB)", percent, downloadedMb, totalMb)
                        } else {
                            "ডাউনলোড হচ্ছে: $percent%"
                        }
                    } else {
                        progressBar.isIndeterminate = true
                        tvStatus.text = String.format("ডাউনলোড হচ্ছে: %.1f MB...", downloadedMb)
                    }
                }
            }

            progressDialog.dismiss()

            if (apkFile != null && apkFile.exists()) {
                installDownloadedApk(apkFile)
            } else {
                Toast.makeText(
                    activity,
                    "আপডেট ডাউনলোড ব্যর্থ হয়েছে। আবার চেষ্টা করুন।",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private suspend fun downloadApkFile(
        apkUrl: String,
        expectedSize: Long,
        onProgress: suspend (percent: Int, downloadedMb: Double, totalMb: Double) -> Unit
    ): File? = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val dir = File(activity.cacheDir, UPDATE_DIR).apply { mkdirs() }
            val targetFile = File(dir, UPDATE_APK_NAME)
            if (targetFile.exists()) targetFile.delete()

            conn = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15000
                readTimeout = 30000
                setRequestProperty("User-Agent", "NabiulDictionary-Android")
            }
            if (conn.responseCode !in 200..299) return@withContext null

            val totalBytes = if (conn.contentLengthLong > 0L) conn.contentLengthLong else expectedSize
            val totalMb = totalBytes / (1024.0 * 1024.0)

            BufferedInputStream(conn.inputStream, 32768).use { input ->
                FileOutputStream(targetFile).use { output ->
                    val buffer = ByteArray(32768)
                    var downloaded = 0L
                    var lastReportTime = 0L

                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read

                        val now = System.currentTimeMillis()
                        if (now - lastReportTime >= 150L) {
                            lastReportTime = now
                            val pct = if (totalBytes > 0L) ((downloaded * 100) / totalBytes).toInt() else -1
                            onProgress(pct, downloaded / (1024.0 * 1024.0), totalMb)
                        }
                    }
                    output.fd.sync()
                }
            }
            targetFile
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun installDownloadedApk(apkFile: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!activity.packageManager.canRequestPackageInstalls()) {
                pendingInstallFile = apkFile
                AlertDialog.Builder(activity)
                    .setTitle("ইন্সটল অনুমতি প্রয়োজন")
                    .setMessage("অ্যাপটি সরাসরি ইন্সটল করতে সেটিংস থেকে 'Install unknown apps' অনুমতি চালু করুন।")
                    .setPositiveButton("সেটিংস খুলুন") { _, _ ->
                        val intent = Intent(
                            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:${activity.packageName}")
                        )
                        activity.startActivity(intent)
                    }
                    .setNegativeButton("বাতিল", null)
                    .show()
                return
            }
        }
        launchApkInstaller(apkFile)
    }

    private fun launchApkInstaller(apkFile: File) {
        try {
            val uri = FileProvider.getUriForFile(
                activity,
                "${activity.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activity.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                activity,
                "ইন্সটলার চালু করা যায়নি: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
