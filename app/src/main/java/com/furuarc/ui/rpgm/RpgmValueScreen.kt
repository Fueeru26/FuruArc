package com.furuarc.ui.rpgm

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Switch
import androidx.compose.material.SwitchDefaults
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.app.MainViewModel
import com.furuarc.core.rpgm.EditField
import com.furuarc.core.rpgm.EditSection
import com.furuarc.i18n.r
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.ConfirmDialog
import com.furuarc.ui.components.DetailLink
import com.furuarc.ui.components.DropdownOption
import com.furuarc.ui.components.FieldDropdownMenu
import com.furuarc.ui.components.PickerCard
import com.furuarc.ui.components.SecondaryButton
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.rememberLazyListState
import com.furuarc.ui.components.trackWidth
import com.furuarc.ui.theme.LabelSection
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.LocalStr
import kotlinx.coroutines.launch

@Composable
private fun GroupPicker(titles: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val p = LocalPalette.current
    var open by remember { mutableStateOf(false) }
    val anchorW = remember { mutableStateOf(0.dp) }
    Box(Modifier.fillMaxWidth().trackWidth(anchorW)) {
        AppCard(Modifier.fillMaxWidth()) {
            Text(
                titles.getOrElse(selected) { "" },
                color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp,
                modifier = Modifier.fillMaxWidth().clickable { open = true }.padding(16.dp),
            )
        }
        FieldDropdownMenu(expanded = open, anchorWidth = anchorW.value, onDismiss = { open = false }) {
            titles.forEachIndexed { i, t ->
                DropdownOption(t, i == selected) { open = false; onSelect(i) }
            }
        }
    }
}

@Composable
private fun ValueRow(f: EditField, edits: SnapshotStateMap<String, String>) {
    val p = LocalPalette.current
    val cur = edits[f.key] ?: f.value
    if (f.type == 1) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(f.label, color = p.text, fontSize = 16.sp, modifier = Modifier.weight(1f))
            Switch(
                checked = cur == "true",
                onCheckedChange = { v -> edits[f.key] = v.toString() },
                colors = SwitchDefaults.colors(checkedThumbColor = p.accent, checkedTrackColor = p.accent.copy(alpha = 0.5f)),
            )
        }
    } else {
        AppTextField(value = cur, onValueChange = { v -> edits[f.key] = v }, label = f.label, number = f.type == 0)
    }
}

/** Value Editor view state shared by all sections. */
private class ValueView(
    val edits: SnapshotStateMap<String, String>,
    val query: String,
    val filter: Int, // 0 all, 1 filled (not 0/false), 2 changed
    val group: Int,
    val bulk: SnapshotStateMap<String, String>,
    val stat: Int,
    val pages: SnapshotStateMap<String, Int>,
)

private fun isListSection(id: String) = id != "general" && id != "chars"

/** Rows shown for [sec] according to search and filter. */
private fun visibleFields(sec: EditSection, v: ValueView): List<EditField> {
    val g = if (sec.id == "chars") sec.groups.getOrNull(v.group) else sec.groups.firstOrNull()
    val q = v.query.trim().lowercase()
    return (g?.fields ?: emptyList()).filter { f ->
        // search and "Filled" use the initial value, so rows do not disappear while typing;
        // the edited value is only read for the "Changed" filter
        val textOk = q.isEmpty() || sec.id == "general" ||
            f.label.lowercase().contains(q) || f.value.lowercase().contains(q)
        val filterOk = when (v.filter) {
            1 -> !isListSection(sec.id) || (f.value != "0" && f.value != "false" && f.value.isNotEmpty())
            2 -> (v.edits[f.key] ?: f.value) != f.value
            else -> true
        }
        textOk && filterOk
    }
}

private val BULK_NUM = Regex("-?\\d+")

private val STAT_KEYS = listOf("/_level", "/_hp", "/_mp", "/_tp")

private val STAT_NAMES = listOf("Level", "HP", "MP", "TP")

