package com.furuarc.ui.imageeditor

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.consumeAllChanges
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.image.Brushes
import com.furuarc.core.image.Fx
import com.furuarc.core.image.FxCache
import com.furuarc.core.image.FxEngine
import com.furuarc.core.image.ImgAssets
import com.furuarc.core.image.ImgClip
import com.furuarc.core.image.ImgExport
import com.furuarc.core.image.ImgStore
import com.furuarc.core.image.LKind
import com.furuarc.core.image.Layer
import com.furuarc.i18n.*
import com.furuarc.i18n.addGradientBtn
import com.furuarc.i18n.addMask
import com.furuarc.i18n.adjNeedBitmap
import com.furuarc.i18n.adjTabs
import com.furuarc.i18n.alphaLockL
import com.furuarc.i18n.assetHint
import com.furuarc.i18n.assetTabs
import com.furuarc.i18n.balNames
import com.furuarc.i18n.bandNames
import com.furuarc.i18n.beforeAfter
import com.furuarc.i18n.brightness
import com.furuarc.i18n.cacheCleared
import com.furuarc.i18n.clarity
import com.furuarc.i18n.clearCache
import com.furuarc.i18n.clipToBelow
import com.furuarc.i18n.contrast
import com.furuarc.i18n.copyL
import com.furuarc.i18n.curveChannels
import com.furuarc.i18n.curveHint
import com.furuarc.i18n.curveReset
import com.furuarc.i18n.cutL
import com.furuarc.i18n.defFormat
import com.furuarc.i18n.defQuality
import com.furuarc.i18n.delMask
import com.furuarc.i18n.deleteMode
import com.furuarc.i18n.deletePreset
import com.furuarc.i18n.deleteSel
import com.furuarc.i18n.distH
import com.furuarc.i18n.distV
import com.furuarc.i18n.emojiCats
import com.furuarc.i18n.exposure
import com.furuarc.i18n.fadeAdj
import com.furuarc.i18n.fillSel
import com.furuarc.i18n.filterGroups
import com.furuarc.i18n.filterNames
import com.furuarc.i18n.frameNames
import com.furuarc.i18n.gammaAdj
import com.furuarc.i18n.groupBtn
import com.furuarc.i18n.highlights
import com.furuarc.i18n.hslNames
import com.furuarc.i18n.hueAdj
import com.furuarc.i18n.importAsset
import com.furuarc.i18n.inBlack
import com.furuarc.i18n.inWhite
import com.furuarc.i18n.intensity
import com.furuarc.i18n.layerGradient
import com.furuarc.i18n.layerGroup
import com.furuarc.i18n.licenseText
import com.furuarc.i18n.licenses
import com.furuarc.i18n.maskOnL
import com.furuarc.i18n.maskPaint
import com.furuarc.i18n.multiHint
import com.furuarc.i18n.multiSel
import com.furuarc.i18n.noAssets
import com.furuarc.i18n.noPresets
import com.furuarc.i18n.outBlack
import com.furuarc.i18n.outOfGroup
import com.furuarc.i18n.outWhite
import com.furuarc.i18n.pasteL
import com.furuarc.i18n.patternNames
import com.furuarc.i18n.presets
import com.furuarc.i18n.pressureL
import com.furuarc.i18n.resetFx
import com.furuarc.i18n.saturation
import com.furuarc.i18n.savePreset
import com.furuarc.i18n.selAll
import com.furuarc.i18n.selFeather
import com.furuarc.i18n.selGrow
import com.furuarc.i18n.selHint
import com.furuarc.i18n.selInvert
import com.furuarc.i18n.selModes
import com.furuarc.i18n.selNone
import com.furuarc.i18n.selShapes
import com.furuarc.i18n.selShrink
import com.furuarc.i18n.selToMask
import com.furuarc.i18n.settings
import com.furuarc.i18n.shadowsAdj
import com.furuarc.i18n.sharpness
import com.furuarc.i18n.stylusHint
import com.furuarc.i18n.temperature
import com.furuarc.i18n.tint
import com.furuarc.i18n.toneNames
import com.furuarc.i18n.ungroupBtn
import com.furuarc.i18n.vibrance
import com.furuarc.i18n.vignette
import com.furuarc.i18n.x
import com.furuarc.ui.components.AppDialog
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.Text
import com.furuarc.ui.textedit.DlgBtn
import com.furuarc.ui.theme.LocalPalette
import java.io.File
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

