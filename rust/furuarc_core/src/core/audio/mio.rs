//! Twin of the chunk decoding loop of `MioAudio.decodeMio` (core/audio/AudMio.kt): ERINA Huffman, ERISA arithmetic
//! words, lossless PCM and LOT/DCT (mono, stereo, MSS). Container parsing and error texts stay in Kotlin.
//! Every case where Kotlin would fail returns None (or panics, caught by the JNI layer), so Kotlin runs and reports it.

use crate::core::image::eri::{HTree, Prob};
use std::f64::consts::PI;

const FLAG: i32 = i32::MIN;
const H_ESCAPE: i32 = 0x7FFF_FFFF;
const H_NULL: i32 = 0x8000;
const ROOT: usize = 0x200;
const CV_LOSSLESS: i32 = 0x0302_0000;
const CV_LOT: i32 = 5;
const ARCH_NEMESIS: i32 = -16;
const LEAD: i32 = 1;
/// Larger chunks are left to Kotlin, so a bad header cannot make Rust abort on allocation.
const MAX_CHUNK_VALUES: usize = 8 << 20;

pub struct Info {
    pub transformation: i32,
    pub architecture: i32,
    pub channels: usize,
    pub bps: i32,
    pub subband: i32,
}

// ---------------------------------------------------------------- bit context

struct Ctx<'a> {
    d: &'a [u8],
    pos: usize,
    end: usize,
    count: u32,
    word: u32,
    n_length: i64,
    trees: Vec<HTree>,
    last_tree: usize,
    code: i64,
    augend: i64,
    post: u32,
    models: Vec<Prob>,
    extra: Vec<Prob>, // phrase index, phrase length, run length
    last_prob: usize,
}

