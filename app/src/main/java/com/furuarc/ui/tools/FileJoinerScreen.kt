package com.furuarc.ui.tools

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.common.Checksums
import com.furuarc.core.common.FileOps
import com.furuarc.core.common.JoinCheck
import com.furuarc.engine.Engine
import com.furuarc.i18n.fileToolsStr
import com.furuarc.jobs.defaultOutFolder
import com.furuarc.storage.TreeWriter
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.DetailHint
import com.furuarc.ui.components.PickerCard
import com.furuarc.ui.components.PrimaryButton
import com.furuarc.ui.components.ScreenGap
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.rememberLazyListState
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette
import java.io.IOException
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.furuarc.core.common.formatFileSize

/** Folder contents: files and subfolders. [dir] = path relative to the parent folder ("" = the selected folder). */
internal fun listFolder(ctx: Context, tree: Uri, recursive: Boolean): List<RenEntry> {
    val out = ArrayList<RenEntry>()
    val proj = arrayOf(
        DocumentsContract.Document.COLUMN_DOCUMENT_ID,
        DocumentsContract.Document.COLUMN_DISPLAY_NAME,
        DocumentsContract.Document.COLUMN_MIME_TYPE,
        DocumentsContract.Document.COLUMN_SIZE,
    )
    fun walk(docId: String, rel: String) {
        val childUri = DocumentsContract.buildChildDocumentsUriUsingTree(tree, docId)
        val subs = ArrayList<Pair<String, String>>()
        ctx.contentResolver.query(childUri, proj, null, null, null)?.use { c ->
            while (c.moveToNext()) {
                val id = c.getString(0) ?: continue
                val name = c.getString(1) ?: continue
                val isDir = c.getString(2) == DocumentsContract.Document.MIME_TYPE_DIR
                val size = if (c.isNull(3)) 0L else c.getLong(3)
                out.add(RenEntry(DocumentsContract.buildDocumentUriUsingTree(tree, id), name, isDir, rel, size))
                if (isDir && recursive) subs.add(Pair(id, name))
            }
        }
        for ((id, name) in subs) walk(id, if (rel.isEmpty()) name else "$rel/$name")
    }
    walk(DocumentsContract.getTreeDocumentId(tree), "")
    return out
}

// ======================= File Merger =======================

/** One set of parts. [check.order] = indices into [uris]/[names]/[sizes]. [sum] = the .sha256 file if present. */
private class JoinSet(
    val base: String,
    val uris: List<Uri>,
    val names: List<String>,
    val sizes: List<Long>,
    val sum: Uri?,
    val sumName: String?,
    val check: JoinCheck,
)

/** Manual selection: all files are treated as one set; .sha256 files are separated out. */
private fun buildManualSet(infos: List<Triple<Uri, String, Long>>): JoinSet {
    val sumItem = infos.firstOrNull { FileOps.isChecksumName(it.second) }
    val parts = infos.filter { !FileOps.isChecksumName(it.second) }
    val names = parts.map { it.second }
    val sizes = parts.map { it.third }
    val ck = FileOps.checkJoin(names, sizes)
    return JoinSet(ck.base, parts.map { it.first }, names, sizes, sumItem?.first, sumItem?.second, ck)
}

/** Folder selection: all numbered parts are grouped by base name; sets with only 1 part are ignored. */
private fun buildFolderSets(entries: List<RenEntry>): List<JoinSet> {
    val files = entries.filter { !it.isDir }
    val sums = HashMap<String, RenEntry>()
    for (e in files) if (FileOps.isChecksumName(e.name)) sums[FileOps.checksumBase(e.name).lowercase()] = e
    val groups = LinkedHashMap<String, MutableList<RenEntry>>()
    for (e in files) {
        val pn = FileOps.parsePartName(e.name) ?: continue
        groups.getOrPut(pn.first.lowercase()) { ArrayList() }.add(e)
    }
    val out = ArrayList<JoinSet>()
    for ((_, list) in groups) {
        if (list.size < 2) continue
        val names = list.map { it.name }
        val sizes = list.map { it.size }
        val base = FileOps.parsePartName(list[0].name)?.first ?: continue
        val sumE = sums[base.lowercase()]
        out.add(JoinSet(base, list.map { it.uri }, names, sizes, sumE?.uri, sumE?.name, FileOps.checkJoin(names, sizes)))
    }
    return out.sortedWith(Comparator<JoinSet> { a, b -> FileOps.naturalCompare(a.base, b.base) })
}

