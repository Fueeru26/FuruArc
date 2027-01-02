//! Rust twin of rotr4 in formats/HexenHausOdioFormat.kt (nibble swap), also used by HexenHausWagFormat.kt.

pub fn rotr4(buf: &mut [u8]) {
    for b in buf {
        *b = b.rotate_right(4);
    }
}

#[cfg(test)]
mod tests {
    #[test]
    fn swaps_nibbles() {
        let mut d = [0x12, 0xF0];
        super::rotr4(&mut d);
        assert_eq!(d, [0x21, 0x0F]);
    }
}
