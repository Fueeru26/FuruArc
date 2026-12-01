package com.furuarc.ui.tools

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.common.FileOps
import com.furuarc.core.common.RenameOpts
import com.furuarc.core.common.RenameRow
import com.furuarc.i18n.fileToolsStr
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.AppDropdown
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.ConfirmDialog
import com.furuarc.ui.components.DetailHint
import com.furuarc.ui.components.PageNav
import com.furuarc.ui.components.PickerCard
import com.furuarc.ui.components.PrimaryButton
import com.furuarc.ui.components.ScreenGap
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.SecondaryButton
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.optionsTitle
import com.furuarc.ui.components.panel
import com.furuarc.ui.components.rememberLazyListState
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class RenEntry(val uri: Uri, val name: String, val isDir: Boolean, val dir: String, val size: Long)

/** Rename result: [undo] holds (current uri, current name, old name) for the Undo button. */
private class RenResult(val done: Int, val failed: Int, val undo: List<Triple<Uri, String, String>>, val error: String?)

/**
 * Rename [items] = (uri, current name, new name) in two phases: all files are first given a temporary
 * name, then the final name. This makes name swaps (a->b, b->a) and chained names safe.
 * Files that fail in the second phase are restored to their old names.
 */
private fun applyRename(ctx: Context, items: List<Triple<Uri, String, String>>): RenResult {
    val resolver = ctx.contentResolver
    val stamp = System.currentTimeMillis().toString(36)
    val temp = ArrayList<Triple<Uri, String, String>>() // (temporary uri, old name, new name)
    try {
        for ((i, x) in items.withIndex()) {
            val tmpName = ".furuarc_tmp_${stamp}_$i"
            val nu = DocumentsContract.renameDocument(resolver, x.first, tmpName) ?: throw IOException(x.second)
            temp.add(Triple(nu, x.second, x.third))
        }
    } catch (e: Exception) {
        for (t in temp) {
            try { DocumentsContract.renameDocument(resolver, t.first, t.second) } catch (e2: Exception) { }
        }
        return RenResult(0, items.size, emptyList(), e.message ?: "?")
    }
    val undo = ArrayList<Triple<Uri, String, String>>()
    var failed = 0
    for (t in temp) {
        val nu = try { DocumentsContract.renameDocument(resolver, t.first, t.third) } catch (e: Exception) { null }
        if (nu != null) {
            undo.add(Triple(nu, t.third, t.second))
        } else {
            try { DocumentsContract.renameDocument(resolver, t.first, t.second) } catch (e: Exception) { }
            failed++
        }
    }
    return RenResult(undo.size, failed, undo, null)
}

private class PlanItem(val entry: RenEntry, val row: RenameRow)

private const val REN_PER_PAGE = 50 // Bulk Rename preview, same as the Translation Editor

/** Preview page navigation: ‹ page label › (same look as the Translation Editor). */
@Composable
internal fun RenPager(page: Int, pages: Int, label: String, onPage: (Int) -> Unit) {
    PageNav(page, pages, onPage)
}

