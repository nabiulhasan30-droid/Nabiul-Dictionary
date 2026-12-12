package com.nabiul.dictionary

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.nabiul.dictionary.databinding.ActivityMainBinding
import com.nabiul.dictionary.db.DictionaryDatabaseHelper
import com.nabiul.dictionary.model.DictionaryEntry
import com.nabiul.dictionary.model.DictionaryMode
import com.nabiul.dictionary.tts.TtsManager
import com.nabiul.dictionary.ui.DictionaryAdapter
import com.nabiul.dictionary.update.InAppUpdateManager
import com.nabiul.dictionary.util.MeaningStyler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var dbHelper: DictionaryDatabaseHelper
    private lateinit var ttsManager: TtsManager
    private lateinit var adapter: DictionaryAdapter
    private lateinit var updateManager: InAppUpdateManager

    private var currentMode = DictionaryMode.EN_TO_BN
    private var searchJob: Job? = null
    private var isViewingBookmarks = false
    private var currentWodEntry: DictionaryEntry? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DictionaryDatabaseHelper.getInstance(this)
        ttsManager = TtsManager(this)
        updateManager = InAppUpdateManager(this)

        setupRecyclerView()
        setupListeners()
        setupModeChips()
        setupQuickExploreChips()
        setupColorLegend()

        // Prepare database on startup and load Word of the Day
        lifecycleScope.launch {
            binding.layoutLoading.visibility = View.VISIBLE
            dbHelper.ensureDatabaseReady()
            binding.layoutLoading.visibility = View.GONE
            loadWordOfDay()
            updateManager.checkForUpdate(silent = true)
        }
    }

    private fun setupRecyclerView() {
        adapter = DictionaryAdapter(
            onSpeakClick = { entry ->
                val cleanWord = entry.word.substringBefore("(").trim()
                ttsManager.speak(cleanWord, entry.mode)
            },
            onBookmarkClick = { entry, pos ->
                lifecycleScope.launch {
                    val isAdded = dbHelper.toggleBookmark(entry)
                    adapter.notifyItemChanged(pos)
                    val msg = if (isAdded) getString(R.string.bookmark_added) else getString(R.string.bookmark_removed)
                    Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                    if (isViewingBookmarks && !isAdded) {
                        loadBookmarks()
                    }
                }
            },
            onCopyClick = { entry ->
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val extra = if (entry.extraBengaliMeanings.isNotEmpty()) {
                    "\nসহজ অর্থ: ${entry.extraBengaliMeanings.joinToString(", ")}"
                } else ""
                val text = "${entry.word}\n${entry.meaning}$extra"
                val clip = ClipData.newPlainText("Dictionary Meaning", text)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(this@MainActivity, R.string.copied, Toast.LENGTH_SHORT).show()
            }
        )

        binding.rvResults.layoutManager = LinearLayoutManager(this)
        binding.rvResults.adapter = adapter
    }

    private fun setupListeners() {
        binding.etSearch.addTextChangedListener { text ->
            val query = text?.toString()?.trim().orEmpty()
            binding.btnClearSearch.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE
            isViewingBookmarks = false

            updateAutoModeHint(query)

            searchJob?.cancel()
            if (query.isEmpty()) {
                adapter.updateList(emptyList())
                binding.rvResults.visibility = View.GONE
                binding.layoutEmptyState.visibility = View.VISIBLE
                binding.layoutStatusMessage.visibility = View.GONE
            } else {
                searchJob = lifecycleScope.launch {
                    delay(110) // Fast debounce
                    executeSearch(query)
                }
            }
        }

        binding.btnClearSearch.setOnClickListener {
            binding.etSearch.text?.clear()
        }

        binding.btnViewBookmarks.setOnClickListener {
            loadBookmarks()
        }

        binding.btnCheckUpdate.setOnClickListener {
            updateManager.checkForUpdate(silent = false)
        }

        binding.btnViewHistory.setOnClickListener {
            showHistoryDialog()
        }

        binding.btnRefreshWordOfDay.setOnClickListener {
            lifecycleScope.launch {
                loadWordOfDay()
            }
        }

        binding.btnWodSpeak.setOnClickListener {
            currentWodEntry?.let { entry ->
                ttsManager.speak(entry.word, entry.mode)
            }
        }

        binding.cardWordOfDay.setOnClickListener {
            currentWodEntry?.let { entry ->
                switchMode(entry.mode)
                binding.etSearch.setText(entry.word)
                binding.etSearch.setSelection(entry.word.length)
            }
        }
    }

    private fun setupModeChips() {
        binding.chipEnToBn.setOnClickListener { switchMode(DictionaryMode.EN_TO_BN) }
        binding.chipBnToEn.setOnClickListener { switchMode(DictionaryMode.BN_TO_EN) }
        binding.chipBnToBn.setOnClickListener { switchMode(DictionaryMode.BN_TO_BN) }
        binding.btnSwapLang.setOnClickListener {
            val next = if (currentMode == DictionaryMode.EN_TO_BN) {
                DictionaryMode.BN_TO_EN
            } else {
                DictionaryMode.EN_TO_BN
            }
            switchMode(next)
        }
        updateChipStyles()
    }

    private fun switchMode(mode: DictionaryMode) {
        if (currentMode == mode) return
        currentMode = mode
        updateChipStyles()

        val hint = when (mode) {
            DictionaryMode.EN_TO_BN -> "ইংরেজি শব্দ লিখুন (যেমন: book, hope)..."
            DictionaryMode.BN_TO_EN -> "বাংলা শব্দ লিখুন (যেমন: বই, আশা)..."
            DictionaryMode.BN_TO_BN -> "বাংলা শব্দ লিখুন (বাংলা একাডেমি অর্থ)..."
        }
        binding.etSearch.hint = hint

        val currentQuery = binding.etSearch.text?.toString()?.trim().orEmpty()
        updateAutoModeHint(currentQuery)
        if (currentQuery.isNotEmpty()) {
            performSearch(currentQuery)
        }
    }

    private fun updateChipStyles() {
        val unselectedText = ContextCompat.getColor(this, R.color.chip_text_unselected)

        fun applyStyle(
            button: com.google.android.material.button.MaterialButton,
            isSelected: Boolean,
            selectedColorRes: Int
        ) {
            if (isSelected) {
                button.setBackgroundColor(ContextCompat.getColor(this, selectedColorRes))
                button.setTextColor(Color.WHITE)
            } else {
                button.setBackgroundColor(Color.TRANSPARENT)
                button.setTextColor(unselectedText)
            }
        }

        applyStyle(binding.chipEnToBn, currentMode == DictionaryMode.EN_TO_BN, R.color.badge_en)
        applyStyle(binding.chipBnToEn, currentMode == DictionaryMode.BN_TO_EN, R.color.badge_bn)
        applyStyle(binding.chipBnToBn, currentMode == DictionaryMode.BN_TO_BN, R.color.badge_bnbn)
    }

    private fun updateAutoModeHint(query: String) {
        if (query.isEmpty()) {
            binding.tvAutoModeHint.visibility = View.GONE
            return
        }
        val hasBengali = query.any { it in '\u0980'..'\u09FF' }
        val autoMsg = when {
            hasBengali && currentMode == DictionaryMode.EN_TO_BN -> "স্মার্ট মোড: বাংলা শব্দ শনাক্ত হয়েছে (বাং → EN)"
            !hasBengali && currentMode != DictionaryMode.EN_TO_BN -> "স্মার্ট মোড: ইংরেজি শব্দ শনাক্ত হয়েছে (EN → বাং)"
            else -> null
        }
        if (autoMsg != null) {
            binding.tvAutoModeHint.text = autoMsg
            binding.tvAutoModeHint.visibility = View.VISIBLE
        } else {
            binding.tvAutoModeHint.visibility = View.GONE
        }
    }

    private fun setupQuickExploreChips() {
        val samples = listOf(
            "hope" to DictionaryMode.EN_TO_BN,
            "courage" to DictionaryMode.EN_TO_BN,
            "book" to DictionaryMode.EN_TO_BN,
            "আশা" to DictionaryMode.BN_TO_BN,
            "বই" to DictionaryMode.BN_TO_EN,
            "জল" to DictionaryMode.BN_TO_BN
        )
        val density = resources.displayMetrics.density
        val padH = (14 * density).toInt()
        val padV = (7 * density).toInt()
        val marginEnd = (8 * density).toInt()

        binding.layoutQuickChips.removeAllViews()
        for ((word, mode) in samples) {
            val tv = TextView(this).apply {
                text = word
                textSize = 13.5f
                setTypeface(null, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(context, R.color.primary))
                setBackgroundResource(R.drawable.bg_quick_chip)
                setPadding(padH, padV, padH, padV)
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.marginEnd = marginEnd
                layoutParams = lp
                setOnClickListener {
                    switchMode(mode)
                    binding.etSearch.setText(word)
                    binding.etSearch.setSelection(word.length)
                }
            }
            binding.layoutQuickChips.addView(tv)
        }
    }

    private fun setupColorLegend() {
        val items = listOf(
            "● মূল শব্দ" to R.color.cat_headword,
            "● ব্যাকরণ / পদ" to R.color.cat_pos_text,
            "● বাংলা অর্থ" to R.color.cat_bn_meaning,
            "● আরও সহজ অর্থ" to R.color.cat_bn_extra_text,
            "● উদাহরণ" to R.color.cat_example,
            "● ব্যুৎপত্তি" to R.color.cat_etymology
        )
        val ssb = SpannableStringBuilder()
        items.forEachIndexed { idx, (label, colorRes) ->
            val start = ssb.length
            ssb.append(label)
            val end = ssb.length
            ssb.setSpan(
                ForegroundColorSpan(ContextCompat.getColor(this, colorRes)),
                start,
                end,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            ssb.setSpan(StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            if (idx < items.lastIndex) {
                ssb.append("   ")
            }
        }
        binding.tvColorLegend.text = ssb
    }

    private suspend fun loadWordOfDay() {
        val entry = dbHelper.getRandomRichWord() ?: return
        currentWodEntry = entry
        binding.cardWordOfDay.visibility = View.VISIBLE
        binding.tvWodWord.text = entry.word

        val (posTag, body) = MeaningStyler.extractLeadingPosTag(entry.meaning)
        if (!posTag.isNullOrEmpty()) {
            binding.tvWodPos.text = posTag
            binding.tvWodPos.visibility = View.VISIBLE
        } else {
            binding.tvWodPos.visibility = View.GONE
        }

        binding.tvWodMeaning.text = MeaningStyler.styleMeaning(this, body, entry.mode)

        if (entry.extraBengaliMeanings.isNotEmpty()) {
            binding.layoutWodExtra.visibility = View.VISIBLE
            binding.tvWodExtra.text = entry.extraBengaliMeanings.joinToString("  •  ")
        } else {
            binding.layoutWodExtra.visibility = View.GONE
        }
    }

    private fun performSearch(query: String) {
        searchJob?.cancel()
        searchJob = lifecycleScope.launch {
            executeSearch(query)
        }
    }

    private suspend fun executeSearch(query: String) {
        val results = dbHelper.searchWords(query, currentMode)
        if (results.isNotEmpty()) {
            dbHelper.addSearchHistory(query, currentMode)
            adapter.updateList(results)
            binding.rvResults.visibility = View.VISIBLE
            binding.layoutEmptyState.visibility = View.GONE
        } else {
            adapter.updateList(emptyList())
            binding.rvResults.visibility = View.GONE
            binding.layoutEmptyState.visibility = View.VISIBLE
            binding.layoutStatusMessage.visibility = View.VISIBLE
            binding.tvEmptyTitle.text = getString(R.string.no_results)
            binding.tvEmptySubtitle.text = "'$query' এর জন্য কোনো অর্থ খুঁজে পাওয়া যায়নি।"
        }
    }

    private fun loadBookmarks() {
        lifecycleScope.launch {
            isViewingBookmarks = true
            val bookmarks = dbHelper.getAllBookmarks()
            if (bookmarks.isNotEmpty()) {
                adapter.updateList(bookmarks)
                binding.rvResults.visibility = View.VISIBLE
                binding.layoutEmptyState.visibility = View.GONE
                Toast.makeText(this@MainActivity, "সংরক্ষিত ${bookmarks.size} টি শব্দ লোড হয়েছে", Toast.LENGTH_SHORT).show()
            } else {
                adapter.updateList(emptyList())
                binding.rvResults.visibility = View.GONE
                binding.layoutEmptyState.visibility = View.VISIBLE
                binding.layoutStatusMessage.visibility = View.VISIBLE
                binding.tvEmptyTitle.text = "কোনো বুকমার্ক নেই"
                binding.tvEmptySubtitle.text = "শব্দের পাশে বুকমার্ক আইকনে চাপ দিয়ে শব্দ সংরক্ষণ করুন।"
            }
        }
    }

    private fun showHistoryDialog() {
        lifecycleScope.launch {
            val history = dbHelper.getSearchHistory()
            if (history.isEmpty()) {
                Toast.makeText(this@MainActivity, "কোনো সাম্প্রতিক অনুসন্ধানের ইতিহাস নেই", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val items = history.map { "${it.word}  (${it.mode.badgeText})" }.toTypedArray()
            AlertDialog.Builder(this@MainActivity)
                .setTitle(R.string.history_title)
                .setItems(items) { _, which ->
                    val selected = history[which]
                    currentMode = selected.mode
                    updateChipStyles()
                    binding.etSearch.setText(selected.word)
                }
                .setNegativeButton("বন্ধ করুন", null)
                .setPositiveButton(R.string.clear_history) { _, _ ->
                    lifecycleScope.launch {
                        dbHelper.clearHistory()
                        Toast.makeText(this@MainActivity, "ইতিহাস মুছে ফেলা হয়েছে", Toast.LENGTH_SHORT).show()
                    }
                }
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        updateManager.onResume()
    }

    override fun onDestroy() {
        super.onDestroy()
        ttsManager.shutdown()
    }
}
