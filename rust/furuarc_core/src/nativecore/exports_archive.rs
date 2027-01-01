//! JNI exports for: archive formats (formats/*).
//! Kotlin side: core/nativecore/NativeArchive.kt (class com.furuarc.core.nativecore.NativeArchive) -> symbols Java_com_furuarc_core_nativecore_NativeArchive_<name>.
//! One file per domain so that parallel sessions never edit the same file. See 04_KONVENSI_TEKNIS.md.
#![allow(unused_imports, dead_code)]
use super::*;
