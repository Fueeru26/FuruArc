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
