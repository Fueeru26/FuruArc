package com.furuarc.core.nativecore

/**
 * JNI functions of the "script" domain (Rust file: rust/furuarc_core/src/nativecore/exports_script.rs).
 * Pattern (see 04_KONVENSI_TEKNIS.md): a private `external` function named n + CamelCase name + a public wrapper that checks [NativeCore.on],
 * catches Throwable, calls ErrorLog.nativeFallback and returns null/false so the Kotlin twin runs.
 * The shared library is loaded by [NativeCore.available]; always go through NativeCore.on() first.
 */
object NativeScript {
    @JvmStatic private external fun nBgiDsc(src: ByteArray): ByteArray?
    @JvmStatic private external fun nNexasHuff(src: ByteArray, off: Int, len: Int, outLen: Int): ByteArray?
    @JvmStatic private external fun nCatNameKeys(base: Int, n: Int): ByteArray?

    /** null = run the Kotlin code. */
    fun bgiDsc(src: ByteArray): ByteArray? {
        if (!NativeCore.on()) return null
        return try { nBgiDsc(src) } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("bgiDsc", t); null }
    }

    /** null = run the Kotlin code. */
    fun nexasHuff(src: ByteArray, off: Int, len: Int, outLen: Int): ByteArray? {
        if (!NativeCore.on()) return null
        return try { nNexasHuff(src, off, len, outLen)?.takeIf { it.size == outLen } }
        catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("nexasHuff", t); null }
    }

    /** Name key of entry e is at index e (seed base + e + 1); null = run the Kotlin code. */
    fun catNameKeys(base: Int, n: Int): IntArray? {
        if (!NativeCore.on()) return null
        return try {
            nCatNameKeys(base, n)?.takeIf { it.size == n * 4 }?.let { b ->
                val bb = java.nio.ByteBuffer.wrap(b).order(java.nio.ByteOrder.LITTLE_ENDIAN)
                IntArray(n) { bb.getInt(it * 4) }
            }
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("catNameKeys", t); null }
    }

    @JvmStatic private external fun nCrxSwap(buf: ByteArray, flip: Int): Boolean

    /** In place; false = nothing changed, the caller runs its Kotlin loop. */
    fun crxSwap(buf: ByteArray, flip: Int): Boolean {
        if (!NativeCore.on()) return false
        return try { nCrxSwap(buf, flip) }
        catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("crxSwap", t); false }
    }
}
