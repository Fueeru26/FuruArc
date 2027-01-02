//! FLAC frame encoder, twin of `FlacWriter.encodeBlock` in core/audio/AudioWriters.kt: one block (up to 4096 samples,
//! mono or stereo, 16-bit) becomes one complete FLAC frame. STREAMINFO, MD5 and file I/O stay in Kotlin.
//! The Vorbis / MP3 writers only wrap third-party Java encoders and are not ported.

const BLOCK: usize = 4096;

struct Plan {
    kind: u8, // 0 constant, 1 verbatim, 2 fixed predictor
    order: usize,
    bits: i64,
    part_order: u32,
    params: [u8; 256],
    resid: Vec<i32>,
}

#[inline]
fn zigzag(v: i32) -> u64 {
    (v.wrapping_shl(1) ^ (v >> 31)) as u32 as u64
}

fn residual(s: &[i32], order: usize, r: &mut [i32]) {
    let n = s.len();
    match order {
        0 => r[..n].copy_from_slice(s),
        1 => for i in 1..n { r[i] = s[i].wrapping_sub(s[i - 1]) },
        2 => for i in 2..n { r[i] = s[i].wrapping_sub(2i32.wrapping_mul(s[i - 1])).wrapping_add(s[i - 2]) },
        3 => for i in 3..n {
            r[i] = s[i].wrapping_sub(3i32.wrapping_mul(s[i - 1])).wrapping_add(3i32.wrapping_mul(s[i - 2])).wrapping_sub(s[i - 3])
        },
        _ => for i in 4..n {
            r[i] = s[i].wrapping_sub(4i32.wrapping_mul(s[i - 1])).wrapping_add(6i32.wrapping_mul(s[i - 2]))
                .wrapping_sub(4i32.wrapping_mul(s[i - 3])).wrapping_add(s[i - 4])
        },
    }
}

fn rice_cost(r: &[i32], order: usize, n: usize, po: u32, mut params: Option<&mut [u8; 256]>) -> i64 {
    let psize = n >> po;
    let mut total = 0i64;
    let mut pos = order;
    for p in 0..(1usize << po) {
        let end = (p + 1) * psize;
        let part = &r[pos..end];
        let cnt = part.len() as u64;
        let sum: u64 = part.iter().map(|&v| zigzag(v)).sum();
        let mut k0 = 0u32;
        if cnt > 0 {
            let mean = sum / cnt;
            while k0 < 14 && (1u64 << (k0 + 1)) <= mean { k0 += 1 }
        }
        let mut best_k = k0;
        let mut best = i64::MAX;
        for k in k0.saturating_sub(1)..=(k0 + 1).min(14) {
            let b = part.iter().map(|&v| zigzag(v) >> k).sum::<u64>() + cnt * (1 + k as u64);
            if (b as i64) < best { best = b as i64; best_k = k }
        }
        total += 4 + best;
        if let Some(out) = params.as_deref_mut() { out[p] = best_k as u8 }
        pos = end;
    }
    total
}

fn plan(sig: &[i32], bps: u32) -> Plan {
    let n = sig.len();
    let mut out = Plan { kind: 1, order: 0, bits: 0, part_order: 0, params: [0; 256], resid: Vec::new() };
    if sig.iter().all(|&v| v == sig[0]) {
        out.kind = 0;
        out.bits = 8 + bps as i64;
        return out;
    }
    out.bits = 8 + n as i64 * bps as i64;
    let mut work = vec![0i32; n];
    out.resid = vec![0i32; n];
    for order in 0..=4usize.min(n - 1) {
        residual(sig, order, &mut work);
        let mut max_po = 0u32;
        while max_po < 8 && n % (1usize << (max_po + 1)) == 0 && (n >> (max_po + 1)) > order { max_po += 1 }
        let mut best = i64::MAX;
        let mut best_po = 0;
        for po in 0..=max_po {
            let c = rice_cost(&work, order, n, po, None);
            if c < best { best = c; best_po = po }
        }
        let total = 8 + order as i64 * bps as i64 + 2 + 4 + best;
        if total < out.bits {
            out.kind = 2;
            out.order = order;
            out.bits = total;
            out.part_order = best_po;
            rice_cost(&work, order, n, best_po, Some(&mut out.params));
            out.resid.copy_from_slice(&work);
        }
    }
    out
}

struct Bits {
    buf: Vec<u8>,
    acc: u64,
    n: u32,
}

impl Bits {
    /// Appends the low `bits` bits of `v` (bits <= 40).
    fn put(&mut self, v: u64, bits: u32) {
        let mut left = bits;
        while left > 0 {
            let take = left.min(32);
            self.acc = (self.acc << take) | ((v >> (left - take)) & ((1u64 << take) - 1));
            self.n += take;
            left -= take;
            while self.n >= 8 {
                self.buf.push((self.acc >> (self.n - 8)) as u8);
                self.n -= 8;
            }
            self.acc &= (1u64 << self.n) - 1;
        }
    }
    fn unary(&mut self, mut q: u64) {
        while q >= 32 { self.put(0, 32); q -= 32 }
        self.put(1, q as u32 + 1);
    }
    fn align(&mut self) {
        if self.n > 0 { self.put(0, 8 - self.n) }
    }
}

