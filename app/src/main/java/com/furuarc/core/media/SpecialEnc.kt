package com.furuarc.core.media

import java.io.ByteArrayOutputStream
import java.io.IOException

/**
 * Basic assets -> special engine assets (the reverse of the Special Asset Converter). Pure Kotlin, no Android classes.
 * Every writer produces a file that the matching decoder in this app reads back (round-trip tested); the data is stored
 * without compression where the format allows it, so output files are larger than the originals but valid.
 *
 * Supported: Siglus .g00 (type 0, or type 2 when the image has transparency; optionally LZ-compressed) and .nwa (raw PCM),
 * OVK (from Ogg files, Siglus/BGI/Kirikiri), Majiro .rct (no alpha: Majiro keeps alpha in a separate .rc8 file).
 * [SpecialEncImg] adds TLG, YCG, PGD, CRX and RC8.
 */
object SpecialEnc {
    /** What a target needs as input: [IMAGE] = png/jpg/webp/bmp, [AUDIO] = wav/ogg/mp3/..., [OGG] = .ogg files (or a .zip of them). */
    const val IMAGE = 0
    const val AUDIO = 1
    const val OGG = 2

    /** One special format that can be written: [ext] output extension, [input] = IMAGE/AUDIO/OGG. */
    class Target(val ext: String, val input: Int, val id: String = ext, val suffix: String = "") {
        /** true = the writer has a compression choice (see [SpecialRev.Opts]). */
        val canCompress: Boolean get() = ext in setOf("g00", "pgd", "ycg", "crx")
    }

    /** Targets per engine id (same ids as [SpecialConv.ENGINES]); engines without an entry cannot be written yet. */
    val TARGETS: Map<String, List<Target>> = mapOf(
        "siglus" to listOf(Target("g00", IMAGE), Target("nwa", AUDIO)),
        "majiro" to listOf(Target("rct", IMAGE), Target("rc8", IMAGE, "rc8"), Target("rc8", IMAGE, "rc8a", "_")),
        "bgi" to listOf(Target("ovk", OGG)),
        "kirikiri" to listOf(Target("tlg", IMAGE), Target("ovk", OGG)),
        "circus" to listOf(Target("crx", IMAGE), Target("pgd", IMAGE)),
        "artemis" to listOf(Target("pgd", IMAGE)),
        "yuris" to listOf(Target("ycg", IMAGE), Target("pgd", IMAGE)),
    )

    fun canWrite(engineId: String) = TARGETS[engineId]?.isNotEmpty() == true

    private fun w16(o: ByteArrayOutputStream, v: Int) { o.write(v and 0xff); o.write((v shr 8) and 0xff) }
    private fun w32(o: ByteArrayOutputStream, v: Int) { w16(o, v); w16(o, v shr 16) }

    private fun checkDim(w: Int, h: Int, max: Int) {
        if (w <= 0 || h <= 0) throw IOException("Dimensi gambar tidak valid")
        if (w > max || h > max) throw IOException("Gambar terlalu besar untuk format ini (${w}x$h, maksimum $max)")
    }

    // ------------------------------------------------------------------ G00

    /**
     * G00 LZ container: [packed size][original size] then groups of 8 operations. Without [sym] only literal units are written
     * (flag 0xFF); with [sym] (one symbol per unit) matches are searched too. [minCount] and [minLen] as in [SpecialLz.g00].
     */
    private fun g00Lz(
        o: ByteArrayOutputStream, units: Int, unitSize: Int, orgSize: Int,
        sym: IntArray?, minCount: Int, minLen: Int, unit: (ByteArrayOutputStream, Int) -> Unit,
    ) {
        val body: ByteArray
        if (sym != null) {
            // Rust twin of SpecialLz.g00 (same output), for the two symbol sizes used here
            val nat = if ((unitSize == 1 || unitSize == 3) && sym.size == units) com.furuarc.core.nativecore.NativeCore.g00Pack(sym, unitSize, minCount, minLen) else null
            body = nat ?: SpecialLz.g00(sym, units, minCount, minLen, unit)
        } else {
            val b = ByteArrayOutputStream(units * unitSize + units / 8 + 2)
            var i = 0
            while (i < units) {
                val k = minOf(8, units - i)
                b.write((1 shl k) - 1)
                for (j in 0 until k) unit(b, i + j)
                i += k
            }
            body = b.toByteArray()
        }
        w32(o, body.size + 8)
        w32(o, orgSize)
        o.write(body)
    }

