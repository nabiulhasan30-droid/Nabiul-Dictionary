package com.nabiul.dictionary.util

/**
 * High-precision offline Banglish (Romanized Bengali) to Bengali phonetic candidate generator.
 * Converts queries like "jokhon" -> ["যখন", ...], "boi" -> ["বই", ...], "prithibi" -> ["পৃথিবী", ...].
 */
object BanglishTransliterator {

    private val CONSONANTS: Map<String, List<String>> = mapOf(
        "ksh" to listOf("ক্ষ"),
        "kh" to listOf("খ"),
        "gh" to listOf("ঘ"),
        "ng" to listOf("ঙ", "ং"),
        "chh" to listOf("ছ"),
        "ch" to listOf("চ", "ছ"),
        "jh" to listOf("ঝ"),
        "th" to listOf("থ", "ঠ"),
        "dh" to listOf("ধ", "ঢ"),
        "ph" to listOf("ফ"),
        "bh" to listOf("ভ"),
        "sh" to listOf("শ", "ষ", "স"),
        "rh" to listOf("ঢ়"),
        "k" to listOf("ক"),
        "g" to listOf("গ"),
        "c" to listOf("চ", "ক"),
        "j" to listOf("জ", "য"),
        "t" to listOf("ত", "ট"),
        "d" to listOf("দ", "ড", "ড়"),
        "n" to listOf("ন", "ণ"),
        "p" to listOf("প"),
        "f" to listOf("ফ"),
        "b" to listOf("ব"),
        "v" to listOf("ভ"),
        "m" to listOf("ম"),
        "y" to listOf("য়", "য"),
        "r" to listOf("র", "ড়"),
        "l" to listOf("ল"),
        "s" to listOf("স", "শ", "ষ"),
        "h" to listOf("হ"),
        "w" to listOf("ও", "ওয়"),
        "z" to listOf("জ", "য")
    )

    private val VOWELS_INDEP: Map<String, List<String>> = mapOf(
        "aa" to listOf("আ"),
        "ee" to listOf("ঈ", "ই"),
        "ii" to listOf("ঈ"),
        "oo" to listOf("উ", "ঊ", "ও"),
        "uu" to listOf("ঊ"),
        "ou" to listOf("ঔ", "ওউ"),
        "oi" to listOf("ঐ", "অই", "ওই"),
        "ri" to listOf("ঋ"),
        "a" to listOf("আ", "অ", "এ"),
        "i" to listOf("ই", "ঈ"),
        "u" to listOf("উ", "ঊ"),
        "e" to listOf("এ", "অ্যা"),
        "o" to listOf("অ", "ও")
    )

    private val VOWELS_DEP: Map<String, List<String>> = mapOf(
        "aa" to listOf("া"),
        "ee" to listOf("ী", "ি"),
        "ii" to listOf("ী"),
        "oo" to listOf("ু", "ূ", "ো"),
        "uu" to listOf("ূ"),
        "ou" to listOf("ৌ", "োউ"),
        "oi" to listOf("ই", "ৈ", "োই"),
        "ri" to listOf("ৃ"),
        "a" to listOf("া", ""),
        "i" to listOf("ি", "ী"),
        "u" to listOf("ু", "ূ"),
        "e" to listOf("ে", "্যা"),
        "o" to listOf("", "ো")
    )

    private val CONS_KEYS = CONSONANTS.keys.sortedByDescending { it.length }
    private val VOW_KEYS = VOWELS_INDEP.keys.sortedByDescending { it.length }

    private data class State(val text: String, val prevConsonant: Boolean, val penalty: Int)

    fun generateCandidates(query: String, limit: Int = 64): List<String> {
        val w = query.lowercase().trim()
        if (w.length < 2 || w.length > 26 || !w.all { it in 'a'..'z' }) {
            return emptyList()
        }

        var states = listOf(State("", prevConsonant = false, penalty = 0))
        var i = 0
        val n = w.length
        val beamWidth = 140

        while (i < n) {
            var matched = false

            // Special: "ri" after consonant can be ৃ (e.g. prithibi -> পৃথিবী)
            if (w.startsWith("ri", i) && states.any { it.prevConsonant }) {
                val nextStates = mutableListOf<State>()
                for (st in states) {
                    if (st.prevConsonant) {
                        nextStates.add(State(st.text + "ৃ", false, st.penalty))
                    }
                    // Also allow normal r + i
                    for (ro in CONSONANTS["r"].orEmpty()) {
                        nextStates.add(State(st.text + ro + "ি", false, st.penalty + 1))
                        if (st.prevConsonant) {
                            nextStates.add(State(st.text + "্" + ro + "ি", false, st.penalty + 1))
                        }
                    }
                }
                states = pruneStates(nextStates, beamWidth)
                i += 2
                matched = true
            }

            if (!matched) {
                for (ck in CONS_KEYS) {
                    if (w.startsWith(ck, i)) {
                        val cOpts = CONSONANTS[ck].orEmpty()
                        val nextStates = mutableListOf<State>()
                        for (st in states) {
                            cOpts.forEachIndexed { idx, co ->
                                val pen = st.penalty + idx
                                nextStates.add(State(st.text + co, true, pen))
                                if (st.prevConsonant && ck != "ng") {
                                    nextStates.add(State(st.text + "্" + co, true, pen + 1))
                                }
                            }
                        }
                        states = pruneStates(nextStates, beamWidth)
                        i += ck.length
                        matched = true
                        break
                    }
                }
            }

            if (!matched) {
                for (vk in VOW_KEYS) {
                    if (w.startsWith(vk, i)) {
                        val nextStates = mutableListOf<State>()
                        for (st in states) {
                            val opts = if (st.prevConsonant) VOWELS_DEP[vk].orEmpty() else VOWELS_INDEP[vk].orEmpty()
                            opts.forEachIndexed { idx, vo ->
                                nextStates.add(State(st.text + vo, false, st.penalty + idx))
                            }
                        }
                        states = pruneStates(nextStates, beamWidth)
                        i += vk.length
                        matched = true
                        break
                    }
                }
            }

            if (!matched) {
                i += 1
            }
        }

        val seen = LinkedHashSet<String>()
        for (st in states.sortedBy { it.penalty }) {
            if (st.text.isNotEmpty() && seen.add(st.text)) {
                if (seen.size >= limit) break
            }
        }
        return seen.toList()
    }

    private fun pruneStates(states: List<State>, maxBeam: Int): List<State> {
        if (states.size <= maxBeam) return states
        val map = LinkedHashMap<Pair<String, Boolean>, State>()
        for (st in states) {
            val key = st.text to st.prevConsonant
            val existing = map[key]
            if (existing == null || st.penalty < existing.penalty) {
                map[key] = st
            }
        }
        return map.values.sortedBy { it.penalty }.take(maxBeam)
    }
}
