//! JNI exports for: crypto, compression and small codecs (core/common, core/rpgm, core/unity).
//! Kotlin side: core/nativecore/NativeCrypto.kt (class com.furuarc.core.nativecore.NativeCrypto) -> symbols Java_com_furuarc_core_nativecore_NativeCrypto_<name>.
//! One file per domain so that parallel sessions never edit the same file. See 04_KONVENSI_TEKNIS.md.
#![allow(unused_imports, dead_code)]
use super::*;
use crate::core::common::blowfish::Blowfish;

/// In-place Blowfish over buf[off..off+len]. False = nothing changed.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeCrypto_nBlowfishBlocks(
    env: JEnv, _this: JObj, key: JObj, buf: JObj, off: i32, len: i32, le: u8, dec: u8,
) -> u8 {
    if off < 0 || len < 0 {
        return 0;
    }
    let bf = match with_bytes(env, key, false, |k| Blowfish::new(k)).flatten() {
        Some(b) => b,
        None => return 0,
    };
    with_bytes(env, buf, true, |b| match b.get_mut(off as usize..).and_then(|t| t.get_mut(..len as usize)) {
        Some(s) => { bf.crypt_blocks(s, le != 0, dec != 0); true }
        None => false,
    })
    .unwrap_or(false) as u8
}

use crate::core::rpgm::lz_string;

/// text = UTF-16LE; result = padded base64 ASCII, null = not done.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeCrypto_nLzsCompress(env: JEnv, _this: JObj, text: JObj) -> JObj {
    let t = with_bytes(env, text, false, |b| b.chunks_exact(2).map(|c| u16::from_le_bytes([c[0], c[1]])).collect::<Vec<_>>());
    match t.and_then(|t| lz_string::compress(&t)) {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

/// Result = UTF-16LE, null = not done.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeCrypto_nLzsDecompress(env: JEnv, _this: JObj, src: JObj) -> JObj {
    match with_bytes(env, src, false, |b| lz_string::decompress(b)).flatten() {
        Some(v) => new_byte_array(env, &v.iter().flat_map(|c| c.to_le_bytes()).collect::<Vec<u8>>()),
        None => std::ptr::null_mut(),
    }
}

use crate::core::unity::unity_codec;

/// kind 0 = LZMA, 1 = LZ4. null = not done.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeCrypto_nUnityDecode(
    env: JEnv, _this: JObj, src: JObj, off: i32, len: i32, out_size: i32, kind: i32,
) -> JObj {
    if off < 0 || len < 0 || out_size < 0 {
        return std::ptr::null_mut();
    }
    let r = with_bytes(env, src, false, |b| {
        let s = b.get(off as usize..)?.get(..len as usize)?;
        match kind {
            0 => unity_codec::lzma(s, out_size as usize),
            1 => unity_codec::lz4(s, out_size as usize),
            _ => None,
        }
    })
    .flatten();
    match r {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

use crate::core::common::{base64_lite, hex_tools};

/// Result = base64 ASCII, null = not done.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeCrypto_nB64Encode(env: JEnv, _this: JObj, src: JObj) -> JObj {
    match with_bytes(env, src, false, |b| base64_lite::encode(b)) {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

/// src = one byte per char. null = invalid or not done.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeCrypto_nB64Decode(env: JEnv, _this: JObj, src: JObj) -> JObj {
    match with_bytes(env, src, false, |b| base64_lite::decode(b)).flatten() {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

/// Index in buf[..len], -1 = not found, -2 = not done.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeCrypto_nHexFind(
    env: JEnv, _this: JObj, buf: JObj, len: i32, pat: JObj,
) -> i32 {
    let p = match with_bytes(env, pat, false, |p| p.to_vec()) {
        Some(p) if len >= 0 && !p.is_empty() => p,
        _ => return -2,
    };
    with_bytes(env, buf, false, |b| {
        b.get(..len as usize).map_or(-2, |s| hex_tools::find(s, &p).map_or(-1, |i| i as i32))
    })
    .unwrap_or(-2)
}
