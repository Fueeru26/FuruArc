package com.furuarc.core.media

import com.furuarc.core.nativecore.NativeImage
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.zip.Deflater

/**
 * More basic image -> special image writers (pure Kotlin, no Android classes), each read back by the matching decoder of this app:
 * Kirikiri TLG5, Yu-Ris YCG, Softpal PGD ('GE', method 1), Circus CRX (CRXG, zlib) and Majiro RC8 (256-level gray, or an alpha mask).
 * [compress] = smaller output (slower) where the format allows it; TLG5 and RC8 are always stored raw.
 */
object SpecialEncImg {
    private fun w16(o: ByteArrayOutputStream, v: Int) { o.write(v and 0xff); o.write((v shr 8) and 0xff) }
    private fun w32(o: ByteArrayOutputStream, v: Int) { w16(o, v); w16(o, v shr 16) }

    private fun checkDim(w: Int, h: Int, max: Int) {
        if (w <= 0 || h <= 0) throw IOException("Dimensi gambar tidak valid")
        if (w > max || h > max) throw IOException("Gambar terlalu besar untuk format ini (${w}x$h, maksimum $max)")
    }

    private fun hasAlpha(img: RgbaImage): Boolean {
        val px = img.rgba
        for (i in 0 until img.width * img.height) if (px[i * 4 + 3] != 0xFF.toByte()) return true
        return false
    }

    private fun zlib(data: ByteArray, compress: Boolean): ByteArray {
        val d = Deflater(if (compress) 9 else 1)
        try {
            d.setInput(data)
            d.finish()
            val o = ByteArrayOutputStream(data.size / 2 + 64)
            val buf = ByteArray(64 * 1024)
            while (!d.finished()) o.write(buf, 0, d.deflate(buf))
            return o.toByteArray()
        } finally {
            d.end()
        }
    }

    // ------------------------------------------------------------------ TLG5

    /** TLG5.0 with raw blocks (mark 1): 3 channels, or 4 when the image has transparency. Block height 4. */
    fun tlg5(img: RgbaImage): ByteArray {
        val w = img.width
        val h = img.height
        checkDim(w, h, 65535)
        val colors = if (hasAlpha(img)) 4 else 3
        val px = img.rgba
        NativeImage.tlg5(px, w, h, colors)?.let { return it }
        val blockH = 4
        val blockCount = (h - 1) / blockH + 1
        val body = ByteArrayOutputStream(w * h * colors + 64)
        val sizes = IntArray(blockCount)
        // value of channel c (0 B, 1 G, 2 R, 3 A) of pixel (x, y)
        fun v(x: Int, y: Int, c: Int): Int = px[(y * w + x) * 4 + (if (c == 3) 3 else 2 - c)].toInt() and 0xFF
        for (b in 0 until blockCount) {
            val y0 = b * blockH
            val y1 = minOf(y0 + blockH, h)
            val chans = Array(colors) { ByteArray(w * (y1 - y0)) }
            var bp = 0
            for (y in y0 until y1) {
                // diff = pixel minus the pixel above (the first row is stored as it is); the row is then stored as left-to-left differences
                var pb = 0; var pg = 0; var pr = 0; var pa = 0
                for (x in 0 until w) {
                    val db = (v(x, y, 0) - (if (y > 0) v(x, y - 1, 0) else 0)) and 0xFF
                    val dg = (v(x, y, 1) - (if (y > 0) v(x, y - 1, 1) else 0)) and 0xFF
                    val dr = (v(x, y, 2) - (if (y > 0) v(x, y - 1, 2) else 0)) and 0xFF
                    val eb = (db - pb) and 0xFF; pb = db
                    val eg = (dg - pg) and 0xFF; pg = dg
                    val er = (dr - pr) and 0xFF; pr = dr
                    chans[0][bp + x] = ((eb - eg) and 0xFF).toByte()
                    chans[1][bp + x] = eg.toByte()
                    chans[2][bp + x] = ((er - eg) and 0xFF).toByte()
                    if (colors == 4) {
                        val da = (v(x, y, 3) - (if (y > 0) v(x, y - 1, 3) else 0)) and 0xFF
                        chans[3][bp + x] = ((da - pa) and 0xFF).toByte()
                        pa = da
                    }
                }
                bp += w
            }
            val before = body.size()
            for (c in 0 until colors) {
                body.write(1)
                w32(body, chans[c].size)
                body.write(chans[c])
            }
            sizes[b] = body.size() - before
        }
        val o = ByteArrayOutputStream(body.size() + 64)
        o.write("TLG5.0".toByteArray(Charsets.US_ASCII)); o.write(0)
        o.write("raw".toByteArray(Charsets.US_ASCII)); o.write(0x1A)
        o.write(colors)
        w32(o, w); w32(o, h)
        w32(o, blockH)
        for (s in sizes) w32(o, s)
        body.writeTo(o)
        return o.toByteArray()
    }

