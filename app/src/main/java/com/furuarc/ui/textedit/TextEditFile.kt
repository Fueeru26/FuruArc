package com.furuarc.ui.textedit

// ======================= collapsible sections (hide / unhide) =======================

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.furuarc.core.common.ConflictPolicy
import com.furuarc.core.text.TxtDoc
import com.furuarc.i18n.TextEditStr
import com.furuarc.jobs.MediaItem
import com.furuarc.storage.TreeWriter
import com.furuarc.ui.tools.queryNameSize
import java.io.IOException

/** Per-document note so that the backup and result name are not created repeatedly on the second and later saves. */
internal class SaveMemo {
    var backedUp = false
    var savedUri: Uri? = null
}

internal class SaveOutcome(val ok: Boolean, val msg: String)

/** Write [bytes] according to the Output & Results choices. Called on the IO thread. */
internal fun teSave(
    ctx: Context, te: TextEditStr, ep: EditorPrefs, item: MediaItem, tree: Uri?,
    bytes: ByteArray, outFileName: String, memo: SaveMemo, needOut: String,
): SaveOutcome {
    try {
        val relOut = if (tree != null) item.rel.substringAfter('/', "") else ""
        if (tree != null && ep.outMode == 1) {
            if (ep.backup && !memo.backedUp) {
                val bpath = "_backup/" + (if (relOut.isEmpty()) "" else "$relOut/") + item.name
                val bf = TreeWriter(ctx, tree).open(bpath, ConflictPolicy.RENAME) ?: throw IOException("-")
                bf.stream.use { os ->
                    (ctx.contentResolver.openInputStream(item.uri) ?: throw IOException(te.cantReadOriginal)).use { it.copyTo(os, 256 * 1024) }
                }
                memo.backedUp = true
            }
            (ctx.contentResolver.openOutputStream(item.uri, "wt") ?: throw IOException(te.cantWrite)).use { it.write(bytes) }
            return SaveOutcome(true, te.savedInPlace(item.name))
        }
        val saved = memo.savedUri
        if (saved != null) {
            (ctx.contentResolver.openOutputStream(saved, "wt") ?: throw IOException(te.cantWrite)).use { it.write(bytes) }
            return SaveOutcome(true, te.savedAgain(outFileName))
        }
        val out = ep.out ?: return SaveOutcome(false, needOut)
        val path = (if (relOut.isEmpty()) "" else "$relOut/") + outFileName
        val of = TreeWriter(ctx, out).open(path, ep.policy()) ?: return SaveOutcome(false, te.skippedExists(outFileName))
        of.stream.use { it.write(bytes) }
        memo.savedUri = of.uri
        return SaveOutcome(true, te.savedTo(path))
    } catch (e: Exception) {
        return SaveOutcome(false, te.saveFail(e.message ?: e.javaClass.simpleName))
    }
}

// ======================= source: File / Folder =======================

/** Prepare bytes for saving: check for characters that cannot be encoded, then encode. Pair (bytes, error message). */
internal fun encodeForSave(te: TextEditStr, text: String, loaded: TxtDoc.Loaded, fmt: DocFormat): Pair<ByteArray?, String?> {
    val (enc, bom) = TxtDoc.resolveSave(fmt.saveEnc, loaded)
    val crlf = when (fmt.eol) { "lf" -> false; "crlf" -> true; else -> loaded.crlf }
    val bad = TxtDoc.badChars(text, enc)
    if (bad > 0) return Pair(null, te.unencodable(bad, encLabel(te, if (enc == "utf8" && bom) "utf8bom" else enc)))
    return Pair(TxtDoc.encode(text, enc, bom, crlf), null)
}

// ======================= symbol bar and XML check =======================

/** File picker that requests read AND write permission (needed for Overwrite Original File). */
internal class OpenDocumentRw : ActivityResultContract<Array<String>, Uri?>() {
    override fun createIntent(context: Context, input: Array<String>): android.content.Intent =
        android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT)
            .addCategory(android.content.Intent.CATEGORY_OPENABLE)
            .setType("*/*")
            .putExtra(android.content.Intent.EXTRA_MIME_TYPES, input)
            .addFlags(
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                    android.content.Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION,
            )

    override fun parseResult(resultCode: Int, intent: android.content.Intent?): Uri? =
        if (resultCode == android.app.Activity.RESULT_OK) intent?.data else null
}

