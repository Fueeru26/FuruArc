package com.furuarc.core.kirikiri

import com.furuarc.core.nativecore.NativeCore
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

/**
 * KiriKiri "cxdec" extraction filter, the scheme many games ship as `xp3filter.tjs` (a TJS script that calls
 * `Storages.setXP3ArchiveExtractionFilter`). Per file, the key stream comes from the file's Adler-32 (stored in the XP3 index):
 * a small program ("xcode") is generated from a seed with a fixed pseudo-random recipe and run on the hash; its results select
 * two bytes to XOR and one byte that is XOR-ed over everything. The only per-game data is the 4096-byte "encryption control
 * block" that is written as a byte array in the script; [fromTjs] reads it from the script text. Pure Kotlin.
 *
 * This is a port of the algorithm of the script it was written against; a script that builds its xcode differently is not covered.
 */
class CxDec private constructor(private val ecb: IntArray) {
    private class XCode {
        val op = IntArray(160)
        val v = IntArray(160)
        var n = 0
        var cnt = 9 // "xcode[0]": byte budget counter of the recipe (limit 128)
    }

    private val cache = ConcurrentHashMap<Int, XCode>()

    /** Handle of the Rust twin of this decoder (0 = none: the Kotlin code below is used). */
    private val nat: Long = NativeCore.cxCreate(ecb)

    private class Builder(val ecb: IntArray, var seed: Int) {
        fun rand(): Int {
            val s = seed
            seed = 1103515245 * s + 12345
            return seed xor (s shl 16) xor (s ushr 16)
        }

        fun mod(m: Int): Int = ((rand().toLong() and 0xFFFFFFFFL) % m).toInt()

        fun push(x: XCode, n: Int, op: Int, value: Int = 0): Boolean {
            x.cnt += n
            if (x.cnt > 128) return false
            x.op[x.n] = op; x.v[x.n] = value; x.n++
            return true
        }

        fun first(x: XCode): Boolean {
            when (mod(3)) {
                0 -> {
                    x.cnt += 7
                    if (x.cnt > 128) return false
                    return push(x, 4, OP_MOV_VAL, ecb[rand() and 0x3ff])
                }
                1 -> {
                    if (++x.cnt > 128) return false
                    return push(x, 4, OP_MOV_VAL, rand())
                }
                else -> return push(x, 2, OP_LOAD_ARG)
            }
        }

        fun stage0(x: XCode, st: Int): Boolean {
            val stage = st - 1
            if (stage == 0) return first(x)
            if (rand() and 1 != 0) { if (!stage1(x, stage)) return false } else { if (!stage0(x, stage)) return false }
            when (rand() and 7) {
                3 -> return push(x, 2, OP_NOT)
                4 -> return push(x, 1, OP_DEC)
                6 -> {
                    if (++x.cnt > 128) return false
                    return push(x, 4, OP_XOR_VAL, rand())
                }
                7 -> {
                    if (rand() and 1 != 0) {
                        if (++x.cnt > 128) return false
                        return push(x, 4, OP_ADD_VAL, rand())
                    }
                    if (++x.cnt > 128) return false
                    return push(x, 4, OP_SUB_VAL, rand())
                }
                2 -> return push(x, 1, OP_INC)
                0 -> return push(x, 2, OP_NEG)
                5 -> return push(x, 1 + 2 + 6 + 5 + 2 + 2 + 2 + 1, OP_INTERLACE)
                1 -> return push(x, 1 + 4 + 1 + 4 + 3, OP_TABLE)
            }
            return true
        }

        fun stage1(x: XCode, st: Int): Boolean {
            val stage = st - 1
            if (stage == 0) return first(x)
            if (!push(x, 1, OP_PUSH)) return false
            if (rand() and 1 != 0) { if (!stage1(x, stage)) return false } else { if (!stage0(x, stage)) return false }
            if (!push(x, 2, OP_MOV_REG)) return false
            if (rand() and 1 != 0) { if (!stage1(x, stage)) return false } else { if (!stage0(x, stage)) return false }
            when (mod(6)) {
                0 -> if (!push(x, 2, OP_SUB_REG)) return false
                5 -> if (!push(x, 2, OP_ADD_REG)) return false
                2 -> if (!push(x, 1 + 2 + 3 + 2 + 1, OP_SHL_REG)) return false
                3 -> if (!push(x, 3, OP_IMUL_REG)) return false
                4 -> if (!push(x, 2, OP_NEG) || !push(x, 2, OP_ADD_REG)) return false
                1 -> if (!push(x, 1 + 2 + 3 + 2 + 1, OP_SHR_REG)) return false
            }
            return push(x, 1, OP_POP)
        }

        fun build(): XCode {
            var x = XCode()
            for (stage in 5 downTo 1) {
                x = XCode()
                if (stage1(x, stage) && x.cnt + 5 + 1 <= 128) break
            }
            return x
        }
    }

