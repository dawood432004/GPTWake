package com.desmond.gptwake

import xyz.xszq.g2p.EnglishPhonemizer

/**
 * Converts out-of-dictionary English spellings to the CMU phone alphabet used by
 * GPTWake's Zipformer model. The fallback G2P uses MaryTTS en_US SAMPA symbols;
 * this class is the explicit bridge between the two inventories.
 *
 * Stress is not emitted by the source G2P, so the first vowel is marked primary
 * and subsequent vowels unstressed. This is an approximation for OOV words only;
 * known words continue to use the app's stress-bearing CMU dictionary.
 */
internal object EnglishG2pFallback {
    private val phonemizer = EnglishPhonemizer()

    private val consonants = mapOf(
        "b" to "B", "tS" to "CH", "d" to "D", "D" to "DH",
        "f" to "F", "g" to "G", "h" to "HH", "dZ" to "JH",
        "k" to "K", "l" to "L", "l=" to "L", "m" to "M",
        "m=" to "M", "n" to "N", "n=" to "N", "N" to "NG",
        "p" to "P", "r" to "R", "s" to "S",
        "S" to "SH", "t" to "T", "T" to "TH", "v" to "V",
        "w" to "W", "j" to "Y", "z" to "Z", "Z" to "ZH"
    )

    private val vowels = mapOf(
        "A" to "AA", "{" to "AE", "V" to "AH", "@" to "AH",
        "Q" to "AO", "O" to "AO", "aU" to "AW", "aI" to "AY",
        "E" to "EH", "3" to "ER", "r=" to "ER", "eI" to "EY", "I" to "IH",
        "i" to "IY", "@U" to "OW", "oU" to "OW", "OI" to "OY",
        "U" to "UH", "u" to "UW"
    )

    /** Returns a space-separated CMU phone sequence, or null if any phone is unmappable. */
    @JvmStatic
    fun convert(word: String): String? {
        val source = phonemizer.phonemize(word)
        if (source.isEmpty()) return null

        var vowelCount = 0
        val mapped = ArrayList<String>(source.size)
        for (phone in source) {
            val vowel = vowels[phone]
            if (vowel != null) {
                mapped += vowel + if (vowelCount++ == 0) "1" else "0"
            } else {
                mapped += consonants[phone] ?: return null
            }
        }
        return mapped.joinToString(" ")
    }
}