    // ------------------------------------------------------------------ YCG

    /** Yu-Ris YCG method 1: BGRA pixels in one zlib block (the second block is empty). */
    fun ycg(img: RgbaImage, compress: Boolean): ByteArray {
        val w = img.width
        val h = img.height
        checkDim(w, h, 16384)
        val n = w * h
        val raw = ByteArray(n * 4)
        val px = img.rgba
        for (i in 0 until n) {
            raw[i * 4] = px[i * 4 + 2]; raw[i * 4 + 1] = px[i * 4 + 1]; raw[i * 4 + 2] = px[i * 4]; raw[i * 4 + 3] = px[i * 4 + 3]
        }
        val z = zlib(raw, compress)
        val o = ByteArrayOutputStream(z.size + 0x40)
        o.write('Y'.code); o.write('C'.code); o.write('G'.code); o.write(0)
        w32(o, w); w32(o, h); w32(o, 32)
        w32(o, 1)                                    // method 1
        for (i in 0 until 3) w32(o, 0)               // 0x14..0x1F
        w32(o, raw.size); w32(o, z.size)             // block 1
        w32(o, 0); w32(o, 0)                         // 0x28..0x2F
        w32(o, 0); w32(o, 0)                         // block 2 (empty); the header is 0x38 bytes
        o.write(z)
        return o.toByteArray()
    }

    // ------------------------------------------------------------------ PGD

    /** Softpal PGD 'GE', method 1: planes A, R, G, B behind an LZ stream (stored without matches when [compress] is false). */
    fun pgd(img: RgbaImage, compress: Boolean): ByteArray {
        val w = img.width
        val h = img.height
        checkDim(w, h, 16384)
        val n = w * h
        val px = img.rgba
        val planes = ByteArray(n * 4)
        for (i in 0 until n) {
            planes[i] = px[i * 4 + 3]
            planes[n + i] = px[i * 4]
            planes[2 * n + i] = px[i * 4 + 1]
            planes[3 * n + i] = px[i * 4 + 2]
        }
        val packed: ByteArray = if (compress) SpecialLz.pgd(planes) else literalPgd(planes)
        val o = ByteArrayOutputStream(packed.size + 0x30)
        o.write('G'.code); o.write('E'.code); o.write(0x20); o.write(0)
        w32(o, 0); w32(o, 0)                         // x, y
        w32(o, w); w32(o, h)                         // 0x0C, 0x10
        w32(o, 0); w32(o, 0)                         // 0x14, 0x18
        w16(o, 1); w16(o, 0)                         // 0x1C method 1
        w32(o, planes.size); w32(o, packed.size)     // unpacked size, packed size
        o.write(packed)
        return o.toByteArray()
    }

    /** The PGD stream with literal runs only (a flag byte of 0 = eight literal runs of up to 255 bytes). */
    private fun literalPgd(data: ByteArray): ByteArray {
        val o = ByteArrayOutputStream(data.size + data.size / 255 + 16)
        var p = 0
        var ops = 0
        val grp = ByteArrayOutputStream(2100)
        while (p < data.size) {
            val k = minOf(255, data.size - p)
            grp.write(k); grp.write(data, p, k)
            p += k
            ops++
            if (ops == 8) { o.write(0); grp.writeTo(o); grp.reset(); ops = 0 }
        }
        if (ops > 0) { o.write(0); grp.writeTo(o) }
        return o.toByteArray()
    }

