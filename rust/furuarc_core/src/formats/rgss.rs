//! Rust twin of Rgss.xorWords in formats/RgssFormat.kt (XOR per 32-bit word, key = key * 7 + 3).

/// In place; returns the key for the next block. A partial last word uses the low key bytes.
pub fn xor_words(buf: &mut [u8], key: u32) -> u32 {
    let mut key = key;
    for w in buf.chunks_mut(4) {
        for (b, k) in w.iter_mut().zip(key.to_le_bytes()) {
            *b ^= k;
        }
        key = key.wrapping_mul(7).wrapping_add(3);
    }
    key
}

#[cfg(test)]
mod tests {
    #[test]
    fn twice_is_identity() {
        let mut d = *b"abcdefg";
        assert_eq!(super::xor_words(&mut d, 5), 5u32 * 7 * 7 + 3 * 7 + 3);
        super::xor_words(&mut d, 5);
        assert_eq!(&d, b"abcdefg");
    }
}
