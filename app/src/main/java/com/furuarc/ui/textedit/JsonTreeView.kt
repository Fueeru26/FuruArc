package com.furuarc.ui.textedit

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Switch
import androidx.compose.material.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.common.JNum
import com.furuarc.core.common.JsonTree
import com.furuarc.i18n.TextEditStr
import com.furuarc.ui.components.AppDialog
import com.furuarc.ui.components.AppDropdown
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.PrimaryButton
import com.furuarc.ui.components.SecondaryButton
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.rememberLazyListState
import com.furuarc.ui.components.rememberScrollState
import com.furuarc.ui.media.CheckRow
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.tools.ErrColor
import com.furuarc.ui.tools.Hint
import com.furuarc.ui.tools.NoteCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
private fun JsonRow(
    te: TextEditStr, k: Any, v: Any?, highlight: Boolean,
    onClick: () -> Unit, onEdit: () -> Unit, onDup: () -> Unit, onUp: () -> Unit, onDown: () -> Unit,
    onSort: (() -> Unit)?, onCopyPath: () -> Unit, onDelete: () -> Unit,
) {
    val p = LocalPalette.current
    var menu by remember { mutableStateOf(false) }
    val container = JsonTree.isContainer(v)
    Column(Modifier.fillMaxWidth().background(if (highlight) p.accent.copy(alpha = 0.12f) else Color.Transparent)) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(start = 8.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(keyLabel(k), color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (container) {
                    Text(if (v is Map<*, *>) te.propCount(JsonTree.size(v)) else te.itemCount(JsonTree.size(v)), color = p.muted, fontSize = 14.sp)
                    if (JsonTree.size(v) > 0) Text(JsonTree.inner(v), color = p.muted, fontSize = 12.sp, fontFamily = FontFamily.Monospace, maxLines = 1, overflow = TextOverflow.Ellipsis)
                } else {
                    Text(JsonTree.scalarText(v), color = p.accent, fontSize = 14.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                }
            }
            if (container) Text("›", color = p.accent, fontSize = 24.sp, modifier = Modifier.padding(horizontal = 8.dp))
            else JsonTypeChip(te.typeName(JsonTree.typeOf(v)))
            Box {
                Text("⋮", color = p.muted, fontSize = 22.sp, modifier = Modifier.clickable { menu = true }.padding(horizontal = 14.dp, vertical = 8.dp))
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(onClick = { menu = false; onEdit() }) { Text(te.menuEdit, color = p.text) }
                    DropdownMenuItem(onClick = { menu = false; onDup() }) { Text(te.menuDuplicate, color = p.text) }
                    DropdownMenuItem(onClick = { menu = false; onUp() }) { Text(te.menuUp, color = p.text) }
                    DropdownMenuItem(onClick = { menu = false; onDown() }) { Text(te.menuDown, color = p.text) }
                    if (onSort != null) DropdownMenuItem(onClick = { menu = false; onSort() }) { Text(te.menuSort, color = p.text) }
                    DropdownMenuItem(onClick = { menu = false; onCopyPath() }) { Text(te.menuCopyPath, color = p.text) }
                    DropdownMenuItem(onClick = { menu = false; onDelete() }) { Text(te.menuDelete, color = ErrColor) }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(p.outline.copy(alpha = 0.4f)))
    }
}

/** JSON tree view: breadcrumb, child list, search, add, edit. */
@Composable
internal fun JsonTreeView(
    d: JsonDoc, te: TextEditStr, note: Pair<String, Boolean>?, onNoteClose: () -> Unit,
    onUndo: () -> Unit, onRedo: () -> Unit, onMutate: ((() -> Unit)) -> Unit, onOptions: () -> Unit,
    saveText: String, canSave: Boolean, onSave: () -> Unit, modifier: Modifier,
) {
    val ctx = LocalContext.current
    val p = LocalPalette.current
    val listState = rememberLazyListState()
    var searchOpen by remember { mutableStateOf(false) }
    var searchQ by remember { mutableStateOf("") }
    var searchCase by remember { mutableStateOf(false) }
    var hits by remember { mutableStateOf<List<List<Any>>>(emptyList()) }
    var highlight by remember { mutableStateOf<Any?>(null) }
    var editing by remember { mutableStateOf<Any?>(null) }
    var adding by remember { mutableStateOf(false) }

    val path = d.path
    val cur = remember(d.rev, path) { JsonTree.get(d.root, path) }
    val kids = remember(d.rev, path) { JsonTree.children(cur) }
    val isObj = cur is Map<*, *>

    LaunchedEffect(searchQ, searchCase, d.rev, searchOpen) {
        if (!searchOpen || searchQ.isEmpty()) { hits = emptyList(); return@LaunchedEffect }
        delay(300)
        hits = withContext(Dispatchers.Default) { JsonTree.search(d.root, searchQ, searchCase) }
    }
    LaunchedEffect(path, highlight) {
        val h = highlight
        if (h != null) {
            val i = kids.indexOfFirst { it.first == h }
            if (i >= 0) listState.scrollToItem(i)
        }
    }

    Column(modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(0.8f)) { SecondaryButton("↶") { onUndo() } }
            Box(Modifier.weight(0.8f)) { SecondaryButton("↷") { onRedo() } }
            Box(Modifier.weight(1.4f)) { SecondaryButton(te.findBtn) { searchOpen = !searchOpen } }
            Box(Modifier.weight(1.4f)) { SecondaryButton(te.optBtn) { onOptions() } }
        }
        Spacer(Modifier.height(8.dp))
        if (searchOpen) {
            AppTextField(value = searchQ, onValueChange = { searchQ = it }, label = te.searchKeyValue)
            CheckRow(te.caseSensitive, searchCase) { searchCase = it }
            if (searchQ.isNotEmpty()) Hint(te.hitCount(hits.size))
            Spacer(Modifier.height(4.dp))
        }
        if (note != null) {
            NoteCard(note, te.close) { onNoteClose() }
            Spacer(Modifier.height(8.dp))
        }
        // breadcrumb
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "←", color = if (path.isEmpty()) p.muted else p.accent, fontSize = 22.sp,
                modifier = Modifier.clickable(enabled = path.isNotEmpty()) { d.path = path.dropLast(1); highlight = null }.padding(end = 12.dp),
            )
            Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    te.rootName, color = if (path.isEmpty()) p.text else p.accent, fontSize = 15.sp,
                    textDecoration = if (path.isEmpty()) null else TextDecoration.Underline,
                    modifier = Modifier.clickable { d.path = emptyList(); highlight = null },
                )
                path.forEachIndexed { i, k ->
                    Text("  ›  ", color = p.muted, fontSize = 15.sp)
                    Text(
                        keyLabel(k), color = if (i == path.size - 1) p.text else p.accent, fontSize = 15.sp, maxLines = 1,
                        fontWeight = if (i == path.size - 1) FontWeight.SemiBold else null,
                        textDecoration = if (i == path.size - 1) null else TextDecoration.Underline,
                        modifier = Modifier.clickable { d.path = path.take(i + 1); highlight = null },
                    )
                }
            }
            Box(Modifier.padding(start = 8.dp)) { JsonTypeChip(te.typeName(JsonTree.typeOf(cur))) }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(p.outline))

        if (searchOpen && searchQ.isNotEmpty()) {
            LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                items(hits.size) { i ->
                    val h = hits[i]
                    val v = JsonTree.get(d.root, h)
                    Column(
                        Modifier.fillMaxWidth().clickable {
                            d.path = h.dropLast(1); highlight = h.last(); searchOpen = false
                        }.padding(vertical = 10.dp, horizontal = 8.dp),
                    ) {
                        Text(JsonTree.pathString(h), color = p.accent, fontSize = 13.sp, fontFamily = FontFamily.Monospace, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (JsonTree.isContainer(v)) te.typeName(JsonTree.typeOf(v)) else JsonTree.scalarText(v, 80), color = p.muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(p.outline.copy(alpha = 0.4f)))
                }
            }
        } else {
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = listState) {
                if (kids.isEmpty()) item { Box(Modifier.padding(16.dp)) { Hint(te.emptyContainer) } }
                items(kids.size) { i ->
                    val k = kids[i].first
                    val v = kids[i].second
                    JsonRow(
                        te, k, v, highlight == k,
                        onClick = { if (JsonTree.isContainer(v)) { d.path = path + k; highlight = null } else editing = k },
                        onEdit = { editing = k },
                        onDup = {
                            onMutate {
                                val copy = JsonTree.deepCopy(v)
                                JsonTree.insertAfter(cur, k, if (cur is Map<*, *>) JsonTree.uniqueKey(JsonTree.obj(cur), k.toString()) else "", copy)
                            }
                        },
                        onUp = { onMutate { JsonTree.move(cur, k, -1) } },
                        onDown = { onMutate { JsonTree.move(cur, k, 1) } },
                        onSort = if (v is Map<*, *>) ({ onMutate { JsonTree.sortKeys(JsonTree.obj(v)) } }) else null,
                        onCopyPath = {
                            val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("path", JsonTree.pathString(path + k)))
                            Toast.makeText(ctx, te.copied, Toast.LENGTH_SHORT).show()
                        },
                        onDelete = { onMutate { JsonTree.remove(cur, k) } },
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { SecondaryButton("＋ " + te.addBtn) { adding = true } }
            Box(Modifier.weight(1f)) { PrimaryButton(saveText, canSave) { onSave() } }
        }
    }

    val ek = editing
    if (ek != null && JsonTree.exists(cur, listOf(ek))) {
        val others: Set<String> = if (cur is Map<*, *>) cur.keys.map { it as String }.toSet() - (ek as? String ?: "") else emptySet()
        JsonEditDialog(
            te, te.editTitle(keyLabel(ek)), keyEditable = isObj, requireKey = false, initKey = ek as? String ?: "",
            indexLabel = if (isObj) null else keyLabel(ek), initial = JsonTree.get(cur, listOf(ek)), others = others,
            onSave = { nk, nv ->
                onMutate {
                    if (isObj) {
                        val mm = JsonTree.obj(cur)
                        JsonTree.renameKey(mm, ek as String, nk)
                        JsonTree.put(mm, nk, nv)
                    } else {
                        JsonTree.put(cur, ek, nv)
                    }
                }
                editing = null
            },
            onDismiss = { editing = null },
        )
    }
    if (adding) {
        val others: Set<String> = if (cur is Map<*, *>) cur.keys.map { it as String }.toSet() else emptySet()
        JsonEditDialog(
            te, te.addTitle, keyEditable = isObj, requireKey = true, initKey = "",
            indexLabel = if (isObj) null else "[" + JsonTree.size(cur) + "]", initial = "", others = others,
            onSave = { nk, nv -> onMutate { JsonTree.add(cur, nk, nv) }; adding = false },
            onDismiss = { adding = false },
        )
    }
}

