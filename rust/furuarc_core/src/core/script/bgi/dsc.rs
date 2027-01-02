//! BGI "DSC FORMAT 1.00" decoder (Huffman + LZ). Twin of BgiDsc.decode; None = Kotlin runs.

const MAX_NATIVE: i32 = 64 * 1024 * 1024; // larger outputs stay in Kotlin (the result is copied once more)

pub fn decode(d: &[u8]) -> Option<Vec<u8>> {
    if d.len() < 0x220 || &d[..15] != b"DSC FORMAT 1.00" {
        return None;
    }
    let le = |o: usize| i32::from_le_bytes([d[o], d[o + 1], d[o + 2], d[o + 3]]);
    let magic = ((d[0] as i32) | ((d[1] as i32) << 8)) << 16;
    let (mut key, out_size, count) = (le(0x10), le(0x14), le(0x18));
    if !(0..=MAX_NATIVE).contains(&out_size) || count < 0 {
        return None;
    }
    let mut codes: Vec<(u8, usize)> = Vec::with_capacity(512); // (depth, code)
    for i in 0..512 {
        let v0 = 20021i32.wrapping_mul(key & 0xffff);
        let v1 = magic | ((key as u32 >> 16) as i32);
        let v1 = v1.wrapping_mul(20021).wrapping_add(key.wrapping_mul(346));
        let v1 = v1.wrapping_add((v0 as u32 >> 16) as i32) & 0xffff;
        key = (v1 << 16).wrapping_add(v0 & 0xffff).wrapping_add(1);
        let depth = d[0x20 + i].wrapping_sub(v1 as u8);
        if depth > 0 {
            codes.push((depth, i));
        }
    }
    codes.sort_unstable();
    let mut parent = [false; 1024];
    let mut code = [-1i32; 1024];
    let (mut left, mut right) = ([0usize; 1024], [0usize; 1024]);
    let mut lists = [[0usize; 512]; 2]; // [li, ri]
    let (mut next, mut nodes, mut depth, mut left_child, mut n) = (1usize, 1usize, 0usize, true, 0usize);
    while n < codes.len() {
        let src = if left_child { 0 } else { 1 };
        left_child = !left_child;
        let mut existed = 0;
        while n < codes.len() && codes[n].0 as usize == depth {
            let idx = *lists[src].get(existed)?;
            code[idx] = codes[n].1 as i32;
            n += 1;
            existed += 1;
        }
        let create = nodes.checked_sub(existed)?;
        for i in 0..create {
            let idx = *lists[src].get(existed + i)?;
            if next + 2 > 1024 {
                return None;
            }
            parent[idx] = true;
            let dst = if left_child { 0 } else { 1 };
            *lists[dst].get_mut(i * 2)? = next;
            left[idx] = next;
            next += 1;
            *lists[dst].get_mut(i * 2 + 1)? = next;
            right[idx] = next;
            next += 1;
        }
        depth += 1;
        nodes = create * 2;
    }
    let size = out_size as usize;
    let mut out = vec![0u8; size];
    let (mut dst, mut pos, mut left_bits, mut cur) = (0usize, 0x220usize, 0u32, 0u32);
    macro_rules! bit {
        () => {{
            if left_bits == 0 {
                cur = *d.get(pos)? as u32;
                pos += 1;
                left_bits = 8;
            }
            left_bits -= 1;
            ((cur >> left_bits) & 1) as usize
        }};
    }
    for _ in 0..count {
        let mut node = 0;
        loop {
            node = if bit!() == 0 { left[node] } else { right[node] };
            if !parent[node] {
                break;
            }
        }
        let c = code[node];
        if c < 0 {
            return None;
        }
        if c >= 256 {
            let mut off = 0;
            for _ in 0..12 {
                off = (off << 1) | bit!();
            }
            off += 2;
            let cnt = (c as usize & 0xff) + 2;
            if off > dst || dst + cnt > size {
                return None;
            }
            for j in 0..cnt {
                out[dst + j] = out[dst - off + j];
            }
            dst += cnt;
        } else {
            *out.get_mut(dst)? = c as u8;
            dst += 1;
        }
    }
    Some(out)
}
