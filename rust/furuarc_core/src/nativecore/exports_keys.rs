//! JNI exports for: key finders (core/keys).
//! Kotlin side: core/nativecore/NativeKeys.kt (class com.furuarc.core.nativecore.NativeKeys) -> symbols Java_com_furuarc_core_nativecore_NativeKeys_<name>.
//! One file per domain so that parallel sessions never edit the same file. See 04_KONVENSI_TEKNIS.md.
#![allow(unused_imports, dead_code)]
use super::*;

use crate::core::keys::siglus_keys as siglus;

/// (decoded << 1 | finished), or -1 = run the Kotlin code.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeKeys_nSiglusProbe(env: JEnv, _this: JObj, blob: JObj, key: JObj, easy: JObj) -> i64 {
    let key = with_bytes(env, key, false, |k| k.to_vec());
    let easy = with_bytes(env, easy, false, |k| k.to_vec());
    let (Some(key), Some(easy)) = (key, easy) else { return -1 };
    with_bytes(env, blob, false, |s| siglus::probe(s, &key, &easy))
        .flatten()
        .map_or(-1, |(o, end)| (o as i64) << 1 | end as i64)
}

/// [found, 16 x i16 LE key], or null = run the Kotlin code.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeKeys_nSiglusSearch(
    env: JEnv, _this: JObj, data: JObj, lens: JObj, key: JObj, easy: JObj, limit: i32,
) -> JObj {
    let null = std::ptr::null_mut();
    let lens = with_ints(env, lens, |a| a.to_vec());
    let key = with_ints(env, key, |a| a.to_vec());
    let easy = with_bytes(env, easy, false, |k| k.to_vec());
    let (Some(lens), Some(key), Some(easy)) = (lens, key, easy) else { return null };
    if key.len() != 16 || limit < 0 {
        return null;
    }
    let mut k = [-1i16; 16];
    for (d, s) in k.iter_mut().zip(&key) {
        *d = (*s).clamp(-1, 255) as i16;
    }
    let Some(found) = with_bytes(env, data, false, |b| siglus::search(b, &lens, &mut k, &easy, limit as u32)).flatten() else { return null };
    let mut out = vec![found as u8];
    for v in k {
        out.extend_from_slice(&v.to_le_bytes());
    }
    new_byte_array(env, &out)
}
