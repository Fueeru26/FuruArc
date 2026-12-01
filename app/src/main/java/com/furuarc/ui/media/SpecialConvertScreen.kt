package com.furuarc.ui.media

// ======================= Media Asset Converter menu =======================

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import com.furuarc.core.media.SpEngine
import com.furuarc.core.media.SpecialConv
import com.furuarc.core.media.SpecialOpts
import com.furuarc.i18n.mediaStr
import com.furuarc.jobs.MediaItem
import com.furuarc.jobs.MediaJobs
import com.furuarc.jobs.MediaTask
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.DetailHint
import com.furuarc.ui.components.SectionLabel
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.rpgm.MenuListScreen
import com.furuarc.ui.rpgm.MenuSpec
import com.furuarc.ui.theme.LocalLang

/** Engine currently open in the Special Asset Converter (null = engine list menu); also used by the system back button. */
object SpecialNav {
    var engine by mutableStateOf<SpEngine?>(null)
    /** Scroll of the engine list; kept here so it survives opening an engine and coming back. Reset when the whole screen is left. */
    var listScroll = androidx.compose.foundation.ScrollState(0)
}

@Composable
fun SpecialConvertScreen(onBack: () -> Unit) {
    val m = mediaStr(LocalLang.current)
    val eng = SpecialNav.engine
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { SpecialNav.listScroll = androidx.compose.foundation.ScrollState(0) } }
    if (eng == null) {
        MenuListScreen(
            m.specialTitle,
            SpecialConv.ENGINES.map { e -> MenuSpec(AppIcons.Gamepad, e.name, m.spEngineSub(e.id)) { MediaJobs.clear(); SpecialNav.engine = e } },
            onBack,
            SpecialNav.listScroll,
        )
    } else {
        androidx.compose.runtime.key(eng.id) { SpecialEngineScreen(eng) { MediaJobs.clear(); SpecialNav.engine = null } }
    }
}

@Composable
private fun SpecialEngineScreen(eng: SpEngine, onBack: () -> Unit) {
    val m = mediaStr(LocalLang.current)
    val ctx = LocalContext.current
    var src by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var audioOut by remember { mutableStateOf(0) } // 0 = automatic, 1 = always WAV, 2 = OGG
    var allFrames by remember { mutableStateOf(false) }
    var imgOut by remember { mutableStateOf(0) } // 0 = automatic, 1 = PNG, 2 = JPG
    val hasImage = eng.exts.any { it !in setOf("pcm", "nwa", "mio", "emi", "ovk") }
    val hasAudio = eng.exts.any { it == "pcm" || it == "nwa" || it == "mio" || it == "emi" }
    val hasFrames = eng.exts.any { it == "hg2" || it == "hg3" || it == "pna" }

    MediaScaffold(
        kind = 4, title = eng.name, onBack = onBack, fixedExts = eng.exts, defaultTextExts = "",
        optionsValid = true,
        onItems = { src = it },
        makeTask = {
            val o = SpecialOpts(audioOut, allFrames, imgOut)
            // companion files (base image, RC8 alpha, etc.) are looked up among the selected files, in the same folder
            val index = HashMap<String, MediaItem>()
            for (x in src) index[(x.rel + "/" + x.name).lowercase()] = x
            MediaTask(
                { n -> baseName(n) + ".out" },
                { item -> SpecialConv.outName(ctx, item, o) },
            ) { ctl, item, sink ->
                SpecialConv.convert(ctl, item, o, { from, name -> index[(from.rel + "/" + name).lowercase()] }, sink)
            }
        },
    ) { sec ->
        item { DetailHint(m.spEngineIntro(eng.id)) }
        if (hasImage) {
            litem { SectionLabel(m.spImageOut) }
            litem { SegmentedChips(m.spImageOpts, imgOut, 14.sp) { imgOut = it } }
        }
        if (hasAudio) {
            litem { SectionLabel(m.spAudioOutG) }
            litem { SegmentedChips(m.spAudioOpts3, audioOut, 14.sp) { audioOut = it } }
            item { DetailHint(m.spAudioHint3(eng.id)) }
        }
        if (hasFrames) {
            litem { CheckRow(m.spAllFrames, allFrames) { allFrames = it } }
            item { DetailHint(m.spAllFramesHint) }
        }
        item { DetailHint(m.spImageNote(eng.id)) }
    }
}
