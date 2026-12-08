package com.furuarc.core.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File
import java.nio.ByteBuffer
import java.util.Random
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Selection of the canvas: an ALPHA_8 mask the size of the document (soft edges allowed). It is not part of the undo history.
 * [mode] of [apply]: 0 replace, 1 add, 2 subtract.
 */
class Sel(val w: Int, val h: Int) {
    var mask: Bitmap? = null
    /** outline of the last shape that was drawn (document coordinates) */
    var outline: Path? = null
    var rev by mutableStateOf(0)

    val active get() = mask != null

    fun clear() { mask?.recycle(); mask = null; outline = null; rev++ }

    fun all() {
        val m = Bitmap.createBitmap(w, h, Bitmap.Config.ALPHA_8)
        Canvas(m).drawColor(0xFF000000.toInt())
        mask?.recycle(); mask = m
        outline = Path().also { it.addRect(0f, 0f, w.toFloat(), h.toFloat(), Path.Direction.CW) }
        rev++
    }

    fun apply(shape: Path, mode: Int) {
        val sb = Bitmap.createBitmap(w, h, Bitmap.Config.ALPHA_8)
        val p = Paint(Paint.ANTI_ALIAS_FLAG); p.color = 0xFF000000.toInt(); p.style = Paint.Style.FILL
        Canvas(sb).drawPath(shape, p)
        val cur = mask
        if (mode == 0 || cur == null) {
            if (mode == 2 && cur == null) { sb.recycle(); return }
            cur?.recycle(); mask = sb
        } else {
            val pp = Paint(Paint.FILTER_BITMAP_FLAG)
            if (mode == 2) pp.xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
            Canvas(cur).drawBitmap(sb, 0f, 0f, pp)
            sb.recycle()
        }
        outline = shape
        rev++
        if (isEmpty()) clear()
    }

    private fun read(m: Bitmap): ByteArray {
        val buf = ByteBuffer.allocate(m.rowBytes * m.height)
        m.copyPixelsToBuffer(buf)
        return buf.array()
    }

    private fun write(m: Bitmap, a: ByteArray) { m.copyPixelsFromBuffer(ByteBuffer.wrap(a)) }

    fun isEmpty(): Boolean {
        val m = mask ?: return true
        val a = read(m)
        for (b in a) if (b.toInt() != 0) return false
        return true
    }

    /** Smallest rectangle around the selection, or null when it is empty. */
    fun bounds(): Rect? {
        val m = mask ?: return null
        val a = read(m); val st = m.rowBytes
        var x0 = w; var y0 = h; var x1 = -1; var y1 = -1
        for (y in 0 until h) {
            val row = y * st
            for (x in 0 until w) if (a[row + x].toInt() != 0) { if (x < x0) x0 = x; if (x > x1) x1 = x; if (y < y0) y0 = y; if (y > y1) y1 = y }
        }
        return if (x1 < 0) null else Rect(x0, y0, x1 + 1, y1 + 1)
    }

    fun invert() {
        val m = mask ?: return
        val a = read(m)
        for (i in a.indices) a[i] = (255 - (a[i].toInt() and 255)).toByte()
        write(m, a)
        outline = null
        rev++
        if (isEmpty()) clear()
    }

    private fun dilate(a: ByteArray, st: Int, r: Int): ByteArray {
        val t = ByteArray(a.size)
        for (y in 0 until h) {
            val row = y * st
            var cnt = 0
            for (x in 0..min(r, w - 1)) if (a[row + x].toInt() != 0) cnt++
            for (x in 0 until w) {
                t[row + x] = if (cnt > 0) -1 else 0
                val add = x + r + 1; val rem = x - r
                if (add < w && a[row + add].toInt() != 0) cnt++
                if (rem >= 0 && a[row + rem].toInt() != 0) cnt--
            }
        }
        val o = ByteArray(a.size)
        for (x in 0 until w) {
            var cnt = 0
            for (y in 0..min(r, h - 1)) if (t[y * st + x].toInt() != 0) cnt++
            for (y in 0 until h) {
                o[y * st + x] = if (cnt > 0) -1 else 0
                val add = y + r + 1; val rem = y - r
                if (add < h && t[add * st + x].toInt() != 0) cnt++
                if (rem >= 0 && t[rem * st + x].toInt() != 0) cnt--
            }
        }
        return o
    }