/** Bulk action for one section: fills the edit field of the visible rows; the result is written after pressing Apply. */
@Composable
private fun BulkBar(sec: EditSection, shown: List<EditField>, v: ValueView, onStat: (Int) -> Unit) {
    val s = LocalStr.current
    val p = LocalPalette.current
    val text = v.bulk[sec.id] ?: "99"
    val valid = BULK_NUM.matches(text.trim())
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(s.r.bulkTitle, color = p.text, fontWeight = FontWeight.SemiBold)
            if (sec.id == "switches") {
                val sw = shown.filter { it.type == 1 }
                SecondaryButton(s.r.bulkAllOn) { for (f in sw) v.edits[f.key] = "true" }
                SecondaryButton(s.r.bulkAllOff) { for (f in sw) v.edits[f.key] = "false" }
            } else {
                AppTextField(value = text, onValueChange = { t -> v.bulk[sec.id] = t.filter { c -> c.isDigit() || c == '-' } }, label = s.r.bulkValue, number = true)
                if (sec.id == "chars") {
                    SegmentedChips(STAT_NAMES, v.stat, onStat)
                    SecondaryButton(s.r.bulkChars) {
                        if (valid) for (g in sec.groups) for (f in g.fields) {
                            if (f.key.endsWith(STAT_KEYS[v.stat])) v.edits[f.key] = text.trim()
                        }
                    }
                } else {
                    val nums = shown.filter { it.type == 0 }
                    SecondaryButton(s.r.bulkSetShown(nums.size)) {
                        if (valid) for (f in nums) v.edits[f.key] = text.trim()
                    }
                }
            }
            DetailLink(s.r.bulkNote, 12.sp, 17.sp)
        }
    }
}

