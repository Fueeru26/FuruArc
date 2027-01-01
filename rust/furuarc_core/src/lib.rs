//! Native core of FuruArc. The Kotlin app calls these functions through JNI (class com.furuarc.core.nativecore.NativeCore);
//! every one of them has a Kotlin twin that the app runs when this library is missing or a call returns null.
//! No crates are used: the few JNI functions needed are called through the function table by index (checked against jni.h).
//!
//! The folders mirror app/src/main/java/com/furuarc/:
//!   core/kirikiri/cxdec.rs        <- core/kirikiri/CxDec.kt
//!   core/image/g00.rs             <- core/image/ImgG00.kt (LZ) and core/media/SpecialEnc.kt (g00Lz)
//!   core/script/siglus/codec.rs   <- core/script/siglus/SiglusCodec.kt
//!   core/game/scan.rs             <- core/game/GameScan.kt (classification, signature)
//!   core/image/tlg.rs             <- core/image/ImgTlg.kt (TLG5 / TLG6 pixels)
//!   nativecore/                   <- core/nativecore/NativeCore.kt (JNI helpers and exported functions)

pub mod core;
pub mod formats;
pub mod nativecore;
