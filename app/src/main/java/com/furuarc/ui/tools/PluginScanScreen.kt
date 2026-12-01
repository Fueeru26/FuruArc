package com.furuarc.ui.tools

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.plugin.PItem
import com.furuarc.core.plugin.PluginIssue
import com.furuarc.core.rpgm.RpgmText
import com.furuarc.i18n.PluginStr
import com.furuarc.i18n.pl
import com.furuarc.jobs.PluginScanJobs
import com.furuarc.ui.components.AppAlert
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.BusyBar
import com.furuarc.ui.components.ConfirmDialog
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
import com.furuarc.ui.components.rememberScrollState
import com.furuarc.ui.rpgm.ErrorCard
import com.furuarc.ui.theme.LabelSection
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.LocalStr
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Page of all plugin information from the scan: search + 50 per page. */
@Composable
private fun PluginInfoPage(files: List<com.furuarc.core.plugin.PluginFileInfo>, onClose: () -> Unit) {
    val p = LocalPalette.current
    val pl = LocalStr.current.pl
    var query by remember { mutableStateOf("") }
    val shown = remember(files, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) files else files.filter { it.file.lowercase().contains(q) || it.desc.lowercase().contains(q) }
    }
    val pages = maxOf(1, (shown.size + PLUGIN_PAGE - 1) / PLUGIN_PAGE)
    var page by remember(query, files) { mutableStateOf(0) }
    val cur = page.coerceIn(0, pages - 1)
    val pageItems = remember(shown, cur) { shown.drop(cur * PLUGIN_PAGE).take(PLUGIN_PAGE) }
    Column(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp)) {
ScreenHeader(pl.infoPageTitle, onClose)
LazyColumn(state = rememberLazyListState(), modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(ScreenGap)) { 
        item { AppTextField(query, { query = it }, pl.infoSearch) }
        if (shown.isEmpty()) item { Hint(pl.noneMatch) }
        item {
            LabelSection(null) {
                if (shown.size > PLUGIN_PAGE) PluginPager(cur, pages, pl.pageLabel(cur + 1, pages, shown.size)) { page = it }
        pageItems.forEach { f ->
            AppCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(f.file, color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (f.desc.isNotEmpty()) Text(f.desc, color = p.muted, fontSize = 12.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    Text(pl.infoLine(f.params, f.textCount, f.valueCount), color = p.muted, fontSize = 12.sp)
                }
            }
        }
                if (shown.size > PLUGIN_PAGE) PluginPager(cur, pages, pl.pageLabel(cur + 1, pages, shown.size)) { page = it }
            }
        }
        item { SecondaryButton(pl.infoClose, onClose) }
    }
}
}

@Composable
internal fun IssueCard(pl: PluginStr, i: PluginIssue, onIgnore: ((PluginIssue, Boolean) -> Unit)? = null) {
    val p = LocalPalette.current
    var open by remember(i) { mutableStateOf(false) }
    var ask by remember(i) { mutableStateOf(false) }
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().clickable(enabled = i.code.isNotEmpty()) { open = !open }.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(levelLabel(pl, i.level) + " · " + i.plugin, color = levelColor(i.level), fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(i.text, color = p.text, fontSize = 13.sp, lineHeight = 18.sp)
            val conf = if (i.maybe) pl.maybeIntended else if (i.level == 3) pl.sureProblem else null
            if (conf != null) Text(conf, color = p.muted, fontSize = 11.sp)
            if (i.code.isNotEmpty()) {
                if (open) {
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(p.trailingBg).horizontalScroll(rememberScrollState()).padding(10.dp)) {
                        Text(i.code, color = p.text, fontSize = 11.sp, lineHeight = 16.sp, fontFamily = FontFamily.Monospace, softWrap = false)
                    }
                } else Text("▸ " + pl.tapForCode, color = p.accent, fontSize = 11.sp)
            }
            if (onIgnore != null && i.kind.isNotEmpty()) Text(pl.ignoreBtn, color = p.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { ask = true }.padding(top = 2.dp))
        }
    }
    if (ask && onIgnore != null) {
        AppAlert(
            onDismissRequest = { ask = false },
            title = { Text(pl.ignoreTitle, fontWeight = FontWeight.Bold, color = p.text) },
            text = { Text(pl.kindName(i.kind) + " · " + i.plugin + "\n\n" + pl.ignoreBody, color = p.text, fontSize = 14.sp) },
            buttons = {
                Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { ask = false; onIgnore(i, false) }, modifier = Modifier.fillMaxWidth()) { Text(pl.ignoreThis, color = p.accent) }
                    TextButton(onClick = { ask = false; onIgnore(i, true) }, modifier = Modifier.fillMaxWidth()) { Text(pl.ignoreKind, color = p.accent) }
                    TextButton(onClick = { ask = false }, modifier = Modifier.fillMaxWidth()) { Text(pl.ignoreCancel, color = p.muted) }
                }
            },
        )
    }
}

