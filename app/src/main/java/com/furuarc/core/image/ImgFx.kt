package com.furuarc.core.image

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import org.json.JSONArray
import org.json.JSONObject

/**
 * Non-destructive effects of one bitmap layer: adjustments, levels, curves, HSL, colour balance and one filter.
 * The original pixels are never touched; [FxEngine] renders the result when the layer is drawn.
 */
class Fx {
    var brightness = 0f
    var contrast = 0f
    var saturation = 0f
    var exposure = 0f
    var temperature = 0f
    var tint = 0f
    var highlights = 0f
    var shadows = 0f
    var vibrance = 0f
    var sharpness = 0f
    var clarity = 0f
    var vignette = 0f
    var fade = 0f
    var hue = 0f
    /** levels: input black, input white, gamma, output black, output white (all 0..1, gamma 0.2..4) */
    var lv = floatArrayOf(0f, 1f, 1f, 0f, 1f)
    /** curves: 0 = RGB, 1 = red, 2 = green, 3 = blue; flat x,y pairs in 0..1, null = straight line */
    var curves = arrayOfNulls<FloatArray>(4)
    /** 8 colour bands (red, orange, yellow, green, aqua, blue, purple, magenta) x (hue, saturation, luminance), -100..100 */
    var hsl = FloatArray(24)
    /** shadows / midtones / highlights x (cyan-red, magenta-green, yellow-blue), -100..100 */
    var bal = FloatArray(9)
    /** filter id (see [FILTERS]) and its strength 0..1 */
    var filter = 0
    var intensity = 1f

    fun copy(): Fx {
        val f = Fx()
        f.brightness = brightness; f.contrast = contrast; f.saturation = saturation; f.exposure = exposure; f.temperature = temperature
        f.tint = tint; f.highlights = highlights; f.shadows = shadows; f.vibrance = vibrance; f.sharpness = sharpness; f.clarity = clarity
        f.vignette = vignette; f.fade = fade; f.hue = hue
        f.lv = lv.copyOf(); f.hsl = hsl.copyOf(); f.bal = bal.copyOf()
        for (i in 0 until 4) f.curves[i] = curves[i]?.copyOf()
        f.filter = filter; f.intensity = intensity
        return f
    }

    val levelsOn get() = lv[0] != 0f || lv[1] != 1f || lv[2] != 1f || lv[3] != 0f || lv[4] != 1f
    val hslOn get() = hsl.any { it != 0f }
    val balOn get() = bal.any { it != 0f }
    val curvesOn get() = curves.any { it != null }

    val isIdentity: Boolean
        get() = brightness == 0f && contrast == 0f && saturation == 0f && exposure == 0f && temperature == 0f && tint == 0f &&
            highlights == 0f && shadows == 0f && vibrance == 0f && sharpness == 0f && clarity == 0f && vignette == 0f && fade == 0f &&
            hue == 0f && !levelsOn && !hslOn && !balOn && !curvesOn && (filter == 0 || intensity <= 0f)

    fun toJson(): JSONObject {
        val o = JSONObject()
        o.put("b", brightness.toDouble()).put("c", contrast.toDouble()).put("s", saturation.toDouble()).put("e", exposure.toDouble())
            .put("t", temperature.toDouble()).put("ti", tint.toDouble()).put("h", highlights.toDouble()).put("sh", shadows.toDouble())
            .put("v", vibrance.toDouble()).put("sp", sharpness.toDouble()).put("cl", clarity.toDouble()).put("vg", vignette.toDouble())
            .put("f", fade.toDouble()).put("hu", hue.toDouble()).put("fi", filter).put("in", intensity.toDouble())
        o.put("lv", JSONArray(lv.map { it.toDouble() })).put("hsl", JSONArray(hsl.map { it.toDouble() })).put("bal", JSONArray(bal.map { it.toDouble() }))
        val cj = JSONArray()
        for (i in 0 until 4) cj.put(curves[i]?.let { a -> JSONArray(a.map { it.toDouble() }) } ?: JSONArray())
        o.put("cv", cj)
        return o
    }

