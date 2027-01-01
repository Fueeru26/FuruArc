//! JNI exports for: audio decoders / writers (core/audio).
//! Kotlin side: core/nativecore/NativeAudio.kt (class com.furuarc.core.nativecore.NativeAudio) -> symbols Java_com_furuarc_core_nativecore_NativeAudio_<name>.
//! One file per domain so that parallel sessions never edit the same file. See 04_KONVENSI_TEKNIS.md.
#![allow(unused_imports, dead_code)]
use super::*;
