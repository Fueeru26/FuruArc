package com.furuarc.core.image

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File
import java.util.IdentityHashMap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/*
 * Layered document model of the Image Editor.
 *
 * - A [Doc] is a canvas size, a background colour and a list of [Layer]s (bottom to top).
 * - Every layer keeps its own transform in document coordinates (centre, scale, rotation), so moving, scaling,
 *   rotating, cropping or flipping the canvas never touches the pixels (non-destructive).
 * - Bitmaps are treated as immutable once they are part of the history: a brush stroke makes a copy first
 *   (copy-on-write), so a history step is only a list of layers that share the unchanged bitmaps.
 */

enum class LKind { IMAGE, DRAW, TEXT, SHAPE, FILL, GROUP }

/** Text layer settings. Sizes are in document pixels. */
class TextSpec {
    var text = "Teks"
    var size = 72f
    var color = 0xFF000000.toInt()
    /** sans, serif, mono, cursive, casual */
    var font = "sans"
    /** path of a font file copied into the app (overrides [font]) */
    var fontPath = ""
    var bold = false
    var italic = false
    var underline = false
    /** 0 left, 1 centre, 2 right */
    var align = 1
    var lineSpacing = 1f
    /** in em */
    var letterSpacing = 0f
    var strokeW = 0f
    var strokeColor = 0xFFFFFFFF.toInt()
    var shadow = false
    var shadowColor = 0x99000000.toInt()
    var bgOn = false
    var bgColor = 0xFFFFFFFF.toInt()
    var boxW = 800f

    fun copy(): TextSpec {
        val t = TextSpec()
        t.text = text; t.size = size; t.color = color; t.font = font; t.fontPath = fontPath; t.bold = bold; t.italic = italic
        t.underline = underline; t.align = align; t.lineSpacing = lineSpacing; t.letterSpacing = letterSpacing
        t.strokeW = strokeW; t.strokeColor = strokeColor; t.shadow = shadow; t.shadowColor = shadowColor
        t.bgOn = bgOn; t.bgColor = bgColor; t.boxW = boxW
        return t
    }

    fun sig() = "$text|$size|$color|$font|$fontPath|$bold|$italic|$underline|$align|$lineSpacing|$letterSpacing|$strokeW|$strokeColor|$shadow|$shadowColor|$bgOn|$bgColor|$boxW"
}

/** Shape layer settings. kind: 0 rectangle, 1 rounded rectangle, 2 ellipse, 3 line, 4 arrow, 5 polygon. */
class ShapeSpec {
    var kind = 0
    var w = 400f
    var h = 300f
    var fillOn = true
    var fill = 0xFF1E88E5.toInt()
    var stroke = 0xFF000000.toInt()
    var strokeW = 0f
    var radius = 48f
    var sides = 5
    /** gradient fill: 0 none, 1 linear, 2 radial */
    var grad = 0
    var fill2 = 0xFFFFFFFF.toInt()
    var gradAngle = 0f

    fun copy(): ShapeSpec {
        val s = ShapeSpec()
        s.grad = grad; s.fill2 = fill2; s.gradAngle = gradAngle
        s.kind = kind; s.w = w; s.h = h; s.fillOn = fillOn; s.fill = fill; s.stroke = stroke; s.strokeW = strokeW; s.radius = radius; s.sides = sides
        return s
    }
}

class Layer(val id: Long, var kind: LKind) {
    var name = ""
    var visible = true
    var locked = false
    var opacity = 1f
    /** 0 normal, 1 multiply, 2 screen, 3 overlay, 4 darken, 5 lighten */
    var blend = 0
    var cx = 0f
    var cy = 0f
    var sx = 1f
    var sy = 1f
    var rot = 0f
    var bmp: Bitmap? = null
    var text: TextSpec? = null
    var shape: ShapeSpec? = null
    var fill = 0xFFFFFFFF.toInt()
    /** non-destructive effects (bitmap layers only) */
    var fx: Fx? = null
    /** layer mask (ALPHA_8, same size as the bitmap, bitmap layers only) */
    var mask: Bitmap? = null
    var maskOn = true
    /** clipping mask: the layer only shows where the layer below it has pixels */
    var clip = false
    var alphaLock = false
    /** id of the group this layer is in (0 = none) */
    var parent = 0L
    var collapsed = false
    /** gradient of a fill layer: 0 none, 1 linear, 2 radial */
    var grad = 0
    var fill2 = 0xFF000000.toInt()
    var gradAngle = 0f

