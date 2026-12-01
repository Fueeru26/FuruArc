package com.furuarc.core.image

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import java.util.Random
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** Brush settings. [type] is one of the constants of [Brushes]. */
class BrushSpec {
    var type = Brushes.BRUSH
    /** diameter in document pixels */
    var size = 24f
    var opacity = 1f
    var flow = 1f
    var hardness = 0.8f
    var color = 0xFF000000.toInt()
    var smooth = 0.3f
    /** stylus pressure changes size and opacity */
    var pressure = true
    /** clone / heal: the source follows the brush (aligned) or restarts at every stroke */
    var aligned = true

    fun copyFrom(o: BrushSpec) {
        type = o.type; size = o.size; opacity = o.opacity; flow = o.flow; hardness = o.hardness; color = o.color; smooth = o.smooth
    }
}

object Brushes {
    const val BRUSH = 0
    const val PENCIL = 1
    const val MARKER = 2
    const val HIGHLIGHT = 3
    const val SOFT = 4
    const val HARD = 5
    const val AIR = 6
    const val ERASER = 7
    const val CHALK = 8
    const val CHARCOAL = 9
    const val WATER = 10
    const val SPRAY = 11
    // retouch brushes (they change the pixels of the layer instead of laying colour)
    const val BLUR = 12
    const val PIXELATE = 13
    const val DODGE = 14
    const val BURN = 15
    const val SMUDGE = 16
    const val CLONE = 17
    const val HEAL = 18
    const val REDEYE = 19
    const val COUNT = 20
    const val FIRST_PIXEL = 12

    fun isPixel(type: Int) = type >= FIRST_PIXEL

    /** Applies the preset of [type] to [s] (colour stays). */
    fun preset(s: BrushSpec, type: Int) {
        s.type = type
        when (type) {
            BRUSH -> { s.size = 24f; s.opacity = 1f; s.flow = 1f; s.hardness = 0.8f; s.smooth = 0.3f }
            PENCIL -> { s.size = 4f; s.opacity = 1f; s.flow = 1f; s.hardness = 1f; s.smooth = 0.2f }
            MARKER -> { s.size = 32f; s.opacity = 0.9f; s.flow = 1f; s.hardness = 0.9f; s.smooth = 0.3f }
            HIGHLIGHT -> { s.size = 44f; s.opacity = 0.4f; s.flow = 1f; s.hardness = 1f; s.smooth = 0.4f }
            SOFT -> { s.size = 60f; s.opacity = 1f; s.flow = 0.6f; s.hardness = 0.1f; s.smooth = 0.3f }
            HARD -> { s.size = 30f; s.opacity = 1f; s.flow = 1f; s.hardness = 1f; s.smooth = 0.3f }
            AIR -> { s.size = 70f; s.opacity = 1f; s.flow = 0.12f; s.hardness = 0f; s.smooth = 0.3f }
            ERASER -> { s.size = 40f; s.opacity = 1f; s.flow = 1f; s.hardness = 0.8f; s.smooth = 0.3f }
            CHALK -> { s.size = 34f; s.opacity = 1f; s.flow = 0.55f; s.hardness = 0.9f; s.smooth = 0.2f }
            CHARCOAL -> { s.size = 26f; s.opacity = 1f; s.flow = 0.4f; s.hardness = 0.6f; s.smooth = 0.2f }
            WATER -> { s.size = 56f; s.opacity = 0.55f; s.flow = 0.3f; s.hardness = 0.25f; s.smooth = 0.5f }
            SPRAY -> { s.size = 70f; s.opacity = 1f; s.flow = 0.9f; s.hardness = 1f; s.smooth = 0.2f }
            BLUR -> { s.size = 60f; s.opacity = 0.6f; s.flow = 1f; s.hardness = 0.4f; s.smooth = 0.2f }
            PIXELATE -> { s.size = 70f; s.opacity = 1f; s.flow = 1f; s.hardness = 1f; s.smooth = 0.1f }
            DODGE, BURN -> { s.size = 60f; s.opacity = 0.35f; s.flow = 1f; s.hardness = 0.3f; s.smooth = 0.3f }
            SMUDGE -> { s.size = 50f; s.opacity = 0.7f; s.flow = 1f; s.hardness = 0.5f; s.smooth = 0.2f }
            CLONE -> { s.size = 60f; s.opacity = 1f; s.flow = 1f; s.hardness = 0.5f; s.smooth = 0.1f }
            HEAL -> { s.size = 50f; s.opacity = 1f; s.flow = 1f; s.hardness = 0.5f; s.smooth = 0.1f }
            REDEYE -> { s.size = 30f; s.opacity = 1f; s.flow = 1f; s.hardness = 0.7f; s.smooth = 0.1f }
        }
    }
}

