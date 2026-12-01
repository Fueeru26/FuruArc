package com.furuarc.ui.rpgm

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.furuarc.app.MainViewModel
import com.furuarc.core.common.formatBytes
import com.furuarc.core.rpgm.RpgmText
import com.furuarc.core.translate.TrTools
import com.furuarc.i18n.ot
import com.furuarc.i18n.r
import com.furuarc.i18n.x
import com.furuarc.ui.common.copyToClipboard
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.CardRadius
import com.furuarc.ui.components.ConfirmDialog
import com.furuarc.ui.components.DetailLink
import com.furuarc.ui.components.FileNameField
import com.furuarc.ui.components.InfoCard
import com.furuarc.ui.components.PickerCard
import com.furuarc.ui.components.PrimaryButton
import com.furuarc.ui.components.ScreenGap
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.SecondaryButton
import com.furuarc.ui.components.SectionLabel
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.optionsTitle
import com.furuarc.ui.components.rememberLazyListState
import com.furuarc.ui.components.rememberScrollState
import com.furuarc.ui.textedit.OnlineTranslatePage
import com.furuarc.ui.theme.LabelSection
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.LocalStr
import com.furuarc.ui.theme.RowPanel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TranslateScreen(vm: MainViewModel, import: Boolean, onBack: () -> Unit, onTranslateText: (android.net.Uri) -> Unit = {}) {
    val s = LocalStr.current
    val p = LocalPalette.current
    var fmt by remember { mutableStateOf(when (vm.pref("tr_fmt", "txt")) { "csv" -> 0; "json" -> 2; else -> 1 }) }
    var outBase by remember { mutableStateOf("translate") }
    LaunchedEffect(Unit) { vm.setExportBase(outBase) }
    val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) vm.rpgmInputFolder(uri)
    }
    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.rpgmInputFile(uri)
    }
    val pickOut = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) vm.setOutputTree(uri)
    }
    val trSt by vm.state.collectAsState()
    JobScreen(
        vm, if (import) s.trImportTitle else s.trExportTitle, null, onBack,
        onTranslate = if (!import && trSt.done) vm.exportedFile()?.let { u -> { onTranslateText(u) } } else null,
    ) { st, onCancel ->
        val r = st.rpgm
        item {
            PickerCard(
                icon = AppIcons.Folder,
                label = s.gameFolder,
                value = r.inName,
                trailingIcon = AppIcons.FolderPlus,
                onClick = { if (!st.running) pickFolder.launch(null) },
            )
        }
        if (r.inName != null) {
            item {
                Text(
                    if (r.scanning) s.packScanning else s.rpgmFound(r.found, formatBytes(r.foundBytes)),
                    color = p.muted, fontSize = 13.sp,
                )
            }
        }
        if (import) {
            item {
                PickerCard(
                    icon = AppIcons.File,
                    label = s.trFile,
                    value = r.fileName,
                    trailingIcon = AppIcons.Folder,
                    onClick = { if (!st.running) pickFile.launch(arrayOf("*/*")) },
                )
            }
        }
        item {
            LabelSection(optionsTitle(com.furuarc.ui.theme.LocalLang.current)) {
                if (!import) {
                    SectionLabel(s.trFormat)
                    SegmentedChips(listOf("CSV", "TXT", "JSON"), fmt) { i ->
                        if (!st.running) {
                            fmt = i
                            vm.setPref("tr_fmt", when (i) { 1 -> "txt"; 2 -> "json"; else -> "csv" })
                        }
                    }
                    FileNameField(outBase, "." + com.furuarc.core.rpgm.RpgmText.extFor(fmt), s.x.outFileName) {
                        outBase = it; vm.setExportBase(it)
                    }
                }
                if (import) Text(s.trImportNote, color = p.muted, fontSize = 13.sp, lineHeight = 18.sp)
                DetailLink(s.r.trNoteCodes, 13.sp, 18.sp)
            }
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
        runButton(st, if (import) s.btnTrImport else s.btnTrExport, vm.canRunText(import) && (import || outBase.isNotBlank()), onCancel) {
            if (import) vm.translateImport() else vm.translateExport(fmt)
        }
        if (import && !st.running && r.report.isNotEmpty()) item(key = "report") { InfoCard(r.report) }
    }
}

