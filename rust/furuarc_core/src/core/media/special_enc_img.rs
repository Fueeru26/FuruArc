//! Rust twin of app/src/main/java/com/furuarc/core/media/SpecialEncImg.kt (03_PROGRESS.csv id 76).
//!
//! Ported: the TLG5 writer. The other writers stay in Kotlin (zlib is already native there; RC8 is a plain copy).
//! Same bytes as the Kotlin writer. Rule: every failure returns None.

/// `px` is RGBA, `colors` 3 or 4.
pub fn tlg5(px: &[u8], w: usize, h: usize, colors: usize) -> Option<Vec<u8>> {
    if w == 0 || h == 0 || w > 65535 || h > 65535 || !(colors == 3 || colors == 4) {
        return None;
    }
    let n = w.checked_mul(h)?;
    if px.len() < n.checked_mul(4)? {
        return None;
    }
    const BLOCK: usize = 4;
    let blocks = (h - 1) / BLOCK + 1;
    let head = 11 + 1 + 12 + blocks * 4;
    let total = head.checked_add(n.checked_mul(colors)?)?.checked_add(blocks * colors * 5)?;
    if total > i32::MAX as usize {
        return None;
    }
    let mut o = Vec::new();
    o.try_reserve_exact(total).ok()?;
    o.extend_from_slice(b"TLG5.0\0raw\x1A");
    o.push(colors as u8);
    for v in [w, h, BLOCK] {
        o.extend_from_slice(&(v as u32).to_le_bytes());
    }
    for b in 0..blocks {
        let rows = (h - b * BLOCK).min(BLOCK);
        o.extend_from_slice(&((colors * (5 + w * rows)) as u32).to_le_bytes());
    }
    let zero = vec![0u8; w * 4];
    let mut chans: Vec<Vec<u8>> = (0..colors).map(|_| vec![0u8; w * BLOCK]).collect();
    for b in 0..blocks {
        let y0 = b * BLOCK;
        let y1 = (y0 + BLOCK).min(h);
        for y in y0..y1 {
            let row = &px[y * w * 4..(y + 1) * w * 4];
            let above = if y > 0 { &px[(y - 1) * w * 4..y * w * 4] } else { &zero[..] };
            let at = (y - y0) * w;
            let mut last = [0u8; 4];
            for (x, (p, a)) in row.chunks_exact(4).zip(above.chunks_exact(4)).enumerate() {
                // differences in B, G, R, A order
                let d = [p[2].wrapping_sub(a[2]), p[1].wrapping_sub(a[1]), p[0].wrapping_sub(a[0]), p[3].wrapping_sub(a[3])];
                let e = [d[0].wrapping_sub(last[0]), d[1].wrapping_sub(last[1]), d[2].wrapping_sub(last[2]), d[3].wrapping_sub(last[3])];
                last = d;
                chans[0][at + x] = e[0].wrapping_sub(e[1]);
                chans[1][at + x] = e[1];
                chans[2][at + x] = e[2].wrapping_sub(e[1]);
                if colors == 4 {
                    chans[3][at + x] = e[3];
                }
            }
        }
        let len = w * (y1 - y0);
        for c in &chans {
            o.push(1);
            o.extend_from_slice(&(len as u32).to_le_bytes());
            o.extend_from_slice(&c[..len]);
        }
    }
    Some(o)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn one_pixel() {
        let f = tlg5(&[3, 2, 1, 255], 1, 1, 3).unwrap();
        assert_eq!(f.len(), 11 + 1 + 12 + 4 + 3 * 6);
        assert!(tlg5(&[0; 3], 1, 1, 3).is_none());
    }
}
