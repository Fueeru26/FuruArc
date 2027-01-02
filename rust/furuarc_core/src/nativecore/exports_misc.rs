//! JNI exports for: everything else (core/check, core/plugin, core/translate, core/game).
//! Kotlin side: core/nativecore/NativeMisc.kt (class com.furuarc.core.nativecore.NativeMisc) -> symbols Java_com_furuarc_core_nativecore_NativeMisc_<name>.
//! One file per domain so that parallel sessions never edit the same file. See 04_KONVENSI_TEKNIS.md.
#![allow(unused_imports, dead_code)]
use super::*;

use crate::core::check::diff;

#[no_mangle]
pub unsafe extern "C" fn Java_com_furuarc_core_nativecore_NativeMisc_nLcsOps(env: JEnv, _this: JObj, a: JObj, b: JObj) -> JObj {
    // copy the first array: no JNI call is allowed while a critical array is held
    let a = match with_ints(env, a, |x| x.to_vec()) {
        Some(v) => v,
        None => return std::ptr::null_mut(),
    };
    match with_ints(env, b, |b| diff::lcs_ops(&a, b)).flatten() {
        Some(v) => new_byte_array(env, &v),
        None => std::ptr::null_mut(),
    }
}
