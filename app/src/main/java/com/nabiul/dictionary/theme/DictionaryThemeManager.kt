package com.nabiul.dictionary.theme

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable

data class DictionaryThemeConfig(
    val id: Int,
    val name: String,
    val subtitle: String,
    val isDark: Boolean,
    val primary: Int,
    val secondary: Int,
    val accent: Int,
    val statusBarColor: Int,
    val bgColors: IntArray,
    val headerColors: IntArray,
    val cardBgColor: Int,
    val cardBorderColor: Int,
    val textPrimary: Int,
    val textSecondary: Int,
    val previewColors: IntArray,
    // Category-specific colors adapted per theme
    val headwordColor: Int,
    val posTextColor: Int,
    val posBgColor: Int,
    val phoneticColor: Int,
    val bnMeaningColor: Int,
    val enMeaningColor: Int,
    val extraBnTextColor: Int,
    val extraBnBgColor: Int,
    val extraBnBorderColor: Int,
    val exampleColor: Int,
    val etymologyColor: Int,
    val compoundWordColor: Int,
    val numberBulletColor: Int,
    val detailBodyColor: Int
)

object DictionaryThemeManager {
    private const val PREFS_NAME = "afra_dictionary_theme_prefs"
    private const val KEY_THEME_ID = "selected_theme_id"