// ---------------------------------------------------------------- shared bits

/** Hold to see the picture without effects. */
@Composable
private fun CompareBtn(st: EdState) {
    val p = LocalPalette.current
    Box(
        Modifier.clip(RoundedCornerShape(10.dp)).background(if (st.compare) p.accent else p.field)
            .pointerInput(st) { detectTapGestures(onPress = { st.holdCompare(true); try { tryAwaitRelease() } finally { st.holdCompare(false) } }) }
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) { Text(st.e.beforeAfter, color = if (st.compare) p.onAccent else p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun FxSlider(st: EdState, label: String, value: Float, min: Float, max: Float, decimals: Int = 0, set: (Fx, Float) -> Unit) {
    ISlider(label, value, min, max, { v -> st.fxEdit(true) { set(it, v) } }, { st.fxCommit() }, decimals = decimals)
}

@Composable
private fun NeedBitmap(st: EdState) {
    Text(st.e.adjNeedBitmap, color = LocalPalette.current.muted, fontSize = 13.sp, lineHeight = 18.sp)
    ISmallBtn(st.e.flatten, st.doc.layers.size > 1) { st.flattenDlg = true }
}

// ---------------------------------------------------------------- adjust

@Composable
internal fun AdjustPanel(st: EdState) {
    val e = st.e
    @Suppress("UNUSED_VARIABLE") val rev = st.doc.rev
    val l = st.fxLayer()
    IPanel(310.dp) {
        if (l == null) { NeedBitmap(st); return@IPanel }
        val fx = l.fx ?: Fx()
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            e.adjTabs.forEachIndexed { i, n -> IChip(n, st.adjTab == i) { st.adjTab = i } }
        }
        when (st.adjTab) {
            0 -> {
                FxSlider(st, e.brightness, fx.brightness, -100f, 100f) { f, v -> f.brightness = v }
                FxSlider(st, e.contrast, fx.contrast, -100f, 100f) { f, v -> f.contrast = v }
                FxSlider(st, e.exposure, fx.exposure, -100f, 100f) { f, v -> f.exposure = v }
                FxSlider(st, e.highlights, fx.highlights, -100f, 100f) { f, v -> f.highlights = v }
                FxSlider(st, e.shadowsAdj, fx.shadows, -100f, 100f) { f, v -> f.shadows = v }
                FxSlider(st, e.fadeAdj, fx.fade, 0f, 100f) { f, v -> f.fade = v }
            }
            1 -> {
                FxSlider(st, e.saturation, fx.saturation, -100f, 100f) { f, v -> f.saturation = v }
                FxSlider(st, e.vibrance, fx.vibrance, -100f, 100f) { f, v -> f.vibrance = v }
                FxSlider(st, e.temperature, fx.temperature, -100f, 100f) { f, v -> f.temperature = v }
                FxSlider(st, e.tint, fx.tint, -100f, 100f) { f, v -> f.tint = v }
                FxSlider(st, e.hueAdj, fx.hue, -180f, 180f) { f, v -> f.hue = v }
            }
            2 -> {
                FxSlider(st, e.sharpness, fx.sharpness, 0f, 100f) { f, v -> f.sharpness = v }
                FxSlider(st, e.clarity, fx.clarity, -100f, 100f) { f, v -> f.clarity = v }
                FxSlider(st, e.vignette, fx.vignette, -100f, 100f) { f, v -> f.vignette = v }
            }
            3 -> {
                FxSlider(st, e.inBlack, fx.lv[0] * 255f, 0f, 254f) { f, v -> f.lv[0] = v / 255f; if (f.lv[1] < f.lv[0] + 0.01f) f.lv[1] = f.lv[0] + 0.01f }
                FxSlider(st, e.gammaAdj, fx.lv[2], 0.2f, 4f, 2) { f, v -> f.lv[2] = v }
                FxSlider(st, e.inWhite, fx.lv[1] * 255f, 1f, 255f) { f, v -> f.lv[1] = v / 255f; if (f.lv[0] > f.lv[1] - 0.01f) f.lv[0] = f.lv[1] - 0.01f }
                FxSlider(st, e.outBlack, fx.lv[3] * 255f, 0f, 255f) { f, v -> f.lv[3] = v / 255f }
                FxSlider(st, e.outWhite, fx.lv[4] * 255f, 0f, 255f) { f, v -> f.lv[4] = v / 255f }
            }
            4 -> {
                var ch by remember { mutableStateOf(0) }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    e.curveChannels.forEachIndexed { i, n -> IChip(n, ch == i) { ch = i } }
                    ISmallBtn(e.curveReset) { st.fxEdit(false) { it.curves[ch] = null }; st.fxCommit() }
                }
                CurveEditor(st, ch)
                Text(e.curveHint, color = LocalPalette.current.muted, fontSize = 12.sp, lineHeight = 17.sp)
            }
            5 -> {
                var band by remember { mutableStateOf(0) }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    e.bandNames.forEachIndexed { i, n -> IChip(n, band == i) { band = i } }
                }
                e.hslNames.forEachIndexed { k, n -> FxSlider(st, n, fx.hsl[band * 3 + k], -100f, 100f) { f, v -> f.hsl[band * 3 + k] = v } }
            }
            else -> {
                var tone by remember { mutableStateOf(1) }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    e.toneNames.forEachIndexed { i, n -> IChip(n, tone == i) { tone = i } }
                }
                e.balNames.forEachIndexed { k, n -> FxSlider(st, n, fx.bal[tone * 3 + k], -100f, 100f) { f, v -> f.bal[tone * 3 + k] = v } }
            }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ISmallBtn(e.resetFx, l.fx != null) { st.fxReset(false) }
            CompareBtn(st)
        }
    }
}

