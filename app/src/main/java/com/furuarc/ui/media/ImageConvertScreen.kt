package com.furuarc.ui.media

// ======================= Media Asset Converter menu =======================

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.media.ImageConv
import com.furuarc.core.media.ImageOpts
import com.furuarc.core.media.MediaFormats
import com.furuarc.core.media.MediaPresets
import com.furuarc.i18n.mediaStr
import com.furuarc.jobs.MediaItem
import com.furuarc.jobs.MediaTask
import com.furuarc.ui.components.AppDropdown
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.DetailHint
import com.furuarc.ui.components.SectionLabel
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.components.Text
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ImageConvertScreen(onBack: () -> Unit) {
    val m = mediaStr(LocalLang.current)
    val ctx = LocalContext.current
    var src by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var isFolder by remember { mutableStateOf(false) }
    var fmtSel by remember { mutableStateOf(0) } // 0 = Follow Source, 1.. = PNG, JPG, WEBP
    var resize by remember { mutableStateOf(0) }
    var pct by remember { mutableStateOf(50) }
    var boxW by remember { mutableStateOf("") }
    var boxH by remember { mutableStateOf("") }
    var keepRatio by remember { mutableStateOf(true) }
    var mult by remember { mutableStateOf(0) }
    var rotate by remember { mutableStateOf(0) }
    var bg by remember { mutableStateOf(0) }
    var dither by remember { mutableStateOf(true) }
    var cMode by remember { mutableStateOf(0) }
    var cPct by remember { mutableStateOf(100) }
    var cKb by remember { mutableStateOf("") }
    var cUnit by remember { mutableStateOf(0) } // 0 = KB, 1 = MB (display of the Estimated size field)
    var onlyOver by remember { mutableStateOf(false) }
    var thr by remember { mutableStateOf("") }
    var dims by remember { mutableStateOf<List<Pair<Int, Int>>>(emptyList()) }
    val multVals = intArrayOf(0, 2, 4, 8, 16, 24, 32, 48, 64)

    // source pixel size: used to auto-fill the Width/Height fields and check their limits
    LaunchedEffect(src, resize == 2) {
        dims = if (resize != 2) emptyList() else withContext(Dispatchers.IO) { src.mapNotNull { ImageConv.bounds(ctx, it.uri) } }
    }
    LaunchedEffect(dims) {
        if (dims.isNotEmpty() && boxW.isEmpty() && boxH.isEmpty()) {
            boxW = dims[0].first.toString()
            boxH = dims[0].second.toString()
        }
    }

    fun snapshot(): Map<String, String> = mapOf(
        "fmt" to fmtSel.toString(), "resize" to resize.toString(), "pct" to pct.toString(), "w" to boxW, "h" to boxH,
        "keep" to flagStr(keepRatio), "mult" to mult.toString(), "rot" to rotate.toString(), "bg" to bg.toString(),
        "dither" to flagStr(dither), "cMode" to cMode.toString(), "cPct" to cPct.toString(), "cKb" to cKb,
        "only" to flagStr(onlyOver), "thr" to thr,
    )
    fun restore(r: Map<String, String>) {
        fmtSel = r.int("fmt", 0); resize = r.int("resize", 0); pct = r.int("pct", 50); boxW = r.str("w", ""); boxH = r.str("h", "")
        keepRatio = r.flag("keep", true); mult = r.int("mult", 0); rotate = r.int("rot", 0); bg = r.int("bg", 0)
        dither = r.flag("dither", true); cMode = r.int("cMode", 0); cPct = r.int("cPct", 100); cKb = r.str("cKb", ""); cUnit = 0
        onlyOver = r.flag("only", false); thr = r.str("thr", "")
    }
    val builtins = listOf(
        Pair(m.presetImage1, mapOf("fmt" to "1", "cMode" to "0", "cPct" to "80")),
        Pair(m.presetImage2, mapOf("fmt" to "2", "cMode" to "0", "cPct" to "70")),
        Pair(m.presetImageTileset, mapOf("fmt" to "1", "resize" to "1", "pct" to "50", "mult" to "7")),
        Pair(m.presetImageRenpy, mapOf("fmt" to "3", "cMode" to "0", "cPct" to "85")),
        Pair(m.presetImageKiri, mapOf("fmt" to "1", "cMode" to "0", "cPct" to "100")),
    )

    fun fmtFor(name: String): Int? = if (fmtSel == 0) MediaFormats.image(extOf(name)) else fmtSel - 1
    val formatBad = fmtSel == 0 && src.any { fmtFor(it.name) == null }
    val bw = boxW.toIntOrNull() ?: 0
    val bh = boxH.toIntOrNull() ?: 0
    val sizeOver = resize == 2 && dims.isNotEmpty() && (bw > dims.maxOf { it.first } || bh > dims.maxOf { it.second })
    val kbOver = cMode == 1 && sizeOverSource(cKb, src)
    val valid = !formatBad && (resize != 2 || (bw > 0 || bh > 0)) && !sizeOver && !kbOver
    val comp = Comp(cMode, cPct, cKb.toLongOrNull() ?: 0L, onlyOver && isFolder, thr.toLongOrNull() ?: 0L)

    MediaScaffold(
        kind = 1, title = m.imageTitle, onBack = onBack, fixedExts = ImageConv.EXTS, defaultTextExts = "",
        optionsValid = valid,
        onItems = { src = it },
        onFolderMode = { isFolder = it },
        estimate = { list ->
            if (formatBad) null else {
                val scale = if (resize == 1) (pct / 100.0) * (pct / 100.0) else 1.0
                estimateBytes(list, comp) { item, q ->
                    val qf = q / 100.0
                    val r = if (fmtFor(item.name) == 0) 0.3 + 0.7 * qf else 0.1 + 0.9 * qf * qf
                    r * scale
                }
            }
        },
        makeTask = {
            MediaPresets.save(1, MediaPresets.LAST, snapshot())
            MediaTask(
                { n -> baseName(n) + "." + (fmtFor(n)?.let { ImageConv.outExt(it) } ?: extOf(n)) },
            ) { ctl, item, sink ->
                val f = fmtFor(item.name) ?: throw java.io.IOException(m.formatNA)
                val (tb, q) = comp.forItem(item.size)
                val o = ImageOpts(f, q, resize, pct, bw, bh, keepRatio, rotate * 90, bg == 0, tb, multVals[mult], dither)
                ImageConv.convert(ctl, item.uri, o, sink)
            }
        },
    ) { sec ->
        litem { AppDropdown(m.imgFormat, fmtSel.toString(), formatOptions(m, m.imgFormats)) { fmtSel = it.toInt() } }
        if (formatBad) litem { RedText(m.formatNA) }
        compressBlock(m, m.imgCompress, m.imgCompressHint, cMode, { cMode = it }, cPct, { cPct = it }, cKb, { cKb = it }, cUnit, { cUnit = it }, src, isFolder, onlyOver, { onlyOver = it }, thr, { thr = it })
        if (fmtSel == 0 || fmtSel == 1) {
            litem { CheckRow(m.imgDither, dither) { dither = it } }
            if (dither) item { DetailHint(m.imgDitherHint) }
        }
        section(sec, "image", m.secImage) {
            pitem { SectionLabel(m.imgResize) }
            pitem { SegmentedChips(m.imgResizeOpts, resize, 14.sp) { resize = it } }
            if (resize == 1) pitem { PercentSlider(m.imgPercent, pct, 1, 100) { pct = it } }
            if (resize == 2) {
                pitem {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) {
                            AppTextField(
                                value = boxW,
                                onValueChange = { v ->
                                    boxW = digits(v, 5)
                                    val d = dims.firstOrNull()
                                    val w = boxW.toIntOrNull()
                                    if (keepRatio && d != null && w != null) boxH = Math.round(w.toFloat() * d.second / d.first).toString()
                                },
                                label = m.imgWidth, number = true,
                            )
                        }
                        Text("x", color = LocalPalette.current.muted, fontSize = 16.sp)
                        Box(Modifier.weight(1f)) {
                            AppTextField(
                                value = boxH,
                                onValueChange = { v ->
                                    boxH = digits(v, 5)
                                    val d = dims.firstOrNull()
                                    val h = boxH.toIntOrNull()
                                    if (keepRatio && d != null && h != null) boxW = Math.round(h.toFloat() * d.first / d.second).toString()
                                },
                                label = m.imgHeight, number = true,
                            )
                        }
                    }
                }
                pitem { CheckRow(m.imgKeepRatio, keepRatio) { keepRatio = it } }
                if (sizeOver) pitem { RedText(m.compOver) }
            }
            if (resize != 0) {
                pitem { AppDropdown(m.imgMultiple, mult.toString(), m.imgMultipleOpts.mapIndexed { i, t -> Pair(i.toString(), t) }) { mult = it.toInt() } }
                pitem { DetailHint(m.imgMultipleHint) }
            }
            pitem { SectionLabel(m.imgRotate) }
            pitem { SegmentedChips(listOf("0°", "90°", "180°", "270°"), rotate, 14.sp) { rotate = it } }
            if (fmtSel == 0 || fmtSel == 2) {
                pitem { SectionLabel(m.imgBg) }
                pitem { SegmentedChips(m.imgBgOpts, bg, 14.sp) { bg = it } }
            }
            pitem { DetailHint(m.imgNote) }
        }
        closedErrors(sec, "image", if (sizeOver) m.compOver else null)
        presetSection(sec, 1, m, builtins, { snapshot() }, { restore(it) })
    }
}

// ======================= Video Asset Converter =======================
