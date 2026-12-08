package com.furuarc.core.media

/*
 * Media Asset Converter engine. Everything uses built-in Android APIs (BitmapFactory, MediaCodec, MediaMuxer, EGL),
 * with no extra libraries. As a consequence, output formats are limited by the encoders Android provides:
 *  - Image : PNG, JPG, WEBP
 *  - Audio : M4A (AAC), OGG (Opus, Android 10+), WAV (PCM 16-bit); MP3, FLAC, OGG (Vorbis) via pure-Java encoders (AudioWriters.kt)
 *  - Video : MP4 (H.264 or H.265), WebM (VP9, if the device has the encoder)
 *  - Text  : UTF-8 <-> Shift-JIS/GBK/Big5/EUC-KR/EUC-JP
 */

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import com.furuarc.core.common.Options
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.OutputStream

/**
 * [format]: 0 PNG, 1 JPG, 2 WEBP, 3 WEBP lossless. [quality] 1..100 (upper bound when compression is on).
 * [resize]: 0 original, 1 percent ([pct]), 2 box size [boxW] x [boxH] px (0 = unbounded); [keepRatio] = fit inside the box keeping the source ratio.
 * Images are never enlarged. [rotate]: 0/90/180/270. [bgWhite]: JPG background for transparent images.
 * [targetBytes] > 0: find the highest quality whose result is still <= the target (lossy JPG/WEBP only).
 */
class ImageOpts(
    val format: Int, val quality: Int, val resize: Int, val pct: Int, val boxW: Int, val boxH: Int,
    val keepRatio: Boolean, val rotate: Int, val bgWhite: Boolean, val targetBytes: Long,
    /** > 1: round the output width/height to a multiple of this (for tilesets/spritesheets). */
    val multiple: Int = 0,
    /** dithering when PNG colors are reduced. */
    val dither: Boolean = false,
)

object ImageConv {
    val EXTS = setOf("png", "jpg", "jpeg", "webp", "bmp", "gif", "heic", "heif")

    fun outExt(format: Int): String = when (format) { 1 -> "jpg"; 2, 3 -> "webp"; else -> "png" }

    /** Image width x height without decoding its pixels; null if it is not a recognized image. */
    fun bounds(ctx: Context, src: Uri): Pair<Int, Int>? = try {
        val b = BitmapFactory.Options()
        b.inJustDecodeBounds = true
        ctx.contentResolver.openInputStream(src)?.use { BitmapFactory.decodeStream(it, null, b) }
        if (b.outWidth > 0 && b.outHeight > 0) Pair(b.outWidth, b.outHeight) else null
    } catch (e: Exception) { null }

    /** Reduce the number of colors per channel (quality 1..99 -> 2..255 levels) so the PNG compresses better. */
    private fun posterize(src: Bitmap, quality: Int): Bitmap {
        val levels = (2 + (quality - 1) * 254 / 99).coerceIn(2, 255)
        val lut = IntArray(256) { v -> Math.round(Math.round(v * (levels - 1) / 255f) * 255f / (levels - 1)) }
        val w = src.width
        val h = src.height
        val px = IntArray(w * h)
        src.getPixels(px, 0, w, 0, 0, w, h)
        for (i in px.indices) {
            val c = px[i]
            px[i] = (c and 0xFF000000.toInt()) or (lut[(c shr 16) and 255] shl 16) or (lut[(c shr 8) and 255] shl 8) or lut[c and 255]
        }
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(px, 0, w, 0, 0, w, h)
        return out
    }

    fun convert(ctl: MediaCtl, src: Uri, o: ImageOpts, sink: () -> OutputStream?): Int {
        val resolver = ctl.ctx.contentResolver
        val bounds = BitmapFactory.Options()
        bounds.inJustDecodeBounds = true
        (resolver.openInputStream(src) ?: throw IOException("Tidak bisa membuka file")).use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException("Format gambar tidak didukung")

        val w0 = bounds.outWidth
        val h0 = bounds.outHeight
        var tw = w0
        var th = h0
        if (o.resize == 1) {
            val sc = o.pct.coerceIn(1, 100) / 100f
            tw = Math.round(w0 * sc)
            th = Math.round(h0 * sc)
        } else if (o.resize == 2) {
            if (o.keepRatio) {
                var sc = 1f
                if (o.boxW > 0) sc = minOf(sc, o.boxW.toFloat() / w0)
                if (o.boxH > 0) sc = minOf(sc, o.boxH.toFloat() / h0)
                tw = Math.round(w0 * sc)
                th = Math.round(h0 * sc)
            } else {
                if (o.boxW > 0) tw = minOf(o.boxW, w0)
                if (o.boxH > 0) th = minOf(o.boxH, h0)
            }
        }
        if (o.multiple > 1 && o.resize != 0) {
            fun snap(v: Int, srcSize: Int): Int {
                var x = Math.round(v.toFloat() / o.multiple) * o.multiple
                if (x < o.multiple) x = o.multiple
                if (x > srcSize) x = (srcSize / o.multiple) * o.multiple
                return x
            }
            tw = snap(tw, w0)
            th = snap(th, h0)
        }
        tw = maxOf(1, tw)
        th = maxOf(1, th)
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= tw && bounds.outHeight / (sample * 2) >= th) sample *= 2

