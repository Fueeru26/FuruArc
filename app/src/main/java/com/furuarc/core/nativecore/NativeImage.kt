package com.furuarc.core.nativecore

import com.furuarc.core.log.ErrorLog

/**
 * JNI functions of the "image" domain (Rust file: rust/furuarc_core/src/nativecore/exports_image.rs).
 * Pattern (see 04_KONVENSI_TEKNIS.md): a private `external` function named n + CamelCase name + a public wrapper that checks [NativeCore.on],
 * catches Throwable, calls ErrorLog.nativeFallback and returns null/false so the Kotlin twin runs.
 * The shared library is loaded by [NativeCore.available]; always go through NativeCore.on() first.
 */
object NativeImage {
    @JvmStatic private external fun nHgUnpack(data: ByteArray, ctl: ByteArray, w: Int, h: Int, px: Int): ByteArray?

    /** HG-2/HG-3 BGR(A) buffer plus one flag byte (1 = 4-byte aligned rows), or null (Kotlin decodes and reports the error). */
    fun hgUnpack(data: ByteArray, ctl: ByteArray, w: Int, h: Int, px: Int): ByteArray? {
        if (!NativeCore.on()) return null
        return try {
            val r = nHgUnpack(data, ctl, w, h, px)
            if (r != null && r.size > 1) r else null
        } catch (t: Throwable) { ErrorLog.nativeFallback("hgUnpack", t); null }
    }

    @JvmStatic private external fun nEriDecode(
        data: ByteArray, start: Int, arch: Int, w: Int, h: Int, bpp: Int, channels: Int, formatType: Int, degree: Int, flip: Int
    ): ByteArray?

    /** ERI lossless line buffer ([size] bytes), or null (Kotlin decodes and reports the error). */
    fun eriDecode(
        data: ByteArray, start: Int, arch: Int, w: Int, h: Int, bpp: Int, channels: Int, formatType: Int, degree: Int, flip: Boolean, size: Int
    ): ByteArray? {
        if (!NativeCore.on()) return null
        return try {
            val r = nEriDecode(data, start, arch, w, h, bpp, channels, formatType, degree, if (flip) 1 else 0)
            if (r != null && r.size == size) r else null
        } catch (t: Throwable) { ErrorLog.nativeFallback("eriDecode", t); null }
    }

    @JvmStatic private external fun nMajiroUnpack(data: ByteArray, start: Int, w: Int, h: Int, rct: Int): ByteArray?
    @JvmStatic private external fun nPngPixels(
        raw: ByteArray, w: Int, h: Int, depth: Int, ctype: Int, interlace: Int, pal: ByteArray, trns: ByteArray
    ): ByteArray?

    /** Majiro RCT (BGR24) or RC8 (palette indices) body, or null (Kotlin decodes and reports the error). */
    fun majiroUnpack(data: ByteArray, start: Int, w: Int, h: Int, rct: Boolean): ByteArray? {
        if (!NativeCore.on()) return null
        return try {
            val r = nMajiroUnpack(data, start, w, h, if (rct) 1 else 0)
            if (r != null && r.size == w * h * (if (rct) 3 else 1)) r else null
        } catch (t: Throwable) { ErrorLog.nativeFallback("majiroUnpack", t); null }
    }

    /** RGBA of an inflated PNG frame, or null (Kotlin converts and reports the error). */
    fun pngPixels(raw: ByteArray, w: Int, h: Int, depth: Int, ctype: Int, interlace: Int, pal: ByteArray?, trns: ByteArray?): ByteArray? {
        if (!NativeCore.on()) return null
        return try {
            val r = nPngPixels(raw, w, h, depth, ctype, interlace, pal ?: ByteArray(0), trns ?: ByteArray(0))
            if (r != null && r.size == w * h * 4) r else null
        } catch (t: Throwable) { ErrorLog.nativeFallback("pngPixels", t); null }
    }

    @JvmStatic private external fun nTlg5(rgba: ByteArray, w: Int, h: Int, colors: Int): ByteArray?
    @JvmStatic private external fun nPgdPack(data: ByteArray): ByteArray?

    /** A whole TLG5 file (same bytes as the Kotlin writer), or null. */
    fun tlg5(rgba: ByteArray, w: Int, h: Int, colors: Int): ByteArray? =
        if (NativeCore.on()) try { nTlg5(rgba, w, h, colors) } catch (t: Throwable) { ErrorLog.nativeFallback("tlg5", t); null } else null

    /** PGD 'GE' LZ body (same bytes as the Kotlin writer), or null. */
    fun pgdPack(data: ByteArray): ByteArray? =
        if (NativeCore.on()) try { nPgdPack(data) } catch (t: Throwable) { ErrorLog.nativeFallback("pgdPack", t); null } else null

    @JvmStatic private external fun nNemesisDecode(data: ByteArray, off: Int, len: Int, outLen: Int): ByteArray?
    @JvmStatic private external fun nBshfDecrypt(buf: ByteArray, len: Int, key: ByteArray): Boolean

    /** ERISA-N output (may be shorter than [outLen]), or null = run the Kotlin code. */
    fun nemesisDecode(data: ByteArray, off: Int, len: Int, outLen: Int): ByteArray? =
        if (NativeCore.on()) try { nNemesisDecode(data, off, len, outLen)?.takeIf { it.size <= outLen } } catch (t: Throwable) { ErrorLog.nativeFallback("nemesisDecode", t); null } else null

    /** true = [buf] was decrypted in place. */
    fun bshfDecrypt(buf: ByteArray, len: Int, key: ByteArray): Boolean =
        NativeCore.on() && try { nBshfDecrypt(buf, len, key) } catch (t: Throwable) { ErrorLog.nativeFallback("bshfDecrypt", t); false }
}
