//! Rust twin of EntisCodec.xorSum, the per-entry checksum of formats/NoaFormat.kt.

/// XOR of all bytes, folded into 4 lanes by position.
pub fn xor_sum(data: &[u8]) -> [u8; 4] {
    let mut c = [0u8; 4];
    let mut words = data.chunks_exact(4);
    for w in &mut words {
        for i in 0..4 {
            c[i] ^= w[i];
        }
    }
    for (i, b) in words.remainder().iter().enumerate() {
        c[i] ^= b;
    }
    c
}

#[cfg(test)]
mod tests {
    #[test]
    fn folds_by_position() {
        assert_eq!(super::xor_sum(&[1, 2, 3, 4, 5]), [4, 2, 3, 4]);
    }
}
