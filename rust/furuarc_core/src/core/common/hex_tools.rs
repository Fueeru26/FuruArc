//! Rust twin of the in-buffer search loop of core/common/HexTools.kt (`find`). File reading stays in Kotlin.

/// Index of the first occurrence of `pat` in `buf`; None if absent or `pat` is empty.
pub fn find(buf: &[u8], pat: &[u8]) -> Option<usize> {
    let first = *pat.first()?;
    let last = buf.len().checked_sub(pat.len())?;
    let mut i = 0;
    while i <= last {
        i += buf[i..=last].iter().position(|&b| b == first)?;
        if buf[i..i + pat.len()] == *pat {
            return Some(i);
        }
        i += 1;
    }
    None
}

#[cfg(test)]
mod tests {
    #[test]
    fn finds() {
        assert_eq!(super::find(b"abcabd", b"abd"), Some(3));
        assert_eq!(super::find(b"ab", b"abc"), None);
        assert_eq!(super::find(b"ab", b""), None);
    }
}
