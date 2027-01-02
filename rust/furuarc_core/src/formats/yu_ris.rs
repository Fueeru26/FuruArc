//! Rust twin of murmur2 in formats/YuRisFormat.kt (YPF name and data hashes).

pub fn murmur2(d: &[u8]) -> u32 {
    const M: u32 = 0x5bd1e995;
    let mut h = d.len() as u32;
    let mut words = d.chunks_exact(4);
    for w in &mut words {
        let mut k = u32::from_le_bytes([w[0], w[1], w[2], w[3]]).wrapping_mul(M);
        k ^= k >> 24;
        h = h.wrapping_mul(M) ^ k.wrapping_mul(M);
    }
    let t = words.remainder();
    if t.len() == 3 {
        h ^= (t[2] as u32) << 16;
    }
    if t.len() >= 2 {
        h ^= (t[1] as u32) << 8;
    }
    if !t.is_empty() {
        h = (h ^ t[0] as u32).wrapping_mul(M);
    }
    h ^= h >> 13;
    h = h.wrapping_mul(M);
    h ^ (h >> 15)
}

#[cfg(test)]
mod tests {
    #[test]
    fn empty_is_zero() {
        assert_eq!(super::murmur2(b""), 0);
    }
}