    private fun exec(x: XCode, arg: Int): Int {
        var reg = 0
        var reg2 = 0
        val st = IntArray(64)
        var sp = 0
        for (i in 0 until x.n) {
            when (x.op[i]) {
                OP_MOV_VAL -> reg = x.v[i]
                OP_LOAD_ARG -> reg = arg
                OP_MOV_REG -> reg2 = reg
                OP_NOT -> reg = reg.inv()
                OP_NEG -> reg = -reg
                OP_INC -> reg++
                OP_DEC -> reg--
                OP_ADD_VAL -> reg += x.v[i]
                OP_SUB_VAL -> reg -= x.v[i]
                OP_XOR_VAL -> reg = reg xor x.v[i]
                OP_ADD_REG -> reg += reg2
                OP_SUB_REG -> reg -= reg2
                OP_PUSH -> st[sp++] = reg2
                OP_POP -> reg2 = st[--sp]
                OP_SHR_REG -> reg = reg ushr (reg2 and 0xF)
                OP_SHL_REG -> reg = reg shl (reg2 and 0xF)
                OP_IMUL_REG -> reg *= reg2
                OP_TABLE -> reg = ecb[reg and 0x3ff]
                OP_INTERLACE -> reg = ((reg and 0xAAAAAAAA.toInt()) ushr 1) or ((reg and 0x55555555) shl 1)
            }
        }
        return reg
    }

    /** XORs [len] bytes of [buf] (from [at]) that sit at [offset] in the file, using the keys of [hash] (a 32-bit value, unsigned). */
    private fun decodeBlock(hash: Long, offset: Long, buf: ByteArray, at: Int, len: Int) {
        val idx = (hash and 0x7f).toInt()
        val h = (hash shr 7).toInt()
        val x = cache.getOrPut(idx) { Builder(ecb, idx).build() }
        val r0 = exec(x, h)
        val r1 = exec(x, h.inv())
        val key8 = (r0 shr 8) and 0xFF
        val key9 = (r0 shr 16) and 0xFF
        var key10 = r0 and 0xFF
        val key1 = r1 ushr 16
        var key2 = r1 and 0xFFFF
        if (key1 == key2) key2++
        if (key10 == 0) key10 = 1
        if (key2 >= offset && key2 < offset + len) buf[at + (key2 - offset).toInt()] = (buf[at + (key2 - offset).toInt()].toInt() xor key9).toByte()
        if (key1 >= offset && key1 < offset + len) buf[at + (key1 - offset).toInt()] = (buf[at + (key1 - offset).toInt()].toInt() xor key8).toByte()
        for (i in at until at + len) buf[i] = (buf[i].toInt() xor key10).toByte()
    }

    /** Decrypts [len] bytes of [buf] (from index [at]) that are the bytes from file offset [offset] on; [hash] = the file's Adler-32. */
    fun decode(hash: Long, offset: Long, buf: ByteArray, at: Int, len: Int) {
        if (NativeCore.cxDecode(nat, hash, offset, buf, at, len)) return
        var off = offset
        var p = at
        var rest = len
        val boundary = (hash and 0x2B2) + 0x2E6
        if (off < boundary) {
            val d = minOf(rest.toLong(), boundary - off).toInt()
            decodeBlock(hash, off, buf, p, d)
            off += d; p += d; rest -= d
        }
        if (rest > 0) decodeBlock(((hash shr 16) xor hash) and 0xFFFFFFFFL, off, buf, p, rest)
    }

    companion object {
        private const val OP_MOV_VAL = 0
        private const val OP_MOV_REG = 1
        private const val OP_NOT = 2
        private const val OP_NEG = 3
        private const val OP_INC = 4
        private const val OP_DEC = 5
        private const val OP_ADD_VAL = 6
        private const val OP_SUB_VAL = 7
        private const val OP_XOR_VAL = 8
        private const val OP_ADD_REG = 9
        private const val OP_SUB_REG = 10
        private const val OP_PUSH = 11
        private const val OP_POP = 12
        private const val OP_SHR_REG = 13
        private const val OP_SHL_REG = 14
        private const val OP_IMUL_REG = 15
        private const val OP_LOAD_ARG = 16
        private const val OP_INTERLACE = 79
        private const val OP_TABLE = 80

        /** The 4096-byte control block of a script: the first `[ ... ]` after "tempBlock" with exactly 4096 hex numbers. Null if there is none. */
        fun fromTjs(text: String): CxDec? {
            val k = text.indexOf("tempBlock")
            if (k < 0) return null
            val a = text.indexOf('[', k)
            val b = if (a < 0) -1 else text.indexOf(']', a)
            if (a < 0 || b < 0) return null
            val bytes = IntArray(4096)
            var n = 0
            val re = Regex("0[xX]([0-9A-Fa-f]{1,2})")
            for (m in re.findAll(text.substring(a, b))) {
                if (n >= 4096) return null
                bytes[n++] = m.groupValues[1].toInt(16)
            }
            if (n != 4096) return null
            val ecb = IntArray(1024) { bytes[it * 4] or (bytes[it * 4 + 1] shl 8) or (bytes[it * 4 + 2] shl 16) or (bytes[it * 4 + 3] shl 24) }
            return CxDec(ecb)
        }

        private val loaded = ConcurrentHashMap<String, CxDec>()

        /** Reads and caches the filter script at [path] (a copy kept by the app). */
        fun load(path: String): CxDec {
            val f = java.io.File(path)
            val key = path + "|" + f.length() + "|" + f.lastModified()
            loaded[key]?.let { return it }
            val text = try { String(f.readBytes(), Charsets.ISO_8859_1) } catch (e: Exception) { throw IOException("xp3filter.tjs tidak bisa dibaca") }
            val cx = fromTjs(text) ?: throw IOException("File ini bukan xp3filter.tjs yang dikenal (blok kontrol enkripsi 4096 byte tidak ditemukan)")
            loaded[key] = cx
            return cx
        }
    }
}