@Composable
private fun CurveEditor(st: EdState, ch: Int) {
    val p = LocalPalette.current
    val density = LocalDensity.current.density
    @Suppress("UNUSED_VARIABLE") val rev = st.doc.rev
    val pts = st.fxLayer()?.fx?.curves?.get(ch) ?: floatArrayOf(0f, 0f, 1f, 1f)
    val lut = FxEngine.curveLut(pts)
    val lineColor = when (ch) { 1 -> Color(0xFFE53935); 2 -> Color(0xFF43A047); 3 -> Color(0xFF1E88E5); else -> p.accent }
    var drag by remember { mutableStateOf(-1) }
    fun current(): FloatArray = st.fxLayer()?.fx?.curves?.get(ch) ?: floatArrayOf(0f, 0f, 1f, 1f)
    fun nearest(arr: FloatArray, x: Float, y: Float, w: Float, h: Float, tol: Float): Int {
        var best = -1; var bd = tol
        for (i in 0 until arr.size / 2) {
            val d = hypot(arr[i * 2] * w - x, (1f - arr[i * 2 + 1]) * h - y)
            if (d < bd) { bd = d; best = i }
        }
        return best
    }
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Canvas(
            Modifier.size(210.dp).clip(RoundedCornerShape(8.dp)).background(p.field)
                .pointerInput(ch) {
                    detectTapGestures(onDoubleTap = { off ->
                        val arr = current()
                        val i = nearest(arr, off.x, off.y, size.width.toFloat(), size.height.toFloat(), 28f * density)
                        if (i >= 0 && arr.size > 4) {
                            val n = FloatArray(arr.size - 2)
                            var k = 0
                            for (j in 0 until arr.size / 2) if (j != i) { n[k++] = arr[j * 2]; n[k++] = arr[j * 2 + 1] }
                            st.fxEdit(false) { it.curves[ch] = n }; st.fxCommit()
                        }
                    })
                }
                .pointerInput(ch) {
                    detectDragGestures(
                        onDragStart = { off ->
                            val w = size.width.toFloat(); val h = size.height.toFloat()
                            val arr = current()
                            var i = nearest(arr, off.x, off.y, w, h, 28f * density)
                            if (i < 0) {
                                val n = arr.copyOf(arr.size + 2)
                                n[arr.size] = (off.x / w).coerceIn(0f, 1f); n[arr.size + 1] = (1f - off.y / h).coerceIn(0f, 1f)
                                st.fxEdit(true) { it.curves[ch] = n }
                                i = arr.size / 2
                            }
                            drag = i
                        },
                        onDragEnd = { drag = -1; st.fxCommit() },
                        onDragCancel = { drag = -1; st.fxCommit() },
                        onDrag = { change, _ ->
                            change.consumeAllChanges()
                            val w = size.width.toFloat(); val h = size.height.toFloat()
                            val arr = current().copyOf()
                            if (drag in 0 until arr.size / 2) {
                                arr[drag * 2] = (change.position.x / w).coerceIn(0f, 1f)
                                arr[drag * 2 + 1] = (1f - change.position.y / h).coerceIn(0f, 1f)
                                st.fxEdit(true) { it.curves[ch] = arr }
                            }
                        },
                    )
                },
        ) {
            val w = size.width; val h = size.height
            for (i in 1..3) {
                drawLine(p.cardBorder, Offset(w * i / 4f, 0f), Offset(w * i / 4f, h), 1f)
                drawLine(p.cardBorder, Offset(0f, h * i / 4f), Offset(w, h * i / 4f), 1f)
            }
            drawLine(p.muted.copy(alpha = 0.4f), Offset(0f, h), Offset(w, 0f), 1f)
            val path = Path()
            for (i in 0 until 256) {
                val x = i / 255f * w; val y = (1f - lut[i]) * h
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, lineColor, style = Stroke(width = 2.5f * density, cap = StrokeCap.Round))
            for (i in 0 until pts.size / 2) {
                val c = Offset(pts[i * 2] * w, (1f - pts[i * 2 + 1]) * h)
                drawCircle(Color.White, 7f * density, c)
                drawCircle(lineColor, 5f * density, c)
            }
        }
    }
}