    val themes: List<DictionaryThemeConfig> = listOf(
        // 1. Cyber Midnight
        DictionaryThemeConfig(
            id = 0,
            name = "Cyber Midnight",
            subtitle = "Deep space cyan, emerald & neon pink",
            isDark = true,
            primary = Color.parseColor("#00F0FF"),
            secondary = Color.parseColor("#818CF8"),
            accent = Color.parseColor("#FF007A"),
            statusBarColor = Color.parseColor("#040714"),
            bgColors = intArrayOf(
                Color.parseColor("#040714"),
                Color.parseColor("#0B132B"),
                Color.parseColor("#02040A")
            ),
            headerColors = intArrayOf(
                Color.parseColor("#09142C"),
                Color.parseColor("#0F2347"),
                Color.parseColor("#0B1836")
            ),
            cardBgColor = Color.parseColor("#E00F1A36"),
            cardBorderColor = Color.parseColor("#6600F0FF"),
            textPrimary = Color.parseColor("#F8FAFC"),
            textSecondary = Color.parseColor("#94A3B8"),
            previewColors = intArrayOf(
                Color.parseColor("#040714"),
                Color.parseColor("#00F0FF"),
                Color.parseColor("#22C55E")
            ),
            headwordColor = Color.parseColor("#F8FAFC"),
            posTextColor = Color.parseColor("#C4B5FD"),
            posBgColor = Color.parseColor("#2E1065"),
            phoneticColor = Color.parseColor("#2DD4BF"),
            bnMeaningColor = Color.parseColor("#34D399"),
            enMeaningColor = Color.parseColor("#FB7185"),
            extraBnTextColor = Color.parseColor("#7DD3FC"),
            extraBnBgColor = Color.parseColor("#13264A"),
            extraBnBorderColor = Color.parseColor("#38BDF8"),
            exampleColor = Color.parseColor("#FBBF24"),
            etymologyColor = Color.parseColor("#A78BFA"),
            compoundWordColor = Color.parseColor("#93C5FD"),
            numberBulletColor = Color.parseColor("#00F0FF"),
            detailBodyColor = Color.parseColor("#E2E8F0")
        ),

        // 2. Royal Aurora
        DictionaryThemeConfig(
            id = 1,
            name = "Royal Aurora",
            subtitle = "Northern lights emerald, amber & coral",
            isDark = true,
            primary = Color.parseColor("#10B981"),
            secondary = Color.parseColor("#06B6D4"),
            accent = Color.parseColor("#FBBF24"),
            statusBarColor = Color.parseColor("#021614"),
            bgColors = intArrayOf(
                Color.parseColor("#021614"),
                Color.parseColor("#042B25"),
                Color.parseColor("#010E0C")
            ),
            headerColors = intArrayOf(
                Color.parseColor("#03221D"),
                Color.parseColor("#064037"),
                Color.parseColor("#042B25")
            ),
            cardBgColor = Color.parseColor("#E009332C"),
            cardBorderColor = Color.parseColor("#6610B981"),
            textPrimary = Color.parseColor("#ECFDF5"),
            textSecondary = Color.parseColor("#6EE7B7"),
            previewColors = intArrayOf(
                Color.parseColor("#021614"),
                Color.parseColor("#10B981"),
                Color.parseColor("#FBBF24")
            ),
            headwordColor = Color.parseColor("#ECFDF5"),
            posTextColor = Color.parseColor("#FDE68A"),
            posBgColor = Color.parseColor("#064E3B"),
            phoneticColor = Color.parseColor("#22D3EE"),
            bnMeaningColor = Color.parseColor("#6EE7B7"),
            enMeaningColor = Color.parseColor("#FDA4AF"),
            extraBnTextColor = Color.parseColor("#7DD3FC"),
            extraBnBgColor = Color.parseColor("#08333A"),
            extraBnBorderColor = Color.parseColor("#06B6D4"),
            exampleColor = Color.parseColor("#FBBF24"),
            etymologyColor = Color.parseColor("#C4B5FD"),
            compoundWordColor = Color.parseColor("#5EEAD4"),
            numberBulletColor = Color.parseColor("#10B981"),
            detailBodyColor = Color.parseColor("#D1FAE5")
        ),

        // 3. Cosmic Nebula
        DictionaryThemeConfig(
            id = 2,
            name = "Cosmic Nebula",
            subtitle = "Galaxy violet, sky & mint",
            isDark = true,
            primary = Color.parseColor("#C084FC"),
            secondary = Color.parseColor("#F472B6"),
            accent = Color.parseColor("#38BDF8"),
            statusBarColor = Color.parseColor("#130422"),
            bgColors = intArrayOf(
                Color.parseColor("#130422"),
                Color.parseColor("#28074B"),
                Color.parseColor("#0B0115")
            ),
            headerColors = intArrayOf(
                Color.parseColor("#1D0636"),
                Color.parseColor("#360A66"),
                Color.parseColor("#220740")
            ),
            cardBgColor = Color.parseColor("#E02B0E4C"),
            cardBorderColor = Color.parseColor("#66E879F9"),
            textPrimary = Color.parseColor("#FAF5FF"),
            textSecondary = Color.parseColor("#D8B4FE"),
            previewColors = intArrayOf(
                Color.parseColor("#130422"),
                Color.parseColor("#C084FC"),
                Color.parseColor("#34D399")
            ),
            headwordColor = Color.parseColor("#FAF5FF"),
            posTextColor = Color.parseColor("#F9A8D4"),
            posBgColor = Color.parseColor("#4A1268"),
            phoneticColor = Color.parseColor("#38BDF8"),
            bnMeaningColor = Color.parseColor("#6EE7B7"),
            enMeaningColor = Color.parseColor("#F472B6"),
            extraBnTextColor = Color.parseColor("#7DD3FC"),
            extraBnBgColor = Color.parseColor("#241152"),
            extraBnBorderColor = Color.parseColor("#38BDF8"),
            exampleColor = Color.parseColor("#FDE047"),
            etymologyColor = Color.parseColor("#E9D5FF"),
            compoundWordColor = Color.parseColor("#C084FC"),
            numberBulletColor = Color.parseColor("#38BDF8"),
            detailBodyColor = Color.parseColor("#F3E8FF")
        ),

        // 4. Sunset Horizon
        DictionaryThemeConfig(
            id = 3,
            name = "Sunset Horizon",
            subtitle = "Twilight crimson, sunlight & cyan",
            isDark = true,
            primary = Color.parseColor("#FB923C"),
            secondary = Color.parseColor("#F43F5E"),
            accent = Color.parseColor("#FDE047"),
            statusBarColor = Color.parseColor("#22050B"),
            bgColors = intArrayOf(
                Color.parseColor("#22050B"),
                Color.parseColor("#3E0816"),
                Color.parseColor("#140206")
            ),
            headerColors = intArrayOf(
                Color.parseColor("#2E0610"),
                Color.parseColor("#520B1D"),
                Color.parseColor("#360713")
            ),
            cardBgColor = Color.parseColor("#E03B0C18"),
            cardBorderColor = Color.parseColor("#66FB923C"),
            textPrimary = Color.parseColor("#FFF1F2"),
            textSecondary = Color.parseColor("#FDA4AF"),
            previewColors = intArrayOf(
                Color.parseColor("#22050B"),
                Color.parseColor("#FB923C"),
                Color.parseColor("#FDE047")
            ),
            headwordColor = Color.parseColor("#FFF1F2"),
            posTextColor = Color.parseColor("#FDE047"),
            posBgColor = Color.parseColor("#591224"),
            phoneticColor = Color.parseColor("#2DD4BF"),
            bnMeaningColor = Color.parseColor("#86EFAC"),
            enMeaningColor = Color.parseColor("#FB7185"),
            extraBnTextColor = Color.parseColor("#FDBA74"),
            extraBnBgColor = Color.parseColor("#47101E"),
            extraBnBorderColor = Color.parseColor("#FB923C"),
            exampleColor = Color.parseColor("#FDE047"),
            etymologyColor = Color.parseColor("#F9A8D4"),
            compoundWordColor = Color.parseColor("#FDBA74"),
            numberBulletColor = Color.parseColor("#38BDF8"),
            detailBodyColor = Color.parseColor("#FFE4E6")
        ),

        // 5. Sapphire Ocean
        DictionaryThemeConfig(
            id = 4,
            name = "Sapphire Ocean",
            subtitle = "Deep ocean aqua, amber & emerald",
            isDark = true,
            primary = Color.parseColor("#38BDF8"),
            secondary = Color.parseColor("#818CF8"),
            accent = Color.parseColor("#34D399"),
            statusBarColor = Color.parseColor("#021220"),
            bgColors = intArrayOf(
                Color.parseColor("#021220"),
                Color.parseColor("#08223B"),
                Color.parseColor("#010A12")
            ),
            headerColors = intArrayOf(
                Color.parseColor("#051C32"),
                Color.parseColor("#0B355B"),
                Color.parseColor("#062340")
            ),
            cardBgColor = Color.parseColor("#E00B2B4A"),
            cardBorderColor = Color.parseColor("#6638BDF8"),
            textPrimary = Color.parseColor("#F0F9FF"),
            textSecondary = Color.parseColor("#7DD3FC"),
            previewColors = intArrayOf(
                Color.parseColor("#021220"),
                Color.parseColor("#38BDF8"),
                Color.parseColor("#FBBF24")
            ),
            headwordColor = Color.parseColor("#F0F9FF"),
            posTextColor = Color.parseColor("#C4B5FD"),
            posBgColor = Color.parseColor("#1E1B4B"),
            phoneticColor = Color.parseColor("#2DD4BF"),
            bnMeaningColor = Color.parseColor("#34D399"),
            enMeaningColor = Color.parseColor("#FDA4AF"),
            extraBnTextColor = Color.parseColor("#7DD3FC"),
            extraBnBgColor = Color.parseColor("#0E355B"),
            extraBnBorderColor = Color.parseColor("#38BDF8"),
            exampleColor = Color.parseColor("#FBBF24"),
            etymologyColor = Color.parseColor("#A5B4FC"),
            compoundWordColor = Color.parseColor("#93C5FD"),
            numberBulletColor = Color.parseColor("#38BDF8"),
            detailBodyColor = Color.parseColor("#E0F2FE")
        ),

        // 6. Obsidian Gold
        DictionaryThemeConfig(
            id = 5,
            name = "Obsidian Gold",
            subtitle = "Carbon black, pure gold & emerald",
            isDark = true,
            primary = Color.parseColor("#F59E0B"),
            secondary = Color.parseColor("#FDE68A"),
            accent = Color.parseColor("#EF4444"),
            statusBarColor = Color.parseColor("#0C0A07"),
            bgColors = intArrayOf(
                Color.parseColor("#0C0A07"),
                Color.parseColor("#19150E"),
                Color.parseColor("#060503")
            ),
            headerColors = intArrayOf(
                Color.parseColor("#14110B"),
                Color.parseColor("#2B2316"),
                Color.parseColor("#1A150D")
            ),
            cardBgColor = Color.parseColor("#E6211D15"),
            cardBorderColor = Color.parseColor("#66F59E0B"),
            textPrimary = Color.parseColor("#FFFBEB"),
            textSecondary = Color.parseColor("#D6D3D1"),
            previewColors = intArrayOf(
                Color.parseColor("#0C0A07"),
                Color.parseColor("#F59E0B"),
                Color.parseColor("#10B981")
            ),
            headwordColor = Color.parseColor("#FFFBEB"),
            posTextColor = Color.parseColor("#FDE68A"),
            posBgColor = Color.parseColor("#422006"),
            phoneticColor = Color.parseColor("#2DD4BF"),
            bnMeaningColor = Color.parseColor("#34D399"),
            enMeaningColor = Color.parseColor("#F87171"),
            extraBnTextColor = Color.parseColor("#FCD34D"),
            extraBnBgColor = Color.parseColor("#2B2316"),
            extraBnBorderColor = Color.parseColor("#F59E0B"),
            exampleColor = Color.parseColor("#FBBF24"),
            etymologyColor = Color.parseColor("#D6D3D1"),
            compoundWordColor = Color.parseColor("#FDE68A"),
            numberBulletColor = Color.parseColor("#F59E0B"),
            detailBodyColor = Color.parseColor("#F5F5F4")
        ),

        // 7. Cyberpunk Synthwave
        DictionaryThemeConfig(
            id = 6,
            name = "Cyberpunk Synthwave",
            subtitle = "Neon magenta, laser cyan & electric lime",
            isDark = true,
            primary = Color.parseColor("#FF0055"),
            secondary = Color.parseColor("#00F0FF"),
            accent = Color.parseColor("#B026FF"),
            statusBarColor = Color.parseColor("#140108"),
            bgColors = intArrayOf(
                Color.parseColor("#140108"),
                Color.parseColor("#260212"),
                Color.parseColor("#0A0004")
            ),
            headerColors = intArrayOf(
                Color.parseColor("#1F020D"),
                Color.parseColor("#3D051E"),
                Color.parseColor("#240311")
            ),
            cardBgColor = Color.parseColor("#E0300619"),
            cardBorderColor = Color.parseColor("#66FF0055"),
            textPrimary = Color.parseColor("#FFFFFF"),
            textSecondary = Color.parseColor("#F9A8D4"),
            previewColors = intArrayOf(
                Color.parseColor("#140108"),
                Color.parseColor("#FF0055"),
                Color.parseColor("#A3E635")
            ),
            headwordColor = Color.parseColor("#FFFFFF"),
            posTextColor = Color.parseColor("#00F0FF"),
            posBgColor = Color.parseColor("#3B0764"),
            phoneticColor = Color.parseColor("#00F0FF"),
            bnMeaningColor = Color.parseColor("#A3E635"),
            enMeaningColor = Color.parseColor("#FF4D8D"),
            extraBnTextColor = Color.parseColor("#67E8F9"),
            extraBnBgColor = Color.parseColor("#2A0829"),
            extraBnBorderColor = Color.parseColor("#00F0FF"),
            exampleColor = Color.parseColor("#FDE047"),
            etymologyColor = Color.parseColor("#D8B4FE"),
            compoundWordColor = Color.parseColor("#F9A8D4"),
            numberBulletColor = Color.parseColor("#FF0055"),
            detailBodyColor = Color.parseColor("#FCE7F3")
        ),

        // 8. Titanium Prism
        DictionaryThemeConfig(
            id = 7,
            name = "Titanium Prism",
            subtitle = "Spectrum violet, amber & rose",
            isDark = true,
            primary = Color.parseColor("#38BDF8"),
            secondary = Color.parseColor("#A855F7"),
            accent = Color.parseColor("#FBBF24"),
            statusBarColor = Color.parseColor("#070B18"),
            bgColors = intArrayOf(
                Color.parseColor("#070B18"),
                Color.parseColor("#111936"),
                Color.parseColor("#04060E")
            ),
            headerColors = intArrayOf(
                Color.parseColor("#0B1126"),
                Color.parseColor("#1A264E"),
                Color.parseColor("#101835")
            ),
            cardBgColor = Color.parseColor("#E0141F42"),
            cardBorderColor = Color.parseColor("#66A855F7"),
            textPrimary = Color.parseColor("#F8FAFC"),
            textSecondary = Color.parseColor("#BAE6FD"),
            previewColors = intArrayOf(
                Color.parseColor("#070B18"),
                Color.parseColor("#A855F7"),
                Color.parseColor("#FB7185")
            ),
            headwordColor = Color.parseColor("#F8FAFC"),
            posTextColor = Color.parseColor("#D8B4FE"),
            posBgColor = Color.parseColor("#2E1065"),
            phoneticColor = Color.parseColor("#38BDF8"),
            bnMeaningColor = Color.parseColor("#34D399"),
            enMeaningColor = Color.parseColor("#FB7185"),
            extraBnTextColor = Color.parseColor("#93C5FD"),
            extraBnBgColor = Color.parseColor("#1B2852"),
            extraBnBorderColor = Color.parseColor("#38BDF8"),
            exampleColor = Color.parseColor("#FBBF24"),
            etymologyColor = Color.parseColor("#C084FC"),
            compoundWordColor = Color.parseColor("#A5B4FC"),
            numberBulletColor = Color.parseColor("#A855F7"),
            detailBodyColor = Color.parseColor("#E0F2FE")
        ),

        // 9. Mystic Emerald
        DictionaryThemeConfig(
            id = 8,
            name = "Mystic Emerald",
            subtitle = "Forest mint, golden firefly & sky",
            isDark = true,
            primary = Color.parseColor("#34D399"),
            secondary = Color.parseColor("#A7F3D0"),
            accent = Color.parseColor("#F59E0B"),
            statusBarColor = Color.parseColor("#04140E"),
            bgColors = intArrayOf(
                Color.parseColor("#04140E"),
                Color.parseColor("#0B2E20"),
                Color.parseColor("#020B08")
            ),
            headerColors = intArrayOf(
                Color.parseColor("#061E15"),
                Color.parseColor("#0F422D"),
                Color.parseColor("#09291C")
            ),
            cardBgColor = Color.parseColor("#E00F3628"),
            cardBorderColor = Color.parseColor("#6634D399"),
            textPrimary = Color.parseColor("#F0FDF4"),
            textSecondary = Color.parseColor("#86EFAC"),
            previewColors = intArrayOf(
                Color.parseColor("#04140E"),
                Color.parseColor("#34D399"),
                Color.parseColor("#38BDF8")
            ),
            headwordColor = Color.parseColor("#F0FDF4"),
            posTextColor = Color.parseColor("#FCD34D"),
            posBgColor = Color.parseColor("#064E3B"),
            phoneticColor = Color.parseColor("#38BDF8"),
            bnMeaningColor = Color.parseColor("#6EE7B7"),
            enMeaningColor = Color.parseColor("#FDA4AF"),
            extraBnTextColor = Color.parseColor("#7DD3FC"),
            extraBnBgColor = Color.parseColor("#0B3B2E"),
            extraBnBorderColor = Color.parseColor("#34D399"),
            exampleColor = Color.parseColor("#F59E0B"),
            etymologyColor = Color.parseColor("#A7F3D0"),
            compoundWordColor = Color.parseColor("#6EE7B7"),
            numberBulletColor = Color.parseColor("#34D399"),
            detailBodyColor = Color.parseColor("#DCFCE7")
        ),

        // 10. Crystal Frost Light (Clean Daylight Deep Jewel Colors)
        DictionaryThemeConfig(
            id = 9,
            name = "Crystal Frost Light",
            subtitle = "Daylight glass, royal blue & deep emerald",
            isDark = false,
            primary = Color.parseColor("#1D4ED8"),
            secondary = Color.parseColor("#0284C7"),
            accent = Color.parseColor("#D97706"),
            statusBarColor = Color.parseColor("#0B1F3A"),
            bgColors = intArrayOf(
                Color.parseColor("#EFF6FF"),
                Color.parseColor("#DBEAFE"),
                Color.parseColor("#F8FAFC")
            ),
            headerColors = intArrayOf(
                Color.parseColor("#0B1F3A"),
                Color.parseColor("#0F3E5D"),
                Color.parseColor("#0D6478")
            ),
            cardBgColor = Color.parseColor("#FFFFFF"),
            cardBorderColor = Color.parseColor("#CBD5E1"),
            textPrimary = Color.parseColor("#0F172A"),
            textSecondary = Color.parseColor("#475569"),
            previewColors = intArrayOf(
                Color.parseColor("#EFF6FF"),
                Color.parseColor("#1D4ED8"),
                Color.parseColor("#059669")
            ),
            headwordColor = Color.parseColor("#0F172A"),
            posTextColor = Color.parseColor("#5B21B6"),
            posBgColor = Color.parseColor("#EDE9FE"),
            phoneticColor = Color.parseColor("#0F766E"),
            bnMeaningColor = Color.parseColor("#065F46"),
            enMeaningColor = Color.parseColor("#9F1239"),
            extraBnTextColor = Color.parseColor("#1E40AF"),
            extraBnBgColor = Color.parseColor("#EFF6FF"),
            extraBnBorderColor = Color.parseColor("#BFDBFE"),
            exampleColor = Color.parseColor("#92400E"),
            etymologyColor = Color.parseColor("#4C1D95"),
            compoundWordColor = Color.parseColor("#312E81"),
            numberBulletColor = Color.parseColor("#0E7490"),
            detailBodyColor = Color.parseColor("#1E293B")
        )
    )

    fun getSavedThemeId(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_THEME_ID, 0)
    }

    fun saveThemeId(context: Context, themeId: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(KEY_THEME_ID, themeId).apply()
    }

    fun getCurrentTheme(context: Context): DictionaryThemeConfig {
        val id = getSavedThemeId(context)
        return themes.find { it.id == id } ?: themes.first()
    }

    fun createBackgroundDrawable(theme: DictionaryThemeConfig): GradientDrawable {
        return GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, theme.bgColors)
    }

    fun createHeaderDrawable(theme: DictionaryThemeConfig, bottomCornerRadiusPx: Float): GradientDrawable {
        return GradientDrawable(GradientDrawable.Orientation.TL_BR, theme.headerColors).apply {
            cornerRadii = floatArrayOf(
                0f, 0f,
                0f, 0f,
                bottomCornerRadiusPx, bottomCornerRadiusPx,
                bottomCornerRadiusPx, bottomCornerRadiusPx
            )
        }
    }
}
