//! Rust twin of the LZSS reader in formats/AgeFormat.kt (4 KiB window, start 0xFEE, flag bit 1 = literal).

pub fn lzss(d: &[u8], off: usize, n: usize) -> Option<Vec<u8>> {
    let end = d.len().min(off.checked_add(n)?);
    let mut out = Vec::with_capacity(n.min(1 << 26) * 4);
    let mut fr = [0u8; 0x1000];
    let mut fp = 0xFEEusize;
    let mut i = off;
    while i < end {
        let c = d[i];
        i += 1;
        for b in 0..8 {
            if i >= end {
                break;
            }
            if (c >> b) & 1 != 0 {
                let v = d[i];
                i += 1;
                out.push(v);
                fr[fp & 0xFFF] = v;
                fp = fp.wrapping_add(1);
            } else {
                if i + 2 > end {
                    break;
                }
                let (lo, hi) = (d[i] as usize, d[i + 1] as usize);
                i += 2;
                let o = lo | ((hi & 0xF0) << 4);
                for k in 0..(hi & 0xF) + 3 {
                    let v = fr[(o + k) & 0xFFF];
                    out.push(v);
                    fr[fp & 0xFFF] = v;
                    fp = fp.wrapping_add(1);
                }
            }
        }
        if out.len() > 1 << 29 {
            return None;
        }
    }
    Some(out)
}

#[cfg(test)]
mod tests {
    #[test]
    fn literals_and_match() {
        assert_eq!(super::lzss(&[3, b'a', b'b', 0xEE, 0xF0], 0, 5), Some(b"ababa".to_vec()));
    }
}
