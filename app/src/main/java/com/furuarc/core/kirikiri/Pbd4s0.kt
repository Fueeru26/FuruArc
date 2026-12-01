package com.furuarc.core.kirikiri

import com.furuarc.core.common.le

/**
 * Unwraps the encrypted packed-data variant "TJS/4s0" (KiriKiri Z) back to the plain value stream that [PbdConvert] reads.
 *
 * Layout: "TJS/" "4s0\0" | seed u32 | crypt u16 | ivLen u16 | iv | body.
 * Body = (optional) ChaCha stream cipher (crypt 1..6) over a framed LZ4 stream: repeated [u16 size][LZ4 block], each block
 * decoded with the previous output (up to 64 KiB) as dictionary. Key = keyed BLAKE2s-256(key = seed LE, message = iv),
 * nonce = (XXH32(iv, seed), seed). Algorithm follows the open-source msg-tool (lifegpc) implementation of this format.
 */
object Pbd4s0 {
    private val MAGIC = byteArrayOf(0x54, 0x4A, 0x53, 0x2F, 0x34, 0x73, 0x30, 0x00)

    fun is4s0(b: ByteArray): Boolean = b.size > 16 && MAGIC.indices.all { b[it] == MAGIC[it] }

    /** The plain value stream, or null when the file is damaged or uses an unknown crypt field. */
    fun unwrap(b: ByteArray): ByteArray? {
        if (!is4s0(b)) return null
        return try {
            val seed = u32(b, 8)
            val crypt = (b[12].toInt() and 0xFF) or ((b[13].toInt() and 0xFF) shl 8)
            val ivLen = (b[14].toInt() and 0xFF) or ((b[15].toInt() and 0xFF) shl 8)
            if (16 + ivLen > b.size) return null
            val iv = b.copyOfRange(16, 16 + ivLen)
            var body = b.copyOfRange(16 + ivLen, b.size)
            if (crypt != 0) body = decrypt(body, seed, iv, crypt)
            lz4Stream(body)
        } catch (e: Exception) {
            null
        }
    }

    private fun u32(b: ByteArray, o: Int): Int =
        (b[o].toInt() and 0xFF) or ((b[o + 1].toInt() and 0xFF) shl 8) or ((b[o + 2].toInt() and 0xFF) shl 16) or ((b[o + 3].toInt() and 0xFF) shl 24)

    private fun le(v: Int): ByteArray = byteArrayOf(v.toByte(), (v ushr 8).toByte(), (v ushr 16).toByte(), (v ushr 24).toByte())

    // ---- XXH32 ----
    private const val P1 = -1640531535 // 2654435761
    private const val P2 = -2048144777 // 2246822519
    private const val P3 = -1028477379 // 3266489917
    private const val P4 = 668265263
    private const val P5 = 374761393

    fun xxh32(d: ByteArray, seed: Int): Int {
        val n = d.size
        var p = 0
        var h: Int
        if (n >= 16) {
            var v1 = seed + P1 + P2
            var v2 = seed + P2
            var v3 = seed
            var v4 = seed - P1
            while (p <= n - 16) {
                v1 = Integer.rotateLeft(v1 + u32(d, p) * P2, 13) * P1; p += 4
                v2 = Integer.rotateLeft(v2 + u32(d, p) * P2, 13) * P1; p += 4
                v3 = Integer.rotateLeft(v3 + u32(d, p) * P2, 13) * P1; p += 4
                v4 = Integer.rotateLeft(v4 + u32(d, p) * P2, 13) * P1; p += 4
            }
            h = Integer.rotateLeft(v1, 1) + Integer.rotateLeft(v2, 7) + Integer.rotateLeft(v3, 12) + Integer.rotateLeft(v4, 18)
        } else {
            h = seed + P5
        }
        h += n
        while (p + 4 <= n) { h = Integer.rotateLeft(h + u32(d, p) * P3, 17) * P4; p += 4 }
        while (p < n) { h = Integer.rotateLeft(h + (d[p].toInt() and 0xFF) * P5, 11) * P1; p++ }
        h = h xor (h ushr 15); h *= P2
        h = h xor (h ushr 13); h *= P3
        h = h xor (h ushr 16)
        return h
    }

