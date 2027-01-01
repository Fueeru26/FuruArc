use crate::core::image::g00 as lz;
use crate::core::kirikiri::cxdec::CxDec;

fn ecb() -> Vec<i32> {
    (0..1024i32).map(|i| i.wrapping_mul(0x9E37_79B1u32 as i32) ^ 0x5A5A_1234).collect()
}

#[test]
fn cxdec_is_its_own_inverse_in_any_chunks() {
    let c = CxDec::new(ecb()).unwrap();
    let src: Vec<u8> = (0..20000u32).map(|i| (i * 31 + i / 7) as u8).collect();
    for hash in [0u64, 1, 0x7f, 0x12345678, 0xFFFF_FFFF, 0xDEAD_BEEF] {
        let mut a = src.clone();
        c.decode(hash, 0, &mut a); // whole
        assert_ne!(a, src);
        let mut b = src.clone();
        let mut p = 0;
        for n in [100usize, 700, 1, 5000, 1 << 16] {
            let e = (p + n).min(b.len());
            c.decode(hash, p as i64, &mut b[p..e]);
            p = e;
        }
        c.decode(hash, p as i64, &mut b[p..]);
        assert_eq!(a, b, "chunked == whole (hash {hash:x})");
        c.decode(hash, 0, &mut a);
        assert_eq!(a, src, "decoding twice gives the input back");
    }
}

#[test]
fn cxdec_rejects_a_short_block() {
    assert!(CxDec::new(vec![0; 10]).is_none());
}

fn container(body: &[u8], org: usize) -> Vec<u8> {
    let mut v = Vec::new();
    v.extend_from_slice(&((body.len() + 8) as i32).to_le_bytes());
    v.extend_from_slice(&(org as i32).to_le_bytes());
    v.extend_from_slice(body);
    v
}

#[test]
fn lz_bytes_round_trip() {
    let data: Vec<u8> = (0..50000u32).map(|i| if i % 11 == 0 { (i * 7) as u8 } else { (i / 5 % 9) as u8 }).collect();
    let sym: Vec<u32> = data.iter().map(|&b| b as u32).collect();
    let body = lz::pack(&sym, 1, 2, 3);
    assert!(body.len() < data.len());
    let out = lz::unpack(&container(&body, data.len()), 0, 2, 1, false, 1, data.len() as i64).unwrap();
    assert_eq!(out, data);
}

#[test]
fn lz_pixels_round_trip() {
    // symbols are B<<16|G<<8|R; the file stores B, G, R and the reader pads each pixel to 4 bytes with 0xFF
    let sym: Vec<u32> = (0..30000u32).map(|i| ((i / 13 % 40) * 0x010203 + (i % 3)) & 0xFF_FFFF).collect();
    let body = lz::pack(&sym, 3, 1, 1);
    let out = lz::unpack(&container(&body, sym.len() * 4), 0, 1, 3, true, 4, (sym.len() * 4) as i64).unwrap();
    for (i, &s) in sym.iter().enumerate() {
        assert_eq!(&out[i * 4..i * 4 + 4], &[(s >> 16) as u8, (s >> 8) as u8, s as u8, 0xff]);
    }
}

#[test]
fn siglus_lzss_round_trip_and_xor() {
    use crate::core::script::siglus::codec as siglus;
    let data: Vec<u8> = (0..70000u32).map(|i| if i % 13 == 0 { (i * 5) as u8 } else { (i / 6 % 17) as u8 }).collect();
    let p = siglus::lzss_pack(&data);
    assert!(p.len() < data.len());
    assert_eq!(u32::from_le_bytes([p[0], p[1], p[2], p[3]]) as usize, p.len());
    assert_eq!(siglus::lzss_unpack(&p).unwrap(), data);
    assert!(siglus::lzss_unpack(&[1, 2, 3]).is_none());
    assert_eq!(siglus::lzss_unpack(&[8, 0, 0, 0, 0, 0, 0, 0]).unwrap(), Vec::<u8>::new());
    let key = [1u8, 2, 3, 250, 17];
    let mut d = data.clone();
    siglus::xor_cycle(&mut d, &key, 3);
    assert_ne!(d, data);
    siglus::xor_cycle(&mut d, &key, 3);
    assert_eq!(d, data);
    // key position: byte 0 of the data is XOR-ed with key[start % len]
    let mut z = vec![0u8; 7];
    siglus::xor_cycle(&mut z, &key, 13);
    assert_eq!(z, vec![key[3], key[4], key[0], key[1], key[2], key[3], key[4]]);
}

#[test]
fn lz_unpack_refuses_bad_data() {
    assert!(lz::unpack(&[0u8; 4], 0, 1, 1, false, 1, -1).is_none());
    // a match before the start of the output
    let bad = container(&[0x00, 0x10, 0x00], 4);
    assert!(lz::unpack(&bad, 0, 2, 1, false, 1, -1).is_none());
    // wrong expected size
    let ok = container(&[0x01, 0x41], 1);
    assert!(lz::unpack(&ok, 0, 2, 1, false, 1, 2).is_none());
    assert_eq!(lz::unpack(&ok, 0, 2, 1, false, 1, 1).unwrap(), vec![0x41]);
}
