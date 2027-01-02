//! Rust twin of app/src/main/java/com/furuarc/core/image/ImgEri.kt (03_PROGRESS.csv id 41).
//!
//! Ported: `decodeLossless` (bit reader, run-length gamma, ERINA adaptive Huffman, ERISA order-1 arithmetic coder,
//! block arrangement, colour and delta operations). Stays in Kotlin: header / section parsing, checks, palette,
//! conversion to RGBA and error texts. Result: the same bottom-up (or flipped) line buffer the Kotlin code fills.
//! Arithmetic mirrors Kotlin's wrapping Int / Long. Rule: every failure returns None (out-of-range indexing panics are
//! caught by the JNI layer and also end in the Kotlin fallback).

const MAX_DIM: usize = 16384;
const MAX_PIXELS: u64 = 100_000_000;

const ARCH_GAMMA: i32 = -1;
const ARCH_HUFFMAN: i32 = -4;
const ARCH_NEMESIS: i32 = -16;
const TYPE_GRAY: i32 = 2;
const TYPE_RGBA: i32 = 0x0400_0001;

// ---- ERISA probability model (order-1) ----
const TOTAL_LIMIT: u32 = 0x2000;
const SYM_MAX: usize = 0x101;
const ESC: i32 = -1;

#[derive(Clone)]
pub(crate) struct Prob {
    pub(crate) total: u32,
    pub(crate) occ: [u32; SYM_MAX],
    pub(crate) sym: [i32; SYM_MAX],
}

impl Prob {
    pub(crate) fn new() -> Prob {
        let mut sym = [ESC; SYM_MAX];
        for (i, s) in sym.iter_mut().take(0x100).enumerate() {
            *s = i as i32;
        }
        Prob { total: SYM_MAX as u32, occ: [1; SYM_MAX], sym }
    }

    pub(crate) fn increase(&mut self, mut index: usize) {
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
            for v in self.occ.iter_mut() {
                *v = (*v + 1) >> 1;
                self.total += *v;
            }
        }
    }
}

// ---- adaptive Huffman tree (ERINA) ----
const FLAG: i32 = i32::MIN;
const H_ESCAPE: i32 = 0x7FFF_FFFF;
const H_NULL: i32 = 0x8000;
const H_EOF: i32 = -2;
const H_MAX: i32 = 0x4000;
const ROOT: usize = 0x200;

#[derive(Clone)]
pub(crate) struct HTree {
    w: [i32; 0x201],
    par: [i32; 0x201],
    pub(crate) ch: [i32; 0x201],
    sym_lookup: [i32; 0x100],
    pub(crate) escape: i32,
    ptr: usize,
}

impl HTree {
    pub(crate) fn new() -> HTree {
        let mut t = HTree { w: [0; 0x201], par: [0; 0x201], ch: [0; 0x201], sym_lookup: [H_NULL; 0x100], escape: H_NULL, ptr: ROOT };
        t.par[ROOT] = H_NULL;
        t.ch[ROOT] = H_NULL;
        t
    }

    pub(crate) fn increase(&mut self, entry: usize) {
        self.w[entry] = (self.w[entry] + 1) & 0xFFFF;
        self.normalize(entry);
        if self.w[ROOT] >= H_MAX {
            self.half_and_rebuild();
        }
    }

    fn recount(&mut self, p: usize) {
        let c = self.ch[p] as usize;
        self.w[p] = (self.w[c] + self.w[c + 1]) & 0xFFFF;
    }

    fn fix_ref(&mut self, code: i32, pos: usize) {
        let n = code & !FLAG;
        if n != H_ESCAPE {
            self.sym_lookup[(n & 0xFF) as usize] = pos as i32;
        } else {
            self.escape = pos as i32;
        }
    }

    /// Point the children (or the symbol reference) of node content `ch` at node `pos`.
    fn relink(&mut self, ch: i32, pos: usize) {
        if ch & FLAG == 0 {
            let c = ch as usize;
            self.par[c] = pos as i32;
            self.par[c + 1] = pos as i32;
        } else {
            self.fix_ref(ch, pos);
        }
    }

