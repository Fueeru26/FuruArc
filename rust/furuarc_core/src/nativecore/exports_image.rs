//! JNI exports for: image decoders / writers / effects (core/image, core/media/Special*).
//! Kotlin side: core/nativecore/NativeImage.kt (class com.furuarc.core.nativecore.NativeImage) -> symbols Java_com_furuarc_core_nativecore_NativeImage_<name>.
//! One file per domain so that parallel sessions never edit the same file. See 04_KONVENSI_TEKNIS.md.
#![allow(unused_imports, dead_code)]
use super::*;

use crate::core::image::hg;

/// HG-2/HG-3 pixels from the two inflated streams, or null (Kotlin fallback).
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeImage_nHgUnpack(
    env: JEnv, _this: JObj, data: JObj, ctl: JObj, w: i32, h: i32, px: i32,
) -> JObj {
    if w <= 0 || h <= 0 || px <= 0 {
        return std::ptr::null_mut();
    }
    // Copy the first array out: no other JNI call is allowed while an array is held critical.
    let r = with_bytes(env, data, false, |d| d.to_vec())
        .and_then(|d| with_bytes(env, ctl, false, |c| hg::unpack(&d, c, w as usize, h as usize, px as usize)).flatten());
    match r {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

use crate::core::image::eri;

/// ERI lossless line buffer, or null (Kotlin fallback).
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeImage_nEriDecode(
    env: JEnv, _this: JObj, data: JObj, start: i32, arch: i32, w: i32, h: i32, bpp: i32, channels: i32,
    format_type: i32, degree: i32, flip: i32,
) -> JObj {
    if start < 0 || w <= 0 || h <= 0 || bpp <= 0 || channels <= 0 {
        return std::ptr::null_mut();
    }
    let p = eri::Params {
        arch, width: w as usize, height: h as usize, bpp: bpp as usize, channels: channels as usize,
        format_type, degree, flip: flip != 0,
    };
    match with_bytes(env, data, false, |d| eri::decode_lossless(d, start as usize, &p)).flatten() {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

use crate::core::image::{majiro, pna};

/// Majiro RCT (BGR24) / RC8 (indices) LZ body, or null (Kotlin fallback).
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeImage_nMajiroUnpack(
    env: JEnv, _this: JObj, data: JObj, start: i32, w: i32, h: i32, rct: i32,
) -> JObj {
    if start < 0 || w <= 0 || h <= 0 {
        return std::ptr::null_mut();
    }
    match with_bytes(env, data, false, |d| majiro::unpack(d, start as usize, w as usize, h as usize, rct != 0)).flatten() {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

/// RGBA pixels of an inflated PNG frame inside a PNA, or null (Kotlin fallback).
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeImage_nPngPixels(
    env: JEnv, _this: JObj, raw: JObj, w: i32, h: i32, depth: i32, ctype: i32, interlace: i32, pal: JObj, trns: JObj,
) -> JObj {
    if w <= 0 || h <= 0 || depth <= 0 {
        return std::ptr::null_mut();
    }
    // Copy the small tables out first: no JNI call is allowed while an array is held critical.
    let (Some(p), Some(t)) = (with_bytes(env, pal, false, |b| b.to_vec()), with_bytes(env, trns, false, |b| b.to_vec())) else {
        return std::ptr::null_mut();
    };
    let r = with_bytes(env, raw, false, |d| {
        pna::pixels(d, w as usize, h as usize, depth as u32, ctype, interlace != 0, &p, &t)
    });
    match r.flatten() {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

use crate::core::media::{special_enc_img, special_lz};

/// A whole TLG5 file from RGBA pixels, or null (Kotlin fallback).
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeImage_nTlg5(
    env: JEnv, _this: JObj, rgba: JObj, w: i32, h: i32, colors: i32,
) -> JObj {
    if w <= 0 || h <= 0 || colors <= 0 {
        return std::ptr::null_mut();
    }
    match with_bytes(env, rgba, false, |p| special_enc_img::tlg5(p, w as usize, h as usize, colors as usize)).flatten() {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

/// PGD 'GE' LZ body, or null (Kotlin fallback).
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeImage_nPgdPack(env: JEnv, _this: JObj, data: JObj) -> JObj {
    // Compressing takes long: work on a copy so that the array is not held critical (that would stall the garbage collector).
    match with_bytes(env, data, false, |d| d.to_vec()).and_then(|d| special_lz::pgd(&d)) {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

use crate::core::image::entis_codec;

#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeImage_nNemesisDecode(
    env: JEnv, _this: JObj, data: JObj, off: i32, len: i32, out_len: i32,
) -> JObj {
    if off < 0 || len < 0 || out_len < 0 {
        return std::ptr::null_mut();
    }
    let (off, len) = (off as usize, len as usize);
    // copy: decoding can take long, so the array is not held critical
    let input = match with_bytes(env, data, false, |b| b.get(off..off.checked_add(len)?).map(|s| s.to_vec())).flatten() {
        Some(v) => v,
        None => return std::ptr::null_mut(),
    };
    match std::panic::catch_unwind(|| entis_codec::nemesis_decode(&input, out_len as usize)) {
        Ok(Some(v)) => new_byte_array(env, &v),
        _ => std::ptr::null_mut(),
    }
}

#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeImage_nBshfDecrypt(
    env: JEnv, _this: JObj, buf: JObj, len: i32, key: JObj,
) -> u8 {
    if len < 0 {
        return 0;
    }
    let key = match with_bytes(env, key, false, |k| k.to_vec()) {
        Some(v) => v,
        None => return 0,
    };
    with_bytes(env, buf, true, |b| entis_codec::bshf_decrypt(b, len as usize, &key)).unwrap_or(false) as u8
}
