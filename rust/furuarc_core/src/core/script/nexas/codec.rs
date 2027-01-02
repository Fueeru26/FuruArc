//! NeXAS index Huffman decoder. Twin of NexasCodec.huffDecode; None = Kotlin runs.

const MAX_NATIVE: usize = 64 * 1024 * 1024;

struct Bits<'a> { b: &'a [u8], pos: usize, cur: u32, left: u32 }

impl Bits<'_> {
    fn bit(&mut self) -> Option<u32> {
        if self.left == 0 {
            self.cur = *self.b.get(self.pos)? as u32;
            self.pos += 1;
            self.left = 8;
        }
        self.left -= 1;
        Some((self.cur >> self.left) & 1)
    }
}

/// Node = [left, right, symbol]; left == 0 means leaf (the root is index 0 and is never a child).
fn tree(r: &mut Bits, depth: u32, leaves: &mut u32, t: &mut Vec<[usize; 3]>) -> Option<usize> {
    if depth > 300 || *leaves > 512 {
        return None;
    }
    let me = t.len();
    t.push([0, 0, 0]);
    if r.bit()? == 1 {
        t[me][0] = tree(r, depth + 1, leaves, t)?;
        t[me][1] = tree(r, depth + 1, leaves, t)?;
    } else {
        *leaves += 1;
        let mut s = 0;
        for _ in 0..8 {
            s = (s << 1) | r.bit()?;
        }
        t[me][2] = s as usize;
    }
    Some(me)
}

pub fn huff_decode(data: &[u8], off: usize, len: usize, out_len: usize) -> Option<Vec<u8>> {
    if out_len > MAX_NATIVE {
        return None;
    }
    let mut r = Bits { b: data.get(..off.checked_add(len)?)?, pos: off, cur: 0, left: 0 };
    let mut t = Vec::with_capacity(1024);
    tree(&mut r, 0, &mut 0, &mut t)?;
    if t[0][0] == 0 {
        return Some(vec![t[0][2] as u8; out_len]);
    }
    let mut out = vec![0u8; out_len];
    for o in out.iter_mut() {
        let mut n = 0;
        while t[n][0] != 0 {
            n = t[n][r.bit()? as usize];
        }
        *o = t[n][2] as u8;
    }
    Some(out)
}