    companion object {
        const val F_COUNT = 19
        /** group of every filter: 0 basic, 1 portrait, 2 film, 3 artistic, 4 blur, 5 detail */
        val FILTER_GROUP = intArrayOf(0, 0, 0, 0, 0, 1, 1, 1, 2, 2, 2, 3, 3, 3, 4, 4, 4, 5, 5)
        val FILTERS = F_COUNT

        fun fromJson(o: JSONObject): Fx {
            val f = Fx()
            f.brightness = o.optDouble("b").toFloat().ok(); f.contrast = o.optDouble("c").toFloat().ok(); f.saturation = o.optDouble("s").toFloat().ok()
            f.exposure = o.optDouble("e").toFloat().ok(); f.temperature = o.optDouble("t").toFloat().ok(); f.tint = o.optDouble("ti").toFloat().ok()
            f.highlights = o.optDouble("h").toFloat().ok(); f.shadows = o.optDouble("sh").toFloat().ok(); f.vibrance = o.optDouble("v").toFloat().ok()
            f.sharpness = o.optDouble("sp").toFloat().ok(); f.clarity = o.optDouble("cl").toFloat().ok(); f.vignette = o.optDouble("vg").toFloat().ok()
            f.fade = o.optDouble("f").toFloat().ok(); f.hue = o.optDouble("hu").toFloat().ok()
            f.filter = o.optInt("fi", 0); f.intensity = o.optDouble("in", 1.0).toFloat()
            o.optJSONArray("lv")?.let { a -> if (a.length() == 5) for (i in 0 until 5) f.lv[i] = a.optDouble(i).toFloat() }
            o.optJSONArray("hsl")?.let { a -> if (a.length() == 24) for (i in 0 until 24) f.hsl[i] = a.optDouble(i).toFloat() }
            o.optJSONArray("bal")?.let { a -> if (a.length() == 9) for (i in 0 until 9) f.bal[i] = a.optDouble(i).toFloat() }
            o.optJSONArray("cv")?.let { a ->
                for (i in 0 until min(4, a.length())) {
                    val p = a.optJSONArray(i) ?: continue
                    if (p.length() >= 4) f.curves[i] = FloatArray(p.length()) { p.optDouble(it).toFloat() }
                }
            }
            return f
        }

        private fun Float.ok() = if (isNaN()) 0f else this
    }
}

object FxEngine {
    private val CENTERS = floatArrayOf(0f, 30f, 60f, 120f, 180f, 240f, 280f, 320f)

    private fun clamp01(v: Float) = if (v < 0f) 0f else if (v > 1f) 1f else v

    /** Monotone-ish curve through the points as a 256 entry table. */
    fun curveLut(pts: FloatArray?): FloatArray {
        val out = FloatArray(256) { it / 255f }
        if (pts == null || pts.size < 4) return out
        val n = pts.size / 2
        val xs = FloatArray(n) { pts[it * 2] }; val ys = FloatArray(n) { pts[it * 2 + 1] }
        // sort by x
        val ord = (0 until n).sortedBy { xs[it] }
        val x = FloatArray(n) { xs[ord[it]] }; val y = FloatArray(n) { ys[ord[it]] }
        val d = FloatArray(n - 1) { (y[it + 1] - y[it]) / max(1e-4f, x[it + 1] - x[it]) }
        val m = FloatArray(n)
        m[0] = d[0]; m[n - 1] = d[n - 2]
        for (i in 1 until n - 1) m[i] = if (d[i - 1] * d[i] <= 0f) 0f else (d[i - 1] + d[i]) / 2f
        for (i in 0 until n - 1) {
            if (d[i] == 0f) { m[i] = 0f; m[i + 1] = 0f } else {
                val a = m[i] / d[i]; val b = m[i + 1] / d[i]
                val s = a * a + b * b
                if (s > 9f) { val t = 3f / kotlin.math.sqrt(s); m[i] = t * a * d[i]; m[i + 1] = t * b * d[i] }
            }
        }
        for (k in 0 until 256) {
            val v = k / 255f
            var r: Float
            if (v <= x[0]) r = y[0] else if (v >= x[n - 1]) r = y[n - 1] else {
                var i = 0
                while (i < n - 2 && v > x[i + 1]) i++
                val h = max(1e-4f, x[i + 1] - x[i]); val t = (v - x[i]) / h
                val t2 = t * t; val t3 = t2 * t
                r = (2 * t3 - 3 * t2 + 1) * y[i] + (t3 - 2 * t2 + t) * h * m[i] + (-2 * t3 + 3 * t2) * y[i + 1] + (t3 - t2) * h * m[i + 1]
            }
            out[k] = clamp01(r)
        }
        return out
    }