    fun copyState(newId: Long = id): Layer {
        val l = Layer(newId, kind)
        l.name = name; l.visible = visible; l.locked = locked; l.opacity = opacity; l.blend = blend
        l.cx = cx; l.cy = cy; l.sx = sx; l.sy = sy; l.rot = rot
        l.bmp = bmp; l.text = text?.copy(); l.shape = shape?.copy(); l.fill = fill
        l.fx = fx?.copy(); l.mask = mask; l.maskOn = maskOn; l.clip = clip; l.alphaLock = alphaLock; l.parent = parent; l.collapsed = collapsed
        l.grad = grad; l.fill2 = fill2; l.gradAngle = gradAngle
        return l
    }

    val hasBitmap get() = kind == LKind.IMAGE || kind == LKind.DRAW
}

private class Snap(val label: String, val w: Int, val h: Int, val bg: Int, val layers: List<Layer>, val activeId: Long)

class Doc(var w: Int, var h: Int) {
    var id = ""
    var name = ""
    /** background colour; 0 = transparent */
    var bg = 0xFFFFFFFF.toInt()
    val layers = ArrayList<Layer>()
    var activeId = -1L
    var nextId = 1L
    /** bumped on every change so the canvas redraws */
    var rev by mutableStateOf(0)
    var dirty = false
    /** bitmap of each layer as last written to disk (identity compare) */
    val savedBmps = HashMap<Long, Bitmap>()

    private val snaps = ArrayList<Snap>()
    private var idx = -1

    fun newId() = nextId++
    fun active(): Layer? = layers.firstOrNull { it.id == activeId }
    fun touch() { rev++; dirty = true }

    // ---------- history ----------
    fun canUndo() = idx > 0
    fun canRedo() = idx < snaps.size - 1
    val historyLabels: List<String> get() = snaps.map { it.label }
    val historyIndex get() = idx

    /** Records the current state as a new history step. */
    fun commit(label: String) {
        while (snaps.size - 1 > idx) snaps.removeAt(snaps.size - 1)
        snaps.add(Snap(label, w, h, bg, layers.map { it.copyState() }, activeId))
        idx = snaps.size - 1
        trim()
        touch()
    }

    fun undo() { if (canUndo()) { idx--; restore(snaps[idx]) } }
    fun redo() { if (canRedo()) { idx++; restore(snaps[idx]) } }
    fun jump(i: Int) { if (i in 0 until snaps.size && i != idx) { idx = i; restore(snaps[idx]) } }

    private fun restore(s: Snap) {
        w = s.w; h = s.h; bg = s.bg
        layers.clear()
        layers.addAll(s.layers.map { it.copyState() })
        activeId = if (layers.any { it.id == s.activeId }) s.activeId else (layers.lastOrNull()?.id ?: -1L)
        touch()
    }

    /** Keeps the history inside a memory budget (bitmaps shared between steps are counted once). */
    private fun trim() {
        while (snaps.size > MAX_STEPS) { snaps.removeAt(0); idx-- }
        while (idx > 1 && snaps.size > 3 && historyBytes() > BUDGET) { snaps.removeAt(0); idx-- }
    }

    private fun historyBytes(): Long {
        val seen = IdentityHashMap<Bitmap, Boolean>()
        var total = 0L
        for (s in snaps) for (l in s.layers) {
            val b = l.bmp
            if (b != null && seen.put(b, true) == null) total += b.byteCount.toLong()
            val m = l.mask
            if (m != null && seen.put(m, true) == null) total += m.byteCount.toLong()
        }
        return total
    }

    /** Clears the history and records the current state as the first step. */
    fun resetHistory(label: String) { snaps.clear(); idx = -1; commit(label) }

    // ---------- layers ----------
    private fun place(l: Layer, name: String, above: Boolean = true) {
        if (l.name.isEmpty()) l.name = name
        val act = active()
        if (act != null && l.kind != LKind.GROUP) l.parent = if (act.kind == LKind.GROUP) 0L else parentOf(act)
        val at = layers.indexOfFirst { it.id == activeId }
        if (above && at >= 0) layers.add(at + 1, l) else layers.add(l)
        activeId = l.id
    }