/** Converts a document-size selection mask into the coordinates of [layer] (ALPHA_8, layer bitmap size). */
fun selectionToLocal(sel: Bitmap, doc: Doc, layer: Layer): Bitmap? {
    val b = layer.bmp ?: return null
    val out = Bitmap.createBitmap(b.width, b.height, Bitmap.Config.ALPHA_8)
    val inv = Matrix()
    if (!ImgRender.matrix(layer, doc).invert(inv)) return out
    val c = Canvas(out)
    c.concat(inv)
    c.drawBitmap(sel, 0f, 0f, Paint(Paint.FILTER_BITMAP_FLAG))
    return out
}

/**
 * Paints one stroke on a bitmap layer. The stroke is drawn into a temporary bitmap of the layer's size (so the opacity
 * of the whole stroke is applied once and overlapping dabs do not add up) and [finish] merges it into a copy of the
 * layer bitmap, which becomes the new bitmap of the layer (copy-on-write: older history steps keep the old one).
 */
class Stroker(private val layer: Layer, private val doc: Doc, private val spec: BrushSpec, sel: Bitmap?) {
    private val src: Bitmap = layer.bmp!!
    private val tmp: Bitmap = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
    private val canvas = Canvas(tmp)
    private val inv = Matrix()
    val erase = spec.type == Brushes.ERASER
    private val clipLocal: Bitmap? = if (sel != null) selectionToLocal(sel, doc, layer) else null
    private val radius: Float
    private val step: Float
    private val color = if (erase) 0xFF000000.toInt() else spec.color or 0xFF000000.toInt()
    private val square = spec.type == Brushes.HIGHLIGHT
    private val rough = spec.type == Brushes.CHALK || spec.type == Brushes.CHARCOAL
    private val spray = spec.type == Brushes.SPRAY
    private val dab: Bitmap?
    private val dabSize: Int
    private val dabPaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val solid = Paint(Paint.ANTI_ALIAS_FLAG)
    private val baseAlpha: Int
    private val rnd = Random(11)
    private var fx = 0f
    private var fy = 0f
    private var lx = 0f
    private var ly = 0f
    private var nextAt = 0f
    private var started = false
    private var press = 1f

    init {
        ImgRender.matrix(layer, doc).invert(inv)
        val sc = max(0.05f, (abs(layer.sx) + abs(layer.sy)) / 2f)
        radius = max(0.5f, spec.size / sc / 2f)
        step = max(0.75f, radius * 2f * (if (rough || spray) 0.2f else 0.12f))
        baseAlpha = (spec.flow * 255f).roundToInt().coerceIn(1, 255)
        solid.color = color
        solid.alpha = baseAlpha
        dabPaint.alpha = baseAlpha
        if (spec.hardness < 0.98f && !square && !rough && !spray) {
            dabSize = ceil(radius * 2f).toInt() + 2
            val b = Bitmap.createBitmap(dabSize, dabSize, Bitmap.Config.ARGB_8888)
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            val c0 = color or 0xFF000000.toInt()
            val c1 = color and 0x00FFFFFF
            val h = spec.hardness.coerceIn(0.01f, 0.97f)
            p.shader = RadialGradient(dabSize / 2f, dabSize / 2f, dabSize / 2f, intArrayOf(c0, c0, c1), floatArrayOf(0f, h, 1f), Shader.TileMode.CLAMP)
            Canvas(b).drawCircle(dabSize / 2f, dabSize / 2f, dabSize / 2f, p)
            dab = b
        } else { dab = null; dabSize = 0 }
    }

    private fun local(x: Float, y: Float): FloatArray { val p = floatArrayOf(x, y); inv.mapPoints(p); return p }

