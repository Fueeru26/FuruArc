//! Twin of core/image/EntisCodec.kt (NOA archives): BSHF block decryption and ERISA-N "Nemesis" decompression.
//! Any condition where Kotlin would throw returns None/false, so the Kotlin code runs and reports the error.

const TOTAL_LIMIT: i64 = 0x2000;
const SYM_MAX: usize = 0x101;
const SUB_MAX: usize = 0x80;
const SLOT_MAX: usize = 0x800;
const ESC: i32 = -1;
const SHIFT: [u32; 4] = [1, 3, 4, 5];
const NEW_LIMIT: [u32; 4] = [0x01, 0x08, 0x10, 0x20];
const MASK32: i64 = 0xFFFF_FFFF;

/// dest[i] = bit position (from the MSB of byte 0) where source bit i lands.
fn permutation(key: &[u8], pass: usize) -> [u8; 256] {
    let mut mask = [0u8; 32];
    let mut dest = [0u8; 256];
    let (mut pos, mut bit) = (pass, 0usize);
    for d in dest.iter_mut() {
        bit = (bit + key[pos] as usize) & 0xFF;
        pos += 1;
        if pos >= key.len() { pos = 0 }
        let mut off = bit >> 3;
        let mut m = 0x80u8 >> (bit & 7);
        while mask[off] == 0xFF {
            bit = (bit + 8) & 0xFF;
            off = bit >> 3;
        }
        while mask[off] & m != 0 {
            bit += 1;
            m >>= 1;
            if m == 0 {
                bit = (bit + 8) & 0xFF;
                off = bit >> 3;
                m = 0x80;
            }
        }
        mask[off] |= m;
        *d = (off as u32 * 8 + m.leading_zeros()) as u8;
    }
    dest
}

/// Decrypts the first `len` bytes (rounded down to 32) in place. False = nothing was changed.
pub fn bshf_decrypt(buf: &mut [u8], len: usize, key: &[u8]) -> bool {
    if len > buf.len() || key.is_empty() {
        return false;
    }
    let mut cache: Vec<Option<[u8; 256]>> = vec![None; key.len()];
    for (n, block) in buf[..len / 32 * 32].chunks_exact_mut(32).enumerate() {
        let pass = n % key.len();
        let perm = cache[pass].get_or_insert_with(|| permutation(key, pass));
        let mut out = [0u8; 32];
        for (i, &d) in perm.iter().enumerate() {
            if block[i >> 3] & (0x80 >> (i & 7)) != 0 {
                out[(d >> 3) as usize] |= 0x80 >> (d & 7);
            }
        }
        block.copy_from_slice(&out);
    }
    true
}

#[derive(Clone)]
struct Prob {
    total: i64,
    sorts: usize,
    occ: [u32; SYM_MAX],
    sym: [i32; SYM_MAX],
    sub_occ: [u32; SUB_MAX],
    sub_sym: [i32; SUB_MAX],
}

impl Prob {
    fn empty() -> Prob {
        Prob { total: 0, sorts: 0, occ: [0; SYM_MAX], sym: [0; SYM_MAX], sub_occ: [0; SUB_MAX], sub_sym: [-1; SUB_MAX] }
    }
    fn new() -> Prob {
        let mut p = Prob::empty();
        p.total = SYM_MAX as i64;
        p.sorts = SYM_MAX;
        p.occ = [1; SYM_MAX];
        for i in 0..0x100 { p.sym[i] = i as i32 }
        p.sym[0x100] = ESC;
        p
    }
    fn increase(&mut self, mut index: usize) {
        self.occ[index] += 1;
        let o = self.occ[index];
        let s = self.sym[index];
        while index > 0 && self.occ[index - 1] < o {
            self.occ[index] = self.occ[index - 1];
            self.sym[index] = self.sym[index - 1];
            index -= 1;
        }
        self.occ[index] = o;
        self.sym[index] = s;
        self.total += 1;
        if self.total >= TOTAL_LIMIT {
            self.total = 0;
            for i in 0..self.sorts {
                self.occ[i] = (self.occ[i] + 1) >> 1;
                self.total += self.occ[i] as i64;
            }
            for v in self.sub_occ.iter_mut() { *v >>= 1 }
        }
    }
    /// False when the table is full (Kotlin throws there).
    fn add(&mut self, symbol: i32) -> bool {
        let i = self.sorts;
        if i >= SYM_MAX { return false }
        self.sym[i] = symbol;
        self.occ[i] = 1;
        self.sorts += 1;
        self.total += 1;
        true
    }
}