/** Edit/add one value dialog: key, type, and value according to type (switch for boolean, − / + for numbers). */
@Composable
private fun JsonEditDialog(
    te: TextEditStr, title: String, keyEditable: Boolean, requireKey: Boolean, initKey: String, indexLabel: String?,
    initial: Any?, others: Set<String>, onSave: (String, Any?) -> Unit, onDismiss: () -> Unit,
) {
    val p = LocalPalette.current
    var key by remember { mutableStateOf(initKey) }
    var type by remember { mutableStateOf(JsonTree.typeOf(initial)) }
    var textV by remember { mutableStateOf((initial as? String) ?: "") }
    var numV by remember { mutableStateOf((initial as? JNum)?.raw ?: "0") }
    var boolV by remember { mutableStateOf(initial == true) }
    var step by remember { mutableStateOf("1") }
    var container by remember { mutableStateOf(if (JsonTree.isContainer(initial)) initial else null) }

    fun build(): Any? = when (type) {
        JsonTree.TEXT -> textV
        JsonTree.NUMBER -> JNum(numV.trim())
        JsonTree.BOOLEAN -> boolV
        JsonTree.NULL -> null
        else -> container ?: JsonTree.defaultFor(type)
    }

    fun changeType(nt: String) {
        val nv = JsonTree.convert(build(), nt)
        type = nt
        when (nt) {
            JsonTree.TEXT -> textV = (nv as? String) ?: ""
            JsonTree.NUMBER -> numV = (nv as? JNum)?.raw ?: "0"
            JsonTree.BOOLEAN -> boolV = nv == true
            JsonTree.OBJECT, JsonTree.ARRAY -> container = nv
            else -> { }
        }
    }

    val keyDup = keyEditable && key in others
    val keyEmpty = keyEditable && requireKey && key.isEmpty()
    val numBad = type == JsonTree.NUMBER && !JsonTree.isNumber(numV)
    val valid = !keyDup && !keyEmpty && !numBad

    AppDialog(
        title, onDismiss,
        buttons = {
            DlgBtn(te.cancel, false) { onDismiss() }
            DlgBtn(te.saveBtn, true, valid) { onSave(key, build()) }
        },
    ) {
        Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (keyEditable) AppTextField(value = key, onValueChange = { key = it }, label = te.keyLabel)
            else if (indexLabel != null) Text(indexLabel, color = p.muted, fontSize = 14.sp)
            if (keyDup) Text(te.keyExists, color = ErrColor, fontSize = 13.sp)
            if (keyEmpty) Text(te.keyEmpty, color = ErrColor, fontSize = 13.sp)
            AppDropdown(te.typeLabel, type, JsonTree.TYPES.map { it to te.typeName(it) }) { changeType(it) }
            when (type) {
                JsonTree.TEXT -> AppTextField(value = textV, onValueChange = { textV = it }, label = te.valueText, multiline = true)
                JsonTree.NUMBER -> {
                    AppTextField(value = numV, onValueChange = { numV = it }, label = te.valueNumber, mono = true)
                    if (numBad) Text(te.badNumber, color = ErrColor, fontSize = 13.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) { SecondaryButton("−") { JsonTree.step(numV, step, -1)?.let { numV = it } } }
                        Box(Modifier.weight(1.3f)) { AppTextField(value = step, onValueChange = { step = it }, label = te.stepLabel, mono = true) }
                        Box(Modifier.weight(1f)) { SecondaryButton("+") { JsonTree.step(numV, step, 1)?.let { numV = it } } }
                    }
                }
                JsonTree.BOOLEAN -> Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (boolV) "true" else "false", color = p.text, fontSize = 18.sp, modifier = Modifier.weight(1f))
                    Switch(
                        checked = boolV, onCheckedChange = { boolV = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = p.accent, checkedTrackColor = p.accent.copy(alpha = 0.5f)),
                    )
                }
                JsonTree.NULL -> Text("null", color = p.text, fontSize = 18.sp)
                else -> Hint(te.containerNote(JsonTree.size(container)))
            }
        }
    }
}
