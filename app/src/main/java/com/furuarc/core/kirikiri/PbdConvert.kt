package com.furuarc.core.kirikiri

import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Converts the packed data files (.pbd, "TJS/ns0") of KiriKiri Z games into a TJS expression.
 *
 * Layout (found by reading sample files, 29 of 29 parsed completely): 16-byte header ("TJS/ns0\0" + 8 more bytes), then one value.
 * Every value starts with a type byte and one filler byte that carries no meaning:
 *   0x00 void | 0x02 string (int32 length in characters, UTF-16LE) | 0x04 integer (int64)
 *   0x81 array (int32 count, then the values) | 0xC1 dictionary (int32 count, then per entry: key = int32 length + UTF-16LE, no type bytes; then the value)
 * A few filler bytes follow the value. The encrypted variant "TJS/4s0" is unwrapped first by [Pbd4s0] (same value stream, no 16-byte header).
 * The result is a TJS expression the patched game reads with Scripts.evalStorage (see KrkrPatch.AFTERINIT_WRAP).
 */
object PbdConvert {
    private val MAGIC = byteArrayOf(0x54, 0x4A, 0x53, 0x2F, 0x6E, 0x73, 0x30, 0x00)

    fun isNs0(b: ByteArray): Boolean = b.size > 18 && MAGIC.indices.all { b[it] == MAGIC[it] }

    /** The TJS text, or null when the file is neither "ns0" nor "4s0" or holds something not understood. */
    fun toTjs(b: ByteArray): String? {
        val enc = Pbd4s0.is4s0(b)
        if (!enc && !isNs0(b)) return null
        val raw = if (enc) (Pbd4s0.unwrap(b) ?: return null) else b
        return try {
            val r = Reader(ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN), if (enc) 0 else 16)
            val sb = StringBuilder(raw.size * 2)
            r.value(sb, 0)
            sb.append(";\n")
            sb.toString()
        } catch (e: Exception) {
            null
        }
    }

    private class Reader(val buf: ByteBuffer, var p: Int) {
        fun int32(): Int { val v = buf.getInt(p); p += 4; return v }

        fun str(): String {
            val n = int32()
            require(n in 0..(buf.limit() - p) / 2)
            val ca = CharArray(n) { buf.getShort(p + it * 2).toInt().toChar() }
            p += n * 2
            return String(ca)
        }

        fun value(sb: StringBuilder, depth: Int) {
            require(depth < 64)
            val t = buf.get(p).toInt() and 0xFF
            p += 2
            when (t) {
                0x00 -> sb.append("void")
                0x02 -> lit(sb, str())
                0x04 -> { sb.append(buf.getLong(p)); p += 8 }
                0x81 -> {
                    val n = int32()
                    require(n in 0..buf.limit())
                    sb.append("[")
                    for (i in 0 until n) { if (i > 0) sb.append(','); value(sb, depth + 1) }
                    sb.append("]")
                }
                0xC1 -> {
                    val n = int32()
                    require(n in 0..buf.limit())
                    sb.append("%[")
                    for (i in 0 until n) {
                        if (i > 0) sb.append(',')
                        lit(sb, str()); sb.append("=>"); value(sb, depth + 1)
                    }
                    sb.append("]")
                }
                else -> throw IllegalArgumentException("type $t")
            }
        }

        /** single-quoted TJS string (no embedded expressions); control characters are joined in with String.fromCharCode */
        fun lit(sb: StringBuilder, s: String) {
            sb.append('\'')
            for (ch in s) {
                when {
                    ch == '\\' -> sb.append("\\\\")
                    ch == '\'' -> sb.append("\\'")
                    ch == '\n' -> sb.append("\\n")
                    ch == '\r' -> sb.append("\\r")
                    ch == '\t' -> sb.append("\\t")
                    ch < ' ' || ch == '\u007f' -> sb.append("'+String.fromCharCode(").append(ch.code).append(")+'")
                    else -> sb.append(ch)
                }
            }
            sb.append('\'')
        }
    }
}
