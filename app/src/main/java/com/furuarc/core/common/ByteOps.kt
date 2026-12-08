package com.furuarc.core.common

/**
 * Shared little/big-endian readers for byte arrays. Format and codec files import these
 * (some with `as u32` style aliases) instead of each keeping its own private copy.
 */

/** Unsigned 16-bit little-endian value at [o]. */
fun leU16(b: ByteArray, o: Int): Int =
    (b[o].toInt() and 0xFF) or ((b[o + 1].toInt() and 0xFF) shl 8)

/** 32-bit little-endian value at [o] as a signed Int (wraps above 0x7FFFFFFF). */
fun leI32(b: ByteArray, o: Int): Int =
    (b[o].toInt() and 0xFF) or ((b[o + 1].toInt() and 0xFF) shl 8) or
        ((b[o + 2].toInt() and 0xFF) shl 16) or ((b[o + 3].toInt() and 0xFF) shl 24)

/** Unsigned 32-bit little-endian value at [o] as a Long. */
fun leU32(b: ByteArray, o: Int): Long =
    (b[o].toLong() and 0xFF) or ((b[o + 1].toLong() and 0xFF) shl 8) or
        ((b[o + 2].toLong() and 0xFF) shl 16) or ((b[o + 3].toLong() and 0xFF) shl 24)

/** 32-bit big-endian value at [o] as a signed Int. */
fun beI32(b: ByteArray, o: Int): Int =
    ((b[o].toInt() and 0xFF) shl 24) or ((b[o + 1].toInt() and 0xFF) shl 16) or
        ((b[o + 2].toInt() and 0xFF) shl 8) or (b[o + 3].toInt() and 0xFF)