    private fun stamp(x: Float, y: Float) {
        val k = if (spec.pressure) 0.35f + 0.65f * press else 1f
        val al = if (spec.pressure) 0.3f + 0.7f * press else 1f
        val r = radius * k
        if (rough) {
            for (i in 0 until 5) {
                val a = rnd.nextFloat() * 6.2832f; val d = rnd.nextFloat() * r
                solid.alpha = (baseAlpha * al * (0.25f + 0.75f * rnd.nextFloat())).toInt().coerceIn(1, 255)
                canvas.drawCircle(x + cos(a) * d, y + sin(a) * d, max(0.6f, r * (0.12f + 0.22f * rnd.nextFloat())), solid)
            }
            return
        }
        if (spray) {
            solid.alpha = (baseAlpha * al).toInt().coerceIn(1, 255)
            for (i in 0 until 14) {
                val a = rnd.nextFloat() * 6.2832f; val d = kotlin.math.sqrt(rnd.nextFloat()) * r
                canvas.drawCircle(x + cos(a) * d, y + sin(a) * d, max(0.5f, r * 0.05f), solid)
            }
            return
        }
        if (dab != null) {
            dabPaint.alpha = (baseAlpha * al).toInt().coerceIn(1, 255)
            canvas.save()
            canvas.translate(x, y)
            canvas.scale(k, k)
            canvas.drawBitmap(dab, -dabSize / 2f, -dabSize / 2f, dabPaint)
            canvas.restore()
        } else {
            solid.alpha = (baseAlpha * al).toInt().coerceIn(1, 255)
            if (square) canvas.drawRect(RectF(x - r, y - r, x + r, y + r), solid) else canvas.drawCircle(x, y, r, solid)
        }
    }

    /** [x], [y] in document coordinates; [p] = stylus pressure 0..1. */
    fun begin(x: Float, y: Float, p: Float = 1f) {
        fx = x; fy = y; press = p
        val l = local(x, y)
        lx = l[0]; ly = l[1]
        stamp(lx, ly)
        nextAt = step
        started = true
    }

    fun move(x: Float, y: Float, p: Float = 1f) {
        if (!started) { begin(x, y, p); return }
        val k = 1f - spec.smooth.coerceIn(0f, 0.95f) * 0.85f
        fx += (x - fx) * k; fy += (y - fy) * k
        val l = local(fx, fy)
        val dx = l[0] - lx; val dy = l[1] - ly
        val len = hypot(dx, dy)
        if (len <= 0f) return
        val p0 = press
        var s = nextAt
        while (s <= len) { press = p0 + (p - p0) * (s / len); stamp(lx + dx * s / len, ly + dy * s / len); s += step }
        press = p
        nextAt = s - len
        lx = l[0]; ly = l[1]
    }

    fun overlay() = ImgRender.Stroke(layer.id, tmp, spec.opacity, erase, clipLocal, layer.alphaLock && !erase)

    /** Merges the stroke into a copy of the bitmap and returns it. */
    fun finish(): Bitmap {
        val nb = src.copy(Bitmap.Config.ARGB_8888, true)
        if (clipLocal != null) {
            val dp = Paint(Paint.FILTER_BITMAP_FLAG); dp.xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
            Canvas(tmp).drawBitmap(clipLocal, null, RectF(0f, 0f, tmp.width.toFloat(), tmp.height.toFloat()), dp)
        }
        val p = Paint(Paint.FILTER_BITMAP_FLAG)
        p.alpha = (spec.opacity * 255f).roundToInt().coerceIn(0, 255)
        if (erase) p.xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
        else if (layer.alphaLock) p.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)
        Canvas(nb).drawBitmap(tmp, 0f, 0f, p)
        release()
        return nb
    }

    fun release() { try { tmp.recycle(); dab?.recycle(); clipLocal?.recycle() } catch (e: Exception) { } }
}

/**
 * Retouch brushes: blur, pixelate, dodge, burn, smudge, clone, healing and red-eye. They edit a working copy of the layer
 * bitmap directly; [finish] returns it as the new bitmap (copy-on-write like [Stroker]).
 */
class PixelStroker(private val layer: Layer, private val doc: Doc, private val spec: BrushSpec, sel: Bitmap?, private val off: FloatArray) {
    private val orig: Bitmap = layer.bmp!!
    private val work: Bitmap = orig.copy(Bitmap.Config.ARGB_8888, true)
    private val inv = Matrix()
    private val clipLocal: Bitmap? = if (sel != null) selectionToLocal(sel, doc, layer) else null
    private val R: Int
    private val step: Float
    private var fx = 0f
    private var fy = 0f
    private var lx = 0f
    private var ly = 0f
    private var nextAt = 0f
    private var started = false
    private var carry: IntArray? = null
    private var press = 1f

