package com.furuarc.ui.media

// ======================= Media Asset Converter menu =======================

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp
import com.furuarc.core.media.AudioConv
import com.furuarc.core.media.AudioOpts
import com.furuarc.core.media.MediaFormats
import com.furuarc.core.media.MediaPresets
import com.furuarc.i18n.mediaStr
import com.furuarc.jobs.MediaItem
import com.furuarc.jobs.MediaTask
import com.furuarc.ui.components.AppDropdown
import com.furuarc.ui.components.DetailHint
import com.furuarc.ui.components.SectionLabel
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.theme.LocalLang

@Composable
fun AudioConvertScreen(onBack: () -> Unit) {
    val m = mediaStr(LocalLang.current)
    var src by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var isFolder by remember { mutableStateOf(false) }
    var fmtSel by remember { mutableStateOf(0) } // 0 = Follow Source, 1.. = M4A, OGG Opus, WAV, MP3, FLAC, OGG Vorbis
    var kbps by remember { mutableStateOf("0") }
    var rate by remember { mutableStateOf("0") }
    var ch by remember { mutableStateOf(0) }
    var vol by remember { mutableStateOf(100) }
    var norm by remember { mutableStateOf(0) }
    var trim by remember { mutableStateOf(false) }
    var keepLoop by remember { mutableStateOf(true) }
    var cMode by remember { mutableStateOf(0) }
    var cPct by remember { mutableStateOf(100) }
    var cKb by remember { mutableStateOf("") }
    var cUnit by remember { mutableStateOf(0) } // 0 = KB, 1 = MB (display of the Estimated size field)
    var onlyOver by remember { mutableStateOf(false) }
    var thr by remember { mutableStateOf("") }

    fun snapshot(): Map<String, String> = mapOf(
        "fmt" to fmtSel.toString(), "kbps" to kbps, "rate" to rate, "ch" to ch.toString(), "vol" to vol.toString(),
        "norm" to norm.toString(), "trim" to flagStr(trim), "loop" to flagStr(keepLoop),
        "cMode" to cMode.toString(), "cPct" to cPct.toString(), "cKb" to cKb, "only" to flagStr(onlyOver), "thr" to thr,
    )
    fun restore(r: Map<String, String>) {
        fmtSel = r.int("fmt", 0); kbps = r.str("kbps", "0"); rate = r.str("rate", "0"); ch = r.int("ch", 0); vol = r.int("vol", 100)
        norm = r.int("norm", 0); trim = r.flag("trim", false); keepLoop = r.flag("loop", true)
        cMode = r.int("cMode", 0); cPct = r.int("cPct", 100); cKb = r.str("cKb", ""); cUnit = 0; onlyOver = r.flag("only", false); thr = r.str("thr", "")
    }
    val builtins = listOf(
        Pair(m.presetAudio1, mapOf("fmt" to "1", "kbps" to "96")),
        Pair(m.presetAudio2, mapOf("fmt" to "2", "kbps" to "64", "ch" to "1")),
        Pair(m.presetAudioRpgmOgg, mapOf("fmt" to "2", "kbps" to "96")),
        Pair(m.presetAudioRpgmM4a, mapOf("fmt" to "1", "kbps" to "96")),
        Pair(m.presetAudioRenpy, mapOf("fmt" to "2", "kbps" to "128")),
        Pair(m.presetAudioKiri, mapOf("fmt" to "3", "rate" to "44100")),
    )

    fun fmtFor(name: String): Int? = if (fmtSel == 0) MediaFormats.audio(extOf(name)) else fmtSel - 1
    val formatBad = fmtSel == 0 && src.any { fmtFor(it.name) == null }
    val kbOver = cMode == 1 && sizeOverSource(cKb, src)
    val valid = !formatBad && !kbOver
    val comp = Comp(cMode, cPct, cKb.toLongOrNull() ?: 0L, onlyOver && isFolder, thr.toLongOrNull() ?: 0L)

    MediaScaffold(
        kind = 0, title = m.audioTitle, onBack = onBack, fixedExts = AudioConv.EXTS, defaultTextExts = "",
        optionsValid = valid,
        onItems = { src = it },
        onFolderMode = { isFolder = it },
        estimate = { list -> if (formatBad) null else estimateBytes(list, comp) { _, q -> q / 100.0 } },
        extraEstimate = { list -> if (fmtSel == 6 || (fmtSel == 0 && list.any { it.name.substringAfterLast('.', "").lowercase().let { e -> e == "ogg" || e == "oga" } })) m.vorbisFloorNote else null },
        makeTask = {
            MediaPresets.save(0, MediaPresets.LAST, snapshot())
            val kbpsV = kbps.toIntOrNull() ?: 0
            val rateV = rate.toIntOrNull() ?: 0
            MediaTask(
                { n -> baseName(n) + "." + (fmtFor(n)?.let { AudioConv.outExt(it) } ?: extOf(n)) },
            ) { ctl, item, sink ->
                val f = fmtFor(item.name) ?: throw java.io.IOException(m.formatNA)
                val (tb, q) = comp.forItem(item.size)
                AudioConv.convert(ctl, item.uri, AudioOpts(f, kbpsV, rateV, ch, vol, tb, q, norm, trim, keepLoop), sink)
            }
        },
    ) { sec ->
        litem { AppDropdown(m.audFormat, fmtSel.toString(), formatOptions(m, m.audFormats)) { fmtSel = it.toInt() } }
        if (formatBad) litem { RedText(m.formatNA) }
        compressBlock(m, m.audCompress, m.audCompressHint, cMode, { cMode = it }, cPct, { cPct = it }, cKb, { cKb = it }, cUnit, { cUnit = it }, src, isFolder, onlyOver, { onlyOver = it }, thr, { thr = it })
        section(sec, "audio", m.secAudio) {
            if (fmtSel != 3 && fmtSel != 5) {
                pitem { AppDropdown(m.audBitrate, kbps, listOf("0" to m.audBitrateAuto) + listOf("64", "96", "128", "160", "192", "256", "320").map { it to it }) { kbps = it } }
            }
            pitem {
                AppDropdown(
                    m.audRate, rate,
                    listOf("0" to m.audRateKeep, "22050" to "22050 Hz", "32000" to "32000 Hz", "44100" to "44100 Hz", "48000" to "48000 Hz"),
                ) { rate = it }
            }
            pitem { SegmentedChips(m.audChannels, ch, 14.sp) { ch = it } }
            pitem { PercentSlider(m.audVolume, vol, 1, 200) { vol = it } }
        }
        section(sec, "polish", m.secPolish) {
            pitem { SectionLabel(m.audNorm) }
            pitem { SegmentedChips(m.audNormOpts, norm, 14.sp) { norm = it } }
            if (norm > 0) pitem { DetailHint(m.audNormHint) }
            pitem { CheckRow(m.audTrim, trim) { trim = it } }
            if (trim) pitem { DetailHint(m.audTrimHint) }
            pitem { CheckRow(m.audKeepLoop, keepLoop) { keepLoop = it } }
            pitem { DetailHint(m.audLoopHint) }
        }
        presetSection(sec, 0, m, builtins, { snapshot() }, { restore(it) })
    }
}

// ======================= Image Asset Converter =======================
