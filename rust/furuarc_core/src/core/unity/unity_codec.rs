//! LZMA1 and LZ4 block decoders, twin of core/unity/UnityCodec.kt. None = bad data -> Kotlin runs and reports it.

const MAX_OUT: usize = 512 << 20;

struct Rc<'a> { d: &'a [u8], p: usize, range: u32, code: u32 }

impl Rc<'_> {
    fn norm(&mut self) {
        if self.range < 1 << 24 {
            self.range <<= 8;
            let b = self.d.get(self.p).copied().unwrap_or(0);
            self.p += 1;
            self.code = (self.code << 8) | b as u32;
        }
    }
    fn bit(&mut self, p: &mut u16) -> u32 {
        let bound = (self.range >> 11) * *p as u32;
        let r = if self.code < bound { self.range = bound; *p += (2048 - *p) >> 5; 0 }
        else { self.range -= bound; self.code -= bound; *p -= *p >> 5; 1 };
        self.norm();
        r
    }
    fn direct(&mut self, n: u32) -> u64 {
        let mut res = 0;
        for _ in 0..n {
            self.range >>= 1;
            let b = (self.code >= self.range) as u64;
            if b == 1 { self.code -= self.range; }
            res = (res << 1) | b;
            self.norm();
        }
        res
    }
    fn tree(&mut self, pr: &mut [u16], base: usize, nb: u32) -> u32 {
        let mut m = 1;
        for _ in 0..nb { m = (m << 1) | self.bit(&mut pr[base + m as usize]); }
        m - (1 << nb)
    }
    fn rtree(&mut self, pr: &mut [u16], base: usize, nb: u32) -> u32 {
        let (mut m, mut s) = (1u32, 0);
        for k in 0..nb {
            let b = self.bit(&mut pr[base + m as usize]);
            m = (m << 1) | b;
            s |= b << k;
        }
        s
    }
}

struct Len { c: u16, c2: u16, low: [u16; 128], mid: [u16; 128], high: [u16; 256] }

impl Len {
    fn new() -> Self { Len { c: 1024, c2: 1024, low: [1024; 128], mid: [1024; 128], high: [1024; 256] } }
    fn dec(&mut self, rc: &mut Rc, ps: usize) -> u32 {
        if rc.bit(&mut self.c) == 0 { return rc.tree(&mut self.low, ps << 3, 3); }
        if rc.bit(&mut self.c2) == 0 { return 8 + rc.tree(&mut self.mid, ps << 3, 3); }
        16 + rc.tree(&mut self.high, 0, 8)
    }
}