impl Ctx<'_> {
    fn prefetch(&mut self) -> bool {
        if self.count == 0 {
            if self.pos >= self.end { return false }
            let mut v = 0u32;
            for k in 0..4 {
                v = (v << 8) | if self.pos + k < self.end { self.d[self.pos + k] as u32 } else { 0 };
            }
            self.pos += 4;
            self.word = v;
            self.count = 32;
        }
        true
    }

    fn take(&mut self) -> u32 {
        let b = self.word >> 31;
        self.word <<= 1;
        self.count -= 1;
        b
    }

    /// 0 / -1 for bits, 1 when the data is exhausted.
    fn bit(&mut self) -> i32 {
        if !self.prefetch() { return 1 }
        -(self.take() as i32)
    }

    fn bits(&mut self, mut n: u32) -> i32 {
        let mut code = 0u32;
        while n != 0 {
            if !self.prefetch() { break }
            let c = n.min(self.count);
            code = (if c >= 32 { 0 } else { code << c }) | (self.word >> (32 - c));
            n -= c;
            self.count -= c;
            self.word = if c >= 32 { 0 } else { self.word << c };
        }
        code as i32
    }

    fn gamma(&mut self) -> i32 {
        if !self.prefetch() { return 0 }
        if self.take() == 0 { return 1 }
        let (mut code, mut base) = (0i32, 2i32);
        loop {
            if !self.prefetch() { return 0 }
            let d = self.take() as i32;
            code = (code << 1) | d;
            if !self.prefetch() { return 0 }
            if self.take() == 0 { return code.wrapping_add(base) }
            base <<= 1;
        }
    }

    fn prepare_huffman(&mut self) {
        self.n_length = 0;
        self.trees = vec![HTree::new(); 0x101];
        self.last_tree = 0;
    }

    fn huffman(&mut self, t: usize, escape_gamma: bool) -> i32 {
        if self.trees[t].escape != H_NULL {
            let mut child = self.trees[t].ch[ROOT];
            let entry = loop {
                if !self.prefetch() { return H_ESCAPE }
                let e = (child + self.take() as i32) as usize;
                child = self.trees[t].ch[e];
                if child & FLAG != 0 { break e }
            };
            self.trees[t].increase(entry);
            let code = child & !FLAG;
            if code != H_ESCAPE { return code }
        }
        let code = if escape_gamma {
            let c = self.gamma();
            if c == -1 { return H_ESCAPE }
            c
        } else {
            self.bits(8)
        };
        self.trees[t].add_new_entry(code);
        code
    }

    fn decode_bytes(&mut self, dst: &mut [u8], count: usize) -> Option<usize> {
        if self.trees.is_empty() { return None }
        let mut tree = self.last_tree;
        let mut i = 0usize;
        if self.n_length > 0 {
            let len = self.n_length.min(count as i64) as usize;
            self.n_length -= len as i64;
            dst[..len].fill(0);
            i = len;
        }
        while i < count {
            let symbol = self.huffman(tree, false);
            if symbol == H_ESCAPE { break }
            dst[i] = symbol as u8;
            i += 1;
            if symbol == 0 {
                let mut len = self.huffman(0x100, true);
                if len == H_ESCAPE { break }
                len = len.wrapping_sub(1);
                if len != 0 {
                    self.n_length = len as i64;
                    if (i as i32).wrapping_add(len) > count as i32 { len = (count - i) as i32 }
                    self.n_length -= len as i64;
                    if len > 0 {
                        dst[i..i + len as usize].fill(0);
                        i += len as usize;
                    }
                }
            }
            tree = (symbol & 0xFF) as usize;
        }
        self.last_tree = tree;
        Some(i)
    }

    fn init_erisa(&mut self) {
        self.n_length = 0;
        self.code = self.bits(32) as u32 as i64;
        self.augend = 0xFFFF;
        self.post = 0;
    }

    fn prepare_erisa(&mut self) {
        self.models = vec![Prob::new(); 0x101];
        self.extra = vec![Prob::new(); 3];
        self.last_prob = 0;
        self.init_erisa();
    }

    /// Index of the decoded symbol in `p` (0..=0x100 models, 0x101.. extra), None = stop.
    fn index(&mut self, p: usize) -> Option<usize> {
        let m = if p <= 0x100 { &self.models[p] } else { &self.extra[p - 0x101] };
        let total = m.total as i64;
        let acc = ((self.code * total) & 0xFFFF_FFFF) / self.augend;
        if acc >= 0x2000 { return None }
        let mut w = acc as u32;
        let mut below = 0i64;
        let mut i = 0usize;
        while w >= m.occ[i] {
            w -= m.occ[i];
            below += m.occ[i] as i64;
            i += 1;
            if i >= 0x101 { return None }
        }
        let occurred = m.occ[i] as i64;
        self.code = (self.code - ((self.augend * below + total - 1) & 0xFFFF_FFFF) / total) & 0xFFFF_FFFF;
        self.augend = ((self.augend * occurred) & 0xFFFF_FFFF) / total;
        if self.augend == 0 { return None }
        while self.augend & 0x8000 == 0 {
            let mut b = self.bit();
            if b == 1 {
                self.post += 1;
                if self.post >= 256 { return None }
                b = 0;
            }
            self.code = ((self.code << 1) | (b & 1) as i64) & 0xFFFF_FFFF;
            self.augend <<= 1;
        }
        self.code &= 0xFFFF;
        Some(i)
    }

    fn symbol(&mut self, p: usize) -> Option<i32> {
        let i = self.index(p)?;
        let m = if p <= 0x100 { &mut self.models[p] } else { &mut self.extra[p - 0x101] };
        let s = m.sym[i];
        m.increase(i);
        Some(s)
    }

    fn decode_words(&mut self, dst: &mut [i32]) -> Option<()> {
        if self.models.is_empty() { return None }
        let mut prob = self.last_prob;
        let mut i = 0;
        while i < dst.len() {
            if self.n_length > 0 {
                let cur = ((dst.len() - i) as i64).min(self.n_length) as usize;
                self.n_length -= cur as i64;
                dst[i..i + cur].fill(0);
                i += cur;
                continue;
            }
            // None = Kotlin decodes fewer words than asked and fails the chunk
            let s = self.symbol(prob)?;
            if s == -1 {
                let hi = self.symbol(0x101)?;
                let lo = self.symbol(0x102)?;
                dst[i] = ((hi << 8) | (lo & 0xFF)) as i16 as i32;
                i += 1;
                prob = 0x100;
            } else {
                dst[i] = s as i8 as i32;
                i += 1;
                prob = (s & 0xFF) as usize;
                if s == 0 {
                    // a failing run-length read ends the loop in Kotlin; harmless only if all words are done
                    match self.symbol(0x103) {
                        Some(r) => self.n_length = r as u32 as i64,
                        None if i == dst.len() => break,
                        None => return None,
                    }
                }
            }
        }
        self.last_prob = prob;
        Some(())
    }
}

// ---------------------------------------------------------------- DCT / LOT

struct Tables {
    k: Vec<Vec<f32>>,
    cos4: f32,
}

impl Tables {
    fn new() -> Tables {
        let mut k = vec![Vec::new()];
        for i in 1..12 {
            let n = 1usize << i;
            let nr = PI / (4.0 * n as f64);
            let mut ir = nr;
            k.push((0..n).map(|_| { let v = ir.cos() as f32; ir += nr + nr; v }).collect());
        }
        Tables { k, cos4: (PI / 4.0).cos() as f32 }
    }
}

