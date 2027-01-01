//! Native core of FuruArc. The Kotlin app calls these functions through JNI (class com.furuarc.core.nativecore.NativeCore);
//! every one of them has a Kotlin twin that the app runs when this library is missing or a call returns null.
//! No crates are used: the few JNI functions needed are called through the function table by index (checked against jni.h).

pub mod cxdec;
pub mod lz;
pub mod siglus;

use std::ffi::c_void;
use std::panic::{catch_unwind, AssertUnwindSafe};

type JEnv = *mut *const *const c_void;
type JObj = *mut c_void;

/// Version of the native API; Kotlin compares it with its own constant.
pub const API_VERSION: i32 = 2;

// ---- JNI function table (indexes from jni.h) ----
const GET_ARRAY_LENGTH: usize = 171;
const NEW_BYTE_ARRAY: usize = 176;
const SET_BYTE_ARRAY_REGION: usize = 208;
const GET_PRIMITIVE_ARRAY_CRITICAL: usize = 222;
const RELEASE_PRIMITIVE_ARRAY_CRITICAL: usize = 223;
const JNI_ABORT: i32 = 2; // release without copying back

unsafe fn func<T: Copy>(env: JEnv, idx: usize) -> T {
    let table: *const *const c_void = *env;
    let p: *const c_void = *table.add(idx);
    std::mem::transmute_copy::<*const c_void, T>(&p)
}

unsafe fn array_len(env: JEnv, a: JObj) -> usize {
    let f: unsafe extern "C" fn(JEnv, JObj) -> i32 = func(env, GET_ARRAY_LENGTH);
    f(env, a).max(0) as usize
}

/// Runs [f] on the bytes of a Java byte[] (no copy where the VM allows). [write] = keep the changes.
unsafe fn with_bytes<R>(env: JEnv, a: JObj, write: bool, f: impl FnOnce(&mut [u8]) -> R) -> Option<R> {
    if a.is_null() {
        return None;
    }
    let n = array_len(env, a);
    let get: unsafe extern "C" fn(JEnv, JObj, *mut u8) -> *mut c_void = func(env, GET_PRIMITIVE_ARRAY_CRITICAL);
    let rel: unsafe extern "C" fn(JEnv, JObj, *mut c_void, i32) = func(env, RELEASE_PRIMITIVE_ARRAY_CRITICAL);
    let p = get(env, a, std::ptr::null_mut());
    if p.is_null() {
        return None;
    }
    // no JNI call and no unwinding out of here between get and release
    let r = catch_unwind(AssertUnwindSafe(|| f(std::slice::from_raw_parts_mut(p as *mut u8, n))));
    rel(env, a, p, if write { 0 } else { JNI_ABORT });
    r.ok()
}

unsafe fn with_ints<R>(env: JEnv, a: JObj, f: impl FnOnce(&[i32]) -> R) -> Option<R> {
    if a.is_null() {
        return None;
    }
    let n = array_len(env, a);
    let get: unsafe extern "C" fn(JEnv, JObj, *mut u8) -> *mut c_void = func(env, GET_PRIMITIVE_ARRAY_CRITICAL);
    let rel: unsafe extern "C" fn(JEnv, JObj, *mut c_void, i32) = func(env, RELEASE_PRIMITIVE_ARRAY_CRITICAL);
    let p = get(env, a, std::ptr::null_mut());
    if p.is_null() {
        return None;
    }
    let r = catch_unwind(AssertUnwindSafe(|| f(std::slice::from_raw_parts(p as *const i32, n))));
    rel(env, a, p, JNI_ABORT);
    r.ok()
}

unsafe fn new_byte_array(env: JEnv, data: &[u8]) -> JObj {
    let new: unsafe extern "C" fn(JEnv, i32) -> JObj = func(env, NEW_BYTE_ARRAY);
    let set: unsafe extern "C" fn(JEnv, JObj, i32, i32, *const u8) = func(env, SET_BYTE_ARRAY_REGION);
    if data.len() > i32::MAX as usize {
        return std::ptr::null_mut();
    }
    let a = new(env, data.len() as i32);
    if !a.is_null() {
        set(env, a, 0, data.len() as i32, data.as_ptr());
    }
    a
}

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

#[cfg(test)]
mod tests {
    use super::{cxdec::CxDec, lz};

    fn ecb() -> Vec<i32> {
        (0..1024i32).map(|i| i.wrapping_mul(0x9E37_79B1u32 as i32) ^ 0x5A5A_1234).collect()
    }

