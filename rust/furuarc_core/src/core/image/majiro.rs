//! Rust twin of app/src/main/java/com/furuarc/core/image/ImgMajiro.kt (03_PROGRESS.csv id 45): the RCT / RC8 LZ loops.
//! Rule: every failure returns None; Kotlin then runs its own code and reports the error message.

const RCT_SHIFT: [i32; 32] = [
    -16, -32, -48, -64, -80, -96, 49, 33, 17, 1, -15, -31, -47, 50, 34, 18, 2, -14, -30, -46, 51, 35, 19, 3, -13, -29, -45, 36, 20, 4, -12, -28,
];
const RC8_SHIFT: [i32; 16] = [-16, -32, -48, -64, 49, 33, 17, 1, -15, -31, -47, 34, 18, 2, -14, -30];

/// `rct` true: BGR24 (3-byte units), false: RC8 indices (1-byte units). `d[pos..]` is the compressed stream.
pub fn unpack(d: &[u8], mut pos: usize, w: usize, h: usize, rct: bool) -> Option<Vec<u8>> {
    if w == 0 || h == 0 || w > 16384 || h > 16384 || w as u64 * h as u64 > 100_000_000 {
        return None;
    }
    let unit = if rct { 3 } else { 1 };
    let (low_bits, index_mask) = if rct { (2, 0x1F) } else { (3, 0x0F) };
    let low = (1usize << low_bits) - 1;
    let mut out = Vec::new();
    out.try_reserve_exact(w * h * unit).ok()?;
    out.resize(w * h * unit, 0u8);
    let total = out.len();
    let mut at = 0usize;
    let mut eax = 0usize;
    let word = |pos: &mut usize| -> Option<usize> {
        let s = d.get(*pos..*pos + 2)?;
        *pos += 2;
        Some(s[0] as usize | (s[1] as usize) << 8)
    };
    while at < total {
        let n = eax * unit + unit;
        out.get_mut(at..at + n)?.copy_from_slice(d.get(pos..pos + n)?);
        pos += n;
        at += n;
        while at < total {
            eax = *d.get(pos)? as usize;
            pos += 1;
            if eax & 0x80 == 0 {
                if eax == 0x7F {
                    eax += word(&mut pos)?;
                }
                break;
            }
            let si = (eax >> low_bits) & index_mask;
            eax &= low;
            if eax == low {
                eax += word(&mut pos)?;
            }
            let n = if rct { eax * 3 + 3 } else { eax + 3 };
            if total - at < n {
                return None;
            }
            let v = if rct { RCT_SHIFT[si] } else { RC8_SHIFT[si] };
            let shift = ((v >> 4) as isize - ((v & 0x0F) as usize * w) as isize) * unit as isize;
            if shift >= 0 || (at as isize + shift) < 0 {
                return None;
            }
            let dist = (-shift) as usize;
            if dist >= n {
                out.copy_within(at - dist..at - dist + n, at);
            } else {
                for i in at..at + n {
                    out[i] = out[i - dist];
                }
            }
            at += n;
        }
    }
    Some(out)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn literal_then_copy() {
        // 1 literal index, then "copy 4 from one back" (shift code -16 = index 0)
        assert_eq!(unpack(&[7, 0x81], 0, 5, 1, false).unwrap(), vec![7; 5]);
        assert!(unpack(&[], 0, 5, 1, false).is_none());
    }
}