// ---------- Cheat Editor (export / import save) ----------

/** Editor Settings page: each Apply button closes the page and immediately applies its section's settings. */
@Composable
private fun EditorSettingsPage(
    texts: List<String>,
    onDismiss: () -> Unit,
    onFirst: (Boolean) -> Unit,
    onWrap: (Int, Boolean) -> Unit,
    onReplace: (String, String, Boolean, Boolean) -> Unit,
    onFill: () -> Unit,
    onCodes: (Boolean) -> Unit,
    onGlossImport: (Boolean) -> Unit,
    onGlossExport: () -> Unit,
    autoOn: Boolean,
    autoMin: Int,
    onAutoOn: (Boolean) -> Unit,
    onAutoMin: (Int) -> Unit,
) {
    val s = LocalStr.current
    val p = LocalPalette.current
    var letter by remember { mutableStateOf(0) } // 0 = uppercase, 1 = lowercase
    var wrapText by remember { mutableStateOf("40") }
    var keep by remember { mutableStateOf(true) }
    var find by remember { mutableStateOf("") }
    var rep by remember { mutableStateOf("") }
    var ignoreCase by remember { mutableStateOf(true) }
    var whole by remember { mutableStateOf(false) }
    var codesEmpty by remember { mutableStateOf(false) }
    var csvMode by remember { mutableStateOf(0) } // 0 = merge, 1 = replace
    val wrapN = wrapText.toIntOrNull() ?: 0
    // preview the number of matches before applying
    val matches = remember(find, ignoreCase, whole, texts) {
        var words = 0
        var nTexts = 0
        if (find.isNotEmpty()) {
            for (t in texts) {
                val c = TrTools.count(t, find, ignoreCase, whole)
                if (c > 0) {
                    words += c
                    nTexts++
                }
            }
        }
        Pair(words, nTexts)
    }
    Column(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp)) {
        ScreenHeader(s.r.edSettingsBtn, onDismiss)
    Column(
        Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(ScreenGap),
    ) {
        // every part sits on its own label background
        LabelSection(s.r.setFirstLetter) {
            SegmentedChips(listOf(s.r.setUpper, s.r.setLower), letter) { i -> letter = i }
            PrimaryButton(s.btnApply, true) { onFirst(letter == 0) }
        }
        // auto wrap
        LabelSection(s.r.setWrap) {
            AppTextField(
                value = wrapText, onValueChange = { v -> wrapText = v.filter { c -> c.isDigit() }.take(4) },
                label = s.r.setWrapMax, number = true,
            )
            CheckLine(s.r.setKeepWords, keep) { v -> keep = v }
            PrimaryButton(s.btnApply, wrapN > 0) { onWrap(wrapN, keep) }
        }
        // replace
        LabelSection(s.r.setReplace) {
            AppTextField(value = find, onValueChange = { v -> find = v }, label = s.r.setFind)
            AppTextField(value = rep, onValueChange = { v -> rep = v }, label = s.r.setReplaceWith)
            CheckLine(s.r.setIgnoreCase, ignoreCase) { v -> ignoreCase = v }
            CheckLine(s.r.setWholeWord, whole) { v -> whole = v }
            if (find.isNotEmpty()) Text(s.r.edMatches(matches.first, matches.second), color = p.muted, fontSize = 13.sp)
            PrimaryButton(s.btnApply, find.isNotEmpty()) { onReplace(find, rep, ignoreCase, whole) }
        }
        // auto-fill identical entries
        LabelSection(s.r.fillTitle) {
            Text(s.r.fillHint, color = p.muted, fontSize = 13.sp, lineHeight = 18.sp)
            PrimaryButton(s.btnApply, true) { onFill() }
        }
        // auto-fill control codes
        LabelSection(s.r.codesTitle) {
            Text(s.r.codesHint, color = p.muted, fontSize = 13.sp, lineHeight = 18.sp)
            CheckLine(s.r.codesEmpty, codesEmpty) { v -> codesEmpty = v }
            PrimaryButton(s.btnApply, true) { onCodes(codesEmpty) }
        }
        // import / export glossary (CSV)
        LabelSection(s.r.gcsvTitle) {
            Text(s.r.gcsvHint, color = p.muted, fontSize = 13.sp)
            SegmentedChips(listOf(s.r.gcsvMerge, s.r.gcsvReplace), csvMode) { i -> csvMode = i }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) { SecondaryButton(s.r.gcsvImport, true) { onGlossImport(csvMode == 1) } }
                Box(Modifier.weight(1f)) { SecondaryButton(s.r.gcsvExport, true) { onGlossExport() } }
            }
        }
        // draft autosave (takes effect immediately, no Apply button)
        LabelSection(s.r.autoTitle) {
            Text(s.r.autoHint, color = p.muted, fontSize = 13.sp, lineHeight = 18.sp)
            SegmentedChips(listOf(s.r.autoOff, s.r.autoOn), if (autoOn) 1 else 0) { i -> onAutoOn(i == 1) }
            if (autoOn) {
                SegmentedChips(AUTO_MINUTES.map { m -> s.r.autoMin(m) }, AUTO_MINUTES.indexOf(autoMin).coerceAtLeast(0)) { i ->
                    onAutoMin(AUTO_MINUTES[i])
                }
            }
        }
    }
    }
}

