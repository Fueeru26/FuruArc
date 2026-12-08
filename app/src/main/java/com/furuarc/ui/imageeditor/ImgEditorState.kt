package com.furuarc.ui.imageeditor

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Path
import android.graphics.RectF
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import com.furuarc.core.image.BrushSpec
import com.furuarc.core.image.Brushes
import com.furuarc.core.image.Doc
import com.furuarc.core.image.Fx
import com.furuarc.core.image.FxCache
import com.furuarc.core.image.ImgAssets
import com.furuarc.core.image.ImgClip
import com.furuarc.core.image.ImgExport
import com.furuarc.core.image.ImgRender
import com.furuarc.core.image.ImgSelOps
import com.furuarc.core.image.ImgStore
import com.furuarc.core.image.LKind
import com.furuarc.core.image.Layer
import com.furuarc.core.image.MaskStroker
import com.furuarc.core.image.PixelStroker
import com.furuarc.core.image.Sel
import com.furuarc.core.image.Stroker
import com.furuarc.i18n.*
import com.furuarc.i18n.ImageEditStr
import com.furuarc.i18n.addMask
import com.furuarc.i18n.clipEmpty
import com.furuarc.i18n.copyL
import com.furuarc.i18n.deletePreset
import com.furuarc.i18n.intensity
import com.furuarc.i18n.layerFrame
import com.furuarc.i18n.layerGradient
import com.furuarc.i18n.layerGroup
import com.furuarc.i18n.layerPasted
import com.furuarc.i18n.layerPattern
import com.furuarc.i18n.layerSticker
import com.furuarc.i18n.maskReveal
import com.furuarc.i18n.noSelection
import com.furuarc.i18n.patternNames
import com.furuarc.i18n.r
import com.furuarc.i18n.retouchNeed
import com.furuarc.i18n.savePreset
import com.furuarc.i18n.selAll
import com.furuarc.i18n.selFeather
import com.furuarc.i18n.selGrow
import com.furuarc.i18n.selInvert
import com.furuarc.i18n.selNeedBitmap
import com.furuarc.i18n.selNone
import com.furuarc.i18n.selToMask
import com.furuarc.i18n.sourceSet
import com.furuarc.i18n.x
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

internal enum class ETool { SELECT, DRAW, TEXT, SHAPE, CROP, PIPET, ADJUST, FILTER, SELECTION, ASSETS }

/** The document that is open in the editor (null = the home page of the Image Editor is shown). */
object ImgSession {
    var doc by mutableStateOf<Doc?>(null)
    internal var backHook: (() -> Boolean)? = null

    fun close(ctx: Context) {
        doc?.let { ImgStore.save(ctx, it) }
        doc = null
        backHook = null
    }

    /** Hardware Back: returns true when the screen itself may be left. */
    fun tryExit(ctx: Context): Boolean {
        if (backHook?.invoke() == true) return false
        if (doc != null) { close(ctx); return false }
        return true
    }
}

/** State and touch logic of one open document. */
internal class EdState(val doc: Doc, val ctx: Context, val e: ImageEditStr, val density: Float) {
    var tool by mutableStateOf(ETool.SELECT)
    private var prevTool = ETool.DRAW
    val brush = BrushSpec()
    var brushRev by mutableStateOf(0)

    var scale by mutableStateOf(1f)
    var ox by mutableStateOf(0f)
    var oy by mutableStateOf(0f)
    var viewW = 0
    var viewH = 0
    private var fitted = false

    var stroker: Stroker? = null
    var strokeTick by mutableStateOf(0)
    var cursor by mutableStateOf<Offset?>(null)
    var sizePreview by mutableStateOf(false)
    var guideX by mutableStateOf<Float?>(null)
    var guideY by mutableStateOf<Float?>(null)
    var showGrid by mutableStateOf(false)
    var snap by mutableStateOf(true)

    /** 0 none, 1 layers, 2 more, 3 history */
    var sheet by mutableStateOf(0)

    // dialogs
    var textDlg by mutableStateOf(false)
    var exportDlg by mutableStateOf(false)
    var renameDlg by mutableStateOf(false)
    var canvasDlg by mutableStateOf(0)
    var colorDlg by mutableStateOf(0)
    var flattenDlg by mutableStateOf(false)
    var layerRename by mutableStateOf<Long?>(null)

    // crop
    var cL by mutableStateOf(0f)
    var cT by mutableStateOf(0f)
    var cR by mutableStateOf(0f)
    var cB by mutableStateOf(0f)
    var cropRatio by mutableStateOf(0)

