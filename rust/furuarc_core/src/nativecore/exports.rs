use super::*;
use crate::core::game::scan;
use crate::core::image::g00 as lz;
use crate::core::image::tlg;
use crate::core::kirikiri::cxdec;
use crate::core::script::siglus::codec as siglus;

#[no_mangle]
pub extern "C" fn Java_com_furuarc_core_nativecore_NativeCore_nVersion(_env: JEnv, _this: JObj) -> i32 {
    API_VERSION
}

/// Creates a cxdec decoder from the 1024 ints of the control block; returns a handle (0 = failed). Never freed: a decoder lives as long as its script is cached.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeCore_nCxCreate(env: JEnv, _this: JObj, ecb: JObj) -> i64 {
    let v = with_ints(env, ecb, |a| a.to_vec()).and_then(cxdec::CxDec::new);
    match v {
        Some(c) => Box::into_raw(Box::new(c)) as i64,
        None => 0,
    }
}

#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeCore_nCxDecode(
    env: JEnv, _this: JObj, handle: i64, hash: i64, offset: i64, buf: JObj, at: i32, len: i32,
) -> u8 {
    if handle == 0 || at < 0 || len < 0 {
        return 0;
    }
    let c = &*(handle as *const cxdec::CxDec);
    let r = with_bytes(env, buf, true, |b| {
        let (a, l) = (at as usize, len as usize);
        if a.checked_add(l).map_or(true, |e| e > b.len()) {
            return false;
        }
        c.decode(hash as u64, offset, &mut b[a..a + l]);
        true
    });
    r.unwrap_or(false) as u8
}

#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeCore_nLzUnpack(
    env: JEnv, _this: JObj, data: JObj, start: i32, min_count: i32, lit: i32, pad: u8, unit: i32, expect: i64,
) -> JObj {
    if start < 0 || min_count < 0 || lit < 0 || unit < 0 {
        return std::ptr::null_mut();
    }
    let r = with_bytes(env, data, false, |b| lz::unpack(b, start as usize, min_count as usize, lit as usize, pad != 0, unit as usize, expect)).flatten();
    match r {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeCore_nG00Pack(
    env: JEnv, _this: JObj, sym: JObj, unit_size: i32, min_count: i32, min_len: i32,
) -> JObj {
    if !(unit_size == 1 || unit_size == 3) || min_count < 0 || min_len < 1 {
        return std::ptr::null_mut();
    }
    let r = with_ints(env, sym, |a| {
        let s: Vec<u32> = a.iter().map(|&x| x as u32).collect();
        lz::pack(&s, unit_size as usize, min_count as usize, min_len as usize)
    });
    match r {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

/// Cyclic XOR of [data] with [code] from key position [start], in place. False = nothing changed.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeCore_nXorCycle(env: JEnv, _this: JObj, data: JObj, code: JObj, start: i32) -> u8 {
    if start < 0 {
        return 0;
    }
    let key = match with_bytes(env, code, false, |c| c.to_vec()) {
        Some(k) => k,
        None => return 0,
    };
    with_bytes(env, data, true, |d| siglus::xor_cycle(d, &key, start as usize)).is_some() as u8
}

#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeCore_nLzssUnpack(env: JEnv, _this: JObj, src: JObj) -> JObj {
    match with_bytes(env, src, false, |b| siglus::lzss_unpack(b)).flatten() {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeCore_nLzssPack(env: JEnv, _this: JObj, src: JObj) -> JObj {
    match with_bytes(env, src, false, |b| siglus::lzss_pack(b)) {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

/// Classification codes (see core/game/scan.rs) of 0-separated UTF-8 paths, one byte per path. Null = not valid.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeCore_nGameClassify(env: JEnv, _this: JObj, names: JObj) -> JObj {
    match with_bytes(env, names, false, |b| scan::classify_all(b)).flatten() {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}

/// Folder signature; the result is written to out[0]. False = not done.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeCore_nGameSignature(
    env: JEnv, _this: JObj, hashes: JObj, sizes: JObj, mtimes: JObj, out: JObj,
) -> u8 {
    let h = match with_ints(env, hashes, |a| a.to_vec()) {
        Some(h) => h,
        None => return 0,
    };
    let sz = match with_longs(env, sizes, false, |a| a.to_vec()) {
        Some(h) => h,
        None => return 0,
    };
    let mt = match with_longs(env, mtimes, false, |a| a.to_vec()) {
        Some(h) => h,
        None => return 0,
    };
    let sig = match scan::signature(&h, &sz, &mt) {
        Some(s) => s,
        None => return 0,
    };
    with_longs(env, out, true, |o| {
        if o.is_empty() {
            return false;
        }
        o[0] = sig;
        true
    })
    .unwrap_or(false) as u8
}

/// TLG pixel decoding: [version] 5 or 6; [data_offset] = first byte after the width / height in the file. RGBA bytes or null.
#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeCore_nTlgDecode(
    env: JEnv, _this: JObj, data: JObj, version: i32, data_offset: i32, w: i32, h: i32, colors: i32,
) -> JObj {
    if data_offset < 0 || w <= 0 || h <= 0 || colors <= 0 {
        return std::ptr::null_mut();
    }
    let (d, w, h, c) = (data_offset as usize, w as usize, h as usize, colors as usize);
    let r = with_bytes(env, data, false, |b| match version {
        5 => tlg::decode_v5(b, d, w, h, c),
        6 => tlg::decode_v6(b, d, w, h, c),
        _ => None,
    })
    .flatten();
    match r {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}