    /** Grows ([px] > 0) or shrinks ([px] < 0) the selection. The edge becomes hard; use [feather] afterwards. */
    fun grow(px: Int) {
        val m = mask ?: return
        if (px == 0) return
        var a = read(m); val st = m.rowBytes
        if (px > 0) a = dilate(a, st, px) else {
            for (i in a.indices) a[i] = (255 - (a[i].toInt() and 255)).toByte()
            a = dilate(a, st, -px)
            for (i in a.indices) a[i] = (255 - (a[i].toInt() and 255)).toByte()
        }
        write(m, a)
        outline = null
        rev++
        if (isEmpty()) clear()
    }

    private fun blurPass(a: ByteArray, st: Int, r: Int): ByteArray {
        val n = 2 * r + 1
        val t = ByteArray(a.size)
        for (y in 0 until h) {
            val row = y * st
            var s = 0
            for (k in -r..r) s += a[row + min(w - 1, max(0, k))].toInt() and 255
            for (x in 0 until w) {
                t[row + x] = (s / n).toByte()
                s += (a[row + min(w - 1, x + r + 1)].toInt() and 255) - (a[row + max(0, x - r)].toInt() and 255)
            }
        }
        val o = ByteArray(a.size)
        for (x in 0 until w) {
            var s = 0
            for (k in -r..r) s += t[min(h - 1, max(0, k)) * st + x].toInt() and 255
            for (y in 0 until h) {
                o[y * st + x] = (s / n).toByte()
                s += (t[min(h - 1, y + r + 1) * st + x].toInt() and 255) - (t[max(0, y - r) * st + x].toInt() and 255)
            }
        }
        return o
    }

    /** Softens the edge of the selection. */
    fun feather(r: Int) {
        val m = mask ?: return
        if (r < 1) return
        var a = read(m); val st = m.rowBytes
        a = blurPass(a, st, r)
        a = blurPass(a, st, max(1, r / 2))
        write(m, a)
        outline = null
        rev++
        if (isEmpty()) clear()
    }
}

/** What was copied or cut from a selection (shared between projects while the app runs). */
object ImgClip {
    var bmp: Bitmap? = null
    var x = 0f
    var y = 0f
    val has get() = bmp != null
}