@Composable
internal fun rememberRwFilePicker(onPicked: (Uri) -> Unit): () -> Unit {
    val ctx = LocalContext.current
    val latest by rememberUpdatedState(onPicked)
    val launcher = rememberLauncherForActivityResult(OpenDocumentRw()) { u ->
        if (u != null) {
            val rw = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            try {
                ctx.contentResolver.takePersistableUriPermission(u, rw)
            } catch (e: Exception) {
                try { ctx.contentResolver.takePersistableUriPermission(u, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (e2: Exception) { }
            }
            latest(u)
        }
    }
    return { launcher.launch(arrayOf("*/*")) }
}

/** Initial content of a new file: JSON gets an empty object so it can be edited right away; other formats are empty. */
internal fun newFileContent(ext: String): String = if (ext == "json") "{}" else ""

internal class CreatedFile(val ok: Boolean, val msg: String, val uri: Uri?, val name: String)

/** Create a new file in the Output Folder (following "If the file already exists"). Called on the IO thread. */
internal fun createTextFile(ctx: Context, te: TextEditStr, ep: EditorPrefs, fileName: String, content: ByteArray, needOut: String): CreatedFile {
    try {
        val out = ep.out ?: return CreatedFile(false, needOut, null, fileName)
        val of = TreeWriter(ctx, out).open(fileName, ep.policy()) ?: return CreatedFile(false, te.skippedExists(fileName), null, fileName)
        of.stream.use { it.write(content) }
        val real = try { queryNameSize(ctx, of.uri).first } catch (e: Exception) { fileName }
        return CreatedFile(true, te.createdMsg(real), of.uri, real)
    } catch (e: Exception) {
        return CreatedFile(false, te.createFail(e.message ?: e.javaClass.simpleName), null, fileName)
    }
}

/**
 * Save the File Text Editor document. [created] = file created via Create File (always writes to the same file in the Output Folder).
 * Uploaded document: Overwrite Original File writes to the uploaded file (backup to _backup in the Output Folder), otherwise to the Output Folder.
 */
internal fun teSaveDoc(
    ctx: Context, te: TextEditStr, ep: EditorPrefs, item: MediaItem, created: Boolean,
    bytes: ByteArray, outFileName: String, memo: SaveMemo, needOut: String,
): SaveOutcome {
    try {
        if (!created && ep.outMode == 1) {
            if (ep.backup && !memo.backedUp) {
                val out = ep.out ?: return SaveOutcome(false, needOut)
                val bf = TreeWriter(ctx, out).open("_backup/" + item.name, ConflictPolicy.RENAME) ?: throw IOException("-")
                bf.stream.use { os ->
                    (ctx.contentResolver.openInputStream(item.uri) ?: throw IOException(te.cantReadOriginal)).use { it.copyTo(os, 256 * 1024) }
                }
                memo.backedUp = true
            }
            try {
                (ctx.contentResolver.openOutputStream(item.uri, "wt") ?: throw IOException(te.cantWrite)).use { it.write(bytes) }
            } catch (e: SecurityException) {
                return SaveOutcome(false, te.cantWriteOriginal)
            }
            return SaveOutcome(true, te.savedInPlace(item.name))
        }
        val saved = memo.savedUri
        if (saved != null) {
            (ctx.contentResolver.openOutputStream(saved, "wt") ?: throw IOException(te.cantWrite)).use { it.write(bytes) }
            return SaveOutcome(true, te.savedAgain(outFileName))
        }
        val out = ep.out ?: return SaveOutcome(false, needOut)
        val of = TreeWriter(ctx, out).open(outFileName, ep.policy()) ?: return SaveOutcome(false, te.skippedExists(outFileName))
        of.stream.use { it.write(bytes) }
        memo.savedUri = of.uri
        return SaveOutcome(true, te.savedTo(outFileName))
    } catch (e: Exception) {
        return SaveOutcome(false, te.saveFail(e.message ?: e.javaClass.simpleName))
    }
}

/** May press Save: Create File = the file already exists in the Output Folder; Overwrite Original File = no folder needed unless Backup is active. */
internal fun teCanSave(ep: EditorPrefs, created: Boolean, memo: SaveMemo): Boolean = when {
    created -> true
    ep.outMode == 1 -> !ep.backup || memo.backedUp || ep.out != null
    else -> ep.out != null || memo.savedUri != null
}
