package com.furuarc.core.nativecore

/**
 * JNI functions of the "kirikiri" domain (Rust file: rust/furuarc_core/src/nativecore/exports_kirikiri.rs).
 * Pattern (see 04_KONVENSI_TEKNIS.md): a private `external` function named n + CamelCase name + a public wrapper that checks [NativeCore.on],
 * catches Throwable, calls ErrorLog.nativeFallback and returns null/false so the Kotlin twin runs.
 * The shared library is loaded by [NativeCore.available]; always go through NativeCore.on() first.
 */
object NativeKirikiri {
}
