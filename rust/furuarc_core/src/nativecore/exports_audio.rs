//! JNI exports for: audio decoders / writers (core/audio).
//! Kotlin side: core/nativecore/NativeAudio.kt (class com.furuarc.core.nativecore.NativeAudio) -> symbols Java_com_furuarc_core_nativecore_NativeAudio_<name>.
//! One file per domain so that parallel sessions never edit the same file. See 04_KONVENSI_TEKNIS.md.
#![allow(unused_imports, dead_code)]
use super::*;
use crate::core::audio::{audio_writers, mio, nwa};

#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeAudio_nNwaDecode(
    env: JEnv, _this: JObj, data: JObj, channels: i32, bps: i32, comp: i32, rle: u8, blocks: i32, samples: i32, block_size: i32, final_size: i32,
) -> JObj {
    if channels < 0 || bps < 0 || comp < 0 || blocks < 0 || samples < 0 || block_size < 0 {
        return std::ptr::null_mut();
    }
    let h = nwa::Params { channels: channels as usize, bps: bps as u32, comp: comp as u32, rle: rle != 0, blocks: blocks as usize, samples: samples as usize, block_size: block_size as usize, final_size };
    match with_bytes(env, data, false, |b| nwa::decode(b, &h)).flatten() {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeAudio_nFlacFrame(
    env: JEnv, _this: JObj, left: JObj, right: JObj, n: i32, frame_no: i64,
) -> JObj {
    if n <= 0 || n > 4096 || frame_no < 0 {
        return std::ptr::null_mut();
    }
    let n = n as usize;
    // copy first: only one critical array may be held at a time
    let l = match with_ints(env, left, |a| a.get(..n).map(|s| s.to_vec())).flatten() {
        Some(v) => v,
        None => return std::ptr::null_mut(),
    };
    let r = if right.is_null() {
        None
    } else {
        match with_ints(env, right, |a| a.get(..n).map(|s| s.to_vec())).flatten() {
            Some(v) => Some(v),
            None => return std::ptr::null_mut(),
        }
    };
    match audio_writers::flac_frame(&l, r.as_deref(), frame_no as u64) {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeAudio_nMioDecode(
    env: JEnv, _this: JObj, data: JObj, info: JObj, chunks: JObj, out_len: i32,
) -> JObj {
    let info = match with_ints(env, info, |a| a.to_vec()) {
        Some(v) if v.len() == 5 => v,
        _ => return std::ptr::null_mut(),
    };
    let chunks = match with_ints(env, chunks, |a| a.to_vec()) {
        Some(v) => v,
        None => return std::ptr::null_mut(),
    };
    // copy: decoding takes long, so the array is not held critical
    let data = match with_bytes(env, data, false, |b| b.to_vec()) {
        Some(v) => v,
        None => return std::ptr::null_mut(),
    };
    if out_len < 0 || info[2] < 0 {
        return std::ptr::null_mut();
    }
    let info = mio::Info { transformation: info[0], architecture: info[1], channels: info[2] as usize, bps: info[3], subband: info[4] };
    match std::panic::catch_unwind(|| mio::decode(&data, &info, &chunks, out_len as usize)) {
        Ok(Some(v)) => new_byte_array(env, &v),
        _ => std::ptr::null_mut(),
    }
}
