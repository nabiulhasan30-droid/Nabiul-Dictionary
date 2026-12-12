package com.nabiul.dictionary.util

import android.content.Context
import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import androidx.core.content.ContextCompat
import com.nabiul.dictionary.R
import com.nabiul.dictionary.model.DictionaryMode

object MeaningStyler {

    private val LEADING_POS_REGEX = Regex("^\\(([A-Za-z./\\s&]+)\\)\\s*(.+)$", RegexOption.DOT_MATCHES_ALL)
    private val BRACKET_REGEX = Regex("\\[([^\\]]+)\\]")
    private val PAREN_REGEX = Regex("\\(([^)]+)\\)")
    private val BULLET_NUM_REGEX = Regex("(?m)(^|\\s)(•|[০-৯]+\\.|[0-9]+\\.|[0-9]+\\b(?=\\s))")
    private val BN_POS_REGEX = Regex("(?<![\\u0980-\\u09FF])(বি\\.|বিণ\\.|ক্রি\\.|অব্য\\.|সর্ব\\.|ক্রি-বিণ\\.|সং\\.|আ\\.|ফা\\.|ইং\\.)")
    private val COMPOUND_HEAD_REGEX = Regex("(?m)^([^\\n–—:\\[\\(]{2,32}?)(?=\\s*[–—])")
    private val ETYMOLOGY_PREFIXES = listOf("সং.", "আ.", "ফা.", "ইং.", "দেশি", "তু.", "পোর্তু.", "বাং.", "প্রা.", "হিন্দি", "উর্দু")

    fun extractLeadingPosTag(rawMeaning: String): Pair<String?, String> {
        val trimmed = rawMeaning.trim()
        val match = LEADING_POS_REGEX.matchEntire(trimmed)
        return if (match != null) {
            val tag = match.groupValues[1].trim()
            val rest = match.groupValues[2].trim()
            tag to rest
        } else {
            null to trimmed
        }
    }

    fun extractSimpleBengaliMeanings(rawText: String, maxCount: Int = 8): List<String> {
        // Focus on the first summary block before "—" if Bangla Academy style
        val primarySection = rawText.substringBefore("\n—\n").substringBefore("\n—")
        var cleaned = primarySection
            .replace(LEADING_POS_REGEX, "$2")
            .replace(BRACKET_REGEX, " ")
            .replace(PAREN_REGEX, " ")
            .replace("•", ",")

        // Remove numbered markers like ১. ২. 1. 2.
        cleaned = cleaned.replace(Regex("[০-৯0-9]+\\."), ",")

        val parts = cleaned.split(Regex("[,;।|\\n]+"))
        val result = mutableListOf<String>()
        val seen = mutableSetOf<String>()

        for (part in parts) {
            val item = part.trim().trim('—', '-', '–', ':', '.', ' ')
            if (item.isEmpty() || item.length > 34) continue
            // Must contain Bengali characters and not be a grammar label
            if (!item.any { it in '\u0980'..'\u09FF' }) continue
            if (item.endsWith("বি.") || item.endsWith("বিণ.") || item.endsWith("ক্রি.")) continue
            if (seen.add(item)) {
                result.add(item)
                if (result.size >= maxCount) break
            }
        }
        return result
    }

    fun styleMeaning(context: Context, bodyText: String, mode: DictionaryMode): CharSequence {
        if (bodyText.isBlank()) return ""

        val ssb = SpannableStringBuilder(bodyText)
        val len = ssb.length

        val baseColor = ContextCompat.getColor(
            context,
            if (mode == DictionaryMode.BN_TO_EN) R.color.cat_en_meaning else R.color.cat_bn_meaning
        )
        val phoneticColor = ContextCompat.getColor(context, R.color.cat_phonetic)
        val etymologyColor = ContextCompat.getColor(context, R.color.cat_etymology)
        val exampleColor = ContextCompat.getColor(context, R.color.cat_example)
        val posColor = ContextCompat.getColor(context, R.color.cat_pos_text)
        val bulletColor = ContextCompat.getColor(context, R.color.cat_number_bullet)
        val compoundColor = ContextCompat.getColor(context, R.color.cat_compound_word)
        val detailBodyColor = ContextCompat.getColor(context, R.color.cat_detail_body)

        // 1. Base color: Deep Forest Emerald (BN) or Deep Crimson-Burgundy (EN)
        ssb.setSpan(ForegroundColorSpan(baseColor), 0, len, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        // For BN_TO_BN with detailed Bangla Academy section after "—", color the detailed body in Deep Slate Ink
        val dividerIdx = bodyText.indexOf("\n—")
        if (mode == DictionaryMode.BN_TO_BN && dividerIdx > 0) {
            ssb.setSpan(StyleSpan(Typeface.BOLD), 0, dividerIdx, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            ssb.setSpan(ForegroundColorSpan(detailBodyColor), dividerIdx, len, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        } else if (mode != DictionaryMode.BN_TO_BN) {
            ssb.setSpan(StyleSpan(Typeface.BOLD), 0, len, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        // 2. Compound / derivative headwords before "–" or "—"
        if (mode == DictionaryMode.BN_TO_BN) {
            for (m in COMPOUND_HEAD_REGEX.findAll(bodyText)) {
                val start = m.range.first
                val end = m.range.last + 1
                if (start >= 0 && end <= len && start < end) {
                    ssb.setSpan(ForegroundColorSpan(compoundColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    ssb.setSpan(StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
            }
        }

        // 3. Numbered senses & bullets
        for (m in BULLET_NUM_REGEX.findAll(bodyText)) {
            val start = m.groups[2]?.range?.first ?: continue
            val end = (m.groups[2]?.range?.last ?: continue) + 1
            if (start in 0 until end && end <= len) {
                ssb.setSpan(ForegroundColorSpan(bulletColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                ssb.setSpan(StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }

        // 4. Bengali POS tags (বি., বিণ., ক্রি., অব্য., সর্ব.)
        for (m in BN_POS_REGEX.findAll(bodyText)) {
            val start = m.range.first
            val end = m.range.last + 1
            if (start in 0 until end && end <= len) {
                ssb.setSpan(ForegroundColorSpan(posColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                ssb.setSpan(StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }

        // 5. Parenthetical examples / usage notes (...)
        for (m in PAREN_REGEX.findAll(bodyText)) {
            val start = m.range.first
            val end = m.range.last + 1
            if (start in 0 until end && end <= len) {
                ssb.setSpan(ForegroundColorSpan(exampleColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                ssb.setSpan(StyleSpan(Typeface.ITALIC), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }

        // 6. Bracketed Phonetics vs Etymology [...]
        for (m in BRACKET_REGEX.findAll(bodyText)) {
            val start = m.range.first
            val end = m.range.last + 1
            val inner = m.groupValues[1].trim()
            if (start in 0 until end && end <= len) {
                val isEtymology = ETYMOLOGY_PREFIXES.any { inner.startsWith(it) } || inner.contains("√")
                if (isEtymology) {
                    ssb.setSpan(ForegroundColorSpan(etymologyColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    ssb.setSpan(RelativeSizeSpan(0.88f), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                } else {
                    ssb.setSpan(ForegroundColorSpan(phoneticColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    ssb.setSpan(StyleSpan(Typeface.ITALIC), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
            }
        }

        return ssb
    }
}
