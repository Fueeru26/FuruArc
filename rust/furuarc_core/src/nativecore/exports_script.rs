//! JNI exports for: script codecs and text extraction (core/script, core/renpy, core/text).
//! Kotlin side: core/nativecore/NativeScript.kt (class com.furuarc.core.nativecore.NativeScript) -> symbols Java_com_furuarc_core_nativecore_NativeScript_<name>.
//! One file per domain so that parallel sessions never edit the same file. See 04_KONVENSI_TEKNIS.md.
#![allow(unused_imports, dead_code)]
use super::*;

use crate::core::script::{bgi::dsc, catsystem::crypt, nexas::codec};

unsafe fn bytes_or_null(env: JEnv, r: Option<Vec<u8>>) -> JObj {
    match r {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeScript_nBgiDsc(env: JEnv, _this: JObj, src: JObj) -> JObj {
    let r = with_bytes(env, src, false, |b| dsc::decode(b)).flatten();
    bytes_or_null(env, r)
}

#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeScript_nNexasHuff(
    env: JEnv, _this: JObj, src: JObj, off: i32, len: i32, out_len: i32,
) -> JObj {
    if off < 0 || len < 0 || out_len < 0 {
        return std::ptr::null_mut();
    }
    let r = with_bytes(env, src, false, |b| codec::huff_decode(b, off as usize, len as usize, out_len as usize)).flatten();
    bytes_or_null(env, r)
}

#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeScript_nCatNameKeys(env: JEnv, _this: JObj, base: i32, n: i32) -> JObj {
    bytes_or_null(env, crypt::name_keys(base, n))
}

use crate::core::script::circus::asset;

#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeScript_nCrxSwap(env: JEnv, _this: JObj, buf: JObj, flip: i32) -> u8 {
    with_bytes(env, buf, true, |b| asset::swap32(b, flip as u8)).unwrap_or(false) as u8
}
