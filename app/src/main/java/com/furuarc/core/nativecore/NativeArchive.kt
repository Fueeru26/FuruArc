package com.furuarc.core.nativecore

/**
 * JNI functions of the "archive" domain (Rust file: rust/furuarc_core/src/nativecore/exports_archive.rs).
 * Pattern (see 04_KONVENSI_TEKNIS.md): a private `external` function named n + CamelCase name + a public wrapper that checks [NativeCore.on],
 * catches Throwable, calls ErrorLog.nativeFallback and returns null/false so the Kotlin twin runs.
 * The shared library is loaded by [NativeCore.available]; always go through NativeCore.on() first.
 */
object NativeArchive {
    @JvmStatic private external fun nAgeLzss(src: ByteArray, off: Int, n: Int): ByteArray?
    @JvmStatic private external fun nLzwDecode(src: ByteArray): ByteArray?
    @JvmStatic private external fun nRgssXor(buf: ByteArray, n: Int, key: Int): Long
    @JvmStatic private external fun nRotr4(buf: ByteArray, off: Int, len: Int): Boolean

    // null / -1 / false = run the Kotlin code.

    fun ageLzss(src: ByteArray, off: Int, n: Int): ByteArray? {
        if (!NativeCore.on()) return null
        return try {
            nAgeLzss(src, off, n)
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("ageLzss", t); null }
    }

    fun lzwDecode(src: ByteArray): ByteArray? {
        if (!NativeCore.on()) return null
        return try {
            nLzwDecode(src)
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("lzwDecode", t); null }
    }

    fun rgssXor(buf: ByteArray, n: Int, key: Int): Long {
        if (!NativeCore.on()) return -1L
        return try {
            nRgssXor(buf, n, key)
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("rgssXor", t); -1L }
    }

    fun rotr4(buf: ByteArray, off: Int, len: Int): Boolean {
        if (!NativeCore.on()) return false
        return try {
            nRotr4(buf, off, len)
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("rotr4", t); false }
    }

    @JvmStatic private external fun nXorRange(buf: ByteArray, n: Int, key: ByteArray, start: Int): Boolean
    @JvmStatic private external fun nXorSum(buf: ByteArray, off: Int, len: Int): Long
    @JvmStatic private external fun nMurmur2(buf: ByteArray, off: Int, len: Int): Long

    fun xorRange(buf: ByteArray, n: Int, key: ByteArray, start: Int): Boolean {
        if (!NativeCore.on()) return false
        return try {
            nXorRange(buf, n, key, start)
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("xorRange", t); false }
    }

    fun xorSum(buf: ByteArray, off: Int, len: Int): Long {
        if (!NativeCore.on()) return -1L
        return try {
            nXorSum(buf, off, len)
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("xorSum", t); -1L }
    }

    fun murmur2(buf: ByteArray, off: Int, len: Int): Long {
        if (!NativeCore.on()) return -1L
        return try {
            nMurmur2(buf, off, len)
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("murmur2", t); -1L }
    }
}
