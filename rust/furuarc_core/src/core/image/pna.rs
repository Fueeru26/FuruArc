//! Rust twin of app/src/main/java/com/furuarc/core/image/ImgPna.kt (03_PROGRESS.csv id 47).
//!
//! Ported: the pixel stage of the PNG frames (`PnaPng.decode` after zlib): row filters, Adam7 passes and the conversion of
//! every colour type / bit depth to RGBA. Stays in Kotlin: PNA index, PNG chunks, zlib, un-premultiply, error texts.
//! Rule: every failure returns None; Kotlin then runs its own code and reports the error message.

const ADAM7: [[usize; 4]; 7] = [[0, 0, 8, 8], [4, 0, 8, 8], [0, 4, 4, 8], [2, 0, 4, 4], [0, 2, 2, 4], [1, 0, 2, 2], [0, 1, 1, 2]];

fn unfilter(ft: u8, cur: &mut [u8], prev: &[u8], bpp: usize) -> Option<()> {
    let n = cur.len();
    let prev = &prev[..n];
    match ft {
        0 => {}
        1 => {
            for i in bpp..n {
                cur[i] = cur[i].wrapping_add(cur[i - bpp]);
            }
        }
        2 => {
            for (c, p) in cur.iter_mut().zip(prev) {
                *c = c.wrapping_add(*p);
            }
        }
        3 => {
            for i in 0..n {
                let a = if i >= bpp { cur[i - bpp] as u32 } else { 0 };
                cur[i] = cur[i].wrapping_add(((a + prev[i] as u32) >> 1) as u8);
            }
        }
        4 => {
            for i in 0..n {
                let (a, c) = if i >= bpp { (cur[i - bpp] as i32, prev[i - bpp] as i32) } else { (0, 0) };
                let b = prev[i] as i32;
                let (pa, pb, pc) = ((b - c).abs(), (a - c).abs(), (a + b - 2 * c).abs());
                let pr = if pa <= pb && pa <= pc { a } else if pb <= pc { b } else { c };
                cur[i] = cur[i].wrapping_add(pr as u8);
            }
        }
        _ => return None,
    }
    Some(())
}

#[inline]
fn sample(line: &[u8], idx: usize, depth: u32) -> u32 {
    match depth {
        8 => line[idx] as u32,
        16 => (line[idx * 2] as u32) << 8 | line[idx * 2 + 1] as u32,
        _ => {
            let bit = idx * depth as usize;
            (line[bit >> 3] as u32 >> (8 - depth - (bit & 7) as u32)) & ((1 << depth) - 1)
        }
    }
}

#[inline]
fn scale(v: u32, depth: u32) -> u8 {
    (match depth {
        8 => v,
        16 => v >> 8,
        1 => v * 255,
        2 => v * 85,
        _ => v * 17,
    }) as u8
}

fn pixel(line: &[u8], x: usize, ctype: i32, depth: u32, pal: &[u8], trns: &[u8]) -> [u8; 4] {
    let key = |i: usize| (trns[i * 2] as u32) << 8 | trns[i * 2 + 1] as u32;
    match ctype {
        0 => {
            let v = sample(line, x, depth);
            let s = scale(v, depth);
            let a = if trns.len() >= 2 && v == key(0) { 0 } else { 255 };
            [s, s, s, a]
        }
        2 => {
            let (r, g, b) = (sample(line, x * 3, depth), sample(line, x * 3 + 1, depth), sample(line, x * 3 + 2, depth));
            let a = if trns.len() >= 6 && r == key(0) && g == key(1) && b == key(2) { 0 } else { 255 };
            [scale(r, depth), scale(g, depth), scale(b, depth), a]
        }
        3 => {
            let i = sample(line, x, depth) as usize;
            let c = pal.get(i * 3..i * 3 + 3);
            let (r, g, b) = c.map_or((0, 0, 0), |c| (c[0], c[1], c[2]));
            [r, g, b, trns.get(i).copied().unwrap_or(255)]
        }
        4 => {
            let s = scale(sample(line, x * 2, depth), depth);
            [s, s, s, scale(sample(line, x * 2 + 1, depth), depth)]
        }
        _ => [
            scale(sample(line, x * 4, depth), depth),
            scale(sample(line, x * 4 + 1, depth), depth),
            scale(sample(line, x * 4 + 2, depth), depth),
            scale(sample(line, x * 4 + 3, depth), depth),
        ],
    }
}

/// `raw` is the inflated IDAT stream; `pal` / `trns` are empty when the chunk is absent.
pub fn pixels(raw: &[u8], w: usize, h: usize, depth: u32, ctype: i32, interlace: bool, pal: &[u8], trns: &[u8]) -> Option<Vec<u8>> {
    if w == 0 || h == 0 || w > 16384 || h > 16384 || w as u64 * h as u64 > 100_000_000 {
        return None;
    }
    let channels = match (ctype, depth) {
        (0, 1 | 2 | 4 | 8 | 16) | (3, 1 | 2 | 4 | 8) => 1,
        (2, 8 | 16) => 3,
        (4, 8 | 16) => 2,
        (6, 8 | 16) => 4,
        _ => return None,
    };
    let bits = channels * depth as usize;
    let bpp = (bits / 8).max(1);
    let mut out = Vec::new();
    out.try_reserve_exact(w * h * 4).ok()?;
    out.resize(w * h * 4, 0u8);
    let whole = [[0usize, 0, 1, 1]];
    let passes: &[[usize; 4]] = if interlace { &ADAM7 } else { &whole };
    let mut pos = 0usize;
    for &[x0, y0, dx, dy] in passes {
        let pw = (w + dx - 1 - x0) / dx;
        let ph = (h + dy - 1 - y0) / dy;
        if pw == 0 || ph == 0 {
            continue;
        }
        let stride = (pw * bits + 7) / 8;
        let mut prev = vec![0u8; stride];
        let mut line = vec![0u8; stride];
        for y in 0..ph {
            let ft = *raw.get(pos)?;
            line.copy_from_slice(raw.get(pos + 1..pos + 1 + stride)?);
            pos += 1 + stride;
            unfilter(ft, &mut line, &prev, bpp)?;
            let row = (y0 + y * dy) * w;
            if !interlace && depth == 8 && ctype == 6 {
                out[row * 4..(row + w) * 4].copy_from_slice(&line);
            } else if !interlace && depth == 8 && ctype == 2 && trns.len() < 6 {
                for (d, s) in out[row * 4..(row + w) * 4].chunks_exact_mut(4).zip(line.chunks_exact(3)) {
                    d[..3].copy_from_slice(s);
                    d[3] = 255;
                }
            } else {
                for x in 0..pw {
                    let at = (row + x0 + x * dx) * 4;
                    out[at..at + 4].copy_from_slice(&pixel(&line, x, ctype, depth, pal, trns));
                }
            }
            std::mem::swap(&mut prev, &mut line);
        }
    }
    Some(out)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn gray_and_filters() {
        assert_eq!(pixels(&[1, 5, 3], 2, 1, 8, 0, false, &[], &[]).unwrap(), vec![5, 5, 5, 255, 8, 8, 8, 255]);
        assert!(pixels(&[9, 0, 0], 2, 1, 8, 0, false, &[], &[]).is_none());
        assert!(pixels(&[0], 2, 1, 8, 0, false, &[], &[]).is_none());
    }
}