    // ----- selection, masks, retouch, effects
    var sel by mutableStateOf<Sel?>(null)
    /** 0 rectangle, 1 ellipse, 2 lasso */
    var selShape by mutableStateOf(0)
    /** 0 replace, 1 add, 2 subtract */
    var selMode by mutableStateOf(0)
    var selDrag by mutableStateOf(0)
    var selA by mutableStateOf(Offset.Zero)
    var selB by mutableStateOf(Offset.Zero)
    private val lasso = ArrayList<Offset>()
    var multiMode by mutableStateOf(false)
    val multi = mutableStateListOf<Long>()
    var maskEdit by mutableStateOf(false)
    var maskReveal by mutableStateOf(true)
    var cloneSet by mutableStateOf(false)
    var cloneSrc by mutableStateOf<Offset?>(null)
    private var cloneHas = false
    val cloneOff = FloatArray(2)
    var pxStroker: PixelStroker? = null
    private var maskStroker: MaskStroker? = null
    /** stylus pressure as reported by the touch screen (1 when a finger is used) */
    var pressure = 1f
    var stylus = false
    var usePressure by mutableStateOf(true)
    var compare by mutableStateOf(false)
    var adjTab by mutableStateOf(0)
    var fxGroup by mutableStateOf(0)
    var assetTab by mutableStateOf(0)
    var emojiCat by mutableStateOf(0)
    var assetRev by mutableStateOf(0)
    var settingsDlg by mutableStateOf(false)
    var presetDlg by mutableStateOf(false)
    var presetRev by mutableStateOf(0)
    var growPx by mutableStateOf(8f)
    var featherPx by mutableStateOf(12f)

    init {
        val pr = ImgStore.prefs(ctx)
        brush.type = pr.getInt("b_type", Brushes.BRUSH)
        Brushes.preset(brush, brush.type)
        brush.size = pr.getFloat("b_size", brush.size); brush.opacity = pr.getFloat("b_op", brush.opacity)
        brush.flow = pr.getFloat("b_flow", brush.flow); brush.hardness = pr.getFloat("b_hard", brush.hardness)
        brush.smooth = pr.getFloat("b_smooth", brush.smooth); brush.color = pr.getInt("b_color", brush.color)
        snap = pr.getBoolean("snap", true)
        showGrid = pr.getBoolean("grid", false)
        usePressure = pr.getBoolean("pressure", true)
        FxCache.side = 1536
        FxCache.onReady = { doc.rev++ }
    }

    fun dispose() { FxCache.onReady = null; ImgRender.noFx = false; ImgRender.full = false }

    fun savePrefs() {
        ImgStore.prefs(ctx).edit().putInt("b_type", brush.type).putFloat("b_size", brush.size).putFloat("b_op", brush.opacity)
            .putFloat("b_flow", brush.flow).putFloat("b_hard", brush.hardness).putFloat("b_smooth", brush.smooth).putInt("b_color", brush.color)
            .putBoolean("snap", snap).putBoolean("grid", showGrid).putBoolean("pressure", usePressure).apply()
    }

    fun toast(s: String) = Toast.makeText(ctx, s, Toast.LENGTH_SHORT).show()

    /** Runs a step that may need a lot of memory; on failure the user gets a message instead of a crash. */
    fun safe(block: () -> Unit) {
        try { block() } catch (x: OutOfMemoryError) { toast(e.noMemory) }
    }

    // ---------- view ----------
    fun toDoc(sx: Float, sy: Float) = Offset((sx - ox) / scale, (sy - oy) / scale)
    fun toScreen(x: Float, y: Float) = Offset(x * scale + ox, y * scale + oy)

    fun fit() {
        if (viewW <= 0 || viewH <= 0) return
        val m = 20f * density
        scale = max(0.01f, min((viewW - 2 * m) / doc.w, (viewH - 2 * m) / doc.h))
        ox = (viewW - doc.w * scale) / 2f
        oy = (viewH - doc.h * scale) / 2f
        fitted = true
    }

    fun viewSized(w: Int, h: Int) {
        viewW = w; viewH = h
        if (!fitted) fit()
    }

    fun pinch(prev: Offset, cur: Offset, zoom: Float) {
        val ns = (scale * zoom).coerceIn(0.02f, 48f)
        val dx = (prev.x - ox) / scale
        val dy = (prev.y - oy) / scale
        scale = ns
        ox = cur.x - dx * ns
        oy = cur.y - dy * ns
    }

    // ---------- tool switching ----------
    fun pick(t: ETool) {
        if (t == tool) return
        if (tool == ETool.DRAW) savePrefs()
        if (t != ETool.DRAW && t != ETool.PIPET) { maskEdit = false; cloneSet = false }
        if (t == ETool.PIPET) prevTool = tool
        tool = t
        sheet = 0
        if (t == ETool.CROP) initCrop()
        if (t == ETool.TEXT) {
            val a = doc.active()
            if (a?.kind != LKind.TEXT) { safe { doc.addText(e.layerText); doc.commit(e.stepNames["add"] ?: "+"); textDlg = true } }
        }
    }

    fun brushChanged() { brushRev++ }

