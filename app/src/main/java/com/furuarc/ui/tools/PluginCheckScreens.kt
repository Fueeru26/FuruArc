package com.furuarc.ui.tools

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.plugin.PluginDiffItem
import com.furuarc.core.plugin.PluginEntry
import com.furuarc.core.plugin.PluginIssue
import com.furuarc.i18n.pl
import com.furuarc.jobs.PluginCheckJobs
import com.furuarc.jobs.PluginDiffJobs
import com.furuarc.jobs.PluginListJobs
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.BusyBar
import com.furuarc.ui.components.DetailHint
import com.furuarc.ui.components.PickerCard
import com.furuarc.ui.components.PrimaryButton
import com.furuarc.ui.components.ScreenGap
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.SecondaryButton
import com.furuarc.ui.components.SectionCard
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.rememberLazyListState
import com.furuarc.ui.rpgm.ErrorCard
import com.furuarc.ui.theme.LabelSection
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.LocalStr
import kotlinx.coroutines.launch

@Composable
fun PluginCheckScreen(onBack: () -> Unit) {
    val p = LocalPalette.current
    val pl = LocalStr.current.pl
    val st by PluginCheckJobs.state.collectAsState()
    val pickJs = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u -> if (u != null) PluginCheckJobs.pickJs(u) }
    val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { u -> if (u != null) PluginCheckJobs.pickFolder(u) }
    var filter by remember { mutableStateOf(0) }
    var query by remember { mutableStateOf("") }
    var showIgnored by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { PluginCheckJobs.loadIgnored() }
    val visible = remember(st.issues, st.ignored) { st.issues.filter { !com.furuarc.jobs.PluginIgnore.matches(it, st.ignored) } }
    var page by remember(filter, visible, query) { mutableStateOf(0) }
    val shown = remember(visible, filter, query) {
        val q = query.trim().lowercase()
        val byLevel = when (filter) { 1 -> visible.filter { it.level == 3 }; 2 -> visible.filter { it.level == 2 }; 3 -> visible.filter { it.level == 1 }; else -> visible }
        if (q.isEmpty()) byLevel else byLevel.filter { it.plugin.lowercase().contains(q) || it.text.lowercase().contains(q) || it.code.lowercase().contains(q) }
    }
    val pages = maxOf(1, (shown.size + PLUGIN_PAGE - 1) / PLUGIN_PAGE)
    val cur = page.coerceIn(0, pages - 1)
    val pageItems = remember(shown, cur) { shown.drop(cur * PLUGIN_PAGE).take(PLUGIN_PAGE) }

    Column(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp)) {
ScreenHeader(pl.chkTitle, onBack)
LazyColumn(state = rememberLazyListState(), modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(ScreenGap)) { 
        item { PickerCard(AppIcons.File, pl.chkJsLabel, st.jsName, AppIcons.File) { pickJs.launch(arrayOf("*/*")) } }
        item { PickerCard(AppIcons.Folder, pl.chkFolderLabel, st.folderName, AppIcons.Folder) { pickFolder.launch(null) } }
        if (!st.ran) item { DetailHint(pl.chkHint) }
        item { PrimaryButton(pl.chkRun, st.jsName != null && !st.busy) { PluginCheckJobs.run() } }
        if (st.busy) item { BusyBar() }
        val err = st.error
        if (err != null) item { ErrorCard(err) }
        if (showIgnored) item { IgnoredDialog(pl, st.ignored, { PluginCheckJobs.unignore(it) }, { PluginCheckJobs.unignoreAll(); showIgnored = false }, { showIgnored = false }) }
        if (st.ran) {
            item {
                SectionCard(pl.issuesTitle) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(st.count.toString() + " plugin", color = p.muted, fontSize = 12.sp)
                        Text(pl.issuesCount(visible.count { it.level == 3 }, visible.count { it.level == 2 }, visible.count { it.level == 1 }), color = p.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        if (visible.isEmpty()) Text(pl.noIssues, color = OK_GREEN, fontSize = 13.sp)
                    }
                }
            }
            if (st.ignored.isNotEmpty()) item { SecondaryButton(pl.ignoredBtn(st.ignored.size)) { showIgnored = true } }
            if (visible.isNotEmpty()) {
                item { SegmentedChips(listOf(pl.chkAll, pl.lvlErr, pl.lvlWarn, pl.lvlInfo), filter, 12.sp) { filter = it } }
                item { AppTextField(query, { query = it }, pl.searchIssues) }
                if (shown.isEmpty()) item { Hint(pl.noneMatch) }
                item {
                    LabelSection(null) {
                        if (shown.size > PLUGIN_PAGE) PluginPager(cur, pages, pl.pageLabel(cur + 1, pages, shown.size)) { page = it }
                pageItems.forEach { i -> IssueCard(pl, i) { x, any -> PluginCheckJobs.ignore(x, any) } }
                    }
                }
                item {
                    ExportBar(st.jsName ?: "plugins") {
                        visible.joinToString("\n") { levelLabel(pl, it.level) + " | " + it.plugin + " | " + it.text + (if (it.maybe) " | " + pl.maybeIntended else "") }
                    }
                }
            }
        }
    }
}
}

