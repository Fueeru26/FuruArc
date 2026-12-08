package com.furuarc.core.script.siglus

/**
 * Heuristics for strings in a Siglus scene that the engine uses as identifiers, not as display text:
 * scene names (jump targets), font names, resource names / folders and keywords. Translating them breaks the
 * game (e.g. New Game cannot find the scene "01.xxx"), so they are never exported and never replaced.
 */
object SiglusIds {
    /** "00.Name", "001_Name", "999_Name": numbered scene names used by jump commands. */
    private val SCENE_NO = Regex("^[0-9０-９]{1,4}[._．＿][^\\s]")

    /** Characters that mark real sentences. Identifiers do not contain them. */
    private val SENTENCE = Regex("[。、！？!?「」『』…,;:]")

    private val FONT_HINT = Regex("(?i)(モトヤ|ゴシック|明朝|ＭＳ|メイリオ|游|小塚|源ノ|ヒラギノ|kosugi|gothic|mincho|meiryo|arial|tahoma|verdana|segoe|\\bM\\+|\\bIPA|noto|sans|serif)")

    private val KEYWORDS = setOf("none", "null", "true", "false", "nil", "default")

    fun isIdentifier(s: String): Boolean {
        val t = s.trim()
        if (t.isEmpty()) return false
        if (KEYWORDS.contains(t.lowercase())) return true
        val noSentence = !SENTENCE.containsMatchIn(t)
        if (SCENE_NO.containsMatchIn(t) && noSentence && !t.contains(' ')) return true
        // single ASCII character or single ideograph (colour / flag names)
        if (t.length == 1 && (t[0].code < 0x80 || t[0].code in 0x4E00..0x9FFF)) return true
        // folder / file paths
        if (noSentence && (t.endsWith("\\") || t.endsWith("/") || (t.contains('\\') && !t.contains(' ')))) return true
        val ascii = t.all { it.code < 0x80 }
        // snake_case resource names, even when a space slipped in
        if (ascii && noSentence && t.contains('_')) return true
        // ALL-CAPS words (CHAPTER, OK, SE)
        if (ascii && t.length >= 2 && t.all { it.isUpperCase() }) return true
        // font names
        if (t.length <= 32 && noSentence && FONT_HINT.containsMatchIn(t)) return true
        return false
    }
}