    init {
        ImgRender.matrix(layer, doc).invert(inv)
        val sc = max(0.05f, (abs(layer.sx) + abs(layer.sy)) / 2f)
        R = max(2, (spec.size / sc / 2f).roundToInt())
        step = max(1f, R * 0.25f)
    }

    private fun local(x: Float, y: Float): FloatArray { val p = floatArrayOf(x, y); inv.mapPoints(p); return p }

    fun begin(x: Float, y: Float, p: Float = 1f) {
        fx = x; fy = y; press = p
        val l = local(x, y)
        lx = l[0]; ly = l[1]
        dab(lx, ly, x, y)
        nextAt = step
        started = true
    }

    fun move(x: Float, y: Float, p: Float = 1f) {
        if (!started) { begin(x, y, p); return }
        val k = 1f - spec.smooth.coerceIn(0f, 0.95f) * 0.85f
        val ox = fx; val oy = fy
        fx += (x - fx) * k; fy += (y - fy) * k
        val l = local(fx, fy)
        val dx = l[0] - lx; val dy = l[1] - ly
        val len = hypot(dx, dy)
        if (len <= 0f) return
        var s = nextAt
        press = p
        while (s <= len) {
            val t = s / len
            dab(lx + dx * t, ly + dy * t, ox + (fx - ox) * t, oy + (fy - oy) * t)
            s += step
        }
        nextAt = s - len
        lx = l[0]; ly = l[1]
    }

    fun preview() = ImgRender.Stroke(layer.id, null, 1f, false, null, false, work)

    private fun weight(dx: Int, dy: Int, r: Int): Float {
        val d = hypot(dx.toFloat(), dy.toFloat()) / r
        if (d >= 1f) return 0f
        val h = spec.hardness.coerceIn(0f, 0.98f)
        return if (d <= h) 1f else 1f - (d - h) / (1f - h)
    }

