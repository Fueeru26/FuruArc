package com.furuarc.core.media

import com.furuarc.core.common.leI32 as i32
import com.furuarc.core.common.leU16 as u16
import com.furuarc.core.image.G00Image
import java.io.ByteArrayOutputStream
import java.io.IOException

/**
 * Rebuilds a Siglus .g00 from edited pictures, keeping the structure of the ORIGINAL file ([template]): the number of cuts, the
 * position of every cut in the sheet and the unused header fields stay as they were; only the pixels change. Pure Kotlin.
 *
 * Type 2 (several cuts): [cuts] maps a cut number (as written by the converter, `name_<number>.png`) to its picture, each at the
 * cut's own origin and at the size of the whole canvas. A cut without a picture keeps its original data. Every picture is
 * stored as 8-pixel row bands that cover its non-transparent pixels (like the original files), so text that is wider than the
 * original text is kept. Type 0 (one plain picture): [cuts] must hold picture 0.
 */
object SpecialG00 {
    private fun w16(o: ByteArrayOutputStream, v: Int) { o.write(v and 0xff); o.write((v shr 8) and 0xff) }
    private fun w32(o: ByteArrayOutputStream, v: Int) { w16(o, v); w16(o, v shr 16) }

    /** true if [b] is a G00 file this rebuilder can use as a template (type 0 or type 2). */
    fun usable(b: ByteArray): Boolean = b.size >= 9 && G00Image.isG00(b) && (b[0].toInt() and 0xff) != 1

    /** Numbers of the cuts of the template that hold data (type 0: [0]). */
    fun cutNumbers(template: ByteArray): List<Int> = G00Image.cutIndexes(template)

    fun rebuild(template: ByteArray, cuts: Map<Int, RgbaImage>, compress: Boolean = true): ByteArray {
        if (!usable(template)) throw IOException("File G00 asli tidak bisa dipakai sebagai acuan (hanya tipe 0 dan 2)")
        val type = template[0].toInt() and 0xff
        val w = u16(template, 1)
        val h = u16(template, 3)
        for ((k, img) in cuts) {
            if (img.width != w || img.height != h) throw IOException("Ukuran gambar ${img.width}x${img.height} tidak sama dengan G00 asli (${w}x$h), nomor $k")
        }
        return if (type == 0) rebuildV0(template, cuts[0] ?: throw IOException("Gambar untuk G00 tipe 0 tidak ada"), w, h, compress)
        else rebuildV2(template, cuts, w, h, compress)
    }

    private fun rebuildV0(t: ByteArray, img: RgbaImage, w: Int, h: Int, compress: Boolean): ByteArray {
        if (t.size < 13) throw IOException("G00 asli terpotong")
        val org = i32(t, 9)
        if (org != w * h * 3 && org != w * h * 4) throw IOException("Ukuran data G00 asli tidak dikenal")
        val o = ByteArrayOutputStream(w * h * 3 + 16)
        o.write(0); w16(o, w); w16(o, h)
        o.write(SpecialEnc.g00Pixels(img, compress, org))
        return o.toByteArray()
    }

    private class Chip(val x: Int, val y: Int, val flag: Int, val w: Int, val h: Int, val bgra: ByteArray)

    /** 8-pixel row bands over the non-transparent pixels of [img] (x aligned to 8, as in the original files). */
    private fun bands(img: RgbaImage): List<Chip> {
        val w = img.width
        val h = img.height
        val px = img.rgba
        val out = ArrayList<Chip>()
        var y = 0
        while (y < h) {
            val y1 = minOf(y + 8, h)
            var minX = Int.MAX_VALUE
            var maxX = -1
            for (yy in y until y1) {
                val row = yy * w * 4
                for (x in 0 until w) if (px[row + x * 4 + 3].toInt() != 0) { if (x < minX) minX = x; if (x > maxX) maxX = x }
            }
            if (maxX >= 0) {
                val x0 = minX / 8 * 8
                val x1 = minOf(w, (maxX + 8) / 8 * 8)
                val cw = x1 - x0
                val ch = y1 - y
                val d = ByteArray(cw * ch * 4)
                var opaque = true
                var q = 0
                for (yy in y until y1) for (x in x0 until x1) {
                    val s = (yy * w + x) * 4
                    d[q] = px[s + 2]; d[q + 1] = px[s + 1]; d[q + 2] = px[s]; d[q + 3] = px[s + 3]
                    if (px[s + 3].toInt() != -1) opaque = false
                    q += 4
                }
                out.add(Chip(x0, y, if (opaque) 0 else 1, cw, ch, d))
            }
            y = y1
        }
        return out
    }

