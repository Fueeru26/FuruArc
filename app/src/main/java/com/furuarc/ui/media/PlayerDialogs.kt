package com.furuarc.ui.media

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.media.AudioEngine
import com.furuarc.core.media.MItem
import com.furuarc.core.media.MList
import com.furuarc.core.media.MMeta
import com.furuarc.core.media.MediaLib
import com.furuarc.core.media.MediaMeta
import com.furuarc.core.media.MediaScan
import com.furuarc.i18n.playerStr
import com.furuarc.ui.components.AppDialog
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.PageNav
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.fmtClock
import com.furuarc.ui.components.rememberScrollState
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.RowPanel
import com.furuarc.ui.theme.clickableScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun OptionsDialog(title: String, onDismiss: () -> Unit, options: List<Pair<String, () -> Unit>>) {
    val pl = playerStr(LocalLang.current)
    val p = LocalPalette.current
    AppDialog(title, onDismiss, buttons = { TextButton(onClick = onDismiss) { Text(pl.close, color = p.accent) } }) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            for ((t, a) in options) {
                Text(
                    t, color = p.text, fontSize = 16.sp,
                    modifier = Modifier.fillMaxWidth().clickableScale(pressed = 0.98f) { a() }.padding(vertical = 13.dp),
                )
            }
        }
    }
}

@Composable
internal fun NameDialog(title: String, label: String, initial: String, okText: String, onDismiss: () -> Unit, onOk: (String) -> Unit) {
    val pl = playerStr(LocalLang.current)
    val p = LocalPalette.current
    var t by remember { mutableStateOf(initial) }
    AppDialog(
        title, onDismiss,
        buttons = {
            TextButton(onClick = onDismiss) { Text(pl.cancel, color = p.muted) }
            TextButton(onClick = { onOk(t.trim()) }, enabled = t.isNotBlank()) { Text(okText, color = if (t.isNotBlank()) p.accent else p.muted) }
        },
    ) { AppTextField(t, { t = it }, label) }
}

