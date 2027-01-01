package com.furuarc.ui.media

// ======================= Media Asset Converter menu =======================

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp
import com.furuarc.core.media.MediaFormats
import com.furuarc.core.media.MediaPresets
import com.furuarc.core.media.VideoConv
import com.furuarc.core.media.VideoOpts
import com.furuarc.i18n.mediaStr
import com.furuarc.jobs.MediaItem
import com.furuarc.jobs.MediaTask
import com.furuarc.ui.components.AppDropdown
import com.furuarc.ui.components.DetailHint
import com.furuarc.ui.components.SectionLabel
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.theme.LocalLang

@Composable
fun VideoConvertScreen(onBack: () -> Unit) {
    val m = mediaStr(LocalLang.current)
    var src by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var isFolder by remember { mutableStateOf(false) }
    var fmtSel by remember { mutableStateOf(0) } // 0 = Follow Source, 1.. = MP4 H.264, MP4 H.265, WebM
    var res by remember { mutableStateOf("0") }
    var kbps by remember { mutableStateOf("0") }
    var fps by remember { mutableStateOf(0) }
    var audio by remember { mutableStateOf(0) }
    var cMode by remember { mutableStateOf(0) }
    var cPct by remember { mutableStateOf(100) }
    var cKb by remember { mutableStateOf("") }
    var cUnit by remember { mutableStateOf(0) } // 0 = KB, 1 = MB (display of the Estimated size field)
    var onlyOver by remember { mutableStateOf(false) }
    var thr by remember { mutableStateOf("") }
    val fpsVals = intArrayOf(0, 30, 24, 15)

    fun snapshot(): Map<String, String> = mapOf(
        "fmt" to fmtSel.toString(), "res" to res, "kbps" to kbps, "fps" to fps.toString(), "audio" to audio.toString(),
        "cMode" to cMode.toString(), "cPct" to cPct.toString(), "cKb" to cKb, "only" to flagStr(onlyOver), "thr" to thr,
    )
    fun restore(r: Map<String, String>) {
        fmtSel = r.int("fmt", 0); res = r.str("res", "0"); kbps = r.str("kbps", "0"); fps = r.int("fps", 0); audio = r.int("audio", 0)
        cMode = r.int("cMode", 0); cPct = r.int("cPct", 100); cKb = r.str("cKb", ""); cUnit = 0; onlyOver = r.flag("only", false); thr = r.str("thr", "")
    }
    val builtins = listOf(
        Pair(m.presetVideo1, mapOf("res" to "720", "cMode" to "0", "cPct" to "70")),
        Pair(m.presetVideoRpgmWebm, mapOf("fmt" to "3", "res" to "720", "cMode" to "0", "cPct" to "70")),
        Pair(m.presetVideoRpgmMp4, mapOf("fmt" to "1", "res" to "720", "cMode" to "0", "cPct" to "70")),
    )

    fun fmtFor(name: String): Int? = if (fmtSel == 0) MediaFormats.video(extOf(name)) else fmtSel - 1
    val formatBad = fmtSel == 0 && src.any { fmtFor(it.name) == null }
    val kbOver = cMode == 1 && sizeOverSource(cKb, src)
    val valid = !formatBad && !kbOver
    val comp = Comp(cMode, cPct, cKb.toLongOrNull() ?: 0L, onlyOver && isFolder, thr.toLongOrNull() ?: 0L)

    MediaScaffold(
        kind = 2, title = m.videoTitle, onBack = onBack, fixedExts = VideoConv.EXTS, defaultTextExts = "",
        optionsValid = valid,
        onItems = { src = it },
        onFolderMode = { isFolder = it },
        estimate = { list -> if (formatBad) null else estimateBytes(list, comp) { _, q -> q / 100.0 } },
        makeTask = {
            MediaPresets.save(2, MediaPresets.LAST, snapshot())
            MediaTask(
                { n -> baseName(n) + "." + (fmtFor(n)?.let { VideoConv.outExt(it) } ?: extOf(n)) },
            ) { ctl, item, sink ->
                val f = fmtFor(item.name) ?: throw java.io.IOException(m.formatNA)
                val (tb, q) = comp.forItem(item.size)
                val o = VideoOpts(f, res.toIntOrNull() ?: 0, kbps.toIntOrNull() ?: 0, fpsVals[fps], audio == 0, tb, q)
                VideoConv.convert(ctl, item.uri, o, sink)
            }
        },
    ) { sec ->
        litem { AppDropdown(m.vidFormat, fmtSel.toString(), formatOptions(m, m.vidFormats)) { fmtSel = it.toInt() } }
        if (formatBad) litem { RedText(m.formatNA) }
        item { DetailHint(m.vidFormatHint) }
        item { DetailHint(m.vidWmvHint) }
        compressBlock(m, m.vidCompress, m.vidCompressHint, cMode, { cMode = it }, cPct, { cPct = it }, cKb, { cKb = it }, cUnit, { cUnit = it }, src, isFolder, onlyOver, { onlyOver = it }, thr, { thr = it })
        section(sec, "video", m.secVideo) {
            pitem {
                AppDropdown(
                    m.vidRes, res,
                    listOf("0" to m.vidResKeep, "1080" to "1080p", "720" to "720p", "480" to "480p", "360" to "360p", "240" to "240p"),
                ) { res = it }
            }
            pitem {
                AppDropdown(
                    m.vidBitrate, kbps,
                    listOf("0" to m.vidBitrateAuto) + listOf("500", "1000", "1500", "2000", "3000", "4000", "6000", "8000", "12000", "16000", "20000").map { it to "$it kbps" },
                ) { kbps = it }
            }
            pitem { SectionLabel(m.vidFps) }
            pitem { SegmentedChips(m.vidFpsOpts, fps, 14.sp) { fps = it } }
            pitem { SectionLabel(m.vidAudio) }
            pitem { SegmentedChips(m.vidAudioOpts, audio, 14.sp) { audio = it } }
            pitem { DetailHint(m.vidNote) }
        }
        presetSection(sec, 2, m, builtins, { snapshot() }, { restore(it) })
    }
}

// ======================= Mixed Asset Converter =======================
