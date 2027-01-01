//! Port of the CPU part of core/game/GameScan.kt: file classification for the Game Assets tab and the folder signature.
//! Walking the folder (SAF / DocumentsContract queries) is I/O and stays in Kotlin.

pub const NONE: u8 = 0xFF;

const AUDIO: &[&str] = &["ogg", "mp3", "wav", "m4a", "aac", "flac", "opus", "wma", "mid", "midi", "oga"];
const IMAGE: &[&str] = &["png", "jpg", "jpeg", "gif", "bmp", "webp"];
const VIDEO: &[&str] = &["mp4", "webm", "mkv", "avi", "mov", "wmv", "mpg", "mpeg", "m4v", "ogv", "flv"];
const ENC_AUDIO: &[&str] = &["rpgmvo", "ogg_", "rpgmvm", "m4a_"];
const ENC_IMAGE: &[&str] = &["rpgmvp", "png_"];
const SPECIAL_AUD: &[&str] = &["pcm", "nwa", "mio", "ovk"];
const SPECIAL_IMG: &[&str] = &["crx", "pgd", "pna", "ycg", "hg2", "hg3", "tlg", "eri", "g00", "rct", "rc8"];

/// Lower-case extension after the last '/' (Kotlin: substringAfterLast('/').substringAfterLast('.', "").lowercase()).
fn ext(path: &str) -> String {
    let name = path.rsplit('/').next().unwrap_or(path);
    match name.rfind('.') {
        Some(i) => name[i + 1..].to_lowercase(),
        None => String::new(),
    }
}

/// Code of one file: NONE, or kind (0 audio, 1 image, 2 video) | 0x10 encrypted (RPGM) | 0x20 special format.
/// Same order of checks as GameScan.classify.
pub fn classify(path: &str) -> u8 {
    let e = ext(path);
    let e = e.as_str();
    if AUDIO.contains(&e) {
        0
    } else if SPECIAL_AUD.contains(&e) {
        0x20
    } else if SPECIAL_IMG.contains(&e) {
        0x21
    } else if ENC_AUDIO.contains(&e) {
        0x10
    } else if IMAGE.contains(&e) {
        1
    } else if ENC_IMAGE.contains(&e) {
        0x11
    } else if VIDEO.contains(&e) {
        2
    } else {
        NONE
    }
}

/// [names]: UTF-8 paths separated by one 0 byte (no trailing separator). One code byte per path, or None if the text is not valid UTF-8.
pub fn classify_all(names: &[u8]) -> Option<Vec<u8>> {
    if names.is_empty() {
        return Some(Vec::new());
    }
    let mut out = Vec::new();
    for p in names.split(|&b| b == 0) {
        out.push(classify(std::str::from_utf8(p).ok()?));
    }
    Some(out)
}

/// Same as GameScan.signature; [hashes] are String.hashCode() values computed by Kotlin.
pub fn signature(hashes: &[i32], sizes: &[i64], mtimes: &[i64]) -> Option<i64> {
    let n = hashes.len();
    if sizes.len() != n || mtimes.len() != n {
        return None;
    }
    let mut s = n as i64;
    for i in 0..n {
        let v = (hashes[i] as i64).wrapping_mul(31).wrapping_add(sizes[i].wrapping_mul(17)).wrapping_add(mtimes[i]);
        s = s.wrapping_add(v.wrapping_mul(-7046029254386353131i64));
    }
    Some(s)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn classify_matches_kotlin_rules() {
        assert_eq!(classify("a/b/Song.OGG"), 0);
        assert_eq!(classify("voice.nwa"), 0x20);
        assert_eq!(classify("bg.G00"), 0x21);
        assert_eq!(classify("img/x.rpgmvp"), 0x11);
        assert_eq!(classify("audio/x.ogg_"), 0x10);
        assert_eq!(classify("m.wmv"), 2);
        assert_eq!(classify("noext"), NONE);
        assert_eq!(classify("dir.ogg/file"), NONE); // extension is taken from the last path part only
        assert_eq!(classify("a.tar.png"), 1);
        assert_eq!(classify("日本語/画像.PNG"), 1);
    }

    #[test]
    fn classify_all_splits_on_zero() {
        let v = classify_all("a.png\0b.txt\0c.mp4".as_bytes()).unwrap();
        assert_eq!(v, vec![1, NONE, 2]);
        assert!(classify_all(&[0xFF, 0xFE]).is_none());
    }

    #[test]
    fn signature_wraps_and_checks_lengths() {
        assert_eq!(signature(&[], &[], &[]), Some(0));
        assert!(signature(&[1], &[1, 2], &[1]).is_none());
        assert!(signature(&[i32::MIN], &[i64::MAX], &[i64::MIN]).is_some());
    }
}