    fun addBitmap(kind: LKind, bmp: Bitmap, name: String): Layer {
        val l = Layer(newId(), kind)
        l.bmp = bmp
        l.cx = w / 2f; l.cy = h / 2f
        if (kind == LKind.IMAGE) {
            // an image bigger than the canvas is fitted in
            val f = min(1f, min(w / bmp.width.toFloat(), h / bmp.height.toFloat()))
            l.sx = f; l.sy = f
        }
        place(l, name)
        return l
    }

    fun addDraw(name: String): Layer {
        val b = Bitmap.createBitmap(max(1, w), max(1, h), Bitmap.Config.ARGB_8888)
        return addBitmap(LKind.DRAW, b, name)
    }

    fun addText(name: String): Layer {
        val l = Layer(newId(), LKind.TEXT)
        l.text = TextSpec().also { it.boxW = (w * 0.7f).coerceAtLeast(200f); it.size = (w / 12f).coerceIn(24f, 200f) }
        l.cx = w / 2f; l.cy = h / 2f
        place(l, name)
        return l
    }

    fun addShape(kind: Int, name: String): Layer {
        val l = Layer(newId(), LKind.SHAPE)
        val s = ShapeSpec()
        s.kind = kind
        val side = (min(w, h) * 0.4f).coerceAtLeast(60f)
        s.w = side; s.h = if (kind == 3 || kind == 4) 40f else side
        if (kind == 3 || kind == 4) { s.w = side * 1.4f; s.strokeW = 10f; s.stroke = 0xFF000000.toInt() }
        l.shape = s
        l.cx = w / 2f; l.cy = h / 2f
        place(l, name)
        return l
    }

    fun addFill(color: Int, name: String): Layer {
        val l = Layer(newId(), LKind.FILL)
        l.fill = color
        place(l, name)
        return l
    }

    fun addGroup(name: String): Layer {
        val l = Layer(newId(), LKind.GROUP)
        place(l, name)
        l.parent = 0L
        return l
    }

    fun addGradient(name: String, c1: Int, c2: Int): Layer {
        val l = Layer(newId(), LKind.FILL)
        l.fill = c1; l.fill2 = c2; l.grad = 1
        place(l, name)
        return l
    }

    // ---------- groups ----------
    fun parentOf(l: Layer): Long {
        val p = l.parent
        if (p == 0L || l.kind == LKind.GROUP) return 0L
        for (o in layers) if (o.id == p && o.kind == LKind.GROUP) return p
        return 0L
    }

    /** Layers directly inside [pid] (0 = the top level), bottom to top. */
    fun childrenOf(pid: Long): List<Layer> = layers.filter { parentOf(it) == pid }

    fun groupOf(l: Layer): Layer? { val p = parentOf(l); return if (p == 0L) null else layers.firstOrNull { it.id == p } }

    fun effVisible(l: Layer): Boolean = l.visible && (groupOf(l)?.visible ?: true)

    /** Puts the layers with these ids into a new group (top-level layers only). */
    fun groupLayers(ids: Collection<Long>, name: String): Layer? {
        val sel = layers.filter { it.id in ids && it.kind != LKind.GROUP && parentOf(it) == 0L }
        if (sel.isEmpty()) return null
        val top = sel.maxOf { layers.indexOf(it) }
        val g = Layer(newId(), LKind.GROUP)
        g.name = name
        layers.add(top + 1, g)
        for (s in sel) s.parent = g.id
        activeId = g.id
        return g
    }

    fun ungroup(g: Layer) {
        if (g.kind != LKind.GROUP) return
        for (m in childrenOf(g.id)) m.parent = 0L
        layers.remove(g)
        activeId = layers.lastOrNull()?.id ?: -1L
    }

    fun duplicate(src: Layer, suffix: String): Layer {
        val l = src.copyState(newId())
        l.name = src.name + suffix
        if (src.kind != LKind.GROUP) { l.cx += 24f; l.cy += 24f }
        val at = layers.indexOf(src)
        layers.add(at + 1, l)
        if (src.kind == LKind.GROUP) {
            var pos = at + 2
            for (m in childrenOf(src.id)) {
                val c = m.copyState(newId())
                c.parent = l.id
                layers.add(pos++, c)
            }
        }
        activeId = l.id
        return l
    }

    fun remove(l: Layer) {
        val at = layers.indexOf(l)
        if (l.kind == LKind.GROUP) layers.removeAll(childrenOf(l.id).toSet())
        layers.remove(l)
        activeId = layers.getOrNull(min(max(0, at), layers.size - 1))?.id ?: -1L
    }

