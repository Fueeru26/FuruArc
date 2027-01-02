//! Rust twin of the LZW decoder in formats/EscudeFormat.kt. None wherever Kotlin would throw.

const DICT: usize = 0x8900;
const MAX_OUT: usize = 1 << 28;

pub fn lzw_decode(data: &[u8]) -> Option<Vec<u8>> {
    if data.len() < 8 {
        return None;
    }
    let size = u32::from_be_bytes([data[4], data[5], data[6], data[7]]) as usize;
    if size > MAX_OUT {
        return None;
    }
    let mut out = vec![0u8; size];
    let mut pos = 8usize; // next byte to load
    let mut acc = 0u64; // low `have` bits are unread, MSB first
    let mut have = 0u32;
    let mut dict = vec![0usize; DICT + 2];
    let (mut width, mut dpos, mut dst) = (9u32, 0usize, 0usize);
    while dst < size {
        while have < width {
            acc = (acc << 8) | *data.get(pos)? as u64;
            pos += 1;
            have += 8;
        }
        have -= width;
        let token = ((acc >> have) & ((1u64 << width) - 1)) as usize;
        match token {
            0x100 => break,
            0x101 => {
                width += 1;
                if width > 24 {
                    return None;
                }
            }
            0x102 => {
                width = 9;
                dpos = 0;
            }
            _ => {
                if dpos >= DICT {
                    return None;
                }
                dict[dpos] = dst;
                dpos += 1;
                if token < 0x100 {
                    out[dst] = token as u8;
                    dst += 1;
                } else {
                    let t = token.checked_sub(0x103)?;
                    if t + 1 >= dpos {
                        return None;
                    }
                    let s = dict[t];
                    let count = (size - dst).min((dict[t + 1] + 1).checked_sub(s)?);
                    // forward byte copy: source and destination may overlap
                    for i in 0..count {
                        out[dst + i] = out[s + i];
                    }
                    dst += count;
                }
            }
        }
    }
    Some(out)
}

#[cfg(test)]
mod tests {
    #[test]
    fn literal_then_end() {
        // 9-bit tokens 'A', 0x100
        let d = [0, 0, 0, 0, 0, 0, 0, 2, 0x20, 0xC0, 0x00];
        assert_eq!(super::lzw_decode(&d), Some(vec![b'A', 0]));
        assert_eq!(super::lzw_decode(&d[..8]), None);
    }
}
