package com.furuarc.ui.tools

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Switch
import androidx.compose.material.SwitchDefaults
import androidx.compose.material.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.app.MainViewModel
import com.furuarc.core.common.Json
import com.furuarc.core.plugin.PluginEntry
import com.furuarc.core.plugin.PluginIssue
import com.furuarc.i18n.pl
import com.furuarc.jobs.PluginListJobs
import com.furuarc.ui.components.AppAlert
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.BusyBar
import com.furuarc.ui.components.ConfirmDialog
import com.furuarc.ui.components.DetailHint
import com.furuarc.ui.components.DlgTitle
import com.furuarc.ui.components.OneLineText
import com.furuarc.ui.components.PickerCard
import com.furuarc.ui.components.PrimaryButton
import com.furuarc.ui.components.ScreenGap
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.SecondaryButton
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.panel
import com.furuarc.ui.components.rememberLazyListState
import com.furuarc.ui.components.rememberScrollState
import com.furuarc.ui.media.listTitle
import com.furuarc.ui.rpgm.ErrorCard
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.LocalStr
import kotlinx.coroutines.launch

private const val PROFILE_KEY = "plugin_profiles"

private fun loadProfiles(vm: MainViewModel): LinkedHashMap<String, Map<String, Boolean>> {
    val r = LinkedHashMap<String, Map<String, Boolean>>()
    val raw = vm.pref(PROFILE_KEY, "")
    if (raw.isBlank()) return r
    try {
        val root = Json.parse(raw) as? Map<*, *>
        if (root != null) for ((k, v) in root) {
            val m = v as? Map<*, *> ?: continue
            val mm = LinkedHashMap<String, Boolean>()
            for ((a, b) in m) if (a is String) mm[a] = (b == true)
            if (k is String) r[k] = mm
        }
    } catch (e: Exception) { }
    return r
}

private fun saveProfiles(vm: MainViewModel, m: Map<String, Map<String, Boolean>>) = vm.setPref(PROFILE_KEY, Json.write(m))

// ============================ Plugin.js Editor ============================

