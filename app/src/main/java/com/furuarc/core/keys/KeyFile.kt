package com.furuarc.core.keys

/**
 * Reads an encryption key out of a small key file, so it can fill a Key field or be tried by the Key Finder.
 * Understood: TOML / INI style (`key = [0x29, 0x12, ...]`, `key = "text"`, `password = "..."`), RPG Maker System.json (`"encryptionKey"`),
 * JSON (`"key": "..."` or an array of numbers) and a plain file that holds only hex digits or a 0x list.
 */
object KeyFile {
    /** [bytes] when the file holds raw key bytes, otherwise [text] (a password). */
    class Parsed(val bytes: ByteArray?, val text: String?) {
        /** Text that can be put straight into a Key / Password field. */
        val fieldValue: String get() = bytes?.joinToString("") { String.format("%02x", it.toInt() and 0xff) } ?: (text ?: "")
    }

    const val MAX_SIZE = 64L * 1024

    private val NAMES = "key|keys|encryptionKey|encryption_key|password|passwd|pass|passphrase|secret|暗号"
    private val ASSIGN = Regex("""(?im)^\s*"?($NAMES)"?\s*[=:]\s*""")
    private val NUM = Regex("""0[xX][0-9a-fA-F]{1,2}|\b\d{1,3}\b""")

    /** File names worth reading as key files (the Key Finder). */
    fun looksLikeKeyFile(name: String): Boolean {
        val n = name.replace('\\', '/').substringAfterLast('/').lowercase()
        val ext = n.substringAfterLast('.', "")
        return ext == "toml" || ext == "key" || ext == "keys" || n.startsWith("key") || n.contains("_key") || n.contains("-key")
    }

    private fun hexBytes(s: String): ByteArray? {
        val t = s.filter { !it.isWhitespace() && it != ',' && it != ':' }
        if (t.length < 8 || t.length % 2 != 0 || !t.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) return null
        return ByteArray(t.length / 2) { t.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
    }

    private fun numbers(s: String): ByteArray? {
        val m = NUM.findAll(s).map { it.value }.toList()
        if (m.size < 4) return null
        val out = ByteArray(m.size)
        for ((i, v) in m.withIndex()) {
            val n = if (v.startsWith("0x") || v.startsWith("0X")) v.substring(2).toInt(16) else v.toInt()
            if (n !in 0..255) return null
            out[i] = n.toByte()
        }
        return out
    }

    fun parse(raw: String): Parsed? {
        val text = raw.removePrefix("﻿")
        if (text.isBlank() || text.length > MAX_SIZE) return null
        // RPG Maker System.json
        Regex(""""encryptionKey"\s*:\s*"([0-9a-fA-F]{32})"""").find(text)?.let { hexBytes(it.groupValues[1])?.let { b -> return Parsed(b, null) } }
        // name = value
        val m = ASSIGN.find(text)
        if (m != null) {
            val rest = text.substring(m.range.last + 1)
            val v = rest.trimStart()
            if (v.startsWith("[")) {
                val close = v.indexOf(']')
                if (close > 0) numbers(v.substring(1, close))?.let { return Parsed(it, null) }
            } else if (v.startsWith("\"") || v.startsWith("'")) {
                val q = v[0]
                val end = v.indexOf(q, 1)
                if (end > 0) {
                    val s = v.substring(1, end)
                    val b = if (s.length == 32 || s.length == 64) hexBytes(s) else null
                    return if (b != null) Parsed(b, null) else if (s.isNotEmpty()) Parsed(null, s) else null
                }
            } else {
                val line = v.lineSequence().first().substringBefore('#').trim().trimEnd(',')
                if (line.isNotEmpty()) {
                    val b = if (line.length == 32 || line.length == 64) hexBytes(line) else null
                    return if (b != null) Parsed(b, null) else Parsed(null, line)
                }
            }
        }
        // the file is only the key
        val plain = text.trim()
        numbers(plain.takeIf { plain.contains("0x") || plain.contains("0X") } ?: "")?.let { return Parsed(it, null) }
        hexBytes(plain)?.let { return Parsed(it, null) }
        return null
    }
}