    private fun channelLut(fx: Fx, ch: Int, master: FloatArray, own: FloatArray): IntArray {
        val out = IntArray(256)
        val ex = 2f.pow(fx.exposure / 100f * 1.5f)
        val t = fx.temperature / 100f
        val ti = fx.tint / 100f
        val gain = when (ch) { 0 -> 1f + t * 0.25f - ti * 0.05f; 1 -> 1f - ti * 0.2f; else -> 1f - t * 0.25f - ti * 0.05f }
        val inB = fx.lv[0]; val inW = max(inB + 0.01f, fx.lv[1]); val gm = fx.lv[2].coerceIn(0.2f, 4f); val oB = fx.lv[3]; val oW = fx.lv[4]
        val k = if (fx.contrast >= 0f) 1f + fx.contrast / 100f * 1.6f else 1f + fx.contrast / 100f * 0.9f
        val sh = fx.shadows / 100f; val hl = fx.highlights / 100f
        val fd = fx.fade / 100f * 0.22f
        for (i in 0 until 256) {
            var v = i / 255f
            v *= ex * gain
            v = clamp01(v)
            if (fx.levelsOn) {
                v = clamp01((v - inB) / (inW - inB))
                v = v.pow(1f / gm)
                v = oB + v * (oW - oB)
            }
            v += fx.brightness / 100f * 0.4f
            v = (v - 0.5f) * k + 0.5f
            v = clamp01(v)
            if (sh != 0f) v += sh * 0.3f * (1f - v) * (1f - v)
            if (hl != 0f) v += hl * 0.3f * v * v
            if (fx.balOn) {
                val ws = (1f - v) * (1f - v); val wm = 4f * v * (1f - v); val wh = v * v
                v += (fx.bal[ch] * ws + fx.bal[3 + ch] * wm + fx.bal[6 + ch] * wh) / 100f * 0.22f
            }
            v = clamp01(v)
            val idx = (v * 255f).roundToInt()
            v = own[(master[idx] * 255f).roundToInt()]
            if (fd > 0f) v = fd + v * (1f - fd)
            out[i] = (clamp01(v) * 255f).roundToInt()
        }
        return out
    }

    /** Renders the effects of [fx] on [src]. [side] > 0 scales the picture down first so its longest side is at most [side]. */
    fun process(src: Bitmap, fx: Fx, side: Int): Bitmap {
        var base = src
        var scaled = false
        if (side > 0 && max(src.width, src.height) > side) {
            val f = side / max(src.width, src.height).toFloat()
            base = Bitmap.createScaledBitmap(src, max(1, (src.width * f).roundToInt()), max(1, (src.height * f).roundToInt()), true)
            scaled = true
        }
        val w = base.width; val h = base.height
        val px = IntArray(w * h)
        base.getPixels(px, 0, w, 0, 0, w, h)
        if (scaled) base.recycle()
        run(px, w, h, fx)
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(px, 0, w, 0, 0, w, h)
        return out
    }

