package com.furuarc.core.media

/*
 * Media Asset Converter engine. Everything uses built-in Android APIs (BitmapFactory, MediaCodec, MediaMuxer, EGL),
 * with no extra libraries. As a consequence, output formats are limited by the encoders Android provides:
 *  - Image : PNG, JPG, WEBP
 *  - Audio : M4A (AAC), OGG (Opus, Android 10+), WAV (PCM 16-bit); MP3, FLAC, OGG (Vorbis) via pure-Java encoders (AudioWriters.kt)
 *  - Video : MP4 (H.264 or H.265), WebM (VP9, if the device has the encoder)
 *  - Text  : UTF-8 <-> Shift-JIS/GBK/Big5/EUC-KR/EUC-JP
 */

import android.net.Uri
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.CharBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction

/** [toUtf8]: true = [charset] -> UTF-8, false = UTF-8 -> [charset]. [newline]: 0 original, 1 LF, 2 CRLF. [lenient]: replace invalid characters. */
class TextOpts(val toUtf8: Boolean, val charset: String, val bom: Boolean, val newline: Int, val lenient: Boolean)

object TextConv {
    private fun strictDecode(b: ByteArray, cs: Charset): String? = try {
        cs.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(b)).toString()
    } catch (e: CharacterCodingException) { null }

    private fun isAscii(b: ByteArray): Boolean {
        for (x in b) if (x < 0) return false
        return true
    }

    private fun fixNewlines(t: String, mode: Int): String {
        if (mode == 0) return t
        val lf = t.replace("\r\n", "\n").replace('\r', '\n')
        return if (mode == 2) lf.replace("\n", "\r\n") else lf
    }

    /** Result of converting the contents of file [b]. */
    fun transform(b: ByteArray, o: TextOpts): ByteArray {
        val utf8 = Charsets.UTF_8
        val legacy = Charset.forName(o.charset)
        val hasBom = b.size >= 3 && b[0] == 0xEF.toByte() && b[1] == 0xBB.toByte() && b[2] == 0xBF.toByte()
        val body = if (hasBom) b.copyOfRange(3, b.size) else b
        val asUtf8 = strictDecode(body, utf8)
        val text: String
        if (o.toUtf8) {
            text = if (asUtf8 != null) {
                asUtf8 // already UTF-8 (or pure ASCII)
            } else if (o.lenient) {
                String(body, legacy)
            } else {
                strictDecode(body, legacy) ?: throw IOException("Bukan teks ${o.charset} yang valid (pilih penyandian lain atau aktifkan Ganti karakter rusak)")
            }
        } else {
            if (asUtf8 == null) {
                // not UTF-8: if it is already valid in the target encoding, leave it as is
                if (strictDecode(body, legacy) != null) return b
                if (!o.lenient) throw IOException("Bukan teks UTF-8 yang valid")
                text = String(body, utf8)
            } else {
                text = asUtf8
            }
        }
        val fixed = fixNewlines(text, o.newline)
        if (o.toUtf8) {
            val raw = fixed.toByteArray(utf8)
            if (!o.bom) return raw
            val out = ByteArray(raw.size + 3)
            out[0] = 0xEF.toByte(); out[1] = 0xBB.toByte(); out[2] = 0xBF.toByte()
            System.arraycopy(raw, 0, out, 3, raw.size)
            return out
        }
        val enc = legacy.newEncoder().onMalformedInput(CodingErrorAction.REPORT)
        if (o.lenient) {
            enc.onUnmappableCharacter(CodingErrorAction.REPLACE).replaceWith(byteArrayOf('?'.code.toByte()))
        } else {
            enc.onUnmappableCharacter(CodingErrorAction.REPORT)
        }
        return try {
            val bb = enc.encode(CharBuffer.wrap(fixed))
            val out = ByteArray(bb.remaining())
            bb.get(out)
            out
        } catch (e: CharacterCodingException) {
            throw IOException("Ada karakter yang tidak ada di ${o.charset} (aktifkan Ganti karakter rusak untuk menggantinya dengan ?)")
        }
    }

    fun convert(ctl: MediaCtl, src: Uri, o: TextOpts, sink: () -> OutputStream?): Int {
        val bytes = (ctl.ctx.contentResolver.openInputStream(src) ?: throw IOException("Tidak bisa membuka file")).use { it.readBytes() }
        if (bytes.size > 128 * 1024 * 1024) throw IOException("File terlalu besar untuk file teks")
        val out = transform(bytes, o)
        val os = sink() ?: return MEDIA_SKIP
        os.use { it.write(out) }
        ctl.progress(1f)
        return if (out.contentEquals(bytes)) MEDIA_SAME else MEDIA_OK
    }
}

// ============================================================ Audio ============================================================