object ImgSelOps {
    private val dstIn get() = Paint(Paint.FILTER_BITMAP_FLAG).also { it.xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN) }
    private val dstOut get() = Paint(Paint.FILTER_BITMAP_FLAG).also { it.xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT) }

    /** Copies what [layer] shows inside the selection (the whole layer when nothing is selected). */
    fun copy(doc: Doc, sel: Sel?, layer: Layer): Boolean {
        val full = ImgRender.renderLayer(doc, layer)
        var r = Rect(0, 0, doc.w, doc.h)
        val m = sel?.mask
        if (sel != null && m != null) {
            Canvas(full).drawBitmap(m, null, RectF(0f, 0f, doc.w.toFloat(), doc.h.toFloat()), dstIn)
            r = sel.bounds() ?: run { full.recycle(); return false }
        }
        val out = Bitmap.createBitmap(full, r.left, r.top, r.width(), r.height())
        if (out !== full) full.recycle()
        ImgClip.bmp = out.copy(Bitmap.Config.ARGB_8888, true).also { if (out !== it) out.recycle() }
        ImgClip.x = r.left.toFloat(); ImgClip.y = r.top.toFloat()
        return true
    }

    /** Removes the selected part of a bitmap layer (everything when nothing is selected). */
    fun erase(doc: Doc, sel: Sel?, layer: Layer): Boolean {
        val b = layer.bmp ?: return false
        val nb = b.copy(Bitmap.Config.ARGB_8888, true)
        val m = sel?.mask
        if (m == null) { Canvas(nb).drawColor(0, PorterDuff.Mode.CLEAR) } else {
            val loc = selectionToLocal(m, doc, layer) ?: return false
            Canvas(nb).drawBitmap(loc, null, RectF(0f, 0f, nb.width.toFloat(), nb.height.toFloat()), dstOut)
            loc.recycle()
        }
        layer.bmp = nb
        return true
    }

    fun fill(doc: Doc, sel: Sel?, layer: Layer, color: Int): Boolean {
        val b = layer.bmp ?: return false
        val nb = b.copy(Bitmap.Config.ARGB_8888, true)
        val ov = Bitmap.createBitmap(nb.width, nb.height, Bitmap.Config.ARGB_8888)
        Canvas(ov).drawColor(color or 0xFF000000.toInt())
        val m = sel?.mask
        if (m != null) {
            val loc = selectionToLocal(m, doc, layer) ?: return false
            Canvas(ov).drawBitmap(loc, null, RectF(0f, 0f, nb.width.toFloat(), nb.height.toFloat()), dstIn)
            loc.recycle()
        }
        Canvas(nb).drawBitmap(ov, 0f, 0f, null)
        ov.recycle()
        layer.bmp = nb
        return true
    }

    /** Puts the clipboard in a new image layer at the place it came from. */
    fun paste(doc: Doc, name: String): Layer? {
        val b = ImgClip.bmp ?: return null
        val l = doc.addBitmap(LKind.IMAGE, b.copy(Bitmap.Config.ARGB_8888, true), name)
        l.sx = 1f; l.sy = 1f
        l.cx = ImgClip.x + b.width / 2f; l.cy = ImgClip.y + b.height / 2f
        if (l.cx > doc.w || l.cy > doc.h) { l.cx = doc.w / 2f; l.cy = doc.h / 2f }
        return l
    }

    /** The selection becomes the mask of the layer (what is not selected gets hidden). */
    fun toMask(doc: Doc, sel: Sel, layer: Layer): Boolean {
        val m = sel.mask ?: return false
        layer.mask = selectionToLocal(m, doc, layer) ?: return false
        layer.maskOn = true
        return true
    }
}

