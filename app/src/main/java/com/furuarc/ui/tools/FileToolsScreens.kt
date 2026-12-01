package com.furuarc.ui.tools

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.i18n.checkStr
import com.furuarc.i18n.fileToolsStr
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.SecondaryButton
import com.furuarc.ui.components.Text
import com.furuarc.ui.rpgm.MenuListScreen
import com.furuarc.ui.rpgm.MenuSpec
import com.furuarc.ui.theme.LocalLang
import kotlinx.coroutines.launch

internal val OkColor = Color(0xFF66BB6A)

internal val ErrColor = Color(0xFFE57373)

internal val WarnColor = Color(0xFFFFB74D)

internal fun fmtBytes(b: Long): String = when {
    b >= 1L shl 30 -> String.format("%.2f GB", b / 1073741824.0)
    b >= 1L shl 20 -> String.format("%.2f MB", b / 1048576.0)
    b >= 1L shl 10 -> String.format("%.1f KB", b / 1024.0)
    else -> "$b B"
}

/** File name and size from a document URI. */
internal fun queryNameSize(ctx: Context, uri: Uri): Pair<String, Long> {
    var name: String? = null
    var size = -1L
    try {
        ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                name = c.getString(0)
                if (!c.isNull(1)) size = c.getLong(1)
            }
        }
    } catch (e: Exception) { }
    if (size < 0L) {
        size = try { ctx.contentResolver.openFileDescriptor(uri, "r")?.use { it.statSize } ?: 0L } catch (e: Exception) { 0L }
    }
    return Pair(name ?: uri.lastPathSegment ?: "file", size)
}

/** Pick the output folder and remember its permission. */
@Composable
internal fun rememberOutPicker(onPicked: (Uri, String) -> Unit): () -> Unit {
    val ctx = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { u ->
        if (u != null) {
            try { ctx.contentResolver.takePersistableUriPermission(u, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION) } catch (e: Exception) { }
            onPicked(u, DocumentsContract.getTreeDocumentId(u).substringAfterLast(':').ifEmpty { "/" })
        }
    }
    return { launcher.launch(null) }
}

@Composable
internal fun NoteCard(note: Pair<String, Boolean>, closeText: String, onClose: () -> Unit) {
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(note.first, color = if (note.second) OkColor else ErrColor, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            SecondaryButton(closeText) { onClose() }
        }
    }
}

// ======================= File Tools menu =======================

@Composable
fun FileToolsMenuScreen(onCut: () -> Unit, onSplit: () -> Unit, onJoin: () -> Unit, onRename: () -> Unit, onBack: () -> Unit) {
    val lang = LocalLang.current
    val f = fileToolsStr(lang)
    val ck = checkStr(lang)
    MenuListScreen(
        f.menuTitle,
        listOf(
            MenuSpec(AppIcons.File, ck.cutTitle, ck.cutSub, onCut),
            MenuSpec(AppIcons.Unarchive, f.splitTitle, f.splitSub, onSplit),
            MenuSpec(AppIcons.Archive, f.joinTitle, f.joinSub, onJoin),
            MenuSpec(AppIcons.Edit, f.renTitle, f.renSub, onRename),
        ),
        onBack,
    )
}

// ======================= File Splitter =======================