fn create_revolve(degree: u32) -> Vec<(f32, f32)> {
    let num = 1usize << degree;
    let mut lc = 1;
    let mut n = num / 2;
    while n >= 8 { n /= 8; lc += 1 }
    let mut rev = vec![(0f32, 0f32); lc * 8]; // (sin, cos)
    let k = PI / (num * 2) as f64;
    let mut next = 0;
    let mut step = 2usize;
    loop {
        for i in 0..7 {
            let mut ws = 1.0f64;
            let mut a = 0.0f64;
            for j in 0..i {
                a += step as f64;
                ws = ws * rev[next + j].0 as f64 + rev[next + j].1 as f64 * (a * k).cos();
            }
            let r = ws.atan2(((a + step as f64) * k).cos());
            rev[next + i] = (r.sin() as f32, r.cos() as f32);
        }
        next += 7;
        step *= 8;
        if step >= num { break }
    }
    rev
}

fn rotate(s: &mut [f32], a: usize, b: usize, r: (f32, f32)) {
    let (r1, r2) = (s[a], s[b]);
    s[a] = r1 * r.1 + r2 * r.0;
    s[b] = r2 * r.1 - r1 * r.0;
}

fn odd_givens(s: &mut [f32], rev: &[(f32, f32)], degree: u32) {
    let num = 1usize << degree;
    let mut index = 1usize;
    let mut step = 2usize;
    let mut lc = (num / 2) / 8;
    let mut ri = 0usize;
    loop {
        ri += 7;
        index += step * 7;
        step *= 8;
        if lc <= 8 { break }
        lc /= 8;
    }
    let mut k = index as isize + step as isize * (lc as isize - 2);
    let mut j = lc as isize - 2;
    while j >= 0 {
        rotate(s, k as usize, k as usize + step, rev[ri + j as usize]);
        k -= step as isize;
        j -= 1;
    }
    while lc <= (num / 2) / 8 {
        ri -= 7;
        step /= 8;
        index -= step * 7;
        for i in 0..lc {
            let mut k = (i * (step * 8) + index + step * 6) as isize;
            for j in (0..7).rev() {
                rotate(s, k as usize, k as usize + step, rev[ri + j]);
                k -= step as isize;
            }
        }
        lc *= 8;
    }
}

fn iplot(s: &mut [f32], degree: u32) {
    for p in s[..1 << degree].chunks_exact_mut(2) {
        let (a, b) = (p[0], p[1]);
        p[0] = 0.5 * (a + b);
        p[1] = 0.5 * (a - b);
    }
}

fn ilot(dst: &mut [f32], s1: &[f32], s2: &[f32], degree: u32) {
    for i in (0..1usize << degree).step_by(2) {
        let (a, b) = (s1[i], s2[i + 1]);
        dst[i] = a + b;
        dst[i + 1] = a - b;
    }
}

/// `w` is both the source (at `s`) and the scratch area (at `wi`), as in the Kotlin recursion.
fn fdct(t: &Tables, dst: &mut [f32], di: usize, dint: usize, w: &mut [f32], s: usize, wi: usize, degree: u32) {
    if degree == 2 {
        let mut r = [w[s] + w[s + 3], w[s + 1] + w[s + 2], w[s] - w[s + 3], w[s + 1] - w[s + 2]];
        dst[di] = 0.5 * (r[0] + r[1]);
        dst[di + dint * 2] = t.cos4 * (r[0] - r[1]);
        r[2] = t.k[1][0] * r[2];
        r[3] = t.k[1][1] * r[3];
        r[0] = r[2] + r[3];
        r[1] = (2.0 * t.cos4) * (r[2] - r[3]);
        r[1] -= r[0];
        dst[di + dint] = r[0];
        dst[di + dint * 3] = r[1];
        return;
    }
    let num = 1usize << degree;
    let half = num >> 1;
    for i in 0..half {
        w[wi + i] = w[s + i] + w[s + num - i - 1];
        w[wi + i + half] = w[s + i] - w[s + num - i - 1];
    }
    let step = dint << 1;
    fdct(t, dst, di, step, w, wi, s, degree - 1);
    let s2 = wi + half;
    let d2 = di + dint;
    for i in 0..half { w[s2 + i] *= t.k[degree as usize - 1][i] }
    fdct(t, dst, d2, step, w, s2, wi, degree - 1);
    let mut nx = d2;
    for _ in 0..half { dst[nx] += dst[nx]; nx += step }
    nx = d2;
    for _ in 1..half { dst[nx + step] -= dst[nx]; nx += step }
}