    /** Moves the layer one step among the layers of the same level (top level or the same group). */
    fun move(l: Layer, up: Boolean) {
        val pid = parentOf(l)
        val sib = layers.filter { parentOf(it) == pid }
        val si = sib.indexOf(l)
        val ti = if (up) si + 1 else si - 1
        if (si < 0 || ti < 0 || ti >= sib.size) return
        val o = sib[ti]
        val a = layers.indexOf(l); val b = layers.indexOf(o)
        layers[a] = o; layers[b] = l
    }

    /** Merges [l] into the layer below it on the same level (the result is a drawing layer the size of the canvas). */
    fun mergeDown(l: Layer, name: String): Boolean {
        val pid = parentOf(l)
        val sib = layers.filter { parentOf(it) == pid }
        val si = sib.indexOf(l)
        if (si <= 0) return false
        val below = sib[si - 1]
        val out = Bitmap.createBitmap(max(1, w), max(1, h), Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        ImgRender.full = true
        try {
            ImgRender.drawLayer(c, this, below, null)
            ImgRender.drawLayer(c, this, l, null)
        } finally { ImgRender.full = false }
        val m = Layer(newId(), LKind.DRAW)
        m.bmp = out; m.name = name; m.cx = w / 2f; m.cy = h / 2f; m.parent = pid
        val at = layers.indexOf(below)
        for (x in listOf(l, below)) { if (x.kind == LKind.GROUP) layers.removeAll(childrenOf(x.id).toSet()); layers.remove(x) }
        layers.add(min(at, layers.size), m)
        activeId = m.id
        return true
    }

    /** Flattens every visible layer into one image layer (the background colour stays a canvas setting). */
    fun flatten(name: String) {
        val out = Bitmap.createBitmap(max(1, w), max(1, h), Bitmap.Config.ARGB_8888)
        ImgRender.full = true
        try { ImgRender.drawDoc(Canvas(out), this, false, null) } finally { ImgRender.full = false }
        val m = Layer(newId(), LKind.IMAGE)
        m.bmp = out; m.name = name; m.cx = w / 2f; m.cy = h / 2f
        layers.clear(); layers.add(m)
        activeId = m.id
    }

    // ---------- canvas operations (layers only get new transforms) ----------
    fun cropTo(l: Int, t: Int, r: Int, b: Int) {
        for (ly in layers) { ly.cx -= l; ly.cy -= t }
        w = max(1, r - l); h = max(1, b - t)
    }

    fun rotate90(cw: Boolean) {
        val ow = w; val oh = h
        for (ly in layers) {
            val x = ly.cx; val y = ly.cy
            if (cw) { ly.cx = oh - y; ly.cy = x; ly.rot += 90f } else { ly.cx = y; ly.cy = ow - x; ly.rot -= 90f }
        }
        w = oh; h = ow
    }

    fun flip(horizontal: Boolean) {
        for (ly in layers) {
            if (horizontal) { ly.cx = w - ly.cx; ly.sx = -ly.sx } else { ly.cy = h - ly.cy; ly.sy = -ly.sy }
            ly.rot = -ly.rot
        }
    }

    /** Rotates the whole picture by [deg] around the middle of the canvas (straighten). */
    fun straighten(deg: Float) {
        val rad = deg * PI.toFloat() / 180f
        val ccx = w / 2f; val ccy = h / 2f
        for (ly in layers) {
            val dx = ly.cx - ccx; val dy = ly.cy - ccy
            ly.cx = ccx + dx * cos(rad) - dy * sin(rad)
            ly.cy = ccy + dx * sin(rad) + dy * cos(rad)
            ly.rot += deg
        }
    }

    /** Scales the canvas and everything on it by [f]. */
    fun scaleAll(f: Float) {
        for (ly in layers) { ly.cx *= f; ly.cy *= f; ly.sx *= f; ly.sy *= f }
        w = max(1, (w * f).roundToInt()); h = max(1, (h * f).roundToInt())
    }

    /** Changes the canvas size without scaling the content (it stays centred). */
    fun resizeCanvas(nw: Int, nh: Int) {
        val dx = (nw - w) / 2f; val dy = (nh - h) / 2f
        for (ly in layers) { ly.cx += dx; ly.cy += dy }
        w = max(1, nw); h = max(1, nh)
    }

    companion object {
        const val MAX_STEPS = 60
        const val BUDGET = 110L * 1024 * 1024
        const val MAX_SIDE = 3072
    }
}

object ImgRender {
    private val bmpPaint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    private val maskPaint = Paint(Paint.FILTER_BITMAP_FLAG).also { it.xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN) }

