//! Port of the pixel decoding of core/image/ImgTlg.kt (TLG5 and TLG6). The header is parsed in Kotlin; here [data_offset] is the
//! position of the first field after the width / height. Every problem returns None (the Kotlin decoder then reports the error).

use std::sync::OnceLock;

const MAX_DIM: usize = 16384;

fn u32_at(b: &[u8], o: usize) -> Option<i32> {
    let s = b.get(o..o.checked_add(4)?)?;
    Some(i32::from_le_bytes([s[0], s[1], s[2], s[3]]))
}

/// TLG5-style LZSS; returns the final window position.
fn lzss(out: &mut [u8], inb: &[u8], text: &mut [u8; 4096], r0: usize) -> usize {
    let mut r = r0;
    let mut flags: u32 = 0;
    let mut o = 0usize;
    let mut i = 0usize;
    while i < inb.len() {
        flags >>= 1;
        if flags & 0x100 == 0 {
            flags = inb[i] as u32 | 0xFF00;
            i += 1;
        }
        if flags & 1 != 0 {
            let mut mpos = inb[i] as usize | (((inb[i + 1] & 0x0F) as usize) << 8);
            let mut mlen = ((inb[i + 1] & 0xF0) >> 4) as usize + 3;
            i += 2;
            if mlen == 18 {
                mlen += inb[i] as usize;
                i += 1;
            }
            while mlen > 0 {
                mlen -= 1;
                let c = text[mpos];
                if o < out.len() {
                    out[o] = c;
                    o += 1;
                }
                text[r] = c;
                r = (r + 1) & 4095;
                mpos = (mpos + 1) & 4095;
            }
        } else {
            let c = inb[i];
            i += 1;
            if o < out.len() {
                out[o] = c;
                o += 1;
            }
            text[r] = c;
            r = (r + 1) & 4095;
        }
    }
    r
}

pub fn decode_v5(b: &[u8], data_offset: usize, w: usize, ht: usize, colors: usize) -> Option<Vec<u8>> {
    if w == 0 || ht == 0 || w > MAX_DIM || ht > MAX_DIM || (colors != 3 && colors != 4) {
        return None;
    }
    let block_h = u32_at(b, data_offset)?;
    if block_h <= 0 {
        return None;
    }
    let block_h = block_h as usize;
    let block_count = (ht - 1) / block_h + 1;
    let mut pos = data_offset + 4 + block_count * 4;
    if pos > b.len() {
        return None;
    }
    let rows = block_h.min(ht);
    let buf_len = w * rows;
    let mut out = vec![0u8; w * ht * 4];
    let mut text = [0u8; 4096];
    let mut r = 0usize;
    let mut chan: Vec<Vec<u8>> = (0..colors).map(|_| vec![0u8; buf_len]).collect();
    let mut y0 = 0usize;
    while y0 < ht {
        for c in 0..colors {
            if pos + 5 > b.len() {
                return None;
            }
            let mark = b[pos];
            let size = u32_at(b, pos + 1)?;
            pos += 5;
            if size < 0 || size as usize > b.len() - pos {
                return None;
            }
            let size = size as usize;
            if mark == 0 {
                r = lzss(&mut chan[c], &b[pos..pos + size], &mut text, r);
            } else {
                let n = size.min(buf_len);
                chan[c][..n].copy_from_slice(&b[pos..pos + n]);
            }
            pos += size;
        }
        let y_lim = (y0 + block_h).min(ht);
        let mut bp = 0usize;
        for y in y0..y_lim {
            let cur = y * w * 4;
            let mut o = cur;
            let mut u = cur.wrapping_sub(w * 4);
            let (mut pr, mut pg, mut pb, mut pa) = (0u32, 0u32, 0u32, 0u32);
            for x in 0..w {
                let g = chan[1][bp + x] as u32;
                let bb = (chan[0][bp + x] as u32 + g) & 0xFF;
                let rr = (chan[2][bp + x] as u32 + g) & 0xFF;
                pb = (pb + bb) & 0xFF;
                pg = (pg + g) & 0xFF;
                pr = (pr + rr) & 0xFF;
                let mut oa = 0xFFu32;
                if colors == 4 {
                    pa = (pa + chan[3][bp + x] as u32) & 0xFF;
                    oa = pa;
                }
                if y > 0 {
                    out[o] = ((pr + out[u] as u32) & 0xFF) as u8;
                    out[o + 1] = ((pg + out[u + 1] as u32) & 0xFF) as u8;
                    out[o + 2] = ((pb + out[u + 2] as u32) & 0xFF) as u8;
                    if colors == 4 {
                        oa = (pa + out[u + 3] as u32) & 0xFF;
                    }
                } else {
                    out[o] = pr as u8;
                    out[o + 1] = pg as u8;
                    out[o + 2] = pb as u8;
                }
                out[o + 3] = oa as u8;
                o += 4;
                u = u.wrapping_add(4);
            }
            bp += w;
        }
        y0 += block_h;
    }
    Some(out)
}