fn fidct(t: &Tables, dst: &mut [f32], src: &[f32], s: usize, sint: usize, work: &mut [f32], degree: u32) {
    if degree == 2 {
        let a = src[s];
        let b = t.cos4 * src[s + sint * 2];
        let mut o = [a + b, a - b, 0.0, 0.0];
        let c = t.k[1][0] * src[s + sint];
        let d = t.k[1][1] * src[s + sint * 3];
        o[2] = c + d;
        o[3] = (2.0 * t.cos4) * (c - d);
        o[3] -= o[2];
        dst[0] = o[0] + o[2];
        dst[3] = o[0] - o[2];
        dst[1] = o[1] + o[3];
        dst[2] = o[1] - o[3];
        return;
    }
    let num = 1usize << degree;
    let half = num >> 1;
    let step = sint << 1;
    fidct(t, dst, src, s, step, work, degree - 1);
    let mut nx = s + sint;
    for i in 0..half { work[i] = src[nx] * t.k[degree as usize - 1][i]; nx += step }
    fdct(t, dst, half, 1, work, 0, half, degree - 1);
    for i in 0..half { dst[half + i] += dst[half + i] }
    for i in 1..half { dst[half + i] -= dst[half + i - 1] }
    for i in 0..half >> 1 {
        let r0 = dst[i] + dst[half + i];
        let r3 = dst[i] - dst[half + i];
        let r1 = dst[half - 1 - i] + dst[num - 1 - i];
        let r2 = dst[half - 1 - i] - dst[num - 1 - i];
        dst[i] = r0;
        dst[half - 1 - i] = r1;
        dst[half + i] = r2;
        dst[num - 1 - i] = r3;
    }
}

fn revolve2x2(b: &mut [f32], mut p: usize, mut q: usize, angle: i32, step: usize, count: usize) {
    let a = angle as f64 * PI / 8.0;
    let (sin, cos) = (a.sin() as f32, a.cos() as f32);
    for _ in 0..count {
        let (r1, r2) = (b[p], b[q]);
        b[p] = r1 * cos - r2 * sin;
        b[q] = r1 * sin + r2 * cos;
        p += step;
        q += step;
    }
}

fn round_words(dst: &mut [u8], mut d: usize, channels: usize, src: &[f32], count: usize) {
    for &r in &src[..count] {
        let v = if r >= 0.0 { (r as f64 + 0.5).floor() as i32 } else { (r as f64 - 0.5).ceil() as i32 };
        let v = v.clamp(-0x8000, 0x7FFF);
        dst[d] = v as u8;
        dst[d + 1] = (v >> 8) as u8;
        d += channels * 2;
    }
}

// ---------------------------------------------------------------- sound decoder

struct Decoder<'a> {
    info: &'a Info,
    t: Tables,
    revolves: Vec<Option<Vec<(f32, f32)>>>,
    // current block size
    degree: u32,
    num: usize,
    freq: [i32; 7],
    // buffers (grow only, sized like the Kotlin ones)
    b1: Vec<i32>,
    b2: Vec<i32>,
    b3: Vec<u8>,
    division: Vec<u8>,
    rev_code: Vec<u8>,
    weight: Vec<i32>,
    coef: Vec<i32>,
    matrix: Vec<f32>,
    internal: Vec<f32>,
    work: Vec<f32>,
    wtable: Vec<f32>,
    last: Vec<f32>,
    next_weight: usize,
    next_coef: usize,
    next_source: usize,
    next_rev: usize,
}

fn grow<T: Clone + Default>(v: &mut Vec<T>, n: usize) {
    if v.len() < n { v.resize(n, T::default()) }
}

