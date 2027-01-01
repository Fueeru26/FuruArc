//! Twin of core/kirikiri/Pbd4s0.kt: unwraps "TJS/4s0" (keyed BLAKE2s, XXH32, ChaCha + xorshift, framed LZ4). None = damaged / unknown.

const MAX_OUT: usize = 256 << 20;

fn le32(d: &[u8], p: usize) -> u32 {
    u32::from_le_bytes([d[p], d[p + 1], d[p + 2], d[p + 3]])
}

fn xxh32(d: &[u8], seed: u32) -> u32 {
    const P: [u32; 5] = [2654435761, 2246822519, 3266489917, 668265263, 374761393];
    let n = d.len();
    let mut p = 0;
    let mut h = if n >= 16 {
        let mut v = [seed.wrapping_add(P[0]).wrapping_add(P[1]), seed.wrapping_add(P[1]), seed, seed.wrapping_sub(P[0])];
        while p + 16 <= n {
            for x in &mut v {
                *x = x.wrapping_add(le32(d, p).wrapping_mul(P[1])).rotate_left(13).wrapping_mul(P[0]);
                p += 4;
            }
        }
        v[0].rotate_left(1).wrapping_add(v[1].rotate_left(7)).wrapping_add(v[2].rotate_left(12)).wrapping_add(v[3].rotate_left(18))
    } else {
        seed.wrapping_add(P[4])
    };
    h = h.wrapping_add(n as u32);
    while p + 4 <= n {
        h = h.wrapping_add(le32(d, p).wrapping_mul(P[2])).rotate_left(17).wrapping_mul(P[3]);
        p += 4;
    }
    while p < n {
        h = h.wrapping_add((d[p] as u32).wrapping_mul(P[4])).rotate_left(11).wrapping_mul(P[0]);
        p += 1;
    }
    h = (h ^ (h >> 15)).wrapping_mul(P[1]);
    h = (h ^ (h >> 13)).wrapping_mul(P[2]);
    h ^ (h >> 16)
}

const B_IV: [u32; 8] = [0x6A09E667, 0xBB67AE85, 0x3C6EF372, 0xA54FF53A, 0x510E527F, 0x9B05688C, 0x1F83D9AB, 0x5BE0CD19];
const SIGMA: [[usize; 16]; 10] = [
    [0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15],
    [14, 10, 4, 8, 9, 15, 13, 6, 1, 12, 0, 2, 11, 7, 5, 3],
    [11, 8, 12, 0, 5, 2, 15, 13, 10, 14, 3, 6, 7, 1, 9, 4],
    [7, 9, 3, 1, 13, 12, 11, 14, 2, 6, 5, 10, 4, 0, 15, 8],
    [9, 0, 5, 7, 2, 4, 10, 15, 14, 1, 11, 12, 6, 8, 3, 13],
    [2, 12, 6, 10, 0, 11, 8, 3, 4, 13, 7, 5, 15, 14, 1, 9],
    [12, 5, 1, 15, 14, 13, 4, 10, 0, 7, 6, 3, 9, 2, 8, 11],
    [13, 11, 7, 14, 12, 1, 3, 9, 5, 0, 15, 4, 8, 6, 2, 10],
    [6, 15, 14, 9, 11, 3, 0, 8, 12, 2, 13, 7, 1, 4, 10, 5],
    [10, 2, 8, 4, 7, 6, 1, 5, 15, 11, 9, 14, 3, 12, 13, 0],
];

fn blake2s(key: &[u8; 4], msg: &[u8]) -> [u8; 32] {
    let mut h = B_IV;
    h[0] ^= 0x0101_0000 ^ (4 << 8) ^ 32;
    let mut data = vec![0u8; 64 + msg.len()];
    data[..4].copy_from_slice(key);
    data[64..].copy_from_slice(msg);
    let (mut t, mut off) = (0u64, 0usize);
    loop {
        let remaining = data.len() - off;
        let last = remaining <= 64;
        let len = remaining.min(64);
        let mut block = [0u8; 64];
        block[..len].copy_from_slice(&data[off..off + len]);
        t += len as u64;
        compress(&mut h, &block, t, last);
        off += 64;
        if last {
            break;
        }
    }
    let mut out = [0u8; 32];
    for i in 0..8 {
        out[i * 4..i * 4 + 4].copy_from_slice(&h[i].to_le_bytes());
    }
    out
}