    /** [packed size][original size] + LZ body for plain bytes (the container of a type 2 file); [compress] false = literals only. */
    internal fun g00Bytes(data: ByteArray, compress: Boolean): ByteArray {
        val o = ByteArrayOutputStream(data.size + 16)
        val sym = if (compress) IntArray(data.size) { data[it].toInt() and 0xFF } else null
        g00Lz(o, data.size, 1, data.size, sym, 2, 3) { b, i -> b.write(data[i].toInt()) }
        return o.toByteArray()
    }

    /** Type 0 file body after the 5-byte header: pixels as 3-byte symbols, original size [orgSize] (w*h*3 or w*h*4, as the template had). */
    internal fun g00Pixels(img: RgbaImage, compress: Boolean, orgSize: Int): ByteArray {
        val n = img.width * img.height
        val px = img.rgba
        val o = ByteArrayOutputStream(n * 3 + 16)
        val sym = if (compress) IntArray(n) { i -> ((px[i * 4 + 2].toInt() and 0xFF) shl 16) or ((px[i * 4 + 1].toInt() and 0xFF) shl 8) or (px[i * 4].toInt() and 0xFF) } else null
        g00Lz(o, n, 3, orgSize, sym, 1, 1) { b, i -> b.write(px[i * 4 + 2].toInt()); b.write(px[i * 4 + 1].toInt()); b.write(px[i * 4].toInt()) }
        return o.toByteArray()
    }

    /** G00 type 0 (24-bit BGR, no alpha) or, when any pixel is not opaque, type 2 (BGRA, one cut with one chip). */
    fun g00(img: RgbaImage, compress: Boolean = false): ByteArray {
        val w = img.width
        val h = img.height
        checkDim(w, h, 0x7FFF)
        val n = w * h
        val px = img.rgba
        var alpha = false
        for (i in 0 until n) if (px[i * 4 + 3] != 0xFF.toByte()) { alpha = true; break }
        val o = ByteArrayOutputStream(n * 4)
        if (!alpha) {
            o.write(0); w16(o, w); w16(o, h)
            val sym = if (compress) IntArray(n) { i -> ((px[i * 4 + 2].toInt() and 0xFF) shl 16) or ((px[i * 4 + 1].toInt() and 0xFF) shl 8) or (px[i * 4].toInt() and 0xFF) } else null
            g00Lz(o, n, 3, n * 4, sym, 1, 1) { b, i -> b.write(px[i * 4 + 2].toInt()); b.write(px[i * 4 + 1].toInt()); b.write(px[i * 4].toInt()) }
            return o.toByteArray()
        }
        o.write(2); w16(o, w); w16(o, h)
        w32(o, 1)
        // one cut: x, y, then the right/bottom edge, origin and spare fields
        w32(o, 0); w32(o, 0); w32(o, w - 1); w32(o, h - 1); w32(o, 0); w32(o, 0)
        val block = ByteArrayOutputStream(n * 4 + 256)
        w16(block, 1); w16(block, 1)               // cut type 1, one chip
        block.write(ByteArray(0x70))
        w16(block, 0); w16(block, 0); w16(block, 1) // chip x, y, flag 1 = has alpha
        w16(block, w); w16(block, h)               // chip width, height
        block.write(ByteArray(92 - 10))
        for (i in 0 until n) {
            block.write(px[i * 4 + 2].toInt()); block.write(px[i * 4 + 1].toInt()); block.write(px[i * 4].toInt()); block.write(px[i * 4 + 3].toInt())
        }
        val tbl = ByteArrayOutputStream()
        w32(tbl, 1); w32(tbl, 12); w32(tbl, block.size())
        tbl.write(block.toByteArray())
        val data = tbl.toByteArray()
        val sym = if (compress) IntArray(data.size) { data[it].toInt() and 0xFF } else null
        g00Lz(o, data.size, 1, data.size, sym, 2, 3) { b, i -> b.write(data[i].toInt()) }
        return o.toByteArray()
    }

