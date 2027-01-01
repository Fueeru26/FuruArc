package com.furuarc.ui.media

// ======================= Media Asset Converter menu =======================

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Switch
import androidx.compose.material.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.media.AudioConv
import com.furuarc.core.media.AudioOpts
import com.furuarc.core.media.ImageConv
import com.furuarc.core.media.ImageOpts
import com.furuarc.core.media.MEDIA_OK
import com.furuarc.core.media.MEDIA_SKIP
import com.furuarc.core.media.MediaFormats
import com.furuarc.core.media.MediaPresets
import com.furuarc.core.media.MixedConv
import com.furuarc.core.media.VideoConv
import com.furuarc.core.media.VideoOpts
import com.furuarc.i18n.mediaStr
import com.furuarc.jobs.MediaItem
import com.furuarc.jobs.MediaTask
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.AppDropdown
import com.furuarc.ui.components.DetailHint
import com.furuarc.ui.components.SectionLabel
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.components.Text
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.tools.Hint
import com.furuarc.core.common.formatFileSize

/** File types processed by the Mixed Asset Converter; [copyOthers] = unrecognized files are copied as is. */
internal data class MixedFilter(val audio: Boolean, val image: Boolean, val video: Boolean, val copyOthers: Boolean) {
    fun allows(c: Int): Boolean = when (c) { 0 -> audio; 1 -> image; 2 -> video; else -> false }
}

/** Section title per type: tap the title = open/close the rules, switch on the right = process this type or not. */
@Composable
private fun MixedHeader(title: String, note: String?, open: Boolean, enabled: Boolean, available: Boolean, onToggle: () -> Unit, onEnabled: (Boolean) -> Unit) {
    val p = LocalPalette.current
    val live = available && enabled
    AppCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).clickable(enabled = live) { onToggle() }.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, color = if (live) p.text else p.muted, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 21.sp)
                    if (note != null) Text(note, color = p.muted, fontSize = 12.sp, lineHeight = 17.sp)
                }
                if (live) Text(if (open) "−" else "+", color = p.accent, fontSize = 20.sp, modifier = Modifier.padding(horizontal = 12.dp))
            }
            Switch(
                checked = live, onCheckedChange = { onEnabled(it) }, enabled = available,
                colors = SwitchDefaults.colors(checkedThumbColor = p.accent, checkedTrackColor = p.accent.copy(alpha = 0.5f)),
            )
        }
    }
}