    private fun run(px: IntArray, w: Int, h: Int, fx: Fx) {
        val master = curveLut(fx.curves[0])
        val lr = channelLut(fx, 0, master, curveLut(fx.curves[1]))
        val lg = channelLut(fx, 1, master, curveLut(fx.curves[2]))
        val lb = channelLut(fx, 2, master, curveLut(fx.curves[3]))
        val doHsv = fx.hue != 0f || fx.saturation != 0f || fx.vibrance != 0f || fx.hslOn
        val sat = 1f + fx.saturation / 100f
        val vib = fx.vibrance / 100f
        val hsv = FloatArray(3)
        val n = w * h
        for (i in 0 until n) {
            val c = px[i]
            val a = c ushr 24
            if (a == 0) continue
            var r = lr[(c shr 16) and 255]; var g = lg[(c shr 8) and 255]; var b = lb[c and 255]
            if (doHsv) {
                rgbToHsv(r, g, b, hsv)
                var hh = hsv[0]; var ss = hsv[1]; var vv = hsv[2]
                if (fx.hue != 0f) hh = (hh + fx.hue + 360f) % 360f
                if (fx.hslOn) {
                    // interpolate between the two nearest bands
                    var bi = 7
                    for (k in 0 until 8) if (hh >= CENTERS[k]) bi = k
                    val nx = (bi + 1) % 8
                    val c0 = CENTERS[bi]; val c1 = if (nx == 0) 360f else CENTERS[nx]
                    val tt = ((hh - c0) / max(1f, c1 - c0)).coerceIn(0f, 1f)
                    val dh = fx.hsl[bi * 3] * (1f - tt) + fx.hsl[nx * 3] * tt
                    val ds = fx.hsl[bi * 3 + 1] * (1f - tt) + fx.hsl[nx * 3 + 1] * tt
                    val dl = fx.hsl[bi * 3 + 2] * (1f - tt) + fx.hsl[nx * 3 + 2] * tt
                    hh = (hh + dh * 0.3f + 360f) % 360f
                    ss *= 1f + ds / 100f
                    vv *= 1f + dl / 100f * 0.5f
                }
                ss *= sat
                if (vib != 0f) ss += vib * (1f - ss) * ss * 1.6f + vib * 0.0f
                hsv[0] = hh; hsv[1] = clamp01(ss); hsv[2] = clamp01(vv)
                val rgb = hsvToRgb(hsv)
                r = rgb shr 16 and 255; g = rgb shr 8 and 255; b = rgb and 255
            }
            px[i] = (a shl 24) or (r shl 16) or (g shl 8) or b
        }
        val big = max(w, h)
        if (fx.clarity != 0f) unsharp(px, w, h, max(3, big / 40), fx.clarity / 100f * 0.9f, true)
        if (fx.sharpness > 0f) unsharp(px, w, h, max(1, big / 700), fx.sharpness / 100f * 2.2f, false)
        if (fx.filter != 0 && fx.intensity > 0f) applyFilter(px, w, h, fx.filter, fx.intensity)
        if (fx.vignette != 0f) vignette(px, w, h, fx.vignette / 100f)
    }

    private fun vignette(px: IntArray, w: Int, h: Int, amt: Float) {
        val cx = w / 2f; val cy = h / 2f
        val md = hypot(cx, cy)
        for (y in 0 until h) for (x in 0 until w) {
            val i = y * w + x
            val c = px[i]
            val a = c ushr 24
            if (a == 0) continue
            val d = hypot(x - cx, y - cy) / md
            val f = ((d - 0.35f) / 0.65f).coerceIn(0f, 1f)
            val k = f * f * abs(amt)
            var r = (c shr 16) and 255; var g = (c shr 8) and 255; var b = c and 255
            if (amt < 0f) { r = (r * (1f - k)).toInt(); g = (g * (1f - k)).toInt(); b = (b * (1f - k)).toInt() }
            else { r += ((255 - r) * k).toInt(); g += ((255 - g) * k).toInt(); b += ((255 - b) * k).toInt() }
            px[i] = (a shl 24) or (r.coerceIn(0, 255) shl 16) or (g.coerceIn(0, 255) shl 8) or b.coerceIn(0, 255)
        }
    }