    // ---------- touch ----------
    private var mode = 0 // 0 none, 1 move layer, 2 scale/rotate handle
    private var dragLayer: Layer? = null
    private var downX = 0f
    private var downY = 0f
    private var downSx = 0f
    private var downSy = 0f
    private var startCx = 0f
    private var startCy = 0f
    private var startSx = 1f
    private var startSy = 1f
    private var startRot = 0f
    private var startAng = 0f
    private var startLen = 1f
    private var moved = false
    private var wasActive = false

    private fun nearHandle(l: Layer, sx: Float, sy: Float): Boolean {
        if (l.kind == LKind.FILL) return false
        val c = ImgRender.corners(l, doc)
        val p = toScreen(c[4], c[5])
        return hypot(p.x - sx, p.y - sy) < 34f * density
    }

    fun down(sx: Float, sy: Float) {
        cursor = Offset(sx, sy)
        when (tool) {
            ETool.DRAW -> drawDown(sx, sy)
            ETool.PIPET -> pipetAt(sx, sy)
            ETool.CROP -> cropDown(sx, sy)
            ETool.SELECTION -> selToolDown(sx, sy)
            else -> selDown(sx, sy)
        }
    }

    fun move(sx: Float, sy: Float) {
        cursor = Offset(sx, sy)
        when (tool) {
            ETool.DRAW -> drawMove(sx, sy)
            ETool.PIPET -> pipetAt(sx, sy)
            ETool.CROP -> cropMove(sx, sy)
            ETool.SELECTION -> selToolMove(sx, sy)
            else -> selMove(sx, sy)
        }
    }

    fun up() {
        when (tool) {
            ETool.DRAW -> drawUp()
            ETool.PIPET -> { tool = prevTool }
            ETool.CROP -> cropCode = 0
            ETool.SELECTION -> selToolUp()
            else -> selUp()
        }
        cursor = null
    }

    /** A second finger came down: the stroke or drag in progress is dropped. */
    fun cancel() {
        stroker?.release(); stroker = null
        pxStroker?.release(); pxStroker = null
        maskStroker?.let { it.cancel() }; maskStroker = null
        selDrag = 0
        val l = dragLayer
        if (l != null && moved) {
            // put the layer back where it was
            l.cx = startCx; l.cy = startCy; l.sx = startSx; l.sy = startSy; l.rot = startRot
            doc.touch()
        }
        dragLayer = null; mode = 0; moved = false; guideX = null; guideY = null; cropCode = 0; cursor = null
        strokeTick++
    }

    // ----- select / text / shape -----
    private fun selDown(sx: Float, sy: Float) {
        val d = toDoc(sx, sy)
        downX = d.x; downY = d.y; downSx = sx; downSy = sy
        moved = false
        val act = doc.active()
        if (act != null && !act.locked && act.visible && nearHandle(act, sx, sy)) {
            dragLayer = act; mode = 2; wasActive = true
            startCx = act.cx; startCy = act.cy; startSx = act.sx; startSy = act.sy; startRot = act.rot
            startLen = max(1f, hypot(d.x - act.cx, d.y - act.cy))
            startAng = Math.toDegrees(atan2((d.y - act.cy).toDouble(), (d.x - act.cx).toDouble())).toFloat()
            return
        }
        var target: Layer? = null
        if (act != null && doc.effVisible(act) && ImgRender.hit(act, doc, d.x, d.y)) target = act
        else for (i in doc.layers.indices.reversed()) {
            val l = doc.layers[i]
            if (doc.effVisible(l) && ImgRender.hit(l, doc, d.x, d.y)) { target = l; break }
        }
        if (target == null) { dragLayer = null; mode = 0; return }
        wasActive = target.id == doc.activeId
        if (!wasActive) { doc.activeId = target.id; doc.touch() }
        if (target.locked) { toast(e.lockedLayer); dragLayer = null; mode = 0; return }
        dragLayer = target; mode = 1
        startCx = target.cx; startCy = target.cy; startSx = target.sx; startSy = target.sy; startRot = target.rot
    }