// ---------------------------------------------------------------- TLG6

const W_BLOCK: usize = 8;
const H_BLOCK: usize = 8;
const GOLOMB_N: usize = 4;
const LZ_BITS: i32 = 12;
const LZ_SIZE: usize = 1 << 12;

fn leading_zero() -> &'static [u8; LZ_SIZE] {
    static T: OnceLock<[u8; LZ_SIZE]> = OnceLock::new();
    T.get_or_init(|| {
        let mut t = [0u8; LZ_SIZE];
        for i in 0..LZ_SIZE {
            let mut cnt = 0;
            let mut j = 1usize;
            while j != LZ_SIZE && (i & j) == 0 {
                j <<= 1;
                cnt += 1;
            }
            cnt += 1;
            if j == LZ_SIZE {
                cnt = 0;
            }
            t[i] = cnt as u8;
        }
        t
    })
}

/// GOLOMB_BITS[a][n] flattened as [a * 4 + n], 1024 rows.
fn golomb_bits() -> &'static Vec<u8> {
    static T: OnceLock<Vec<u8>> = OnceLock::new();
    T.get_or_init(|| {
        const COMP: [[u16; 9]; 4] = [
            [3, 7, 15, 27, 63, 108, 223, 448, 130],
            [3, 5, 13, 24, 51, 95, 192, 384, 257],
            [2, 5, 12, 21, 39, 86, 155, 320, 384],
            [2, 3, 9, 18, 33, 61, 129, 258, 511],
        ];
        let mut t = vec![0u8; GOLOMB_N * 2 * 128 * GOLOMB_N];
        for n in 0..GOLOMB_N {
            let mut a = 0usize;
            for i in 0..9 {
                for _ in 0..COMP[n][i] {
                    t[a * GOLOMB_N + n] = i as u8;
                    a += 1;
                }
            }
        }
        t
    })
}

fn rd32(p: &[u8], o: usize) -> u32 {
    u32::from_le_bytes([p[o], p[o + 1], p[o + 2], p[o + 3]])
}

