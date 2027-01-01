//! G00 (Siglus) LZ: reader and writer. Ports of core/image/ImgG00.kt (lz) and core/media/SpecialLz.kt (g00); output must stay identical.

const WINDOW: i64 = 4095;
const MAX_CHAIN: usize = 48;

fn i32le(b: &[u8], p: usize) -> i32 {
    i32::from_le_bytes([b[p], b[p + 1], b[p + 2], b[p + 3]])
}

/// LZ-decoded body of the block at [start]. None = anything invalid (the caller then runs the Kotlin reader, which reports the error).
pub fn unpack(b: &[u8], start: usize, min_count: usize, lit: usize, pad: bool, unit: usize, expect: i64) -> Option<Vec<u8>> {
    if start + 8 > b.len() {
        return None;
    }
    let packed = i32le(b, start);
    let org = i32le(b, start + 4);
    if org < 0 || (org as i64) > 0x7fff_ffff / 2 {
        return None;
    }
    if expect >= 0 && org as i64 != expect {
        return None;
    }
    let org = org as usize;
    let mut end = b.len();
    if packed >= 8 && (start as i64 + packed as i64) < end as i64 {
        end = start + packed as usize;
    }
    let mut out = vec![0u8; org];
    let mut p = start + 8;
    let mut d = 0usize;
    let out_lit = if pad { lit + 1 } else { lit };
    while d < org {
        if p >= end {
            return None;
        }
        let mut flags = b[p];
        p += 1;
        for _ in 0..8 {
            if d >= org {
                break;
            }
            if flags & 1 != 0 {
                if p + lit > end {
                    return None;
                }
                if d + out_lit > org {
                    d = org;
                    break;
                }
                out[d..d + lit].copy_from_slice(&b[p..p + lit]);
                if pad {
                    out[d + lit] = 0xff;
                }
                p += lit;
                d += out_lit;
            } else {
                if p + 2 > end {
                    return None;
                }
                let tok = b[p] as usize | ((b[p + 1] as usize) << 8);
                p += 2;
                let off = (tok >> 4) * unit;
                let cnt = ((tok & 0xF) + min_count) * unit;
                if off == 0 || off > d {
                    return None;
                }
                let s = d - off;
                let n = std::cmp::min(cnt, org - d);
                if off >= n {
                    out.copy_within(s..s + n, d);
                } else {
                    for i in 0..n {
                        out[d + i] = out[s + i];
                    }
                }
                d += n;
            }
            flags >>= 1;
        }
    }
    Some(out)
}

struct Matcher<'a> {
    s: &'a [u32],
    key_len: usize,
    head: Vec<i32>,
    prev: Vec<i32>,
    inserted: usize,
}

impl<'a> Matcher<'a> {
    fn new(s: &'a [u32], key_len: usize) -> Self {
        Matcher { s, key_len, head: vec![-1; 1 << 16], prev: vec![-1; s.len().max(1)], inserted: 0 }
    }

    fn key(&self, i: usize) -> usize {
        let mut h: i32 = 0;
        for k in 0..self.key_len {
            h = h.wrapping_mul(0x2F0B_4F35).wrapping_add(self.s[i + k] as i32).wrapping_add(0x9E37_79B1u32 as i32);
        }
        ((h ^ (((h as u32) >> 15) as i32)) & 0xFFFF) as usize
    }

    fn insert_up_to(&mut self, up_to: usize) {
        while self.inserted < up_to {
            if self.inserted + self.key_len <= self.s.len() {
                let k = self.key(self.inserted);
                self.prev[self.inserted] = self.head[k];
                self.head[k] = self.inserted as i32;
            }
            self.inserted += 1;
        }
    }

    /// (length, offset) of the longest match for position i, or None.
    fn find(&mut self, i: usize, max_len: usize) -> Option<(usize, usize)> {
        let n = self.s.len();
        if i + self.key_len > n {
            return None;
        }
        self.insert_up_to(i);
        let mut best = 0usize;
        let mut best_off = 0usize;
        let mut cand = self.head[self.key(i)];
        let mut chain = 0;
        let lim = std::cmp::min(max_len, n - i);
        while cand >= 0 && chain < MAX_CHAIN {
            let c = cand as usize;
            let off = i - c;
            if off as i64 > WINDOW {
                break;
            }
            let mut l = 0;
            while l < lim && self.s[c + l] == self.s[i + l] {
                l += 1;
            }
            if l > best {
                best = l;
                best_off = off;
                if l == lim {
                    break;
                }
            }
            cand = self.prev[c];
            chain += 1;
        }
        if best >= self.key_len {
            Some((best, best_off))
        } else {
            None
        }
    }
}

/// G00 LZ body (without the 8-byte header): groups of 8 operations behind a flag byte (bit set = literal). A literal writes the
/// low [unit_size] bytes of its symbol, most significant first (unit 1 = a byte, unit 3 = B, G, R of a pixel packed as B<<16|G<<8|R).
pub fn pack(sym: &[u32], unit_size: usize, min_count: usize, min_len: usize) -> Vec<u8> {
    let n = sym.len();
    let mut out: Vec<u8> = Vec::with_capacity(n + n / 8 + 16);
    let mut grp: Vec<u8> = Vec::with_capacity(64);
    let mut m = Matcher::new(sym, min_len);
    let max_len = 15 + min_count;
    let mut flags: u32 = 0;
    let mut ops = 0;
    let mut i = 0;
    while i < n {
        if let Some((len, off)) = m.find(i, max_len) {
            let tok = ((off as u32) << 4) | (len - min_count) as u32;
            grp.push((tok & 0xFF) as u8);
            grp.push((tok >> 8) as u8);
            i += len;
        } else {
            flags |= 1 << ops;
            let v = sym[i];
            for k in (0..unit_size).rev() {
                grp.push((v >> (8 * k)) as u8);
            }
            i += 1;
        }
        ops += 1;
        if ops == 8 {
            out.push(flags as u8);
            out.extend_from_slice(&grp);
            grp.clear();
            flags = 0;
            ops = 0;
        }
    }
    if ops > 0 {
        out.push(flags as u8);
        out.extend_from_slice(&grp);
    }
    out
}
