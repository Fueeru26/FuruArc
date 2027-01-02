//! Rust twin of app/src/main/java/com/furuarc/core/media/SpecialLz.kt (03_PROGRESS.csv id 78).
//!
//! Ported: the PGD 'GE' LZ compressor (same greedy hash-chain matcher, same bytes). The G00 compressor of that file is
//! already native (nG00Pack, core/image/g00.rs). Rule: every failure returns None.

const WINDOW: usize = 4095;
const MAX_CHAIN: usize = 48;
const KEY: usize = 4;
const NONE: u32 = u32::MAX;

fn key(s: &[u8]) -> usize {
    let mut h = 0i32;
    for &b in &s[..KEY] {
        h = h.wrapping_mul(0x2F0B4F35).wrapping_add(b as i32).wrapping_add(0x9E3779B1u32 as i32);
    }
    ((h ^ ((h as u32) >> 15) as i32) & 0xFFFF) as usize
}

fn end_op(out: &mut Vec<u8>, group: &mut Vec<u8>, flags: &mut u8, ops: &mut u32) {
    *ops += 1;
    if *ops == 8 {
        out.push(*flags);
        out.append(group);
        *flags = 0;
        *ops = 0;
    }
}

pub fn pgd(data: &[u8]) -> Option<Vec<u8>> {
    let n = data.len();
    if n > i32::MAX as usize / 2 {
        return None;
    }
    let mut head = vec![NONE; 1 << 16];
    let mut prev = Vec::new();
    prev.try_reserve_exact(n).ok()?;
    prev.resize(n, NONE);
    let mut out = Vec::new();
    out.try_reserve(n / 2 + 16).ok()?;
    let mut group = Vec::with_capacity(2100);
    let (mut flags, mut ops) = (0u8, 0u32);
    let (mut i, mut inserted) = (0usize, 0usize);
    let mut literal: Option<usize> = None;

    macro_rules! flush_literal {
        ($start:expr, $end:expr) => {
            for run in data[$start..$end].chunks(255) {
                group.push(run.len() as u8);
                group.extend_from_slice(run);
                end_op(&mut out, &mut group, &mut flags, &mut ops);
            }
        };
    }

    while i < n {
        let (mut best, mut offset) = (0usize, 0usize);
        if i + KEY <= n {
            while inserted < i {
                if inserted + KEY <= n {
                    let k = key(&data[inserted..]);
                    prev[inserted] = head[k];
                    head[k] = inserted as u32;
                }
                inserted += 1;
            }
            let limit = (n - i).min(2051);
            let mut candidate = head[key(&data[i..])];
            let mut chain = 0;
            while candidate != NONE && chain < MAX_CHAIN {
                let c = candidate as usize;
                if i - c > WINDOW {
                    break;
                }
                let len = data[c..c + limit].iter().zip(&data[i..i + limit]).take_while(|(a, b)| a == b).count();
                if len > best {
                    best = len;
                    offset = i - c;
                    if len == limit {
                        break;
                    }
                }
                candidate = prev[c];
                chain += 1;
            }
        }
        if best >= KEY {
            if let Some(start) = literal.take() {
                flush_literal!(start, i);
            }
            flags |= 1 << ops;
            if best <= 11 {
                group.extend_from_slice(&(((offset << 4) | 8 | (best - 4)) as u16).to_le_bytes());
            } else {
                let c = best - 4;
                group.extend_from_slice(&(((offset << 4) | (c >> 8)) as u16).to_le_bytes());
                group.push(c as u8);
            }
            end_op(&mut out, &mut group, &mut flags, &mut ops);
            i += best;
        } else {
            literal.get_or_insert(i);
            i += 1;
        }
    }
    if let Some(start) = literal {
        flush_literal!(start, n);
    }
    if ops > 0 {
        out.push(flags);
        out.append(&mut group);
    }
    Some(out)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn literals_then_match() {
        // "abcd" + "abcd": one literal run of 4, then a match of length 4 at offset 4
        assert_eq!(pgd(b"abcdabcd").unwrap(), vec![0b10, 4, b'a', b'b', b'c', b'd', 0x48, 0x00]);
        assert!(pgd(&[]).unwrap().is_empty());
    }
}