    private fun rgbToHsv(r: Int, g: Int, b: Int, out: FloatArray) {
        val mx = max(r, max(g, b)); val mn = min(r, min(g, b))
        val d = (mx - mn).toFloat()
        var hh = 0f
        if (d > 0f) {
            hh = when (mx) {
                r -> ((g - b) / d) % 6f
                g -> (b - r) / d + 2f
                else -> (r - g) / d + 4f
            } * 60f
            if (hh < 0f) hh += 360f
        }
        out[0] = hh; out[1] = if (mx == 0) 0f else d / mx; out[2] = mx / 255f
    }

    private fun hsvToRgb(hsv: FloatArray): Int {
        val h = hsv[0] / 60f; val s = hsv[1]; val v = hsv[2]
        val i = h.toInt() % 6
        val f = h - h.toInt()
        val p = v * (1f - s); val q = v * (1f - f * s); val t = v * (1f - (1f - f) * s)
        val (r, g, b) = when (i) {
            0 -> Triple(v, t, p); 1 -> Triple(q, v, p); 2 -> Triple(p, v, t); 3 -> Triple(p, q, v); 4 -> Triple(t, p, v); else -> Triple(v, p, q)
        }
        return ((r * 255f + 0.5f).toInt().coerceIn(0, 255) shl 16) or ((g * 255f + 0.5f).toInt().coerceIn(0, 255) shl 8) or (b * 255f + 0.5f).toInt().coerceIn(0, 255)
    }

    /** Box blur of the colour channels (alpha is dropped). */
    fun boxBlur(src: IntArray, w: Int, h: Int, r: Int): IntArray {
        if (r < 1) return src.copyOf()
        val tmp = IntArray(w * h); val out = IntArray(w * h)
        val n = (2 * r + 1)
        for (y in 0 until h) {
            val row = y * w
            var sr = 0; var sg = 0; var sb = 0
            for (k in -r..r) { val c = src[row + min(w - 1, max(0, k))]; sr += (c shr 16) and 255; sg += (c shr 8) and 255; sb += c and 255 }
            for (x in 0 until w) {
                tmp[row + x] = ((sr / n) shl 16) or ((sg / n) shl 8) or (sb / n)
                val a = src[row + min(w - 1, x + r + 1)]; val d = src[row + max(0, x - r)]
                sr += ((a shr 16) and 255) - ((d shr 16) and 255); sg += ((a shr 8) and 255) - ((d shr 8) and 255); sb += (a and 255) - (d and 255)
            }
        }
        for (x in 0 until w) {
            var sr = 0; var sg = 0; var sb = 0
            for (k in -r..r) { val c = tmp[min(h - 1, max(0, k)) * w + x]; sr += (c shr 16) and 255; sg += (c shr 8) and 255; sb += c and 255 }
            for (y in 0 until h) {
                out[y * w + x] = ((sr / n) shl 16) or ((sg / n) shl 8) or (sb / n)
                val a = tmp[min(h - 1, y + r + 1) * w + x]; val d = tmp[max(0, y - r) * w + x]
                sr += ((a shr 16) and 255) - ((d shr 16) and 255); sg += ((a shr 8) and 255) - ((d shr 8) and 255); sb += (a and 255) - (d and 255)
            }
        }
        return out
    }

    private fun gauss(src: IntArray, w: Int, h: Int, r: Int): IntArray {
        var cur = boxBlur(src, w, h, r)
        cur = boxBlur(cur, w, h, r)
        return cur
    }