@Composable
fun PluginEditorScreen(vm: MainViewModel, onBack: () -> Unit) {
    val p = LocalPalette.current
    val pl = LocalStr.current.pl
    val st by PluginListJobs.state.collectAsState()
    val pickJs = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u -> if (u != null) PluginListJobs.openPluginsJs(u) }
    val pickNew = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u -> if (u != null) PluginListJobs.pickNewPlugin(u) }
    val pickOut = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { u -> if (u != null) PluginListJobs.setOut(u) }
    LaunchedEffect(Unit) { PluginListJobs.useDefaultOut() }
    val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { u -> if (u != null) PluginListJobs.pickFolder(u) }
    var filter by remember { mutableStateOf(0) }
    var query by remember { mutableStateOf("") }
    var page by remember(filter, query, st.entries) { mutableStateOf(0) }
    var selected by remember { mutableStateOf<PluginEntry?>(null) }
    var showLeave by remember { mutableStateOf(false) }
    var showSaveProfile by remember { mutableStateOf(false) }
    var showApplyProfile by remember { mutableStateOf(false) }
    var profiles by remember { mutableStateOf(loadProfiles(vm)) }
    var profMsg by remember { mutableStateOf<String?>(null) }

    // st.rev is included as a key so the list is recomputed when the status/order changes
    val shown: List<PluginEntry> = remember(st.entries, st.rev, filter, query) {
        val q = query.trim().lowercase()
        st.entries.filter { e ->
            (filter == 0 || (filter == 1 && e.enabled) || (filter == 2 && !e.enabled)) &&
                (q.isEmpty() || e.name.lowercase().contains(q))
        }
    }
    val warned: Set<String> = remember(st.issues) { st.issues.filter { it.level >= 2 }.map { it.plugin.lowercase() }.toSet() }
    val pages = maxOf(1, (shown.size + PLUGIN_PAGE - 1) / PLUGIN_PAGE)
    val cur = page.coerceIn(0, pages - 1)
    val pageItems = remember(shown, cur) { shown.drop(cur * PLUGIN_PAGE).take(PLUGIN_PAGE) }
    val hasList = st.name != null

    val askLeave = vm.settings.collectAsState().value.confirmExit && st.dirty
    androidx.activity.compose.BackHandler(enabled = askLeave) { showLeave = true }
    var showIssues by remember { mutableStateOf(false) }
    var paramEntry by remember { mutableStateOf<PluginEntry?>(null) }
    androidx.activity.compose.BackHandler(enabled = showIssues || paramEntry != null) { showIssues = false; paramEntry = null }

    val pe = paramEntry
    if (pe != null) {
        PluginParamsPage(pe) { paramEntry = null }
    } else if (showIssues) {
        PluginIssuesPage(st.issues) { showIssues = false }
    } else Column(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp)) {
ScreenHeader(pl.editTitle, { if (askLeave) showLeave = true else onBack() })
LazyColumn(state = rememberLazyListState(), modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(ScreenGap)) { 
        item { PickerCard(AppIcons.File, pl.upPluginsJs, st.name, AppIcons.File) { pickJs.launch(arrayOf("*/*")) } }
        item { PickerCard(AppIcons.Folder, pl.folderOptLabel, st.folderName, AppIcons.Folder) { pickFolder.launch(null) } }
        item { PickerCard(AppIcons.FolderUpload, pl.outLabel, st.outName, AppIcons.Folder) { pickOut.launch(null) } }
        item { PrimaryButton(pl.savePluginsJs, hasList && !st.busy) { PluginListJobs.save() } }
        item { DetailHint(pl.saveNote + " " + pl.bakNote) }
        if (st.busy) item { BusyBar() }
        val err = st.error
        if (err != null) item { ErrorCard(err) }
        st.message?.let { m -> item { Text(m, color = OK_GREEN, fontWeight = FontWeight.SemiBold, fontSize = 14.sp) } }
        profMsg?.let { m -> item { Text(m, color = OK_GREEN, fontWeight = FontWeight.SemiBold, fontSize = 14.sp) } }
        if (st.dirty) item { Text(pl.unsaved, color = WARN_AMBER, fontSize = 13.sp) }
        if (hasList) {
            item { SecondaryButton(pl.viewIssues(st.issues.size)) { showIssues = true } }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.weight(1f)) { SecondaryButton(pl.profSave) { showSaveProfile = true } }
                    Box(Modifier.weight(1f)) { SecondaryButton(pl.profApply) { profiles = loadProfiles(vm); showApplyProfile = true } }
                }
            }
            item { PickerCard(AppIcons.FolderPlus, pl.upNewPlugin, st.pendingName?.let { pl.pendingNew(it) }, AppIcons.File) { pickNew.launch(arrayOf("*/*")) } }
            item { PrimaryButton(pl.addPlugin, st.pendingName != null) { PluginListJobs.addPending() } }
            panel(pl.listTitle) {
                Text(pl.count(st.entries.size, st.entries.count { it.enabled }), color = p.muted, fontSize = 13.sp)
                AppTextField(query, { query = it }, pl.searchPlugin)
                SegmentedChips(listOf(pl.fAll, pl.fOn, pl.fOff), filter) { filter = it }
                if (shown.size > PLUGIN_PAGE) PluginPager(cur, pages, pl.pageLabel(cur + 1, pages, shown.size)) { page = it }
                if (shown.isEmpty()) Hint(pl.noneMatch) else Hint(pl.tapHint)
                // the plugin rows and the bottom pager belong to the same label background
                pageItems.forEach { e ->
                    AppCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.clickable { selected = e }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                (if (e.name.lowercase() in warned) "⚠ " else "") + e.name + (if (e.isNew) "  [" + pl.newTag + "]" else ""),
                                color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                                maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
                            )
                            Text(if (e.enabled) pl.stOn else pl.stOff, color = if (e.enabled) OK_GREEN else BAD_RED, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                if (shown.size > PLUGIN_PAGE) PluginPager(cur, pages, pl.pageLabel(cur + 1, pages, shown.size)) { page = it }
            }
        }
    }
}

    val sel = selected
    if (sel != null) PluginInfoDialog(
        entry = sel,
        order = st.entries.indexOf(sel) + 1,
        total = st.entries.size,
        issues = st.issues.filter { it.plugin.equals(sel.name, true) },
        onClose = { selected = null },
        onRemoved = { selected = null },
        onParams = { selected = null; paramEntry = sel },
    )
    if (showLeave) ConfirmDialog(
        pl.unsaved, pl.leaveMsg, pl.leaveYes, pl.leaveNo,
        onConfirm = { showLeave = false; PluginListJobs.clear(); onBack() },
        onDismiss = { showLeave = false },
    )
    if (showSaveProfile) ProfileNameDialog(
        onSave = { name ->
            val m = loadProfiles(vm)
            val snap = PluginListJobs.snapshot()
            m[name] = snap
            saveProfiles(vm, m)
            profiles = m
            profMsg = pl.profSaved(name, snap.size)
            showSaveProfile = false
        },
        onDismiss = { showSaveProfile = false },
    )
    if (showApplyProfile) ProfileListDialog(
        profiles = profiles,
        onApply = { name ->
            profiles[name]?.let { PluginListJobs.applyProfile(name, it) }
            profMsg = null
            showApplyProfile = false
        },
        onDelete = { name ->
            val m = loadProfiles(vm)
            m.remove(name)
            saveProfiles(vm, m)
            profiles = m
        },
        onDismiss = { showApplyProfile = false },
    )
}

