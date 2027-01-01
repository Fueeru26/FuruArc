//! JNI exports for: image decoders / writers / effects (core/image, core/media/Special*).
//! Kotlin side: core/nativecore/NativeImage.kt (class com.furuarc.core.nativecore.NativeImage) -> symbols Java_com_furuarc_core_nativecore_NativeImage_<name>.
//! One file per domain so that parallel sessions never edit the same file. See 04_KONVENSI_TEKNIS.md.
#![allow(unused_imports, dead_code)]
use super::*;
