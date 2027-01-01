//! KiriKiri "cxdec" extraction filter (xp3filter.tjs). Port of core/kirikiri/CxDec.kt; the two must stay identical.
//! The per-file key stream comes from the file's Adler-32: a small program ("xcode") is generated from a seed with a fixed
//! pseudo-random recipe, run on the hash, and its results select two bytes to XOR and one byte XOR-ed over everything.

use std::collections::HashMap;
use std::sync::{Arc, Mutex};

const OP_MOV_VAL: u8 = 0;
const OP_MOV_REG: u8 = 1;
const OP_NOT: u8 = 2;
const OP_NEG: u8 = 3;
const OP_INC: u8 = 4;
const OP_DEC: u8 = 5;
const OP_ADD_VAL: u8 = 6;
const OP_SUB_VAL: u8 = 7;
const OP_XOR_VAL: u8 = 8;
const OP_ADD_REG: u8 = 9;
const OP_SUB_REG: u8 = 10;
const OP_PUSH: u8 = 11;
const OP_POP: u8 = 12;
const OP_SHR_REG: u8 = 13;
const OP_SHL_REG: u8 = 14;
const OP_IMUL_REG: u8 = 15;
const OP_LOAD_ARG: u8 = 16;
const OP_INTERLACE: u8 = 79;
const OP_TABLE: u8 = 80;

struct XCode {
    op: [u8; 160],
    v: [i32; 160],
    n: usize,
    cnt: i32, // "xcode[0]": byte budget counter of the recipe (limit 128)
}

impl XCode {
    fn new() -> Self {
        XCode { op: [0; 160], v: [0; 160], n: 0, cnt: 9 }
    }
}

struct Builder<'a> {
    ecb: &'a [i32],
    seed: i32,
}

impl<'a> Builder<'a> {
    fn rand(&mut self) -> i32 {
        let s = self.seed;
        self.seed = 1103515245i32.wrapping_mul(s).wrapping_add(12345);
        self.seed ^ (s.wrapping_shl(16)) ^ (((s as u32) >> 16) as i32)
    }

    fn modulo(&mut self, m: u64) -> i32 {
        (((self.rand() as u32) as u64) % m) as i32
    }

    fn push(x: &mut XCode, n: i32, op: u8, value: i32) -> bool {
        x.cnt += n;
        if x.cnt > 128 {
            return false;
        }
        x.op[x.n] = op;
        x.v[x.n] = value;
        x.n += 1;
        true
    }

    fn first(&mut self, x: &mut XCode) -> bool {
        match self.modulo(3) {
            0 => {
                x.cnt += 7;
                if x.cnt > 128 {
                    return false;
                }
                let v = self.ecb[(self.rand() & 0x3ff) as usize];
                Self::push(x, 4, OP_MOV_VAL, v)
            }
            1 => {
                x.cnt += 1;
                if x.cnt > 128 {
                    return false;
                }
                let v = self.rand();
                Self::push(x, 4, OP_MOV_VAL, v)
            }
            _ => Self::push(x, 2, OP_LOAD_ARG, 0),
        }
    }

    fn stage0(&mut self, x: &mut XCode, st: i32) -> bool {
        let stage = st - 1;
        if stage == 0 {
            return self.first(x);
        }
        if self.rand() & 1 != 0 {
            if !self.stage1(x, stage) {
                return false;
            }
        } else if !self.stage0(x, stage) {
            return false;
        }
        match self.rand() & 7 {
            3 => Self::push(x, 2, OP_NOT, 0),
            4 => Self::push(x, 1, OP_DEC, 0),
            6 => {
                x.cnt += 1;
                if x.cnt > 128 {
                    return false;
                }
                let v = self.rand();
                Self::push(x, 4, OP_XOR_VAL, v)
            }
            7 => {
                if self.rand() & 1 != 0 {
                    x.cnt += 1;
                    if x.cnt > 128 {
                        return false;
                    }
                    let v = self.rand();
                    return Self::push(x, 4, OP_ADD_VAL, v);
                }
                x.cnt += 1;
                if x.cnt > 128 {
                    return false;
                }
                let v = self.rand();
                Self::push(x, 4, OP_SUB_VAL, v)
            }
            2 => Self::push(x, 1, OP_INC, 0),
            0 => Self::push(x, 2, OP_NEG, 0),
            5 => Self::push(x, 1 + 2 + 6 + 5 + 2 + 2 + 2 + 1, OP_INTERLACE, 0),
            1 => Self::push(x, 1 + 4 + 1 + 4 + 3, OP_TABLE, 0),
            _ => true,
        }
    }

    fn stage1(&mut self, x: &mut XCode, st: i32) -> bool {
        let stage = st - 1;
        if stage == 0 {
            return self.first(x);
        }
        if !Self::push(x, 1, OP_PUSH, 0) {
            return false;
        }
        if self.rand() & 1 != 0 {
            if !self.stage1(x, stage) {
                return false;
            }
        } else if !self.stage0(x, stage) {
            return false;
        }
        if !Self::push(x, 2, OP_MOV_REG, 0) {
            return false;
        }
        if self.rand() & 1 != 0 {
            if !self.stage1(x, stage) {
                return false;
            }
        } else if !self.stage0(x, stage) {
            return false;
        }
        match self.modulo(6) {
            0 => {
                if !Self::push(x, 2, OP_SUB_REG, 0) {
                    return false;
                }
            }
            5 => {
                if !Self::push(x, 2, OP_ADD_REG, 0) {
                    return false;
                }
            }
            2 => {
                if !Self::push(x, 1 + 2 + 3 + 2 + 1, OP_SHL_REG, 0) {
                    return false;
                }
            }
            3 => {
                if !Self::push(x, 3, OP_IMUL_REG, 0) {
                    return false;
                }
            }
            4 => {
                if !Self::push(x, 2, OP_NEG, 0) || !Self::push(x, 2, OP_ADD_REG, 0) {
                    return false;
                }
            }
            1 => {
                if !Self::push(x, 1 + 2 + 3 + 2 + 1, OP_SHR_REG, 0) {
                    return false;
                }
            }
            _ => {}
        }
        Self::push(x, 1, OP_POP, 0)
    }