/** ver: 0 no verification, 1 match, 2 part mismatch, 3 whole file mismatch, 4 checksum does not contain this part. */
private class JoinRes(val bytes: Long, val ver: Int, val badPart: String?)

private fun joinOne(ctx: Context, tw: TreeWriter, set: JoinSet, outName: String, onBytes: (Long) -> Unit): JoinRes {
    val sumUri = set.sum
    val cs: Checksums? = if (sumUri == null) null else try {
        ctx.contentResolver.openInputStream(sumUri)?.use { FileOps.parseChecksum(String(it.readBytes(), Charsets.UTF_8)) }
    } catch (e: Exception) { null }

    val wholeMd = MessageDigest.getInstance("SHA-256")
    var badPart: String? = null
    var done = 0L
    val buf = ByteArray(FileOps.BUF)
    val of = tw.open(outName) ?: throw IOException("output")
    of.stream.use { os ->
        for (idx in set.check.order) {
            val partMd = MessageDigest.getInstance("SHA-256")
            val ins = ctx.contentResolver.openInputStream(set.uris[idx]) ?: throw IOException(set.names[idx])
            ins.use { input ->
                while (true) {
                    val k = input.read(buf)
                    if (k < 0) break
                    os.write(buf, 0, k)
                    if (cs != null) {
                        wholeMd.update(buf, 0, k)
                        partMd.update(buf, 0, k)
                    }
                    done += k
                    onBytes(k.toLong())
                }
            }
            if (cs != null && badPart == null) {
                val exp = cs.parts[set.names[idx].lowercase()]
                if (exp != null && exp != FileOps.hex(partMd.digest())) badPart = set.names[idx]
            }
        }
    }
    var ver = 0
    if (cs != null) {
        val anyPart = set.check.order.any { cs.parts.containsKey(set.names[it].lowercase()) }
        val whole = cs.whole
        ver = when {
            badPart != null -> 2
            whole != null && whole != FileOps.hex(wholeMd.digest()) -> 3
            anyPart || whole != null -> 1
            else -> 4
        }
    }
    return JoinRes(done, ver, badPart)
}

