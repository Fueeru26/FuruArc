//! Twin of the CPU-heavy parts of core/keys/SiglusKeys.kt: the LZSS "oracle" (probe) and the depth-first key search.

/// probe(xorDec(s, key)) without writing the output: (bytes decoded, finished at the end of the blob).
pub fn probe(s: &[u8], key: &[u8], easy: &[u8]) -> Option<(u32, bool)> {
    if key.len() != 16 || easy.len() != 256 {
        return None;
    }
    let n = s.len();
    let at = |i: usize| s[i] ^ key[i & 15] ^ easy[i & 255];
    if n < 9 {
        return Some((0, false));
    }
    let org = u32::from_le_bytes([at(4), at(5), at(6), at(7)]);
    if org == 0 || org > 0x400_0000 {
        return Some((0, false));
    }
    let (mut o, mut si) = (0u32, 8usize);
    while o < org {
        if si >= n {
            return Some((o, false));
        }
        let mut fl = at(si);
        si += 1;
        for _ in 0..8 {
            if o >= org {
                break;
            }
            if fl & 1 != 0 {
                if si >= n {
                    return Some((o, false));
                }
                si += 1;
                o += 1;
            } else {
                if si + 2 > n {
                    return Some((o, false));
                }
                let tok = at(si) as u32 | (at(si + 1) as u32) << 8;
                si += 2;
                let off = tok >> 4;
                if off == 0 || off > o {
                    return Some((o, false));
                }
                o = org.min(o + (tok & 15) + 2);
            }
            fl >>= 1;
        }
    }
    Some((o, n >= si && n - si <= 2))
}

#[derive(Clone, Copy)]
struct St {
    si: usize,
    o: u32,
    fl: u8,
    bit: u8,
    done: bool,
}

enum Step {
    Done,
    Fail,
    Need(usize),
}

fn advance(s: &[u8], st: &mut St, key: &[i16; 16], easy: &[u8]) -> Step {
    let n = s.len();
    loop {
        let si = st.si;
        if si + 1 >= n {
            st.done = true;
            return Step::Done;
        }
        if st.bit == 8 {
            let k = key[si & 15];
            if k < 0 {
                return Step::Need(si & 15);
            }
            st.fl = s[si] ^ easy[si & 255] ^ k as u8;
            st.si = si + 1;
            st.bit = 0;
            continue;
        }
        if (st.fl >> st.bit) & 1 != 0 {
            st.si += 1;
            st.o = st.o.wrapping_add(1);
            st.bit += 1;
            continue;
        }
        if si + 2 > n {
            return Step::Fail;
        }
        let (k0, k1) = (key[si & 15], key[(si + 1) & 15]);
        if k0 < 0 {
            return Step::Need(si & 15);
        }
        if k1 < 0 {
            return Step::Need((si + 1) & 15);
        }
        let tok = (s[si] ^ easy[si & 255] ^ k0 as u8) as u32 | ((s[si + 1] ^ easy[(si + 1) & 255] ^ k1 as u8) as u32) << 8;
        let off = tok >> 4;
        if off == 0 || off > st.o {
            return Step::Fail;
        }
        st.o = st.o.wrapping_add((tok & 15) + 2);
        st.si = si + 2;
        st.bit += 1;
    }
}

struct Search<'a> {
    scenes: Vec<&'a [u8]>,
    easy: &'a [u8],
    nodes: u32,
    limit: u32,
}

impl Search<'_> {
    fn run(&mut self, key: &mut [i16; 16], sts: &mut [St]) -> bool {
        self.nodes += 1;
        if self.nodes > self.limit {
            return false;
        }
        let mut needs = 0u32;
        for (s, st) in self.scenes.iter().zip(sts.iter_mut()) {
            if st.done {
                continue;
            }
            match advance(s, st, key, self.easy) {
                Step::Fail => return false,
                Step::Need(j) => needs |= 1 << j,
                Step::Done => {}
            }
        }
        if needs == 0 {
            return true;
        }
        let mut best: Option<(usize, Vec<i16>)> = None;
        for j in 0..16 {
            if needs & (1 << j) == 0 {
                continue;
            }
            let mut surv = Vec::new();
            for v in 0..256i16 {
                key[j] = v;
                let ok = self.scenes.iter().zip(sts.iter()).all(|(s, st)| {
                    let mut c = *st;
                    st.done || !matches!(advance(s, &mut c, key, self.easy), Step::Fail)
                });
                if ok {
                    surv.push(v);
                }
            }
            key[j] = -1;
            if surv.is_empty() {
                return false;
            }
            if best.as_ref().map_or(true, |b| surv.len() < b.1.len()) {
                best = Some((j, surv));
            }
        }
        let Some((bj, cands)) = best else { return false };
        for v in cands {
            key[bj] = v;
            let mut copy = sts.to_vec();
            if self.run(key, &mut copy) {
                return true;
            }
            if self.nodes > self.limit {
                break;
            }
        }
        key[bj] = -1;
        false
    }
}

/// `data` holds the scenes back to back, `lens` their sizes. Some(true) = `key` now holds the assignment (-1 = never needed).
pub fn search(data: &[u8], lens: &[i32], key: &mut [i16; 16], easy: &[u8], limit: u32) -> Option<bool> {
    if easy.len() != 256 || lens.len() > 16 {
        return None;
    }
    let mut scenes = Vec::new();
    let mut at = 0usize;
    for &l in lens {
        let end = at.checked_add(usize::try_from(l).ok()?)?;
        scenes.push(data.get(at..end)?);
        at = end;
    }
    let mut sts = vec![St { si: 8, o: 0, fl: 0, bit: 8, done: false }; scenes.len()];
    Some(Search { scenes, easy, nodes: 0, limit }.run(key, &mut sts))
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn probe_reads_literals() {
        let (key, easy) = ([0u8; 16], [0u8; 256]);
        let blob = [12u8, 0, 0, 0, 3, 0, 0, 0, 7, 1, 2, 3];
        assert_eq!(probe(&blob, &key, &easy), Some((3, true)));
        assert_eq!(probe(&blob[..11], &key, &easy), Some((2, false)));
    }
}