fn compress(h: &mut [u32; 8], block: &[u8; 64], t: u64, last: bool) {
    let mut m = [0u32; 16];
    for i in 0..16 {
        m[i] = le32(block, i * 4);
    }
    let mut v = [0u32; 16];
    v[..8].copy_from_slice(h);
    v[8..].copy_from_slice(&B_IV);
    v[12] ^= t as u32;
    v[13] ^= (t >> 32) as u32;
    if last {
        v[14] = !v[14];
    }
    let mut g = |a: usize, b: usize, c: usize, d: usize, x: u32, y: u32| {
        v[a] = v[a].wrapping_add(v[b]).wrapping_add(x);
        v[d] = (v[d] ^ v[a]).rotate_right(16);
        v[c] = v[c].wrapping_add(v[d]);
        v[b] = (v[b] ^ v[c]).rotate_right(12);
        v[a] = v[a].wrapping_add(v[b]).wrapping_add(y);
        v[d] = (v[d] ^ v[a]).rotate_right(8);
        v[c] = v[c].wrapping_add(v[d]);
        v[b] = (v[b] ^ v[c]).rotate_right(7);
    };
    for s in &SIGMA {
        g(0, 4, 8, 12, m[s[0]], m[s[1]]);
        g(1, 5, 9, 13, m[s[2]], m[s[3]]);
        g(2, 6, 10, 14, m[s[4]], m[s[5]]);
        g(3, 7, 11, 15, m[s[6]], m[s[7]]);
        g(0, 5, 10, 15, m[s[8]], m[s[9]]);
        g(1, 6, 11, 12, m[s[10]], m[s[11]]);
        g(2, 7, 8, 13, m[s[12]], m[s[13]]);
        g(3, 4, 9, 14, m[s[14]], m[s[15]]);
    }
    for i in 0..8 {
        h[i] ^= v[i] ^ v[i + 8];
    }
}

fn qr(s: &mut [u32; 16], a: usize, b: usize, c: usize, d: usize) {
    s[a] = s[a].wrapping_add(s[b]);
    s[d] = (s[d] ^ s[a]).rotate_left(16);
    s[c] = s[c].wrapping_add(s[d]);
    s[b] = (s[b] ^ s[c]).rotate_left(12);
    s[a] = s[a].wrapping_add(s[b]);
    s[d] = (s[d] ^ s[a]).rotate_left(8);
    s[c] = s[c].wrapping_add(s[d]);
    s[b] = (s[b] ^ s[c]).rotate_left(7);
}

