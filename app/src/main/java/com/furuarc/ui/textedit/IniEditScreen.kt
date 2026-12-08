package com.furuarc.ui.textedit

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.common.Ini
import com.furuarc.core.text.TxtDoc
import com.furuarc.i18n.TextEditStr
import com.furuarc.i18n.mediaStr
import com.furuarc.i18n.textEditStr
import com.furuarc.jobs.MediaItem
import com.furuarc.ui.components.AppDialog
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.ConfirmDialog
import com.furuarc.ui.components.PrimaryButton
import com.furuarc.ui.components.ScreenGap
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.SecondaryButton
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

@Composable
internal fun MenuItemText(text: String, danger: Boolean = false, onClick: () -> Unit) {
    val p = LocalPalette.current
    DropdownMenuItem(onClick = onClick) { Text(text, color = if (danger) ErrColor else p.text) }
}

internal class IniDoc(val item: MediaItem, val created: Boolean, bytes0: ByteArray, loaded0: TxtDoc.Loaded, lines0: ArrayList<String>) {
    var bytes by mutableStateOf(bytes0)
    var loaded by mutableStateOf(loaded0)
    var lines: ArrayList<String> = lines0
    var rev by mutableStateOf(0)
    var pristine = true
    /** null = section list; otherwise the name of the currently open section ("" = global section). */
    var section by mutableStateOf<String?>(null)
    val memo = SaveMemo()
    val fmt = DocFormat()
    var outName by mutableStateOf(item.name)

    private val undoS = ArrayList<String>()
    private val redoS = ArrayList<String>()
    private var chars = 0L

    fun pushUndo() {
        val s = Ini.join(lines)
        undoS.add(s); chars += s.length
        while ((undoS.size > 40 || chars > 24_000_000L) && undoS.size > 1) chars -= undoS.removeAt(0).length
        redoS.clear()
    }

    private fun fix() {
        val sec = section
        if (sec != null && sec != Ini.GLOBAL && Ini.parse(lines).none { it.isSection && it.section == sec }) section = null
    }

    fun undo(): Boolean {
        if (undoS.isEmpty()) return false
        redoS.add(Ini.join(lines))
        val s = undoS.removeAt(undoS.size - 1)
        chars -= s.length
        lines = Ini.split(s); rev++; pristine = false; fix()
        return true
    }

    fun redo(): Boolean {
        if (redoS.isEmpty()) return false
        undoS.add(Ini.join(lines))
        lines = Ini.split(redoS.removeAt(redoS.size - 1)); rev++; pristine = false; fix()
        return true
    }
}

@Composable
private fun KeyValueDialog(
    te: TextEditStr, title: String, keyLabel: String, keyEditable: Boolean, valueLabel: String?,
    initKey: String, initValue: String, others: Set<String>, onSave: (String, String) -> Unit, onDismiss: () -> Unit,
) {
    var key by remember { mutableStateOf(initKey) }
    var value by remember { mutableStateOf(initValue) }
    val badKey = keyEditable && (key.isEmpty() || key.contains('=') || key.contains(']') || key.contains('\n'))
    val dup = keyEditable && key != initKey && key in others
    AppDialog(
        title, onDismiss,
        buttons = {
            DlgBtn(te.cancel, false) { onDismiss() }
            DlgBtn(te.saveBtn, true, !badKey && !dup) { onSave(key.trim(), value) }
        },
    ) {
        Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (keyEditable) AppTextField(value = key, onValueChange = { key = it.replace("\n", "") }, label = keyLabel)
            if (dup) Text(te.keyExists, color = ErrColor, fontSize = 13.sp)
            if (valueLabel != null) AppTextField(value = value, onValueChange = { value = it.replace("\n", "") }, label = valueLabel)
        }
    }
}

