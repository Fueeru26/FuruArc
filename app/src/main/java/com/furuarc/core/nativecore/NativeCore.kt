package com.furuarc.core.nativecore

/**
 * Bridge to the Rust core (rust/furuarc_core, built as libfuruarc_core.so). Each function here has a Kotlin twin in the code that
 * calls it: when the library is missing (a build without it), too old, or a call returns null / false, the caller runs the Kotlin code.
 * Only the CPU-heavy inner loops live in Rust; files, streams, options and errors stay in Kotlin.
 */
object NativeCore {
    private const val API = 1

    /** Switch for tests and for comparing speed: false = always use the Kotlin code. */
    @Volatile var enabled = true

    val available: Boolean by lazy {
        try {
            System.loadLibrary("furuarc_core")
            nVersion() == API
        } catch (t: Throwable) {
            false
        }
    }

    fun on(): Boolean = enabled && available

    @JvmStatic private external fun nVersion(): Int
    @JvmStatic private external fun nCxCreate(ecb: IntArray): Long
    @JvmStatic private external fun nCxDecode(handle: Long, hash: Long, offset: Long, buf: ByteArray, at: Int, len: Int): Boolean
    @JvmStatic private external fun nLzUnpack(data: ByteArray, start: Int, minCount: Int, lit: Int, pad: Boolean, unit: Int, expect: Long): ByteArray?
    @JvmStatic private external fun nG00Pack(sym: IntArray, unitSize: Int, minCount: Int, minLen: Int): ByteArray?

    /** A cxdec decoder for the 1024-int control block; 0 = not available. */
    fun cxCreate(ecb: IntArray): Long = if (on()) try { nCxCreate(ecb) } catch (t: Throwable) { 0L } else 0L

    /** In-place cxdec XOR of buf[at, at+len) (file offset [offset], key hash [hash]). False = not done, nothing changed. */
    fun cxDecode(handle: Long, hash: Long, offset: Long, buf: ByteArray, at: Int, len: Int): Boolean =
        handle != 0L && on() && try { nCxDecode(handle, hash, offset, buf, at, len) } catch (t: Throwable) { false }

    /** LZ-decoded body of a G00 block, or null (invalid data or no native library: use the Kotlin reader, which reports the error). */
    fun lzUnpack(data: ByteArray, start: Int, minCount: Int, lit: Int, pad: Boolean, unit: Int, expect: Long): ByteArray? =
        if (on()) try { nLzUnpack(data, start, minCount, lit, pad, unit, expect) } catch (t: Throwable) { null } else null

    /** G00 LZ body for [sym] (one symbol per unit; [unitSize] 1 or 3 bytes per literal), or null. */
    fun g00Pack(sym: IntArray, unitSize: Int, minCount: Int, minLen: Int): ByteArray? =
        if (on()) try { nG00Pack(sym, unitSize, minCount, minLen) } catch (t: Throwable) { null } else null
}