// ---------------------------------------------------------------- effects (filters)

@Composable
internal fun FilterPanel(st: EdState) {
    val e = st.e
    @Suppress("UNUSED_VARIABLE") val rev = st.doc.rev
    val l = st.fxLayer()
    var delMode by remember { mutableStateOf(false) }
    val names = remember(st.presetRev) { st.presetNames() }
    IPanel(310.dp) {
        if (l == null) { NeedBitmap(st); return@IPanel }
        val fx = l.fx ?: Fx()
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            e.filterGroups.forEachIndexed { i, n -> IChip(n, st.fxGroup == i) { st.fxGroup = i } }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (st.fxGroup == 0) IChip(e.filterNames[0], fx.filter == 0) { st.fxEdit(false) { it.filter = 0 }; st.fxCommit() }
            for (i in 1 until Fx.F_COUNT) if (Fx.FILTER_GROUP[i] == st.fxGroup) {
                IChip(e.filterNames[i], fx.filter == i) { st.fxEdit(false) { it.filter = i; if (it.intensity <= 0f) it.intensity = 1f }; st.fxCommit() }
            }
        }
        if (fx.filter != 0) ISlider(e.intensity, fx.intensity * 100f, 0f, 100f, { v -> st.fxEdit(true) { it.intensity = v / 100f } }, { st.fxCommit() }, suffix = "%")
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ISmallBtn(e.resetFx, l.fx != null) { st.fxReset(true) }
            CompareBtn(st)
            ISmallBtn(e.savePreset, l.fx != null) { st.presetDlg = true }
        }
        Text(e.presets, color = LocalPalette.current.muted, fontSize = 13.sp)
        if (names.isEmpty()) Text(e.noPresets, color = LocalPalette.current.muted, fontSize = 12.sp, lineHeight = 17.sp)
        else Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            names.forEach { n -> IChip(if (delMode) "× $n" else n, delMode) { if (delMode) st.deletePreset(n) else st.applyPreset(n) } }
            ISmallBtn(e.deleteMode) { delMode = !delMode }
        }
    }
}

// ---------------------------------------------------------------- selection

