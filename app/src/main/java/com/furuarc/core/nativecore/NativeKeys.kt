package com.furuarc.core.nativecore

/**
 * JNI functions of the "keys" domain (Rust file: rust/furuarc_core/src/nativecore/exports_keys.rs).
 * Pattern (see 04_KONVENSI_TEKNIS.md): a private `external` function named n + CamelCase name + a public wrapper that checks [NativeCore.on],
 * catches Throwable, calls ErrorLog.nativeFallback and returns null/false so the Kotlin twin runs.
 * The shared library is loaded by [NativeCore.available]; always go through NativeCore.on() first.
 */
object NativeKeys {
    @JvmStatic private external fun nSiglusProbe(blob: ByteArray, key: ByteArray, easy: ByteArray): Long
    @JvmStatic private external fun nSiglusSearch(data: ByteArray, lens: IntArray, key: IntArray, easy: ByteArray, limit: Int): ByteArray?

    /** (decoded bytes, finished at the end) of one scene decrypted with [key]; null = run the Kotlin code. */
    fun siglusProbe(blob: ByteArray, key: ByteArray, easy: ByteArray): Pair<Int, Boolean>? {
        if (!NativeCore.on()) return null
        return try {
            val r = nSiglusProbe(blob, key, easy)
            if (r < 0) null else Pair((r shr 1).toInt(), (r and 1L) == 1L)
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("siglusProbe", t); null }
    }

    /** Depth-first key search. true = [key] filled in, false = nothing found, null = run the Kotlin code. */
    fun siglusSearch(scenes: List<ByteArray>, key: IntArray, easy: ByteArray, limit: Int): Boolean? {
        if (!NativeCore.on()) return null
        return try {
            var total = 0
            for (s in scenes) total += s.size
            val data = ByteArray(total)
            var at = 0
            for (s in scenes) { s.copyInto(data, at); at += s.size }
            val r = nSiglusSearch(data, IntArray(scenes.size) { scenes[it].size }, key, easy, limit)
            if (r == null || r.size != 33) return null
            if (r[0].toInt() == 0) return false
            for (i in 0 until 16) key[i] = ((r[1 + 2 * i].toInt() and 255) or (r[2 + 2 * i].toInt() shl 8)).toShort().toInt()
            true
        } catch (t: Throwable) { com.furuarc.core.log.ErrorLog.nativeFallback("siglusSearch", t); null }
    }
}