@Composable
fun MixedConvertScreen(onBack: () -> Unit) {
    val m = mediaStr(LocalLang.current)
    val ctx = LocalContext.current
    var src by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var scan by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var inPlace by remember { mutableStateOf(false) }
    var onA by remember { mutableStateOf(true) }
    var onI by remember { mutableStateOf(true) }
    var onV by remember { mutableStateOf(true) }
    var copyOthers by remember { mutableStateOf(false) }
    // audio
    var aFmt by remember { mutableStateOf(0) }
    var aKbps by remember { mutableStateOf("0") }
    var aRate by remember { mutableStateOf("0") }
    var aCh by remember { mutableStateOf(0) }
    var aVol by remember { mutableStateOf(100) }
    var aNorm by remember { mutableStateOf(0) }
    var aTrim by remember { mutableStateOf(false) }
    var aLoop by remember { mutableStateOf(true) }
    var aMode by remember { mutableStateOf(0) }
    var aPct by remember { mutableStateOf(100) }
    var aKb by remember { mutableStateOf("") }
    var aUnit by remember { mutableStateOf(0) }
    var aOnly by remember { mutableStateOf(false) }
    var aThr by remember { mutableStateOf("") }
    // image
    var iFmt by remember { mutableStateOf(0) }
    var iResize by remember { mutableStateOf(0) }
    var iScale by remember { mutableStateOf(50) }
    var iMult by remember { mutableStateOf(0) }
    var iRot by remember { mutableStateOf(0) }
    var iBg by remember { mutableStateOf(0) }
    var iDither by remember { mutableStateOf(true) }
    var iMode by remember { mutableStateOf(0) }
    var iPct by remember { mutableStateOf(100) }
    var iKb by remember { mutableStateOf("") }
    var iUnit by remember { mutableStateOf(0) }
    var iOnly by remember { mutableStateOf(false) }
    var iThr by remember { mutableStateOf("") }
    // video
    var vFmt by remember { mutableStateOf(0) }
    var vRes by remember { mutableStateOf("0") }
    var vKbps by remember { mutableStateOf("0") }
    var vFps by remember { mutableStateOf(0) }
    var vAudio by remember { mutableStateOf(0) }
    var vMode by remember { mutableStateOf(0) }
    var vPct by remember { mutableStateOf(100) }
    var vKb by remember { mutableStateOf("") }
    var vUnit by remember { mutableStateOf(0) }
    var vOnly by remember { mutableStateOf(false) }
    var vThr by remember { mutableStateOf("") }
    val multVals = intArrayOf(0, 2, 4, 8, 16, 24, 32, 48, 64)
    val fpsVals = intArrayOf(0, 30, 24, 15)

    fun snapshot(): Map<String, String> = mapOf(
        "onA" to flagStr(onA), "onI" to flagStr(onI), "onV" to flagStr(onV), "copy" to flagStr(copyOthers),
        "a_fmt" to aFmt.toString(), "a_kbps" to aKbps, "a_rate" to aRate, "a_ch" to aCh.toString(), "a_vol" to aVol.toString(),
        "a_norm" to aNorm.toString(), "a_trim" to flagStr(aTrim), "a_loop" to flagStr(aLoop),
        "a_cMode" to aMode.toString(), "a_cPct" to aPct.toString(), "a_cKb" to aKb, "a_only" to flagStr(aOnly), "a_thr" to aThr,
        "i_fmt" to iFmt.toString(), "i_resize" to iResize.toString(), "i_scale" to iScale.toString(), "i_mult" to iMult.toString(),
        "i_rot" to iRot.toString(), "i_bg" to iBg.toString(), "i_dither" to flagStr(iDither),
        "i_cMode" to iMode.toString(), "i_cPct" to iPct.toString(), "i_cKb" to iKb, "i_only" to flagStr(iOnly), "i_thr" to iThr,
        "v_fmt" to vFmt.toString(), "v_res" to vRes, "v_kbps" to vKbps, "v_fps" to vFps.toString(), "v_audio" to vAudio.toString(),
        "v_cMode" to vMode.toString(), "v_cPct" to vPct.toString(), "v_cKb" to vKb, "v_only" to flagStr(vOnly), "v_thr" to vThr,
    )
    fun restore(r: Map<String, String>) {
        onA = r.flag("onA", true); onI = r.flag("onI", true); onV = r.flag("onV", true); copyOthers = r.flag("copy", false)
        aFmt = r.int("a_fmt", 0); aKbps = r.str("a_kbps", "0"); aRate = r.str("a_rate", "0"); aCh = r.int("a_ch", 0); aVol = r.int("a_vol", 100)
        aNorm = r.int("a_norm", 0); aTrim = r.flag("a_trim", false); aLoop = r.flag("a_loop", true)
        aMode = r.int("a_cMode", 0); aPct = r.int("a_cPct", 100); aKb = r.str("a_cKb", ""); aUnit = 0; aOnly = r.flag("a_only", false); aThr = r.str("a_thr", "")
        iFmt = r.int("i_fmt", 0); iResize = r.int("i_resize", 0).coerceIn(0, 1); iScale = r.int("i_scale", 50); iMult = r.int("i_mult", 0)
        iRot = r.int("i_rot", 0); iBg = r.int("i_bg", 0); iDither = r.flag("i_dither", true)
        iMode = r.int("i_cMode", 0); iPct = r.int("i_cPct", 100); iKb = r.str("i_cKb", ""); iUnit = 0; iOnly = r.flag("i_only", false); iThr = r.str("i_thr", "")
        vFmt = r.int("v_fmt", 0); vRes = r.str("v_res", "0"); vKbps = r.str("v_kbps", "0"); vFps = r.int("v_fps", 0); vAudio = r.int("v_audio", 0)
        vMode = r.int("v_cMode", 0); vPct = r.int("v_cPct", 100); vKb = r.str("v_cKb", ""); vUnit = 0; vOnly = r.flag("v_only", false); vThr = r.str("v_thr", "")
    }
    val builtins = listOf(
        Pair(m.presetMixRpgm, mapOf("a_fmt" to "2", "a_kbps" to "96", "i_fmt" to "1", "v_fmt" to "3", "v_res" to "720", "v_cMode" to "0", "v_cPct" to "70")),
        Pair(m.presetMixRenpy, mapOf("a_fmt" to "2", "a_kbps" to "128", "i_fmt" to "3", "i_cMode" to "0", "i_cPct" to "85", "v_fmt" to "3", "v_res" to "720", "v_cMode" to "0", "v_cPct" to "70")),
        Pair(m.presetMixKiri, mapOf("a_fmt" to "3", "a_rate" to "44100", "i_fmt" to "1", "i_cPct" to "100", "v_fmt" to "1", "v_res" to "720", "v_cMode" to "0", "v_cPct" to "70")),
    )

    fun aFor(name: String): Int? = if (aFmt == 0) MediaFormats.audio(extOf(name)) else aFmt - 1
    fun iFor(name: String): Int? = if (iFmt == 0) MediaFormats.image(extOf(name)) else iFmt - 1
    fun vFor(name: String): Int? = if (vFmt == 0) MediaFormats.video(extOf(name)) else vFmt - 1
    val la = src.filter { MixedConv.classOf(it.name) == 0 }
    val li = src.filter { MixedConv.classOf(it.name) == 1 }
    val lv = src.filter { MixedConv.classOf(it.name) == 2 }
    val lu = src.filter { MixedConv.classOf(it.name) < 0 }
    val stat = remember(scan) {
        val n = LongArray(4)
        val sz = LongArray(4)
        for (x in scan) {
            val c = MixedConv.classOf(x.name).let { if (it < 0) 3 else it }
            n[c]++
            sz[c] += x.size
        }
        Pair(n, sz)
    }
    val hasScan = scan.isNotEmpty()
    val availA = !hasScan || stat.first[0] > 0
    val availI = !hasScan || stat.first[1] > 0
    val availV = !hasScan || stat.first[2] > 0
    val actA = onA && availA
    val actI = onI && availI
    val actV = onV && availV
    val aBad = actA && aFmt == 0 && la.any { aFor(it.name) == null }
    val iBad = actI && iFmt == 0 && li.any { iFor(it.name) == null }
    val vBad = actV && vFmt == 0 && lv.any { vFor(it.name) == null }
    val kbBad = (actA && aMode == 1 && sizeOverSource(aKb, la)) || (actI && iMode == 1 && sizeOverSource(iKb, li)) || (actV && vMode == 1 && sizeOverSource(vKb, lv))
    val doCopy = copyOthers && !inPlace
    val valid = !aBad && !iBad && !vBad && !kbBad && (actA || actI || actV || doCopy)
    val compA = Comp(aMode, aPct, aKb.toLongOrNull() ?: 0L, aOnly, aThr.toLongOrNull() ?: 0L)
    val compI = Comp(iMode, iPct, iKb.toLongOrNull() ?: 0L, iOnly, iThr.toLongOrNull() ?: 0L)
    val compV = Comp(vMode, vPct, vKb.toLongOrNull() ?: 0L, vOnly, vThr.toLongOrNull() ?: 0L)

    fun estI(list: List<MediaItem>): Long {
        val scale = if (iResize == 1) (iScale / 100.0) * (iScale / 100.0) else 1.0
        return estimateBytes(list, compI) { item, q ->
            val qf = q / 100.0
            val r = if (iFor(item.name) == 0) 0.3 + 0.7 * qf else 0.1 + 0.9 * qf * qf
            r * scale
        }
    }

    MediaScaffold(
        kind = 5, title = m.mixTitle, onBack = onBack, fixedExts = MixedConv.EXTS, defaultTextExts = "",
        optionsValid = valid,
        folderOnly = true,
        mixed = MixedFilter(actA, actI, actV, doCopy),
        onItems = { src = it },
        onScan = { scan = it },
        onInPlace = { inPlace = it },
        estimate = { list ->
            if (aBad || iBad || vBad) null else {
                estimateBytes(list.filter { MixedConv.classOf(it.name) == 0 }, compA) { _, q -> q / 100.0 } +
                    estI(list.filter { MixedConv.classOf(it.name) == 1 }) +
                    estimateBytes(list.filter { MixedConv.classOf(it.name) == 2 }, compV) { _, q -> q / 100.0 } +
                    list.filter { MixedConv.classOf(it.name) < 0 }.sumOf { it.size }
            }
        },
        extraEstimate = { list ->
            val parts = ArrayList<String>()
            val xa = list.filter { MixedConv.classOf(it.name) == 0 }
            val xi = list.filter { MixedConv.classOf(it.name) == 1 }
            val xv = list.filter { MixedConv.classOf(it.name) == 2 }
            if (xa.isNotEmpty()) parts.add(m.mixEstLine(m.mixAudioName, xa.size, formatFileSize(xa.sumOf { it.size }), formatFileSize(estimateBytes(xa, compA) { _, q -> q / 100.0 })))
            if (xi.isNotEmpty()) parts.add(m.mixEstLine(m.mixImageName, xi.size, formatFileSize(xi.sumOf { it.size }), formatFileSize(estI(xi))))
            if (xv.isNotEmpty()) parts.add(m.mixEstLine(m.mixVideoName, xv.size, formatFileSize(xv.sumOf { it.size }), formatFileSize(estimateBytes(xv, compV) { _, q -> q / 100.0 })))
            if (aFmt == 6 && xa.isNotEmpty()) parts.add(m.vorbisFloorNote)
            if (parts.isEmpty()) null else parts.joinToString("\n")
        },
        makeTask = {
            MediaPresets.save(5, MediaPresets.LAST, snapshot())
            val kbpsA = aKbps.toIntOrNull() ?: 0
            val rateA = aRate.toIntOrNull() ?: 0
            val resV = vRes.toIntOrNull() ?: 0
            val kbpsV = vKbps.toIntOrNull() ?: 0
            val inPlaceNow = inPlace
            MediaTask({ n ->
                when (MixedConv.classOf(n)) {
                    0 -> baseName(n) + "." + (aFor(n)?.let { AudioConv.outExt(it) } ?: extOf(n))
                    1 -> baseName(n) + "." + (iFor(n)?.let { ImageConv.outExt(it) } ?: extOf(n))
                    2 -> baseName(n) + "." + (vFor(n)?.let { VideoConv.outExt(it) } ?: extOf(n))
                    else -> n
                }
            }) { ctl, item, sink ->
                when (MixedConv.classOf(item.name)) {
                    0 -> {
                        val f = aFor(item.name) ?: throw java.io.IOException(m.formatNA)
                        val (tb, q) = compA.forItem(item.size)
                        AudioConv.convert(ctl, item.uri, AudioOpts(f, kbpsA, rateA, aCh, aVol, tb, q, aNorm, aTrim, aLoop), sink)
                    }
                    1 -> {
                        val f = iFor(item.name) ?: throw java.io.IOException(m.formatNA)
                        val (tb, q) = compI.forItem(item.size)
                        ImageConv.convert(ctl, item.uri, ImageOpts(f, q, iResize, iScale, 0, 0, true, iRot * 90, iBg == 0, tb, multVals[iMult], iDither), sink)
                    }
                    2 -> {
                        val f = vFor(item.name) ?: throw java.io.IOException(m.formatNA)
                        val (tb, q) = compV.forItem(item.size)
                        // videos one at a time (hardware codec); waiting for a turn can still be cancelled
                        while (!MixedConv.videoGate.tryAcquire(300, java.util.concurrent.TimeUnit.MILLISECONDS)) ctl.check()
                        try {
                            VideoConv.convert(ctl, item.uri, VideoOpts(f, resV, kbpsV, fpsVals[vFps], vAudio == 0, tb, q), sink)
                        } finally {
                            MixedConv.videoGate.release()
                        }
                    }
                    else -> {
                        if (inPlaceNow) {
                            MEDIA_SKIP
                        } else {
                            val os = sink()
                            if (os == null) {
                                MEDIA_SKIP
                            } else {
                                val ins = ctx.contentResolver.openInputStream(item.uri) ?: throw java.io.IOException("Tidak bisa membaca file")
                                ins.use { i -> os.use { o -> i.copyTo(o, 256 * 1024) } }
                                ctl.progress(1f)
                                MEDIA_OK
                            }
                        }
                    }
                }
            }
        },
    ) { sec ->
        item { DetailHint(m.mixIntro) }
        if (hasScan) litem { Hint(m.mixScan(stat.first[0], formatFileSize(stat.second[0]), stat.first[1], formatFileSize(stat.second[1]), stat.first[2], formatFileSize(stat.second[2]), stat.first[3])) }
        if (!inPlace) {
            litem { CheckRow(m.mixCopyOthers, copyOthers) { copyOthers = it } }
            item { DetailHint(m.mixCopyHint) }
        }
        if (!(actA || actI || actV || doCopy)) litem { RedText(m.mixNothing) }

        // ---- Audio ----
        val aOpen = sec.open["mixA"] ?: false
        litem {
            MixedHeader(
                m.mixSec(m.mixAudioName, stat.first[0]).takeIf { hasScan } ?: m.mixAudioName,
                if (!availA) m.mixNoneNote else if (!onA) m.mixOffNote else null,
                aOpen, onA, availA, { sec.open["mixA"] = !aOpen }, { onA = it },
            )
        }
        if (!aOpen && aBad) litem { RedText(m.formatNA) }
        if (aOpen && actA) {
            litem { AppDropdown(m.audFormat, aFmt.toString(), formatOptions(m, m.audFormats)) { aFmt = it.toInt() } }
            if (aBad) litem { RedText(m.formatNA) }
            compressBlock(m, m.audCompress, m.audCompressHint, aMode, { aMode = it }, aPct, { aPct = it }, aKb, { aKb = it }, aUnit, { aUnit = it }, la, true, aOnly, { aOnly = it }, aThr, { aThr = it })
            section(sec, "mixAadv", m.secPolish) {
                if (aFmt != 3 && aFmt != 5) {
                    pitem { AppDropdown(m.audBitrate, aKbps, listOf("0" to m.audBitrateAuto) + listOf("64", "96", "128", "160", "192", "256", "320").map { it to it }) { aKbps = it } }
                }
                pitem {
                    AppDropdown(
                        m.audRate, aRate,
                        listOf("0" to m.audRateKeep, "22050" to "22050 Hz", "32000" to "32000 Hz", "44100" to "44100 Hz", "48000" to "48000 Hz"),
                    ) { aRate = it }
                }
                pitem { SegmentedChips(m.audChannels, aCh, 14.sp) { aCh = it } }
                pitem { PercentSlider(m.audVolume, aVol, 1, 200) { aVol = it } }
                pitem { SectionLabel(m.audNorm) }
                pitem { SegmentedChips(m.audNormOpts, aNorm, 14.sp) { aNorm = it } }
                if (aNorm > 0) pitem { DetailHint(m.audNormHint) }
                pitem { CheckRow(m.audTrim, aTrim) { aTrim = it } }
                if (aTrim) pitem { DetailHint(m.audTrimHint) }
                pitem { CheckRow(m.audKeepLoop, aLoop) { aLoop = it } }
                pitem { DetailHint(m.audLoopHint) }
            }
        }

        // ---- Image ----
        val iOpen = sec.open["mixI"] ?: false
        litem {
            MixedHeader(
                m.mixSec(m.mixImageName, stat.first[1]).takeIf { hasScan } ?: m.mixImageName,
                if (!availI) m.mixNoneNote else if (!onI) m.mixOffNote else null,
                iOpen, onI, availI, { sec.open["mixI"] = !iOpen }, { onI = it },
            )
        }
        if (!iOpen && iBad) litem { RedText(m.formatNA) }
        if (iOpen && actI) {
            litem { AppDropdown(m.imgFormat, iFmt.toString(), formatOptions(m, m.imgFormats)) { iFmt = it.toInt() } }
            if (iBad) litem { RedText(m.formatNA) }
            compressBlock(m, m.imgCompress, m.imgCompressHint, iMode, { iMode = it }, iPct, { iPct = it }, iKb, { iKb = it }, iUnit, { iUnit = it }, li, true, iOnly, { iOnly = it }, iThr, { iThr = it })
            if (iFmt == 0 || iFmt == 1) {
                litem { CheckRow(m.imgDither, iDither) { iDither = it } }
                if (iDither) item { DetailHint(m.imgDitherHint) }
            }
            section(sec, "mixIadv", m.secPolish) {
                pitem { SectionLabel(m.imgResize) }
                pitem { SegmentedChips(m.imgResizeOpts.take(2), iResize, 14.sp) { iResize = it } }
                if (iResize == 1) pitem { PercentSlider(m.imgPercent, iScale, 1, 100) { iScale = it } }
                if (iResize != 0) {
                    pitem { AppDropdown(m.imgMultiple, iMult.toString(), m.imgMultipleOpts.mapIndexed { i, t -> Pair(i.toString(), t) }) { iMult = it.toInt() } }
                    pitem { DetailHint(m.imgMultipleHint) }
                }
                pitem { SectionLabel(m.imgRotate) }
                pitem { SegmentedChips(listOf("0°", "90°", "180°", "270°"), iRot, 14.sp) { iRot = it } }
                if (iFmt == 0 || iFmt == 2) {
                    pitem { SectionLabel(m.imgBg) }
                    pitem { SegmentedChips(m.imgBgOpts, iBg, 14.sp) { iBg = it } }
                }
                pitem { DetailHint(m.imgNote) }
            }
        }

        // ---- Video ----
        val vOpen = sec.open["mixV"] ?: false
        litem {
            MixedHeader(
                m.mixSec(m.mixVideoName, stat.first[2]).takeIf { hasScan } ?: m.mixVideoName,
                if (!availV) m.mixNoneNote else if (!onV) m.mixOffNote else null,
                vOpen, onV, availV, { sec.open["mixV"] = !vOpen }, { onV = it },
            )
        }
        if (!vOpen && vBad) litem { RedText(m.formatNA) }
        if (vOpen && actV) {
            litem { AppDropdown(m.vidFormat, vFmt.toString(), formatOptions(m, m.vidFormats)) { vFmt = it.toInt() } }
            if (vBad) litem { RedText(m.formatNA) }
            item { DetailHint(m.vidFormatHint) }
        item { DetailHint(m.vidWmvHint) }
            compressBlock(m, m.vidCompress, m.vidCompressHint, vMode, { vMode = it }, vPct, { vPct = it }, vKb, { vKb = it }, vUnit, { vUnit = it }, lv, true, vOnly, { vOnly = it }, vThr, { vThr = it })
            section(sec, "mixVadv", m.secPolish) {
                pitem {
                    AppDropdown(
                        m.vidRes, vRes,
                        listOf("0" to m.vidResKeep, "1080" to "1080p", "720" to "720p", "480" to "480p", "360" to "360p", "240" to "240p"),
                    ) { vRes = it }
                }
                pitem {
                    AppDropdown(
                        m.vidBitrate, vKbps,
                        listOf("0" to m.vidBitrateAuto) + listOf("500", "1000", "1500", "2000", "3000", "4000", "6000", "8000", "12000", "16000", "20000").map { it to "$it kbps" },
                    ) { vKbps = it }
                }
                pitem { SectionLabel(m.vidFps) }
                pitem { SegmentedChips(m.vidFpsOpts, vFps, 14.sp) { vFps = it } }
                pitem { SectionLabel(m.vidAudio) }
                pitem { SegmentedChips(m.vidAudioOpts, vAudio, 14.sp) { vAudio = it } }
                pitem { DetailHint(m.vidNote) }
            }
        }
        presetSection(sec, 5, m, builtins, { snapshot() }, { restore(it) })
    }
}

// ======================= Text Encoding Converter =======================