struct Coder<'a> {
    data: &'a [u8],
    pos: usize,
    count: u32,
    word: u32,
    code: i64,
    augend: i64,
    post: u32,
}

impl Coder<'_> {
    fn prefetch(&mut self) -> bool {
        if self.count == 0 {
            if self.pos >= self.data.len() { return false }
            let mut v = 0u32;
            for k in 0..4 { v = (v << 8) | self.data.get(self.pos + k).copied().unwrap_or(0) as u32 }
            self.pos += 4;
            self.word = v;
            self.count = 32;
        }
        true
    }
    /// 0 or -1 for a data bit; 1 only at the end of the data.
    fn bit(&mut self) -> i64 {
        if !self.prefetch() { return 1 }
        let v = (self.word as i32 >> 31) as i64;
        self.count -= 1;
        self.word <<= 1;
        v
    }
    /// Ok(None) = no symbol (Kotlin returns -1), Err = Kotlin would throw.
    fn index(&mut self, m: &Prob) -> Result<Option<usize>, ()> {
        let acc = ((self.code * m.total) & MASK32) / self.augend;
        if acc >= TOTAL_LIMIT { return Ok(None) }
        let mut i = 0usize;
        let mut w = (acc & 0xFFFF) as u32;
        let mut below = 0i64;
        let occurred;
        loop {
            let o = m.occ[i];
            if w < o { occurred = o as i64; break }
            w -= o;
            below += o as i64;
            i += 1;
            if i >= m.sorts { return Ok(None) }
        }
        if m.total == 0 { return Err(()) }
        self.code = (self.code - (((self.augend * below + m.total - 1) & MASK32) / m.total)) & MASK32;
        self.augend = ((self.augend * occurred) & MASK32) / m.total;
        if self.augend == 0 { return Ok(None) }
        while self.augend & 0x8000 == 0 {
            let mut b = self.bit();
            if b == 1 {
                self.post += 1;
                if self.post >= 256 { return Ok(None) }
                b = 0;
            }
            self.code = ((self.code << 1) | (b & 1)) & MASK32;
            self.augend <<= 1;
        }
        self.code &= 0xFFFF;
        Ok(Some(i))
    }
    fn symbol(&mut self, m: &mut Prob) -> Result<i32, ()> {
        match self.index(m)? {
            Some(i) => {
                let s = m.sym[i];
                m.increase(i);
                Ok(s)
            }
            None => Ok(ESC),
        }
    }
}