/** Bulk Rename: pick a folder (optionally with subfolders), set the new-name rules, view the preview, then apply (can be undone). */
@Composable
fun BatchRenameScreen(onBack: () -> Unit) {
    val p = LocalPalette.current
    val f = fileToolsStr(LocalLang.current)
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    var dir by remember { mutableStateOf<Uri?>(null) }
    var dirName by remember { mutableStateOf<String?>(null) }
    var entries by remember { mutableStateOf<List<RenEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var recIdx by remember { mutableStateOf(0) } // 0 this folder only, 1 including subfolders
    var extFilter by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(0) }
    var find by remember { mutableStateOf("") }
    var replace by remember { mutableStateOf("") }
    var caseIdx by remember { mutableStateOf(0) } // 0 case-sensitive, 1 ignore case
    var pattern by remember { mutableStateOf("{nama}_{no}") }
    var start by remember { mutableStateOf("1") }
    var digits by remember { mutableStateOf("3") }
    var prefix by remember { mutableStateOf("") }
    var suffix by remember { mutableStateOf("") }
    var wrongCs by remember { mutableStateOf("windows-1252") }
    var rightCs by remember { mutableStateOf("Shift_JIS") }
    var letters by remember { mutableStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var undo by remember { mutableStateOf<List<Triple<Uri, String, String>>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    var page by remember { mutableStateOf(0) }
    val listState = rememberLazyListState()

    fun load() {
        val d = dir ?: return
        val rec = recIdx == 1
        loading = true
        scope.launch {
            val l = withContext(Dispatchers.IO) { try { listFolder(ctx, d, rec) } catch (e: Exception) { emptyList() } }
            entries = l
            loading = false
        }
    }

    val pickDir = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { u ->
        if (u != null) {
            try { ctx.contentResolver.takePersistableUriPermission(u, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION) } catch (e: Exception) { }
            dir = u
            dirName = DocumentsContract.getTreeDocumentId(u).substringAfterLast(':').ifEmpty { "/" }
            note = null
            undo = emptyList()
            query = ""; page = 0
            load()
        }
    }

    val files = remember(entries, extFilter) {
        entries.filter { !it.isDir && FileOps.matchesExt(it.name, extFilter) }
            .sortedWith(Comparator<RenEntry> { a, b ->
                val d = FileOps.naturalCompare(a.dir, b.dir)
                if (d != 0) d else {
                    val c = FileOps.naturalCompare(a.name, b.name)
                    if (c != 0) c else a.name.compareTo(b.name)
                }
            })
    }
    val opts = RenameOpts(
        mode = mode,
        find = find,
        replace = replace,
        ignoreCase = caseIdx == 1,
        pattern = pattern,
        start = start.toIntOrNull() ?: 1,
        digits = (digits.toIntOrNull() ?: 1).coerceIn(1, 9),
        prefix = prefix,
        suffix = suffix,
        caseMode = letters,
        wrongCs = wrongCs,
        rightCs = rightCs,
    )
    val plan = remember(files, entries, mode, find, replace, caseIdx, pattern, start, digits, prefix, suffix, letters, wrongCs, rightCs) {
        val byDir = entries.groupBy { it.dir }
        val res = ArrayList<PlanItem>()
        for ((d, fs) in files.groupBy { it.dir }) {
            val existing = (byDir[d] ?: emptyList()).map { it.name }
            val pl = FileOps.planRename(fs.map { it.name }, existing, opts)
            for (i in fs.indices) res.add(PlanItem(fs[i], pl.rows[i]))
        }
        res
    }
    val changed = plan.count { it.row.status == RenameRow.CHANGE }
    val same = plan.count { it.row.status == RenameRow.SAME }
    val bad = plan.count { it.row.status == RenameRow.CONFLICT || it.row.status == RenameRow.INVALID }
    // search in the preview (old name, new name, or folder); only filters the display, not what gets renamed
    val visible = remember(plan, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) plan else plan.filter { it.row.old.lowercase().contains(q) || it.row.new.lowercase().contains(q) || it.entry.dir.lowercase().contains(q) }
    }
    val pages = maxOf(1, (visible.size + REN_PER_PAGE - 1) / REN_PER_PAGE)
    val curPage = page.coerceIn(0, pages - 1)
    val pageItems = remember(visible, curPage) { visible.drop(curPage * REN_PER_PAGE).take(REN_PER_PAGE) }
    val pageLabel = f.renPageLabel(curPage + 1, pages, visible.size)
    // index of the Preview title item in the LazyColumn: 6 fixed items + rule items (depending on mode) + 1 letter-case row
    val previewIdx = 2

    fun doRename() {
        val items = ArrayList<Triple<Uri, String, String>>()
        for (pi in plan) {
            if (pi.row.status == RenameRow.CHANGE) items.add(Triple(pi.entry.uri, pi.row.old, pi.row.new))
        }
        if (items.isEmpty()) return
        busy = true; note = null
        scope.launch {
            val r = withContext(Dispatchers.IO) { applyRename(ctx, items) }
            busy = false
            if (r.error != null) {
                note = f.fail(r.error) to false
                undo = emptyList()
            } else {
                note = (if (r.failed == 0) f.renDone(r.done) else f.renPartial(r.done, r.failed)) to (r.failed == 0)
                undo = r.undo
            }
            load()
        }
    }

    fun doUndo() {
        val items = undo
        if (items.isEmpty()) return
        busy = true; note = null
        scope.launch {
            val r = withContext(Dispatchers.IO) { applyRename(ctx, items) }
            busy = false
            note = if (r.error != null) f.fail(r.error) to false else f.renUndone(r.done) to (r.failed == 0)
            undo = emptyList()
            load()
        }
    }

    if (confirm) {
        ConfirmDialog(
            title = f.renConfirmTitle(changed),
            message = f.renConfirmMsg,
            yes = f.renRun,
            no = f.renNo,
            onConfirm = { confirm = false; doRename() },
            onDismiss = { confirm = false },
        )
    }

    val renOptTitle = optionsTitle(com.furuarc.ui.theme.LocalLang.current)
    val wrongOpts = listOf("windows-1252" to "Windows-1252", "ISO-8859-1" to "ISO-8859-1", "IBM437" to "CP437 (DOS)")
    val rightOpts = listOf("Shift_JIS" to "Shift-JIS (JP)", "GBK" to "GBK (CN)", "Big5" to "Big5 (TW)", "EUC-KR" to "EUC-KR (KR)", "UTF-8" to "UTF-8")

    Column(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp)) {
ScreenHeader(f.renTitle, onBack)
LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = listState, contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(ScreenGap)) { 
        item { PickerCard(AppIcons.Folder, f.renFolder, dirName, AppIcons.Folder) { if (!busy) pickDir.launch(null) } }
        panel(renOptTitle) {
        run { SegmentedChips(f.renRecursive, recIdx, 14.sp) { recIdx = it; undo = emptyList(); load() } }
        run { AppTextField(value = extFilter, onValueChange = { extFilter = it }, label = f.renExt) }
        run { Hint(f.renExtHint) }
        run {
            AppDropdown(f.renRule, mode.toString(), f.renModes.mapIndexed { i, s -> i.toString() to s }, !busy) { mode = it.toInt() }
        }
        when (mode) {
            0 -> {
                run { AppTextField(value = find, onValueChange = { find = it }, label = f.renFind) }
                run { AppTextField(value = replace, onValueChange = { replace = it }, label = f.renReplace) }
                run { SegmentedChips(f.renCaseMatch, caseIdx) { caseIdx = it } }
            }
            1 -> {
                run { AppTextField(value = pattern, onValueChange = { pattern = it }, label = f.renPattern) }
                run {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.weight(1f)) {
                            AppTextField(value = start, onValueChange = { v -> start = v.filter { ch -> ch.isDigit() }.take(6) }, label = f.renStart, number = true)
                        }
                        Box(Modifier.weight(1f)) {
                            AppTextField(value = digits, onValueChange = { v -> digits = v.filter { ch -> ch.isDigit() }.take(1) }, label = f.renDigits, number = true)
                        }
                    }
                }
                run { DetailHint(f.renPatternHint) }
            }
            2 -> {
                run { AppTextField(value = prefix, onValueChange = { prefix = it }, label = f.renPrefix) }
                run { AppTextField(value = suffix, onValueChange = { suffix = it }, label = f.renSuffix) }
            }
            else -> {
                run { AppDropdown(f.renWrong, wrongCs, wrongOpts, !busy) { wrongCs = it } }
                run { AppDropdown(f.renRight, rightCs, rightOpts, !busy) { rightCs = it } }
                run { DetailHint(f.renFixHint) }
            }
        }
        run { SegmentedChips(f.renLetters, letters, 14.sp) { letters = it } }
        }

        if (dir == null) {
            item { Hint(f.renNoFolder) }
        } else if (loading) {
            item { Hint(f.dupListing) }
        } else if (files.isEmpty()) {
            item { Hint(f.renEmpty) }
        } else {
            panel(f.renPreview) {
            run { Hint(f.renSummary(files.size, changed, same, bad)) }
            run { AppTextField(value = query, onValueChange = { v -> query = v; page = 0 }, label = f.renSearch) }
            if (visible.isEmpty()) run { Hint(f.renNoMatch) }
            if (pages > 1) run { RenPager(curPage, pages, pageLabel) { np -> page = np } }
            pageItems.forEach { pi ->
                AppCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text((if (pi.entry.dir.isEmpty()) "" else pi.entry.dir + "/") + pi.row.old, color = p.muted, fontSize = 12.sp, lineHeight = 16.sp)
                        val color = when (pi.row.status) {
                            RenameRow.SAME -> p.muted
                            RenameRow.CHANGE -> p.text
                            else -> ErrColor
                        }
                        Text("→ " + pi.row.new, color = color, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            if (pages > 1) {
                run {
                    RenPager(curPage, pages, pageLabel) { np ->
                        page = np
                        scope.launch { listState.scrollToItem(previewIdx) }
                    }
                }
            }
            }
            if (bad > 0) item { Text(f.renBad, color = ErrColor, fontSize = 13.sp, lineHeight = 19.sp) }
        }

        item { PrimaryButton(f.renRun, dir != null && !busy && !loading && changed > 0 && bad == 0) { confirm = true } }
        if (undo.isNotEmpty()) item { SecondaryButton(f.renUndo, !busy) { doUndo() } }
        if (busy) item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(f.renBusy, color = p.muted, fontSize = 13.sp)
                LinearProgressIndicator(Modifier.fillMaxWidth(), color = p.accent)
            }
        }
        note?.let { n -> item { NoteCard(n, f.close) { note = null } } }
    }
}
}
