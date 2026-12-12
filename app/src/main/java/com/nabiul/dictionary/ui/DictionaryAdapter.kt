package com.nabiul.dictionary.ui

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.nabiul.dictionary.R
import com.nabiul.dictionary.databinding.ItemDictionaryWordBinding
import com.nabiul.dictionary.model.DictionaryEntry
import com.nabiul.dictionary.model.DictionaryMode
import com.nabiul.dictionary.theme.DictionaryThemeConfig
import com.nabiul.dictionary.util.MeaningStyler

class DictionaryAdapter(
    private var entries: List<DictionaryEntry> = emptyList(),
    private var theme: DictionaryThemeConfig,
    private val onSpeakClick: (DictionaryEntry) -> Unit,
    private val onBookmarkClick: (DictionaryEntry, Int) -> Unit,
    private val onCopyClick: (DictionaryEntry) -> Unit
) : RecyclerView.Adapter<DictionaryAdapter.WordViewHolder>() {

    fun updateList(newList: List<DictionaryEntry>) {
        entries = newList
        notifyDataSetChanged()
    }

    fun updateTheme(newTheme: DictionaryThemeConfig) {
        theme = newTheme
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val binding = ItemDictionaryWordBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return WordViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        holder.bind(entries[position])
    }

    override fun getItemCount(): Int = entries.size

    inner class WordViewHolder(private val binding: ItemDictionaryWordBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(entry: DictionaryEntry) {
            val ctx = binding.root.context
            val density = ctx.resources.displayMetrics.density

            // Apply theme colors to card
            binding.root.setCardBackgroundColor(theme.cardBgColor)
            binding.root.strokeColor = theme.cardBorderColor

            binding.tvWord.text = entry.word
            binding.tvWord.setTextColor(theme.headwordColor)

            val (posTag, bodyText) = MeaningStyler.extractLeadingPosTag(entry.meaning)
            if (!posTag.isNullOrEmpty()) {
                binding.tvPosTag.text = posTag
                binding.tvPosTag.setTextColor(theme.posTextColor)
                binding.tvPosTag.background = GradientDrawable().apply {
                    setColor(theme.posBgColor)
                    cornerRadius = 8f * density
                }
                binding.tvPosTag.visibility = View.VISIBLE
            } else {
                binding.tvPosTag.visibility = View.GONE
            }

            // Apply theme-aware deep category colors to every part of the meaning
            binding.tvMeaning.text = MeaningStyler.styleMeaning(bodyText, entry.mode, theme)

            // Long entry expand/collapse
            val isLong = bodyText.length > 220 || bodyText.count { it == '\n' } >= 4
            if (isLong) {
                binding.tvToggleExpand.visibility = View.VISIBLE
                binding.tvToggleExpand.setTextColor(theme.primary)
                binding.tvMeaning.maxLines = if (entry.isExpanded) Int.MAX_VALUE else 5
                binding.tvToggleExpand.text = ctx.getString(
                    if (entry.isExpanded) R.string.expand_less else R.string.expand_more
                )
                binding.tvToggleExpand.setOnClickListener {
                    entry.isExpanded = !entry.isExpanded
                    val pos = bindingAdapterPosition
                    if (pos != RecyclerView.NO_POSITION) {
                        notifyItemChanged(pos)
                    }
                }
            } else {
                binding.tvToggleExpand.visibility = View.GONE
                binding.tvMeaning.maxLines = Int.MAX_VALUE
            }

            // Extra simple Bengali meanings (>3 meanings box)
            if (entry.extraBengaliMeanings.isNotEmpty()) {
                binding.layoutExtraBengali.visibility = View.VISIBLE
                binding.layoutExtraBengali.background = GradientDrawable().apply {
                    setColor(theme.extraBnBgColor)
                    cornerRadius = 12f * density
                    setStroke((1f * density).toInt(), theme.extraBnBorderColor)
                }
                binding.tvExtraBengaliLabel.setTextColor(theme.extraBnTextColor)
                binding.tvExtraBengali.setTextColor(theme.extraBnTextColor)
                binding.tvExtraBengali.text = entry.extraBengaliMeanings.joinToString("  •  ")
            } else {
                binding.layoutExtraBengali.visibility = View.GONE
            }

            binding.tvModeBadge.text = entry.mode.badgeText
            val modeColorRes = when (entry.mode) {
                DictionaryMode.EN_TO_BN -> R.color.badge_en
                DictionaryMode.BN_TO_EN -> R.color.badge_bn
                DictionaryMode.BN_TO_BN -> R.color.badge_bnbn
            }
            binding.tvModeBadge.backgroundTintList = ContextCompat.getColorStateList(ctx, modeColorRes)
            binding.viewAccentStrip.setBackgroundColor(ContextCompat.getColor(ctx, modeColorRes))

            binding.btnSpeak.setColorFilter(theme.primary)
            binding.btnCopy.setColorFilter(theme.textSecondary)
            updateBookmarkIcon(entry.isBookmarked)

            binding.btnSpeak.setOnClickListener {
                onSpeakClick(entry)
            }

            binding.btnBookmark.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onBookmarkClick(entry, pos)
                }
            }

            binding.btnCopy.setOnClickListener {
                onCopyClick(entry)
            }
        }

        fun updateBookmarkIcon(isBookmarked: Boolean) {
            val iconRes = if (isBookmarked) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark
            val tintColor = if (isBookmarked) theme.accent else theme.textSecondary
            binding.btnBookmark.setImageResource(iconRes)
            binding.btnBookmark.setColorFilter(tintColor)
        }
    }
}
