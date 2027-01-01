package com.furuarc.core.media

import android.net.Uri
import com.furuarc.jobs.MediaItem
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.util.zip.ZipInputStream

/**
 * Android side of "Convert to Special Asset": reads the user's basic file (image, audio or Ogg), decodes it with the
 * system decoders and writes the engine format with [SpecialEnc]. Names: `<name>.<ext of the target>`.
 */
object SpecialRev {
    /** User choices: [compress] = smaller image output where the format allows it; [rate] Hz (0 = as the source) and [channels] (0 = as the source, 1 = mono) for audio. */
    class Opts(val compress: Boolean = false, val rate: Int = 0, val channels: Int = 0, val g00: G00Set? = null)

    /**
     * What the picked files say about G00 output. Originals: `name.g00` files that were picked too (the structure of the result is
     * taken from them). Cut folders: a folder `name` holding `name_0.png`, `name_1.png`, ... (what the G00 converter writes) becomes one `name.g00`.
     */
    class G00Set(items: List<MediaItem>) {
        val originals = HashMap<String, MediaItem>()
        /** folder key (lower case path of the folder, from [MediaItem.rel]) -> cut number -> picture */
        val groups = HashMap<String, java.util.TreeMap<Int, MediaItem>>()
        private val cutRe = Regex("^(.+)_(\\d{1,3})\\.[A-Za-z0-9]+$")

        init {
            for (it in items) if (it.name.substringAfterLast('.', "").equals("g00", ignoreCase = true)) originals.putIfAbsent(it.name.substringBeforeLast('.').lowercase(), it)
            for (it in items) {
                if (it.name.substringAfterLast('.', "").equals("g00", ignoreCase = true)) continue
                val c = cut(it) ?: continue
                groups.getOrPut(c.first) { java.util.TreeMap() }[c.second] = it
            }
        }

        /** (folder key, cut number) when [item] is `X_<n>.ext` inside a folder called X and the original `X.g00` was picked too, else null. */
        fun cut(item: MediaItem): Pair<String, Int>? {
            val m = cutRe.matchEntire(item.name) ?: return null
            val folder = item.rel.substringAfterLast('/')
            if (!folder.equals(m.groupValues[1], ignoreCase = true) || !originals.containsKey(folder.lowercase())) return null
            return item.rel.lowercase() to m.groupValues[2].toInt()
        }

        /** Output base name of [item]: the folder name for a cut picture, else the file name without extension. */
        fun stem(item: MediaItem): String = if (cut(item) != null) item.rel.substringAfterLast('/') else item.name.substringBeforeLast('.')
    }

    /** Extensions accepted as input for [input] (a [SpecialEnc] input kind). */
    fun inputExts(t: SpecialEnc.Target): Set<String> = inputExts(t.input) + (if (t.id == "g00") setOf("g00") else emptySet())

    fun inputExts(input: Int): Set<String> = when (input) {
        SpecialEnc.IMAGE -> setOf("png", "jpg", "jpeg", "webp", "bmp", "gif")
        SpecialEnc.AUDIO -> setOf("wav", "ogg", "mp3", "m4a", "aac", "flac", "opus")
        else -> setOf("ogg", "zip")
    }

    fun outName(name: String, t: SpecialEnc.Target) = name.substringBeforeLast('.', name) + t.suffix + "." + t.ext

    /** Output name of [item]: like [outName], but a picture of a G00 cut folder is named after the folder. */
    fun outName(item: MediaItem, t: SpecialEnc.Target, o: Opts): String {
        val g = o.g00
        return if (t.id == "g00" && g != null && g.cut(item) != null) g.stem(item) + "." + t.ext else outName(item.name, t)
    }

    /** true = this item's result goes one folder up (a cut folder becomes a file next to the folder). */
    fun upOne(item: MediaItem, t: SpecialEnc.Target, o: Opts): Boolean = t.id == "g00" && o.g00?.cut(item) != null

    private fun readAll(ctl: MediaCtl, uri: Uri, limit: Long): ByteArray {
        val ins = ctl.ctx.contentResolver.openInputStream(uri) ?: throw IOException("Tidak bisa membaca file")
        ins.use {
            val bo = ByteArrayOutputStream()
            val buf = ByteArray(256 * 1024)
            var total = 0L
            while (true) {
                val r = it.read(buf)
                if (r <= 0) break
                total += r
                if (total > limit) throw IOException("File terlalu besar")
                bo.write(buf, 0, r)
            }
            return bo.toByteArray()
        }
    }

    /** 16-bit PCM WAV -> samples (other WAV layouts are rejected; the converter always writes 16-bit). */
    fun parseWav(b: ByteArray): PcmAudio {
        fun u16(o: Int) = (b[o].toInt() and 0xFF) or ((b[o + 1].toInt() and 0xFF) shl 8)
        fun u32(o: Int) = u16(o) or (u16(o + 2) shl 16)
        if (b.size < 12 || String(b, 0, 4) != "RIFF" || String(b, 8, 4) != "WAVE") throw IOException("Bukan file WAV")
        var p = 12
        var ch = 0
        var rate = 0
        var bits = 0
        var fmt = 0
        while (p + 8 <= b.size) {
            val id = String(b, p, 4)
            var len = u32(p + 4)
            val body = p + 8
            if (id == "fmt " && body + 16 <= b.size) {
                fmt = u16(body); ch = u16(body + 2); rate = u32(body + 4); bits = u16(body + 14)
            } else if (id == "data") {
                if (fmt != 1 || bits != 16) throw IOException("WAV harus PCM 16-bit")
                if (len < 0 || body + len > b.size) len = b.size - body
                return PcmAudio(rate, ch, b.copyOfRange(body, body + len))
            }
            if (len < 0) break
            p = body + len + (len and 1)
        }
        throw IOException("Data audio WAV tidak ditemukan")
    }

