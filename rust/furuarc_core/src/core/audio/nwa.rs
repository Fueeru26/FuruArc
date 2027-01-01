//! NWA DPCM (modes 0..5), twin of core/audio/AudNwa.kt. The header is parsed by Kotlin. None = Kotlin runs.

pub struct Params { pub channels: usize, pub bps: u32, pub comp: u32, pub rle: bool, pub blocks: usize, pub samples: usize, pub block_size: usize, pub final_size: i32 }

struct Bits<'a> { d: &'a [u8], pos: usize, bit: u32 }

impl Bits<'_> {
    fn get(&mut self, n: u32) -> u32 {
        let (mut v, mut got) = (0, 0);
        while got < n {
            let cur = self.d.get(self.pos).copied().unwrap_or(0) as u32;
            let take = (8 - self.bit).min(n - got);
            v |= ((cur >> self.bit) & ((1 << take) - 1)) << got;
            got += take;
            self.bit += take;
            if self.bit == 8 { self.bit = 0; self.pos += 1; }
        }
        v
    }
}

fn step(s: i32, v: u32, bits: u32, shift: u32) -> i32 {
    let sign = 1 << (bits - 1);
    let d = ((v & (sign - 1)) << shift) as i32;
    (if v & sign != 0 { s.wrapping_sub(d) } else { s.wrapping_add(d) }) as i16 as i32
}

/// [b] = the whole file; result = PCM16 LE.
pub fn decode(b: &[u8], h: &Params) -> Option<Vec<u8>> {
    if !(1..=2).contains(&h.channels) || (h.bps != 8 && h.bps != 16) || h.comp > 5 || h.block_size == 0 || h.samples > 300 << 20 { return None; }
    let table = b.get(0x2C..)?.get(..h.blocks.checked_mul(4)?)?;
    let mut out = Vec::new();
    out.try_reserve_exact(h.samples * 2).ok()?;
    let mut remaining = h.samples;
    let mut sample = [0i32; 2];
    for (bi, e) in table.chunks_exact(4).enumerate() {
        if remaining == 0 { break; }
        let off = usize::try_from(i32::from_le_bytes([e[0], e[1], e[2], e[3]])).ok()?;
        let bytes = h.bps as usize / 8;
        let head = b.get(off..off.checked_add(h.channels * bytes)?)?;
        for (c, x) in head.chunks_exact(bytes).enumerate() {
            sample[c] = if bytes == 1 { x[0] as i32 } else { i16::from_le_bytes([x[0], x[1]]) as i32 };
        }
        let size = if bi + 1 == h.blocks && h.final_size > 0 { h.final_size as usize } else { h.block_size };
        let n = size.min(remaining);
        let mut br = Bits { d: b, pos: off + head.len(), bit: 0 };
        let (mut ch, mut repeat) = (0, 0);
        for _ in 0..n {
            if repeat == 0 {
                let ctl = br.get(3);
                if ctl == 7 {
                    if br.get(1) == 1 {
                        sample[ch] = 0;
                    } else {
                        let (bits, shift) = if h.comp < 3 { (8 - h.comp, 9 + h.comp) } else { (8, 9) };
                        sample[ch] = step(sample[ch], br.get(bits), bits, shift);
                    }
                } else if ctl != 0 {
                    let (bits, shift) = if h.comp < 3 { (5 - h.comp, 2 + ctl + h.comp) } else { (3 + h.comp, 1 + ctl) };
                    sample[ch] = step(sample[ch], br.get(bits), bits, shift);
                } else if h.rle {
                    repeat = br.get(1);
                    if repeat == 1 {
                        repeat = br.get(2);
                        if repeat == 3 { repeat = br.get(8); }
                    }
                }
            } else {
                repeat -= 1;
            }
            let v = if h.bps == 8 { ((sample[ch] & 0xFF) - 128) << 8 } else { sample[ch] };
            out.extend_from_slice(&(v as i16).to_le_bytes());
            if h.channels == 2 { ch ^= 1; }
        }
        remaining -= n;
    }
    if remaining > 0 { None } else { Some(out) }
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn silence_and_bad_table() {
        let mut b = vec![0u8; 0x2C];
        b.extend_from_slice(&0x30i32.to_le_bytes());
        b.extend_from_slice(&[5, 0, 0, 0]);
        let mut h = Params { channels: 1, bps: 16, comp: 2, rle: false, blocks: 1, samples: 3, block_size: 3, final_size: 0 };
        assert_eq!(decode(&b, &h), Some(vec![5, 0, 5, 0, 5, 0]));
        h.blocks = 100;
        assert_eq!(decode(&b, &h), None);
    }
}