@Composable
private fun InfoDialog(kind: Int, item: MItem, onDismiss: () -> Unit) {
    val pl = playerStr(LocalLang.current)
    val p = LocalPalette.current
    val ctx = LocalContext.current
    val meta by produceState<MMeta?>(MediaMeta.cached(item.key), item.key) {
        if (kind != 1 && value == null) value = withContext(Dispatchers.IO) { MediaMeta.load(ctx, item, kind == 3) }
    }
    val dim by produceState("", item.key) {
        if (kind == 1) value = withContext(Dispatchers.IO) { imageDimensions(ctx, item) }
    }
    val rows = ArrayList<Pair<String, String>>()
    rows.add(pl.infoName to item.name)
    meta?.let { m ->
        m.title?.let { rows.add(pl.infoTitle to it) }
        m.artist?.let { rows.add(pl.infoArtist to it) }
        m.album?.let { rows.add(pl.infoAlbum to it) }
        if (m.durationMs > 0) rows.add(pl.infoDuration to fmtClock(m.durationMs))
    }
    if (dim.isNotEmpty()) rows.add(pl.infoDim to dim)
    if (item.size > 0) rows.add(pl.infoSize to sizeText(item.size))
    val ext = MediaScan.ext(item.name)
    if (ext.isNotEmpty()) rows.add(pl.infoFormat to ext.uppercase())
    val loc = item.uri?.let { Uri.decode(it.toString()) } ?: item.path
    if (loc != null) rows.add(pl.infoLocation to loc)
    AppDialog(if (kind == 2) pl.infoSong else pl.infoFile, onDismiss, buttons = { TextButton(onClick = onDismiss) { Text(pl.close, color = p.accent) } }) {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((k, v) in rows) {
                Column {
                    Text(k, color = p.muted, fontSize = 12.sp)
                    Text(v, color = p.text, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun AddToListDialog(kind: Int, item: MItem, onDismiss: () -> Unit) {
    val pl = playerStr(LocalLang.current)
    val p = LocalPalette.current
    val ctx = LocalContext.current
    var newDlg by remember { mutableStateOf(false) }
    val lists = MediaLib.listsOf(kind)
    fun addTo(l: MList) {
        val n = MediaLib.addItems(kind, l.id, listOf(item))
        toastMsg(ctx, if (n > 0) pl.addedTo(n, listTitle(pl, l)) else pl.alreadyIn(listTitle(pl, l)))
        onDismiss()
    }
    if (newDlg) {
        NameDialog(
            if (kind == 1) pl.addCollection else pl.addPlaylist, if (kind == 1) pl.collectionName else pl.playlistName, "", pl.add,
            { newDlg = false }, { name ->
                val id = MediaLib.createList(kind, name)
                MediaLib.listsOf(kind).firstOrNull { it.id == id }?.let { addTo(it) }
            },
        )
        return
    }
    AppDialog(pl.chooseList, onDismiss, buttons = { TextButton(onClick = onDismiss) { Text(pl.close, color = p.accent) } }) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            for (l in lists) {
                Row(Modifier.fillMaxWidth().clickableScale(pressed = 0.98f) { addTo(l) }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (l.id == MediaLib.FAV) AppIcons.Heart else if (kind == 1) AppIcons.Collections else AppIcons.PlaylistMusic, null, tint = p.accent, modifier = Modifier.size(22.dp))
                    Text(listTitle(pl, l), color = p.text, fontSize = 16.sp, modifier = Modifier.weight(1f).padding(start = 12.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(l.items.size.toString(), color = p.muted, fontSize = 13.sp)
                }
            }
            Text(pl.newList, color = p.accent, fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.fillMaxWidth().clickableScale(pressed = 0.98f) { newDlg = true }.padding(vertical = 13.dp))
        }
    }
}

/**
 * The "⋯" window of an item: info, favorites, lists, share, File Inspection and (inside a queue / gallery) remove / play next.
 * [index] is the position in the list of [kind] when the item comes from it, otherwise -1.
 */
@Composable
internal fun ItemMenu(kind: Int, item: MItem, index: Int, startSub: Int = 0, onDismiss: () -> Unit) {
    val pl = playerStr(LocalLang.current)
    val ctx = LocalContext.current
    var sub by remember { mutableStateOf(startSub) }
    when (sub) {
        1 -> { InfoDialog(kind, item, onDismiss); return }
        2 -> { AddToListDialog(kind, item, onDismiss); return }
    }
    val opts = ArrayList<Pair<String, () -> Unit>>()
    opts.add((if (kind == 2) pl.infoSong else pl.infoFile) to { sub = 1 })
    val items = PlayerHub.items(kind)
    if (index in items.indices) {
        if (kind != 1) opts.add(pl.playNext to {
            val cur = when (kind) {
                2 -> if (AudioEngine.queue === items) AudioEngine.index else -1
                else -> PlayerHub.videoIndex
            }
            val m = items.toMutableList()
            val moved = m.removeAt(index)
            var at = if (cur < 0) 0 else cur + 1
            if (index < cur) at -= 1
            m.add(at.coerceIn(0, m.size), moved)
            PlayerHub.update(kind, m)
            onDismiss()
        })
        opts.add((if (kind == 1) pl.removeFromGallery else pl.removeFromQueue) to {
            val m = items.toMutableList()
            m.removeAt(index)
            PlayerHub.update(kind, m)
            onDismiss()
        })
    }
    val fav = MediaLib.isFav(kind, item)
    opts.add((if (fav) pl.removeFav else pl.addFav) to {
        if (item.uri == null) toastMsg(ctx, pl.tempCannotSave) else {
            val now = MediaLib.toggleFav(kind, item)
            toastMsg(ctx, if (now) pl.addedTo(1, pl.favorites) else pl.removeFav)
        }
        onDismiss()
    })
    opts.add((if (kind == 1) pl.addToCollection else pl.addToPlaylist) to {
        if (item.uri == null) { toastMsg(ctx, pl.tempCannotSave); onDismiss() } else sub = 2
    })
    if (item.uri != null) {
        opts.add(pl.share to {
            try {
                val mime = when (kind) { 1 -> "image/*"; 2 -> "audio/*"; else -> "video/*" }
                val i = Intent(Intent.ACTION_SEND).setType(mime).putExtra(Intent.EXTRA_STREAM, item.uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                ctx.startActivity(Intent.createChooser(i, pl.share).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (e: Exception) { }
            onDismiss()
        })
        opts.add(pl.openInspect to { onDismiss(); PlayerHub.openInspect?.invoke(item.uri); Unit })
    }
    OptionsDialog(item.name, onDismiss, opts)
}

// ------------------------------------------------------------------ screen

/** Window to pick a playlist / collection (Favorites is not offered) for the selected items. */
@Composable
internal fun PickListDialog(kind: Int, onDismiss: () -> Unit, onPick: (MList) -> Unit) {
    val pl = playerStr(LocalLang.current)
    val p = LocalPalette.current
    var newDlg by remember { mutableStateOf(false) }
    if (newDlg) {
        NameDialog(
            if (kind == 1) pl.addCollection else pl.addPlaylist, if (kind == 1) pl.collectionName else pl.playlistName, "", pl.add,
            { newDlg = false },
        ) { name ->
            val id = MediaLib.createList(kind, name)
            MediaLib.listsOf(kind).firstOrNull { it.id == id }?.let { onPick(it) }
        }
        return
    }
    val lists = MediaLib.listsOf(kind).filter { it.id != MediaLib.FAV }
    AppDialog(pl.chooseList, onDismiss, buttons = { TextButton(onClick = onDismiss) { Text(pl.close, color = p.accent) } }) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            for (l in lists) {
                Row(Modifier.fillMaxWidth().clickableScale(pressed = 0.98f) { onPick(l) }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (kind == 1) AppIcons.Collections else AppIcons.PlaylistMusic, null, tint = p.accent, modifier = Modifier.size(22.dp))
                    Text(l.name, color = p.text, fontSize = 16.sp, modifier = Modifier.weight(1f).padding(start = 12.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(l.items.size.toString(), color = p.muted, fontSize = 13.sp)
                }
            }
            Text(pl.newList, color = p.accent, fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.fillMaxWidth().clickableScale(pressed = 0.98f) { newDlg = true }.padding(vertical = 13.dp))
        }
    }
}

/**
 * Preview of the content of a folder / favorites / playlist / collection: title, search and page buttons stay at the top,
 * only the list scrolls, and the Close button stays at the bottom. 20 items per page.
 */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
internal fun ContentViewDialog(kind: Int, title: String, items: List<MItem>, onClose: () -> Unit) {
    val pl = playerStr(LocalLang.current)
    val p = LocalPalette.current
    var q by remember { mutableStateOf("") }
    var page by remember { mutableStateOf(0) }
    val shown = if (q.isBlank()) items else items.filter { it.name.contains(q.trim(), true) || MediaMeta.cached(it.key)?.title?.contains(q.trim(), true) == true }
    val per = 20
    val pages = ((shown.size + per - 1) / per).coerceAtLeast(1)
    val pg = page.coerceIn(0, pages - 1)
    val maxH = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp * 0.9f
    androidx.compose.ui.window.Dialog(onDismissRequest = onClose, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        RowPanel(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 24.dp).heightIn(max = maxH)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = p.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(pl.pageInfo(shown.size), color = p.muted, fontSize = 12.sp)
                AppTextField(q, { q = it; page = 0 }, pl.searchHint)
                if (pages > 1) PageNav(pg, pages, { page = it })
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (shown.isEmpty()) Text(if (items.isEmpty()) pl.emptyContent else pl.nothingFound, color = p.muted, fontSize = 14.sp, modifier = Modifier.padding(vertical = 12.dp))
                    shown.subList(pg * per, minOf(shown.size, pg * per + per)).forEach { ViewRow(kind, it) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onClose) { Text(pl.close, color = p.accent) }
                }
            }
        }
    }
}