/** Glossary window: list of terms (original -> translation), add/delete, and the Apply glossary button. */
@Composable
private fun GlossaryDialog(
    glossary: List<Pair<String, String>>,
    onGlossary: (List<Pair<String, String>>) -> Unit,
    onDismiss: () -> Unit,
    onApply: () -> Unit,
) {
    val s = LocalStr.current
    val p = LocalPalette.current
    var gSrc by remember { mutableStateOf("") }
    var gDst by remember { mutableStateOf("") }
    DialogFrame(
        onDismiss,
        header = {
            Text(
                s.r.glossTitle, color = p.text, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
            )
            DetailLink(s.r.glossHint, 13.sp, 18.sp)
            AppTextField(value = gSrc, onValueChange = { v -> gSrc = v }, label = s.r.glossSource)
            AppTextField(value = gDst, onValueChange = { v -> gDst = v }, label = s.r.edTranslation)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) {
                    SecondaryButton(s.r.glossAdd, gSrc.isNotBlank() && gDst.isNotBlank()) {
                        onGlossary(glossary + Pair(gSrc.trim(), gDst.trim()))
                        gSrc = ""
                        gDst = ""
                    }
                }
                Box(Modifier.weight(1f)) { PrimaryButton(s.r.glossApply, glossary.isNotEmpty()) { onApply() } }
            }
        },
    ) {
        // only the term list scrolls
        if (glossary.isEmpty()) Text(s.r.glossEmpty, color = p.muted, fontSize = 13.sp)
        glossary.forEachIndexed { gi, g ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(g.first + "  →  " + g.second, color = p.text, fontSize = 14.sp, modifier = Modifier.weight(1f))
                IconButton(onClick = { onGlossary(glossary.filterIndexed { k, _ -> k != gi }) }) {
                    Icon(Icons.Filled.Close, contentDescription = null, tint = p.muted)
                }
            }
        }
    }
}

/** One edit history row. [kind]: 1 = newly translated, 2 = edited. */
private class HistRow(val idx: Int, val kind: Int, val orig: String, val tr: String)