    private fun unsharp(px: IntArray, w: Int, h: Int, r: Int, amt: Float, midOnly: Boolean) {
        val bl = gauss(px, w, h, r)
        for (i in 0 until w * h) {
            val c = px[i]; val a = c ushr 24
            if (a == 0) continue
            val b = bl[i]
            var k = amt
            if (midOnly) {
                val l = (((c shr 16) and 255) * 0.3f + ((c shr 8) and 255) * 0.59f + (c and 255) * 0.11f) / 255f
                k *= 4f * l * (1f - l)
            }
            val r0 = (c shr 16) and 255; val g0 = (c shr 8) and 255; val b0 = c and 255
            val r1 = (r0 + k * (r0 - ((b shr 16) and 255))).toInt().coerceIn(0, 255)
            val g1 = (g0 + k * (g0 - ((b shr 8) and 255))).toInt().coerceIn(0, 255)
            val b1 = (b0 + k * (b0 - (b and 255))).toInt().coerceIn(0, 255)
            px[i] = (a shl 24) or (r1 shl 16) or (g1 shl 8) or b1
        }
    }

    private fun lum(c: Int) = (((c shr 16) and 255) * 0.299f + ((c shr 8) and 255) * 0.587f + (c and 255) * 0.114f)

    private fun applyFilter(px: IntArray, w: Int, h: Int, id: Int, k: Float) {
        val n = w * h
        val big = max(w, h)
        val res = px.copyOf()
        fun put(i: Int, r: Float, g: Float, b: Float) {
            res[i] = (px[i] and 0xFF000000.toInt()) or (r.toInt().coerceIn(0, 255) shl 16) or (g.toInt().coerceIn(0, 255) shl 8) or b.toInt().coerceIn(0, 255)
        }
        when (id) {
            1 -> for (i in 0 until n) { val l = lum(px[i]); put(i, l, l, l) }
            2 -> for (i in 0 until n) {
                val c = px[i]; val r = ((c shr 16) and 255).toFloat(); val g = ((c shr 8) and 255).toFloat(); val b = (c and 255).toFloat()
                put(i, r * 0.393f + g * 0.769f + b * 0.189f, r * 0.349f + g * 0.686f + b * 0.168f, r * 0.272f + g * 0.534f + b * 0.131f)
            }
            3 -> for (i in 0 until n) { val c = px[i]; put(i, ((c shr 16) and 255) * 1.10f + 8f, ((c shr 8) and 255) * 1.02f + 2f, (c and 255) * 0.88f) }
            4 -> for (i in 0 until n) { val c = px[i]; put(i, ((c shr 16) and 255) * 0.9f, ((c shr 8) and 255) * 1.0f + 2f, (c and 255) * 1.12f + 8f) }
            5 -> {
                val bl = gauss(px, w, h, max(2, big / 200))
                for (i in 0 until n) {
                    val c = px[i]; val d = bl[i]
                    put(i, (((c shr 16) and 255) + ((d shr 16) and 255)) * 0.5f * 1.04f + 4f, (((c shr 8) and 255) + ((d shr 8) and 255)) * 0.5f * 1.04f + 4f, ((c and 255) + (d and 255)) * 0.5f * 1.04f + 4f)
                }
            }
            6 -> {
                val bl = gauss(px, w, h, max(3, big / 60))
                for (i in 0 until n) {
                    val c = px[i]; val d = bl[i]
                    val r = ((c shr 16) and 255) / 255f; val g = ((c shr 8) and 255) / 255f; val b = (c and 255) / 255f
                    val dr = ((d shr 16) and 255) / 255f * 0.8f; val dg = ((d shr 8) and 255) / 255f * 0.8f; val db = (d and 255) / 255f * 0.8f
                    put(i, (1f - (1f - r) * (1f - dr)) * 255f, (1f - (1f - g) * (1f - dg)) * 255f, (1f - (1f - b) * (1f - db)) * 255f)
                }
            }
            7 -> for (i in 0 until n) {
                val c = px[i]; val r = ((c shr 16) and 255).toFloat(); val g = ((c shr 8) and 255).toFloat(); val b = (c and 255).toFloat()
                val l = lum(c)
                fun f(v: Float) = ((l + (v - l) * 1.15f) - 128f) * 1.07f + 128f
                put(i, f(r), f(g), f(b))
            }
            8 -> {
                val rnd = java.util.Random(7)
                for (i in 0 until n) {
                    val nz = (rnd.nextGaussian() * 22.0).toFloat()
                    val c = px[i]
                    put(i, ((c shr 16) and 255) + nz, ((c shr 8) and 255) + nz, (c and 255) + nz)
                }
            }
            9 -> for (i in 0 until n) {
                val c = px[i]; val r = ((c shr 16) and 255).toFloat(); val g = ((c shr 8) and 255).toFloat(); val b = (c and 255).toFloat()
                var sr = r * 0.393f + g * 0.769f + b * 0.189f; var sg = r * 0.349f + g * 0.686f + b * 0.168f; var sb = r * 0.272f + g * 0.534f + b * 0.131f
                sr = r * 0.4f + sr * 0.6f; sg = g * 0.4f + sg * 0.6f; sb = b * 0.4f + sb * 0.6f
                put(i, 28f + sr * 0.89f, 22f + sg * 0.89f, 24f + sb * 0.86f)
            }
            10 -> for (i in 0 until n) {
                val c = px[i]; val l = lum(c)
                fun f(v: Float) = 34f + (l + (v - l) * 0.7f) * 0.87f
                put(i, f(((c shr 16) and 255).toFloat()), f(((c shr 8) and 255).toFloat()), f((c and 255).toFloat()))
            }
            11 -> {
                val gray = IntArray(n) { val l = lum(px[it]).toInt(); 255 shl 24 or (l shl 16) or (l shl 8) or l }
                val inv = IntArray(n) { val l = 255 - (gray[it] and 255); 255 shl 24 or (l shl 16) or (l shl 8) or l }
                val bl = gauss(inv, w, h, max(2, big / 120))
                for (i in 0 until n) {
                    val g = (gray[i] and 255).toFloat(); val d = (bl[i] and 255).toFloat()
                    val v = min(255f, g * 255f / max(1f, 255f - d))
                    put(i, v, v, v)
                }
            }
            12 -> for (i in 0 until n) {
                val c = px[i]
                fun f(v: Int) = (Math.round(v / 255f * 4f) / 4f) * 255f
                put(i, f((c shr 16) and 255), f((c shr 8) and 255), f(c and 255))
            }
            13 -> {
                val bl = gauss(px, w, h, max(1, big / 300))
                for (i in 0 until n) {
                    val c = bl[i]
                    fun f(v: Int) = (Math.round(v / 255f * 5f) / 5f) * 255f
                    var r = f((c shr 16) and 255); var g = f((c shr 8) and 255); var b = f(c and 255)
                    val x = i % w; val y = i / w
                    if (x < w - 1 && y < h - 1) {
                        val e = abs(lum(px[i]) - lum(px[i + 1])) + abs(lum(px[i]) - lum(px[i + w]))
                        if (e > 38f) { r *= 0.25f; g *= 0.25f; b *= 0.25f }
                    }
                    put(i, r, g, b)
                }
            }
            14 -> { val bl = gauss(px, w, h, max(2, big / 90)); for (i in 0 until n) put(i, ((bl[i] shr 16) and 255).toFloat(), ((bl[i] shr 8) and 255).toFloat(), (bl[i] and 255).toFloat()) }
            15 -> {
                val taps = 15
                val len = max(6f, big / 22f)
                val ang = Math.toRadians(0.0)
                val dx = cos(ang).toFloat() * len / taps; val dy = sin(ang).toFloat() * len / taps
                for (y in 0 until h) for (x in 0 until w) {
                    var sr = 0; var sg = 0; var sb = 0
                    for (t in 0 until taps) {
                        val xx = (x + dx * (t - taps / 2)).toInt().coerceIn(0, w - 1); val yy = (y + dy * (t - taps / 2)).toInt().coerceIn(0, h - 1)
                        val c = px[yy * w + xx]; sr += (c shr 16) and 255; sg += (c shr 8) and 255; sb += c and 255
                    }
                    put(y * w + x, (sr / taps).toFloat(), (sg / taps).toFloat(), (sb / taps).toFloat())
                }
            }
            16 -> {
                val bl = gauss(px, w, h, max(3, big / 50))
                val cx = w / 2f; val cy = h / 2f; val md = hypot(cx, cy)
                for (y in 0 until h) for (x in 0 until w) {
                    val i = y * w + x
                    val t = ((hypot(x - cx, y - cy) / md - 0.25f) / 0.6f).coerceIn(0f, 1f)
                    val c = px[i]; val d = bl[i]
                    put(i, ((c shr 16) and 255) * (1f - t) + ((d shr 16) and 255) * t, ((c shr 8) and 255) * (1f - t) + ((d shr 8) and 255) * t, (c and 255) * (1f - t) + (d and 255) * t)
                }
            }
            17 -> { val bl = gauss(px, w, h, max(1, big / 700)); for (i in 0 until n) {
                val c = px[i]; val d = bl[i]
                put(i, ((c shr 16) and 255) + 1.8f * (((c shr 16) and 255) - ((d shr 16) and 255)), ((c shr 8) and 255) + 1.8f * (((c shr 8) and 255) - ((d shr 8) and 255)), (c and 255) + 1.8f * ((c and 255) - (d and 255)))
            } }
            18 -> { val bl = gauss(px, w, h, max(3, big / 40)); for (i in 0 until n) {
                val c = px[i]; val d = bl[i]
                val l = lum(c) / 255f; val m = 4f * l * (1f - l) * 0.9f
                put(i, ((c shr 16) and 255) + m * (((c shr 16) and 255) - ((d shr 16) and 255)), ((c shr 8) and 255) + m * (((c shr 8) and 255) - ((d shr 8) and 255)), (c and 255) + m * ((c and 255) - (d and 255)))
            } }
        }
        for (i in 0 until n) {
            if ((px[i] ushr 24) == 0) continue
            val a = px[i]; val b = res[i]
            val r = (((a shr 16) and 255) * (1f - k) + ((b shr 16) and 255) * k).toInt()
            val g = (((a shr 8) and 255) * (1f - k) + ((b shr 8) and 255) * k).toInt()
            val bb = ((a and 255) * (1f - k) + (b and 255) * k).toInt()
            px[i] = (a and 0xFF000000.toInt()) or (r shl 16) or (g shl 8) or bb
        }
    }
}