/// Golomb values from [pool] into the channel byte at [shift] of [pixel_buf]; [first] = the whole word is replaced.
fn golomb(pixel_buf: &mut [u32], shift: u32, count: usize, pool: &[u8], first: bool) -> Option<()> {
    let lz = leading_zero();
    let gb = golomb_bits();
    let mask = !(0xFFu32 << shift);
    let mut pi = 0usize;
    let mut n: i32 = GOLOMB_N as i32 - 1;
    let mut a: i32 = 0;
    let mut bit_pos: u32 = 1;
    let mut zero = pool[0] & 1 == 0;
    let mut pixel = 0usize;
    while pixel < count {
        let mut t0 = rd32(pool, pi) >> bit_pos;
        let mut b0 = lz[(t0 as usize) & (LZ_SIZE - 1)] as i32;
        let mut bc0 = b0;
        while b0 == 0 {
            bc0 += LZ_BITS;
            bit_pos += LZ_BITS as u32;
            pi += (bit_pos >> 3) as usize;
            bit_pos &= 7;
            t0 = rd32(pool, pi) >> bit_pos;
            b0 = lz[(t0 as usize) & (LZ_SIZE - 1)] as i32;
            bc0 += b0;
        }
        bit_pos += b0 as u32;
        pi += (bit_pos >> 3) as usize;
        bit_pos &= 7;
        bc0 -= 1;
        if bc0 > 30 || bc0 < 0 {
            return None;
        }
        let mut run: i32 = 1 << bc0;
        run = run.wrapping_add(((rd32(pool, pi) >> bit_pos) as i32) & (run - 1));
        bit_pos += bc0 as u32;
        pi += (bit_pos >> 3) as usize;
        bit_pos &= 7;
        if zero {
            let mut c = run;
            while c > 0 && pixel < count {
                c -= 1;
                if first {
                    pixel_buf[pixel] = 0;
                } else {
                    pixel_buf[pixel] &= mask;
                }
                pixel += 1;
            }
        } else {
            let mut c = run;
            while c > 0 && pixel < count {
                c -= 1;
                if a < 0 {
                    return None;
                }
                let k = *gb.get(a as usize * GOLOMB_N + n as usize)? as u32;
                let mut t = rd32(pool, pi) >> bit_pos;
                let mut bit_count: i32;
                let mut bb: u32;
                if t != 0 {
                    bb = lz[(t as usize) & (LZ_SIZE - 1)] as u32;
                    bit_count = bb as i32;
                    while bb == 0 {
                        bit_count += LZ_BITS;
                        bit_pos += LZ_BITS as u32;
                        pi += (bit_pos >> 3) as usize;
                        bit_pos &= 7;
                        t = rd32(pool, pi) >> bit_pos;
                        bb = lz[(t as usize) & (LZ_SIZE - 1)] as u32;
                        bit_count += bb as i32;
                    }
                    bit_count -= 1;
                } else {
                    pi += 5;
                    bit_count = pool[pi - 1] as i32;
                    bit_pos = 0;
                    t = rd32(pool, pi);
                    bb = 0;
                }
                let mut v: i32 = bit_count.wrapping_shl(k).wrapping_add(((t >> bb) & ((1u32 << k) - 1)) as i32);
                let sign = (v & 1) - 1;
                v >>= 1;
                a = a.wrapping_add(v);
                let value = (((v ^ sign).wrapping_add(sign).wrapping_add(1)) & 0xFF) as u32;
                pixel_buf[pixel] = if first { value } else { (pixel_buf[pixel] & mask) | (value << shift) };
                pixel += 1;
                bit_pos += bb;
                bit_pos += k;
                pi += (bit_pos >> 3) as usize;
                bit_pos &= 7;
                n -= 1;
                if n < 0 {
                    a >>= 1;
                    n = GOLOMB_N as i32 - 1;
                }
            }
        }
        zero = !zero;
    }
    Some(())
}

const C_FE: u32 = 0xFEFE_FEFE;
const C_7F: u32 = 0x7F7F_7F7F;
const C_80: u32 = 0x8080_8080;
const C_01: u32 = 0x0101_0101;
const C_0100: u32 = 0x0101_0100;

fn gt_mask(a: u32, b: u32) -> u32 {
    let tmp2 = !b;
    let tmp = ((a & tmp2).wrapping_add(((a ^ tmp2) >> 1) & C_7F)) & C_80;
    ((tmp >> 7).wrapping_add(C_7F)) ^ C_7F
}

fn packed_add(a: u32, b: u32) -> u32 {
    a.wrapping_add(b).wrapping_sub((((a & b) << 1).wrapping_add((a ^ b) & C_FE)) & C_0100)
}

fn med(a: u32, b: u32, c: u32, v: u32) -> u32 {
    let aa_gt_bb = gt_mask(a, b);
    let x = (a ^ b) & aa_gt_bb;
    let aa = x ^ a;
    let bb = x ^ b;
    let n = gt_mask(c, bb);
    let nn = gt_mask(aa, c);
    let m = !(n | nn);
    packed_add((n & aa) | (nn & bb) | ((bb & m).wrapping_sub(c & m).wrapping_add(aa & m)), v)
}

