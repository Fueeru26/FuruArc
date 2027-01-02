//! CatSystem2 per-entry name keys: first MT output for seeds base+1 ..= base+n (twin of Twister(seed).rand()).
//! Only mt[0], mt[1] and mt[397] are needed for the first output, so the rest of the state is not built.

fn first_rand(mut seed: i32) -> u32 {
    let (mut m0, mut m1, mut m397) = (0u32, 0u32, 0u32);
    for i in 0..=397 {
        let upper = seed as u32 & 0xffff_0000;
        seed = seed.wrapping_mul(69069).wrapping_add(1);
        let v = upper | (seed as u32 >> 16);
        seed = seed.wrapping_mul(69069).wrapping_add(1);
        match i {
            0 => m0 = v,
            1 => m1 = v,
            397 => m397 = v,
            _ => {}
        }
    }
    let y = (m0 & 0x8000_0000) | (m1 & 0x7fff_ffff);
    let mut y = m397 ^ (y >> 1) ^ if y & 1 != 0 { 0x9908_B0DF } else { 0 };
    y ^= y >> 11;
    y ^= (y << 7) & 0x9D2C_5680;
    y ^= (y << 15) & 0xEFC6_0000;
    y ^ (y >> 18)
}

/// n little-endian u32 keys; None when n is out of range.
pub fn name_keys(base: i32, n: i32) -> Option<Vec<u8>> {
    if !(0..=1_000_000).contains(&n) {
        return None;
    }
    Some((1..=n).flat_map(|i| first_rand(base.wrapping_add(i)).to_le_bytes()).collect())
}
