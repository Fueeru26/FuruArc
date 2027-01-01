//! Rust twin of app/src/main/java/com/furuarc/core/image/ImgHg.kt (03_PROGRESS.csv id 44).
//!
//! Ported: the CPU part of `HgImage.unpack` after zlib: run-length map (Elias gamma), merging of the four 2-bit planes,
//! un-zigzag and the delta filters. Stays in Kotlin: headers, frame/tag chains, zlib (java.util.zip is already native),
//! JPEG (BitmapFactory), BGR->RGBA, canvas composition and error texts.
//! Result: the BGR(A) buffer (words * 4 bytes) followed by ONE flag byte: 1 = rows are 4-byte aligned, 0 = packed.
//! Rule: every failure returns None; Kotlin then runs its own code and reports the error message.

const MAX_DIM: usize = 16384;
const MAX_PIXELS: u64 = 100_000_000;

/// PLANES[n][byte]: the byte's four 2-bit groups spread over the four output bytes, shifted to plane n (n = 0 is the top pair).
const PLANES: [[u32; 256]; 4] = {
    let mut t = [[0u32; 256]; 4];
    let mut i = 0;
    while i < 256 {
        let b = i as u32;
        let v = ((b & 0xC0) << 18) | ((b & 0x30) << 12) | ((b & 0x0C) << 6) | (b & 0x03);
        t[0][i] = v << 6;
        t[1][i] = v << 4;
        t[2][i] = v << 2;
        t[3][i] = v;
        i += 1;
    }
    t
};

const CONV: [u8; 256] = {
    let mut t = [0u8; 256];
    let mut i = 0;
    while i < 256 {
        let x = (i >> 1) as u8;
        t[i] = if i & 1 != 0 { x ^ 0xFF } else { x };
        i += 1;
    }
    t
};

/// LSB-first bit reader.
struct Bits<'a> {
    d: &'a [u8],
    pos: usize,
}

impl Bits<'_> {
    fn next(&mut self) -> Option<u32> {
        let byte = *self.d.get(self.pos >> 3)?;
        let v = (byte >> (self.pos & 7)) & 1;
        self.pos += 1;
        Some(v as u32)
    }

    fn gamma(&mut self) -> Option<usize> {
        let mut n = 0;
        while self.next()? == 0 {
            n += 1;
            if n >= 32 {
                return None;
            }
        }
        let mut v = 1u64;
        for _ in 0..n {
            v = (v << 1) | self.next()? as u64;
        }
        if v > i32::MAX as u64 {
            None
        } else {
            Some(v as usize)
        }
    }
}

fn zeroed(n: usize) -> Option<Vec<u8>> {
    let mut v = Vec::new();
    v.try_reserve_exact(n).ok()?;
    v.resize(n, 0);
    Some(v)
}

/// `data` and `ctl` are the two inflated streams; `px` is 3 or 4 bytes per pixel.
pub fn unpack(data: &[u8], ctl: &[u8], w: usize, h: usize, px: usize) -> Option<Vec<u8>> {
    if (px != 3 && px != 4) || w == 0 || h == 0 || w > MAX_DIM || h > MAX_DIM || w as u64 * h as u64 > MAX_PIXELS {
        return None;
    }
    let plain = w * px;
    let aligned = (plain + 3) & !3;
    let limit = aligned as u64 * h as u64 * 2 + 0x1000;

    let mut bits = Bits { d: ctl, pos: 0 };
    let mut copy = bits.next()? != 0;
    let size = bits.gamma()?;
    if size as u64 > limit {
        return None;
    }
    let mut mixed = zeroed(size)?;
    let (mut src, mut dst) = (0usize, 0usize);
    while dst < size {
        let count = bits.gamma()?;
        if count > size - dst {
            return None;
        }
        if copy {
            mixed[dst..dst + count].copy_from_slice(data.get(src..src.checked_add(count)?)?);
            src += count;
        }
        dst += count;
        copy = !copy;
    }

    let (al_total, pl_total) = (aligned * h, plain * h);
    let stride = if aligned == plain {
        plain
    } else if size == al_total {
        aligned
    } else if size == pl_total {
        plain
    } else if size >= al_total {
        aligned
    } else if size >= pl_total {
        plain
    } else {
        return None;
    };
    let total = stride * h;
    let quarter = size / 4;
    let words = (total + 3) / 4;
    if words > quarter {
        return None;
    }
    let mut out = Vec::new();
    out.try_reserve_exact(words * 4 + 1).ok()?;
    out.resize(words * 4, 0u8);
    {
        let p0 = &mixed[..words];
        let p1 = &mixed[quarter..quarter + words];
        let p2 = &mixed[quarter * 2..quarter * 2 + words];
        let p3 = &mixed[quarter * 3..quarter * 3 + words];
        for (i, q) in out.chunks_exact_mut(4).enumerate() {
            let v = PLANES[0][p0[i] as usize] | PLANES[1][p1[i] as usize] | PLANES[2][p2[i] as usize] | PLANES[3][p3[i] as usize];
            q[0] = CONV[(v & 0xFF) as usize];
            q[1] = CONV[((v >> 8) & 0xFF) as usize];
            q[2] = CONV[((v >> 16) & 0xFF) as usize];
            q[3] = CONV[(v >> 24) as usize];
        }
    }
    for x in px..stride {
        out[x] = out[x].wrapping_add(out[x - px]);
    }
    for y in 1..h {
        let (prev, line) = out.split_at_mut(y * stride);
        for (a, b) in line[..stride].iter_mut().zip(&prev[(y - 1) * stride..]) {
            *a = a.wrapping_add(*b);
        }
    }
    out.push((stride == aligned && aligned != plain) as u8);
    Some(out)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn literal_run_and_delta() {
        // ctl bits (LSB first): copy=1, size=4 (00100), run=4 (00100)
        let ctl = [0b0000_1001u8, 0b0000_0001];
        // one 32-bit word from four planes; plane 3 = 0b10 gives value 2 -> un-zigzag 1
        let r = unpack(&[0, 0, 0, 0b10], &ctl, 1, 1, 4).unwrap();
        assert_eq!(r, vec![1, 0, 0, 0, 0]);
    }

    #[test]
    fn refuses_bad_input() {
        assert!(unpack(&[], &[], 1, 1, 4).is_none());
        assert!(unpack(&[0; 4], &[0, 0, 0, 0, 0], 1, 1, 4).is_none());
        assert!(unpack(&[0; 4], &[0xFF], 0, 1, 4).is_none());
        assert!(unpack(&[0; 4], &[0xFF], 1, 1, 2).is_none());
    }
}