    /** true = effects are computed at full resolution right now (export, merge); false = cached previews */
    @Volatile var full = false
    /** true while the Before/After button is held: effects are skipped */
    @Volatile var noFx = false

    /**
     * Live brush stroke: [tmp] is the stroke itself, [clip] limits it to the selection (layer coordinates), [lock] keeps the
     * transparency of the layer (alpha lock), [replace] is a complete preview bitmap of the layer (retouch brushes).
     */
    class Stroke(val layerId: Long, val tmp: Bitmap?, val opacity: Float, val erase: Boolean, val clip: Bitmap? = null, val lock: Boolean = false, val replace: Bitmap? = null)

    fun blendMode(b: Int): PorterDuff.Mode? = when (b) {
        1 -> PorterDuff.Mode.MULTIPLY
        2 -> PorterDuff.Mode.SCREEN
        3 -> PorterDuff.Mode.OVERLAY
        4 -> PorterDuff.Mode.DARKEN
        5 -> PorterDuff.Mode.LIGHTEN
        else -> null
    }

    /** Size of the layer content in its own coordinates. */
    fun size(l: Layer, doc: Doc): PointF = when (l.kind) {
        LKind.IMAGE, LKind.DRAW -> PointF(l.bmp?.width?.toFloat() ?: 1f, l.bmp?.height?.toFloat() ?: 1f)
        LKind.TEXT -> { val b = TextRender.build(l.text!!); PointF(b.w, b.h) }
        LKind.SHAPE -> PointF(l.shape!!.w, l.shape!!.h)
        LKind.FILL, LKind.GROUP -> PointF(doc.w.toFloat(), doc.h.toFloat())
    }

    /** Layer coordinates -> document coordinates. */
    fun matrix(l: Layer, doc: Doc): Matrix {
        val s = size(l, doc)
        val m = Matrix()
        if (l.kind == LKind.FILL || l.kind == LKind.GROUP) return m
        m.postTranslate(-s.x / 2f, -s.y / 2f)
        m.postScale(l.sx, l.sy)
        m.postRotate(l.rot)
        m.postTranslate(l.cx, l.cy)
        return m
    }

    fun gradShader(kind: Int, c1: Int, c2: Int, angle: Float, w: Float, h: Float): Shader? {
        if (kind == 0) return null
        val cx = w / 2f; val cy = h / 2f
        if (kind == 2) return RadialGradient(cx, cy, max(1f, hypot(cx, cy)), c1, c2, Shader.TileMode.CLAMP)
        val rad = angle * PI.toFloat() / 180f
        val dx = cos(rad); val dy = sin(rad)
        val half = (abs(w * dx) + abs(h * dy)) / 2f
        return LinearGradient(cx - dx * half, cy - dy * half, cx + dx * half, cy + dy * half, c1, c2, Shader.TileMode.CLAMP)
    }

    /** Draws the whole document into [c] (document coordinates). */
    fun drawDoc(c: Canvas, doc: Doc, withBg: Boolean, stroke: Stroke?) {
        val sc = c.saveLayer(0f, 0f, doc.w.toFloat(), doc.h.toFloat(), null)
        if (withBg && doc.bg != 0) {
            val p = Paint(); p.color = doc.bg
            c.drawRect(0f, 0f, doc.w.toFloat(), doc.h.toFloat(), p)
        }
        drawList(c, doc, doc.childrenOf(0L), stroke)
        c.restoreToCount(sc)
    }

    private fun drawList(c: Canvas, doc: Doc, list: List<Layer>, stroke: Stroke?) {
        var i = 0
        while (i < list.size) {
            val l = list[i]
            var j = i + 1
            val fol = ArrayList<Layer>()
            while (j < list.size && list[j].clip) { fol.add(list[j]); j++ }
            if (l.visible) {
                if (fol.none { it.visible }) drawLayer(c, doc, l, stroke) else drawClipped(c, doc, l, fol, stroke)
            }
            i = j
        }
    }

