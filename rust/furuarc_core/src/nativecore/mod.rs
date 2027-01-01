//! JNI layer: helpers in this file, exported functions in exports.rs (one per NativeCore.kt external fun).

mod exports;
mod exports_image;
mod exports_audio;
mod exports_crypto;
mod exports_archive;
mod exports_script;
mod exports_keys;
mod exports_kirikiri;
mod exports_misc;
#[cfg(test)]
mod tests;

use std::ffi::c_void;
use std::panic::{catch_unwind, AssertUnwindSafe};

type JEnv = *mut *const *const c_void;
type JObj = *mut c_void;

/// Version of the native API; Kotlin compares it with its own constant.
pub const API_VERSION: i32 = 8;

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

/// Runs [f] on the elements of a Java long[] ([write] = keep the changes).
unsafe fn with_longs<R>(env: JEnv, a: JObj, write: bool, f: impl FnOnce(&mut [i64]) -> R) -> Option<R> {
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
    let r = catch_unwind(AssertUnwindSafe(|| f(std::slice::from_raw_parts_mut(p as *mut i64, n))));
    rel(env, a, p, if write { 0 } else { JNI_ABORT });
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

