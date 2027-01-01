package com.furuarc.core.keys

import com.furuarc.core.script.siglus.SiglusCodec

/**
 * Recovers the SiglusEngine exe key from Scene.pck (without SiglusEngine.exe).
 *
 * The key (16 bytes) is not stored whole in the exe; it is assembled while the game runs. But every scene in Scene.pck is encrypted
 * with that key XOR (16-byte cycle, from the start of the blob), then the EASY table XOR, then LZSS. The start of each decrypted scene
 * has a fixed pattern that can be used as known plaintext:
 *  - byte 0..3  = blob size (packed size) -> key[0..3]
 *  - byte 7 = 0, 8 = 0xFF (LZSS flag), 9..12 = 84 00 00 00 (132-byte scene header), 15 = 0, 20 = 0, 21 = 0, 22 = 0xC2, 30 = 0
 * The remaining bytes (4, 13, 14) are found with an LZSS decoder "oracle": the correct key makes decompression finish exactly at the end of the blob.
 * The final result is verified on all scenes. Tested on three real Siglus games.
 *
 * That layout assumption (first group = 0xFF + literals) does NOT hold for every game: some compressors write bytes 11..12 as a
 * back-reference (10 00) and start with another flag byte. [find] therefore parses the LZSS stream of the 8 smallest scenes together and
 * branches only on the key bytes the parse needs (constraint search); the old method stays as a fallback.
 */
object SiglusKeys {
    class Result(val key: ByteArray, val verified: Int, val total: Int) {
        val ok get() = total > 0 && verified * 100 >= total * 95
    }

    private fun xorDec(s: ByteArray, key: ByteArray): ByteArray {
        val t = ByteArray(s.size)
        val easy = SiglusCodec.EASY
        for (i in s.indices) t[i] = (s[i].toInt() xor key[i and 15].toInt() xor easy[i and 255].toInt()).toByte()
        return t
    }

    /** (number of output bytes successfully decoded, finished exactly at the end of the blob?) */
    fun probe(src: ByteArray): Pair<Int, Boolean> {
        if (src.size < 9) return Pair(0, false)
        val org = (src[4].toLong() and 0xff) or ((src[5].toLong() and 0xff) shl 8) or ((src[6].toLong() and 0xff) shl 16) or ((src[7].toLong() and 0xff) shl 24)
        if (org <= 0L || org > 0x4000000L) return Pair(0, false)
        val out = ByteArray(org.toInt())
        var o = 0
        var si = 8
        val n = src.size
        while (o < out.size) {
            if (si >= n) return Pair(o, false)
            var fl = src[si++].toInt() and 0xff
            for (bit in 0 until 8) {
                if (o >= out.size) break
                if (fl and 1 != 0) {
                    if (si >= n) return Pair(o, false)
                    out[o++] = src[si++]
                } else {
                    if (si + 2 > n) return Pair(o, false)
                    val tok = (src[si].toInt() and 0xff) or ((src[si + 1].toInt() and 0xff) shl 8)
                    si += 2
                    val off = tok ushr 4
                    val len = (tok and 0xf) + 2
                    if (off == 0 || off > o) return Pair(o, false)
                    var st = o - off
                    for (j in 0 until len) { if (o >= out.size) break; out[o++] = out[st++] }
                }
                fl = fl ushr 1
            }
        }
        // some compressors leave 1 padding byte after the last group, so the end may be up to 2 bytes short
        return Pair(o, n - si in 0..2)
    }

    /** probe(xorDec(s, key)), through Rust when available (it does not build the output buffers). */
    private fun probeKey(s: ByteArray, key: ByteArray): Pair<Int, Boolean> =
        com.furuarc.core.nativecore.NativeKeys.siglusProbe(s, key, SiglusCodec.EASY) ?: probe(xorDec(s, key))

    private fun modeAt(blobs: List<ByteArray>, p: Int, known: Int): Int {
        val cnt = IntArray(256)
        var any = false
        for (s in blobs) {
            if (p >= s.size) continue
            any = true
            cnt[(s[p].toInt() xor SiglusCodec.EASY[p and 255].toInt() xor known) and 255]++
        }
        if (!any) return 0
        var best = 0
        for (v in 1..255) if (cnt[v] > cnt[best]) best = v
        return best
    }

    // ---------- parse-driven search (no assumption about how the original compressor laid out the first group) ----------

    private class St(var si: Int = 8, var o: Int = 0, var fl: Int = 0, var bit: Int = 8, var done: Boolean = false) {
        fun copy() = St(si, o, fl, bit, done)
    }

