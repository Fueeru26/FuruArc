//! Siglus scene codec: cyclic XOR and the 12-bit-offset LZSS. Ports of core/script/siglus/SiglusCodec.kt (output must stay identical).

/// XORs [data] with [code] repeated, starting at position [start] of the key.
pub fn xor_cycle(data: &mut [u8], code: &[u8], start: usize) {
    if code.is_empty() {
        return;
    }
    let n = code.len();
    let mut k = start % n;
    // whole key rounds at once, so the compiler can vectorise
    let mut i = 0;
    while i < data.len() {
        let run = std::cmp::min(n - k, data.len() - i);
        for (d, c) in data[i..i + run].iter_mut().zip(&code[k..k + run]) {
            *d ^= *c;
        }
        i += run;
        k = 0;
    }
}

/// [packed size u32][original size u32] then groups of 8 ops behind a flag byte (bit set = literal byte; else 16-bit token offset<<4 | (len-2)).
pub fn lzss_unpack(src: &[u8]) -> Option<Vec<u8>> {
    if src.len() < 8 {
        return None;
    }
    let org = u32::from_le_bytes([src[4], src[5], src[6], src[7]]) as u64;
    if org == 0 {
        return Some(Vec::new());
    }
    if org > 0x4000_0000 {
        return None;
    }
    let org = org as usize;
    let mut out = vec![0u8; org];
    let mut o = 0usize;
    let mut si = 8usize;
    while o < org {
        if si >= src.len() {
            return None;
        }
        let mut fl = src[si];
        si += 1;
        for _ in 0..8 {
            if o >= org {
                break;
            }
            if fl & 1 != 0 {
                if si >= src.len() {
                    return None;
                }
                out[o] = src[si];
                o += 1;
                si += 1;
            } else {
                if si + 2 > src.len() {
                    return None;
                }
                let tok = src[si] as usize | ((src[si + 1] as usize) << 8);
                si += 2;
                let off = tok >> 4;
                let len = (tok & 0xf) + 2;
                if off == 0 || off > o {
                    return None;
                }
                let n = std::cmp::min(len, org - o);
                let st = o - off;
                if off >= n {
                    out.copy_within(st..st + n, o);
                } else {
                    for j in 0..n {
                        out[o + j] = out[st + j];
                    }
                }
                o += n;
            }
            fl >>= 1;
        }
    }
    Some(out)
}

/// Greedy LZSS with a hash chain (same choices as the Kotlin writer, so the bytes are identical).
pub fn lzss_pack(src: &[u8]) -> Vec<u8> {
    let n = src.len();
    let mut out: Vec<u8> = Vec::with_capacity(n / 2 + 16);
    out.extend_from_slice(&[0u8; 8]);
    let mut head = vec![-1i32; 1 << 14];
    let mut prev = vec![-1i32; n.max(1)];
    let h = |i: usize| -> usize { (((src[i] as usize) << 6) ^ ((src[i + 1] as usize) << 3) ^ (src[i + 2] as usize)) & 0x3fff };
    let mut i = 0usize;
    let mut group = [0u8; 17];
    while i < n {
        let mut flags = 0u8;
        let mut gl = 1usize;
        let mut items = 0;
        while items < 8 && i < n {
            let mut best_len = 0usize;
            let mut best_off = 0usize;
            if i + 2 < n {
                let mut cand = head[h(i)];
                let mut depth = 0;
                while cand >= 0 && depth < 48 {
                    let c = cand as usize;
                    let off = i - c;
                    if off > 0xfff {
                        break;
                    }
                    let max_l = std::cmp::min(17, n - i);
                    let mut l = 0;
                    while l < max_l && src[c + l] == src[i + l] {
                        l += 1;
                    }
                    if l > best_len {
                        best_len = l;
                        best_off = off;
                        if l == max_l {
                            break;
                        }
                    }
                    cand = prev[c];
                    depth += 1;
                }
            }
            let insert = |p: usize, head: &mut Vec<i32>, prev: &mut Vec<i32>| {
                if p + 2 < n {
                    let k = h(p);
                    prev[p] = head[k];
                    head[k] = p as i32;
                }
            };
            if best_len >= 3 {
                let tok = (best_off << 4) | (best_len - 2);
                group[gl] = tok as u8;
                group[gl + 1] = (tok >> 8) as u8;
                gl += 2;
                for k in 0..best_len {
                    insert(i + k, &mut head, &mut prev);
                }
                i += best_len;
            } else {
                flags |= 1 << items;
                group[gl] = src[i];
                gl += 1;
                insert(i, &mut head, &mut prev);
                i += 1;
            }
            items += 1;
        }
        group[0] = flags;
        out.extend_from_slice(&group[..gl]);
    }
    let total = out.len() as u32;
    out[0..4].copy_from_slice(&total.to_le_bytes());
    out[4..8].copy_from_slice(&(n as u32).to_le_bytes());
    out
}
