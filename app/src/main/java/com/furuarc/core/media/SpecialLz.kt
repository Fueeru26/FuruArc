package com.furuarc.core.media

import com.furuarc.core.nativecore.NativeImage
import java.io.ByteArrayOutputStream

/**
 * Small LZ77 compressors for the writers in the Special Asset converter (pure Kotlin).
 * They are greedy with a hash chain: fast enough for phone use, and the streams are read back by the matching decoders of this app.
 */
object SpecialLz {
    private const val WINDOW = 4095
    private const val MAX_CHAIN = 48

    /** Longest match for position [i] in [s] (symbols), looking back at most [WINDOW] symbols. Returns (length shl 16) or offset, 0 = none. */
    private class Matcher(val s: IntArray, val n: Int, val keyLen: Int) {
        private val head = IntArray(1 shl 16) { -1 }
        private val prev = IntArray(n.coerceAtLeast(1)) { -1 }
        private var inserted = 0

        private fun key(i: Int): Int {
            var h = 0
            for (k in 0 until keyLen) h = h * 0x2F0B4F35 + s[i + k] + 0x9E3779B1.toInt()
            return (h xor (h ushr 15)) and 0xFFFF
        }

        /** Add every position before [upTo] that has a full key to the chains. */
        fun insertUpTo(upTo: Int) {
            while (inserted < upTo) {
                if (inserted + keyLen <= n) {
                    val k = key(inserted)
                    prev[inserted] = head[k]
                    head[k] = inserted
                }
                inserted++
            }
        }

        fun find(i: Int, maxLen: Int): Long {
            if (i + keyLen > n) return 0
            insertUpTo(i)
            var best = 0
            var bestOff = 0
            var cand = head[key(i)]
            var chain = 0
            val lim = minOf(maxLen, n - i)
            while (cand >= 0 && chain < MAX_CHAIN) {
                val off = i - cand
                if (off > WINDOW) break
                var l = 0
                while (l < lim && s[cand + l] == s[i + l]) l++
                if (l > best) { best = l; bestOff = off; if (l == lim) break }
                cand = prev[cand]
                chain++
            }
            return if (best >= keyLen) (best.toLong() shl 16) or bestOff.toLong() else 0
        }
    }

    /**
     * G00 / Siglus LZ body: groups of 8 operations behind a flag byte (bit set = literal). A match is a 16-bit token
     * (offset shl 4) or (length - [minCount]), counted in symbols. [literal] writes the bytes of symbol i.
     * [minLen] = shortest match worth emitting (1 for 3-byte pixels, 3 for plain bytes).
     */
    fun g00(sym: IntArray, n: Int, minCount: Int, minLen: Int, literal: (ByteArrayOutputStream, Int) -> Unit): ByteArray {
        val out = ByteArrayOutputStream(n + n / 8 + 16)
        val grp = ByteArrayOutputStream(64)
        val m = Matcher(sym, n, minLen)
        val maxLen = 15 + minCount
        var flags = 0
        var ops = 0
        var i = 0
        while (i < n) {
            val r = m.find(i, maxLen)
            if (r != 0L) {
                val len = (r shr 16).toInt()
                val off = (r and 0xFFFF).toInt()
                val tok = (off shl 4) or (len - minCount)
                grp.write(tok and 0xFF); grp.write(tok shr 8)
                i += len
            } else {
                flags = flags or (1 shl ops)
                literal(grp, i)
                i++
            }
            ops++
            if (ops == 8) { out.write(flags); grp.writeTo(out); grp.reset(); flags = 0; ops = 0 }
        }
        if (ops > 0) { out.write(flags); grp.writeTo(out) }
        return out.toByteArray()
    }

    /**
     * Softpal PGD 'GE' LZ body (bit set = match): a literal run is a count byte (1..255) plus the bytes; a match of 4..11 bytes is
     * ((offset shl 4) or 8 or (len-4)) as 16 bits, a longer one (up to 2051) is ((offset shl 4) or (len-4) shr 8) then (len-4) and 255.
     */
    fun pgd(data: ByteArray): ByteArray {
        NativeImage.pgdPack(data)?.let { return it }
        val n = data.size
        val s = IntArray(n) { data[it].toInt() and 0xFF }
        val out = ByteArrayOutputStream(n / 2 + 16)
        val grp = ByteArrayOutputStream(64)
        val m = Matcher(s, n, 4)
        var flags = 0
        var ops = 0
        fun endOp() {
            ops++
            if (ops == 8) { out.write(flags); grp.writeTo(out); grp.reset(); flags = 0; ops = 0 }
        }
        var i = 0
        var litStart = -1
        fun flushLit(end: Int) {
            var p = litStart
            while (p < end) {
                val k = minOf(255, end - p)
                grp.write(k); grp.write(data, p, k)
                p += k
                endOp()
            }
            litStart = -1
        }
        while (i < n) {
            val r = m.find(i, 2051)
            if (r != 0L) {
                if (litStart >= 0) flushLit(i)
                val len = (r shr 16).toInt()
                val off = (r and 0xFFFF).toInt()
                flags = flags or (1 shl ops)
                if (len <= 11) {
                    val v = (off shl 4) or 8 or (len - 4)
                    grp.write(v and 0xFF); grp.write(v shr 8)
                } else {
                    val c = len - 4
                    val v = (off shl 4) or (c shr 8)
                    grp.write(v and 0xFF); grp.write(v shr 8); grp.write(c and 0xFF)
                }
                endOp()
                i += len
            } else {
                if (litStart < 0) litStart = i
                i++
            }
        }
        if (litStart >= 0) flushLit(n)
        if (ops > 0) { out.write(flags); grp.writeTo(out) }
        return out.toByteArray()
    }
}