/** File Merger: the reverse of File Splitter. Parts are chosen manually or detected from one folder; the .sha256 checksum is verified if present. */
@Composable
fun FileJoinerScreen(onBack: () -> Unit) {
    val p = LocalPalette.current
    val f = fileToolsStr(LocalLang.current)
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    var sets by remember { mutableStateOf<List<JoinSet>>(emptyList()) }
    var folderMode by remember { mutableStateOf(false) }
    var folderName by remember { mutableStateOf<String?>(null) }
    var outFileName by remember { mutableStateOf("") }
    var out by remember { mutableStateOf<Uri?>(null) }
    var outName by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }
    var note by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    LaunchedEffect(Unit) {
        if (out == null) defaultOutFolder()?.let { out = it.first; outName = it.second }
    }

    val pickParts = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { list ->
        if (list.isNotEmpty()) {
            val infos = list.map { u -> val ns = queryNameSize(ctx, u); Triple(u, ns.first, ns.second) }
            val set = buildManualSet(infos)
            sets = listOf(set)
            folderMode = false
            folderName = null
            outFileName = set.base
            note = null
        }
    }
    val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { u ->
        if (u != null) {
            try { ctx.contentResolver.takePersistableUriPermission(u, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION) } catch (e: Exception) { }
            val entries = try { listFolder(ctx, u, false) } catch (e: Exception) { emptyList() }
            sets = buildFolderSets(entries)
            folderMode = true
            folderName = DocumentsContract.getTreeDocumentId(u).substringAfterLast(':').ifEmpty { "/" }
            note = null
        }
    }
    val pickOut = rememberOutPicker { u, n -> out = u; outName = n }

    val valid = sets.filter { it.check.ok }
    val manual = if (!folderMode) sets.firstOrNull() else null

    fun problemOf(ck: JoinCheck): String? = when (ck.code) {
        JoinCheck.NOT_PART -> f.notPart(ck.arg)
        JoinCheck.BASE_DIFF -> f.baseDiff(ck.arg)
        JoinCheck.DUP -> f.dup(ck.arg)
        JoinCheck.MISSING -> f.missing(ck.arg)
        JoinCheck.ONE -> f.onlyOne
        else -> null
    }

    fun startJoin() {
        val o = out
        if (o == null) { note = f.noOut to false; return }
        val todo = valid
        if (todo.isEmpty()) return
        val single = !folderMode
        val custom = outFileName.trim()
        busy = true; note = null; progress = 0f
        scope.launch {
            val lines = ArrayList<String>()
            var allOk = true
            withContext(Dispatchers.IO) {
                val tw = TreeWriter(Engine.app, o)
                var grand = 0L
                for (s in todo) grand += s.check.total
                var doneAll = 0L
                for (set in todo) {
                    val name = if (single && custom.isNotEmpty()) custom else set.base
                    try {
                        val r = joinOne(ctx, tw, set, name) { k ->
                            doneAll += k
                            if (grand > 0L) progress = (doneAll.toFloat() / grand).coerceAtMost(1f)
                        }
                        val ver = when (r.ver) {
                            1 -> f.verOk
                            2 -> f.verBadPart(r.badPart ?: "?")
                            3 -> f.verBadWhole
                            4 -> f.verEmpty
                            else -> f.verNone
                        }
                        if (r.ver == 2 || r.ver == 3) {
                            allOk = false
                            lines.add(f.joinLineBad(name, ver))
                        } else {
                            lines.add(f.joinLineOk(name, formatFileSize(r.bytes), ver))
                        }
                    } catch (e: Throwable) {
                        allOk = false
                        lines.add(f.joinLineErr(name, e.message ?: "?"))
                    }
                }
            }
            busy = false
            note = lines.joinToString("\n") to allOk
        }
    }

    Column(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp)) {
ScreenHeader(f.joinTitle, onBack)
LazyColumn(state = rememberLazyListState(), modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(ScreenGap)) { 
        item {
            PickerCard(AppIcons.File, f.joinPicker, if (manual == null) null else f.joinPicked(manual.names.size), AppIcons.File) {
                if (!busy) pickParts.launch(arrayOf("*/*"))
            }
        }
        item { PickerCard(AppIcons.Folder, f.joinFolderPicker, folderName, AppIcons.Folder) { if (!busy) pickFolder.launch(null) } }
        item { DetailHint(f.joinHint + "\n" + f.joinFolderHint) }

        if (manual != null) {
            val pr = problemOf(manual.check)
            if (pr != null) item { Text(pr, color = ErrColor, fontSize = 13.sp, lineHeight = 19.sp) }
            if (manual.check.ok) {
                item {
                    val first = manual.names[manual.check.order[0]]
                    val last = manual.names[manual.check.order[manual.check.order.size - 1]]
                    Hint(f.joinInfo(manual.check.order.size, formatFileSize(manual.check.total), first, last))
                }
                if (manual.check.startWarn) item { Text(f.startWarn, color = WarnColor, fontSize = 13.sp, lineHeight = 19.sp) }
                if (manual.sumName != null) item { Text(f.sumFound(manual.sumName), color = OkColor, fontSize = 13.sp, lineHeight = 19.sp) }
            }
            item { AppTextField(value = outFileName, onValueChange = { outFileName = it }, label = f.joinOutName) }
        }
        if (folderMode) {
            if (sets.isEmpty()) {
                item { Hint(f.joinNoSets) }
            } else {
                for (set in sets) {
                    item {
                        AppCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(set.base, color = p.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text(f.joinSetInfo(set.names.size, formatFileSize(set.sizes.sum())), color = p.muted, fontSize = 13.sp)
                                val pr = problemOf(set.check)
                                if (pr != null) {
                                    Text(pr, color = ErrColor, fontSize = 13.sp, lineHeight = 18.sp)
                                } else {
                                    Text(f.joinSetOk, color = OkColor, fontSize = 13.sp)
                                    if (set.check.startWarn) Text(f.startWarn, color = WarnColor, fontSize = 12.sp, lineHeight = 17.sp)
                                    if (set.sumName != null) Text(f.sumFound(set.sumName), color = OkColor, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { PickerCard(AppIcons.Folder, f.outFolder, outName, AppIcons.Folder) { if (!busy) pickOut() } }
        item {
            val label = if (folderMode && valid.size > 1) f.joinRunAll(valid.size) else f.joinRun
            PrimaryButton(label, valid.isNotEmpty() && !busy) { startJoin() }
        }
        if (busy) item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(f.joinBusy, color = p.muted, fontSize = 13.sp)
                LinearProgressIndicator(progress, Modifier.fillMaxWidth(), color = p.accent)
            }
        }
        note?.let { n -> item { NoteCard(n, f.close) { note = null } } }
    }
}
}

// ======================= Bulk Rename =======================