fn write_sub(bw: &mut Bits, sig: &[i32], bps: u32, pl: &Plan) {
    match pl.kind {
        0 => { bw.put(0, 8); bw.put(sig[0] as u64, bps) }
        1 => { bw.put(2, 8); for &v in sig { bw.put(v as u64, bps) } }
        _ => {
            bw.put(((0b001000 | pl.order) << 1) as u64, 8);
            for &v in &sig[..pl.order] { bw.put(v as u64, bps) }
            bw.put(0, 2);
            bw.put(pl.part_order as u64, 4);
            let psize = sig.len() >> pl.part_order;
            let mut pos = pl.order;
            for p in 0..(1usize << pl.part_order) {
                let end = (p + 1) * psize;
                let k = pl.params[p] as u32;
                bw.put(k as u64, 4);
                for &v in &pl.resid[pos..end] {
                    let u = zigzag(v);
                    bw.unary(u >> k);
                    if k > 0 { bw.put(u & ((1u64 << k) - 1), k) }
                }
                pos = end;
            }
        }
    }
}

fn crc8(b: &[u8]) -> u8 {
    let mut t = [0u8; 256];
    for (i, e) in t.iter_mut().enumerate() {
        let mut c = i as u8;
        for _ in 0..8 { c = if c & 0x80 != 0 { (c << 1) ^ 0x07 } else { c << 1 } }
        *e = c;
    }
    b.iter().fold(0u8, |c, &x| t[(c ^ x) as usize])
}

fn crc16(b: &[u8]) -> u16 {
    let mut t = [0u16; 256];
    for (i, e) in t.iter_mut().enumerate() {
        let mut c = (i as u16) << 8;
        for _ in 0..8 { c = if c & 0x8000 != 0 { (c << 1) ^ 0x8005 } else { c << 1 } }
        *e = c;
    }
    b.iter().fold(0u16, |c, &x| (c << 8) ^ t[((c >> 8) as u8 ^ x) as usize])
}

/// Encodes one frame. `right` = None for mono. Returns None for invalid input.
pub fn flac_frame(left: &[i32], right: Option<&[i32]>, frame_no: u64) -> Option<Vec<u8>> {
    let n = left.len();
    if n == 0 || n > BLOCK || right.map_or(false, |r| r.len() != n) {
        return None;
    }
    // (channel assignment, subframes)
    let (assign, subs): (u64, Vec<(Vec<i32>, u32, Plan)>) = match right {
        None => (0, vec![(left.to_vec(), 16, plan(left, 16))]),
        Some(r) => {
            let side: Vec<i32> = left.iter().zip(r).map(|(&a, &b)| a.wrapping_sub(b)).collect();
            let mid: Vec<i32> = left.iter().zip(r).map(|(&a, &b)| a.wrapping_add(b) >> 1).collect();
            let (pl, pr, ps, pm) = (plan(left, 16), plan(r, 16), plan(&side, 17), plan(&mid, 16));
            let c_lr = pl.bits + pr.bits;
            let c_ls = pl.bits + ps.bits;
            let c_sr = ps.bits + pr.bits;
            let c_ms = pm.bits + ps.bits;
            let best = c_lr.min(c_ls).min(c_sr.min(c_ms));
            if best == c_lr {
                (1, vec![(left.to_vec(), 16, pl), (r.to_vec(), 16, pr)])
            } else if best == c_ls {
                (8, vec![(left.to_vec(), 16, pl), (side, 17, ps)])
            } else if best == c_sr {
                (9, vec![(side, 17, ps), (r.to_vec(), 16, pr)])
            } else {
                (10, vec![(mid, 16, pm), (side, 17, ps)])
            }
        }
    };
    let mut bw = Bits { buf: Vec::with_capacity(n * 5 + 64), acc: 0, n: 0 };
    bw.put(0xFFF8, 16);
    bw.put(if n == BLOCK { 12 } else { 7 }, 4);
    bw.put(0, 4);
    bw.put(assign, 4);
    bw.put(4, 3);
    bw.put(0, 1);
    let f = frame_no;
    if f < 0x80 {
        bw.put(f, 8);
    } else {
        // UTF-8 style number: lead byte prefix and number of continuation bytes
        let (lead, cont): (u64, u32) = match f {
            _ if f < 0x800 => (0xC0, 1),
            _ if f < 0x10000 => (0xE0, 2),
            _ if f < 0x200000 => (0xF0, 3),
            _ if f < 0x4000000 => (0xF8, 4),
            _ => (0xFC, 5),
        };
        bw.put(lead | (f >> (6 * cont)), 8);
        for i in (0..cont).rev() { bw.put(0x80 | ((f >> (6 * i)) & 0x3F), 8) }
    }
    if n != BLOCK { bw.put(n as u64 - 1, 16) }
    let c = crc8(&bw.buf);
    bw.put(c as u64, 8);
    for (sig, bps, pl) in &subs { write_sub(&mut bw, sig, *bps, pl) }
    bw.align();
    let c = crc16(&bw.buf);
    bw.put(c as u64, 16);
    Some(bw.buf)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn frame_header_and_invalid_input() {
        let v = flac_frame(&[5; 16], Some(&[5; 16]), 0).unwrap();
        assert_eq!(&v[..2], &[0xFF, 0xF8]);
        assert!(flac_frame(&[], None, 0).is_none());
        assert!(flac_frame(&[1, 2], Some(&[1]), 0).is_none());
    }
}
