package com.furuarc.ui.textedit

// ======================= collapsible sections (hide / unhide) =======================

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.i18n.TextEditStr
import com.furuarc.jobs.MediaItem
import com.furuarc.ui.common.PendingFile
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.PageNav
import com.furuarc.ui.components.PickerCard
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.components.Text
import com.furuarc.ui.theme.LabelSection
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.tools.Hint
import com.furuarc.ui.tools.queryNameSize
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Stable
internal class SrcState(defaultExts: String) {
    /** 0 = File, 1 = Folder */
    var mode by mutableStateOf(0)
    var folderUri by mutableStateOf<Uri?>(null)
    var folderName by mutableStateOf<String?>(null)
    var folderRoot by mutableStateOf("")
    var rec by mutableStateOf(0)
    var extText by mutableStateOf(defaultExts)
    var all by mutableStateOf<List<MediaItem>>(emptyList())
    var scanning by mutableStateOf(false)
    var query by mutableStateOf("")
    var page by mutableStateOf(0)
}

internal class TeSource(val st: SrcState, val pickFile: () -> Unit, val pickFolder: () -> Unit)

private fun listTextFolder(ctx: Context, tree: Uri, recursive: Boolean, rootName: String): List<MediaItem> {
    val out = ArrayList<MediaItem>()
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
                if (isDir) {
                    if (recursive && name != "_backup") subs.add(Pair(id, name))
                } else {
                    out.add(MediaItem(DocumentsContract.buildDocumentUriUsingTree(tree, id), name, rel, size))
                }
            }
        }
        for ((id, name) in subs) walk(id, if (rel.isEmpty()) name else "$rel/$name")
    }
    walk(DocumentsContract.getTreeDocumentId(tree), rootName)
    return out
}

internal fun parseExtSet(text: String): Set<String> =
    text.split(',', ' ', ';', '\n').map { it.trim().lowercase().removePrefix(".").removePrefix("*.") }.filter { it.isNotEmpty() }.toSet()

/** Pick file/folder; [onOpenFile] is called when a file is chosen (File mode). The folder list is scanned automatically. */
@Composable
internal fun rememberTeSource(defaultExts: String, onOpenFile: (MediaItem) -> Unit): TeSource {
    val ctx = LocalContext.current
    val st = remember { SrcState(defaultExts) }
    val latest by rememberUpdatedState(onOpenFile)
    val fileL = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u ->
        if (u != null) {
            val (n, sz) = queryNameSize(ctx, u)
            latest(MediaItem(u, n, "", sz))
        }
    }
    LaunchedEffect(Unit) {
        PendingFile.take("textedit.plain", "textedit.struct")?.let { u ->
            val (n, sz) = queryNameSize(ctx, u)
            latest(MediaItem(u, n, "", sz))
        }
    }
    val folderL = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { u ->
        if (u != null) {
            try {
                ctx.contentResolver.takePersistableUriPermission(u, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            } catch (e: Exception) { }
            val id = DocumentsContract.getTreeDocumentId(u)
            st.folderUri = u
            st.folderName = id.substringAfterLast(':').ifEmpty { "/" }
            st.folderRoot = id.substringAfterLast(':').substringAfterLast('/').ifEmpty { "folder" }
            st.page = 0
        }
    }
    LaunchedEffect(st.folderUri, st.rec) {
        val u = st.folderUri
        if (u == null) {
            st.all = emptyList()
        } else {
            st.scanning = true
            st.all = withContext(Dispatchers.IO) {
                try { listTextFolder(ctx, u, st.rec == 1, st.folderRoot) } catch (e: Exception) { emptyList() }
            }
            st.scanning = false
        }
    }
    return remember { TeSource(st, { fileL.launch(arrayOf("*/*")) }, { folderL.launch(null) }) }
}