@Composable
internal fun SelectionPanel(st: EdState) {
    val e = st.e
    @Suppress("UNUSED_VARIABLE") val rev = st.sel?.rev
    @Suppress("UNUSED_VARIABLE") val r2 = st.doc.rev
    IPanel(310.dp) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            e.selShapes.forEachIndexed { i, n -> IChip(n, st.selShape == i) { st.selShape = i } }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            e.selModes.forEachIndexed { i, n -> IChip(n, st.selMode == i) { st.selMode = i } }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ISmallBtn(e.selAll) { st.selAll() }
            ISmallBtn(e.selNone) { st.selNone() }
            ISmallBtn(e.selInvert) { st.selInvert() }
        }
        ISlider(e.selGrow, st.growPx, 1f, 100f, { st.growPx = it }, suffix = " px")
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ISmallBtn(e.selGrow) { st.selGrow(st.growPx.roundToInt()) }
            ISmallBtn(e.selShrink) { st.selGrow(-st.growPx.roundToInt()) }
        }
        ISlider(e.selFeather, st.featherPx, 1f, 100f, { st.featherPx = it }, suffix = " px")
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ISmallBtn(e.selFeather) { st.selFeather(st.featherPx.roundToInt()) }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ISmallBtn(e.copyL) { st.selCopy() }
            ISmallBtn(e.cutL) { st.selCut() }
            ISmallBtn(e.pasteL, ImgClip.has) { st.selPaste() }
            ISmallBtn(e.fillSel) { st.selFill() }
            ISmallBtn(e.deleteSel) { st.selDelete() }
            ISmallBtn(e.selToMask) { st.selToMask() }
        }
        IColorRow(st.brush.color, { st.brush.color = it; st.brushChanged(); st.savePrefs() }, { st.colorDlg = 1 })
        Text(e.selHint, color = LocalPalette.current.muted, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

// ---------------------------------------------------------------- assets

@Composable
private fun ATile(onTap: () -> Unit, onLong: () -> Unit, fav: Boolean, content: @Composable BoxScope.() -> Unit) {
    val p = LocalPalette.current
    Box(
        Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)).background(p.field).border(if (fav) 2.dp else 0.dp, if (fav) p.accent else Color.Transparent, RoundedCornerShape(10.dp))
            .pointerInput(Unit) { detectTapGestures(onTap = { onTap() }, onLongPress = { onLong() }) },
        contentAlignment = Alignment.Center, content = content,
    )
}

