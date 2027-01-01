package com.furuarc.core.nativecore

/**
 * JNI functions of the "kirikiri" domain (Rust file: rust/furuarc_core/src/nativecore/exports_kirikiri.rs).
 * Pattern (see 04_KONVENSI_TEKNIS.md): a private `external` function named n + CamelCase name + a public wrapper that checks [NativeCore.on],
 * catches Throwable, calls ErrorLog.nativeFallback and returns null/false so the Kotlin twin runs.
 * The shared library is loaded by [NativeCore.available]; always go through NativeCore.on() first.
 */
object NativeKirikiri {
    @JvmStatic private external fun nPbdUnwrap(data: ByteArray): ByteArray?

    /** Plain value stream of a TJS/4s0 file; null = run the Kotlin code. */
    fun pbdUnwrap(data: ByteArray): ByteArray? {
        if (!NativeCore.on()) return null
        return try {
            nPbdUnwrap(data)
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("pbdUnwrap", t); null }
    }
}
