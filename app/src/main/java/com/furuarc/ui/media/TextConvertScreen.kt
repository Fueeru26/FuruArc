package com.furuarc.ui.media

// ======================= Media Asset Converter menu =======================

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp
import com.furuarc.core.media.MediaPresets
import com.furuarc.core.media.TextConv
import com.furuarc.core.media.TextOpts
import com.furuarc.i18n.mediaStr
import com.furuarc.jobs.MediaTask
import com.furuarc.ui.components.AppDropdown
import com.furuarc.ui.components.DetailHint
import com.furuarc.ui.components.SectionLabel
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.theme.LocalLang

@Composable
fun TextConvertScreen(onBack: () -> Unit) {
    val m = mediaStr(LocalLang.current)
    var dir by remember { mutableStateOf(0) } // 0 = to UTF-8, 1 = from UTF-8
    var cs by remember { mutableStateOf("windows-31j") }
    var bom by remember { mutableStateOf(0) }
    var nl by remember { mutableStateOf(0) }
    var lenient by remember { mutableStateOf(0) }
    val csOpts = listOf(
        "windows-31j" to "Shift-JIS (CP932)",
        "GBK" to "GBK (Mandarin sederhana)",
        "Big5" to "Big5 (Mandarin tradisional)",
        "EUC-KR" to "EUC-KR (Korea)",
        "EUC-JP" to "EUC-JP (Jepang)",
    )
    fun snapshot(): Map<String, String> = mapOf("dir" to dir.toString(), "cs" to cs, "bom" to bom.toString(), "nl" to nl.toString(), "len" to lenient.toString())
    fun restore(r: Map<String, String>) {
        dir = r.int("dir", 0); cs = r.str("cs", "windows-31j"); bom = r.int("bom", 0); nl = r.int("nl", 0); lenient = r.int("len", 0)
    }
    val builtins = listOf(Pair(m.presetText1, mapOf("dir" to "0", "cs" to "windows-31j")))

    MediaScaffold(
        kind = 3, title = m.textTitle, onBack = onBack, fixedExts = null,
        defaultTextExts = "txt, ks, tjs, ini, csv, srt, ass, lrc, log",
        optionsValid = true,
        makeTask = {
            MediaPresets.save(3, MediaPresets.LAST, snapshot())
            val o = TextOpts(dir == 0, cs, bom == 1, nl, lenient == 1)
            MediaTask({ n -> n }) { ctl, item, sink -> TextConv.convert(ctl, item.uri, o, sink) }
        },
    ) { sec ->
        section(sec, "text", m.secText, true) {
            pitem { SectionLabel(m.txtDirection) }
            pitem { SegmentedChips(m.txtDirections, dir, 14.sp) { dir = it } }
            pitem { AppDropdown(if (dir == 0) m.txtFrom else m.txtTo, cs, csOpts) { cs = it } }
            if (dir == 0) {
                pitem { SectionLabel(m.txtBom) }
                pitem { SegmentedChips(m.txtBomOpts, bom, 14.sp) { bom = it } }
            }
            pitem { SectionLabel(m.txtNewline) }
            pitem { SegmentedChips(m.txtNewlineOpts, nl, 14.sp) { nl = it } }
            pitem { SectionLabel(m.txtStrict) }
            pitem { SegmentedChips(m.txtStrictOpts, lenient, 14.sp) { lenient = it } }
            pitem { DetailHint(m.txtNote) }
        }
        presetSection(sec, 3, m, builtins, { snapshot() }, { restore(it) })
    }
}

// ======================= Special Asset Converter =======================
