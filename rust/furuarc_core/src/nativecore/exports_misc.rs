//! JNI exports for: everything else (core/check, core/plugin, core/translate, core/game).
//! Kotlin side: core/nativecore/NativeMisc.kt (class com.furuarc.core.nativecore.NativeMisc) -> symbols Java_com_furuarc_core_nativecore_NativeMisc_<name>.
//! One file per domain so that parallel sessions never edit the same file. See 04_KONVENSI_TEKNIS.md.
#![allow(unused_imports, dead_code)]
use super::*;