fn avg(a: u32, b: u32, _c: u32, v: u32) -> u32 {
    packed_add(((a & b).wrapping_add(((a ^ b) & C_FE) >> 1)).wrapping_add((a ^ b) & C_01), v)
}

fn chroma(t: u32, v: u32) -> u32 {
    let b = v & 0xFF;
    let g = (v >> 8) & 0xFF;
    let r = (v >> 16) & 0xFF;
    let (nr, ng, nb) = match t {
        0 => (r, g, b),
        1 => (r + g, g, b + g),
        2 => (r + b + g, g + b, b),
        3 => (r, g + r, b + r + g),
        4 => (r + b + r + g, g + b + r, b + r),
        5 => (r, g + b + r, b + r),
        6 => (r, g, b + g),
        7 => (r, g + b, b),
        8 => (r + g, g, b),
        9 => (r + b, g + r + b, b + g + r + b),
        10 => (r, g + r, b + r),
        11 => (r + b, g + b, b),
        12 => (r + b, g + r + b, b),
        13 => (r + b + g, g + r + b + g, b + g),
        14 => (r + b + g + r, g + r, b + g + r),
        _ => (r + (b << 1), g + (b << 1), b),
    };
    (v & 0xFF00_0000) | ((nr & 0xFF) << 16) | ((ng & 0xFF) << 8) | (nb & 0xFF)
}

#[allow(clippy::too_many_arguments)]
fn decode_line(
    bits: &mut [u32], prev_idx0: usize, cur_idx0: usize, width: usize, start_block: usize, block_limit: usize,
    ft: &[u8], ft_idx: usize, skip_block_bytes: i64, inb: &[u32], in_idx0: i64, initial_p: u32, odd_skip: i64, dir: i32,
) -> Option<()> {
    let mut prev_idx = prev_idx0;
    let mut cur_idx = cur_idx0;
    let mut in_idx = in_idx0;
    let (mut p, mut up);
    if start_block != 0 {
        prev_idx += start_block * W_BLOCK;
        cur_idx += start_block * W_BLOCK;
        p = bits[cur_idx - 1];
        up = bits[prev_idx - 1];
    } else {
        p = initial_p;
        up = initial_p;
    }
    in_idx += skip_block_bytes * start_block as i64;
    let step: i64 = if dir & 1 != 0 { 1 } else { -1 };
    for i in start_block..block_limit {
        let mut w = (width - i * W_BLOCK).min(W_BLOCK);
        let ww = w as i64;
        if step == -1 {
            in_idx += ww - 1;
        }
        if i & 1 != 0 {
            in_idx += odd_skip * ww;
        }
        let ty = *ft.get(ft_idx + i)? as u32;
        if ty >= 32 {
            return None;
        }
        let use_avg = ty & 1 != 0;
        let ct = ty >> 1;
        loop {
            let u = bits[prev_idx];
            let raw = *inb.get(usize::try_from(in_idx).ok()?)?;
            let v = chroma(ct, raw);
            p = if use_avg { avg(p, u, up, v) } else { med(p, u, up, v) };
            up = u;
            bits[cur_idx] = p;
            cur_idx += 1;
            prev_idx += 1;
            in_idx += step;
            w -= 1;
            if w == 0 {
                break;
            }
        }
        if step == 1 {
            in_idx += skip_block_bytes - ww;
        } else {
            in_idx += skip_block_bytes + 1;
        }
        if i & 1 != 0 {
            in_idx -= odd_skip * ww;
        }
    }
    Some(())
}