fn decrypt(body: &mut [u8], seed: u32, iv: &[u8], field: u32) -> Option<()> {
    let (rounds, p4) = match field {
        1 => (8, 0x10),
        2 => (12, 8),
        3 => (20, 4),
        4 => (8, 1),
        5 => (12, 1),
        6 => (20, 1),
        _ => return None,
    };
    let key = blake2s(&seed.to_le_bytes(), iv);
    let lo = xxh32(iv, seed);
    let mut fallback = seed ^ lo;
    if fallback == 0 {
        fallback = if seed != 0 { seed } else { u32::MAX };
    }
    let mut w = vec![0u32; p4 * 16];
    for (counter, chunk) in body.chunks_mut(p4 * 64).enumerate() {
        let mut st = [0u32; 16];
        st[..4].copy_from_slice(&[0x61707865, 0x3320646e, 0x79622d32, 0x6b206574]);
        for i in 0..8 {
            st[4 + i] = le32(&key, i * 4);
        }
        st[12] = counter as u32;
        st[13] = ((counter as u64) >> 32) as u32;
        st[14] = lo;
        st[15] = seed;
        let mut x = st;
        for _ in 0..rounds / 2 {
            qr(&mut x, 0, 4, 8, 12);
            qr(&mut x, 1, 5, 9, 13);
            qr(&mut x, 2, 6, 10, 14);
            qr(&mut x, 3, 7, 11, 15);
            qr(&mut x, 0, 5, 10, 15);
            qr(&mut x, 1, 6, 11, 12);
            qr(&mut x, 2, 7, 8, 13);
            qr(&mut x, 3, 4, 9, 14);
        }
        for i in 0..16 {
            w[i] = x[i].wrapping_add(st[i]);
        }
        for i in 16..w.len() {
            let mut v = w[i - 16];
            v ^= v << 13;
            v ^= v >> 17;
            v ^= v << 5;
            w[i] = if v == 0 { fallback } else { v };
        }
        for (i, b) in chunk.iter_mut().enumerate() {
            *b ^= (w[i >> 2] >> ((i & 3) * 8)) as u8;
        }
    }
    Some(())
}

/// Length nibble plus its 255-run extension.
fn length(d: &[u8], p: &mut usize, mut v: usize) -> Option<usize> {
    if v == 15 {
        loop {
            let b = *d.get(*p)?;
            *p += 1;
            v += b as usize;
            if b != 255 {
                break;
            }
        }
    }
    Some(v)
}

fn lz4_stream(d: &[u8]) -> Option<Vec<u8>> {
    let mut out: Vec<u8> = Vec::new();
    let mut pos = 0;
    while pos + 2 <= d.len() {
        let n = d[pos] as usize | (d[pos + 1] as usize) << 8;
        if n == 0 || pos + 2 + n > d.len() {
            break;
        }
        let window = out.len().saturating_sub(65536);
        let (mut p, end) = (pos + 2, pos + 2 + n);
        while p < end {
            let t = *d.get(p)? as usize;
            p += 1;
            let l = length(d, &mut p, t >> 4)?;
            let lit = d.get(p..p.checked_add(l)?)?;
            if out.len() + l > MAX_OUT {
                return None;
            }
            out.try_reserve(l).ok()?;
            out.extend_from_slice(lit);
            p += l;
            if p >= end {
                break;
            }
            let off = *d.get(p)? as usize | (*d.get(p + 1)? as usize) << 8;
            p += 2;
            let m = length(d, &mut p, t & 15)? + 4;
            if off == 0 || off > out.len() - window || out.len() + m > MAX_OUT {
                return None;
            }
            out.try_reserve(m).ok()?;
            let s = out.len() - off;
            for k in 0..m {
                let b = out[s + k];
                out.push(b);
            }
        }
        pos = end;
    }
    if out.is_empty() {
        None
    } else {
        Some(out)
    }
}

pub fn unwrap(b: &[u8]) -> Option<Vec<u8>> {
    if b.len() <= 16 || &b[..8] != b"TJS/4s0\0" {
        return None;
    }
    let seed = le32(b, 8);
    let crypt = b[12] as u32 | (b[13] as u32) << 8;
    let iv_len = b[14] as usize | (b[15] as usize) << 8;
    let iv = b.get(16..16 + iv_len)?;
    let mut body = b[16 + iv_len..].to_vec();
    if crypt != 0 {
        decrypt(&mut body, seed, iv, crypt)?;
    }
    lz4_stream(&body)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn known_hash_and_plain_stream() {
        assert_eq!(xxh32(b"", 0), 0x02CC5D05);
        let mut f = b"TJS/4s0\0\0\0\0\0\0\0\0\0".to_vec();
        f.extend_from_slice(&[4, 0, 0x30, b'a', b'b', b'c']);
        assert_eq!(unwrap(&f).unwrap(), b"abc");
        assert!(unwrap(&f[..17]).is_none());
    }
}
