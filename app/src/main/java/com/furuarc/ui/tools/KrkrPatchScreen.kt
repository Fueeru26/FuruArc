package com.furuarc.ui.tools

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.i18n.krkrPatchStr
import com.furuarc.jobs.KrkrJobRunner
import com.furuarc.jobs.KrkrPatchJobs
import com.furuarc.jobs.KrkrZJobs
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.DetailHint
import com.furuarc.ui.components.PickerCard
import com.furuarc.ui.components.PrimaryButton
import com.furuarc.ui.components.ScreenGap
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.SecondaryButton
import com.furuarc.ui.components.SectionCard
import com.furuarc.ui.components.Text
import com.furuarc.ui.rpgm.ErrorCard
import com.furuarc.ui.rpgm.MenuListScreen
import com.furuarc.ui.rpgm.MenuSpec
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette

/** Group menu: Classic KiriKiri patch and KiriKiri Z patch. */
@Composable
fun KrkrPatchMenuScreen(onClassic: () -> Unit, onZ: () -> Unit, onBack: () -> Unit) {
    val c = krkrPatchStr(LocalLang.current)
    MenuListScreen(
        c.menuTitle,
        listOf(
            MenuSpec(AppIcons.AutoFix, c.classicTitle, c.classicSub, onClassic),
            MenuSpec(AppIcons.AutoFix, c.zTitle, c.zSub, onZ),
        ),
        onBack,
    )
}

/** Kirikiroid2 patch: classic KiriKiri games ([z] = false) or KiriKiri Z games ([z] = true). */
@Composable
fun KrkrPatchScreen(z: Boolean = false, onBack: () -> Unit) {
    val p = LocalPalette.current
    val c = krkrPatchStr(LocalLang.current)
    val jobs: KrkrJobRunner = if (z) KrkrZJobs else KrkrPatchJobs
    val st by jobs.state.collectAsState()
    val pickIn = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { u -> if (u != null) jobs.pickIn(u) }
    val pickOut = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { u -> if (u != null) jobs.pickOut(u) }
    Column(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp)) {
        ScreenHeader(if (z) c.zTitle else c.classicTitle, onBack)
        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(ScreenGap)) {
            item { PickerCard(AppIcons.Folder, c.pickIn, st.inName, AppIcons.Folder) { if (!st.running) pickIn.launch(null) } }
            item { PickerCard(AppIcons.Folder, c.pickOut, st.outName, AppIcons.Folder) { if (!st.running) pickOut.launch(null) } }
            item { DetailHint(if (z) c.zHint else c.hint) }
            item { PrimaryButton(c.start, st.inName != null && st.outName != null && !st.running) { jobs.start() } }
            st.error?.let { e -> item { ErrorCard(e) } }
            if (st.running) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(if (st.listing) "…" else c.progress(st.label, st.step + 1, st.steps), color = p.muted, fontSize = 13.sp)
                        LinearProgressIndicator(if (st.steps > 0) st.step.toFloat() / st.steps else 0f, Modifier.fillMaxWidth(), color = p.accent)
                        SecondaryButton(c.cancel) { jobs.cancel() }
                    }
                }
            }
            if (st.results.isNotEmpty() || st.finished) {
                item {
                    SectionCard(c.resultTitle) {
                        if (st.results.isEmpty()) Text(c.none, color = p.muted, fontSize = 13.sp)
                        else Text(c.summary(st.results.count { it.error == null }, st.results.size), color = p.text, fontSize = 14.sp)
                    }
                }
                st.results.forEachIndexed { i, r ->
                    item(key = "r$i") {
                        AppCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(r.name, color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                    Text(
                                        if (r.ok) "✓" else "!",
                                        color = if (r.ok) Color(0xFF81C784) else Color(0xFFFFB74D), fontWeight = FontWeight.Bold, fontSize = 16.sp,
                                    )
                                }
                                Text(c.modeText(r.mode) + " · " + c.files(r.files), color = p.muted, fontSize = 13.sp)
                                if (r.patched.isNotEmpty()) Text(c.patchedText(r.patched.joinToString()), color = p.muted, fontSize = 13.sp)
                                if (r.bad > 0) Text(c.mismatch(r.bad), color = Color(0xFFFFB74D), fontSize = 13.sp)
                                if (r.error != null) Text(if (r.error == "hxv4") c.hxv4Error else r.error, color = Color(0xFFE57373), fontSize = 13.sp)
                                if (r.ok && r.files > 0) Text(c.verified, color = p.muted, fontSize = 12.sp, lineHeight = 17.sp)
                            }
                        }
                    }
                }
                if (st.plugins.isNotEmpty()) {
                    item {
                        SectionCard(c.pluginsTitle) {
                            st.plugins.toSortedMap().forEach { (k, v) -> Text("• $k (${v}×)", color = p.text, fontSize = 13.sp) }
                            Text(c.pluginsNote, color = p.muted, fontSize = 12.sp, lineHeight = 17.sp)
                        }
                    }
                }
                if (st.finished && st.results.isNotEmpty()) {
                    item { Hint(c.nextSteps) }
                    item { ExportBar(st.inName ?: "patch") { jobs.reportText() } }
                }
            }
        }
    }
}