/** Built-in stickers, frames, patterns and the assets the user imported. */
object ImgAssets {
    val EMOJI: List<Pair<String, List<String>>> = listOf(
        "face" to listOf("😀", "😂", "😍", "😎", "🥰", "😭", "😡", "🤔", "😴", "🥳", "😇", "🤩", "😜", "🙈", "👻", "💀"),
        "love" to listOf("❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "💖", "💘", "💥", "✨", "⭐", "🌟", "🔥", "💯", "🎉"),
        "nature" to listOf("🌸", "🌹", "🌻", "🍀", "🌈", "☀️", "🌙", "⚡", "❄️", "🌊", "🐶", "🐱", "🦊", "🐼", "🦋", "🍎"),
        "object" to listOf("🎈", "🎁", "👑", "🎵", "📷", "💡", "🏆", "🚀", "🎮", "📌", "🔔", "💎", "☕", "🍕", "🍰", "🎂"),
        "mark" to listOf("✅", "❌", "❓", "❗", "➡️", "⬅️", "⬆️", "⬇️", "🔴", "🟢", "🔵", "🟡", "🔺", "💬", "🚫", "➕"),
    )
    val EMOJI_KEYS = EMOJI.map { it.first }
    const val PATTERNS = 8
    const val FRAMES = 6
    val GRADIENTS: List<Pair<Int, Int>> = listOf(
        0xFFFF9A44.toInt() to 0xFFFC6076.toInt(), 0xFF43E97B.toInt() to 0xFF38F9D7.toInt(), 0xFF4FACFE.toInt() to 0xFF00F2FE.toInt(),
        0xFFA18CD1.toInt() to 0xFFFBC2EB.toInt(), 0xFF434343.toInt() to 0xFF000000.toInt(), 0xFFFFFFFF.toInt() to 0xFF9E9E9E.toInt(),
        0xFFF6D365.toInt() to 0xFFFDA085.toInt(), 0xFF0F2027.toInt() to 0xFF2C5364.toInt(),
    )

    /** A tiling pattern the size of [size]; [color] is the ink (the noise and paper textures ignore it). */
    fun pattern(kind: Int, color: Int, size: Int = 1024): Bitmap {
        val b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = color
        val u = size / 16f
        when (kind) {
            0 -> { p.strokeWidth = u * 0.5f; p.style = Paint.Style.STROKE; var i = -size; while (i < size * 2) { c.drawLine(i.toFloat(), 0f, i + size.toFloat(), size.toFloat(), p); i += (u * 1.5f).toInt() } }
            1 -> { var y = u / 2; while (y < size) { var x = u / 2; while (x < size) { c.drawCircle(x, y, u * 0.28f, p); x += u }; y += u } }
            2 -> { p.strokeWidth = u * 0.08f; p.style = Paint.Style.STROKE; var i = 0f; while (i <= size) { c.drawLine(i, 0f, i, size.toFloat(), p); c.drawLine(0f, i, size.toFloat(), i, p); i += u } }
            3 -> { for (y in 0 until 16) for (x in 0 until 16) if ((x + y) % 2 == 0) c.drawRect(x * u, y * u, (x + 1) * u, (y + 1) * u, p) }
            4 -> { p.strokeWidth = u * 0.22f; p.style = Paint.Style.STROKE; var y = u / 2; while (y < size) { c.drawLine(0f, y, size.toFloat(), y, p); y += u * 0.75f } }
            5 -> {
                p.strokeWidth = u * 0.16f; p.style = Paint.Style.STROKE
                var y = u / 2
                while (y < size) {
                    val path = Path(); path.moveTo(0f, y)
                    var x = 0f
                    while (x <= size) { path.lineTo(x, y + (sin(x / u * PI).toFloat() * u * 0.22f)); x += 4f }
                    c.drawPath(path, p); y += u
                }
            }
            6, 7 -> {
                val rnd = Random(kind.toLong())
                val px = IntArray(size * size)
                for (i in px.indices) {
                    val v = rnd.nextInt(256)
                    px[i] = if (kind == 6) ((v * 110 / 255) shl 24) else (0xFF shl 24) or (0xF2 - v / 12 shl 16) or (0xEB - v / 11 shl 8) or (0xDC - v / 9)
                }
                b.setPixels(px, 0, size, 0, 0, size, size)
            }
        }
        return b
    }

    // ---- imported assets
    fun dir(ctx: Context): File = File(ctx.filesDir, "imgedit/assets").also { it.mkdirs() }
    fun list(ctx: Context): List<File> = (dir(ctx).listFiles()?.filter { it.extension == "png" } ?: emptyList()).sortedByDescending { it.lastModified() }

    fun import(ctx: Context, uri: Uri): Boolean {
        return try {
            val b = ImgStore.decode(ctx, uri, 1024) ?: return false
            val f = File(dir(ctx), "a" + System.currentTimeMillis() + ".png")
            f.outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
            b.recycle()
            true
        } catch (e: Throwable) { false }
    }

    fun delete(f: File) { try { f.delete() } catch (e: Exception) { } }

    fun favs(ctx: Context): Set<String> = ImgStore.prefs(ctx).getStringSet("fav_assets", emptySet()) ?: emptySet()

    fun toggleFav(ctx: Context, key: String) {
        val s = HashSet(favs(ctx))
        if (!s.remove(key)) s.add(key)
        ImgStore.prefs(ctx).edit().putStringSet("fav_assets", s).apply()
    }
}
