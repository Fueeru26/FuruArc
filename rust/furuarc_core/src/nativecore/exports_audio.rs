//! JNI exports for: audio decoders / writers (core/audio).
//! Kotlin side: core/nativecore/NativeAudio.kt (class com.furuarc.core.nativecore.NativeAudio) -> symbols Java_com_furuarc_core_nativecore_NativeAudio_<name>.
//! One file per domain so that parallel sessions never edit the same file. See 04_KONVENSI_TEKNIS.md.
#![allow(unused_imports, dead_code)]
use super::*;
use crate::core::audio::nwa;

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