    /** A layer together with the layers that are clipped to it. */
    private fun drawClipped(c: Canvas, doc: Doc, base: Layer, fol: List<Layer>, stroke: Stroke?) {
        val lp = Paint()
        lp.alpha = (base.opacity * 255f).roundToInt().coerceIn(0, 255)
        blendMode(base.blend)?.let { lp.xfermode = PorterDuffXfermode(it) }
        val sc = c.saveLayer(0f, 0f, doc.w.toFloat(), doc.h.toFloat(), lp)
        drawContent(c, doc, base, stroke)
        for (f in fol) {
            if (!f.visible) continue
            val fp = Paint()
            fp.alpha = (f.opacity * 255f).roundToInt().coerceIn(0, 255)
            fp.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)
            val s2 = c.saveLayer(0f, 0f, doc.w.toFloat(), doc.h.toFloat(), fp)
            drawContent(c, doc, f, stroke)
            c.restoreToCount(s2)
        }
        c.restoreToCount(sc)
    }

    fun drawLayer(c: Canvas, doc: Doc, l: Layer, stroke: Stroke?) {
        val alpha = (l.opacity * 255f).roundToInt().coerceIn(0, 255)
        val mode = blendMode(l.blend)
        var sc = -1
        if (alpha < 255 || mode != null) {
            val lp = Paint()
            lp.alpha = alpha
            if (mode != null) lp.xfermode = PorterDuffXfermode(mode)
            sc = c.saveLayer(0f, 0f, doc.w.toFloat(), doc.h.toFloat(), lp)
        }
        drawContent(c, doc, l, stroke)
        if (sc >= 0) c.restoreToCount(sc)
    }

    /** The layer itself (mask included) without its opacity and blend mode. */
    private fun drawContent(c: Canvas, doc: Doc, l: Layer, stroke: Stroke?) {
        when (l.kind) {
            LKind.FILL -> {
                val p = Paint(); p.color = l.fill
                p.shader = gradShader(l.grad, l.fill, l.fill2, l.gradAngle, doc.w.toFloat(), doc.h.toFloat())
                c.drawRect(0f, 0f, doc.w.toFloat(), doc.h.toFloat(), p)
            }
            LKind.GROUP -> {
                val sc = c.saveLayer(0f, 0f, doc.w.toFloat(), doc.h.toFloat(), null)
                drawList(c, doc, doc.childrenOf(l.id), stroke)
                c.restoreToCount(sc)
            }
            else -> {
                c.save()
                c.concat(matrix(l, doc))
                val b = l.bmp
                val mk = l.mask
                if (b != null && mk != null && l.maskOn) {
                    val s2 = c.saveLayer(0f, 0f, b.width.toFloat(), b.height.toFloat(), null)
                    drawBitmapLayer(c, l, stroke)
                    c.drawBitmap(mk, null, RectF(0f, 0f, b.width.toFloat(), b.height.toFloat()), maskPaint)
                    c.restoreToCount(s2)
                } else when (l.kind) {
                    LKind.IMAGE, LKind.DRAW -> drawBitmapLayer(c, l, stroke)
                    LKind.TEXT -> TextRender.draw(c, l.text!!)
                    LKind.SHAPE -> ShapeRender.draw(c, l.shape!!)
                    else -> {}
                }
                c.restore()
            }
        }
    }

    private fun drawBitmapLayer(c: Canvas, l: Layer, stroke: Stroke?) {
        val b = l.bmp ?: return
        val fx = l.fx
        var src: Bitmap = b
        var temp = false
        if (fx != null && !noFx && !fx.isIdentity) {
            if (full) { src = FxEngine.process(b, fx, 0); temp = true } else src = FxCache.get(l.id, b, fx) ?: b
        }
        val bounds = RectF(0f, 0f, b.width.toFloat(), b.height.toFloat())
        fun drawSrc() { if (src === b) c.drawBitmap(b, 0f, 0f, bmpPaint) else c.drawBitmap(src, null, bounds, bmpPaint) }
        if (stroke != null && stroke.layerId == l.id) {
            val rp = stroke.replace
            val tmp = stroke.tmp
            if (rp != null) c.drawBitmap(rp, 0f, 0f, bmpPaint)
            else if (tmp != null) {
                val s2 = c.saveLayer(bounds, null)
                drawSrc()
                val sp = Paint(Paint.FILTER_BITMAP_FLAG)
                sp.alpha = (stroke.opacity * 255f).roundToInt().coerceIn(0, 255)
                if (stroke.erase) sp.xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
                else if (stroke.lock) sp.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)
                val s3 = c.saveLayer(bounds, sp)
                c.drawBitmap(tmp, 0f, 0f, null)
                if (stroke.clip != null) {
                    val dp = Paint(Paint.FILTER_BITMAP_FLAG); dp.xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
                    c.drawBitmap(stroke.clip, null, bounds, dp)
                }
                c.restoreToCount(s3)
                c.restoreToCount(s2)
            } else drawSrc()
        } else drawSrc()
        if (temp) src.recycle()
    }

    /** Colour of the finished picture at a document point (the checkerboard is not included). */
    fun sample(doc: Doc, x: Float, y: Float): Int {
        val xi = x.toInt(); val yi = y.toInt()
        if (xi < 0 || yi < 0 || xi >= doc.w || yi >= doc.h) return 0
        val b = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        c.translate(-xi.toFloat(), -yi.toFloat())
        drawDoc(c, doc, true, null)
        val px = b.getPixel(0, 0)
        b.recycle()
        return px
    }

    /** One layer alone, in document coordinates, on a transparent bitmap the size of the canvas. */
    fun renderLayer(doc: Doc, l: Layer): Bitmap {
        val out = Bitmap.createBitmap(max(1, doc.w), max(1, doc.h), Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        val o = full
        full = true
        try { drawContent(c, doc, l, null) } finally { full = o }
        return out
    }

    /** Corners of the layer in document coordinates (top-left, top-right, bottom-right, bottom-left). */
    fun corners(l: Layer, doc: Doc): FloatArray {
        val s = size(l, doc)
        val pts = floatArrayOf(0f, 0f, s.x, 0f, s.x, s.y, 0f, s.y)
        matrix(l, doc).mapPoints(pts)
        return pts
    }

    /** Is the document point on the layer (for bitmaps: on a visible pixel)? */
    fun hit(l: Layer, doc: Doc, x: Float, y: Float): Boolean {
        if (l.kind == LKind.FILL || l.kind == LKind.GROUP) return false
        val inv = Matrix()
        if (!matrix(l, doc).invert(inv)) return false
        val p = floatArrayOf(x, y)
        inv.mapPoints(p)
        val s = size(l, doc)
        if (p[0] < 0 || p[1] < 0 || p[0] >= s.x || p[1] >= s.y) return false
        val b = l.bmp
        if (b != null) {
            val px = b.getPixel(p[0].toInt().coerceIn(0, b.width - 1), p[1].toInt().coerceIn(0, b.height - 1))
            return Color.alpha(px) > 10
        }
        return true
    }
}