    fn normalize(&mut self, mut entry: usize) {
        while entry < ROOT {
            let mut swap = entry + 1;
            let weight = self.w[entry];
            while swap < ROOT && self.w[swap] < weight {
                swap += 1;
            }
            swap -= 1;
            if entry == swap {
                entry = self.par[entry] as usize;
                self.recount(entry);
                continue;
            }
            self.relink(self.ch[entry], swap);
            self.relink(self.ch[swap], entry);
            let (tw, tc, parent) = (self.w[swap], self.ch[swap], self.par[swap] as usize);
            self.w[swap] = self.w[entry];
            self.ch[swap] = self.ch[entry];
            self.w[entry] = tw;
            self.ch[entry] = tc;
            self.recount(parent);
            entry = parent;
        }
    }

    fn copy(&mut self, dst: usize, src: usize) {
        self.w[dst] = self.w[src];
        self.par[dst] = self.par[src];
        self.ch[dst] = self.ch[src];
    }

    pub(crate) fn add_new_entry(&mut self, code: i32) {
        if self.ptr > 0 {
            self.ptr -= 2;
            let i = self.ptr;
            self.w[i] = 1;
            self.ch[i] = FLAG | code;
            self.sym_lookup[(code & 0xFF) as usize] = i as i32;
            if self.ch[ROOT] != H_NULL {
                self.copy(i + 1, i + 2);
                if self.ch[i + 1] & FLAG != 0 {
                    self.fix_ref(self.ch[i + 1], i + 1);
                }
                self.w[i + 2] = (self.w[i] + self.w[i + 1]) & 0xFFFF;
                self.par[i + 2] = self.par[i + 1];
                self.ch[i + 2] = i as i32;
                self.par[i] = (i + 2) as i32;
                self.par[i + 1] = (i + 2) as i32;
                self.normalize(i + 2);
            } else {
                self.par[i] = ROOT as i32;
                self.escape = (i + 1) as i32;
                self.w[i + 1] = 1;
                self.par[i + 1] = ROOT as i32;
                self.ch[i + 1] = FLAG | H_ESCAPE;
                self.w[ROOT] = 2;
                self.ch[ROOT] = i as i32;
            }
        } else {
            let mut i = self.ptr;
            if self.ch[i] == (FLAG | H_ESCAPE) {
                i += 1;
            }
            self.ch[i] = FLAG | code;
        }
    }

    fn half_and_rebuild(&mut self) {
        let mut next = ROOT;
        for i in (self.ptr..ROOT).rev() {
            if self.ch[i] & FLAG != 0 {
                self.w[i] = ((self.w[i] + 1) >> 1) & 0xFFFF;
                self.copy(next, i);
                next -= 1;
            }
        }
        next += 1;
        let mut i = self.ptr;
        loop {
            self.copy(i, next);
            self.copy(i + 1, next + 1);
            next += 2;
            self.relink(self.ch[i], i);
            self.relink(self.ch[i + 1], i + 1);
            let weight = (self.w[i] + self.w[i + 1]) & 0xFFFF;
            if next <= ROOT {
                let mut j = next;
                loop {
                    if weight <= self.w[j] {
                        self.w[j - 1] = weight;
                        self.ch[j - 1] = i as i32;
                        break;
                    }
                    self.copy(j - 1, j);
                    j += 1;
                    if j > ROOT {
                        self.w[ROOT] = weight;
                        self.ch[ROOT] = i as i32;
                        break;
                    }
                }
                next -= 1;
            } else {
                self.w[ROOT] = weight;
                self.par[ROOT] = H_NULL;
                self.ch[ROOT] = i as i32;
                self.par[i] = ROOT as i32;
                self.par[i + 1] = ROOT as i32;
                break;
            }
            i += 2;
        }
    }
}