    private fun selMove(sx: Float, sy: Float) {
        val l = dragLayer ?: return
        val d = toDoc(sx, sy)
        if (!moved && hypot(sx - downSx, sy - downSy) < 6f * density) return
        moved = true
        if (mode == 1) {
            l.cx = startCx + (d.x - downX)
            l.cy = startCy + (d.y - downY)
            guideX = null; guideY = null
            if (snap) {
                val c = ImgRender.corners(l, doc)
                val xs = floatArrayOf(min(min(c[0], c[2]), min(c[4], c[6])), 0f, max(max(c[0], c[2]), max(c[4], c[6])))
                xs[1] = (xs[0] + xs[2]) / 2f
                val ys = floatArrayOf(min(min(c[1], c[3]), min(c[5], c[7])), 0f, max(max(c[1], c[3]), max(c[5], c[7])))
                ys[1] = (ys[0] + ys[2]) / 2f
                val th = 8f * density / scale
                var bx: Float? = null
                for (v in xs) for (t in floatArrayOf(0f, doc.w / 2f, doc.w.toFloat())) {
                    val df = t - v
                    if (abs(df) < th && (bx == null || abs(df) < abs(bx))) { bx = df; guideX = t }
                }
                var by: Float? = null
                for (v in ys) for (t in floatArrayOf(0f, doc.h / 2f, doc.h.toFloat())) {
                    val df = t - v
                    if (abs(df) < th && (by == null || abs(df) < abs(by))) { by = df; guideY = t }
                }
                if (bx != null) l.cx += bx
                if (by != null) l.cy += by
            }
        } else if (mode == 2) {
            val len = max(1f, hypot(d.x - l.cx, d.y - l.cy))
            val f = len / startLen
            l.sx = startSx * f; l.sy = startSy * f
            val ang = Math.toDegrees(atan2((d.y - l.cy).toDouble(), (d.x - l.cx).toDouble())).toFloat()
            var r = startRot + (ang - startAng)
            if (snap) { val k = (r / 45f).roundToInt() * 45f; if (abs(r - k) < 3f) r = k }
            l.rot = r
        }
        doc.touch()
    }

    private fun selUp() {
        val l = dragLayer
        if (l != null && moved) doc.commit(e.stepNames["move"] ?: "~")
        else if (l != null && !moved && wasActive && l.kind == LKind.TEXT && mode == 1) textDlg = true
        guideX = null; guideY = null
        dragLayer = null; mode = 0; moved = false
    }

    // ----- drawing -----
    private fun pr(): Float = if (usePressure && stylus) pressure.coerceIn(0.05f, 1f) else 1f

    /** The selection mask when it still fits the canvas. */
    fun activeSel(): Sel? {
        val s = sel ?: return null
        if (s.w != doc.w || s.h != doc.h) { s.clear(); sel = null; return null }
        return if (s.active) s else null
    }

    private fun drawDown(sx: Float, sy: Float) {
        val d = toDoc(sx, sy)
        val bt = brush.type
        if (cloneSet && (bt == Brushes.CLONE || bt == Brushes.HEAL)) {
            cloneSrc = d; cloneHas = false; cloneSet = false; strokeTick++
            return
        }
        var l = doc.active()
        if (maskEdit) {
            if (l == null || !l.hasBitmap || l.mask == null) return
            if (l.locked) { toast(e.lockedLayer); return }
            val reveal = if (bt == Brushes.ERASER) false else maskReveal
            val m = MaskStroker(l, doc, brush, reveal)
            m.begin(d.x, d.y)
            maskStroker = m
            doc.touch()
            return
        }
        if (Brushes.isPixel(bt)) {
            if (l == null || !l.hasBitmap) { toast(e.retouchNeed); return }
            if (l.locked) { toast(e.lockedLayer); return }
            if (bt == Brushes.CLONE || bt == Brushes.HEAL) {
                val src = cloneSrc
                if (src == null) { toast(e.sourceSet); return }
                if (!brush.aligned || !cloneHas) { cloneOff[0] = src.x - d.x; cloneOff[1] = src.y - d.y; cloneHas = true }
            }
            try {
                val s = PixelStroker(l, doc, brush, activeSel()?.mask, cloneOff)
                s.begin(d.x, d.y, pr())
                pxStroker = s
                strokeTick++
            } catch (x: OutOfMemoryError) { toast(e.noMemory) }
            return
        }
        if (l != null && l.hasBitmap && l.locked) { toast(e.lockedLayer); return }
        if (l == null || !l.hasBitmap) {
            if (l != null && l.locked) { toast(e.lockedLayer); return }
            try { l = doc.addDraw(e.layerDraw); doc.commit(e.stepNames["add"] ?: "+") } catch (x: OutOfMemoryError) { toast(e.noMemory); return }
        }
        val lay = l ?: return
        if (!lay.visible) { lay.visible = true; doc.touch() }
        try {
            val s = Stroker(lay, doc, brush, activeSel()?.mask)
            s.begin(d.x, d.y, pr())
            stroker = s
            strokeTick++
        } catch (x: OutOfMemoryError) { toast(e.noMemory) }
    }

    private fun drawMove(sx: Float, sy: Float) {
        val d = toDoc(sx, sy)
        maskStroker?.let { it.move(d.x, d.y); doc.rev++; return }
        pxStroker?.let { it.move(d.x, d.y, pr()); strokeTick++; return }
        val s = stroker ?: return
        s.move(d.x, d.y, pr())
        strokeTick++
    }

