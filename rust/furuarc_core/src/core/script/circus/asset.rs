//! Circus CRX helpers: 32-bit channel reorder (twin of Crx.decode). zlib, row filters and LZ stay in Kotlin.

/// [a,b,g,r] -> [b,g,r,a ^ flip] for every pixel (stride = width * 4, so the buffer is contiguous).
pub fn swap32(buf: &mut [u8], flip: u8) -> bool {
    if buf.len() % 4 != 0 {
        return false;
    }
    for p in buf.chunks_exact_mut(4) {
        let v = u32::from_le_bytes([p[0], p[1], p[2], p[3]]).rotate_right(8) ^ ((flip as u32) << 24);
        p.copy_from_slice(&v.to_le_bytes());
    }
    true
}