/** Edit History window: newest entries on top; Clear History and Close are always visible. */
@Composable
private fun HistoryDialog(rows: List<HistRow>, total: Int, onClear: () -> Unit, onOpen: (Int) -> Unit, onDismiss: () -> Unit) {
    val s = LocalStr.current
    val p = LocalPalette.current
    DialogFrame(
        onDismiss,
        header = {
            Text(
                s.r.histTitle, color = p.text, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
            )
            if (rows.isNotEmpty()) Text(s.r.histNote(rows.size, total), color = p.muted, fontSize = 13.sp)
        },
        actions = { SecondaryButton(s.r.histClear, rows.isNotEmpty(), onClear) },
    ) {
        if (rows.isEmpty()) {
            Text(s.r.histEmpty, color = p.muted, fontSize = 14.sp)
        } else {
            for (r in rows) {
                Column(
                    Modifier.fillMaxWidth().clickable { onOpen(r.idx) }.padding(vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        (if (r.kind == 1) s.r.histNew else s.r.histEdited) + "  #" + (r.idx + 1),
                        color = p.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    )
                    androidx.compose.material.Text(r.orig, color = p.muted, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    androidx.compose.material.Text(r.tr.ifBlank { "—" }, color = p.text, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** Row of five icons in the Translation Editor: Undo, History, Glossary, Online Translation, Editor Settings. */
@Composable
private fun EditorIconBar(canUndo: Boolean, onUndo: () -> Unit, onHistory: () -> Unit, onGlossary: () -> Unit, onOnline: () -> Unit, onSettings: () -> Unit) {
    val s = LocalStr.current
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onUndo, enabled = canUndo, modifier = Modifier.size(52.dp)) {
            Icon(AppIcons.Undo, contentDescription = s.r.edUndo, tint = if (canUndo) p.accent else p.muted.copy(alpha = 0.4f), modifier = Modifier.size(30.dp))
        }
        IconButton(onClick = onHistory, modifier = Modifier.size(52.dp)) {
            Icon(AppIcons.History, contentDescription = s.r.histTitle, tint = p.accent, modifier = Modifier.size(30.dp))
        }
        IconButton(onClick = onGlossary, modifier = Modifier.size(52.dp)) {
            Icon(AppIcons.MenuBook, contentDescription = s.r.glossTitle, tint = p.accent, modifier = Modifier.size(30.dp))
        }
        IconButton(onClick = onOnline, modifier = Modifier.size(52.dp)) {
            Icon(AppIcons.Language, contentDescription = s.ot.title, tint = p.accent, modifier = Modifier.size(30.dp))
        }
        IconButton(onClick = onSettings, modifier = Modifier.size(52.dp)) {
            Icon(AppIcons.Gear, contentDescription = s.r.edSettingsBtn, tint = p.accent, modifier = Modifier.size(30.dp))
        }
    }
}

@Composable
private fun TrRow(orig: String, text: String, glossary: List<Pair<String, String>>, onText: (String) -> Unit) {
    val s = LocalStr.current
    val p = LocalPalette.current
    val ctx = LocalContext.current
    // computed once per original text: rows are typed into repeatedly, so heavy work must not be repeated on every keystroke
    val origCodes = remember(orig) { RpgmText.controlCodes(orig) }
    val sugAll = remember(orig, glossary) { if (glossary.isEmpty()) emptyList() else TrTools.suggestions(orig, glossary) }
    val codeWarn = text.isNotBlank() && origCodes != RpgmText.controlCodes(text)
    // every translation row (Original Text + translation field) sits on its own label background
    RowPanel(Modifier.fillMaxWidth()) {
    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(s.r.edOriginal, color = p.muted, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            IconButton(onClick = { onText(orig) }) {
                Icon(AppIcons.MoveToInbox, contentDescription = s.r.edInsert, tint = p.muted)
            }
            IconButton(onClick = { copyToClipboard(ctx, orig, s.r.edCopied) }) {
                Icon(AppIcons.ContentCopy, contentDescription = s.r.edCopied, tint = p.muted)
            }
        }
        Text(orig, color = p.text, fontSize = 15.sp)
        AppTextField(
            value = text, onValueChange = onText, label = s.r.edTranslation, multiline = true,
        )
        if (codeWarn) Text(s.r.edCodeWarn, color = Color(0xFFFFB74D), fontSize = 12.sp)
        // glossary suggestions: terms found in the original text; tap to insert its translation
        val sug = sugAll.filter { g -> !text.contains(g.second, true) }
        if (sug.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(s.r.edSuggest, color = p.muted, fontSize = 12.sp)
                for (g in sug) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(CardRadius))
                            .background(p.accent.copy(alpha = 0.18f))
                            .clickable { onText(if (text.isBlank()) g.second else text.trimEnd() + " " + g.second) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(g.first + " → " + g.second, color = p.accent, fontSize = 12.sp, maxLines = 1)
                    }
                }
            }
        }
    }
    }
}

@Composable
fun TranslateEditScreen(vm: MainViewModel, onBack: () -> Unit) {
    val s = LocalStr.current
    val p = LocalPalette.current
    val edits = remember { mutableStateMapOf<Int, String>() }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(0) }
    var page by remember { mutableStateOf(0) }
    var ver by remember { mutableStateOf(0) } // incremented on every bulk apply / undo, so the displayed list is recomputed
    var showSettings by remember { mutableStateOf(false) }
    var showGlossary by remember { mutableStateOf(false) }
    var showOnline by remember { mutableStateOf(false) }
    // rows from Online Translation that have not been manually changed (for the "Online results" filter)
    val onlineSet = remember { HashSet<Int>() }
    var showHistory by remember { mutableStateOf(false) }
    var histTick by remember { mutableStateOf(0) } // incremented when the history is cleared so the window is redrawn
    // edit history: entry index -> 1 newly translated / 2 edited (order = oldest to newest)
    val hist = remember { LinkedHashMap<Int, Int>() }
    var glossary by remember { mutableStateOf(TrTools.parseGlossary(vm.pref("tr_glossary", ""))) }
    var importReplace by remember { mutableStateOf(false) }
    var showLeave by remember { mutableStateOf(false) }
    var autoOn by remember { mutableStateOf(vm.pref("tr_auto", "0") == "1") }
    var autoMin by remember { mutableStateOf((vm.pref("tr_auto_min", "2").toIntOrNull() ?: 2).let { m -> if (m in AUTO_MINUTES) m else 2 }) }
    var autoTime by remember { mutableStateOf<String?>(null) }
    // field contents at last load / save, used to detect unsaved changes
    var baseline by remember { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var pending by remember { mutableStateOf<Map<Int, String>?>(null) }
    val appSettings by vm.settings.collectAsState()
    // bulk-apply history: index -> previous text (null = no value yet)
    val undo = remember { mutableStateListOf<Map<Int, String?>>() }
    val ctx = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            edits.clear(); undo.clear(); hist.clear(); onlineSet.clear(); query = ""; filter = 0; page = 0
            vm.rpgmInputFile(uri)
        }
    }
    val pickOut = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) vm.setOutputTree(uri)
    }
    val cur by vm.state.collectAsState()
    val trItems = cur.rpgm.trItems
    // a draft restores its contents; a regular file starts with empty fields
    LaunchedEffect(trItems) {
        edits.clear()
        undo.clear()
        hist.clear()
        onlineSet.clear()
        trItems.forEachIndexed { i, row -> if (row.tr.isNotEmpty()) edits[i] = row.tr }
        baseline = edits.filterValues { it.isNotBlank() }.toMap()
    }
    LaunchedEffect(cur.done) {
        if (cur.done) pending?.let { baseline = it; pending = null }
    }
    // The list of displayed rows is computed when search/filter changes, so rows do not disappear while typing.
    val lowerOrig = remember(trItems) { trItems.map { row -> row.orig.lowercase() } }
    val visible: List<Int> = remember(trItems, query, filter, ver) {
        val q = query.trim().lowercase()
        val out = ArrayList<Int>()
        for ((i, row) in trItems.withIndex()) {
            val t = edits[i] ?: ""
            if (q.isNotEmpty() && !(lowerOrig[i].contains(q) || t.lowercase().contains(q))) continue
            val ok = when (filter) {
                1 -> t.isNotBlank()
                2 -> t.isBlank()
                3 -> i in onlineSet
                else -> true
            }
            if (ok) out.add(i)
        }
        out
    }
    val filledCount = edits.values.count { it.isNotBlank() }
    fun toast(msg: String) = Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
    val pickGlossIn = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val text = ctx.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
                    ?: throw IllegalStateException()
                val g = TrTools.glossaryFromCsv(text)
                if (g.isEmpty()) {
                    toast(s.r.gcsvNoTerms)
                } else {
                    glossary = if (importReplace) g else TrTools.mergeGlossary(glossary, g)
                    vm.setPref("tr_glossary", TrTools.writeGlossary(glossary))
                    toast(s.r.gcsvImported(g.size))
                }
            } catch (e: Exception) {
                toast(s.r.gcsvFail)
            }
        }
    }
    val pickGlossOut = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument()) { uri ->
        if (uri != null) {
            try {
                val data = TrTools.glossaryToCsv(glossary).toByteArray(Charsets.UTF_8)
                ctx.contentResolver.openOutputStream(uri, "wt")?.use { it.write(data) } ?: throw IllegalStateException()
                toast(s.r.gcsvExported(glossary.size))
            } catch (e: Exception) {
                toast(s.r.gcsvFail)
            }
        }
    }
    // record a single entry's change in the history (compared with the file's initial contents)
    val track: (Int, String) -> Unit = { idx, text ->
        val base = trItems.getOrNull(idx)?.tr ?: ""
        hist.remove(idx)
        if (text != base && !(text.isBlank() && base.isBlank())) hist[idx] = if (base.isBlank()) 1 else 2
    }
    // apply bulk changes (index -> new text) and save their history for Undo
    val commit: (Map<Int, String>) -> Unit = { changes ->
        if (changes.isNotEmpty()) {
            undo.add(changes.keys.associateWith { k -> edits[k] })
            if (undo.size > 10) undo.removeAt(0)
            for ((k, t) in changes) {
                edits[k] = t
                track(k, t)
            }
            ver++
        }
        toast(s.r.edApplied(changes.size))
    }
    // change all filled translations (not only the displayed ones) with [f]
    val applyAll: ((String) -> String) -> Unit = { f ->
        val changes = LinkedHashMap<Int, String>()
        for ((i, t) in edits.entries.toList()) {
            if (t.isBlank()) continue
            val nt = f(t)
            if (nt != t) changes[i] = nt
        }
        commit(changes)
    }
    val doUndo: () -> Unit = {
        if (undo.isNotEmpty()) {
            val snap = undo.removeAt(undo.size - 1)
            for ((k, old) in snap) {
                if (old == null) edits.remove(k) else edits[k] = old
                track(k, old ?: "")
            }
            ver++
            toast(s.r.edUndone(snap.size))
        }
    }
    val pages = maxOf(1, (visible.size + TR_PER_PAGE - 1) / TR_PER_PAGE)
    val pg = page.coerceIn(0, pages - 1)
    val slice = visible.subList(pg * TR_PER_PAGE, minOf(visible.size, (pg + 1) * TR_PER_PAGE))
    // draft autosave: only if there are changes since the last save
    val doAuto: () -> Unit = {
        val snap = edits.filterValues { it.isNotBlank() }.toMap()
        if (trItems.isNotEmpty() && snap != baseline) {
            vm.autoSaveDraft(edits.toMap()) { ok ->
                if (ok) {
                    baseline = snap
                    autoTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                }
            }
        }
    }
    val latestAuto by rememberUpdatedState(doAuto)
    LaunchedEffect(autoOn, autoMin) {
        if (autoOn) {
            while (true) {
                delay(autoMin * 60_000L)
                latestAuto()
            }
        }
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, autoOn) {
        val obs = LifecycleEventObserver { _, ev -> if (ev == Lifecycle.Event.ON_STOP && autoOn) latestAuto() }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(obs)
            if (autoOn) latestAuto() // leaving the editor
        }
    }
    val requestBack: () -> Unit = {
        val dirty = edits.filterValues { it.isNotBlank() }.toMap() != baseline
        if (appSettings.confirmExit && dirty) showLeave = true else onBack()
    }
    BackHandler(enabled = appSettings.confirmExit) { requestBack() }
    // tail is the last part of the list: after the top pager come this page's rows + the bottom pager
    val scrollUp: (Int) -> Unit = { n ->
        scope.launch { listState.scrollToItem((listState.layoutInfo.totalItemsCount - (n + 1) - 1).coerceAtLeast(0)) }
    }
    // open entry [target]: the view returns to All without search, moves to its page, then scrolls to its row
    val goTo: (Int) -> Unit = { target ->
        val n = trItems.size
        query = ""; filter = 0; ver++
        val tp = target / TR_PER_PAGE
        page = tp
        val size = minOf(n, (tp + 1) * TR_PER_PAGE) - tp * TR_PER_PAGE
        val allPages = maxOf(1, (n + TR_PER_PAGE - 1) / TR_PER_PAGE)
        val after = (size - (target % TR_PER_PAGE) - 1) + (if (allPages > 1) 1 else 0)
        scope.launch {
            delay(150) // wait for the list to be rebuilt for the new page
            listState.scrollToItem((listState.layoutInfo.totalItemsCount - after - 1).coerceAtLeast(0))
        }
    }
    BackHandler(enabled = showOnline || showSettings) { showOnline = false; showSettings = false }
    if (showOnline) {
        OnlineTranslatePage(
            origs = trItems.map { it.orig },
            trs = List(trItems.size) { i -> edits[i] ?: "" },
            pageIdx = slice,
            editorGlossary = glossary,
            onCommit = { ch, tr -> commit(ch); onlineSet.addAll(tr) },
            onBack = { showOnline = false },
        )
    } else if (showSettings) {
        EditorSettingsPage(
            texts = edits.values.filter { it.isNotBlank() },
            onDismiss = { showSettings = false },
            onFirst = { upper -> showSettings = false; applyAll { t -> TrTools.firstLetter(t, upper) } },
            onWrap = { n, keep -> showSettings = false; applyAll { t -> TrTools.wrap(t, n, keep) } },
            onReplace = { f, r, ic, whole -> showSettings = false; applyAll { t -> TrTools.replace(t, f, r, ic, whole) } },
            onFill = {
                showSettings = false
                val origs = trItems.map { it.orig }
                val trs = List(trItems.size) { i -> edits[i] ?: "" }
                commit(TrTools.fillIdentical(origs, trs))
            },
            onCodes = { includeEmpty ->
                showSettings = false
                val changes = LinkedHashMap<Int, String>()
                for ((i, row) in trItems.withIndex()) {
                    val cur = edits[i] ?: ""
                    val nt = TrTools.fillCodes(row.orig, cur, includeEmpty)
                    if (nt != cur) changes[i] = nt
                }
                commit(changes)
            },
            onGlossImport = { rep -> importReplace = rep; pickGlossIn.launch(arrayOf("*/*")) },
            onGlossExport = {
                if (glossary.isEmpty()) toast(s.r.gcsvNoTerms) else pickGlossOut.launch("glosarium.csv")
            },
            autoOn = autoOn,
            autoMin = autoMin,
            onAutoOn = { v -> autoOn = v; vm.setPref("tr_auto", if (v) "1" else "0") },
            onAutoMin = { m -> autoMin = m; vm.setPref("tr_auto_min", m.toString()) },
        )
    } else JobScreen(
        vm, s.r.edTitle, null, requestBack,
        tail = { _ ->
            if (trItems.isNotEmpty()) {
                item(key = "tr-title") { ColumnTitle(s.r.edColTitle) }
                item(key = "tr-stats") {
                    Column(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        // whole-number percentage (rounded down), so it only changes every 1%
                        val pct = if (trItems.isEmpty()) 0 else (filledCount.toLong() * 100 / trItems.size).toInt().coerceIn(0, 100)
                        Text(
                            s.r.edStats(filledCount, trItems.size, pct), color = p.muted, fontSize = 14.sp,
                            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                        )
                        if (autoOn) {
                            Text(
                                autoTime?.let { t -> s.r.autoSavedAt(t) } ?: s.r.autoWaiting(autoMin),
                                color = p.muted, fontSize = 12.sp,
                                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
                item(key = "tr-icons") {
                    EditorIconBar(
                        canUndo = undo.isNotEmpty(),
                        onUndo = { doUndo() },
                        onHistory = { showHistory = true },
                        onGlossary = { showGlossary = true },
                        onOnline = { showOnline = true },
                        onSettings = { showSettings = true },
                    )
                }
                item(key = "tr-search") {
                    AppTextField(value = query, onValueChange = { v -> query = v; page = 0 }, label = s.r.edSearch)
                }
                item(key = "tr-filter") {
                    SegmentedChips(listOf(s.r.filterAll, s.r.filterFilled, s.r.filterEmpty, s.ot.filterOnline), filter, 14.sp) { i -> filter = i; page = 0 }
                }
                if (pages > 1) item(key = "tr-pg-top") { PagerBar(pg, pages) { np -> page = np } }
                items(slice, key = { idx -> idx }) { idx ->
                    TrRow(trItems[idx].orig, edits[idx] ?: "", glossary) { v -> edits[idx] = v; onlineSet.remove(idx); track(idx, v) }
                }
                if (pages > 1) {
                    item(key = "tr-pg-bot") {
                        PagerBar(pg, pages) { np ->
                            page = np
                            scrollUp(slice.size)
                        }
                    }
                }
            }
        },
        listState = listState,
        summaryTitle = s.r.edSummaryTitle,
        okLabel = s.r.edOkLabel,
    ) { st, onCancel ->
        val r = st.rpgm
        item {
            PickerCard(
                icon = AppIcons.File,
                label = s.r.edFileLabel,
                value = r.fileName,
                trailingIcon = AppIcons.Folder,
                onClick = { if (!st.running) pickFile.launch(arrayOf("*/*")) },
            )
        }
        val info = r.trInfo
        item {
            if (info != null && r.error == null) Text(info, color = p.muted, fontSize = 13.sp)
            else if (r.fileName == null) DetailLink(s.r.edHint, 13.sp, 18.sp)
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
        if (!st.running) {
            item {
                SecondaryButton(s.r.edSaveDraft, vm.canRunTrEdit()) {
                    pending = edits.filterValues { it.isNotBlank() }.toMap()
                    vm.saveTranslation(edits.toMap(), true)
                }
            }
        }
        runButton(st, s.r.edApply, vm.canRunTrEdit(), onCancel) {
            pending = edits.filterValues { it.isNotBlank() }.toMap()
            vm.saveTranslation(edits.toMap(), false)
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
    if (showHistory) {
        val tick = histTick
        val all = hist.entries.toList().asReversed()
        HistoryDialog(
            rows = all.take(200).map { e -> HistRow(e.key, e.value, trItems.getOrNull(e.key)?.orig ?: "", edits[e.key] ?: "") },
            total = all.size,
            onClear = { hist.clear(); histTick = tick + 1 },
            onOpen = { idx -> showHistory = false; goTo(idx) },
            onDismiss = { showHistory = false },
        )
    }
    if (showGlossary) {
        GlossaryDialog(
            glossary = glossary,
            onGlossary = { g ->
                glossary = g
                vm.setPref("tr_glossary", TrTools.writeGlossary(g))
            },
            onDismiss = { showGlossary = false },
            onApply = {
                showGlossary = false
                val origs = trItems.map { it.orig }
                val trs = List(trItems.size) { i -> edits[i] ?: "" }
                commit(TrTools.glossaryChanges(origs, trs, glossary))
            },
        )
    }
}