    private fun drawUp() {
        if (maskStroker != null) { maskStroker = null; doc.commit(e.stepNames["mask"] ?: "mask"); return }
        val px = pxStroker
        if (px != null) {
            pxStroker = null
            val l = doc.active()
            if (l == null) { px.release(); return }
            try { l.bmp = px.finish(); doc.commit(e.stepNames["retouch"] ?: "retouch") } catch (x: OutOfMemoryError) { px.release(); toast(e.noMemory) }
            strokeTick++
            return
        }
        val s = stroker ?: return
        stroker = null
        val l = doc.active()
        if (l == null) { s.release(); return }
        try {
            val nb = s.finish()
            l.bmp = nb
            doc.commit(if (s.erase) (e.stepNames["erase"] ?: "-") else (e.stepNames["brush"] ?: "*"))
        } catch (x: OutOfMemoryError) { s.release(); toast(e.noMemory) }
        strokeTick++
    }

    // ----- selection tool -----
    private fun selToolDown(sx: Float, sy: Float) {
        val d = toDoc(sx, sy)
        selA = d; selB = d; lasso.clear(); lasso.add(d); selDrag = 1
    }

    private fun selToolMove(sx: Float, sy: Float) {
        if (selDrag == 0) return
        val d = toDoc(sx, sy)
        selB = d
        if (selShape == 2) { val last = lasso.last(); if (hypot(d.x - last.x, d.y - last.y) * scale > 3f * density) lasso.add(d) }
        strokeTick++
    }

    /** Path of the shape being dragged (document coordinates), or null. */
    fun selPreview(): Path? {
        if (selDrag == 0) return null
        val p = Path()
        when (selShape) {
            0 -> p.addRect(min(selA.x, selB.x), min(selA.y, selB.y), max(selA.x, selB.x), max(selA.y, selB.y), Path.Direction.CW)
            1 -> p.addOval(RectF(min(selA.x, selB.x), min(selA.y, selB.y), max(selA.x, selB.x), max(selA.y, selB.y)), Path.Direction.CW)
            else -> { if (lasso.size < 2) return null; p.moveTo(lasso[0].x, lasso[0].y); for (i in 1 until lasso.size) p.lineTo(lasso[i].x, lasso[i].y); p.close() }
        }
        return p
    }

    private fun selToolUp() {
        if (selDrag == 0) return
        val path = selPreview()
        val tiny = hypot(selB.x - selA.x, selB.y - selA.y) * scale < 6f * density
        selDrag = 0
        if (selShape != 2 && tiny) { if (selMode == 0) selNone(); return }
        if (path == null) { if (selMode == 0) selNone(); return }
        safe {
            val s = activeSel() ?: Sel(doc.w, doc.h).also { sel = it }
            s.apply(path, selMode)
            if (!s.active) sel = null
        }
        strokeTick++
    }

    fun selAll() { safe { val s = Sel(doc.w, doc.h); s.all(); sel = s } }
    fun selNone() { sel?.clear(); sel = null }
    fun selInvert() { safe { val s = activeSel(); if (s == null) { selAll(); return@safe }; s.invert(); if (!s.active) sel = null } }
    fun selGrow(px: Int) { safe { val s = activeSel() ?: run { toast(e.noSelection); return@safe }; s.grow(px); if (!s.active) sel = null } }
    fun selFeather(px: Int) { safe { val s = activeSel() ?: run { toast(e.noSelection); return@safe }; s.feather(px) } }

    private fun bitmapLayerOrToast(): Layer? {
        val l = doc.active()
        if (l == null || !l.hasBitmap) { toast(e.selNeedBitmap); return null }
        if (l.locked) { toast(e.lockedLayer); return null }
        return l
    }

    fun selCopy() {
        val l = doc.active() ?: run { toast(e.selNeedBitmap); return }
        safe { if (ImgSelOps.copy(doc, activeSel(), l)) toast(e.copyL + " ✓") else toast(e.noSelection) }
    }

    fun selCut() {
        val l = bitmapLayerOrToast() ?: return
        safe {
            if (ImgSelOps.copy(doc, activeSel(), l)) { ImgSelOps.erase(doc, activeSel(), l); doc.commit(e.stepNames["edit"] ?: "~") } else toast(e.noSelection)
        }
    }

    fun selPaste() {
        if (!ImgClip.has) { toast(e.clipEmpty); return }
        step("paste") { ImgSelOps.paste(doc, e.layerPasted) }
        tool = ETool.SELECT
    }

    fun selFill() {
        val l = bitmapLayerOrToast() ?: return
        step("fillsel") { ImgSelOps.fill(doc, activeSel(), l, brush.color) }
    }

    fun selDelete() {
        val l = bitmapLayerOrToast() ?: return
        step("edit") { ImgSelOps.erase(doc, activeSel(), l) }
    }

    fun selToMask() {
        val l = bitmapLayerOrToast() ?: return
        val s = activeSel() ?: run { toast(e.noSelection); return }
        step("mask") { ImgSelOps.toMask(doc, s, l) }
    }

    // ----- masks, clipping, groups -----
    fun addMask(l: Layer) {
        val b = l.bmp ?: return
        step("mask") {
            val m = android.graphics.Bitmap.createBitmap(b.width, b.height, android.graphics.Bitmap.Config.ALPHA_8)
            android.graphics.Canvas(m).drawColor(0xFF000000.toInt())
            l.mask = m; l.maskOn = true
        }
    }