object TextRender {
    class Built(val fill: StaticLayout, val outline: StaticLayout?, val w: Float, val h: Float, val pad: Float, val spec: TextSpec)

    private val cache = object : LinkedHashMap<String, Built>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Built>?) = size > 24
    }
    private val fontCache = HashMap<String, Typeface?>()

    fun typeface(s: TextSpec): Typeface {
        val style = (if (s.bold) Typeface.BOLD else 0) or (if (s.italic) Typeface.ITALIC else 0)
        var base: Typeface? = null
        if (s.fontPath.isNotEmpty()) {
            base = fontCache.getOrPut(s.fontPath) { try { Typeface.createFromFile(File(s.fontPath)) } catch (e: Exception) { null } }
        }
        if (base == null) base = when (s.font) {
            "serif" -> Typeface.SERIF
            "mono" -> Typeface.MONOSPACE
            "cursive" -> Typeface.create("cursive", Typeface.NORMAL)
            "casual" -> Typeface.create("casual", Typeface.NORMAL)
            else -> Typeface.SANS_SERIF
        }
        return Typeface.create(base, style)
    }

    @Synchronized
    fun build(s: TextSpec): Built {
        val key = s.sig()
        cache[key]?.let { return it }
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG)
        paint.textSize = s.size
        paint.color = s.color
        paint.typeface = typeface(s)
        paint.letterSpacing = s.letterSpacing
        paint.isUnderlineText = s.underline
        if (s.shadow) paint.setShadowLayer(s.size * 0.08f, s.size * 0.05f, s.size * 0.05f, s.shadowColor)
        val width = max(1, s.boxW.toInt())
        val al = when (s.align) { 0 -> Layout.Alignment.ALIGN_NORMAL; 2 -> Layout.Alignment.ALIGN_OPPOSITE; else -> Layout.Alignment.ALIGN_CENTER }
        val txt = if (s.text.isEmpty()) " " else s.text
        val fill = StaticLayout.Builder.obtain(txt, 0, txt.length, paint, width).setAlignment(al).setLineSpacing(0f, s.lineSpacing).setIncludePad(false).build()
        var outline: StaticLayout? = null
        if (s.strokeW > 0f) {
            val sp = TextPaint(Paint.ANTI_ALIAS_FLAG)
            sp.textSize = s.size
            sp.typeface = paint.typeface
            sp.letterSpacing = s.letterSpacing
            sp.style = Paint.Style.STROKE
            sp.strokeWidth = s.strokeW * 2f
            sp.strokeJoin = Paint.Join.ROUND
            sp.color = s.strokeColor
            outline = StaticLayout.Builder.obtain(txt, 0, txt.length, sp, width).setAlignment(al).setLineSpacing(0f, s.lineSpacing).setIncludePad(false).build()
        }
        val pad = s.size * 0.2f + s.strokeW
        val b = Built(fill, outline, width + pad * 2f, fill.height + pad * 2f, pad, s)
        cache[key] = b
        return b
    }

    fun draw(c: Canvas, s: TextSpec) {
        val b = build(s)
        if (s.bgOn) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            p.color = s.bgColor
            c.drawRoundRect(RectF(0f, 0f, b.w, b.h), s.size * 0.2f, s.size * 0.2f, p)
        }
        c.save()
        c.translate(b.pad, b.pad)
        b.outline?.draw(c)
        b.fill.draw(c)
        c.restore()
    }
}

