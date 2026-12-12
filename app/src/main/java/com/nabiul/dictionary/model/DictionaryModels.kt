package com.nabiul.dictionary.model

enum class DictionaryMode(
    val title: String,
    val badgeText: String,
    val sourceScript: String,
    val targetScript: String
) {
    EN_TO_BN("English to Bengali", "EN → বাং", "Aa", "অ"),
    BN_TO_EN("Bengali to English", "বাং → EN", "অ", "Aa"),
    BN_TO_BN("বাংলা অভিধান", "বাং → বাং", "অ", "অ")
}

data class DictionaryEntry(
    val id: Long,
    val word: String,
    val meaning: String,
    val mode: DictionaryMode,
    var isBookmarked: Boolean = false,
    val extraBengaliMeanings: List<String> = emptyList(),
    var isExpanded: Boolean = false
)

data class HistoryItem(
    val id: Long,
    val word: String,
    val mode: DictionaryMode,
    val timestamp: Long
)
