//! JNI exports for: script codecs and text extraction (core/script, core/renpy, core/text).
//! Kotlin side: core/nativecore/NativeScript.kt (class com.furuarc.core.nativecore.NativeScript) -> symbols Java_com_furuarc_core_nativecore_NativeScript_<name>.
//! One file per domain so that parallel sessions never edit the same file. See 04_KONVENSI_TEKNIS.md.
#![allow(unused_imports, dead_code)]
use super::*;