object ShapeRender {
    fun draw(c: Canvas, s: ShapeSpec) {
        val fp = Paint(Paint.ANTI_ALIAS_FLAG)
        fp.style = Paint.Style.FILL; fp.color = s.fill
        fp.shader = ImgRender.gradShader(s.grad, s.fill, s.fill2, s.gradAngle, s.w, s.h)
        val sw = if ((s.kind == 3 || s.kind == 4) && s.strokeW < 2f) 6f else s.strokeW
        val sp = Paint(Paint.ANTI_ALIAS_FLAG)
        sp.style = Paint.Style.STROKE; sp.color = s.stroke; sp.strokeWidth = sw
        sp.strokeJoin = Paint.Join.ROUND; sp.strokeCap = Paint.Cap.ROUND
        val half = sw / 2f
        val r = RectF(half, half, max(half + 1f, s.w - half), max(half + 1f, s.h - half))
        when (s.kind) {
            0 -> { if (s.fillOn) c.drawRect(r, fp); if (sw > 0f) c.drawRect(r, sp) }
            1 -> {
                val rad = min(s.radius, min(r.width(), r.height()) / 2f)
                if (s.fillOn) c.drawRoundRect(r, rad, rad, fp)
                if (sw > 0f) c.drawRoundRect(r, rad, rad, sp)
            }
            2 -> { if (s.fillOn) c.drawOval(r, fp); if (sw > 0f) c.drawOval(r, sp) }
            3 -> c.drawLine(half, s.h / 2f, s.w - half, s.h / 2f, sp)
            4 -> {
                val head = max(sw * 3.5f, 28f)
                c.drawLine(half, s.h / 2f, s.w - head * 0.8f, s.h / 2f, sp)
                val hp = Paint(Paint.ANTI_ALIAS_FLAG)
                hp.color = s.stroke; hp.style = Paint.Style.FILL
                val path = Path()
                path.moveTo(s.w, s.h / 2f)
                path.lineTo(s.w - head, s.h / 2f - head * 0.5f)
                path.lineTo(s.w - head, s.h / 2f + head * 0.5f)
                path.close()
                c.drawPath(path, hp)
            }
            else -> {
                val n = s.sides.coerceIn(3, 12)
                val path = Path()
                for (i in 0 until n) {
                    val a = (-PI / 2.0 + 2.0 * PI * i / n).toFloat()
                    val x = r.centerX() + r.width() / 2f * cos(a)
                    val y = r.centerY() + r.height() / 2f * sin(a)
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                if (s.fillOn) c.drawPath(path, fp)
                if (sw > 0f) c.drawPath(path, sp)
            }
        }
    }
}