    /** One dab at layer position ([cx], [cy]); [dx], [dy] only matter for clone and heal (document position of the dab). */
    private fun dab(cx: Float, cy: Float, dx: Float, dy: Float) {
        val r = if (spec.pressure) max(2, (R * (0.4f + 0.6f * press)).roundToInt()) else R
        val ix = cx.roundToInt(); val iy = cy.roundToInt()
        val x0 = max(0, ix - r); val y0 = max(0, iy - r)
        val x1 = min(work.width - 1, ix + r); val y1 = min(work.height - 1, iy + r)
        if (x1 < x0 || y1 < y0) return
        val w = x1 - x0 + 1; val h = y1 - y0 + 1
        val px = IntArray(w * h)
        work.getPixels(px, 0, w, x0, y0, w, h)
        val str = (spec.opacity * (0.35f + 0.65f * spec.flow)).coerceIn(0.02f, 1f)
        val out = px.copyOf()
        when (spec.type) {
            Brushes.BLUR -> {
                val bl = FxEngine.boxBlur(px, w, h, max(1, r / 5))
                for (j in 0 until h) for (i in 0 until w) {
                    val k = weight(x0 + i - ix, y0 + j - iy, r) * str
                    if (k > 0f) out[j * w + i] = mix(px[j * w + i], (px[j * w + i] and 0xFF000000.toInt()) or (bl[j * w + i] and 0xFFFFFF), k)
                }
            }
            Brushes.PIXELATE -> {
                val bs = max(2, r / 3)
                val gx0 = (x0 / bs) * bs; val gy0 = (y0 / bs) * bs
                var gy = gy0
                while (gy <= y1) {
                    var gx = gx0
                    while (gx <= x1) {
                        val bw = min(bs, work.width - gx); val bh = min(bs, work.height - gy)
                        if (bw > 0 && bh > 0) {
                            val cell = IntArray(bw * bh)
                            work.getPixels(cell, 0, bw, gx, gy, bw, bh)
                            var sa = 0; var sr = 0; var sg = 0; var sb = 0
                            for (c in cell) { sa += c ushr 24; sr += (c shr 16) and 255; sg += (c shr 8) and 255; sb += c and 255 }
                            val m = cell.size
                            val avg = ((sa / m) shl 24) or ((sr / m) shl 16) or ((sg / m) shl 8) or (sb / m)
                            for (yy in max(gy, y0)..min(gy + bh - 1, y1)) for (xx in max(gx, x0)..min(gx + bw - 1, x1)) {
                                val k = weight(xx - ix, yy - iy, r) * str
                                if (k > 0.5f * str) out[(yy - y0) * w + (xx - x0)] = avg
                            }
                        }
                        gx += bs
                    }
                    gy += bs
                }
            }
            Brushes.DODGE, Brushes.BURN -> {
                val dodge = spec.type == Brushes.DODGE
                for (j in 0 until h) for (i in 0 until w) {
                    val k = weight(x0 + i - ix, y0 + j - iy, r) * str * 0.3f
                    if (k <= 0f) continue
                    val c = px[j * w + i]
                    var rr = (c shr 16) and 255; var gg = (c shr 8) and 255; var bb = c and 255
                    if (dodge) { rr += ((255 - rr) * k).toInt(); gg += ((255 - gg) * k).toInt(); bb += ((255 - bb) * k).toInt() }
                    else { rr = (rr * (1f - k)).toInt(); gg = (gg * (1f - k)).toInt(); bb = (bb * (1f - k)).toInt() }
                    out[j * w + i] = (c and 0xFF000000.toInt()) or (rr shl 16) or (gg shl 8) or bb
                }
            }
            Brushes.SMUDGE -> {
                val d = 2 * r + 1
                var cr = carry
                if (cr == null || cr.size != d * d) {
                    cr = IntArray(d * d)
                    for (j in 0 until d) for (i in 0 until d) {
                        val xx = ix - r + i; val yy = iy - r + j
                        cr[j * d + i] = if (xx in 0 until work.width && yy in 0 until work.height) work.getPixel(xx, yy) else 0
                    }
                    carry = cr
                    return
                }
                for (j in 0 until h) for (i in 0 until w) {
                    val xx = x0 + i; val yy = y0 + j
                    val k = weight(xx - ix, yy - iy, r) * str
                    if (k <= 0f) continue
                    val ci = (yy - (iy - r)) * d + (xx - (ix - r))
                    val before = px[j * w + i]
                    out[j * w + i] = mix(before, cr[ci], k)
                    cr[ci] = mix(cr[ci], before, 0.3f * k + 0.05f)
                }
            }
            Brushes.CLONE, Brushes.HEAL -> {
                val sp = local(dx + off[0], dy + off[1])
                val sx = (sp[0]).roundToInt(); val sy = (sp[1]).roundToInt()
                val sw = w; val sh = h
                val srcPx = IntArray(sw * sh)
                for (j in 0 until sh) for (i in 0 until sw) {
                    val xx = sx + (x0 + i - ix); val yy = sy + (y0 + j - iy)
                    srcPx[j * sw + i] = if (xx in 0 until orig.width && yy in 0 until orig.height) orig.getPixel(xx, yy) else 0
                }
                if (spec.type == Brushes.HEAL) {
                    val rr = max(2, r / 3)
                    val sb = FxEngine.boxBlur(srcPx, sw, sh, rr)
                    val db = FxEngine.boxBlur(px, w, h, rr)
                    for (j in 0 until h) for (i in 0 until w) {
                        val k = weight(x0 + i - ix, y0 + j - iy, r) * str
                        if (k <= 0f) continue
                        val s = srcPx[j * w + i]
                        if ((s ushr 24) == 0) continue
                        val a = sb[j * w + i]; val b = db[j * w + i]
                        fun ch(t: Int): Int = (((s shr t) and 255) - ((a shr t) and 255) + ((b shr t) and 255)).coerceIn(0, 255)
                        val healed = (px[j * w + i] and 0xFF000000.toInt()) or (ch(16) shl 16) or (ch(8) shl 8) or ch(0)
                        out[j * w + i] = mix(px[j * w + i], healed, k)
                    }
                } else {
                    for (j in 0 until h) for (i in 0 until w) {
                        val k = weight(x0 + i - ix, y0 + j - iy, r) * str
                        if (k > 0f && (srcPx[j * w + i] ushr 24) != 0) out[j * w + i] = mix(px[j * w + i], srcPx[j * w + i], k)
                    }
                }
            }
            Brushes.REDEYE -> {
                for (j in 0 until h) for (i in 0 until w) {
                    val k = weight(x0 + i - ix, y0 + j - iy, r) * str
                    if (k <= 0f) continue
                    val c = px[j * w + i]
                    val rr = (c shr 16) and 255; val gg = (c shr 8) and 255; val bb = c and 255
                    if (rr > 70 && rr > 1.5f * max(gg, bb)) {
                        val nr = ((gg + bb) / 2f * 0.85f).toInt()
                        out[j * w + i] = mix(c, (c and 0xFF000000.toInt()) or (nr shl 16) or (gg shl 8) or bb, min(1f, k * 1.5f))
                    }
                }
            }
        }
        work.setPixels(out, 0, w, x0, y0, w, h)
    }