    fun deleteMask(l: Layer) { maskEdit = false; step("mask") { l.mask = null } }

    // ----- effects (adjustments and filters) -----
    fun fxLayer(): Layer? { val l = doc.active(); return if (l != null && l.hasBitmap) l else null }

    /** Changes the effects of the active bitmap layer; [live] = the user is still dragging (quick, small preview). */
    fun fxEdit(live: Boolean, block: (Fx) -> Unit) {
        val l = fxLayer() ?: return
        if (l.locked) { toast(e.lockedLayer); return }
        val f = l.fx ?: Fx().also { l.fx = it }
        block(f)
        FxCache.side = if (live) 720 else 1536
        doc.rev++
    }

    fun fxCommit() {
        val l = fxLayer() ?: return
        FxCache.side = 1536
        if (l.fx?.isIdentity == true) l.fx = null
        doc.commit(e.stepNames[if (tool == ETool.FILTER) "filter" else "adjust"] ?: "fx")
    }

    fun fxReset(all: Boolean) {
        val l = fxLayer() ?: return
        val f = l.fx
        if (f == null) return
        if (all || tool == ETool.ADJUST) {
            val keepFilter = f.filter; val keepInt = f.intensity
            val n = Fx()
            if (!all) { n.filter = keepFilter; n.intensity = keepInt }
            l.fx = if (n.isIdentity) null else n
        } else { f.filter = 0; f.intensity = 1f; if (f.isIdentity) l.fx = null }
        doc.commit(e.stepNames["adjust"] ?: "fx")
    }

    fun holdCompare(on: Boolean) { compare = on; ImgRender.noFx = on; doc.rev++ }

    private fun presetStore() = ImgStore.prefs(ctx)
    fun presetNames(): List<String> {
        val o = try { org.json.JSONObject(presetStore().getString("fx_presets", "{}") ?: "{}") } catch (x: Exception) { org.json.JSONObject() }
        val out = ArrayList<String>()
        val it = o.keys()
        while (it.hasNext()) out.add(it.next())
        return out.sorted()
    }

    fun savePreset(name: String) {
        val l = fxLayer() ?: return
        val f = l.fx ?: return
        val o = try { org.json.JSONObject(presetStore().getString("fx_presets", "{}") ?: "{}") } catch (x: Exception) { org.json.JSONObject() }
        o.put(name, f.toJson())
        presetStore().edit().putString("fx_presets", o.toString()).apply()
        presetRev++
    }

    fun applyPreset(name: String) {
        val o = try { org.json.JSONObject(presetStore().getString("fx_presets", "{}") ?: "{}") } catch (x: Exception) { return }
        val j = o.optJSONObject(name) ?: return
        val l = fxLayer() ?: return
        if (l.locked) { toast(e.lockedLayer); return }
        l.fx = Fx.fromJson(j)
        doc.commit(e.stepNames["filter"] ?: "fx")
    }

    fun deletePreset(name: String) {
        val o = try { org.json.JSONObject(presetStore().getString("fx_presets", "{}") ?: "{}") } catch (x: Exception) { return }
        o.remove(name)
        presetStore().edit().putString("fx_presets", o.toString()).apply()
        presetRev++
    }

    // ----- assets -----
    fun addEmoji(emoji: String) {
        step("asset") {
            val l = doc.addText(emoji)
            val t = l.text!!
            t.text = emoji
            t.size = min(doc.w, doc.h) * 0.25f
            t.boxW = t.size * 2f
            t.align = 1
            l.name = emoji
        }
        tool = ETool.SELECT
    }

    private fun frameLayer(inset: Float, sw: Float, kind: Int, name: String): Layer {
        val l = doc.addShape(kind, name)
        val s = l.shape!!
        s.fillOn = false; s.stroke = brush.color or 0xFF000000.toInt(); s.strokeW = sw
        s.w = doc.w - inset * 2f; s.h = doc.h - inset * 2f
        if (kind == 2) { s.w = doc.w * 0.94f; s.h = doc.h * 0.94f }
        if (kind == 5) { val side = min(doc.w, doc.h) * 0.92f; s.w = side; s.h = side; s.sides = 6 }
        l.cx = doc.w / 2f; l.cy = doc.h / 2f
        return l
    }

    fun addFrame(i: Int) {
        val m = min(doc.w, doc.h).toFloat()
        step("asset") {
            when (i) {
                0 -> frameLayer(0f, m * 0.03f, 0, e.layerFrame)
                1 -> { val fl = frameLayer(0f, m * 0.03f, 1, e.layerFrame); fl.shape!!.radius = m * 0.08f }
                2 -> frameLayer(0f, m * 0.09f, 0, e.layerFrame)
                3 -> frameLayer(0f, m * 0.03f, 2, e.layerFrame)
                4 -> frameLayer(0f, m * 0.03f, 5, e.layerFrame)
                else -> {
                    val a = frameLayer(0f, m * 0.025f, 0, e.layerFrame)
                    val b = frameLayer(m * 0.05f, m * 0.012f, 0, e.layerFrame)
                    doc.groupLayers(listOf(a.id, b.id), e.layerFrame)
                }
            }
        }
        tool = ETool.SELECT
    }

