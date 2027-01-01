package com.furuarc.ui.media

// ======================= Convert to Special Assets (basic -> engine format) =======================

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.media.SpEngine
import com.furuarc.core.media.SpecialEnc
import com.furuarc.core.media.SpecialRev
import com.furuarc.i18n.mediaStr
import com.furuarc.jobs.MediaItem
import com.furuarc.jobs.MediaTask
import com.furuarc.ui.components.DetailHint
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.SectionLabel
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette

/** MediaJobs kind for this converter (0 audio, 1 image, 2 video, 3 text, 4 special, 5 mixed). */
private const val KIND_TO_SPECIAL = 6

@Composable
internal fun SpecialToScreen(eng: SpEngine, onBack: () -> Unit) {
    val m = mediaStr(LocalLang.current)
    val p = LocalPalette.current
    val targets = SpecialEnc.TARGETS[eng.id].orEmpty()
    if (targets.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp)) {
            ScreenHeader(eng.name, onBack)
            Text(m.spRevNone, color = p.muted, fontSize = 14.sp)
        }
        return
    }
    var sel by remember { mutableStateOf(0) }
    val t = targets[sel.coerceIn(0, targets.size - 1)]
    val labels = targets.map { m.spRevTarget(it.id) }
    var comp by remember { mutableStateOf(false) }
    var rateSel by remember { mutableStateOf(0) }
    var monoSel by remember { mutableStateOf(0) }
    val rates = intArrayOf(0, 44100, 22050)
    var picked by remember { mutableStateOf(emptyList<MediaItem>()) }

    // a new scaffold per output format: the accepted input files differ
    key(eng.id, t.id) {
        MediaScaffold(
            kind = KIND_TO_SPECIAL, title = eng.name, onBack = onBack, fixedExts = SpecialRev.inputExts(t), defaultTextExts = "",
            onItems = { picked = it },
            optionsValid = true,
            makeTask = {
                val opts = SpecialRev.Opts(comp, rates[rateSel.coerceIn(0, rates.size - 1)], if (monoSel == 1) 1 else 0, if (t.id == "g00") SpecialRev.G00Set(picked) else null)
                MediaTask(
                    outName = { n -> SpecialRev.outName(n, t) },
                    outNameItem = { item -> SpecialRev.outName(item, t, opts) },
                    run = { ctl, item, sink -> SpecialRev.convert(ctl, item, t, opts, sink) },
                    upOne = { item -> SpecialRev.upOne(item, t, opts) },
                )
            },
        ) { _ ->
            if (targets.size > 1) {
                litem { SectionLabel(m.spRevFormat) }
                litem { SegmentedChips(labels, sel, 14.sp) { sel = it } }
            }
            if (t.canCompress) {
                litem { SectionLabel(m.spRevCompress) }
                litem { SegmentedChips(listOf(m.spRevCompNone, m.spRevCompSmall), if (comp) 1 else 0, 14.sp) { comp = it == 1 } }
            }
            if (t.input == SpecialEnc.AUDIO) {
                litem { SectionLabel(m.spRevRate) }
                litem { SegmentedChips(listOf(m.spRevSrc, "44100 Hz", "22050 Hz"), rateSel, 14.sp) { rateSel = it } }
                litem { SectionLabel(m.spRevChannels) }
                litem { SegmentedChips(listOf(m.spRevSrc, m.spRevMono), monoSel, 14.sp) { monoSel = it } }
            }
            item { DetailHint(m.spRevHint(t.id)) }
        }
    }
}