/** Keeps rendered previews of layer effects; they are computed on a background thread (latest request wins). */
object FxCache {
    @Volatile var onReady: (() -> Unit)? = null
    /** longest side of the previews: small while a slider is being dragged */
    @Volatile var side = 1536

    private val cache = LinkedHashMap<String, Bitmap>(16, 0.75f, true)
    private var bytes = 0L
    private val latest = HashMap<Long, Bitmap>()
    private val wanted = ConcurrentHashMap<Long, String>()
    private val ex = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private const val LIMIT = 72L * 1024 * 1024

    @Synchronized
    fun get(layerId: Long, src: Bitmap, fx: Fx): Bitmap? {
        val s = side
        val key = "${System.identityHashCode(src)}|${src.width}x${src.height}|$s|${fx.toJson()}"
        cache[key]?.let { return it }
        if (wanted[layerId] != key) {
            wanted[layerId] = key
            val fc = fx.copy()
            ex.execute { work(layerId, key, src, fc, s) }
        }
        return latest[layerId]
    }

    private fun work(layerId: Long, key: String, src: Bitmap, fx: Fx, s: Int) {
        if (wanted[layerId] != key) return
        try {
            val out = FxEngine.process(src, fx, s)
            synchronized(this) {
                cache[key] = out; bytes += out.byteCount
                latest[layerId] = out
                while (bytes > LIMIT && cache.size > 1) {
                    val it = cache.entries.iterator(); val e = it.next()
                    bytes -= e.value.byteCount; it.remove()
                }
            }
        } catch (t: Throwable) { }
        wanted.remove(layerId, key)
        main.post { onReady?.invoke() }
    }

    @Synchronized
    fun clear() { cache.clear(); latest.clear(); bytes = 0L; wanted.clear() }
}
