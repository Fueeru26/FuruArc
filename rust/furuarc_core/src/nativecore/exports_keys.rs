//! JNI exports for: key finders (core/keys).
//! Kotlin side: core/nativecore/NativeKeys.kt (class com.furuarc.core.nativecore.NativeKeys) -> symbols Java_com_furuarc_core_nativecore_NativeKeys_<name>.
//! One file per domain so that parallel sessions never edit the same file. See 04_KONVENSI_TEKNIS.md.
#![allow(unused_imports, dead_code)]
use super::*;