@Composable
private fun TeFileRow(name: String, sub: String, onClick: () -> Unit) {
    val p = LocalPalette.current
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(name, color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(sub, color = p.muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

private const val FILES_PER_PAGE = 50

/** Folder files that pass the extension filter and name search, ordered by path. */
internal fun teFiltered(st: SrcState): List<MediaItem> {
    val exts = parseExtSet(st.extText)
    val q = st.query.trim()
    return st.all.filter {
        val e = it.name.substringAfterLast('.', "").lowercase()
        (exts.isEmpty() || e in exts) && (q.isEmpty() || it.name.contains(q, ignoreCase = true))
    }.sortedBy { (it.rel + "/" + it.name).lowercase() }
}

/**
 * Source section for the File Text Editor screen: File/Folder choice, picker, extension filter, and the folder file list.
 * Tapping a file in the list calls [onOpen] together with its source folder.
 */
internal fun LazyListScope.teSourceItems(src: TeSource, te: TextEditStr, busy: Boolean, showModes: Boolean = true, onOpen: (MediaItem, Uri) -> Unit) {
    val st = src.st
    if (showModes) item { SegmentedChips(te.srcModes, st.mode, 14.sp) { if (!busy) st.mode = it } }
    item {
        if (st.mode == 0) {
            PickerCard(AppIcons.File, te.pickFile, null, AppIcons.FolderPlus) { if (!busy) src.pickFile() }
        } else {
            PickerCard(AppIcons.Folder, te.pickFolder, st.folderName, AppIcons.FolderPlus) { if (!busy) src.pickFolder() }
        }
    }
    if (st.mode == 1) {
        item { SegmentedChips(te.recOpts, st.rec, 14.sp) { if (!busy) st.rec = it } }
        item { AppTextField(value = st.extText, onValueChange = { st.extText = it; st.page = 0 }, label = te.extFilter) }
        item { Hint(te.extFilterHint) }
        if (st.folderUri != null) {
            val exts = parseExtSet(st.extText)
            val q = st.query.trim()
            val filtered = st.all.filter {
                val e = it.name.substringAfterLast('.', "").lowercase()
                (exts.isEmpty() || e in exts) && (q.isEmpty() || it.name.contains(q, ignoreCase = true))
            }.sortedBy { (it.rel + "/" + it.name).lowercase() }
            val pages = maxOf(1, (filtered.size + FILES_PER_PAGE - 1) / FILES_PER_PAGE)
            val page = st.page.coerceIn(0, pages - 1)
            val shown = filtered.drop(page * FILES_PER_PAGE).take(FILES_PER_PAGE)
            item { AppTextField(value = st.query, onValueChange = { st.query = it; st.page = 0 }, label = te.searchName) }
            item {
                Hint(if (st.scanning) te.scanning else if (filtered.isEmpty()) te.noFiles else te.filesFound(filtered.size))
            }
            item {
                LabelSection(null) {
                    if (filtered.size > FILES_PER_PAGE) PageNav(page, pages, onPage = { st.page = it })
            repeat(shown.size) { i ->
                val fi = shown[i]
                val rel = fi.rel.substringAfter('/', "")
                TeFileRow(fi.name, (if (rel.isEmpty()) "" else "$rel/ · ") + formatSize(fi.size)) {
                    val tree = st.folderUri
                    if (!busy && tree != null) onOpen(fi, tree)
                }
            }
                    if (filtered.size > FILES_PER_PAGE) PageNav(page, pages, onPage = { st.page = it })
                }
            }
        }
    }
}

internal fun formatSize(n: Long): String = when {
    n >= 1024L * 1024 -> String.format("%.1f MB", n / 1024.0 / 1024.0)
    n >= 1024 -> String.format("%.1f KB", n / 1024.0)
    else -> "$n B"
}

/** Read file contents with a size limit; throws [com.furuarc.core.text.TextTooBigException] if the limit is exceeded. */
internal fun readCapped(ctx: Context, uri: Uri, cap: Long): ByteArray {
    val ins = ctx.contentResolver.openInputStream(uri) ?: throw IOException("-")
    ins.use {
        val bos = java.io.ByteArrayOutputStream()
        val buf = ByteArray(64 * 1024)
        var total = 0L
        while (true) {
            val n = it.read(buf)
            if (n < 0) break
            total += n
            if (total > cap) throw com.furuarc.core.text.TextTooBigException(total)
            bos.write(buf, 0, n)
        }
        return bos.toByteArray()
    }
}

// ======================= text editor field (EditText) =======================