    private const val DONE = -1
    private const val FAIL = -2

    /** Parses the LZSS stream as far as the key allows. Returns DONE, FAIL, or the index (0..15) of the first unknown key byte it needs. */
    private fun advance(s: ByteArray, st: St, key: IntArray): Int {
        val n = s.size
        val easy = SiglusCodec.EASY
        while (true) {
            val si = st.si
            if (si >= n - 1) { st.done = true; return DONE }
            if (st.bit == 8) {
                val k = key[si and 15]
                if (k < 0) return si and 15
                st.fl = (s[si].toInt() xor easy[si and 255].toInt() xor k) and 255
                st.si = si + 1
                st.bit = 0
                continue
            }
            if (((st.fl shr st.bit) and 1) != 0) { st.si++; st.o++; st.bit++; continue }
            if (si + 2 > n) return FAIL
            val k0 = key[si and 15]
            if (k0 < 0) return si and 15
            val k1 = key[(si + 1) and 15]
            if (k1 < 0) return (si + 1) and 15
            val tok = ((s[si].toInt() xor easy[si and 255].toInt() xor k0) and 255) or
                (((s[si + 1].toInt() xor easy[(si + 1) and 255].toInt() xor k1) and 255) shl 8)
            val off = tok ushr 4
            if (off == 0 || off > st.o) return FAIL
            st.o += (tok and 15) + 2
            st.si = si + 2
            st.bit++
        }
    }

    private class Budget(var nodes: Int, val limit: Int, val cancelled: () -> Boolean)

    /**
     * Depth-first search over the unknown key bytes. All [scenes] must parse together (a wrong byte kills at least one of them),
     * and the most constrained needed byte is branched first. On success [key] holds the assignment (-1 = never needed).
     */
    private fun search(scenes: List<ByteArray>, key: IntArray, sts: List<St>, b: Budget): Boolean {
        if (++b.nodes > b.limit || b.cancelled()) return false
        var needs = 0
        for (i in scenes.indices) {
            val st = sts[i]
            if (st.done) continue
            val r = advance(scenes[i], st, key)
            if (r == FAIL) return false
            if (r >= 0) needs = needs or (1 shl r)
        }
        if (needs == 0) return true
        var bj = -1
        var bs: IntArray? = null
        for (j in 0 until 16) {
            if ((needs and (1 shl j)) == 0) continue
            val surv = ArrayList<Int>()
            for (v in 0..255) {
                key[j] = v
                var ok = true
                for (i in scenes.indices) {
                    if (sts[i].done) continue
                    if (advance(scenes[i], sts[i].copy(), key) == FAIL) { ok = false; break }
                }
                if (ok) surv.add(v)
            }
            key[j] = -1
            if (surv.isEmpty()) return false
            if (bs == null || surv.size < bs.size) { bj = j; bs = surv.toIntArray() }
        }
        val cands = bs ?: return false
        for (v in cands) {
            key[bj] = v
            if (search(scenes, key, sts.map { it.copy() }, b)) return true
            if (b.nodes > b.limit) break
        }
        key[bj] = -1
        return false
    }

    private fun verify(blobs: List<ByteArray>, key: ByteArray, cancelled: () -> Boolean): Int {
        var ok = 0
        for (s in blobs) {
            if (cancelled()) break
            if (probeKey(s, key).second) ok++
        }
        return ok
    }

    /** Tests a known key (for example from a key file) against the scenes. */
    fun check(all: List<ByteArray>, key: ByteArray, cancelled: () -> Boolean = { false }): Result? {
        val blobs = all.filter { it.size >= 32 }
        if (blobs.isEmpty() || key.size != 16) return null
        return Result(key, verify(blobs, key, cancelled), blobs.size)
    }

