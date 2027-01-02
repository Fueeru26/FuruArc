package com.furuarc.core.nativecore

import com.furuarc.core.log.ErrorLog

/**
 * Bridge to the Rust core (rust/furuarc_core, built as libfuruarc_core.so). Each function here has a Kotlin twin in the code that
 * calls it: when the library is missing (a build without it), too old, or a call returns null / false, the caller runs the Kotlin code.
 * Only the CPU-heavy inner loops live in Rust; files, streams, options and errors stay in Kotlin.
 */
object NativeCore {
    private const val API = 9

    /** Switch for tests and for comparing speed: false = always use the Kotlin code. */
    @Volatile var enabled = true

    val available: Boolean by lazy {
        try {
            System.loadLibrary("furuarc_core")
            nVersion() == API
        } catch (t: Throwable) {
            ErrorLog.nativeFallback("library load", t)
            false
        }
    }

    fun on(): Boolean = enabled && available

    @JvmStatic private external fun nVersion(): Int
    @JvmStatic private external fun nCxCreate(ecb: IntArray): Long
    @JvmStatic private external fun nCxDecode(handle: Long, hash: Long, offset: Long, buf: ByteArray, at: Int, len: Int): Boolean
    @JvmStatic private external fun nLzUnpack(data: ByteArray, start: Int, minCount: Int, lit: Int, pad: Boolean, unit: Int, expect: Long): ByteArray?
    @JvmStatic private external fun nXorCycle(data: ByteArray, code: ByteArray, start: Int): Boolean
    @JvmStatic private external fun nLzssUnpack(src: ByteArray): ByteArray?
    @JvmStatic private external fun nLzssPack(src: ByteArray): ByteArray?
    @JvmStatic private external fun nGameClassify(names: ByteArray): ByteArray?
    @JvmStatic private external fun nGameSignature(hashes: IntArray, sizes: LongArray, mtimes: LongArray, out: LongArray): Boolean
    @JvmStatic private external fun nTlgDecode(data: ByteArray, version: Int, dataOffset: Int, w: Int, h: Int, colors: Int): ByteArray?
    @JvmStatic private external fun nG00Pack(sym: IntArray, unitSize: Int, minCount: Int, minLen: Int): ByteArray?

    /** A cxdec decoder for the 1024-int control block; 0 = not available. */
    fun cxCreate(ecb: IntArray): Long = if (on()) try { nCxCreate(ecb) } catch (t: Throwable) { ErrorLog.nativeFallback("cxCreate", t); 0L } else 0L

    /** In-place cxdec XOR of buf[at, at+len) (file offset [offset], key hash [hash]). False = not done, nothing changed. */
    fun cxDecode(handle: Long, hash: Long, offset: Long, buf: ByteArray, at: Int, len: Int): Boolean =
        handle != 0L && on() && try { nCxDecode(handle, hash, offset, buf, at, len) } catch (t: Throwable) { ErrorLog.nativeFallback("cxDecode", t); false }

    /** LZ-decoded body of a G00 block, or null (invalid data or no native library: use the Kotlin reader, which reports the error). */
    fun lzUnpack(data: ByteArray, start: Int, minCount: Int, lit: Int, pad: Boolean, unit: Int, expect: Long): ByteArray? =
        if (on()) try { nLzUnpack(data, start, minCount, lit, pad, unit, expect) } catch (t: Throwable) { ErrorLog.nativeFallback("lzUnpack", t); null } else null

    /** G00 LZ body for [sym] (one symbol per unit; [unitSize] 1 or 3 bytes per literal), or null. */
    fun g00Pack(sym: IntArray, unitSize: Int, minCount: Int, minLen: Int): ByteArray? =
        if (on()) try { nG00Pack(sym, unitSize, minCount, minLen) } catch (t: Throwable) { ErrorLog.nativeFallback("g00Pack", t); null } else null

    /** In-place cyclic XOR of [data] with [code] from key position [start]. False = not done, nothing changed. */
    fun xorCycle(data: ByteArray, code: ByteArray, start: Int): Boolean =
        on() && code.isNotEmpty() && try { nXorCycle(data, code, start) } catch (t: Throwable) { ErrorLog.nativeFallback("xorCycle", t); false }

    /** Siglus LZSS reader; null = invalid data or no native library (the Kotlin reader then reports the error). */
    fun lzssUnpack(src: ByteArray): ByteArray? =
        if (on()) try { nLzssUnpack(src) } catch (t: Throwable) { ErrorLog.nativeFallback("lzssUnpack", t); null } else null

    /** Siglus LZSS writer (same bytes as the Kotlin writer), or null. */
    fun lzssPack(src: ByteArray): ByteArray? =
        if (on()) try { nLzssPack(src) } catch (t: Throwable) { ErrorLog.nativeFallback("lzssPack", t); null } else null

    /** Game Assets: one code byte per path (0xFF none, else kind | 0x10 encrypted | 0x20 special), or null (use the Kotlin rules). */
    fun gameClassify(paths: List<String>): ByteArray? {
        if (paths.isEmpty() || !on()) return null
        return try {
            val sb = StringBuilder()
            for ((i, p) in paths.withIndex()) {
                if (p.indexOf('\u0000') >= 0) return null
                if (i > 0) sb.append('\u0000')
                sb.append(p)
            }
            val r = nGameClassify(sb.toString().toByteArray(Charsets.UTF_8))
            if (r != null && r.size == paths.size) r else null
        } catch (t: Throwable) { ErrorLog.nativeFallback("gameClassify", t); null }
    }

    /** Folder signature from the parts (String.hashCode of each path, size, modification time), or null. */
    fun gameSignature(hashes: IntArray, sizes: LongArray, mtimes: LongArray): Long? {
        if (!on()) return null
        return try {
            val out = LongArray(1)
            if (nGameSignature(hashes, sizes, mtimes, out)) out[0] else null
        } catch (t: Throwable) { ErrorLog.nativeFallback("gameSignature", t); null }
    }

    /** RGBA pixels of a TLG5 / TLG6 image (header already read by Kotlin), or null (invalid data or no native library: Kotlin decodes and reports). */
    fun tlgDecode(data: ByteArray, version: Int, dataOffset: Int, w: Int, h: Int, colors: Int): ByteArray? {
        if (!on()) return null
        return try {
            val r = nTlgDecode(data, version, dataOffset, w, h, colors)
            if (r != null && r.size == w * h * 4) r else null
        } catch (t: Throwable) { ErrorLog.nativeFallback("tlgDecode", t); null }
    }
}
