//! lz-string base64 codec, twin of core/rpgm/LzString.kt. Text is UTF-16 (lone surrogates kept).
//! None = invalid or over limit -> the Kotlin code runs.
use std::collections::HashMap;

const KEY: &[u8; 65] = b"ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/=";
const MAX_OUT: usize = 64 << 20;

struct Out { s: Vec<u8>, v: usize, pos: u32 }
impl Out {
    fn bit(&mut self, b: u32) {
        self.v = (self.v << 1) | b as usize;
        if self.pos == 5 { self.pos = 0; self.s.push(KEY[self.v]); self.v = 0; } else { self.pos += 1; }
    }
    fn bits(&mut self, mut x: u32, n: u32) { for _ in 0..n { self.bit(x & 1); x >>= 1; } }
}

/// Padded base64 output.
pub fn compress(input: &[u16]) -> Option<Vec<u8>> {
    if input.is_empty() { return Some(Vec::new()); }
    if input.len() > MAX_OUT { return None; }
    let mut single: HashMap<u16, u32> = HashMap::new();
    let mut multi: HashMap<(u32, u16), u32> = HashMap::new();
    let mut pending: HashMap<u32, u16> = HashMap::new(); // single chars not yet written literally
    let (mut enlarge, mut size, mut nb) = (2u32, 3u32, 2u32);
    let mut out = Out { s: Vec::new(), v: 0, pos: 0 };
    let mut w: Option<u32> = None;
    fn grow(e: &mut u32, nb: &mut u32) { *e -= 1; if *e == 0 { *e = 1 << *nb; *nb += 1; } }
    macro_rules! emit {
        ($w:expr) => {{
            if let Some(ch) = pending.remove(&$w) {
                if ch < 256 { out.bits(0, nb); out.bits(ch as u32, 8); } else { out.bits(1, nb); out.bits(ch as u32, 16); }
                grow(&mut enlarge, &mut nb);
            } else {
                out.bits($w, nb);
            }
            grow(&mut enlarge, &mut nb);
        }};
    }
    for &c in input {
        let cc = match single.get(&c) {
            Some(&x) => x,
            None => { single.insert(c, size); pending.insert(size, c); size += 1; size - 1 }
        };
        w = Some(match w {
            None => cc,
            Some(p) => match multi.get(&(p, c)) {
                Some(&x) => x,
                None => { emit!(p); multi.insert((p, c), size); size += 1; cc }
            },
        });
        if nb > 24 { return None; }
    }
    if let Some(p) = w { emit!(p); }
    out.bits(2, nb);
    loop {
        out.v <<= 1;
        if out.pos == 5 { out.s.push(KEY[out.v]); break; }
        out.pos += 1;
    }
    while out.s.len() % 4 != 0 { out.s.push(b'='); }
    Some(out.s)
}

/// [input] = the base64 chars as bytes (any non-alphabet byte counts as 0), must not be empty.
pub fn decompress(input: &[u8]) -> Option<Vec<u16>> {
    if input.is_empty() { return None; }
    let next = |i: usize| input.get(i).map_or(0, |&c| {
        let c = if c == b' ' { b'+' } else { c };
        KEY.iter().position(|&k| k == c).unwrap_or(0) as u32
    });
    let (mut v, mut position, mut index) = (next(0), 32u32, 1usize);
    let mut read = |n: u32| {
        let mut bits = 0u32;
        for i in 0..n {
            let hit = v & position;
            position >>= 1;
            if position == 0 { position = 32; v = next(index); index += 1; }
            if hit > 0 { bits |= 1 << i; }
        }
        (bits, index)
    };
    let first = match read(2).0 { 0 => read(8).0, 1 => read(16).0, _ => return Some(Vec::new()) } as u16;
    let mut res = vec![first];
    // every dictionary entry is a slice (start, len) of the output
    let mut dict: Vec<(usize, usize)> = vec![(0, 0), (0, 0), (0, 0), (0, 1)];
    let (mut ws, mut wl) = (0usize, 1usize);
    let (mut enlarge, mut nb) = (4u32, 3u32);
    let mut used = read(0).1;
    loop {
        if used > input.len() { return Some(Vec::new()); }
        let mut c = read(nb).0 as usize;
        let start = res.len();
        let mut lit = None;
        match c {
            0 | 1 => {
                lit = Some(read(if c == 0 { 8 } else { 16 }).0 as u16);
                c = dict.len();
                dict.push((start, 1));
                enlarge -= 1;
            }
            2 => return Some(res),
            _ => {}
        }
        if enlarge == 0 { enlarge = 1 << nb; nb += 1; }
        let len = if let Some(ch) = lit {
            res.push(ch);
            1
        } else {
            let (s, l) = if c < dict.len() { dict[c] } else if c == dict.len() { (ws, wl + 1) } else { return None };
            if res.len() + l > MAX_OUT { return None; }
            for i in 0..l { let x = res[s + i]; res.push(x); }
            l
        };
        dict.push((ws, wl + 1));
        enlarge -= 1;
        ws = start;
        wl = len;
        if enlarge == 0 { enlarge = 1 << nb; nb += 1; }
        if nb > 24 || res.len() > MAX_OUT { return None; }
        used = read(0).1;
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn round_trip() {
        let t: Vec<u16> = "abababab セーブ 😀 ".repeat(50).encode_utf16().collect();
        assert_eq!(decompress(&compress(&t).unwrap()), Some(t));
    }
}
