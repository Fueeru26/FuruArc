//! Rust twin of IoUtil.xorKey (cyclic XOR), used by ItufuruFormat, Xp3Format and every copyRange with a key.

/// XOR `buf` with `key`, starting at key position `start`. False = nothing changed.
pub fn xor_range(buf: &mut [u8], key: &[u8], start: usize) -> bool {
    if key.is_empty() || start >= key.len() {
        return false;
    }
    if key.len() == 1 {
        let k = key[0];
        buf.iter_mut().for_each(|b| *b ^= k);
        return true;
    }
    let mut k = start;
    for b in buf {
        *b ^= key[k];
        k += 1;
        if k == key.len() {
            k = 0;
        }
    }
    true
}

#[cfg(test)]
mod tests {
    #[test]
    fn cycles_from_start() {
        let mut d = [0u8; 4];
        assert!(super::xor_range(&mut d, &[1, 2, 3], 2));
        assert_eq!(d, [3, 1, 2, 3]);
        assert!(!super::xor_range(&mut d, &[], 0));
    }
}