    fun addPattern(i: Int) {
        step("asset") {
            val b = ImgAssets.pattern(i, brush.color or 0xFF000000.toInt(), 1024)
            val l = doc.addBitmap(LKind.IMAGE, b, e.patternNames.getOrElse(i) { e.layerPattern })
            val f = max(doc.w, doc.h) / 1024f
            l.sx = f; l.sy = f
            if (i >= 6) l.blend = 3
        }
        tool = ETool.SELECT
    }

    fun addGradientLayer(i: Int) {
        val g = ImgAssets.GRADIENTS[i.coerceIn(0, ImgAssets.GRADIENTS.size - 1)]
        step("gradient") { doc.addGradient(e.layerGradient, g.first, g.second) }
        tool = ETool.SELECT
    }

    fun addUserAsset(f: java.io.File) {
        safe {
            val o = android.graphics.BitmapFactory.Options().also { it.inMutable = true; it.inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888 }
            val b = android.graphics.BitmapFactory.decodeFile(f.path, o)
            if (b == null) { toast(e.loadFail); return@safe }
            doc.addBitmap(LKind.IMAGE, b, e.layerSticker)
            doc.commit(e.stepNames["asset"] ?: "+")
            tool = ETool.SELECT
        }
    }

    // ----- multi-select -----
    fun toggleMulti(id: Long) { if (multi.contains(id)) multi.remove(id) else multi.add(id) }

    private fun boxOf(l: Layer): FloatArray {
        val c = ImgRender.corners(l, doc)
        return floatArrayOf(min(min(c[0], c[2]), min(c[4], c[6])), min(min(c[1], c[3]), min(c[5], c[7])), max(max(c[0], c[2]), max(c[4], c[6])), max(max(c[1], c[3]), max(c[5], c[7])))
    }

    private fun multiLayers() = doc.layers.filter { it.id in multi && it.kind != LKind.GROUP && it.kind != LKind.FILL && !it.locked }

    fun alignMulti(h: Int, v: Int) {
        val ls = multiLayers()
        if (ls.size < 2) return
        val bx = ls.map { boxOf(it) }
        val u = floatArrayOf(bx.minOf { it[0] }, bx.minOf { it[1] }, bx.maxOf { it[2] }, bx.maxOf { it[3] })
        step("align") {
            ls.forEachIndexed { i, l ->
                val b = bx[i]
                when (h) { 0 -> l.cx += u[0] - b[0]; 1 -> l.cx += (u[0] + u[2]) / 2f - (b[0] + b[2]) / 2f; 2 -> l.cx += u[2] - b[2] }
                when (v) { 0 -> l.cy += u[1] - b[1]; 1 -> l.cy += (u[1] + u[3]) / 2f - (b[1] + b[3]) / 2f; 2 -> l.cy += u[3] - b[3] }
            }
        }
    }

    fun distribute(horizontal: Boolean) {
        val ls = multiLayers()
        if (ls.size < 3) return
        val pairs = ls.map { it to boxOf(it) }.sortedBy { if (horizontal) it.second[0] else it.second[1] }
        val i0 = if (horizontal) 0 else 1; val i1 = i0 + 2
        val total = pairs.last().second[i1] - pairs.first().second[i0]
        val used = pairs.sumOf { (it.second[i1] - it.second[i0]).toDouble() }.toFloat()
        val gap = (total - used) / (pairs.size - 1)
        step("align") {
            var pos = pairs.first().second[i0]
            for ((l, b) in pairs) {
                val d = pos - b[i0]
                if (horizontal) l.cx += d else l.cy += d
                pos += (b[i1] - b[i0]) + gap
            }
        }
    }

    fun groupMulti() {
        if (multi.size < 1) return
        val ids = multi.toList()
        step("group") { doc.groupLayers(ids, e.layerGroup) }
        multi.clear(); multiMode = false
    }

    // ----- eyedropper -----
    private fun pipetAt(sx: Float, sy: Float) {
        val d = toDoc(sx, sy)
        val c = ImgRender.sample(doc, d.x, d.y)
        if ((c ushr 24) > 0) { brush.color = c or 0xFF000000.toInt(); brushRev++ }
    }

    // ----- crop -----
    private var cropCode = 0
    private var csL = 0f
    private var csT = 0f
    private var csR = 0f
    private var csB = 0f

    fun initCrop() { cL = 0f; cT = 0f; cR = doc.w.toFloat(); cB = doc.h.toFloat(); cropRatio = 0 }