/// [inp] = 5 property bytes followed by the raw stream.
pub fn lzma(inp: &[u8], n: usize) -> Option<Vec<u8>> {
    if inp.len() < 10 || n > MAX_OUT || inp[0] >= 225 { return None; }
    let d = inp[0] as u32;
    let (lc, lp, pb) = (d % 9, d / 9 % 5, d / 45);
    let mut rc = Rc { d: &inp[5..], p: 5, range: u32::MAX, code: 0 };
    rc.code = u32::from_be_bytes([rc.d[1], rc.d[2], rc.d[3], rc.d[4]]);
    let mut out = vec![0u8; n];
    let (mut is_m, mut r0l) = ([1024u16; 192], [1024u16; 192]);
    let (mut is_r, mut g0, mut g1, mut g2) = ([1024u16; 12], [1024u16; 12], [1024u16; 12], [1024u16; 12]);
    let (mut slot_p, mut pos_dec, mut align) = ([1024u16; 256], [1024u16; 115], [1024u16; 16]);
    let (mut ln, mut rl) = (Len::new(), Len::new());
    let mut lit = vec![1024u16; 0x300 << (lc + lp)];
    let (mut state, mut pos) = (0usize, 0usize);
    let (mut r0, mut r1, mut r2, mut r3) = (0u64, 0u64, 0u64, 0u64);
    // index of the byte at distance r (0 = previous byte)
    let back = |pos: usize, r: u64| (pos as u64).checked_sub(r + 1).map(|x| x as usize);
    while pos < n {
        let ps = pos & ((1 << pb) - 1);
        if rc.bit(&mut is_m[(state << 4) + ps]) == 0 {
            let prev = if pos > 0 { out[pos - 1] as usize } else { 0 };
            let base = 0x300 * (((pos & ((1 << lp) - 1)) << lc) + (prev >> (8 - lc)));
            let mut sym = 1usize;
            if state >= 7 {
                let mut mb = out[back(pos, r0)?] as usize;
                while sym < 0x100 {
                    let m = (mb >> 7) & 1;
                    mb = (mb << 1) & 0xFF;
                    let b = rc.bit(&mut lit[base + ((1 + m) << 8) + sym]) as usize;
                    sym = (sym << 1) | b;
                    if m != b { break; }
                }
            }
            while sym < 0x100 { sym = (sym << 1) | rc.bit(&mut lit[base + sym]) as usize; }
            out[pos] = sym as u8;
            pos += 1;
            state = if state < 4 { 0 } else if state < 10 { state - 3 } else { state - 6 };
            continue;
        }
        let l;
        if rc.bit(&mut is_r[state]) == 0 {
            r3 = r2; r2 = r1; r1 = r0;
            l = ln.dec(&mut rc, ps);
            state = if state < 7 { 7 } else { 10 };
            let slot = rc.tree(&mut slot_p, (l.min(3) as usize) << 6, 6);
            if slot < 4 { r0 = slot as u64; } else {
                let nd = (slot >> 1) - 1;
                r0 = (2 | (slot & 1) as u64) << nd;
                if slot < 14 {
                    r0 += rc.rtree(&mut pos_dec, (r0 - slot as u64) as usize, nd) as u64;
                } else {
                    r0 += rc.direct(nd - 4) << 4;
                    r0 += rc.rtree(&mut align, 0, 4) as u64;
                }
            }
            if r0 == u32::MAX as u64 { break; }
        } else {
            if rc.bit(&mut g0[state]) == 0 {
                if rc.bit(&mut r0l[(state << 4) + ps]) == 0 {
                    state = if state < 7 { 9 } else { 11 };
                    out[pos] = out[back(pos, r0)?];
                    pos += 1;
                    continue;
                }
            } else {
                let dist;
                if rc.bit(&mut g1[state]) == 0 { dist = r1; } else {
                    if rc.bit(&mut g2[state]) == 0 { dist = r2; } else { dist = r3; r3 = r2; }
                    r2 = r1;
                }
                r1 = r0; r0 = dist;
            }
            l = rl.dec(&mut rc, ps);
            state = if state < 7 { 8 } else { 11 };
        }
        let src = back(pos, r0)?;
        let cnt = (l as usize + 2).min(n - pos);
        for k in 0..cnt { out[pos + k] = out[src + k]; }
        pos += cnt;
    }
    if pos < n { None } else { Some(out) }
}

/// One LZ4 block into exactly [n] bytes.
pub fn lz4(inp: &[u8], n: usize) -> Option<Vec<u8>> {
    if n > MAX_OUT { return None; }
    let mut out = Vec::with_capacity(n);
    let mut ip = 0;
    let ext = |ip: &mut usize, mut v: usize| {
        if v == 15 {
            loop {
                let b = *inp.get(*ip)?;
                *ip += 1;
                v += b as usize;
                if b != 255 { break; }
            }
        }
        Some(v)
    };
    while ip < inp.len() {
        let tok = inp[ip] as usize;
        ip += 1;
        let lit = ext(&mut ip, tok >> 4)?;
        if lit > inp.len() - ip || lit > n - out.len() { return None; }
        out.extend_from_slice(&inp[ip..ip + lit]);
        ip += lit;
        if ip >= inp.len() { break; }
        let dist = u16::from_le_bytes([inp[ip], *inp.get(ip + 1)?]) as usize;
        ip += 2;
        let ml = ext(&mut ip, tok & 15)? + 4;
        if dist == 0 || dist > out.len() || ml > n - out.len() { return None; }
        let s = out.len() - dist;
        if dist >= ml { out.extend_from_within(s..s + ml); } else { for k in 0..ml { let b = out[s + k]; out.push(b); } }
    }
    if out.len() == n { Some(out) } else { None }
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn lz4_basic() {
        assert_eq!(lz4(&[0x14, b'a', 1, 0], 9), Some(vec![b'a'; 9]));
        assert_eq!(lz4(&[0x14, b'a', 2, 0], 9), None);
        assert_eq!(lzma(&[0; 4], 4), None);
    }
}