pub fn decode_v6(b: &[u8], data_offset: usize, width: usize, height: usize, colors: usize) -> Option<Vec<u8>> {
    if width == 0 || height == 0 || width > MAX_DIM || height > MAX_DIM || !(colors == 1 || colors == 3 || colors == 4) {
        return None;
    }
    let mut pos = data_offset;
    u32_at(b, pos)?;
    pos += 4;
    let x_blocks = (width - 1) / W_BLOCK + 1;
    let y_blocks = (height - 1) / H_BLOCK + 1;
    let main_count = width / W_BLOCK;
    let fraction = width - main_count * W_BLOCK;

    // row 0 is the all-"zero" line used as the line above the first row; image row y lives in row y + 1
    let zero_color: u32 = if colors == 3 { 0xFF00_0000 } else { 0 };
    let mut bits = vec![0u32; width * (height + 1)];
    for v in bits[..width].iter_mut() {
        *v = zero_color;
    }
    let mut pixel_buf = vec![0u32; width * H_BLOCK + 1];
    let mut filter_types = vec![0u8; x_blocks * y_blocks];

    let mut text = [0u8; 4096];
    let mut p = 0;
    for i in 0..32u8 {
        for j in 0..16u8 {
            for _ in 0..4 {
                text[p] = i;
                p += 1;
            }
            for _ in 0..4 {
                text[p] = j;
                p += 1;
            }
        }
    }
    let in_size = u32_at(b, pos)?;
    pos += 4;
    if in_size < 0 || in_size as usize > b.len() - pos {
        return None;
    }
    let in_size = in_size as usize;
    lzss(&mut filter_types, &b[pos..pos + in_size], &mut text, 0);
    pos += in_size;

    let mut y = 0usize;
    while y < height {
        let ylim = (y + H_BLOCK).min(height);
        let pixel_count = (ylim - y) * width;
        for c in 0..colors {
            let mut bit_length = u32_at(b, pos)?;
            pos += 4;
            let method = (bit_length >> 30) & 3;
            bit_length &= 0x3FFF_FFFF;
            let byte_length = (bit_length / 8 + if bit_length % 8 != 0 { 1 } else { 0 }) as usize;
            if byte_length > b.len() - pos {
                return None;
            }
            let mut pool = vec![0u8; byte_length + 16];
            pool[..byte_length].copy_from_slice(&b[pos..pos + byte_length]);
            pos += byte_length;
            if method != 0 || byte_length == 0 {
                return None;
            }
            golomb(&mut pixel_buf, (c * 8) as u32, pixel_count, &pool, c == 0 && colors != 1)?;
        }
        let ft = (y / H_BLOCK) * x_blocks;
        let skip_bytes = ((ylim - y) * W_BLOCK) as i64;
        for yy in y..ylim {
            let cur_line = (yy + 1) * width;
            let prev_line = yy * width;
            let dir = ((yy & 1) ^ 1) as i32;
            let odd_skip = (ylim - yy - 1) as i64 - (yy - y) as i64;
            if main_count != 0 {
                let start = (if width < W_BLOCK { width } else { W_BLOCK } * (yy - y)) as i64;
                decode_line(&mut bits, prev_line, cur_line, width, 0, main_count, &filter_types, ft, skip_bytes, &pixel_buf, start, zero_color, odd_skip, dir)?;
            }
            if main_count != x_blocks {
                let ww = fraction.min(W_BLOCK);
                let start = (ww * (yy - y)) as i64;
                decode_line(&mut bits, prev_line, cur_line, width, main_count, x_blocks, &filter_types, ft, skip_bytes, &pixel_buf, start, zero_color, odd_skip, dir)?;
            }
        }
        y += H_BLOCK;
    }

    let mut rgba = vec![0u8; width * height * 4];
    for i in 0..width * height {
        let v = bits[width + i];
        let o = i * 4;
        if colors == 1 {
            let g = (v & 0xFF) as u8;
            rgba[o] = g;
            rgba[o + 1] = g;
            rgba[o + 2] = g;
            rgba[o + 3] = 255;
        } else {
            rgba[o] = (v >> 16) as u8;
            rgba[o + 1] = (v >> 8) as u8;
            rgba[o + 2] = v as u8;
            rgba[o + 3] = if colors == 3 { 255 } else { (v >> 24) as u8 };
        }
    }
    Some(rgba)
}