// ---- bit reader + the three byte decoders ----
struct Ctx<'a> {
    d: &'a [u8],
    pos: usize,
    count: u32,
    buf: u32,
    // run length
    flg_zero: i32,
    n_length: i32,
    // Huffman
    trees: Vec<HTree>,
    last_tree: usize,
    // ERISA
    code_reg: u64,
    augend: u64,
    post_bits: u32,
    table: Vec<Prob>,
    last_prob: usize,
    run_len: Prob,
}

impl<'a> Ctx<'a> {
    fn new(d: &'a [u8], pos: usize) -> Ctx<'a> {
        Ctx {
            d, pos, count: 0, buf: 0, flg_zero: 0, n_length: 0, trees: Vec::new(), last_tree: 0,
            code_reg: 0, augend: 0, post_bits: 0, table: Vec::new(), last_prob: 0, run_len: Prob::new(),
        }
    }

    #[inline]
    fn prefetch(&mut self) -> bool {
        if self.count == 0 {
            if self.pos >= self.d.len() {
                return false;
            }
            let mut v = 0u32;
            for k in 0..4 {
                v = (v << 8) | self.d.get(self.pos + k).copied().unwrap_or(0) as u32;
            }
            self.pos += 4;
            self.buf = v;
            self.count = 32;
        }
        true
    }

    /// Takes one bit; the caller has prefetched.
    #[inline]
    fn take(&mut self) -> u32 {
        let v = self.buf >> 31;
        self.buf <<= 1;
        self.count -= 1;
        v
    }

    /// -1 / 0 like Kotlin's `intBuf shr 31`, or 1 when the data has run out.
    fn a_bit(&mut self) -> i32 {
        if !self.prefetch() {
            return 1;
        }
        -(self.take() as i32)
    }

    fn n_bits(&mut self, mut n: u32) -> u32 {
        let mut code = 0u64;
        while n != 0 {
            if !self.prefetch() {
                break;
            }
            let c = n.min(self.count);
            code = ((code << c) | (self.buf >> (32 - c)) as u64) & 0xFFFF_FFFF;
            n -= c;
            self.count -= c;
            self.buf = if c >= 32 { 0 } else { self.buf << c };
        }
        code as u32
    }

    fn init_gamma(&mut self) {
        self.flg_zero = self.a_bit();
        self.n_length = 0;
    }

    fn gamma(&mut self) -> i32 {
        if !self.prefetch() {
            return 0;
        }
        if self.take() == 0 {
            return 1;
        }
        let mut code = 0i32;
        let mut base = 2i32;
        loop {
            if !self.prefetch() {
                return 0;
            }
            code = code.wrapping_shl(1) | self.take() as i32;
            if !self.prefetch() {
                return 0;
            }
            if self.take() == 0 {
                return code.wrapping_add(base);
            }
            base = base.wrapping_shl(1);
        }
    }

    fn gamma_len(&mut self) -> i32 {
        self.gamma().max(0)
    }

    /// Fills `dst` completely; None when the data ends first (Kotlin reports that as an error).
    fn gamma_bytes(&mut self, dst: &mut [u8]) -> Option<()> {
        let mut count = dst.len() as i32;
        let mut di = 0usize;
        if self.n_length == 0 {
            self.n_length = self.gamma_len();
            if self.n_length == 0 {
                return None;
            }
        }
        loop {
            let repeat = self.n_length.min(count);
            self.n_length -= repeat;
            count -= repeat;
            let end = di + repeat.max(0) as usize;
            if self.flg_zero == 0 {
                dst.get_mut(di..end)?.fill(0);
                di = end;
            } else {
                while di < end {
                    let sign = self.a_bit() as i8 as i32;
                    let code = self.gamma() as i8 as i32;
                    if code == 0 {
                        // Kotlin returns what it has: complete only if this was already enough, which it cannot be here.
                        return None;
                    }
                    *dst.get_mut(di)? = (code ^ sign).wrapping_sub(sign) as u8;
                    di += 1;
                }
            }
            if count == 0 {
                if self.n_length == 0 {
                    self.flg_zero = !self.flg_zero;
                }
                return Some(());
            }
            self.flg_zero = !self.flg_zero;
            self.n_length = self.gamma_len();
            if self.n_length == 0 {
                return None;
            }
        }
    }

    fn walk(&mut self, t: &mut HTree) -> i32 {
        let mut child = t.ch[ROOT];
        loop {
            if !self.prefetch() {
                return H_EOF;
            }
            let entry = child.wrapping_add((self.buf >> 31) as i32) as usize;
            child = t.ch[entry];
            self.take();
            if child & FLAG != 0 {
                t.increase(entry);
                return child & !FLAG;
            }
        }
    }

    fn huffman_code(&mut self, t: &mut HTree) -> i32 {
        if t.escape != H_NULL {
            let c = self.walk(t);
            if c == H_EOF {
                return H_ESCAPE;
            }
            if c != H_ESCAPE {
                return c;
            }
        }
        let code = self.n_bits(8) as i32;
        t.add_new_entry(code);
        code
    }

    fn huffman_length(&mut self, t: &mut HTree) -> i32 {
        if t.escape != H_NULL {
            let c = self.walk(t);
            if c == H_EOF {
                return H_ESCAPE;
            }
            if c != H_ESCAPE {
                return c;
            }
        }
        let code = self.gamma();
        if code == -1 {
            return H_ESCAPE;
        }
        t.add_new_entry(code);
        code
    }

    fn erina_bytes(&mut self, trees: &mut [HTree], dst: &mut [u8]) -> usize {
        let count = dst.len() as i32;
        let mut i = 0i32;
        if self.n_length > 0 {
            let length = self.n_length.min(count);
            self.n_length -= length;
            dst[..length as usize].fill(0);
            i = length;
        }
        while i < count {
            let symbol = self.huffman_code(&mut trees[self.last_tree]);
            if symbol == H_ESCAPE {
                break;
            }
            dst[i as usize] = symbol as u8;
            i += 1;
            if symbol == 0 {
                let mut length = self.huffman_length(&mut trees[0x100]);
                if length == H_ESCAPE {
                    break;
                }
                length = length.wrapping_sub(1);
                if length != 0 {
                    self.n_length = length;
                    if i.wrapping_add(length) > count {
                        length = count - i;
                    }
                    self.n_length = self.n_length.wrapping_sub(length);
                    if length > 0 {
                        // an oversized run is refused here, where Kotlin throws
                        let Some(run) = dst.get_mut(i as usize..(i as usize).saturating_add(length as usize)) else { break };
                        run.fill(0);
                        i += length;
                    }
                }
            }
            self.last_tree = (symbol & 0xFF) as usize;
        }
        i as usize
    }

    fn prepare_erisa(&mut self) {
        self.table = vec![Prob::new(); 0x101];
        self.last_prob = 0;
        self.n_length = 0;
        self.code_reg = self.n_bits(32) as u64;
        self.augend = 0xFFFF;
        self.post_bits = 0;
    }

    fn erisa_index(&mut self, m: &Prob) -> Option<usize> {
        if self.augend == 0 {
            return None;
        }
        let total = m.total as u64;
        let acc = (self.code_reg.wrapping_mul(total) & 0xFFFF_FFFF) / self.augend;
        if acc >= TOTAL_LIMIT as u64 {
            return None;
        }
        let mut i = 0;
        let mut rest = acc as u32;
        let mut below = 0u64;
        let occurred = loop {
            let o = m.occ[i];
            if rest < o {
                break o as u64;
            }
            rest -= o;
            below += o as u64;
            i += 1;
            if i >= SYM_MAX {
                return None;
            }
        };
        self.code_reg = self.code_reg.wrapping_sub((self.augend.wrapping_mul(below).wrapping_add(total - 1) & 0xFFFF_FFFF) / total) & 0xFFFF_FFFF;
        self.augend = (self.augend.wrapping_mul(occurred) & 0xFFFF_FFFF) / total;
        while self.augend & 0x8000 == 0 {
            let mut bit = self.a_bit();
            if bit == 1 {
                self.post_bits += 1;
                if self.post_bits >= 256 {
                    return None;
                }
                bit = 0;
            }
            self.code_reg = ((self.code_reg << 1) | (bit & 1) as u64) & 0xFFFF_FFFF;
            self.augend = (self.augend << 1) & 0xFFFF_FFFF;
        }
        self.code_reg &= 0xFFFF;
        Some(i)
    }

    fn erisa_bytes(&mut self, table: &mut [Prob], run_len: &mut Prob, dst: &mut [u8]) -> usize {
        let count = dst.len();
        let mut i = 0;
        while i < count {
            if self.n_length > 0 {
                let cur = (count - i).min(self.n_length as usize);
                self.n_length -= cur as i32;
                dst[i..i + cur].fill(0);
                i += cur;
                continue;
            }
            let p = self.last_prob;
            let Some(k) = self.erisa_index(&table[p]) else { break };
            let symbol = table[p].sym[k];
            table[p].increase(k);
            dst[i] = symbol as u8;
            i += 1;
            if symbol == 0 {
                let Some(r) = self.erisa_index(run_len) else { break };
                let run = run_len.sym[r];
                run_len.increase(r);
                if run < 0 {
                    break;
                }
                self.n_length = run;
            }
            self.last_prob = (symbol & 0xFF) as usize;
        }
        i
    }
}

fn add_to(buf: &mut [u8], dst: usize, src: usize, n: usize) {
    for i in 0..n {
        buf[dst + i] = buf[dst + i].wrapping_add(buf[src + i]);
    }
}

fn color_operation(op: i32, buf: &mut [u8], a: usize) {
    match op {
        0x5 => add_to(buf, a, 0, a),
        0x6 => add_to(buf, 2 * a, 0, a),
        0x7 => { add_to(buf, a, 0, a); add_to(buf, 2 * a, 0, a) }
        0x9 => add_to(buf, 0, a, a),
        0xA => add_to(buf, 2 * a, a, a),
        0xB => { add_to(buf, 0, a, a); add_to(buf, 2 * a, a, a) }
        0xD => add_to(buf, 0, 2 * a, a),
        0xE => add_to(buf, a, 2 * a, a),
        0xF => { add_to(buf, 0, 2 * a, a); add_to(buf, a, 2 * a, a) }
        _ => {}
    }
}

/// Source index for each position, for arrange codes 1..3.
fn arrange_table(bs: usize, area: usize, channels: usize) -> [Vec<usize>; 3] {
    let mut a = Vec::with_capacity(area * channels);
    for c in 0..channels {
        for j in 0..bs {
            for k in 0..bs {
                a.push(c * area + j + k * bs);
            }
        }
    }
    let mut b = Vec::with_capacity(area * channels);
    for i in 0..area {
        for c in 0..channels {
            b.push(i + c * area);
        }
    }
    let mut d = Vec::with_capacity(area * channels);
    for i in 0..bs {
        for j in 0..bs {
            for c in 0..channels {
                d.push(i + j * bs + c * area);
            }
        }
    }
    [a, b, d]
}

pub struct Params {
    pub arch: i32,
    pub width: usize,
    pub height: usize,
    pub bpp: usize,
    pub channels: usize,
    pub format_type: i32,
    pub degree: i32,
    pub flip: bool,
}

/// `d[start..]` is the payload of the ImageFrm section. Returns the line buffer (stride = width * bpp / 8 rounded up to 4).
pub fn decode_lossless(d: &[u8], start: usize, p: &Params) -> Option<Vec<u8>> {
    let (w, h, bpp, channels, arch) = (p.width, p.height, p.bpp, p.channels, p.arch);
    if w == 0 || h == 0 || w > MAX_DIM || h > MAX_DIM || w as u64 * h as u64 > MAX_PIXELS {
        return None;
    }
    let shape_ok = matches!((bpp, channels), (32, 3) | (32, 4) | (24, 3) | (16, 3) | (8, 1))
        && (arch == ARCH_GAMMA || arch == ARCH_HUFFMAN || arch == ARCH_NEMESIS)
        && (1..=8).contains(&p.degree);
    if !shape_ok {
        return None;
    }

    let mut ctx = Ctx::new(d, start);
    let ver = ctx.n_bits(8);
    let op_table = ctx.n_bits(8);
    let encode = ctx.n_bits(8);
    let bit_count = ctx.n_bits(8);
    if op_table != 0 || encode & 0xFE != 0 {
        return None;
    }
    match ver {
        1 if bit_count == 0 => {}
        8 if bit_count == 8 => {}
        16 if bit_count == 8 && encode == 0 => {}
        _ => return None,
    }

    let degree = p.degree as u32;
    let bs = 1usize << degree;
    let area = bs * bs;
    let samples = area * channels;
    let w_blocks = (w + bs - 1) >> degree;
    let h_blocks = (h + bs - 1) >> degree;
    let line_bytes = (w * bpp / 8 + 3) & !3;
    let total = line_bytes as u64 * h as u64;
    if total > 0x7FFF_FFFF {
        return None;
    }
    let mut out = Vec::new();
    out.try_reserve_exact(total as usize).ok()?;
    out.resize(total as usize, 0u8);

    let mut column = vec![0u8; bs * channels];
    let mut line = vec![0u8; channels * (w_blocks << degree)];
    let mut dec = vec![0u8; samples];
    let mut arranged = vec![0u8; samples];
    let table = arrange_table(bs, area, channels);

    // boxed models: only the ones the architecture needs
    let mut op_tree = if arch == ARCH_HUFFMAN { Some(Box::new(HTree::new())) } else { None };
    let mut op_prob = if arch == ARCH_NEMESIS { Some(Box::new(Prob::new())) } else { None };

    let has_ops = encode & 1 != 0;
    let mut ops = Vec::new();
    if has_ops && channels >= 3 {
        if arch == ARCH_NEMESIS {
            return None;
        }
        ops.try_reserve_exact(w_blocks * h_blocks).ok()?;
        for _ in 0..w_blocks * h_blocks {
            let op = match op_tree.as_deref_mut() {
                Some(t) => {
                    let c = ctx.huffman_code(t);
                    if c == H_ESCAPE {
                        return None;
                    }
                    c & 0xFF
                }
                None => ctx.n_bits(4) as i32 | 0xC0,
            };
            ops.push(op);
        }
    }
    if ctx.a_bit() != 0 {
        return None;
    }
    if arch == ARCH_GAMMA {
        if has_ops {
            ctx.init_gamma();
        }
    } else if arch == ARCH_HUFFMAN {
        ctx.n_length = 0;
        ctx.trees = vec![HTree::new(); 0x101];
    } else {
        ctx.prepare_erisa();
    }
    let mut trees = std::mem::take(&mut ctx.trees);
    let mut probs = std::mem::take(&mut ctx.table);
    let mut run_len = Box::new(ctx.run_len.clone());

    let pix_bytes = bpp >> 3;
    let gray = p.format_type == TYPE_GRAY;
    let dst_start = if p.flip { 0isize } else { ((h - 1) * line_bytes) as isize };
    let dst_line = if p.flip { line_bytes as isize } else { -(line_bytes as isize) };
    let mut op_index = 0;
    let mut left_h = h;
    for by in 0..h_blocks {
        column.fill(0);
        let row = dst_start + by as isize * dst_line * bs as isize;
        let dst_h = bs.min(left_h);
        let mut left_w = w;
        for bx in 0..w_blocks {
            let dst_w = bs.min(left_w);
            let op: i32 = if channels >= 3 {
                if has_ops {
                    op_index += 1;
                    ops[op_index - 1]
                } else if let Some(t) = op_tree.as_deref_mut() {
                    let c = ctx.huffman_code(t);
                    if c == H_ESCAPE {
                        return None;
                    }
                    c & 0xFF
                } else if let Some(m) = op_prob.as_deref_mut() {
                    let k = ctx.erisa_index(m)?;
                    let s = m.sym[k];
                    m.increase(k);
                    if s < 0 {
                        return None;
                    }
                    s & 0xFF
                } else {
                    let v = ctx.n_bits(4) as i32 | 0xC0;
                    ctx.init_gamma();
                    v
                }
            } else {
                if !has_ops && arch == ARCH_GAMMA {
                    ctx.init_gamma();
                }
                if gray { 0xC0 } else { 0 }
            };
            match arch {
                ARCH_GAMMA => ctx.gamma_bytes(&mut arranged)?,
                ARCH_HUFFMAN => {
                    if ctx.erina_bytes(&mut trees, &mut arranged) < samples {
                        return None;
                    }
                }
                _ => {
                    if ctx.erisa_bytes(&mut probs, &mut run_len, &mut arranged) < samples {
                        return None;
                    }
                }
            }

            // block operation
            let arrange = (op >> 4) & 3;
            if arrange == 0 {
                dec.copy_from_slice(&arranged);
            } else {
                for (&to, &v) in table[arrange as usize - 1].iter().zip(arranged.iter()) {
                    dec[to] = v;
                }
            }
            if op != 0 || arrange != 0 {
                color_operation(op & 0x0F, &mut dec, area);
                if (op >> 6) & 1 != 0 {
                    for (r, col) in dec.chunks_exact_mut(bs).zip(column.iter_mut()) {
                        let mut last = *col;
                        for v in r {
                            last = last.wrapping_add(*v);
                            *v = last;
                        }
                        *col = last;
                    }
                } else {
                    for (r, col) in dec.chunks_exact(bs).zip(column.iter_mut()) {
                        *col = r[bs - 1];
                    }
                }
                let mut li = bx * bs * channels;
                for plane in dec.chunks_exact_mut(area) {
                    for (v, above) in plane[..bs].iter_mut().zip(&line[li..li + bs]) {
                        *v = v.wrapping_add(*above);
                    }
                    for y in 1..bs {
                        let (prev, cur) = plane.split_at_mut(y * bs);
                        for (v, above) in cur[..bs].iter_mut().zip(&prev[(y - 1) * bs..]) {
                            *v = v.wrapping_add(*above);
                        }
                    }
                    line[li..li + bs].copy_from_slice(&plane[area - bs..]);
                    li += bs;
                }
            }

            // block -> picture
            let block = row + (bx * bs * pix_bytes) as isize;
            for y in 0..dst_h {
                let mut at = (block + y as isize * dst_line) as usize;
                let s = y * bs;
                match bpp {
                    32 | 24 => {
                        let n = if bpp == 32 && p.format_type == TYPE_RGBA { 4 } else { 3 };
                        for x in s..s + dst_w {
                            for c in 0..n {
                                out[at + c] = dec[x + area * c];
                            }
                            at += pix_bytes;
                        }
                    }
                    16 => {
                        for x in s..s + dst_w {
                            let v = (dec[x] & 0x1F) as u16 | ((dec[x + area] & 0x1F) as u16) << 5
                                | ((dec[x + area * 2] & 0x1F) as u16) << 10;
                            out[at..at + 2].copy_from_slice(&v.to_le_bytes());
                            at += 2;
                        }
                    }
                    _ => out[at..at + dst_w].copy_from_slice(&dec[s..s + dst_w]),
                }
            }
            left_w = left_w.saturating_sub(bs);
        }
        left_h = left_h.saturating_sub(bs);
    }
    Some(out)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn refuses_bad_input() {
        let p = Params { arch: ARCH_GAMMA, width: 8, height: 8, bpp: 24, channels: 3, format_type: 1, degree: 3, flip: false };
        assert!(decode_lossless(&[], 0, &p).is_none());
        assert!(decode_lossless(&[8, 0, 0, 8], 0, &p).is_none());
    }
}