    private fun rebuildV2(t: ByteArray, cuts: Map<Int, RgbaImage>, w: Int, h: Int, compress: Boolean): ByteArray {
        val n = i32(t, 5)
        val hdrEnd = 9 + n * 24
        val unp = G00Image.lzUnpack(t, hdrEnd, 2, 1, false, 1)
        if (unp.size < 4 + n * 8 || i32(unp, 0) != n) throw IOException("G00 asli tidak konsisten")
        val blocks = arrayOfNulls<ByteArray>(n)
        for (i in 0 until n) {
            val off = i32(unp, 4 + i * 8)
            val len = i32(unp, 8 + i * 8)
            if (len == 0) continue
            if (off < 0 || len < 116 || off.toLong() + len > unp.size) throw IOException("Cut G00 asli di luar data")
            val img = cuts[i]
            if (img == null) { blocks[i] = unp.copyOfRange(off, off + len); continue }
            val chips = bands(img).ifEmpty { listOf(Chip(0, 0, 1, 1, 1, ByteArray(4))) }
            // header rectangle: the chips' union when the original rectangle was the original chips' union, else grown to hold the new chips
            val oldChips = u16(unp, off + 2)
            var ox0 = Int.MAX_VALUE; var oy0 = Int.MAX_VALUE; var ox1 = 0; var oy1 = 0
            var p = off + 4 + 0x70
            for (c in 0 until oldChips) {
                if (p + 92 > off + len) throw IOException("Header chip G00 asli terpotong")
                val cx = u16(unp, p); val cy = u16(unp, p + 2); val cw = u16(unp, p + 6); val ch = u16(unp, p + 8)
                ox0 = minOf(ox0, cx); oy0 = minOf(oy0, cy); ox1 = maxOf(ox1, cx + cw); oy1 = maxOf(oy1, cy + ch)
                p += 92 + cw * ch * 4
            }
            val hx0 = i32(unp, off + 4); val hy0 = i32(unp, off + 8); val hx1 = i32(unp, off + 12); val hy1 = i32(unp, off + 16)
            val nx0 = chips.minOf { it.x }; val ny0 = chips.minOf { it.y }; val nx1 = chips.maxOf { it.x + it.w }; val ny1 = chips.maxOf { it.y + it.h }
            val same = hx0 == ox0 && hy0 == oy0 && hx1 == ox1 && hy1 == oy1
            val r = if (same) intArrayOf(nx0, ny0, nx1, ny1) else intArrayOf(minOf(hx0, nx0), minOf(hy0, ny0), maxOf(hx1, nx1), maxOf(hy1, ny1))
            val o = ByteArrayOutputStream(chips.sumOf { it.bgra.size + 92 } + 0x80)
            w16(o, 1); w16(o, chips.size)
            val head = unp.copyOfRange(off + 4, off + 4 + 0x70)
            for (k in 0 until 4) { head[k * 4] = r[k].toByte(); head[k * 4 + 1] = (r[k] shr 8).toByte(); head[k * 4 + 2] = (r[k] shr 16).toByte(); head[k * 4 + 3] = (r[k] shr 24).toByte() }
            o.write(head)
            for (c in chips) {
                w16(o, c.x); w16(o, c.y); w16(o, c.flag); w16(o, c.w); w16(o, c.h)
                o.write(ByteArray(92 - 10))
                o.write(c.bgra)
            }
            blocks[i] = o.toByteArray()
        }
        val base = 4 + n * 8
        val total = base + blocks.sumOf { it?.size ?: 0 }
        val body = ByteArrayOutputStream(total)
        w32(body, n)
        var pos = base
        for (i in 0 until n) {
            val b = blocks[i]
            if (b == null) { w32(body, total); w32(body, 0) } else { w32(body, pos); w32(body, b.size); pos += b.size }
        }
        for (b in blocks) if (b != null) body.write(b)
        val o = ByteArrayOutputStream(total / 2 + hdrEnd)
        o.write(t, 0, hdrEnd)
        o.write(SpecialEnc.g00Bytes(body.toByteArray(), compress))
        return o.toByteArray()
    }
}
