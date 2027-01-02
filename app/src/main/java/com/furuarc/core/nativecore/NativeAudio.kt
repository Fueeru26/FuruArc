package com.furuarc.core.nativecore

/**
 * JNI functions of the "audio" domain (Rust file: rust/furuarc_core/src/nativecore/exports_audio.rs).
 * Pattern (see 04_KONVENSI_TEKNIS.md): a private `external` function named n + CamelCase name + a public wrapper that checks [NativeCore.on],
 * catches Throwable, calls ErrorLog.nativeFallback and returns null/false so the Kotlin twin runs.
 * The shared library is loaded by [NativeCore.available]; always go through NativeCore.on() first.
 */
object NativeAudio {
    @JvmStatic private external fun nNwaDecode(data: ByteArray, channels: Int, bps: Int, comp: Int, rle: Boolean, blocks: Int, samples: Int, blockSize: Int, finalSize: Int): ByteArray?

    /** PCM16 LE, or null = run the Kotlin code. */
    fun nwaDecode(data: ByteArray, channels: Int, bps: Int, comp: Int, rle: Boolean, blocks: Int, samples: Int, blockSize: Int, finalSize: Int): ByteArray? {
        if (!NativeCore.on()) return null
        return try {
            nNwaDecode(data, channels, bps, comp, rle, blocks, samples, blockSize, finalSize)?.takeIf { it.size == samples * 2 }
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("nwaDecode", t); null }
    }

    @JvmStatic private external fun nFlacFrame(left: IntArray, right: IntArray?, n: Int, frameNo: Long): ByteArray?

    /** One complete FLAC frame for the first [n] samples, or null = run the Kotlin code. */
    fun flacFrame(left: IntArray, right: IntArray?, n: Int, frameNo: Long): ByteArray? {
        if (!NativeCore.on()) return null
        return try {
            nFlacFrame(left, right, n, frameNo)?.takeIf { it.isNotEmpty() }
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("flacFrame", t); null }
    }

    @JvmStatic private external fun nMioDecode(data: ByteArray, info: IntArray, chunks: IntArray, outLen: Int): ByteArray?

    /** MIO PCM16 LE; [info] = transformation, architecture, channels, bps, subband; null = run the Kotlin code. */
    fun mioDecode(data: ByteArray, info: IntArray, chunks: IntArray, outLen: Int): ByteArray? {
        if (!NativeCore.on()) return null
        return try {
            nMioDecode(data, info, chunks, outLen)?.takeIf { it.size == outLen }
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("mioDecode", t); null }
    }
}
