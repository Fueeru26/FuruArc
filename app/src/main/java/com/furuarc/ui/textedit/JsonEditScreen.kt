package com.furuarc.ui.textedit

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.common.Json
import com.furuarc.core.common.JsonTree
import com.furuarc.core.text.TxtDoc
import com.furuarc.i18n.TextEditStr
import com.furuarc.i18n.mediaStr
import com.furuarc.i18n.textEditStr
import com.furuarc.jobs.MediaItem
import com.furuarc.ui.components.AppDialog
import com.furuarc.ui.components.ConfirmDialog
import com.furuarc.ui.components.DetailHint
import com.furuarc.ui.components.PrimaryButton
import com.furuarc.ui.components.ScreenGap
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.SecondaryButton
import com.furuarc.ui.components.SectionLabel
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.panel
import com.furuarc.ui.components.rememberScrollState
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.RowPanel
import com.furuarc.ui.tools.ErrColor
import com.furuarc.ui.tools.Hint
import com.furuarc.ui.tools.NoteCard
import com.furuarc.ui.tools.rememberOutPicker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal fun keyLabel(k: Any): String = if (k is Int) "[$k]" else k.toString()

/** Structured Text File: edit JSON as a tree or as text. */
@Composable
fun JsonEditScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val lang = LocalLang.current
    val te = remember(lang) { textEditStr(lang) }
    val m = remember(lang) { mediaStr(lang) }
    val p = LocalPalette.current
    val scope = rememberCoroutineScope()
    val ep = rememberEditorPrefs()
    val fold = remember { FoldState() }
    val ctl = remember { EditorCtl() }
    val hist = remember { TextHistory() }
    val find = remember(te) { FindState(te, ctl) }
    val panel = remember { TePanel(listOf("json"), "json") }
    val pageScroll = rememberScrollState()
    val areaH = editorAreaHeight(0.75f)
    var pendingStart by remember { mutableStateOf<(() -> Unit)?>(null) }
    var doc by remember { mutableStateOf<JsonDoc?>(null) }
    var serial by remember { mutableStateOf(0) }
    var view by remember { mutableStateOf(0) } // 0 = tree, 1 = text
    var textSerial by remember { mutableStateOf(0) }
    var textEdited by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    var note by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var dirty by remember { mutableStateOf(false) }
    var tick by remember { mutableStateOf(0) }
    var selPos by remember { mutableStateOf(0) }
    var statusText by remember { mutableStateOf("") }
    var optOpen by remember { mutableStateOf(false) }
    var confirmBack by remember { mutableStateOf(false) }
    var confirmReload by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var draftOffer by remember { mutableStateOf<String?>(null) }
    val pickOut = rememberOutPicker { u, n -> ep.out = u; ep.outName = n }

    fun resetState() {
        dirty = false; note = null; find.open = false; find.msg = null; ctl.et = null; ctl.pending = null; statusText = ""; textEdited = false
        tick = 0; selPos = 0; draftOffer = null
    }

    fun enterText(d: JsonDoc) {
        val t = if (d.pristine || !d.valid) d.loaded.text else Json.write(d.root, true)
        ctl.et = null; ctl.pending = t
        hist.reset(t); textSerial++; textEdited = false; selPos = 0; statusText = ""
        find.open = false; find.msg = null
        view = 1
    }

    fun openItem(item: MediaItem) {
        if (busy) return
        busy = true; err = null; note = null
        scope.launch {
            // read, decode, and parse JSON on the IO thread
            val res = withContext(Dispatchers.IO) {
                val o = openTextFile(ctx, te, item, ep.enc)
                val ld = o.loaded
                var root: Any? = null
                var valid = true
                var perr: String? = null
                if (ld != null) {
                    try { root = Json.parse(ld.text) } catch (e: Exception) { valid = false; perr = e.message } catch (t: Throwable) { valid = false; perr = t.javaClass.simpleName }
                }
                Triple(o, root, if (valid) null else (perr ?: ""))
            }
            busy = false
            val r = res.first
            val ld = r.loaded
            val bytes = r.bytes
            if (ld == null || bytes == null) {
                err = r.error
            } else {
                val root = res.second
                val perr = res.third
                val valid = perr == null
                resetState()
                serial++
                val d = JsonDoc(item, false, bytes, ld, root, valid, serial)
                doc = d
                val dr0 = Drafts.load(ctx, item.uri.toString())
                if (dr0 != null && dr0 != ld.text) draftOffer = dr0
                if (!valid || !JsonTree.isContainer(root) || ep.jsonView == 1) {
                    enterText(d)
                    if (!valid) note = Pair(perr ?: "", false)
                    else if (!JsonTree.isContainer(root)) note = Pair(te.rootScalar, false)
                } else {
                    view = 0
                }
            }
        }
    }

    fun createItem(fileName: String) {
        if (busy) return
        busy = true; err = null; note = null
        val content = newFileContent("json")
        scope.launch {
            val cf = withContext(Dispatchers.IO) { createTextFile(ctx, te, ep, fileName, content.toByteArray(Charsets.UTF_8), m.needOut) }
            busy = false
            val uri = cf.uri
            if (!cf.ok || uri == null) {
                err = cf.msg
            } else {
                resetState()
                serial++
                val d = JsonDoc(MediaItem(uri, cf.name, "", content.length.toLong()), true, content.toByteArray(Charsets.UTF_8), TxtDoc.Loaded(content, "utf8", false, false), Json.parse(content), true, serial)
                d.memo.savedUri = uri
                doc = d
                view = if (ep.jsonView == 1) 1 else 0
                if (view == 1) enterText(d)
                note = Pair(cf.msg, true)
            }
        }
    }

    fun guarded(action: () -> Unit) {
        if (doc != null && dirty) pendingStart = action else action()
    }

    fun switchView(to: Int) {
        val d = doc ?: return
        if (to == view) return
        if (to == 1) {
            enterText(d)
        } else {
            if (textEdited || !d.valid) {
                val parsed = try { Json.parse(ctl.text()) } catch (e: Exception) { note = Pair(e.message ?: "", false); return }
                if (!JsonTree.isContainer(parsed)) { note = Pair(te.rootScalar, false); return }
                d.pushUndo()
                d.root = parsed; d.valid = true; d.pristine = false; d.rev++; d.path = emptyList()
            }
            view = 0
        }
    }

    fun mutate(block: () -> Unit) {
        val d = doc ?: return
        d.pushUndo()
        block()
        d.pristine = false
        d.rev++
        dirty = true
    }

    fun reload() {
        val d = doc ?: return
        val ld = TxtDoc.decode(d.bytes, ep.enc)
        d.loaded = ld
        var perr: String? = null
        try { d.root = Json.parse(ld.text); d.valid = true } catch (e: Exception) { d.valid = false; perr = e.message }
        d.pristine = true; d.path = emptyList(); d.rev++
        dirty = false; note = perr?.let { Pair(it, false) }
        if (view == 1 || !d.valid) enterText(d)
    }

    fun prettify() {
        try {
            val r = Json.parse(ctl.text())
            ctl.setText(Json.write(r, true))
            dirty = true; textEdited = true; tick++
        } catch (e: Exception) {
            note = Pair(e.message ?: "", false)
        }
    }

    fun textUndo() { val s = hist.undo(ctl.text()); if (s != null) { ctl.setText(s); dirty = true; textEdited = true } }
    fun textRedo() { val s = hist.redo(); if (s != null) { ctl.setText(s); dirty = true; textEdited = true } }

    fun treeUndo() { val d = doc ?: return; try { if (d.undo()) dirty = true } catch (e: Exception) { note = Pair(e.message ?: "", false) } }
    fun treeRedo() { val d = doc ?: return; try { if (d.redo()) dirty = true } catch (e: Exception) { note = Pair(e.message ?: "", false) } }

    fun save() {
        val d = doc ?: return
        if (saving) return
        val text: String
        if (view == 1) {
            val t = ctl.text()
            try { Json.parse(t) } catch (e: Exception) { note = Pair(te.jsonNotSaved(e.message ?: ""), false); return }
            text = t
        } else {
            text = if (d.pristine) d.loaded.text else Json.write(d.root, ep.jsonFmt == 0)
        }
        val prep = encodeForSave(te, text, d.loaded, d.fmt)
        val bytes = prep.first
        if (bytes == null) { note = Pair(prep.second ?: "", false); return }
        saving = true; note = null
        scope.launch {
            val res = withContext(Dispatchers.IO) {
                teSaveDoc(ctx, te, ep, d.item, d.created, bytes, d.outName.ifBlank { d.item.name }, d.memo, m.needOut)
            }
            saving = false
            note = Pair(res.msg, res.ok)
            if (res.ok) { dirty = false; d.bytes = bytes; Drafts.clear(ctx, d.item.uri.toString()) }
        }
    }

    val requestBack: () -> Unit = {
        if (doc != null && dirty) confirmBack = true else onBack()
    }
    BackHandler(enabled = true) { requestBack() }
    LaunchedEffect(doc?.serial) {
        if (doc != null) { delay(150); pageScroll.animateScrollTo(pageScroll.maxValue) }
    }

    LaunchedEffect(tick) {
        if (tick > 0) { delay(700); hist.commit(ctl.text()) }
    }
    val rv = doc?.rev ?: 0
    LaunchedEffect(tick, rv, dirty) {
        val dd = doc
        if (dd != null && dirty && (tick > 0 || rv > 0)) {
            delay(2000)
            val txt = if (view == 1 || !dd.valid) ctl.text() else Json.write(dd.root, true)
            Drafts.save(ctx, dd.item.uri.toString(), txt)
        }
    }
    LaunchedEffect(selPos, tick, doc, view) {
        if (doc != null && view == 1) {
            delay(150)
            val cs = ctl.et?.text
            if (cs != null) {
                val lc = TxtDoc.lineCol(cs, selPos)
                statusText = te.status(lc.first, lc.second, cs.length)
            }
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        ScreenHeader(title = "JSON", onBack = requestBack)
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(pageScroll),
            verticalArrangement = Arrangement.spacedBy(ScreenGap),
        ) {
            TePanelUi(
                panel, ep, te, fold, busy, pickOut, te.createJsonNote,
                onCreate = { name -> guarded { createItem(name) } },
                onEdit = { item -> guarded { openItem(item) } },
            )
            if (busy && panel.mode != 2) Hint(te.opening)
            val e = err
            if (e != null && panel.mode != 2) Text(e, color = ErrColor, fontSize = 13.sp, lineHeight = 18.sp)
            val d = doc
            if (d != null && panel.mode != 2) {
                AreaTitle(te.editorArea)
                AreaFileName(d.item.name, dirty)
                RowPanel(Modifier.height(areaH).fillMaxWidth()) { Column(Modifier.fillMaxSize().padding(10.dp)) {
            SegmentedChips(listOf(te.viewTree, te.viewText), view, 14.sp) { switchView(it) }
            Spacer(Modifier.height(8.dp))
            val canSave = teCanSave(ep, d.created, d.memo)
            if (view == 0 && d.valid && JsonTree.isContainer(d.root)) {
                JsonTreeView(
                    d = d, te = te, note = note, onNoteClose = { note = null },
                    onUndo = { treeUndo() }, onRedo = { treeRedo() }, onMutate = { mutate(it) },
                    onOptions = { optOpen = true },
                    saveText = if (saving) te.saving else te.saveBtn, canSave = !saving && canSave, onSave = { save() },
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(0.7f)) { SecondaryButton("↶") { textUndo() } }
                    Box(Modifier.weight(0.7f)) { SecondaryButton("↷") { textRedo() } }
                    Box(Modifier.weight(1.2f)) { SecondaryButton(te.findBtn) { find.open = !find.open } }
                    Box(Modifier.weight(1.4f)) { SecondaryButton(te.tidyBtn) { prettify() } }
                    Box(Modifier.weight(1.2f)) { SecondaryButton(te.optBtn) { optOpen = true } }
                }
                Spacer(Modifier.height(8.dp))
                if (find.open) {
                    FindPanel(te, find) { if (find.replaceAll()) { dirty = true; textEdited = true; tick++ } }
                    Spacer(Modifier.height(8.dp))
                }
                val nt = note
                if (nt != null) {
                    NoteCard(nt, te.close) { note = null }
                    Spacer(Modifier.height(8.dp))
                }
                key(textSerial) {
                    CodeEditor(
                        ctl, ep.font, ep.wrap, Modifier.weight(1f).fillMaxWidth(),
                        onChanged = { dirty = true; textEdited = true; tick++ },
                        onSelection = { a, _ -> selPos = a },
                        kind = "json", highlight = ep.hl, showLines = ep.lineNo, showWs = ep.showWs,
                    )
                }
                if (ep.symbols) {
                    Spacer(Modifier.height(6.dp))
                    SymbolBar(ctl)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    statusText + (if (statusText.isEmpty()) "" else " · ") + encDisplay(te, d.loaded) + " · " + (if (d.loaded.crlf) "CRLF" else "LF"),
                    color = p.muted, fontSize = 12.sp, maxLines = 1,
                )
                Spacer(Modifier.height(8.dp))
                PrimaryButton(if (saving) te.saving else te.saveBtn, !saving && canSave) { save() }
            }
            Spacer(Modifier.height(12.dp))
                } }
            }
            Spacer(Modifier.height(12.dp))
        }
    }

    if (optOpen && doc != null) {
        val d = doc!!
        AppDialog(te.optTitle, { optOpen = false }, buttons = { DlgBtn(te.close, true) { optOpen = false } }) {
            Column(
                Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(ScreenGap),
            ) {
                FoldSection(fold, "look", te.secLook) { EditorLookBlock(ep, te) }
                FoldSection(fold, "json", te.secJson) { JsonOptionsBlock(ep, te) }
                FoldSection(fold, "enc", te.secEnc) {
                    OpenEncBlock(ep, te) { if (dirty) confirmReload = true else reload() }
                    SaveFormatBlock(te, d.fmt)
                }
                if (!d.created) FoldSection(fold, "out", m.secOut) {
                    EditorOutBlock(ep, te, pickOut, true, d.outName) { d.outName = it }
                }
            }
        }
    }
    val offer = draftOffer
    if (offer != null) {
        ConfirmDialog(
            te.draftTitle, te.draftMsg, te.draftRestore, te.draftIgnore,
            {
                val d = doc
                if (d != null) {
                    try {
                        val r = Json.parse(offer)
                        d.pushUndo()
                        d.root = r; d.valid = true; d.pristine = false; d.rev++; d.path = emptyList()
                        dirty = true
                        if (view == 1 || !JsonTree.isContainer(r)) enterText(d)
                        note = Pair(te.draftRestored, true)
                    } catch (e: Exception) {
                        note = Pair(e.message ?: "", false)
                    }
                }
                draftOffer = null
            },
            { draftOffer = null },
        )
    }
    if (confirmBack) {
        ConfirmDialog(te.unsavedTitle, te.unsavedMsg, te.leave, te.cancel, { confirmBack = false; doc?.let { Drafts.clear(ctx, it.item.uri.toString()) }; onBack() }, { confirmBack = false })
    }
    val ps = pendingStart
    if (ps != null) {
        ConfirmDialog(te.unsavedTitle, te.unsavedMsg, te.leave, te.cancel, { pendingStart = null; doc?.let { Drafts.clear(ctx, it.item.uri.toString()) }; ps() }, { pendingStart = null })
    }
    if (confirmReload) {
        ConfirmDialog(te.reloadTitle, te.reloadMsg, te.reloadYes, te.cancel, { confirmReload = false; reload() }, { confirmReload = false })
    }
}

/** JSON-specific settings: initial view and save format from the tree view. */
@Composable
private fun JsonOptionsBlock(ep: EditorPrefs, te: TextEditStr) {
    SectionLabel(te.jsonStartView)
    SegmentedChips(listOf(te.viewTree, te.viewText), ep.jsonView, 14.sp) { ep.saveJsonView(it) }
    SectionLabel(te.jsonSaveFormat)
    SegmentedChips(listOf(te.fmtPretty, te.fmtMinify), ep.jsonFmt, 14.sp) { ep.saveJsonFmt(it) }
    DetailHint(te.jsonFmtHint)
}

@Composable
internal fun JsonTypeChip(name: String) {
    val p = LocalPalette.current
    Box(Modifier.clip(RoundedCornerShape(50)).background(p.accent.copy(alpha = 0.18f)).padding(horizontal = 12.dp, vertical = 5.dp)) {
        Text(name, color = p.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
