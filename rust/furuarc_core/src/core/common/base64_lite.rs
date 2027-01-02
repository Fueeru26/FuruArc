//! Rust twin of core/common/Base64Lite.kt: standard padded Base64, whitespace and '=' ignored when decoding.

const A: &[u8; 64] = b"ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";

pub fn encode(b: &[u8]) -> Vec<u8> {
    let mut out = Vec::with_capacity((b.len() + 2) / 3 * 4);
    for c in b.chunks(3) {
        let b0 = c[0] as usize;
        let b1 = *c.get(1).unwrap_or(&0) as usize;
        let b2 = *c.get(2).unwrap_or(&0) as usize;
        out.push(A[b0 >> 2]);
        out.push(A[((b0 & 3) << 4) | (b1 >> 4)]);
        out.push(if c.len() > 1 { A[((b1 & 15) << 2) | (b2 >> 6)] } else { b'=' });
        out.push(if c.len() > 2 { A[b2 & 63] } else { b'=' });
    }
    out
}

/// None if any byte is outside the alphabet (Kotlin returns null for the same input).
pub fn decode(s: &[u8]) -> Option<Vec<u8>> {
    let mut table = [-1i8; 256];
    for (i, &c) in A.iter().enumerate() {
        table[c as usize] = i as i8;
    }
    let mut out = Vec::with_capacity(s.len() / 4 * 3 + 3);
    let (mut acc, mut bits) = (0u32, 0u32);
    for &c in s {
        if matches!(c, b'=' | b' ' | b'\n' | b'\r' | b'\t') {
            continue;
        }
        let v = table[c as usize];
        if v < 0 {
            return None;
        }
        acc = (acc << 6) | v as u32;
        bits += 6;
        if bits >= 8 {
            bits -= 8;
            out.push((acc >> bits) as u8);
        }
    }
    Some(out)
}

#[cfg(test)]
mod tests {
    #[test]
    fn round_trip() {
        for n in 0..10u8 {
            let d: Vec<u8> = (0..n).collect();
            assert_eq!(super::decode(&super::encode(&d)), Some(d));
        }
        assert_eq!(super::decode(b"a*"), None);
    }
}