private fun LazyListScope.valueSectionItems(
    sec: EditSection,
    title: String,
    v: ValueView,
    onGroup: (Int) -> Unit,
    onStat: (Int) -> Unit,
    scrollTo: (String) -> Unit,
    accent: Color,
    muted: Color,
    addedNote: String,
): IntArray {
    // counted manually: [0] = number of items added, [1] = number of items after the top pager (for jumping to the top of the page)
    var added = 0
    item(key = "h-" + sec.id) { Text(title, color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
    added++
    if (sec.id == "chars") {
        val titles = sec.groups.map { it.title }
        item(key = "pick-chars") { GroupPicker(titles, v.group, onGroup) }
        added++
    }
    val fields = visibleFields(sec, v)
    if (sec.id != "general") {
        item(key = "bulk-" + sec.id) { BulkBar(sec, fields, v, onStat) }
        added++
    }
    if (sec.id == "items" || sec.id == "weapons" || sec.id == "armors") {
        if (sec.groups.firstOrNull()?.fields?.any { it.value == "0" } == true) {
            item(key = "note-" + sec.id) { Text(addedNote, color = muted, fontSize = 12.sp) }
            added++
        }
    }
    val pageKey = if (sec.id == "chars") "chars:" + v.group else sec.id
    val pages = maxOf(1, (fields.size + PER_PAGE - 1) / PER_PAGE)
    val page = (v.pages[pageKey] ?: 0).coerceIn(0, pages - 1)
    val slice = fields.subList(page * PER_PAGE, minOf(fields.size, (page + 1) * PER_PAGE))
    // the rows and their pagers share one label background (a single list item, so a page change jumps to its top)
    item(key = "vals-" + sec.id) {
        LabelSection(null) {
            if (pages > 1) PagerBar(page, pages) { np -> v.pages[pageKey] = np }
            slice.forEach { f -> key(f.key) { ValueRow(f, v.edits) } }
            if (pages > 1) PagerBar(page, pages) { np ->
                v.pages[pageKey] = np
                scrollTo(sec.id)
            }
        }
    }
    added++
    val afterTop = 0
    return intArrayOf(added, afterTop)
}

@Composable
fun ValueScreen(vm: MainViewModel, onBack: () -> Unit) {
    val s = LocalStr.current
    val p = LocalPalette.current
    val edits = remember { mutableStateMapOf<String, String>() }
    val bulk = remember { mutableStateMapOf<String, String>() }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(0) }
    var actor by remember { mutableStateOf(0) }
    var stat by remember { mutableStateOf(0) }
    var backup by remember { mutableStateOf(false) }
    var showLeave by remember { mutableStateOf(false) }
    var baseline by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var pending by remember { mutableStateOf<Map<String, String>?>(null) }
    val appSettings by vm.settings.collectAsState()
    val cur by vm.state.collectAsState()
    LaunchedEffect(cur.done) {
        if (cur.done) pending?.let { baseline = it; pending = null }
    }
    val requestBack: () -> Unit = {
        if (appSettings.confirmExit && edits.toMap() != baseline) showLeave = true else onBack()
    }
    BackHandler(enabled = appSettings.confirmExit) { requestBack() }
    val pages = remember { mutableStateMapOf<String, Int>() }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    // sec.id -> number of items from after that section's top pager to the end of the list (filled when the list is built)
    val jump = remember { HashMap<String, Int>() }
    val scrollUp: (String) -> Unit = { id ->
        scope.launch {
            val after = jump[id]
            if (after != null) listState.scrollToItem((listState.layoutInfo.totalItemsCount - after - 1).coerceAtLeast(0))
        }
    }
    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            edits.clear(); bulk.clear(); pages.clear(); actor = 0; query = ""; filter = 0
            baseline = emptyMap(); pending = null
            vm.rpgmInputFile(uri)
        }
    }
    val pickNames = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) vm.rpgmNamesFolder(uri)
    }
    val pickOut = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) vm.setOutputTree(uri)
    }
    val view = ValueView(edits, query, filter, actor, bulk, stat, pages)
    val accent = p.accent
    val muted = p.muted
    JobScreen(
        vm, s.menuValueTitle, null, requestBack,
        tail = { st ->
            val secs = st.rpgm.edit
            if (secs.isNotEmpty()) {
                item(key = "val-title") { ColumnTitle(s.r.valueColTitle) }
                item(key = "search") {
                    AppTextField(value = query, onValueChange = { v -> query = v; pages.clear() }, label = s.r.searchNameId)
                }
                item(key = "filter") {
                    SegmentedChips(listOf(s.r.filterAll, s.r.filterFilled, s.r.filterChanged), filter) { i -> filter = i; pages.clear() }
                }
                val res = secs.map { sec ->
                    valueSectionItems(sec, s.valueSection(sec.id), view, { i -> actor = i }, { i -> stat = i }, scrollUp, accent, muted, s.r.addedItemsNote)
                }
                for ((k, sec) in secs.withIndex()) {
                    var later = 0
                    for (j in k + 1 until secs.size) later += res[j][0]
                    jump[sec.id] = res[k][1] + later
                }
            }
        },
        listState = listState,
    ) { st, onCancel ->
        val r = st.rpgm
        item {
            PickerCard(
                icon = AppIcons.File,
                label = s.valueFile,
                value = r.fileName,
                trailingIcon = AppIcons.Folder,
                onClick = { if (!st.running) pickFile.launch(arrayOf("*/*")) },
            )
        }
        item {
            PickerCard(
                icon = AppIcons.Folder,
                label = s.r.namesFolderLabel,
                value = r.namesName,
                trailingIcon = AppIcons.FolderPlus,
                onClick = { if (!st.running) pickNames.launch(null) },
            )
        }
        val info = r.namesInfo
        item {
            if (info != null) Text(info, color = if (r.namesOk) p.muted else Color(0xFFE57373), fontSize = 13.sp)
            else Text(s.r.namesHint, color = p.muted, fontSize = 13.sp, lineHeight = 18.sp)
        }
        val err = r.error
        if (err != null) item { ErrorCard(err) }
        item {
            PickerCard(
                icon = AppIcons.FolderUpload,
                label = s.outputDir,
                value = st.outName,
                trailingIcon = AppIcons.FolderPlus,
                onClick = { if (!st.running) pickOut.launch(null) },
            )
        }
        item { BackupCheck(backup, !st.running) { v -> backup = v } }
        if (r.fileName == null) item { DetailLink(s.valueHint, 13.sp, 18.sp) }
        runButton(st, s.btnApply, vm.canRunEdit(), onCancel) {
            pending = edits.toMap()
            vm.applyEdits(edits.toMap(), backup)
        }
    }
    if (showLeave) {
        ConfirmDialog(
            title = s.unsavedTitle,
            message = s.r.exitMsg,
            yes = s.unsavedYes,
            no = s.unsavedNo,
            onConfirm = { showLeave = false; onBack() },
            onDismiss = { showLeave = false },
        )
    }
}

// ---------- Translation Editor ----------