    // ------------------------------------------------------------------ CRX

    /** Circus CRXG, compression 2 (zlib): 24-bit rows, or 32-bit (mode 0: A, B, G, R with inverted alpha) when the image has transparency. Every row uses the left-difference filter. */
    fun crx(img: RgbaImage, compress: Boolean): ByteArray {
        val w = img.width
        val h = img.height
        checkDim(w, h, 0x7FFF)
        val alpha = hasAlpha(img)
        val ps = if (alpha) 4 else 3
        val px = img.rgba
        val rows = ByteArrayOutputStream(w * h * ps + h + 64)
        val row = ByteArray(w * ps)
        for (y in 0 until h) {
            for (x in 0 until w) {
                val p = (y * w + x) * 4
                if (alpha) {
                    row[x * 4] = (px[p + 3].toInt() xor 0xFF).toByte()
                    row[x * 4 + 1] = px[p + 2]; row[x * 4 + 2] = px[p + 1]; row[x * 4 + 3] = px[p]
                } else {
                    row[x * 3] = px[p + 2]; row[x * 3 + 1] = px[p + 1]; row[x * 3 + 2] = px[p]
                }
            }
            rows.write(0)                              // filter 0: first pixel as it is, then differences from the pixel to the left
            rows.write(row, 0, ps)
            for (i in ps until row.size) rows.write((row[i] - row[i - ps]) and 0xFF)
        }
        val z = zlib(rows.toByteArray(), compress)
        val o = ByteArrayOutputStream(z.size + 0x20)
        o.write("CRXG".toByteArray(Charsets.US_ASCII))
        w16(o, 0); w16(o, 0)                           // x, y
        w16(o, w); w16(o, h)
        w16(o, 2)                                      // compression: zlib + row filters
        w16(o, 0)                                      // flags
        w16(o, if (alpha) 1 else 0)                    // colors: 0 = 24-bit, 1 = 32-bit
        w16(o, 0)                                      // mode 0
        o.write(z)
        return o.toByteArray()
    }

    // ------------------------------------------------------------------ RC8

    private fun rc8(w: Int, h: Int, data: ByteArray): ByteArray {
        val n = w * h
        val o = ByteArrayOutputStream(n + 0x340)
        o.write(0x98); o.write(0x5A); o.write(0x92); o.write(0x9A)
        o.write('8'.code); o.write('_'.code); o.write('0'.code); o.write('0'.code)
        w32(o, w); w32(o, h); w32(o, n)
        for (i in 0 until 256) { o.write(i); o.write(i); o.write(i) }
        var i = 0
        var run = 1 // the first run is always one byte
        while (i < n) {
            val k = minOf(run, n - i)
            o.write(data, i, k)
            i += k
            if (i >= n) break
            run = minOf(n - i, 0x7F + 0xFFFF + 1)
            val c = run - 1
            if (c < 0x7F) o.write(c) else { o.write(0x7F); w16(o, c - 0x7F) }
        }
        return o.toByteArray()
    }

    /** Majiro RC8 as a 256-level gray image (luminance). */
    fun rc8Gray(img: RgbaImage): ByteArray {
        checkDim(img.width, img.height, 16384)
        val n = img.width * img.height
        val px = img.rgba
        val d = ByteArray(n)
        for (i in 0 until n) {
            val r = px[i * 4].toInt() and 0xFF
            val g = px[i * 4 + 1].toInt() and 0xFF
            val b = px[i * 4 + 2].toInt() and 0xFF
            d[i] = ((r * 299 + g * 587 + b * 114) / 1000).toByte()
        }
        return rc8(img.width, img.height, d)
    }

    /** Majiro alpha mask ("name_.rc8", paired with the RCT of the same name): alpha = 255 - gray value. */
    fun rc8Mask(img: RgbaImage): ByteArray {
        checkDim(img.width, img.height, 16384)
        val n = img.width * img.height
        val px = img.rgba
        val d = ByteArray(n)
        for (i in 0 until n) d[i] = (255 - (px[i * 4 + 3].toInt() and 0xFF)).toByte()
        return rc8(img.width, img.height, d)
    }
}