/// Decompresses up to `out_len` bytes; the result is shorter when the stream ends early.
pub fn nemesis_decode(data: &[u8], out_len: usize) -> Option<Vec<u8>> {
    let mut out: Vec<u8> = Vec::new();
    out.try_reserve_exact(out_len).ok()?;

    let mut c = Coder { data, pos: 0, count: 0, word: 0, code: 0, augend: 0xFFFF, post: 0 };
    for _ in 0..32 { // initial code register: 32 bits, fewer if the input is empty
        if !c.prefetch() { break }
        c.code = ((c.code << 1) | (c.bit() & 1)) & MASK32;
    }
    // models[0] = base model, models[1 + slot] = context models
    let mut models: Vec<Prob> = vec![Prob::new()];
    let (mut phrase_len, mut phrase_idx, mut run_len) = (Prob::new(), Prob::new(), Prob::new());
    let mut buf = vec![0u8; 0x10000];
    let mut lookup: Vec<(usize, [usize; 256])> = vec![(0, [0; 256]); 256];
    let mut n_index = 0usize;
    let mut left = 0usize;
    let mut next: Option<usize> = Some(0);
    let mut last = [0u32; 4];
    let mut last_pos = 0usize;

    macro_rules! emit {
        ($b:expr) => {{
            let b: u8 = $b;
            last[last_pos] = b as u32;
            last_pos = (last_pos + 1) & 3;
            let ph = &mut lookup[b as usize];
            ph.1[ph.0] = n_index;
            ph.0 = (ph.0 + 1) & 0xFF;
            buf[n_index] = b;
            n_index = (n_index + 1) & 0xFFFF;
            out.push(b);
        }};
    }

    while out.len() < out_len {
        if left > 0 {
            let n = left.min(out_len - out.len());
            let mut s = buf[n_index.wrapping_sub(1) & 0xFFFF];
            for _ in 0..n {
                if let Some(p) = next {
                    s = buf[p];
                    next = Some((p + 1) & 0xFFFF);
                }
                emit!(s);
            }
            left -= n;
            continue;
        }
        let mut model = 0usize;
        let mut deg = 0usize;
        while deg < 4 {
            let il = (last[(last_pos + 3 - deg) & 3] >> SHIFT[deg]) as usize;
            let s = models[model].sub_sym[il];
            if s < 0 { break }
            model = s as usize + 1; // slots are only assigned when created, so always in range
            deg += 1;
        }
        let i = match c.index(&models[model]).ok()? { Some(i) => i, None => break };
        let mut sym = models[model].sym[i];
        models[model].increase(i);
        let mut phrase = false;
        if sym == ESC {
            if model != 0 {
                let j = match c.index(&models[0]).ok()? { Some(j) => j, None => break };
                sym = models[0].sym[j];
                models[0].increase(j);
                if sym == ESC { phrase = true } else if !models[model].add(sym) { return None }
            } else {
                phrase = true;
            }
        }
        if phrase {
            let pi = c.symbol(&mut phrase_idx).ok()?;
            if pi == ESC { break }
            let len = c.symbol(if pi == 0 { &mut run_len } else { &mut phrase_len }).ok()?;
            if len == ESC { break }
            let last_sym = buf[n_index.wrapping_sub(1) & 0xFFFF];
            let ph = &lookup[last_sym as usize];
            left = len as usize;
            next = if pi == 0 {
                None
            } else {
                let p = ph.1[(ph.0 as i32 - pi) as usize & 0xFF];
                if buf[p] != last_sym { return None }
                Some((p + 1) & 0xFFFF)
            };
            continue;
        }
        let b = (sym & 0xFF) as u8;
        emit!(b);

        if models.len() - 1 < SLOT_MAX && deg < 4 {
            let first = (b >> SHIFT[deg]) as usize;
            models[model].sub_occ[first] += 1;
            if models[model].sub_occ[first] >= NEW_LIMIT[deg] {
                let mut m = 0usize;
                let mut d = 0usize;
                let mut s = first;
                while d <= deg {
                    s = (last[(last_pos + 3 - d) & 3] >> SHIFT[d]) as usize;
                    let sub = models[m].sub_sym[s];
                    if sub < 0 { break }
                    m = sub as usize + 1;
                    d += 1;
                }
                if d <= deg && models[m].sub_sym[s] < 0 {
                    let parent = &models[model];
                    let mut nw = Prob::empty();
                    let mut j = 0;
                    for k in 0..parent.sorts {
                        let o = parent.occ[k] >> 4;
                        if o > 0 && parent.sym[k] != ESC {
                            nw.total += o as i64;
                            nw.occ[j] = o;
                            nw.sym[j] = parent.sym[k];
                            j += 1;
                        }
                    }
                    nw.total += 1;
                    nw.occ[j] = 1;
                    nw.sym[j] = ESC;
                    nw.sorts = j + 1;
                    models[m].sub_sym[s] = models.len() as i32 - 1;
                    models.push(nw);
                }
            }
        }
    }
    Some(out)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn bounds() {
        let mut b = [1u8; 40];
        assert!(!bshf_decrypt(&mut b, 41, &[1; 32]));
        assert!(bshf_decrypt(&mut b, 40, &[1; 32]));
        assert_eq!(&b[32..], &[1; 8]);
        assert_eq!(nemesis_decode(&[], 0), Some(vec![]));
    }
}