    private fun number(name: String, fallback: Int): Int {
        val d = name.substringBeforeLast('.', name).filter { it.isDigit() }.takeLast(9)
        return if (d.isEmpty()) fallback else d.toInt()
    }

    private fun readImage(ctl: MediaCtl, item: MediaItem): RgbaImage {
        val b = readAll(ctl, item.uri, 256L * 1024 * 1024)
        ctl.check()
        return SpecialConv.androidImage(b) ?: throw IOException("Gambar tidak bisa dibaca: ${item.name}")
    }

    /** G00 with the structure of the original file (picked together with the pictures), or null when no original applies. */
    private fun g00FromOriginal(ctl: MediaCtl, item: MediaItem, o: Opts): ByteArray? {
        val g = o.g00 ?: return null
        val cut = g.cut(item)
        val key = (if (cut != null) g.stem(item) else item.name.substringBeforeLast('.')).lowercase()
        val orig = g.originals[key]
        if (cut != null) {
            val set = g.groups[cut.first] ?: return null
            if (orig == null) throw IOException("Folder gambar G00 \"${g.stem(item)}\" perlu file ${g.stem(item)}.g00 asli (pilih juga bersama folder)")
            val t = readAll(ctl, orig.uri, 512L * 1024 * 1024)
            val cuts = HashMap<Int, RgbaImage>()
            val need = SpecialG00.cutNumbers(t).toSet()
            for ((n, it) in set) if (n in need) { cuts[n] = readImage(ctl, it); ctl.progress(0.1f + 0.6f * cuts.size / need.size) }
            return SpecialG00.rebuild(t, cuts, true)
        }
        if (orig == null) return null
        val t = readAll(ctl, orig.uri, 512L * 1024 * 1024)
        if (!SpecialG00.usable(t)) return null
        ctl.progress(0.3f)
        return SpecialG00.rebuild(t, mapOf(0 to readImage(ctl, item)), true)
    }

    /** true if this item is a picture of a cut folder that another picture of the folder converts. */
    private fun isSecondary(item: MediaItem, o: Opts): Boolean {
        val g = o.g00 ?: return false
        val c = g.cut(item) ?: return false
        return g.groups[c.first]?.firstKey() != c.second
    }

    fun convert(ctl: MediaCtl, item: MediaItem, t: SpecialEnc.Target, o: Opts, sink: () -> OutputStream?): Int {
        if (t.id == "g00") {
            if (item.name.lowercase().endsWith(".g00")) return MEDIA_SKIP // an original, only used as a template
            if (isSecondary(item, o)) return MEDIA_SKIP
            val r = g00FromOriginal(ctl, item, o)
            if (r != null) {
                ctl.check()
                val os = sink() ?: return MEDIA_SKIP
                os.use { it.write(r) }
                ctl.progress(1f)
                return MEDIA_OK
            }
        }
        val data: ByteArray = when (t.input) {
            SpecialEnc.IMAGE -> {
                val b = readAll(ctl, item.uri, 256L * 1024 * 1024)
                ctl.check(); ctl.progress(0.3f)
                val img = SpecialConv.androidImage(b) ?: throw IOException("Gambar tidak bisa dibaca")
                ctl.check(); ctl.progress(0.6f)
                when (t.id) {
                    "g00" -> SpecialEnc.g00(img, o.compress)
                    "rct" -> SpecialEnc.rct(img)
                    "rc8" -> SpecialEncImg.rc8Gray(img)
                    "rc8a" -> SpecialEncImg.rc8Mask(img)
                    "tlg" -> SpecialEncImg.tlg5(img)
                    "ycg" -> SpecialEncImg.ycg(img, o.compress)
                    "pgd" -> SpecialEncImg.pgd(img, o.compress)
                    "crx" -> SpecialEncImg.crx(img, o.compress)
                    else -> throw IOException("Format belum didukung: ${t.ext}")
                }
            }
            SpecialEnc.AUDIO -> {
                val tmp = File.createTempFile("rev", ".wav", ctl.tmpDir)
                try {
                    AudioConv.convertToFile(ctl.sub(0f, 0.8f), item.uri, AudioOpts(2, 0, o.rate, o.channels, 100, keepLoop = false), tmp)
                    ctl.check()
                    val pcm = parseWav(tmp.readBytes())
                    when (t.ext) {
                        "nwa" -> SpecialEnc.nwa(pcm)
                        else -> throw IOException("Format belum didukung: ${t.ext}")
                    }
                } finally {
                    tmp.delete()
                }
            }
            else -> {
                val b = readAll(ctl, item.uri, 512L * 1024 * 1024)
                ctl.check(); ctl.progress(0.3f)
                val oggs = ArrayList<Pair<Int, ByteArray>>()
                if (item.name.lowercase().endsWith(".zip")) {
                    ZipInputStream(ByteArrayInputStream(b)).use { z ->
                        val names = ArrayList<Pair<String, ByteArray>>()
                        while (true) {
                            val e = z.nextEntry ?: break
                            if (!e.isDirectory && e.name.lowercase().endsWith(".ogg")) names.add(e.name.substringAfterLast('/') to z.readBytes())
                        }
                        names.sortBy { it.first.lowercase() }
                        for ((i, n) in names.withIndex()) oggs.add(number(n.first, i) to n.second)
                    }
                    if (oggs.isEmpty()) throw IOException("ZIP tidak berisi file .ogg")
                } else {
                    oggs.add(number(item.name, 0) to b)
                }
                SpecialEnc.ovk(oggs)
            }
        }
        ctl.check()
        val os = sink() ?: return MEDIA_SKIP
        os.use { it.write(data) }
        ctl.progress(1f)
        return MEDIA_OK
    }
}