    // ------------------------------------------------------------------ NWA

    /** NWA with compression mode -1 (raw 16-bit PCM), which every NWA reader accepts. */
    fun nwa(a: PcmAudio): ByteArray {
        if (a.channels !in 1..2) throw IOException("NWA hanya mendukung mono atau stereo")
        if (a.rate <= 0 || a.rate > 384000) throw IOException("Sample rate tidak didukung NWA")
        val size = a.pcm.size - a.pcm.size % (a.channels * 2)
        if (size <= 0) throw IOException("Audio kosong")
        val o = ByteArrayOutputStream(size + 0x2C)
        w16(o, a.channels); w16(o, 16); w32(o, a.rate)
        w32(o, -1)            // compression mode: raw
        w32(o, 0)             // RLE
        w32(o, 0)             // block count
        w32(o, size)          // PCM size
        w32(o, size + 0x2C)   // file size
        w32(o, size / 2)      // sample count
        w32(o, 0); w32(o, 0)  // block size, last block size
        w32(o, 0)             // spare (the header is 0x2C bytes)
        o.write(a.pcm, 0, size)
        return o.toByteArray()
    }

    // ------------------------------------------------------------------ OVK

    /** Total samples of an Ogg stream = granule position of its last page (0 if it cannot be found). */
    fun oggSamples(b: ByteArray): Int {
        var i = b.size - 14
        while (i >= 0) {
            if (b[i] == 'O'.code.toByte() && b[i + 1] == 'g'.code.toByte() && b[i + 2] == 'g'.code.toByte() && b[i + 3] == 'S'.code.toByte()) {
                var g = 0L
                for (k in 7 downTo 0) g = (g shl 8) or (b[i + 6 + k].toLong() and 0xff)
                return if (g in 0..Int.MAX_VALUE) g.toInt() else 0
            }
            i--
        }
        return 0
    }

    /** OVK container: [count] then (size, offset, number, sample count) x count, then the Ogg files. [oggs] = (number, Ogg bytes). */
    fun ovk(oggs: List<Pair<Int, ByteArray>>): ByteArray {
        if (oggs.isEmpty()) throw IOException("Tidak ada file Ogg")
        for ((_, d) in oggs) {
            if (d.size < 4 || d[0] != 'O'.code.toByte() || d[1] != 'g'.code.toByte() || d[2] != 'g'.code.toByte() || d[3] != 'S'.code.toByte())
                throw IOException("Bukan file Ogg Vorbis")
        }
        val o = ByteArrayOutputStream()
        w32(o, oggs.size)
        var off = 4 + 16 * oggs.size
        for ((num, d) in oggs) {
            w32(o, d.size); w32(o, off); w32(o, num); w32(o, oggSamples(d))
            off += d.size
        }
        for ((_, d) in oggs) o.write(d)
        return o.toByteArray()
    }

    // ------------------------------------------------------------------ RCT

    /** Majiro RCT (version 0, not encrypted): BGR24 stored as literal runs. Transparency is dropped. */
    fun rct(img: RgbaImage): ByteArray {
        val w = img.width
        val h = img.height
        checkDim(w, h, 16384)
        val n = w * h
        val px = img.rgba
        val o = ByteArrayOutputStream(n * 3 + 64)
        o.write(0x98); o.write(0x5A); o.write(0x92); o.write(0x9A)
        o.write('T'.code); o.write('C'.code); o.write('0'.code); o.write('0'.code)
        w32(o, w); w32(o, h); w32(o, n * 3)
        var i = 0
        var run = 1 // the first run is always one pixel
        while (i < n) {
            val k = minOf(run, n - i)
            for (j in 0 until k) {
                val p = (i + j) * 4
                o.write(px[p + 2].toInt()); o.write(px[p + 1].toInt()); o.write(px[p].toInt())
            }
            i += k
            if (i >= n) break
            run = minOf(n - i, 0x7F + 0xFFFF + 1)
            val c = run - 1
            if (c < 0x7F) o.write(c) else { o.write(0x7F); w16(o, c - 0x7F) }
        }
        return o.toByteArray()
    }
}