@Composable
private fun ProfileNameDialog(onSave: (String) -> Unit, onDismiss: () -> Unit) {
    val p = LocalPalette.current
    val pl = LocalStr.current.pl
    var name by remember { mutableStateOf("") }
    AppAlert(
        onDismissRequest = onDismiss,
        title = { DlgTitle(pl.profSave) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppTextField(name, { name = it }, pl.profName)
                Text(pl.profNote, color = p.muted, fontSize = 12.sp, lineHeight = 17.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = { if (name.isNotBlank()) onSave(name.trim()) }) { OneLineText(pl.profOk, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = p.accent) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { OneLineText(pl.profCancel, fontSize = 14.sp, color = p.text) }
        },
    )
}

@Composable
private fun ProfileListDialog(profiles: Map<String, Map<String, Boolean>>, onApply: (String) -> Unit, onDelete: (String) -> Unit, onDismiss: () -> Unit) {
    val p = LocalPalette.current
    val pl = LocalStr.current.pl
    AppAlert(
        onDismissRequest = onDismiss,
        title = { Text(pl.profApply, fontWeight = FontWeight.Bold, color = p.text) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 380.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (profiles.isEmpty()) Text(pl.profNone, color = p.muted, fontSize = 13.sp)
                profiles.keys.toList().forEach { n ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            n + " (" + (profiles[n]?.size ?: 0) + ")", color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                            maxLines = 2, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).clickable { onApply(n) }.padding(vertical = 10.dp),
                        )
                        TextButton(onClick = { onDelete(n) }) { OneLineText(pl.profDelete, fontSize = 13.sp, color = BAD_RED) }
                    }
                }
                Text(pl.profNote, color = p.muted, fontSize = 12.sp, lineHeight = 17.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { OneLineText(pl.dlgClose, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = p.accent) }
        },
    )
}

@Composable
private fun PluginInfoDialog(entry: PluginEntry, order: Int, total: Int, issues: List<PluginIssue>, onClose: () -> Unit, onRemoved: () -> Unit, onParams: () -> Unit) {
    val p = LocalPalette.current
    val pl = LocalStr.current.pl
    var on by remember(entry) { mutableStateOf(entry.enabled) }
    var confirmDel by remember { mutableStateOf(false) }
    val params = remember(entry) { entry.parameters.entries.toList() }
    AppAlert(
        onDismissRequest = onClose,
        title = { Text(entry.name, fontWeight = FontWeight.Bold, color = p.text, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 400.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(pl.dlgOrder + ": " + order + " / " + total, color = p.muted, fontSize = 13.sp)
                Row(Modifier.fillMaxWidth().clickable { on = !on; PluginListJobs.setEnabled(entry, on) }, verticalAlignment = Alignment.CenterVertically) {
                    Text(pl.dlgStatus + ": " + (if (on) pl.stOn else pl.stOff), color = p.text, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Switch(
                        checked = on,
                        onCheckedChange = { v -> on = v; PluginListJobs.setEnabled(entry, v) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = p.accent, checkedTrackColor = p.accent.copy(alpha = 0.45f),
                            uncheckedThumbColor = p.muted, uncheckedTrackColor = p.muted.copy(alpha = 0.3f),
                        ),
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.weight(1f)) { SecondaryButton(pl.moveUp, order > 1) { PluginListJobs.move(entry, -1) } }
                    Box(Modifier.weight(1f)) { SecondaryButton(pl.moveDown, order < total) { PluginListJobs.move(entry, 1) } }
                    Box(Modifier.weight(1f)) { SecondaryButton(pl.remove) { confirmDel = true } }
                }
                if (issues.isNotEmpty()) {
                    Text(pl.dlgIssues, color = WARN_AMBER, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    issues.forEach { i -> Text(levelLabel(pl, i.level) + ": " + i.text, color = levelColor(i.level), fontSize = 12.sp, lineHeight = 16.sp) }
                }
                Text(pl.dlgDesc, color = p.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(entry.description.ifEmpty { pl.dlgNone }, color = p.text, fontSize = 13.sp)
                Text(pl.dlgParams + " (" + params.size + ")", color = p.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                if (params.isEmpty()) Text(pl.dlgNone, color = p.muted, fontSize = 12.sp)
                else SecondaryButton(pl.viewParams, onClick = onParams)
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { OneLineText(pl.dlgClose, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = p.accent) }
        },
    )
    if (confirmDel) ConfirmDialog(
        pl.removeTitle, pl.removeMsg(entry.name), pl.remove, pl.profCancel,
        onConfirm = { confirmDel = false; PluginListJobs.remove(entry); onRemoved() },
        onDismiss = { confirmDel = false },
    )
}

// ============================ Plugin Checker ============================