    // ---- BLAKE2s-256 with a key ----
    private val B_IV = intArrayOf(0x6A09E667, -1150833019, 0x3C6EF372, -1521486534, 0x510E527F, -1694144372, 0x1F83D9AB, 0x5BE0CD19)
    private val SIGMA = arrayOf(
        intArrayOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15),
        intArrayOf(14, 10, 4, 8, 9, 15, 13, 6, 1, 12, 0, 2, 11, 7, 5, 3),
        intArrayOf(11, 8, 12, 0, 5, 2, 15, 13, 10, 14, 3, 6, 7, 1, 9, 4),
        intArrayOf(7, 9, 3, 1, 13, 12, 11, 14, 2, 6, 5, 10, 4, 0, 15, 8),
        intArrayOf(9, 0, 5, 7, 2, 4, 10, 15, 14, 1, 11, 12, 6, 8, 3, 13),
        intArrayOf(2, 12, 6, 10, 0, 11, 8, 3, 4, 13, 7, 5, 15, 14, 1, 9),
        intArrayOf(12, 5, 1, 15, 14, 13, 4, 10, 0, 7, 6, 3, 9, 2, 8, 11),
        intArrayOf(13, 11, 7, 14, 12, 1, 3, 9, 5, 0, 15, 4, 8, 6, 2, 10),
        intArrayOf(6, 15, 14, 9, 11, 3, 0, 8, 12, 2, 13, 7, 1, 4, 10, 5),
        intArrayOf(10, 2, 8, 4, 7, 6, 1, 5, 15, 11, 9, 14, 3, 12, 13, 0)
    )

    private fun blake2sKeyed(key: ByteArray, msg: ByteArray): ByteArray {
        val h = B_IV.copyOf()
        h[0] = h[0] xor 0x01010000 xor (key.size shl 8) xor 32
        // key block (64 bytes, zero padded) followed by the message
        val data = ByteArray(64 + msg.size)
        System.arraycopy(key, 0, data, 0, key.size)
        System.arraycopy(msg, 0, data, 64, msg.size)
        var t = 0L
        var off = 0
        while (true) {
            val remaining = data.size - off
            val last = remaining <= 64
            val len = if (last) remaining else 64
            val block = ByteArray(64)
            System.arraycopy(data, off, block, 0, len)
            t += len
            compress(h, block, t, last)
            off += 64
            if (last) break
        }
        val out = ByteArray(32)
        for (i in 0 until 8) System.arraycopy(le(h[i]), 0, out, i * 4, 4)
        return out
    }

    private fun compress(h: IntArray, block: ByteArray, t: Long, last: Boolean) {
        val m = IntArray(16) { u32(block, it * 4) }
        val v = IntArray(16)
        for (i in 0 until 8) { v[i] = h[i]; v[i + 8] = B_IV[i] }
        v[12] = v[12] xor t.toInt()
        v[13] = v[13] xor (t ushr 32).toInt()
        if (last) v[14] = v[14].inv()
        fun g(a: Int, b: Int, c: Int, d: Int, x: Int, y: Int) {
            v[a] = v[a] + v[b] + x; v[d] = Integer.rotateRight(v[d] xor v[a], 16)
            v[c] = v[c] + v[d]; v[b] = Integer.rotateRight(v[b] xor v[c], 12)
            v[a] = v[a] + v[b] + y; v[d] = Integer.rotateRight(v[d] xor v[a], 8)
            v[c] = v[c] + v[d]; v[b] = Integer.rotateRight(v[b] xor v[c], 7)
        }
        for (r in 0 until 10) {
            val s = SIGMA[r]
            g(0, 4, 8, 12, m[s[0]], m[s[1]]); g(1, 5, 9, 13, m[s[2]], m[s[3]])
            g(2, 6, 10, 14, m[s[4]], m[s[5]]); g(3, 7, 11, 15, m[s[6]], m[s[7]])
            g(0, 5, 10, 15, m[s[8]], m[s[9]]); g(1, 6, 11, 12, m[s[10]], m[s[11]])
            g(2, 7, 8, 13, m[s[12]], m[s[13]]); g(3, 4, 9, 14, m[s[14]], m[s[15]])
        }
        for (i in 0 until 8) h[i] = h[i] xor v[i] xor v[i + 8]
    }

    // ---- ChaCha with extra xorshift words ----
    private fun qr(s: IntArray, a: Int, b: Int, c: Int, d: Int) {
        s[a] += s[b]; s[d] = Integer.rotateLeft(s[d] xor s[a], 16)
        s[c] += s[d]; s[b] = Integer.rotateLeft(s[b] xor s[c], 12)
        s[a] += s[b]; s[d] = Integer.rotateLeft(s[d] xor s[a], 8)
        s[c] += s[d]; s[b] = Integer.rotateLeft(s[b] xor s[c], 7)
    }

    private fun chachaBlock(key: ByteArray, lo: Int, hi: Int, counter: Long, rounds: Int): IntArray {
        val st = IntArray(16)
        st[0] = 0x61707865; st[1] = 0x3320646e; st[2] = 0x79622d32; st[3] = 0x6b206574
        for (i in 0 until 8) st[4 + i] = u32(key, i * 4)
        st[12] = counter.toInt(); st[13] = (counter ushr 32).toInt(); st[14] = lo; st[15] = hi
        val x = st.copyOf()
        var r = rounds
        while (r > 0) {
            qr(x, 0, 4, 8, 12); qr(x, 1, 5, 9, 13); qr(x, 2, 6, 10, 14); qr(x, 3, 7, 11, 15)
            qr(x, 0, 5, 10, 15); qr(x, 1, 6, 11, 12); qr(x, 2, 7, 8, 13); qr(x, 3, 4, 9, 14)
            r -= 2
        }
        for (i in 0 until 16) x[i] += st[i]
        return x
    }

    private fun xorshift(v: Int, fallback: Int): Int {
        var x = v
        x = x xor (x shl 13); x = x xor (x ushr 17); x = x xor (x shl 5)
        return if (x == 0) fallback else x
    }

    private fun decrypt(body: ByteArray, seed: Int, iv: ByteArray, field: Int): ByteArray {
        val rounds: Int
        val p4: Int
        when (field) {
            1 -> { rounds = 8; p4 = 0x10 }
            2 -> { rounds = 12; p4 = 8 }
            3 -> { rounds = 20; p4 = 4 }
            4 -> { rounds = 8; p4 = 1 }
            5 -> { rounds = 12; p4 = 1 }
            6 -> { rounds = 20; p4 = 1 }
            else -> throw IllegalArgumentException("crypt $field")
        }
        val key = blake2sKeyed(le(seed), iv)
        val lo = xxh32(iv, seed)
        var fallback = seed xor lo
        if (fallback == 0) fallback = if (seed != 0) seed else -1
        val out = ByteArray(body.size)
        var produced = 0
        var counter = 0L
        while (produced < body.size) {
            val w = ArrayList<Int>(p4 * 16)
            val first = chachaBlock(key, lo, seed, counter, rounds)
            for (x in first) w.add(x)
            if (p4 > 1) {
                var src = 0
                repeat(p4 * 4 - 4) { repeat(4) { w.add(xorshift(w[src++], fallback)) } }
            }
            var i = 0
            while (i < w.size * 4 && produced < body.size) {
                out[produced] = (body[produced].toInt() xor (w[i shr 2] ushr ((i and 3) * 8))).toByte()
                produced++; i++
            }
            counter++
        }
        return out
    }

    // ---- framed LZ4 ----
    private fun lz4Stream(d: ByteArray): ByteArray? {
        val out = java.io.ByteArrayOutputStream()
        var buf = ByteArray(0)
        var pos = 0
        while (pos + 2 <= d.size) {
            val n = (d[pos].toInt() and 0xFF) or ((d[pos + 1].toInt() and 0xFF) shl 8)
            if (n == 0 || pos + 2 + n > d.size) break
            val dictLen = minOf(buf.size, 65536)
            val block = lz4Block(d, pos + 2, pos + 2 + n, buf, buf.size - dictLen, dictLen) ?: return null
            out.write(block)
            buf = out.toByteArray()
            pos += 2 + n
        }
        return if (buf.isEmpty()) null else buf
    }

    private fun lz4Block(src: ByteArray, s0: Int, s1: Int, dict: ByteArray, dOff: Int, dLen: Int): ByteArray? {
        val o = java.io.ByteArrayOutputStream()
        val work = ArrayList<Byte>()
        for (i in 0 until dLen) work.add(dict[dOff + i])
        val base = work.size
        var p = s0
        while (p < s1) {
            val t = src[p++].toInt() and 0xFF
            var l = t shr 4
            if (l == 15) { while (true) { val b = src[p++].toInt() and 0xFF; l += b; if (b != 255) break } }
            for (i in 0 until l) work.add(src[p + i])
            p += l
            if (p >= s1) break
            val off = (src[p].toInt() and 0xFF) or ((src[p + 1].toInt() and 0xFF) shl 8); p += 2
            var m = t and 15
            if (m == 15) { while (true) { val b = src[p++].toInt() and 0xFF; m += b; if (b != 255) break } }
            m += 4
            if (off == 0 || off > work.size) return null
            for (i in 0 until m) work.add(work[work.size - off])
        }
        for (i in base until work.size) o.write(work[i].toInt())
        return o.toByteArray()
    }
}