@Composable
internal fun AssetsPanel(st: EdState, onImport: () -> Unit) {
    val e = st.e
    val ctx = LocalContext.current
    val p = LocalPalette.current
    @Suppress("UNUSED_VARIABLE") val rev = st.assetRev
    val favs = remember(st.assetRev) { ImgAssets.favs(ctx) }
    val mine = remember(st.assetRev) { ImgAssets.list(ctx) }
    fun toggle(key: String) { ImgAssets.toggleFav(ctx, key); st.assetRev++ }
    IPanel(310.dp) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            e.assetTabs.forEachIndexed { i, n -> IChip(n, st.assetTab == i) { st.assetTab = i } }
        }
        @Composable fun emojiTile(em: String) { ATile({ st.addEmoji(em) }, { toggle("e:$em") }, favs.contains("e:$em")) { Text(em, fontSize = 26.sp) } }
        @Composable fun patTile(i: Int) {
            ATile({ st.addPattern(i) }, { toggle("p:$i") }, favs.contains("p:$i")) { Text(e.patternNames[i], color = p.text, fontSize = 10.sp, maxLines = 2) }
        }
        @Composable fun gradTile(i: Int) {
            val g = ImgAssets.GRADIENTS[i]
            ATile({ st.addGradientLayer(i) }, { toggle("g:$i") }, favs.contains("g:$i")) {
                Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(g.first), Color(g.second)))))
            }
        }
        @Composable fun frameTile(i: Int) {
            ATile({ st.addFrame(i) }, { toggle("f:$i") }, favs.contains("f:$i")) { Text(e.frameNames[i], color = p.text, fontSize = 10.sp, maxLines = 2) }
        }
        @Composable fun userTile(f: File) {
            val bmp = remember(f.path) {
                try {
                    val o = BitmapFactory.Options().also { it.inSampleSize = 8 }
                    BitmapFactory.decodeFile(f.path, o)?.asImageBitmap()
                } catch (x: Throwable) { null }
            }
            ATile({ st.addUserAsset(f) }, { toggle("u:${f.name}") }, favs.contains("u:${f.name}")) {
                if (bmp != null) Image(bmp, null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(3.dp))
            }
        }
        when (st.assetTab) {
            0 -> {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    e.emojiCats.forEachIndexed { i, n -> IChip(n, st.emojiCat == i) { st.emojiCat = i } }
                }
                ImgAssets.EMOJI[st.emojiCat].second.chunked(6).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { row.forEach { emojiTile(it) } }
                }
            }
            1 -> {
                IColorRow(st.brush.color, { st.brush.color = it; st.brushChanged(); st.savePrefs() }, { st.colorDlg = 1 })
                (0 until ImgAssets.FRAMES).chunked(5).forEach { row -> Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { row.forEach { frameTile(it) } } }
            }
            2 -> {
                IColorRow(st.brush.color, { st.brush.color = it; st.brushChanged(); st.savePrefs() }, { st.colorDlg = 1 })
                (0 until ImgAssets.PATTERNS).chunked(5).forEach { row -> Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { row.forEach { patTile(it) } } }
            }
            3 -> {
                ImgAssets.GRADIENTS.indices.chunked(5).forEach { row -> Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { row.forEach { gradTile(it) } } }
                ISmallBtn(e.addGradientBtn) { st.addGradientLayer(0) }
            }
            4 -> {
                ISmallBtn(e.importAsset) { onImport() }
                if (mine.isEmpty()) Text(e.noAssets, color = p.muted, fontSize = 12.sp, lineHeight = 17.sp)
                mine.chunked(5).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { f ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                userTile(f)
                                Text("×", color = p.muted, fontSize = 14.sp, modifier = Modifier.clickable { ImgAssets.delete(f); st.assetRev++ }.padding(horizontal = 10.dp))
                            }
                        }
                    }
                }
            }
            else -> {
                val keys = favs.sorted()
                if (keys.isEmpty()) Text("☆", color = p.muted, fontSize = 20.sp)
                keys.chunked(6).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { k ->
                            val v = k.substring(2)
                            when (k[0]) {
                                'e' -> emojiTile(v)
                                'p' -> v.toIntOrNull()?.let { if (it in 0 until ImgAssets.PATTERNS) patTile(it) }
                                'g' -> v.toIntOrNull()?.let { if (it in ImgAssets.GRADIENTS.indices) gradTile(it) }
                                'f' -> v.toIntOrNull()?.let { if (it in 0 until ImgAssets.FRAMES) frameTile(it) }
                                'u' -> { val f = File(ImgAssets.dir(ctx), v); if (f.exists()) userTile(f) }
                            }
                        }
                    }
                }
            }
        }
        Text(e.assetHint, color = p.muted, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

// ---------------------------------------------------------------- layers sheet (groups, masks, multi-select)

@Composable
internal fun LayersSheet(st: EdState, onAddImage: () -> Unit) {
    val p = LocalPalette.current
    val e = st.e
    val doc = st.doc
    @Suppress("UNUSED_VARIABLE") val rev = doc.rev
    var addMenu by remember { mutableStateOf(false) }
    val act = doc.active()
    val rows = ArrayList<Pair<Layer, Int>>()
    for (l in doc.childrenOf(0L).reversed()) {
        rows.add(l to 0)
        if (l.kind == LKind.GROUP && !l.collapsed) for (m in doc.childrenOf(l.id).reversed()) rows.add(m to 1)
    }
    Column(Modifier.fillMaxWidth().height(380.dp).background(p.card)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(e.layersTitle, color = p.text, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Box {
                IIconBtn(Icons.Default.Add, tint = p.accent) { addMenu = true }
                DropdownMenu(expanded = addMenu, onDismissRequest = { addMenu = false }) {
                    DropdownMenuItem(onClick = { addMenu = false; onAddImage() }) { Text(e.addImage, color = p.text) }
                    DropdownMenuItem(onClick = { addMenu = false; st.step("add") { doc.addDraw(e.layerDraw) } }) { Text(e.addDraw, color = p.text) }
                    DropdownMenuItem(onClick = { addMenu = false; st.step("add") { doc.addText(e.layerText) } }) { Text(e.addTextL, color = p.text) }
                    DropdownMenuItem(onClick = { addMenu = false; st.step("add") { doc.addShape(0, e.layerShape) } }) { Text(e.addShapeL, color = p.text) }
                    DropdownMenuItem(onClick = { addMenu = false; st.step("add") { doc.addFill(st.brush.color, e.layerFill) } }) { Text(e.addFillL, color = p.text) }
                    DropdownMenuItem(onClick = { addMenu = false; st.step("gradient") { doc.addGradient(e.layerGradient, 0xFFFF9A44.toInt(), 0xFFFC6076.toInt()) } }) { Text(e.layerGradient, color = p.text) }
                    DropdownMenuItem(onClick = { addMenu = false; st.step("group") { doc.addGroup(e.layerGroup) } }) { Text(e.groupBtn, color = p.text) }
                }
            }
            IIconBtn(AppIcons.ArrowDown) { st.sheet = 0 }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            for ((l, indent) in rows) {
                val sel = l.id == doc.activeId
                val sibCount = doc.layers.count { doc.parentOf(it) == doc.parentOf(l) }
                val sibIdx = doc.layers.filter { doc.parentOf(it) == doc.parentOf(l) }.indexOf(l)
                Row(
                    Modifier.fillMaxWidth().padding(start = (indent * 22).dp).clip(RoundedCornerShape(10.dp))
                        .background(if (sel) p.accent.copy(alpha = 0.16f) else p.field)
                        .clickable { if (st.multiMode) st.toggleMulti(l.id) else { doc.activeId = l.id; doc.touch() } }.padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (st.multiMode) Box(
                        Modifier.size(22.dp).clip(RoundedCornerShape(5.dp)).background(if (st.multi.contains(l.id)) p.accent else p.card).border(1.dp, p.cardBorder, RoundedCornerShape(5.dp)),
                        contentAlignment = Alignment.Center,
                    ) { if (st.multi.contains(l.id)) Text("✓", color = p.onAccent, fontSize = 13.sp) }
                    LayerThumb(l, 38.dp)
                    Column(Modifier.weight(1f)) {
                        Text(l.name.ifEmpty { "-" }, color = p.text, fontSize = 14.sp, maxLines = 1, fontWeight = if (sel) FontWeight.Bold else null)
                        val tags = (if (l.mask != null) "▣ " else "") + (if (l.fx != null) "✦ " else "") + (if (l.clip) "⤵ " else "") + (if (l.alphaLock) "◫ " else "")
                        if (tags.isNotEmpty()) Text(tags, color = p.muted, fontSize = 11.sp)
                    }
                    if (l.kind == LKind.GROUP) IIconBtn(if (l.collapsed) AppIcons.ArrowDown else AppIcons.ArrowUp, size = 34.dp) { l.collapsed = !l.collapsed; doc.touch() }
                    IIconBtn(if (l.visible) AppIcons.Eye else AppIcons.EyeOff, size = 34.dp) { l.visible = !l.visible; doc.commit(e.stepNames["edit"] ?: "~") }
                    IIconBtn(if (l.locked) AppIcons.Lock else AppIcons.LockOpen, size = 34.dp) { l.locked = !l.locked; doc.commit(e.stepNames["edit"] ?: "~") }
                    IIconBtn(AppIcons.ArrowUp, size = 34.dp, enabled = sibIdx < sibCount - 1) { st.step("order") { doc.move(l, true) } }
                    IIconBtn(AppIcons.ArrowDown, size = 34.dp, enabled = sibIdx > 0) { st.step("order") { doc.move(l, false) } }
                }
            }
            Text(e.layerHint, color = p.muted, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 4.dp, start = 4.dp))
            if (st.multiMode) {
                Text(e.multiHint, color = p.muted, fontSize = 12.sp, lineHeight = 17.sp)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ISmallBtn(e.alignL) { st.alignMulti(0, -1) }
                    ISmallBtn(e.alignCH) { st.alignMulti(1, -1) }
                    ISmallBtn(e.alignR) { st.alignMulti(2, -1) }
                    ISmallBtn(e.alignT) { st.alignMulti(-1, 0) }
                    ISmallBtn(e.alignCV) { st.alignMulti(-1, 1) }
                    ISmallBtn(e.alignB) { st.alignMulti(-1, 2) }
                }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ISmallBtn(e.distH) { st.distribute(true) }
                    ISmallBtn(e.distV) { st.distribute(false) }
                    ISmallBtn(e.groupBtn) { st.groupMulti() }
                }
            }
            IChip(e.multiSel, st.multiMode) { st.multiMode = !st.multiMode; st.multi.clear() }
            if (act != null) {
                ISlider(e.opacity, act.opacity * 100f, 0f, 100f, { act.opacity = it / 100f; doc.touch() }, { doc.commit(e.stepNames["edit"] ?: "~") }, suffix = "%")
                Text(e.blend, color = p.muted, fontSize = 13.sp)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    e.blendNames.forEachIndexed { i, n -> IChip(n, act.blend == i) { act.blend = i; doc.commit(e.stepNames["edit"] ?: "~") } }
                }
                val hasSibBelow = doc.layers.filter { doc.parentOf(it) == doc.parentOf(act) }.indexOf(act) > 0
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ISmallBtn(e.rename) { st.layerRename = act.id }
                    ISmallBtn(e.duplicate) { st.step("add") { doc.duplicate(act, e.copySuffix) } }
                    ISmallBtn(e.mergeDown, hasSibBelow) { st.step("merge") { doc.mergeDown(act, e.layerMerged) } }
                    ISmallBtn(e.delete) { st.deleteActive() }
                    ISmallBtn(e.flatten, doc.layers.size > 1) { st.flattenDlg = true }
                }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (act.kind != LKind.GROUP) IChip(e.clipToBelow, act.clip) { act.clip = !act.clip; doc.commit(e.stepNames["clip"] ?: "~") }
                    if (act.hasBitmap) IChip(e.alphaLockL, act.alphaLock) { act.alphaLock = !act.alphaLock; doc.commit(e.stepNames["edit"] ?: "~") }
                    if (act.kind == LKind.GROUP) ISmallBtn(e.ungroupBtn) { st.step("group") { doc.ungroup(act) } }
                    else if (doc.parentOf(act) != 0L) ISmallBtn(e.outOfGroup) { st.step("group") { act.parent = 0L } }
                }
                if (act.hasBitmap) {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (act.mask == null) ISmallBtn(e.addMask) { st.addMask(act) }
                        else {
                            IChip(e.maskOnL, act.maskOn) { act.maskOn = !act.maskOn; doc.commit(e.stepNames["mask"] ?: "~") }
                            IChip(e.maskPaint, st.maskEdit) { st.maskEdit = !st.maskEdit; if (st.maskEdit) { st.tool = ETool.SELECT; st.pick(ETool.DRAW) } }
                            ISmallBtn(e.delMask) { st.deleteMask(act) }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- settings

@Composable
internal fun SettingsDialog(st: EdState) {
    val e = st.e
    val p = LocalPalette.current
    val ctx = LocalContext.current
    val pr = remember { ImgStore.prefs(ctx) }
    var fmt by remember { mutableStateOf(pr.getInt("x_fmt", ImgExport.PNG)) }
    var quality by remember { mutableStateOf(pr.getFloat("x_q", 92f)) }
    val close = { pr.edit().putInt("x_fmt", fmt).putFloat("x_q", quality).apply(); st.savePrefs(); st.settingsDlg = false }
    AppDialog(e.settings, close, buttons = { DlgBtn(e.ok, true, onClick = close) }) {
        Column(Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IChip(e.grid, st.showGrid) { st.showGrid = !st.showGrid }
                IChip(e.snap, st.snap) { st.snap = !st.snap }
                IChip(e.pressureL, st.usePressure) { st.usePressure = !st.usePressure }
            }
            Text(e.stylusHint, color = p.muted, fontSize = 12.sp, lineHeight = 17.sp)
            Text(e.defFormat, color = p.muted, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("PNG", "JPEG", "WebP").forEachIndexed { i, n -> IChip(n, fmt == i) { fmt = i } } }
            ISlider(e.defQuality, quality, 10f, 100f, { quality = it }, suffix = "%")
            ISmallBtn(e.clearCache) { FxCache.clear(); st.doc.rev++; st.toast(e.cacheCleared) }
            Text(e.licenses, color = p.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(e.licenseText, color = p.muted, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}
