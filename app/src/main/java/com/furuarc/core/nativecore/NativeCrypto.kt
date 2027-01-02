package com.furuarc.core.nativecore

/**
 * JNI functions of the "crypto" domain (Rust file: rust/furuarc_core/src/nativecore/exports_crypto.rs).
 * Pattern (see 04_KONVENSI_TEKNIS.md): a private `external` function named n + CamelCase name + a public wrapper that checks [NativeCore.on],
 * catches Throwable, calls ErrorLog.nativeFallback and returns null/false so the Kotlin twin runs.
 * The shared library is loaded by [NativeCore.available]; always go through NativeCore.on() first.
 */
object NativeCrypto {
    @JvmStatic private external fun nUnityDecode(src: ByteArray, off: Int, len: Int, outSize: Int, kind: Int): ByteArray?

    /** kind 0 = LZMA, 1 = LZ4; null = run the Kotlin code. */
    fun unityDecode(src: ByteArray, off: Int, len: Int, outSize: Int, kind: Int): ByteArray? {
        if (!NativeCore.on()) return null
        return try {
            nUnityDecode(src, off, len, outSize, kind)?.takeIf { it.size == outSize }
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("unityDecode", t); null }
    }
    @JvmStatic private external fun nLzsCompress(text: ByteArray): ByteArray?
    @JvmStatic private external fun nLzsDecompress(src: ByteArray): ByteArray?

    /** null = run the Kotlin code. */
    fun lzsCompress(input: String): String? {
        if (!NativeCore.on()) return null
        return try {
            val b = ByteArray(input.length * 2)
            for (i in input.indices) { b[2 * i] = input[i].code.toByte(); b[2 * i + 1] = (input[i].code shr 8).toByte() }
            nLzsCompress(b)?.let { String(it, Charsets.US_ASCII) }
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("lzsCompress", t); null }
    }

    /** [s] must not be empty; null = run the Kotlin code. */
    fun lzsDecompress(s: String): String? {
        if (!NativeCore.on()) return null
        return try {
            val r = nLzsDecompress(ByteArray(s.length) { if (s[it].code < 128) s[it].code.toByte() else 0 })
            r?.let { String(CharArray(it.size / 2) { i -> ((it[2 * i].toInt() and 255) or ((it[2 * i + 1].toInt() and 255) shl 8)).toChar() }) }
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("lzsDecompress", t); null }
    }
    @JvmStatic private external fun nBlowfishBlocks(key: ByteArray, buf: ByteArray, off: Int, len: Int, le: Boolean, dec: Boolean): Boolean

    /** In place; false = nothing changed, the caller runs its Kotlin loop. */
    fun blowfishBlocks(key: ByteArray, buf: ByteArray, off: Int, len: Int, le: Boolean, dec: Boolean): Boolean {
        if (!NativeCore.on()) return false
        return try {
            nBlowfishBlocks(key, buf, off, len, le, dec)
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("blowfishBlocks", t); false }
    }

    @JvmStatic private external fun nB64Encode(src: ByteArray): ByteArray?
    @JvmStatic private external fun nB64Decode(src: ByteArray): ByteArray?
    @JvmStatic private external fun nHexFind(buf: ByteArray, len: Int, pat: ByteArray): Int

    /** null = run the Kotlin code. */
    fun base64Encode(b: ByteArray): String? {
        if (!NativeCore.on()) return null
        return try {
            nB64Encode(b)?.let { String(it, Charsets.US_ASCII) }
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("base64Encode", t); null }
    }

    /** null = run the Kotlin code (which also returns null for invalid input). */
    fun base64Decode(s: String): ByteArray? {
        if (!NativeCore.on()) return null
        return try {
            nB64Decode(ByteArray(s.length) { if (s[it].code < 128) s[it].code.toByte() else -1 })
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("base64Decode", t); null }
    }

    /** First match of [pat] in buf[0 until len]; -1 = not found, -2 = run the Kotlin code. */
    fun hexFind(buf: ByteArray, len: Int, pat: ByteArray): Int {
        if (!NativeCore.on()) return -2
        return try {
            nHexFind(buf, len, pat)
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("hexFind", t); -2 }
    }
}