    private fun ratioValue(): Float {
        val portrait = doc.h > doc.w
        return when (cropRatio) {
            1 -> doc.w / doc.h.toFloat()
            2 -> 1f
            3 -> if (portrait) 3f / 4f else 4f / 3f
            4 -> if (portrait) 2f / 3f else 3f / 2f
            5 -> if (portrait) 9f / 16f else 16f / 9f
            6 -> 9f / 16f
            else -> 0f
        }
    }

    fun pickRatio(i: Int) {
        cropRatio = i
        val r = ratioValue()
        if (r <= 0f) return
        var w = doc.w.toFloat(); var h = w / r
        if (h > doc.h) { h = doc.h.toFloat(); w = h * r }
        cL = (doc.w - w) / 2f; cR = cL + w; cT = (doc.h - h) / 2f; cB = cT + h
    }

    private fun cropDown(sx: Float, sy: Float) {
        val d = toDoc(sx, sy)
        downX = d.x; downY = d.y
        csL = cL; csT = cT; csR = cR; csB = cB
        val a = toScreen(cL, cT); val b = toScreen(cR, cB)
        val tol = 30f * density
        val inX = sx > a.x - tol && sx < b.x + tol
        val inY = sy > a.y - tol && sy < b.y + tol
        var code = 0
        if (inY && abs(sx - a.x) < tol) code = code or 1
        if (inY && abs(sx - b.x) < tol) code = code or 4
        if (inX && abs(sy - a.y) < tol) code = code or 2
        if (inX && abs(sy - b.y) < tol) code = code or 8
        if (code == 0 && sx > a.x && sx < b.x && sy > a.y && sy < b.y) code = 16
        cropCode = code
    }

    private fun cropMove(sx: Float, sy: Float) {
        if (cropCode == 0) return
        val d = toDoc(sx, sy)
        val dx = d.x - downX; val dy = d.y - downY
        val W = doc.w.toFloat(); val H = doc.h.toFloat()
        val minS = 16f
        if (cropCode == 16) {
            val w = csR - csL; val h = csB - csT
            cL = (csL + dx).coerceIn(0f, W - w); cR = cL + w
            cT = (csT + dy).coerceIn(0f, H - h); cB = cT + h
            return
        }
        var nl = csL; var nt = csT; var nr = csR; var nb = csB
        if (cropCode and 1 != 0) nl = (csL + dx).coerceIn(0f, csR - minS)
        if (cropCode and 4 != 0) nr = (csR + dx).coerceIn(csL + minS, W)
        if (cropCode and 2 != 0) nt = (csT + dy).coerceIn(0f, csB - minS)
        if (cropCode and 8 != 0) nb = (csB + dy).coerceIn(csT + minS, H)
        val r = ratioValue()
        if (r > 0f) {
            val horiz = cropCode and 5 != 0
            val vert = cropCode and 10 != 0
            if (horiz && vert) {
                val w = nr - nl; val h = w / r
                if (cropCode and 2 != 0) nt = nb - h else nb = nt + h
            } else if (horiz) {
                val h = (nr - nl) / r; val cy = (csT + csB) / 2f
                nt = cy - h / 2f; nb = cy + h / 2f
            } else {
                val w = (nb - nt) * r; val cx = (csL + csR) / 2f
                nl = cx - w / 2f; nr = cx + w / 2f
            }
            if (nl < 0f || nt < 0f || nr > W || nb > H || nr - nl < minS || nb - nt < minS) return
        }
        cL = nl; cT = nt; cR = nr; cB = nb
    }

    fun applyCrop() {
        val l = cL.roundToInt(); val t = cT.roundToInt()
        val r = cR.roundToInt(); val b = cB.roundToInt()
        if (r - l < 1 || b - t < 1) return
        doc.cropTo(l, t, r, b)
        doc.commit(e.stepNames["crop"] ?: "crop")
        tool = ETool.SELECT
        fit()
    }

    // ---------- document operations ----------
    fun step(key: String, block: () -> Unit) {
        safe { block(); doc.commit(e.stepNames[key] ?: key) }
    }

    fun rotate(cw: Boolean) { step("rotate") { doc.rotate90(cw) }; fit() }
    fun flip(h: Boolean) { step("flip") { doc.flip(h) } }

    fun addImage(uri: Uri) {
        safe {
            val b = ImgStore.decode(ctx, uri, Doc.MAX_SIDE)
            if (b == null) { toast(e.loadFail); return@safe }
            doc.addBitmap(LKind.IMAGE, b, ImgStore.displayName(ctx, uri).substringBeforeLast('.'))
            doc.commit(e.stepNames["add"] ?: "+")
            tool = ETool.SELECT
        }
    }

    fun deleteActive() {
        val l = doc.active() ?: return
        if (l.locked) { toast(e.lockedLayer); return }
        step("del") { doc.remove(l) }
    }

    fun layerBitmapOf(l: Layer): Bitmap? = l.bmp
}