    fn build(&mut self) -> XCode {
        let mut x = XCode::new();
        for stage in (1..=5).rev() {
            x = XCode::new();
            if self.stage1(&mut x, stage) && x.cnt + 5 + 1 <= 128 {
                break;
            }
        }
        x
    }
}

fn exec(x: &XCode, ecb: &[i32], arg: i32) -> i32 {
    let mut reg: i32 = 0;
    let mut reg2: i32 = 0;
    let mut st = [0i32; 160];
    let mut sp = 0usize;
    for i in 0..x.n {
        match x.op[i] {
            OP_MOV_VAL => reg = x.v[i],
            OP_LOAD_ARG => reg = arg,
            OP_MOV_REG => reg2 = reg,
            OP_NOT => reg = !reg,
            OP_NEG => reg = reg.wrapping_neg(),
            OP_INC => reg = reg.wrapping_add(1),
            OP_DEC => reg = reg.wrapping_sub(1),
            OP_ADD_VAL => reg = reg.wrapping_add(x.v[i]),
            OP_SUB_VAL => reg = reg.wrapping_sub(x.v[i]),
            OP_XOR_VAL => reg ^= x.v[i],
            OP_ADD_REG => reg = reg.wrapping_add(reg2),
            OP_SUB_REG => reg = reg.wrapping_sub(reg2),
            OP_PUSH => {
                st[sp] = reg2;
                sp += 1;
            }
            OP_POP => {
                sp -= 1;
                reg2 = st[sp];
            }
            OP_SHR_REG => reg = ((reg as u32) >> (reg2 & 0xF)) as i32,
            OP_SHL_REG => reg = ((reg as u32) << (reg2 & 0xF)) as i32,
            OP_IMUL_REG => reg = reg.wrapping_mul(reg2),
            OP_TABLE => reg = ecb[(reg & 0x3ff) as usize],
            OP_INTERLACE => reg = ((((reg as u32) & 0xAAAA_AAAA) >> 1) | (((reg as u32) & 0x5555_5555) << 1)) as i32,
            _ => {}
        }
    }
    reg
}

pub struct CxDec {
    ecb: Vec<i32>,
    cache: Mutex<HashMap<i32, Arc<XCode>>>,
}

impl CxDec {
    /// [ecb] = the 1024 little-endian ints of the 4096-byte encryption control block.
    pub fn new(ecb: Vec<i32>) -> Option<CxDec> {
        if ecb.len() != 1024 {
            return None;
        }
        Some(CxDec { ecb, cache: Mutex::new(HashMap::new()) })
    }

    fn program(&self, idx: i32) -> Arc<XCode> {
        let mut c = self.cache.lock().unwrap_or_else(|e| e.into_inner());
        if let Some(x) = c.get(&idx) {
            return x.clone();
        }
        let mut b = Builder { ecb: &self.ecb, seed: idx };
        let x = Arc::new(b.build());
        c.insert(idx, x.clone());
        x
    }

    fn decode_block(&self, hash: u64, offset: i64, buf: &mut [u8]) {
        let idx = (hash & 0x7f) as i32;
        let h = (hash >> 7) as i32;
        let x = self.program(idx);
        let r0 = exec(&x, &self.ecb, h);
        let r1 = exec(&x, &self.ecb, !h);
        let key8 = ((r0 >> 8) & 0xFF) as u8;
        let key9 = ((r0 >> 16) & 0xFF) as u8;
        let mut key10 = (r0 & 0xFF) as u8;
        let key1 = ((r1 as u32) >> 16) as i64;
        let mut key2 = (r1 & 0xFFFF) as i64;
        if key1 == key2 {
            key2 += 1;
        }
        if key10 == 0 {
            key10 = 1;
        }
        let len = buf.len() as i64;
        if key2 >= offset && key2 < offset + len {
            buf[(key2 - offset) as usize] ^= key9;
        }
        if key1 >= offset && key1 < offset + len {
            buf[(key1 - offset) as usize] ^= key8;
        }
        for b in buf.iter_mut() {
            *b ^= key10;
        }
    }

    /// Decrypts (or encrypts, the operation is its own inverse) [buf], the bytes from file offset [offset] on; [hash] = the file's Adler-32.
    pub fn decode(&self, hash: u64, offset: i64, buf: &mut [u8]) {
        let hash = hash & 0xFFFF_FFFF;
        let mut off = offset;
        let mut rest: &mut [u8] = buf;
        let boundary = ((hash & 0x2B2) + 0x2E6) as i64;
        if off < boundary && !rest.is_empty() {
            let d = std::cmp::min(rest.len() as i64, boundary - off) as usize;
            let (a, b) = rest.split_at_mut(d);
            self.decode_block(hash, off, a);
            off += d as i64;
            rest = b;
        }
        if !rest.is_empty() {
            self.decode_block(((hash >> 16) ^ hash) & 0xFFFF_FFFF, off, rest);
        }
    }
}