        var exifDeg = 0
        try {
            resolver.openInputStream(src)?.use { ins ->
                val ori = ExifInterface(ins).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
                exifDeg = when (ori) { ExifInterface.ORIENTATION_ROTATE_90 -> 90; ExifInterface.ORIENTATION_ROTATE_180 -> 180; ExifInterface.ORIENTATION_ROTATE_270 -> 270; else -> 0 }
            }
        } catch (e: Exception) { }

        ctl.check()
        var bmp: Bitmap? = null
        try {
            val dec = BitmapFactory.Options()
            dec.inSampleSize = sample
            dec.inPreferredConfig = Bitmap.Config.ARGB_8888
            val decoded: Bitmap = (resolver.openInputStream(src) ?: throw IOException("Tidak bisa membuka file")).use { BitmapFactory.decodeStream(it, null, dec) }
                ?: throw IOException("Gambar tidak bisa dibaca")
            bmp = decoded

            val m = Matrix()
            val cur: Bitmap = decoded
            if (cur.width != tw || cur.height != th) m.postScale(tw.toFloat() / cur.width, th.toFloat() / cur.height)
            val rot = (exifDeg + o.rotate) % 360
            if (rot != 0) m.postRotate(rot.toFloat())
            if (!m.isIdentity) {
                val nb = Bitmap.createBitmap(cur, 0, 0, cur.width, cur.height, m, true)
                if (nb !== cur) cur.recycle()
                bmp = nb
            }
            var work: Bitmap = bmp ?: throw IOException("Gambar tidak bisa dibaca")
            if (o.format == 1 && work.hasAlpha()) {
                val flat = Bitmap.createBitmap(work.width, work.height, Bitmap.Config.ARGB_8888)
                val cv = Canvas(flat)
                cv.drawColor(if (o.bgWhite) Color.WHITE else Color.BLACK)
                cv.drawBitmap(work, 0f, 0f, null)
                work.recycle()
                work = flat
                bmp = flat
            }
            val fmt: Bitmap.CompressFormat = when (o.format) {
                1 -> Bitmap.CompressFormat.JPEG
                2 -> if (Build.VERSION.SDK_INT >= 30) Bitmap.CompressFormat.WEBP_LOSSY else Bitmap.CompressFormat.WEBP
                3 -> if (Build.VERSION.SDK_INT >= 30) Bitmap.CompressFormat.WEBP_LOSSLESS else Bitmap.CompressFormat.WEBP
                else -> Bitmap.CompressFormat.PNG
            }
            val q = if (o.format == 3) 100 else o.quality.coerceIn(1, 100)
            val lossy = o.format in 0..2 // PNG "compressed" by reducing the color count (posterization), JPG/WEBP via quality
            var pal: PngPal? = null
            var palTried = false
            fun encode(quality: Int): ByteArray {
                if (o.format == 0 && quality < 100) {
                    if (!palTried) {
                        palTried = true
                        pal = PngPal.create(work)
                    }
                    val pp = pal
                    // paletted PNG: color count = quality% of 256 (huge photos fall back to posterization)
                    if (pp != null) return pp.encode((256 * quality / 100).coerceIn(2, 256), o.dither)
                }
                val pb: Bitmap = if (o.format == 0 && quality < 100) posterize(work, quality) else work
                try {
                    val bos = ByteArrayOutputStream()
                    if (!pb.compress(fmt, if (o.format == 0) 100 else quality, bos)) throw IOException("Gagal menyandikan gambar")
                    return bos.toByteArray()
                } finally {
                    if (pb !== work) pb.recycle()
                }
            }
            val data: ByteArray
            if (o.targetBytes > 0L && lossy) {
                // find the highest quality (<= the limit) whose size is still under the target; quality 1 if it is still too large
                var lo = 1
                var hi = q
                var best: ByteArray? = null
                // try the highest quality first: if it already fits, no search is needed
                val top = encode(hi)
                if (top.size <= o.targetBytes) {
                    best = top
                    lo = hi + 1
                } else {
                    hi -= 1
                }
                var tries = 0
                while (lo <= hi && tries < 6) {
                    ctl.check()
                    tries++
                    val mid = (lo + hi) / 2
                    val b = encode(mid)
                    if (b.size <= o.targetBytes) {
                        best = b
                        lo = mid + 1
                        if (b.size >= o.targetBytes * 9 / 10) break // close enough (>= 90% of target)
                    } else {
                        hi = mid - 1
                    }
                }
                data = best ?: encode(1)
            } else {
                data = encode(q)
            }
            ctl.check()
            val os = sink() ?: return MEDIA_SKIP
            os.use { it.write(data) }
            ctl.progress(1f)
            return MEDIA_OK
        } catch (e: OutOfMemoryError) {
            throw IOException("Memori tidak cukup untuk gambar ini (coba kecilkan ukurannya)")
        } finally {
            try { bmp?.recycle() } catch (e: Exception) { }
        }
    }
}

// ============================================================ Text ============================================================