    /** [blobs] = raw (encrypted) scene blobs from Scene.pck. */
    fun find(all: List<ByteArray>, cancelled: () -> Boolean = { false }): Result? {
        val blobs = all.filter { it.size >= 32 }
        if (blobs.isEmpty()) return null
        val small = blobs.sortedBy { it.size }.take(8)
        var best: Result? = null
        // The first output bytes of every scene are the same (84 00 00 00 = 132-byte header), but how the compressor writes bytes 11..12
        // differs per game: as literals (00 00) or as a back-reference to the previous zero (10 00 = offset 1, length 2, or longer runs).
        val hyps = ArrayList<IntArray>()
        hyps.add(intArrayOf(0x10, 0)); hyps.add(intArrayOf(0, 0))
        for (a in 0x11..0x1f) hyps.add(intArrayOf(a, 0))
        for (h in hyps) {
            if (cancelled()) return null
            val key = IntArray(16) { -1 }
            for (j in 0 until 4) {
                val cnt = IntArray(256)
                for (s in blobs) cnt[(s[j].toInt() xor SiglusCodec.EASY[j].toInt() xor ((s.size ushr (8 * j)) and 255)) and 255]++
                var b = 0
                for (v in 1..255) if (cnt[v] > cnt[b]) b = v
                key[j] = b
            }
            key[7] = modeAt(blobs, 7, 0)
            key[9] = modeAt(blobs, 9, 0x84)
            key[10] = modeAt(blobs, 10, 0)
            key[11] = modeAt(blobs, 11, h[0])
            key[12] = modeAt(blobs, 12, h[1])
            val st = small.map { St() }
            val found = com.furuarc.core.nativecore.NativeKeys.siglusSearch(small, key, SiglusCodec.EASY, 150000)
                ?: search(small, key, st, Budget(0, 150000, cancelled))
            if (!found) continue
            // key bytes 4..6 (original size) normally get fixed while parsing; if not, derive them from the output size
            for (j in 4..6) if (key[j] < 0) {
                val t = St()
                advance(small[0], t, key)
                key[j] = (small[0][j].toInt() xor SiglusCodec.EASY[j].toInt() xor ((t.o ushr (8 * (j - 4))) and 255)) and 255
            }
            val kb = ByteArray(16) { (if (key[it] < 0) 0 else key[it]).toByte() }
            val ok = verify(blobs, kb, cancelled)
            val r = Result(kb, ok, blobs.size)
            if (best == null || r.verified > best.verified) best = r
            if (r.ok) return r
        }
        val legacy = findLegacy(all, cancelled)
        if (legacy != null && (best == null || legacy.verified > best.verified)) best = legacy
        return best
    }

    /** Old assumption-based search (first LZSS group = 0xFF flag + 84 00 00 00 literals). Fallback only. */
    private fun findLegacy(all: List<ByteArray>, cancelled: () -> Boolean): Result? {
        val blobs = all.filter { it.size >= 32 }
        if (blobs.isEmpty()) return null
        val key = ByteArray(16)
        for (j in 0 until 4) {
            val cnt = IntArray(256)
            for (s in blobs) cnt[(s[j].toInt() xor SiglusCodec.EASY[j].toInt() xor ((s.size ushr (8 * j)) and 255)) and 255]++
            var best = 0
            for (v in 1..255) if (cnt[v] > cnt[best]) best = v
            key[j] = best.toByte()
        }
        val known = listOf(21 to 0, 22 to 0xc2, 7 to 0, 8 to 0xff, 9 to 0x84, 10 to 0, 11 to 0, 12 to 0, 15 to 0, 20 to 0, 30 to 0)
        for ((p, pt) in known) key[p and 15] = modeAt(blobs, p, pt).toByte()

        val small = blobs.sortedBy { it.size }.take(8)
        fun score(): Long {
            var sc = 0L
            for (s in small) { val r = probeKey(s, key); sc += (if (r.second) 100000L else 0L) + r.first }
            return sc
        }
        var best = score()
        val full = small.size * 100000L
        for (round in 0 until 3) {
            for (j in intArrayOf(13, 14, 4)) {
                if (cancelled()) return null
                var bv = key[j]
                for (v in 0..255) {
                    key[j] = v.toByte()
                    val s = score()
                    if (s > best) { best = s; bv = v.toByte() }
                }
                key[j] = bv
            }
            if (best >= full) break
        }
        if (best < full) {
            // fallback: search byte 13 and 14 as a pair on the smallest scene
            val one = small[0]
            var bestOne = -1
            var b13 = key[13]; var b14 = key[14]
            for (a in 0..255) {
                if (cancelled()) return null
                for (b in 0..255) {
                    key[13] = a.toByte(); key[14] = b.toByte()
                    val r = probeKey(one, key)
                    val s = (if (r.second) 1_000_000 else 0) + r.first
                    if (s > bestOne) { bestOne = s; b13 = a.toByte(); b14 = b.toByte() }
                }
            }
            key[13] = b13; key[14] = b14
        }
        var ok = 0
        for (s in blobs) if (probeKey(s, key).second) ok++
        return Result(key, ok, blobs.size)
    }
}
