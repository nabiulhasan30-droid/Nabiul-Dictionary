package com.nabiul.dictionary.theme

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.nabiul.dictionary.R

object ThemeSelectorDialog {

    fun show(
        context: Context,
        currentTheme: DictionaryThemeConfig,
        onThemeSelected: (DictionaryThemeConfig) -> Unit
    ) {
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val density = context.resources.displayMetrics.density
        val dp = { v: Int -> (v * density).toInt() }

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = GradientDrawable().apply {
                setColor(if (currentTheme.isDark) Color.parseColor("#0D1528") else Color.parseColor("#FFFFFF"))
                cornerRadius = 24f * density
                setStroke(dp(1), currentTheme.cardBorderColor)
            }
        }

        // Header Row
        val headerRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val paletteIcon = ImageView(context).apply {
            setImageResource(R.drawable.ic_palette)
            setColorFilter(currentTheme.primary)
            layoutParams = LinearLayout.LayoutParams(dp(26), dp(26)).apply {
                marginEnd = dp(10)
            }
        }

        val tvTitle = TextView(context).apply {
            text = "Select from 10 Premium Themes"
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            setTextColor(currentTheme.textPrimary)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val btnClose = TextView(context).apply {
            text = "✕"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(currentTheme.textSecondary)
            setPadding(dp(8), dp(4), dp(8), dp(4))
            setOnClickListener { dialog.dismiss() }
        }

        headerRow.addView(paletteIcon)
        headerRow.addView(tvTitle)
        headerRow.addView(btnClose)
        root.addView(headerRow)

        val tvSub = TextView(context).apply {
            text = "যেকোনো থিমে ট্যাপ করুন — পুরো অ্যাপের ব্যাকগ্রাউন্ড, কার্ড ও রঙ সাথে সাথে পরিবর্তন হবে।"
            textSize = 12f
            setTextColor(currentTheme.textSecondary)
            setPadding(0, dp(6), 0, dp(14))
        }
        root.addView(tvSub)

        // Scrollable Theme Cards List
        val scroll = ScrollView(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(460)
            )
            isVerticalScrollBarEnabled = false
        }

        val listContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }

        for (theme in DictionaryThemeManager.themes) {
            val isSelected = theme.id == currentTheme.id
            val itemCard = buildThemeItemCard(context, theme, isSelected, dp, density) {
                DictionaryThemeManager.saveThemeId(context, theme.id)
                onThemeSelected(theme)
                dialog.dismiss()
            }
            listContainer.addView(itemCard)
        }

        scroll.addView(listContainer)
        root.addView(scroll)

        dialog.setContentView(root)
        dialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            val width = (context.resources.displayMetrics.widthPixels * 0.92).toInt()
            setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        dialog.show()
    }

    private fun buildThemeItemCard(
        context: Context,
        theme: DictionaryThemeConfig,
        isSelected: Boolean,
        dp: (Int) -> Int,
        density: Float,
        onClick: () -> Unit
    ): LinearLayout {
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(12)
            }
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, theme.bgColors).apply {
                cornerRadius = 18f * density
                setStroke(
                    if (isSelected) dp(2) else dp(1),
                    if (isSelected) theme.primary else theme.cardBorderColor
                )
            }
            setOnClickListener { onClick() }
        }

        // Top row: swatches + name + check
        val topRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val swatchesRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        for (color in theme.previewColors) {
            val dot = View(context).apply {
                layoutParams = LinearLayout.LayoutParams(dp(13), dp(13)).apply {
                    marginEnd = dp(4)
                }
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(color)
                    setStroke(dp(1), Color.parseColor("#4DFFFFFF"))
                }
            }
            swatchesRow.addView(dot)
        }
        topRow.addView(swatchesRow)

        val tvName = TextView(context).apply {
            text = theme.name
            textSize = 14.5f
            setTypeface(null, Typeface.BOLD)
            setTextColor(theme.textPrimary)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(6)
            }
        }
        topRow.addView(tvName)

        if (isSelected) {
            val tvCheck = TextView(context).apply {
                text = "✓"
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setTextColor(if (theme.isDark) Color.parseColor("#0F172A") else Color.WHITE)
                layoutParams = LinearLayout.LayoutParams(dp(24), dp(24))
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(theme.primary)
                }
            }
            topRow.addView(tvCheck)
        }

        card.addView(topRow)

        val tvSubtitle = TextView(context).apply {
            text = theme.subtitle
            textSize = 11.5f
            setTextColor(theme.textSecondary)
            setPadding(0, dp(3), 0, dp(8))
        }
        card.addView(tvSubtitle)

        // Mini Live Dictionary Card Preview
        val miniCard = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(7), dp(10), dp(7))
            background = GradientDrawable().apply {
                setColor(theme.cardBgColor)
                cornerRadius = 12f * density
                setStroke(dp(1), theme.cardBorderColor)
            }
        }

        val miniTop = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val miniWord = TextView(context).apply {
            text = "hope"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(theme.headwordColor)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val miniBadge = TextView(context).apply {
            text = "EN → বাং"
            textSize = 10f
            setTypeface(null, Typeface.BOLD)
            setTextColor(if (theme.isDark) Color.parseColor("#0F172A") else Color.WHITE)
            setPadding(dp(7), dp(2), dp(7), dp(2))
            background = GradientDrawable().apply {
                setColor(theme.primary)
                cornerRadius = 8f * density
            }
        }
        miniTop.addView(miniWord)
        miniTop.addView(miniBadge)
        miniCard.addView(miniTop)

        val miniMeaning = TextView(context).apply {
            text = "আশা, প্রত্যাশা, ভরসা, বিশ্বাস"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(theme.bnMeaningColor)
            setPadding(0, dp(2), 0, 0)
        }
        miniCard.addView(miniMeaning)

        card.addView(miniCard)
        return card
    }
}
