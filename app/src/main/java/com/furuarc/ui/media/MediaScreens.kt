package com.furuarc.ui.media

// ======================= Media Asset Converter menu =======================

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.furuarc.i18n.mediaStr
import com.furuarc.jobs.MediaItem
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.rpgm.MenuListScreen
import com.furuarc.ui.rpgm.MenuSpec
import com.furuarc.ui.theme.LocalLang

@Composable
fun MediaMenuScreen(onAudio: () -> Unit, onImage: () -> Unit, onVideo: () -> Unit, onText: () -> Unit, onSpecial: () -> Unit, onMixed: () -> Unit, onBack: () -> Unit) {
    val m = mediaStr(LocalLang.current)
    MenuListScreen(
        m.menuTitle,
        listOf(
            MenuSpec(AppIcons.MusicNote, m.audioTitle, m.audioSub, onAudio),
            MenuSpec(AppIcons.Image, m.imageTitle, m.imageSub, onImage),
            MenuSpec(AppIcons.Videocam, m.videoTitle, m.videoSub, onVideo),
            MenuSpec(AppIcons.Layers, m.mixTitle, m.mixSub, onMixed),
            MenuSpec(AppIcons.Gamepad, m.specialTitle, m.specialSub, onSpecial),
            MenuSpec(AppIcons.TextFields, m.textTitle, m.textSub, onText),
        ),
        onBack,
    )
}

// ======================= shared parts =======================

internal fun baseName(n: String): String = n.substringBeforeLast('.', n)

internal fun parseExts(text: String): Set<String> =
    text.split(',', ';', ' ').map { it.trim().trimStart('.').lowercase() }.filter { it.isNotEmpty() }.toSet()

/** Folder contents as a list of source files; [recursive] includes subfolders. The relative path in [MediaItem.rel] is prefixed with [rootName] (the source folder name) so exported results land in "output/rootName/...". */
internal fun listMediaFolder(ctx: Context, tree: Uri, recursive: Boolean, rootName: String): List<MediaItem> {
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