@Composable
internal fun IgnoredDialog(pl: PluginStr, keys: Set<String>, onRestore: (String) -> Unit, onRestoreAll: () -> Unit, onClose: () -> Unit) {
    val p = LocalPalette.current
    AppAlert(
        onDismissRequest = onClose,
        title = { Text(pl.ignoredTitle, fontWeight = FontWeight.Bold, color = p.text) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                keys.sorted().forEach { k ->
                    val kind = k.substringBefore('|'); val who = k.substringAfter('|')
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(pl.kindName(kind) + " · " + (if (who == "*") pl.allPlugins else who), color = p.text, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        TextButton(onClick = { onRestore(k) }) { Text(pl.restoreOne, color = p.accent) }
                    }
                }
            }
        },
        buttons = {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onRestoreAll) { Text(pl.restoreAll, color = p.accent) }
                TextButton(onClick = onClose) { Text(pl.infoClose, color = p.muted) }
            }
        },
    )
}

// ============================ Plugin Scanner ============================

private class ScanRow(val fileIdx: Int, val itemIdx: Int)

@Composable
fun PluginScanScreen(confirmExit: Boolean = false, onBack: () -> Unit) {
    val p = LocalPalette.current
    val pl = LocalStr.current.pl
    val st by PluginScanJobs.state.collectAsState()
    val edits = remember { mutableStateMapOf<String, String>() }
    val scope = rememberCoroutineScope()
    val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { u -> if (u != null) PluginScanJobs.pickFolder(u) }
    val pickOut = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { u -> if (u != null) PluginScanJobs.setOut(u) }
    val pickJsFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u -> if (u != null) PluginScanJobs.pickPluginsJs(u) }
    val pickTr = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u ->
        if (u != null) {
            scope.launch {
                val r = withContext(kotlinx.coroutines.Dispatchers.Default) { PluginScanJobs.importTr(u) }
                for ((k, v) in r) edits[k.first + "\u0000" + k.second] = v
            }
        }
    }
    LaunchedEffect(Unit) { PluginScanJobs.useDefaultOut() }
    val leaveAsk = confirmExit && edits.isNotEmpty()
    var showLeave by remember { mutableStateOf(false) }
    val back: () -> Unit = { if (leaveAsk) showLeave = true else onBack() }
    var trFmt by remember { mutableStateOf(RpgmText.FMT_TXT) }
    var showInfo by remember { mutableStateOf(false) }
    androidx.activity.compose.BackHandler(enabled = showInfo) { showInfo = false }
    androidx.activity.compose.BackHandler(enabled = leaveAsk && !showInfo) { showLeave = true }
    var filter by remember { mutableStateOf(0) }
    var query by remember { mutableStateOf("") }
    var page by remember(filter, query, st.files) { mutableStateOf(0) }

    LaunchedEffect(st.files) { edits.clear() }

    val totalTexts = st.files.sumOf { it.textCount }
    val totalValues = st.files.sumOf { it.valueCount }
    val rows: List<ScanRow> = remember(st.files, filter, query) {
        val q = query.trim().lowercase()
        val out = ArrayList<ScanRow>()
        for ((fi, f) in st.files.withIndex()) for ((ii, it) in f.items.withIndex()) {
            if (filter == 1 && !it.isText) continue
            if (filter == 2 && !it.isValue) continue
            if (q.isNotEmpty() && !(it.orig.lowercase().contains(q) || it.label.lowercase().contains(q) || f.file.lowercase().contains(q))) continue
            out.add(ScanRow(fi, ii))
        }
        out
    }
    val pages = maxOf(1, (rows.size + PLUGIN_PAGE - 1) / PLUGIN_PAGE)
    val cur = page.coerceIn(0, pages - 1)
    val pageRows = remember(rows, cur) { rows.drop(cur * PLUGIN_PAGE).take(PLUGIN_PAGE) }

    if (showLeave) ConfirmDialog(
        pl.unsaved, pl.leaveMsg, pl.leaveYes, pl.leaveNo,
        onConfirm = { showLeave = false; onBack() },
        onDismiss = { showLeave = false },
    )
    if (showInfo) PluginInfoPage(st.files) { showInfo = false } else Column(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp)) {
ScreenHeader(pl.scanTitle, back)
LazyColumn(state = rememberLazyListState(), modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(ScreenGap)) { 
        item { PickerCard(AppIcons.Folder, pl.folderLabel, st.folder, AppIcons.Folder) { if (!st.busy) pickFolder.launch(null) } }
        item { PickerCard(AppIcons.File, pl.pluginsJsLabel, st.jsName, AppIcons.File) { if (!st.busy) pickJsFile.launch(arrayOf("*/*")) } }
        if (st.folder == null) item { DetailHint(pl.scanHint + " " + pl.pluginsJsHint) }
        item { PrimaryButton(pl.scanBtn, st.folder != null && !st.busy) { PluginScanJobs.scan() } }
        if (st.busy) item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(pl.scanning, color = p.muted, fontSize = 13.sp)
                LinearProgressIndicator(Modifier.fillMaxWidth(), color = p.accent)
            }
        }
        val err = st.error
        if (err != null) item { ErrorCard(err) }
        if (st.scanned && !st.busy) {
            if (st.files.isEmpty()) item { Hint(pl.noPlugins) }
            else {
                item {
                    SectionCard(pl.infoTitle) {
                        Text(pl.summary(st.files.size, totalTexts, totalValues), color = p.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        if (totalTexts + totalValues == 0) Text(pl.nothingEditable, color = p.muted, fontSize = 13.sp)
                    }
                }
                item { SecondaryButton(pl.infoAll) { showInfo = true } }
                if (totalTexts + totalValues > 0) {
                    item { PluginSectionTitle(pl.areaTitle) }
                    item { DetailHint(pl.areaHint) }
                    item { PickerCard(AppIcons.FolderUpload, pl.outLabel, st.outName, AppIcons.Folder) { pickOut.launch(null) } }
                    item { Hint(pl.outNote + " " + pl.bakNote) }
                    item {
                        SectionCard(pl.trSectionTitle) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SegmentedChips(listOf("CSV", "TXT", "JSON"), trFmt) { trFmt = it }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(Modifier.weight(1f)) { SecondaryButton(pl.trExportBtn, !st.trBusy) { PluginScanJobs.exportTr(trFmt) } }
                                    Box(Modifier.weight(1f)) { SecondaryButton(pl.trImportBtn, !st.trBusy) { pickTr.launch(arrayOf("*/*")) } }
                                }
                            }
                        }
                    }
                    if (st.trBusy) item { BusyBar() }
                    st.trNote?.let { (txt, ok) ->
                        item {
                            AppCard(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(txt, color = if (ok) OK_GREEN else Color(0xFFE57373), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    SecondaryButton(pl.closeNote) { PluginScanJobs.dismissTr() }
                                }
                            }
                        }
                    }
                    item { SegmentedChips(listOf(pl.filterAll, pl.filterText, pl.filterValue), filter) { filter = it } }
                    item { AppTextField(query, { query = it }, pl.search) }
                    item {
                        LabelSection(null) {
                            if (rows.size > PLUGIN_PAGE) PluginPager(cur, pages, pl.pageLabel(cur + 1, pages, rows.size)) { page = it }
                    pageRows.forEach { r ->
                        val f = st.files[r.fileIdx]
                        val it = f.items[r.itemIdx]
                        val key = f.file + "\u0000" + r.itemIdx
                        AppCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                val kind = when (it.kind) {
                                    PItem.KIND_CODE_STR -> pl.kindCode
                                    PItem.KIND_ANNO_TEXT -> pl.kindAnno
                                    PItem.KIND_CODE_VALUE -> pl.kindCodeVal
                                    PItem.KIND_ANNO_VALUE -> pl.kindAnnoVal
                                    PItem.KIND_PARAM_TEXT -> pl.kindParamText
                                    else -> pl.kindParamVal
                                }
                                Text(f.file + " · " + kind + (if (it.label.isNotEmpty()) " · " + it.label else "") + (if (it.line > 0) " · L" + it.line else ""), color = p.accent, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(if (it.isValue) pl.currentValue + ": " + it.orig else it.orig, color = p.text, fontSize = 14.sp, lineHeight = 19.sp, maxLines = 8, overflow = TextOverflow.Ellipsis)
                                AppTextField(edits[key] ?: "", { v -> if (v.isEmpty()) { edits.remove(key) } else { edits[key] = v } }, if (it.isText) pl.fieldText else pl.fieldValue, multiline = it.isText)
                            }
                        }
                    }
                            if (rows.size > PLUGIN_PAGE) PluginPager(cur, pages, pl.pageLabel(cur + 1, pages, rows.size)) { page = it }
                        }
                    }
                    if (rows.isEmpty()) item { Hint(pl.noneMatch) }
                    item {
                        PrimaryButton(pl.apply, !st.applying) {
                            val grouped = HashMap<String, HashMap<Int, String>>()
                            for ((k, v) in edits) {
                                val i = k.indexOf('\u0000')
                                grouped.getOrPut(k.substring(0, i)) { HashMap() }[k.substring(i + 1).toInt()] = v
                            }
                            PluginScanJobs.apply(grouped)
                        }
                    }
                    if (st.applying) item { BusyBar() }
                    st.message?.let { m -> item { Text(m, color = OK_GREEN, fontWeight = FontWeight.SemiBold, fontSize = 14.sp) } }
                }
            }
        }
    }
}
}

// ============================ Plugin profile (stored in app settings) ============================
