//! JNI exports for: archive formats (formats/*).
//! Kotlin side: core/nativecore/NativeArchive.kt (class com.furuarc.core.nativecore.NativeArchive) -> symbols Java_com_furuarc_core_nativecore_NativeArchive_<name>.
//! One file per domain so that parallel sessions never edit the same file. See 04_KONVENSI_TEKNIS.md.
#![allow(unused_imports, dead_code)]
use super::*;
use crate::formats::{age, escude, hexen_haus_odio, rgss};

/// null = not done.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeArchive_nAgeLzss(
    env: JEnv, _this: JObj, src: JObj, off: i32, n: i32,
) -> JObj {
    if off < 0 || n < 0 {
        return std::ptr::null_mut();
    }
    match with_bytes(env, src, false, |b| age::lzss(b, off as usize, n as usize)).flatten() {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

/// null = not done.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeArchive_nLzwDecode(env: JEnv, _this: JObj, src: JObj) -> JObj {
    match with_bytes(env, src, false, |b| escude::lzw_decode(b)).flatten() {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

/// In place over buf[..n]. Result = next key (as unsigned 32-bit), -1 = nothing changed.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeArchive_nRgssXor(
    env: JEnv, _this: JObj, buf: JObj, n: i32, key: i32,
) -> i64 {
    if n < 0 {
        return -1;
    }
    with_bytes(env, buf, true, |b| b.get_mut(..n as usize).map(|s| rgss::xor_words(s, key as u32) as i64))
        .flatten()
        .unwrap_or(-1)
}

/// In place over buf[off..off+len]. False = nothing changed.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeArchive_nRotr4(
    env: JEnv, _this: JObj, buf: JObj, off: i32, len: i32,
) -> u8 {
    if off < 0 || len < 0 {
        return 0;
    }
    with_bytes(env, buf, true, |b| match b.get_mut(off as usize..).and_then(|t| t.get_mut(..len as usize)) {
        Some(s) => { hexen_haus_odio::rotr4(s); true }
        None => false,
    })
    .unwrap_or(false) as u8
}

use crate::formats::{itufuru, noa, yu_ris};

/// XOR buf[..n] with key from position start. False = nothing changed.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeArchive_nXorRange(
    env: JEnv, _this: JObj, buf: JObj, n: i32, key: JObj, start: i32,
) -> u8 {
    let k = match with_bytes(env, key, false, |k| k.to_vec()) {
        Some(k) if n >= 0 && start >= 0 => k,
        _ => return 0,
    };
    with_bytes(env, buf, true, |b| b.get_mut(..n as usize).map_or(false, |s| itufuru::xor_range(s, &k, start as usize)))
        .unwrap_or(false) as u8
}

/// The 4 checksum bytes packed little-endian into the low 32 bits; -1 = not done.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeArchive_nXorSum(
    env: JEnv, _this: JObj, buf: JObj, off: i32, len: i32,
) -> i64 {
    if off < 0 || len < 0 {
        return -1;
    }
    with_bytes(env, buf, false, |b| {
        b.get(off as usize..)
            .and_then(|t| t.get(..len as usize))
            .map_or(-1, |s| u32::from_le_bytes(noa::xor_sum(s)) as i64)
    })
    .unwrap_or(-1)
}

/// Murmur2 hash (unsigned 32-bit); -1 = not done.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeArchive_nMurmur2(
    env: JEnv, _this: JObj, buf: JObj, off: i32, len: i32,
) -> i64 {
    if off < 0 || len < 0 {
        return -1;
    }
    with_bytes(env, buf, false, |b| {
        b.get(off as usize..)
            .and_then(|t| t.get(..len as usize))
            .map_or(-1, |s| yu_ris::murmur2(s) as i64)
    })
    .unwrap_or(-1)
}
