//! Rust-side readers mirroring core/common/ByteOps.kt, for use by other Rust modules. No JNI: too small to pay off.
//! None = out of bounds.
#![allow(dead_code)]

fn take<const N: usize>(b: &[u8], o: usize) -> Option<[u8; N]> {
    b.get(o..o.checked_add(N)?)?.try_into().ok()
}
pub fn le_u16(b: &[u8], o: usize) -> Option<u16> { take(b, o).map(u16::from_le_bytes) }
pub fn le_i32(b: &[u8], o: usize) -> Option<i32> { take(b, o).map(i32::from_le_bytes) }
pub fn le_u32(b: &[u8], o: usize) -> Option<u32> { take(b, o).map(u32::from_le_bytes) }
pub fn be_i32(b: &[u8], o: usize) -> Option<i32> { take(b, o).map(i32::from_be_bytes) }

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn readers() {
        let b = [1, 0, 0, 0x80];
        assert_eq!((le_u16(&b, 0), le_u32(&b, 0), be_i32(&b, 0)), (Some(1), Some(0x8000_0001), Some(0x0100_0080)));
        assert_eq!(le_i32(&b, 0), Some(i32::MIN + 1));
        assert_eq!(le_u32(&b, 1), None);
        assert_eq!(le_u16(&b, usize::MAX), None);
    }
}
