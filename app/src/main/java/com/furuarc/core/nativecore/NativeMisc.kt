package com.furuarc.core.nativecore

/**
 * JNI functions of the "misc" domain (Rust file: rust/furuarc_core/src/nativecore/exports_misc.rs).
 * Pattern (see 04_KONVENSI_TEKNIS.md): a private `external` function named n + CamelCase name + a public wrapper that checks [NativeCore.on],
 * catches Throwable, calls ErrorLog.nativeFallback and returns null/false so the Kotlin twin runs.
 * The shared library is loaded by [NativeCore.available]; always go through NativeCore.on() first.
 */
object NativeMisc {
    @JvmStatic private external fun nLcsOps(a: IntArray, b: IntArray): ByteArray?

    /** Edit script of two lists of line ids (0 same, 1 added, 2 removed); null = run the Kotlin code. */
    fun lcsOps(a: IntArray, b: IntArray): ByteArray? {
        if (!NativeCore.on()) return null
        return try { nLcsOps(a, b) } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("lcsOps", t); null }
    }
}