    #[test]
    fn cxdec_is_its_own_inverse_in_any_chunks() {
        let c = CxDec::new(ecb()).unwrap();
        let src: Vec<u8> = (0..20000u32).map(|i| (i * 31 + i / 7) as u8).collect();
        for hash in [0u64, 1, 0x7f, 0x12345678, 0xFFFF_FFFF, 0xDEAD_BEEF] {
            let mut a = src.clone();
            c.decode(hash, 0, &mut a); // whole
            assert_ne!(a, src);
            let mut b = src.clone();
            let mut p = 0;
            for n in [100usize, 700, 1, 5000, 1 << 16] {
                let e = (p + n).min(b.len());
                c.decode(hash, p as i64, &mut b[p..e]);
                p = e;
            }
            c.decode(hash, p as i64, &mut b[p..]);
            assert_eq!(a, b, "chunked == whole (hash {hash:x})");
            c.decode(hash, 0, &mut a);
            assert_eq!(a, src, "decoding twice gives the input back");
        }
    }

    #[test]
    fn cxdec_rejects_a_short_block() {
        assert!(CxDec::new(vec![0; 10]).is_none());
    }

    fn container(body: &[u8], org: usize) -> Vec<u8> {
        let mut v = Vec::new();
        v.extend_from_slice(&((body.len() + 8) as i32).to_le_bytes());
        v.extend_from_slice(&(org as i32).to_le_bytes());
        v.extend_from_slice(body);
        v
    }

    #[test]
    fn lz_bytes_round_trip() {
        let data: Vec<u8> = (0..50000u32).map(|i| if i % 11 == 0 { (i * 7) as u8 } else { (i / 5 % 9) as u8 }).collect();
        let sym: Vec<u32> = data.iter().map(|&b| b as u32).collect();
        let body = lz::pack(&sym, 1, 2, 3);
        assert!(body.len() < data.len());
        let out = lz::unpack(&container(&body, data.len()), 0, 2, 1, false, 1, data.len() as i64).unwrap();
        assert_eq!(out, data);
    }

    #[test]
    fn lz_pixels_round_trip() {
        // symbols are B<<16|G<<8|R; the file stores B, G, R and the reader pads each pixel to 4 bytes with 0xFF
        let sym: Vec<u32> = (0..30000u32).map(|i| ((i / 13 % 40) * 0x010203 + (i % 3)) & 0xFF_FFFF).collect();
        let body = lz::pack(&sym, 3, 1, 1);
        let out = lz::unpack(&container(&body, sym.len() * 4), 0, 1, 3, true, 4, (sym.len() * 4) as i64).unwrap();
        for (i, &s) in sym.iter().enumerate() {
            assert_eq!(&out[i * 4..i * 4 + 4], &[(s >> 16) as u8, (s >> 8) as u8, s as u8, 0xff]);
        }
    }

    #[test]
    fn siglus_lzss_round_trip_and_xor() {
        use super::siglus;
        let data: Vec<u8> = (0..70000u32).map(|i| if i % 13 == 0 { (i * 5) as u8 } else { (i / 6 % 17) as u8 }).collect();
        let p = siglus::lzss_pack(&data);
        assert!(p.len() < data.len());
        assert_eq!(u32::from_le_bytes([p[0], p[1], p[2], p[3]]) as usize, p.len());
        assert_eq!(siglus::lzss_unpack(&p).unwrap(), data);
        assert!(siglus::lzss_unpack(&[1, 2, 3]).is_none());
        assert_eq!(siglus::lzss_unpack(&[8, 0, 0, 0, 0, 0, 0, 0]).unwrap(), Vec::<u8>::new());
        let key = [1u8, 2, 3, 250, 17];
        let mut d = data.clone();
        siglus::xor_cycle(&mut d, &key, 3);
        assert_ne!(d, data);
        siglus::xor_cycle(&mut d, &key, 3);
        assert_eq!(d, data);
        // key position: byte 0 of the data is XOR-ed with key[start % len]
        let mut z = vec![0u8; 7];
        siglus::xor_cycle(&mut z, &key, 13);
        assert_eq!(z, vec![key[3], key[4], key[0], key[1], key[2], key[3], key[4]]);
    }

    #[test]
    fn lz_unpack_refuses_bad_data() {
        assert!(lz::unpack(&[0u8; 4], 0, 1, 1, false, 1, -1).is_none());
        // a match before the start of the output
        let bad = container(&[0x00, 0x10, 0x00], 4);
        assert!(lz::unpack(&bad, 0, 2, 1, false, 1, -1).is_none());
        // wrong expected size
        let ok = container(&[0x01, 0x41], 1);
        assert!(lz::unpack(&ok, 0, 2, 1, false, 1, 2).is_none());
        assert_eq!(lz::unpack(&ok, 0, 2, 1, false, 1, 1).unwrap(), vec![0x41]);
    }
}