/** INI/CFG editor: Create File / Upload File panel on top, section and key list in the "Text Editor Area". Comments and original formatting are left unchanged. */
@Composable
fun IniEditScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val lang = LocalLang.current
    val te = remember(lang) { textEditStr(lang) }
    val m = remember(lang) { mediaStr(lang) }
    val p = LocalPalette.current
    val scope = rememberCoroutineScope()
    val ep = rememberEditorPrefs()
    val fold = remember { FoldState() }
    val panel = remember { TePanel(extList("ini, cfg, conf, properties, desktop, txt"), "ini") }
    val pageScroll = rememberScrollState()
    val areaH = editorAreaHeight(0.75f)
    var doc by remember { mutableStateOf<IniDoc?>(null) }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    var note by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var dirty by remember { mutableStateOf(false) }
    var optOpen by remember { mutableStateOf(false) }
    var confirmBack by remember { mutableStateOf(false) }
    var confirmReload by remember { mutableStateOf(false) }
    var pendingStart by remember { mutableStateOf<(() -> Unit)?>(null) }
    var saving by remember { mutableStateOf(false) }
    var draftOffer by remember { mutableStateOf<String?>(null) }
    var editLine by remember { mutableStateOf(-1) }
    var addKey by remember { mutableStateOf(false) }
    var addSec by remember { mutableStateOf(false) }
    var renameSec by remember { mutableStateOf<String?>(null) }
    var menuFor by remember { mutableStateOf(-1) }
    val pickOut = rememberOutPicker { u, n -> ep.out = u; ep.outName = n }

    fun openItem(item: MediaItem) {
        if (busy) return
        busy = true; err = null; note = null
        scope.launch {
            val res = withContext(Dispatchers.IO) {
                val o = openTextFile(ctx, te, item, ep.enc)
                val ld = o.loaded
                Pair(o, if (ld != null) Ini.split(ld.text) else null)
            }
            busy = false
            val r = res.first
            val ld = r.loaded
            val bytes = r.bytes
            val lines = res.second
            if (ld == null || bytes == null || lines == null) {
                err = r.error
            } else {
                dirty = false; note = null; draftOffer = null
                doc = IniDoc(item, false, bytes, ld, lines)
                val dr0 = Drafts.load(ctx, item.uri.toString())
                if (dr0 != null && dr0 != ld.text) draftOffer = dr0
            }
        }
    }

    fun createItem(fileName: String) {
        if (busy) return
        busy = true; err = null; note = null
        scope.launch {
            val cf = withContext(Dispatchers.IO) { createTextFile(ctx, te, ep, fileName, ByteArray(0), m.needOut) }
            busy = false
            val uri = cf.uri
            if (!cf.ok || uri == null) {
                err = cf.msg
            } else {
                dirty = false; draftOffer = null
                val nd = IniDoc(MediaItem(uri, cf.name, "", 0L), true, ByteArray(0), TxtDoc.Loaded("", "utf8", false, false), Ini.split(""))
                nd.memo.savedUri = uri
                doc = nd
                note = Pair(cf.msg, true)
            }
        }
    }

    fun guarded(action: () -> Unit) {
        if (doc != null && dirty) pendingStart = action else action()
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
        d.loaded = ld; d.lines = Ini.split(ld.text); d.section = null
        d.pristine = true; d.rev++; dirty = false
    }

    fun save() {
        val d = doc ?: return
        if (saving) return
        val text: String = if (d.pristine) {
            d.loaded.text
        } else {
            val j = Ini.join(d.lines)
            if (!d.loaded.text.endsWith("\n") && j.endsWith("\n")) j.dropLast(1) else j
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

    val rv = doc?.rev ?: 0
    LaunchedEffect(rv, dirty) {
        val dd = doc
        if (dd != null && dirty && rv > 0) {
            delay(2000)
            Drafts.save(ctx, dd.item.uri.toString(), Ini.join(dd.lines))
        }
    }
    LaunchedEffect(doc) {
        if (doc != null) { delay(150); pageScroll.animateScrollTo(pageScroll.maxValue) }
    }

    val requestBack: () -> Unit = {
        val d0 = doc
        if (d0 != null && d0.section != null) d0.section = null
        else if (d0 != null && dirty) confirmBack = true
        else onBack()
    }
    BackHandler(enabled = true) { requestBack() }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        ScreenHeader(title = "INI / CFG", onBack = requestBack)
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(pageScroll),
            verticalArrangement = Arrangement.spacedBy(ScreenGap),
        ) {
            TePanelUi(
                panel, ep, te, fold, busy, pickOut, null,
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
            val canSave = teCanSave(ep, d.created, d.memo)
            val rev = d.rev
            val entries = remember(rev) { Ini.parse(d.lines) }
            val sec = d.section
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(0.8f)) { SecondaryButton("↶") { if (d.undo()) dirty = true } }
                Box(Modifier.weight(0.8f)) { SecondaryButton("↷") { if (d.redo()) dirty = true } }
                Box(Modifier.weight(1.6f)) { SecondaryButton(te.optBtn) { optOpen = true } }
            }
            Spacer(Modifier.height(8.dp))
            val nt = note
            if (nt != null) {
                NoteCard(nt, te.close) { note = null }
                Spacer(Modifier.height(8.dp))
            }
            // breadcrumb
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "←", color = if (sec == null) p.muted else p.accent, fontSize = 22.sp,
                    modifier = Modifier.clickable(enabled = sec != null) { d.section = null }.padding(end = 12.dp),
                )
                Text(te.rootName, color = if (sec == null) p.text else p.accent, fontSize = 15.sp, modifier = Modifier.clickable { d.section = null })
                if (sec != null) {
                    Text("  ›  ", color = p.muted, fontSize = 15.sp)
                    Text(if (sec == Ini.GLOBAL) te.iniGlobal else "[$sec]", color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1)
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(p.outline))
            if (sec == null) {
                val names = ArrayList<String>()
                if (entries.any { !it.isSection && it.section == Ini.GLOBAL }) names.add(Ini.GLOBAL)
                for (e in entries) if (e.isSection) names.add(e.section)
                LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                    if (names.isEmpty()) item { Box(Modifier.padding(16.dp)) { Hint(te.iniEmpty) } }
                    items(names.size) { i ->
                        val nm = names[i]
                        val count = entries.count { !it.isSection && it.section == nm }
                        val headLine = entries.firstOrNull { it.isSection && it.section == nm }?.line ?: -1
                        Column(Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth().clickable { d.section = nm }.padding(start = 8.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(if (nm == Ini.GLOBAL) te.iniGlobal else "[$nm]", color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(te.itemCount(count), color = p.muted, fontSize = 14.sp)
                                }
                                Text("›", color = p.accent, fontSize = 24.sp, modifier = Modifier.padding(horizontal = 8.dp))
                                if (nm != Ini.GLOBAL) Box {
                                    Text("⋮", color = p.muted, fontSize = 22.sp, modifier = Modifier.clickable { menuFor = headLine }.padding(horizontal = 14.dp, vertical = 8.dp))
                                    DropdownMenu(expanded = menuFor == headLine, onDismissRequest = { menuFor = -1 }) {
                                        MenuItemText(te.iniRenameSection) { menuFor = -1; renameSec = nm }
                                        MenuItemText(te.menuDelete, true) { menuFor = -1; mutate { Ini.removeSection(d.lines, headLine) } }
                                    }
                                }
                            }
                            Box(Modifier.fillMaxWidth().height(1.dp).background(p.outline.copy(alpha = 0.4f)))
                        }
                    }
                }
            } else {
                val keys = entries.filter { !it.isSection && it.section == sec }
                LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                    if (keys.isEmpty()) item { Box(Modifier.padding(16.dp)) { Hint(te.emptyContainer) } }
                    items(keys.size) { i ->
                        val e = keys[i]
                        Column(Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth().clickable { editLine = e.line }.padding(start = 8.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(e.key, color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(if (e.value.isEmpty()) "\"\"" else e.value, color = p.accent, fontSize = 14.sp, fontFamily = FontFamily.Monospace, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                Box {
                                    Text("⋮", color = p.muted, fontSize = 22.sp, modifier = Modifier.clickable { menuFor = e.line }.padding(horizontal = 14.dp, vertical = 8.dp))
                                    DropdownMenu(expanded = menuFor == e.line, onDismissRequest = { menuFor = -1 }) {
                                        MenuItemText(te.menuEdit) { menuFor = -1; editLine = e.line }
                                        MenuItemText(te.menuDelete, true) { menuFor = -1; mutate { d.lines.removeAt(e.line) } }
                                    }
                                }
                            }
                            Box(Modifier.fillMaxWidth().height(1.dp).background(p.outline.copy(alpha = 0.4f)))
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { SecondaryButton("＋ " + (if (sec == null) te.iniAddSection else te.iniAddKey)) { if (sec == null) addSec = true else addKey = true } }
                Box(Modifier.weight(1f)) { PrimaryButton(if (saving) te.saving else te.saveBtn, !saving && canSave) { save() } }
            }
            Spacer(Modifier.height(12.dp))
            if (editLine >= 0 && editLine < d.lines.size) {
                val en = entries.firstOrNull { it.line == editLine && !it.isSection }
                if (en != null) {
                    val line = editLine
                    KeyValueDialog(
                        te, te.editTitle(en.key), te.keyLabel, true, te.valueText, en.key, en.value,
                        entries.filter { !it.isSection && it.section == en.section }.map { it.key }.toSet(),
                        onSave = { k, v -> mutate { Ini.setValue(d.lines, line, v); if (k != en.key) Ini.setKey(d.lines, line, k) }; editLine = -1 },
                        onDismiss = { editLine = -1 },
                    )
                }
            }
            if (addKey && sec != null) {
                KeyValueDialog(
                    te, te.iniAddKey, te.keyLabel, true, te.valueText, "", "",
                    entries.filter { !it.isSection && it.section == sec }.map { it.key }.toSet(),
                    onSave = { k, v -> mutate { Ini.addKey(d.lines, sec, k, v) }; addKey = false },
                    onDismiss = { addKey = false },
                )
            }
            if (addSec) {
                KeyValueDialog(
                    te, te.iniAddSection, te.iniSectionName, true, null, "", "",
                    entries.filter { it.isSection }.map { it.section }.toSet(),
                    onSave = { k, _ -> mutate { Ini.addSection(d.lines, k) }; addSec = false },
                    onDismiss = { addSec = false },
                )
            }
            val rs = renameSec
            if (rs != null) {
                val head = entries.firstOrNull { it.isSection && it.section == rs }
                if (head != null) {
                    KeyValueDialog(
                        te, te.iniRenameSection, te.iniSectionName, true, null, rs, "",
                        entries.filter { it.isSection }.map { it.section }.toSet(),
                        onSave = { k, _ -> mutate { Ini.renameSection(d.lines, head.line, k) }; renameSec = null },
                        onDismiss = { renameSec = null },
                    )
                }
            }
                } }
            }
            Spacer(Modifier.height(12.dp))
        }
    }

    if (optOpen && doc != null) {
        val d = doc!!
        AppDialog(te.optTitle, { optOpen = false }, buttons = { DlgBtn(te.close, true) { optOpen = false } }) {
            Column(Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(ScreenGap)) {
                FoldSection(fold, "enc", te.secEnc) {
                    OpenEncBlock(ep, te) { if (dirty) confirmReload = true else reload() }
                    SaveFormatBlock(te, d.fmt)
                }
                if (!d.created) FoldSection(fold, "out", m.secOut) { EditorOutBlock(ep, te, pickOut, true, d.outName) { d.outName = it } }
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
                    d.pushUndo()
                    d.lines = Ini.split(offer)
                    d.pristine = false; d.rev++
                    dirty = true
                    note = Pair(te.draftRestored, true)
                }
                draftOffer = null
            },
            { draftOffer = null },
        )
    }
    if (confirmBack) ConfirmDialog(te.unsavedTitle, te.unsavedMsg, te.leave, te.cancel, { confirmBack = false; doc?.let { Drafts.clear(ctx, it.item.uri.toString()) }; onBack() }, { confirmBack = false })
    val ps = pendingStart
    if (ps != null) ConfirmDialog(te.unsavedTitle, te.unsavedMsg, te.leave, te.cancel, { pendingStart = null; doc?.let { Drafts.clear(ctx, it.item.uri.toString()) }; ps() }, { pendingStart = null })
    if (confirmReload) ConfirmDialog(te.reloadTitle, te.reloadMsg, te.reloadYes, te.cancel, { confirmReload = false; reload() }, { confirmReload = false })
}