    private fun mix(a: Int, b: Int, k: Float): Int {
        val ia = 1f - k
        val aa = ((a ushr 24) * ia + (b ushr 24) * k).toInt()
        val r = (((a shr 16) and 255) * ia + ((b shr 16) and 255) * k).toInt()
        val g = (((a shr 8) and 255) * ia + ((b shr 8) and 255) * k).toInt()
        val bl = ((a and 255) * ia + (b and 255) * k).toInt()
        return (aa.coerceIn(0, 255) shl 24) or (r.coerceIn(0, 255) shl 16) or (g.coerceIn(0, 255) shl 8) or bl.coerceIn(0, 255)
    }

    fun finish(): Bitmap {
        val clip = clipLocal
        if (clip == null) return work
        val full = orig.copy(Bitmap.Config.ARGB_8888, true)
        val rect = RectF(0f, 0f, full.width.toFloat(), full.height.toFloat())
        val m = work.copy(Bitmap.Config.ARGB_8888, true)
        val dstIn = Paint(Paint.FILTER_BITMAP_FLAG); dstIn.xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
        Canvas(m).drawBitmap(clip, null, rect, dstIn)
        val dstOut = Paint(Paint.FILTER_BITMAP_FLAG); dstOut.xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
        val fc = Canvas(full)
        fc.drawBitmap(clip, null, rect, dstOut)
        fc.drawBitmap(m, 0f, 0f, null)
        m.recycle(); work.recycle(); clip.recycle()
        return full
    }

    fun release() { try { work.recycle(); clipLocal?.recycle() } catch (e: Exception) { } }
}

/**
 * Paints on the mask of a layer: [reveal] shows the layer, otherwise it is hidden. The mask is edited directly (live) after a
 * copy was made, so the older history steps keep the old mask.
 */
class MaskStroker(private val layer: Layer, doc: Doc, private val spec: BrushSpec, private val reveal: Boolean) {
    private val orig: Bitmap? = layer.mask
    val mask: Bitmap = layer.mask!!.copy(Bitmap.Config.ALPHA_8, true).also { layer.mask = it }
    fun cancel() { layer.mask = orig }
    private val canvas = Canvas(mask)
    private val inv = Matrix()
    private val radius: Float
    private val step: Float
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var fx = 0f
    private var fy = 0f
    private var lx = 0f
    private var ly = 0f
    private var nextAt = 0f
    private var started = false

    init {
        ImgRender.matrix(layer, doc).invert(inv)
        val sc = max(0.05f, (abs(layer.sx) + abs(layer.sy)) / 2f)
        radius = max(0.5f, spec.size / sc / 2f)
        step = max(0.75f, radius * 2f * 0.12f)
        val a = (spec.flow * spec.opacity * 255f).roundToInt().coerceIn(1, 255)
        val h = spec.hardness.coerceIn(0.01f, 0.97f)
        val c0 = (a shl 24)
        paint.shader = RadialGradient(0f, 0f, radius, intArrayOf(c0, c0, 0), floatArrayOf(0f, h, 1f), Shader.TileMode.CLAMP)
        if (!reveal) paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
    }

    private fun local(x: Float, y: Float): FloatArray { val p = floatArrayOf(x, y); inv.mapPoints(p); return p }

    private fun stamp(x: Float, y: Float) {
        canvas.save(); canvas.translate(x, y); canvas.drawCircle(0f, 0f, radius, paint); canvas.restore()
    }

    fun begin(x: Float, y: Float) {
        fx = x; fy = y
        val l = local(x, y); lx = l[0]; ly = l[1]
        stamp(lx, ly); nextAt = step; started = true
    }

    fun move(x: Float, y: Float) {
        if (!started) { begin(x, y); return }
        val k = 1f - spec.smooth.coerceIn(0f, 0.95f) * 0.85f
        fx += (x - fx) * k; fy += (y - fy) * k
        val l = local(fx, fy)
        val dx = l[0] - lx; val dy = l[1] - ly
        val len = hypot(dx, dy)
        if (len <= 0f) return
        var s = nextAt
        while (s <= len) { stamp(lx + dx * s / len, ly + dy * s / len); s += step }
        nextAt = s - len
        lx = l[0]; ly = l[1]
    }
}