// ============================ plugins.js Comparer ============================

@Composable
fun PluginDiffScreen(onBack: () -> Unit) {
    val p = LocalPalette.current
    val pl = LocalStr.current.pl
    val st by PluginDiffJobs.state.collectAsState()
    val pickA = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u -> if (u != null) PluginDiffJobs.pick(u, true) }
    val pickB = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u -> if (u != null) PluginDiffJobs.pick(u, false) }
    var filter by remember { mutableStateOf(0) }
    var page by remember(filter, st.items) { mutableStateOf(0) }
    val shown = remember(st.items, filter) {
        when (filter) {
            1 -> st.items.filter { it.kind == PluginDiffItem.ADDED }
            2 -> st.items.filter { it.kind == PluginDiffItem.REMOVED }
            3 -> st.items.filter { it.kind == PluginDiffItem.STATUS }
            4 -> st.items.filter { it.kind == PluginDiffItem.PARAMS }
            5 -> st.items.filter { it.kind == PluginDiffItem.ORDER }
            else -> st.items
        }
    }
    val pages = maxOf(1, (shown.size + PLUGIN_PAGE - 1) / PLUGIN_PAGE)
    val cur = page.coerceIn(0, pages - 1)
    val pageItems = remember(shown, cur) { shown.drop(cur * PLUGIN_PAGE).take(PLUGIN_PAGE) }
    fun kindLabel(k: Int) = when (k) {
        PluginDiffItem.ADDED -> pl.kAdded; PluginDiffItem.REMOVED -> pl.kRemoved; PluginDiffItem.STATUS -> pl.kStatus
        PluginDiffItem.PARAMS -> pl.kParams; else -> pl.kOrder
    }
    fun kindColor(k: Int) = when (k) { PluginDiffItem.ADDED -> OK_GREEN; PluginDiffItem.REMOVED -> BAD_RED; else -> WARN_AMBER }

    Column(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp)) {
ScreenHeader(pl.cmpTitle, onBack)
LazyColumn(state = rememberLazyListState(), modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(ScreenGap)) { 
        item { PickerCard(AppIcons.File, pl.cmpA, st.nameA, AppIcons.File) { pickA.launch(arrayOf("*/*")) } }
        item { PickerCard(AppIcons.File, pl.cmpB, st.nameB, AppIcons.File) { pickB.launch(arrayOf("*/*")) } }
        if (!st.compared) item { Hint(pl.cmpHint) }
        val err = st.error
        if (err != null) item { ErrorCard(err) }
        if (st.compared) {
            item {
                SectionCard(pl.cmpTitle) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("A: " + st.countA + " · B: " + st.countB, color = p.muted, fontSize = 12.sp)
                        Text(if (st.items.isEmpty()) pl.cmpSame else pl.cmpSummary(st.items.size), color = if (st.items.isEmpty()) OK_GREEN else p.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            if (st.items.isNotEmpty()) {
                item { SegmentedChips(listOf(pl.dAll, pl.dAdded, pl.dRemoved), if (filter <= 2) filter else -1) { filter = it } }
                item { SegmentedChips(listOf(pl.dStatus, pl.dParams, pl.dOrder), if (filter >= 3) filter - 3 else -1) { filter = it + 3 } }
                item {
                    LabelSection(null) {
                        if (shown.size > PLUGIN_PAGE) PluginPager(cur, pages, pl.pageLabel(cur + 1, pages, shown.size)) { page = it }
                pageItems.forEach { d ->
                    AppCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(kindLabel(d.kind) + " · " + d.name, color = kindColor(d.kind), fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(d.detail, color = p.text, fontSize = 12.sp, lineHeight = 17.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
                    }
                }
                item {
                    ExportBar((st.nameB ?: "plugins")) {
                        st.items.joinToString("\n") { kindLabel(it.kind) + " | " + it.name + " | " + it.detail.replace("\n", " ; ") }
                    }
                }
            }
        }
    }
}
}

/** Warnings page of the Plugin.js Editor: 50 per page. */
@Composable
internal fun PluginIssuesPage(issues: List<PluginIssue>, onClose: () -> Unit) {
    val p = LocalPalette.current
    val pl = LocalStr.current.pl
    val pages = maxOf(1, (issues.size + PLUGIN_PAGE - 1) / PLUGIN_PAGE)
    var page by remember(issues) { mutableStateOf(0) }
    val cur = page.coerceIn(0, pages - 1)
    val pageItems = remember(issues, cur) { issues.drop(cur * PLUGIN_PAGE).take(PLUGIN_PAGE) }
    Column(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp)) {
ScreenHeader(pl.issuesPageTitle, onClose)
LazyColumn(state = rememberLazyListState(), modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(ScreenGap)) { 
        item {
            Text(
                pl.issuesCount(issues.count { it.level == 3 }, issues.count { it.level == 2 }, issues.count { it.level == 1 }),
                color = p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            )
        }
        if (issues.isEmpty()) item { Hint(pl.noneMatch) }
        item {
            LabelSection(null) {
                if (issues.size > PLUGIN_PAGE) PluginPager(cur, pages, pl.pageLabel(cur + 1, pages, issues.size)) { page = it }
        pageItems.forEach { i -> IssueCard(pl, i) }
                if (issues.size > PLUGIN_PAGE) PluginPager(cur, pages, pl.pageLabel(cur + 1, pages, issues.size)) { page = it }
            }
        }
        item { SecondaryButton(pl.infoClose, onClose) }
    }
}
}

/** Parameters page of one plugin: parameter name + value field, 50 rows per page. */
@Composable
internal fun PluginParamsPage(entry: PluginEntry, onClose: () -> Unit) {
    val p = LocalPalette.current
    val pl = LocalStr.current.pl
    val params = remember(entry) { entry.parameters.entries.map { (it.key) to ((it.value as? String) ?: (it.value?.toString() ?: "")) } }
    val edits = remember(entry) { mutableStateMapOf<String, String>() }
    var query by remember { mutableStateOf("") }
    val shown = remember(params, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) params else params.filter { it.first.lowercase().contains(q) }
    }
    val pages = maxOf(1, (shown.size + PLUGIN_PAGE - 1) / PLUGIN_PAGE)
    var page by remember(query) { mutableStateOf(0) }
    val cur = page.coerceIn(0, pages - 1)
    val pageItems = remember(shown, cur) { shown.drop(cur * PLUGIN_PAGE).take(PLUGIN_PAGE) }
    Column(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp)) {
ScreenHeader(pl.paramsPageTitle, onClose)
LazyColumn(state = rememberLazyListState(), modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(ScreenGap)) { 
        item { Text(entry.name, color = p.accent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis) }
        item { AppTextField(query, { query = it }, pl.paramsSearch) }
        if (shown.isEmpty()) item { Hint(pl.noneMatch) }
        item {
            LabelSection(null) {
                if (shown.size > PLUGIN_PAGE) PluginPager(cur, pages, pl.pageLabel(cur + 1, pages, shown.size)) { page = it }
        pageItems.forEach { kv ->
            AppCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(kv.first, color = p.accent, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                    AppTextField(edits[kv.first] ?: kv.second, { v ->
                        edits[kv.first] = v
                        PluginListJobs.setParam(entry, kv.first, v)
                    }, pl.dlgParams, multiline = true)
                }
            }
        }
                if (shown.size > PLUGIN_PAGE) PluginPager(cur, pages, pl.pageLabel(cur + 1, pages, shown.size)) { page = it }
            }
        }
        item { SecondaryButton(pl.paramsDone, onClose) }
    }
}
}
