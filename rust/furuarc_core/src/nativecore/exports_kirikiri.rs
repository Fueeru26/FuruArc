//! JNI exports for: Kirikiri PSB / PBD / KrScn / patch (core/kirikiri).
//! Kotlin side: core/nativecore/NativeKirikiri.kt (class com.furuarc.core.nativecore.NativeKirikiri) -> symbols Java_com_furuarc_core_nativecore_NativeKirikiri_<name>.
//! One file per domain so that parallel sessions never edit the same file. See 04_KONVENSI_TEKNIS.md.
#![allow(unused_imports, dead_code)]
use super::*;