impl<'a> Decoder<'a> {
    fn new(info: &'a Info) -> Option<Decoder<'a>> {
        if info.channels != 1 && info.channels != 2 { return None }
        let (mut sub, mut block) = (0usize, 0usize);
        if info.transformation != CV_LOSSLESS {
            if !(8..=12).contains(&info.subband) { return None }
            sub = 1 << info.subband;
            block = info.channels * sub;
        }
        Some(Decoder {
            info, t: Tables::new(), revolves: vec![None; 13], degree: 0, num: 0, freq: [0; 7],
            b1: vec![0; block], b2: Vec::new(), b3: Vec::new(), division: Vec::new(), rev_code: Vec::new(),
            weight: Vec::new(), coef: Vec::new(), matrix: vec![0.0; block], internal: vec![0.0; block],
            work: vec![0.0; sub], wtable: vec![0.0; sub], last: vec![0.0; info.channels * sub],
            next_weight: 0, next_coef: 0, next_source: 0, next_rev: 0,
        })
    }

    fn set_degree(&mut self, degree: i32) {
        let degree = degree as u32;
        let slot = &mut self.revolves[degree as usize];
        if slot.is_none() { *slot = Some(create_revolve(degree)) }
        let mut j = 0i32;
        for (i, fw) in [-6i32, -6, -5, -4, -3, -2, -1].iter().enumerate() {
            let w = 1i32.wrapping_shl((degree as i32 + fw) as u32); // negative shifts wrap, as on the JVM
            self.freq[i] = j.wrapping_add(w / 2);
            j = j.wrapping_add(w);
        }
        self.degree = degree;
        self.num = 1 << degree;
    }

    fn givens_matrix(&mut self, at: usize) {
        let rev = self.revolves[self.degree as usize].as_ref().unwrap();
        odd_givens(&mut self.matrix[at..], rev, self.degree);
    }

    fn givens_last(&mut self, at: usize) {
        let rev = self.revolves[self.degree as usize].as_ref().unwrap();
        odd_givens(&mut self.last[at..], rev, self.degree);
    }

    fn weights(&mut self) -> (i32, i32) {
        let r = (self.weight[self.next_weight], self.coef[self.next_coef]);
        self.next_weight += 1;
        self.next_coef += 1;
        r
    }

    /// Fills b1 with zeros at even and the next source values at odd places.
    fn spread(&mut self) {
        for i in 0..self.num / 2 {
            self.b1[i * 2] = 0;
            self.b1[i * 2 + 1] = self.b2[self.next_source];
            self.next_source += 1;
        }
    }

    /// Computes the inverse quantisation weights into `wtable`; returns the common factor.
    fn prepare_weights(&mut self, weight: i32, coef: i32) -> f64 {
        let num = self.num;
        let mut avg = [1.0f64; 7];
        for (i, a) in avg.iter_mut().take(6).enumerate() {
            let e = ((weight >> (i * 5)) & 0x1F) - 15; // value = 1 / 2^(e/2)
            let base = if e & 1 != 0 { std::f64::consts::SQRT_2 } else { 1.0 };
            *a = 1.0 / (base * 2f64.powi(e >> 1));
        }
        let mut i = 0i32;
        while i < self.freq[0] { self.wtable[i as usize] = avg[0] as f32; i += 1 }
        for j in 1..7 {
            let a = avg[j - 1];
            let k = (avg[j] - a) / self.freq[j].wrapping_sub(self.freq[j - 1]) as f64;
            while i < self.freq[j] {
                self.wtable[i as usize] = (k * i.wrapping_sub(self.freq[j - 1]) as f64 + a) as f32;
                i += 1;
            }
        }
        while (i as usize) < num { self.wtable[i as usize] = avg[6] as f32; i += 1 }
        let odd = ((((weight >> 30) & 3) + 2) as f64 / 2.0) as f32;
        let mut i = 15;
        while i < num { self.wtable[i] *= odd; i += 16 }
        self.wtable[num - 1] = coef as f32;
        for v in &mut self.wtable[..num] { *v = 1.0 / *v }
        (2.0 / num as f64).sqrt() * coef as f64
    }

    fn iquant_matrix(&mut self, at: usize, from_b1: bool, q0: usize, w: i32, c: i32) {
        let f = self.prepare_weights(w, c);
        let q = if from_b1 { &self.b1 } else { &self.b2 };
        for n in 0..self.num {
            self.matrix[at + n] = (f * self.wtable[n] as f64 * q[q0 + n] as f64) as f32;
        }
    }

    fn iquant_last(&mut self, at: usize, w: i32, c: i32) {
        let f = self.prepare_weights(w, c);
        for n in 0..self.num {
            self.last[at + n] = (f * self.wtable[n] as f64 * self.b1[n] as f64) as f32;
        }
    }

    fn output(&mut self, src: usize, wave: &mut [u8], at: usize, channels: usize, ns: usize) {
        fidct(&self.t, &mut self.internal, &self.matrix, src, 1, &mut self.work, self.degree);
        if ns != 0 { round_words(wave, at, channels, &self.internal, ns) }
    }

    fn lead_block(&mut self, lap: usize) {
        let (w, c) = self.weights();
        self.spread();
        self.iquant_last(lap, w, c);
        self.givens_last(lap);
        for i in (0..self.num).step_by(2) { self.last[lap + i] = self.last[lap + i + 1] }
        iplot(&mut self.last[lap..], self.degree);
    }

    fn internal_block(&mut self, lap: usize, wave: &mut [u8], at: usize, ns: usize) {
        let (w, c) = self.weights();
        self.iquant_matrix(0, false, self.next_source, w, c);
        self.next_source += self.num;
        self.givens_matrix(0);
        iplot(&mut self.matrix, self.degree);
        ilot(&mut self.work, &self.last[lap..], &self.matrix, self.degree);
        let n = self.num;
        self.last[lap..lap + n].copy_from_slice(&self.matrix[..n]);
        self.matrix[..n].copy_from_slice(&self.work[..n]);
        self.output(0, wave, at, self.info.channels, ns);
    }

    fn post_block(&mut self, lap: usize, wave: &mut [u8], at: usize, ns: usize) {
        let (w, c) = self.weights();
        self.spread();
        self.iquant_matrix(0, true, 0, w, c);
        self.givens_matrix(0);
        for i in (0..self.num).step_by(2) { self.matrix[i] = -self.matrix[i + 1] }
        iplot(&mut self.matrix, self.degree);
        ilot(&mut self.work, &self.last[lap..], &self.matrix, self.degree);
        let n = self.num;
        self.matrix[..n].copy_from_slice(&self.work[..n]);
        self.output(0, wave, at, self.info.channels, ns);
    }

    fn rev(&mut self) -> i32 {
        let v = self.rev_code[self.next_rev] as i32;
        self.next_rev += 1;
        v
    }

    fn lead_mss(&mut self) {
        let (w, c) = self.weights();
        let n = self.num;
        for i in 0..2 {
            self.spread();
            self.iquant_last(i * n, w, c);
        }
        let rc = self.rev();
        revolve2x2(&mut self.last, 0, n, rc, 1, n);
        for i in 0..2 {
            let lap = i * n;
            self.givens_last(lap);
            for j in (0..n).step_by(2) { self.last[lap + j] = self.last[lap + j + 1] }
            iplot(&mut self.last[lap..], self.degree);
        }
    }

    fn internal_mss(&mut self, wave: &mut [u8], at: usize, ns: usize) {
        let (w, c) = self.weights();
        let n = self.num;
        for i in 0..2 {
            self.iquant_matrix(i * n, false, self.next_source, w, c);
            self.next_source += n;
        }
        let rc = self.rev();
        revolve2x2(&mut self.matrix, 0, n, (rc >> 2) & 3, 2, n / 2);
        revolve2x2(&mut self.matrix, 1, n + 1, rc & 3, 2, n / 2);
        for i in 0..2 {
            let src = i * n;
            self.givens_matrix(src);
            iplot(&mut self.matrix[src..], self.degree);
            ilot(&mut self.work, &self.last[src..], &self.matrix[src..], self.degree);
            self.last[src..src + n].copy_from_slice(&self.matrix[src..src + n]);
            self.matrix[src..src + n].copy_from_slice(&self.work[..n]);
            self.output(src, wave, at + i * 2, 2, ns);
        }
    }

    fn post_mss(&mut self, wave: &mut [u8], at: usize, ns: usize) {
        let (w, c) = self.weights();
        let n = self.num;
        for i in 0..2 {
            self.spread();
            self.iquant_matrix(i * n, true, 0, w, c);
        }
        let rc = self.rev();
        revolve2x2(&mut self.matrix, 0, n, rc, 1, n);
        for i in 0..2 {
            let src = i * n;
            self.givens_matrix(src);
            for j in (0..n).step_by(2) { self.matrix[src + j] = -self.matrix[src + j + 1] }
            iplot(&mut self.matrix[src..], self.degree);
            ilot(&mut self.work, &self.last[src..], &self.matrix[src..], self.degree);
            self.matrix[src..src + n].copy_from_slice(&self.work[..n]);
            self.output(src, wave, at + i * 2, 2, ns);
        }
    }

    fn pcm8(&mut self, ctx: &mut Ctx, flags: i32, ns: usize, wave: &mut [u8]) -> Option<()> {
        let ch = self.info.channels;
        let n = ns * ch;
        grow(&mut self.b3, n);
        if flags & LEAD != 0 { ctx.prepare_huffman() }
        if ctx.decode_bytes(&mut self.b3, n)? < n { return None }
        for i in 0..ch {
            let mut v = 0u8;
            for j in 0..ns {
                v = v.wrapping_add(self.b3[i * ns + j]);
                wave[i + j * ch] = v;
            }
        }
        Some(())
    }

    fn pcm16(&mut self, ctx: &mut Ctx, flags: i32, ns: usize, wave: &mut [u8]) -> Option<()> {
        let ch = self.info.channels;
        let n = ns * ch * 2;
        if wave.len() < n { return None }
        grow(&mut self.b3, n);
        if flags & LEAD != 0 { ctx.prepare_huffman() }
        if ctx.decode_bytes(&mut self.b3, n)? < n { return None }
        for i in 0..ch {
            let off = i * ns * 2;
            let (mut value, mut delta) = (0i16, 0i16);
            for j in 0..ns {
                let low = self.b3[off + ns + j];
                let high = self.b3[off + j] ^ ((low as i8) >> 7) as u8;
                delta = delta.wrapping_add(i16::from_le_bytes([low, high]));
                value = value.wrapping_add(delta);
                let at = i * 2 + j * ch * 2;
                wave[at..at + 2].copy_from_slice(&value.to_le_bytes());
            }
        }
        Some(())
    }

    fn ensure(&mut self, all: usize, slots: usize, per: usize, mss: bool) {
        grow(&mut self.b2, all);
        grow(&mut self.b3, all * 2);
        grow(&mut self.division, slots);
        let wn = slots * per + self.info.channels * 2 + 8;
        if self.weight.len() < wn { self.weight = vec![0; wn]; self.coef = vec![0; wn] }
        if mss && self.rev_code.len() < wn { self.rev_code = vec![0; wn] }
    }

    fn push_weight(&mut self, ctx: &mut Ctx) {
        self.weight[self.next_weight] = ctx.bits(32);
        self.coef[self.next_coef] = ctx.bits(16);
        self.next_weight += 1;
        self.next_coef += 1;
    }

    fn push_rev(&mut self, ctx: &mut Ctx, bits: u32) {
        self.rev_code[self.next_rev] = ctx.bits(bits) as u8;
        self.next_rev += 1;
    }

    fn symbols(&mut self, ctx: &mut Ctx, flags: i32, all: usize, per_row: usize, stride: usize, rows: usize) -> Option<()> {
        let nemesis = self.info.architecture == ARCH_NEMESIS;
        if flags & LEAD != 0 {
            if nemesis { ctx.prepare_erisa() } else { ctx.prepare_huffman() }
        } else if nemesis {
            ctx.init_erisa();
        }
        if nemesis {
            return ctx.decode_words(&mut self.b2[..all]);
        }
        if ctx.decode_bytes(&mut self.b3, all * 2)? < all * 2 { return None }
        let (mut hb, mut lb) = (0, all);
        for i in 0..rows {
            let mut q = i;
            for _ in 0..per_row {
                let low = self.b3[lb] as i8 as i32;
                let high = self.b3[hb] as i8 as i32 ^ (low >> 8);
                self.b2[q] = (low & 0xFF) | (high << 8);
                lb += 1;
                hb += 1;
                q += stride;
            }
        }
        Some(())
    }

    fn reset(&mut self) {
        self.next_weight = 0;
        self.next_coef = 0;
        self.next_rev = 0;
        self.next_source = 0;
    }

    fn dct(&mut self, ctx: &mut Ctx, flags: i32, samples: usize, wave: &mut [u8]) -> Option<()> {
        let sub = self.info.subband;
        let width = 1usize << sub;
        let count = (samples + width - 1) & !(width - 1);
        let blocks = count >> sub;
        let ch = self.info.channels;
        let all = count * ch;
        self.ensure(all, blocks * ch, 9, false);
        if ctx.bit() != 0 { return None }
        let mut last_div = [-1i32; 2];
        let mut next_div = 0;
        self.reset();
        for i in 0..blocks {
            for j in 0..ch {
                let code = ctx.bits(2);
                self.division[next_div] = code as u8;
                next_div += 1;
                if code != last_div[j] {
                    if i != 0 { self.push_weight(ctx) }
                    last_div[j] = code;
                }
                for _ in 0..1 << code { self.push_weight(ctx) }
            }
        }
        if blocks > 0 {
            for _ in 0..ch { self.push_weight(ctx) }
        }
        if ctx.bit() != 0 { return None }
        self.symbols(ctx, flags, all, blocks * ch, width, width)?;
        let mut rest = [samples; 2];
        let mut at = [0usize, 2];
        last_div = [-1; 2];
        next_div = 0;
        self.reset();
        let mut cur = -1i32;
        for i in 0..blocks {
            for j in 0..ch {
                let code = self.division[next_div] as i32;
                next_div += 1;
                let lap = width * j;
                let mut lead = false;
                if last_div[j] != code {
                    if i != 0 {
                        if cur != last_div[j] {
                            self.set_degree(sub - last_div[j]);
                            cur = last_div[j];
                        }
                        let ns = rest[j].min(self.num);
                        self.post_block(lap, wave, at[j], ns);
                        rest[j] -= ns;
                        at[j] += ns * ch * 2;
                    }
                    last_div[j] = code;
                    lead = true;
                }
                if cur != code {
                    self.set_degree(sub - code);
                    cur = code;
                }
                for _ in 0..1 << code {
                    if lead {
                        self.lead_block(lap);
                        lead = false;
                    } else {
                        let ns = rest[j].min(self.num);
                        self.internal_block(lap, wave, at[j], ns);
                        rest[j] -= ns;
                        at[j] += ns * ch * 2;
                    }
                }
            }
        }
        if blocks > 0 {
            for i in 0..ch {
                if cur != last_div[i] {
                    self.set_degree(sub - last_div[i]);
                    cur = last_div[i];
                }
                let ns = rest[i].min(self.num);
                self.post_block(width * i, wave, at[i], ns);
                rest[i] -= ns;
                at[i] += ns * ch * 2;
            }
        }
        Some(())
    }

    fn dct_mss(&mut self, ctx: &mut Ctx, flags: i32, samples: usize, wave: &mut [u8]) -> Option<()> {
        let sub = self.info.subband;
        let width = 1usize << sub;
        let count = (samples + width - 1) & !(width - 1);
        let blocks = count >> sub;
        let ch = self.info.channels;
        let all = count * ch;
        self.ensure(all, blocks, 10, true);
        if ctx.bit() != 0 { return None }
        let mut last_div = -1i32;
        self.reset();
        for i in 0..blocks {
            let code = ctx.bits(2);
            self.division[i] = code as u8;
            let mut lead = false;
            if code != last_div {
                if i != 0 {
                    self.push_rev(ctx, 2);
                    self.push_weight(ctx);
                }
                lead = true;
                last_div = code;
            }
            for _ in 0..1 << code {
                self.push_rev(ctx, if lead { 2 } else { 4 });
                lead = false;
                self.push_weight(ctx);
            }
        }
        if blocks > 0 {
            self.push_rev(ctx, 2);
            self.push_weight(ctx);
        }
        if ctx.bit() != 0 { return None }
        self.symbols(ctx, flags, all, blocks, width * 2, width * 2)?;
        let mut rest = samples;
        let mut at = 0;
        last_div = -1;
        self.reset();
        for i in 0..blocks {
            let code = self.division[i] as i32;
            let mut lead = false;
            if last_div != code {
                if i != 0 {
                    let ns = rest.min(self.num);
                    self.post_mss(wave, at, ns);
                    rest -= ns;
                    at += ns * ch * 2;
                }
                self.set_degree(sub - code);
                last_div = code;
                lead = true;
            }
            for _ in 0..1 << code {
                if lead {
                    self.lead_mss();
                    lead = false;
                } else {
                    let ns = rest.min(self.num);
                    self.internal_mss(wave, at, ns);
                    rest -= ns;
                    at += ns * ch * 2;
                }
            }
        }
        if blocks > 0 {
            let ns = rest.min(self.num);
            self.post_mss(wave, at, ns);
        }
        Some(())
    }
}

/// `chunks` = [flags, samples, position, size] per chunk; returns PCM16 LE of `out_len` bytes.
pub fn decode(data: &[u8], info: &Info, chunks: &[i32], out_len: usize) -> Option<Vec<u8>> {
    let mut dec = Decoder::new(info)?;
    let mut ctx = Ctx {
        d: data, pos: 0, end: 0, count: 0, word: 0, n_length: 0, trees: Vec::new(), last_tree: 0,
        code: 0, augend: 0, post: 0, models: Vec::new(), extra: Vec::new(), last_prob: 0,
    };
    let mut out = Vec::new();
    out.try_reserve_exact(out_len).ok()?;
    let ch = info.channels;
    for c in chunks.chunks_exact(4) {
        let (flags, samples) = (c[0], usize::try_from(c[1]).ok()?);
        let pos = usize::try_from(c[2]).ok()?;
        let end = pos.checked_add(usize::try_from(c[3]).ok()?)?;
        if end > data.len() || samples.checked_mul(ch)? > MAX_CHUNK_VALUES { return None }
        ctx.pos = pos;
        ctx.end = end;
        ctx.count = 0;
        let mut wave = vec![0u8; samples * ch * (info.bps / 8) as usize];
        if info.transformation == CV_LOSSLESS {
            if info.bps == 8 { dec.pcm8(&mut ctx, flags, samples, &mut wave)? } else { dec.pcm16(&mut ctx, flags, samples, &mut wave)? }
        } else if ch != 2 || info.transformation == CV_LOT {
            dec.dct(&mut ctx, flags, samples, &mut wave)?
        } else {
            dec.dct_mss(&mut ctx, flags, samples, &mut wave)?
        }
        if info.bps == 16 {
            out.extend_from_slice(&wave);
        } else {
            for &v in &wave { out.extend_from_slice(&(((v as i32 - 128) << 8) as i16).to_le_bytes()) }
        }
        if out.len() > out_len { return None }
    }
    out.resize(out_len, 0);
    Some(out)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn rejects_bad_input() {
        let info = Info { transformation: CV_LOSSLESS, architecture: -4, channels: 1, bps: 16, subband: 0 };
        assert!(decode(&[0; 8], &info, &[1, 4, 4, 100], 8).is_none());
        assert!(decode(&[0; 8], &info, &[0, 4, 0, 8], 8).is_none()); // no lead block
    }
}
