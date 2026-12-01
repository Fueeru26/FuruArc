package com.furuarc.ui.media

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.consumeAllChanges
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.furuarc.core.media.AudioEngine
import com.furuarc.core.media.MItem
import com.furuarc.core.media.MMeta
import com.furuarc.core.media.MediaLib
import com.furuarc.core.media.MediaMeta
import com.furuarc.core.media.MediaPrefs
import com.furuarc.core.media.MediaScan
import com.furuarc.i18n.playerStr
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.AppDialog
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.CardRadius
import com.furuarc.ui.components.ConfirmDialog
import com.furuarc.ui.components.EmptyState
import com.furuarc.ui.components.IconRadius
import com.furuarc.ui.components.PageNav
import com.furuarc.ui.components.PrimaryButton
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.SecondaryButton
import com.furuarc.ui.components.SortMenuButton
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.fmtClock
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.cardClickable
import com.furuarc.ui.theme.clickableScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PlayerListScreen(kind: Int, onBack: () -> Unit) {
    val pl = playerStr(LocalLang.current)
    val ctx = LocalContext.current
    remember { PlayerHub.init(ctx); true }
    val isImg = kind == 1
    val queueTab = if (isImg) 0 else 1
    val folderTab = if (isImg) 1 else 2
    val listTab = if (isImg) 2 else 3
    var tab by remember { mutableStateOf((PlayerHub.tab[kind] ?: 0).coerceIn(0, listTab)) }
    var viewer by remember { mutableStateOf(-1) }
    fun goTab(t: Int) { tab = t; PlayerHub.tab[kind] = t }
    val title = when (kind) { 1 -> pl.imageTitle; 2 -> pl.audioTitle; else -> pl.videoTitle }

    DisposableEffect(kind) {
        onDispose {
            if (kind == 2 && !MediaPrefs.background) AudioEngine.stop()
            if (kind == 3) PlayerHub.videoRestore = PlayerHub.video.getOrNull(PlayerHub.videoIndex)?.key
            PlayerHub.endTemp(kind)
            if (kind == 3) {
                PlayerHub.videoFull = false
                val a = ctx.findActivity()
                try { a?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED } catch (e: Exception) { }
                try { a?.window?.let { w -> val lp = w.attributes; lp.screenBrightness = -1f; w.attributes = lp } } catch (e: Exception) { }
            }
        }
    }
    LaunchedEffect(kind) {
        if (kind == 3 && MediaPrefs.videoOrient != 0) {
            try {
                ctx.findActivity()?.requestedOrientation =
                    if (MediaPrefs.videoOrient == 1) android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE else android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
            } catch (e: Exception) { }
        }
    }
    val auto = PlayerHub.autoOpen
    LaunchedEffect(auto) {
        val a = auto ?: return@LaunchedEffect
        if (a.first != kind) return@LaunchedEffect
        PlayerHub.autoOpen = null
        goTab(0)
        when (kind) {
            2 -> AudioEngine.setQueue(PlayerHub.audio, a.second)
            3 -> { PlayerHub.videoWant = MediaPrefs.videoAutoPlay; PlayerHub.videoRestore = null; PlayerHub.videoIndex = a.second }
            else -> viewer = a.second
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            ScreenHeader(title, onBack)
            if (isImg) {
                TabBar(listOf(AppIcons.Image, AppIcons.Folder, AppIcons.Collections), listOf(pl.tabGallery, pl.tabFolder, pl.tabCollection), tab) { goTab(it) }
            } else {
                TabBar(
                    listOf(Icons.Default.PlayArrow, AppIcons.QueueMusic, AppIcons.Folder, AppIcons.PlaylistMusic),
                    listOf(pl.tabPlayer, pl.tabQueue, pl.tabFolder, pl.tabPlaylist), tab,
                ) { goTab(it) }
            }
            Spacer(Modifier.height(10.dp))
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when {
                    isImg && tab == 0 -> GalleryTab { viewer = it }
                    !isImg && tab == 0 -> if (kind == 2) AudioPane() else VideoPane()
                    !isImg && tab == 1 -> QueueTab(kind) { goTab(0) }
                    tab == folderTab -> FolderTab(kind) { goTab(queueTab) }
                    else -> ListsTab(kind) { goTab(queueTab) }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        if (viewer >= 0 && isImg) ImageViewer(PlayerHub.image, viewer) { viewer = -1 }
        if (kind == 3 && PlayerHub.videoFull && PlayerHub.videoIndex in PlayerHub.video.indices) VideoPane(fullscreen = true)
    }
}

// ------------------------------------------------------------------ selection mode (queue and gallery)

@Composable
private fun QueueTab(kind: Int, onPlayVideo: () -> Unit) {
    val pl = playerStr(LocalLang.current)
    val p = LocalPalette.current
    val ctx = LocalContext.current
    val items = PlayerHub.items(kind)
    val size = MediaPrefs.pageQueue
    var sortSel by remember { mutableStateOf(-1) }
    val sortScope = androidx.compose.runtime.rememberCoroutineScope()
    var filt by remember { mutableStateOf(false) }
    var q by remember { mutableStateOf("") }
    // indexes (into the whole queue) of the rows that match the search
    val vis = if (q.isBlank()) items.indices.toList() else items.indices.filter {
        val m = MediaMeta.cached(items[it].key)
        val t = q.trim()
        items[it].name.contains(t, true) || m?.title?.contains(t, true) == true || m?.artist?.contains(t, true) == true || m?.album?.contains(t, true) == true
    }
    val pages = ((vis.size + size - 1) / size).coerceAtLeast(1)
    val curIdx = if (kind == 2 && AudioEngine.queue === items) AudioEngine.index else if (kind == 3) PlayerHub.videoIndex else -1
    var page by remember { mutableStateOf(if (curIdx >= 0) curIdx / size else 0) }
    val pg = page.coerceIn(0, pages - 1)
    val from = pg * size
    val to = minOf(vis.size, from + size)
    var menu by remember { mutableStateOf(-1) }
    var selMode by remember { mutableStateOf(false) }
    var sel by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var pickList by remember { mutableStateOf(false) }
    var confirmDel by remember { mutableStateOf(false) }
    BackHandler(enabled = selMode) { selMode = false; sel = emptySet() }

    fun move(a: Int, b: Int) {
        if (a !in items.indices || b !in items.indices || a == b) return
        val m = items.toMutableList()
        val x = m.removeAt(a)
        m.add(b, x)
        PlayerHub.update(kind, m)
    }
    fun chosen(): List<MItem> = sel.sorted().mapNotNull { items.getOrNull(it) }
    fun endSel() { selMode = false; sel = emptySet() }
    val canMove = q.isBlank()

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            val lb = PlayerHub.label[kind] ?: ""
            Text(
                if (items.isNotEmpty()) (if (lb.isNotEmpty()) "$lb · " else "") + pl.pageInfo(items.size) else "",
                color = p.muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
            )
            if (items.isNotEmpty()) {
                SortMenuButton(PlayerSort.labels(pl, kind), sortSel, compact = true) { i ->
                    sortSel = i
                    val code = PlayerSort.codes(kind)[i]
                    sortScope.launch {
                        val r = withContext(Dispatchers.IO) { PlayerSort.sort(ctx, items, code) }
                        PlayerHub.update(kind, r)
                        page = 0
                    }
                }
                RoundIcon(Icons.Default.Search, pl.search, if (filt) p.accent else p.text, 40, 24) { filt = !filt; if (!filt) q = "" }
                RoundIcon(AppIcons.Checklist, pl.selMode, if (selMode) p.accent else p.text, 40, 24) { if (selMode) endSel() else selMode = true }
            }
        }
        if (filt) {
            Spacer(Modifier.height(4.dp))
            AppTextField(q, { q = it; page = 0 }, pl.searchHint)
            Spacer(Modifier.height(10.dp))
        }
        if (selMode) {
            Spacer(Modifier.height(4.dp))
            SelectionBar(
                kind, sel.size, { sel = vis.toSet() }, { endSel() },
                {
                    val c = chosen()
                    val n = MediaLib.addItems(kind, MediaLib.FAV, c)
                    toastMsg(ctx, if (n > 0) pl.addedTo(n, pl.favorites) else pl.alreadyIn(pl.favorites))
                    endSel()
                },
                { pickList = true },
                { if (sel.isNotEmpty()) confirmDel = true },
            )
            Spacer(Modifier.height(6.dp))
        }
        if (items.isEmpty()) {
            EmptyState(if (kind == 2) AppIcons.MusicNote else AppIcons.Videocam, pl.emptyQueue, Modifier.fillMaxWidth().padding(top = 24.dp))
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(vis.subList(from, to), key = { l, gi -> (from + l).toString() + items[gi].key }) { l, gi ->
                    val it = items[gi]
                    val active = if (kind == 2) AudioEngine.current?.key == it.key && AudioEngine.queue === items else PlayerHub.videoIndex == gi
                    // rows of this page that can take the dragged row's place
                    val pageFirst = vis.getOrElse(from) { 0 }
                    val pageLast = vis.getOrElse(to - 1) { 0 }
                    QueueRow(
                        kind, it, active, selMode, gi in sel,
                        onClick = {
                            if (selMode) {
                                sel = if (gi in sel) sel - gi else sel + gi
                            } else if (kind == 2) {
                                if (AudioEngine.queue === items) AudioEngine.playIndex(gi) else AudioEngine.setQueue(items, gi)
                            } else {
                                PlayerHub.videoWant = MediaPrefs.videoAutoPlay
                                PlayerHub.videoRestore = null
                                PlayerHub.videoIndex = gi
                                onPlayVideo()
                            }
                        },
                        onUp = if (canMove && gi > 0) ({ move(gi, gi - 1) }) else null,
                        onDown = if (canMove && gi < items.size - 1) ({ move(gi, gi + 1) }) else null,
                        onMenu = { menu = gi },
                        canMove = canMove,
                        onDragTo = { rows -> move(gi, (gi + rows).coerceIn(pageFirst, pageLast)) },
                    )
                }
            }
            if (pages > 1) {
                Spacer(Modifier.height(8.dp))
                PageNav(pg, pages, { page = it })
            }
            if (kind == 2 && AudioEngine.current != null) {
                Spacer(Modifier.height(8.dp))
                MiniBar()
            }
        }
    }
    items.getOrNull(menu)?.let { ItemMenu(kind, it, menu) { menu = -1 } }
    if (pickList) PickListDialog(kind, { pickList = false }) { l -> addChosen(ctx, pl, kind, chosen(), l); pickList = false; endSel() }
    if (confirmDel) {
        ConfirmDialog(
            pl.deleteConfirmTitle, pl.deleteConfirmAsk(sel.size, kind == 1), pl.deleteBtn, pl.cancel,
            { PlayerHub.update(kind, items.filterIndexed { i, _ -> i !in sel }); confirmDel = false; endSel() },
            { confirmDel = false },
        )
    }
}

@Composable
private fun QueueRow(kind: Int, item: MItem, active: Boolean, selMode: Boolean, selected: Boolean, onClick: () -> Unit, onUp: (() -> Unit)?, onDown: (() -> Unit)?, onMenu: () -> Unit, canMove: Boolean, onDragTo: (Int) -> Unit) {
    val p = LocalPalette.current
    val ctx = LocalContext.current
    val meta by produceState<MMeta?>(MediaMeta.cached(item.key), item.key) {
        if (value == null) value = withContext(Dispatchers.IO) { MediaMeta.load(ctx, item, kind == 3) }
    }
    val title = (if (MediaPrefs.tagTitle) meta?.title else null) ?: item.name
    val sub2 = meta?.album ?: if (item.size > 0) sizeText(item.size) else ""
    val dur = meta?.durationMs ?: 0
    var dragY by remember { mutableStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    var rowH by remember { mutableStateOf(1f) }
    val gap = with(androidx.compose.ui.platform.LocalDensity.current) { 8.dp.toPx() }
    AppCard(Modifier.fillMaxWidth().onSizeChanged { rowH = it.height.toFloat() + gap }.zIndex(if (dragging) 1f else 0f).graphicsLayer { translationY = dragY; alpha = if (dragging) 0.9f else 1f }) {
        Row(
            Modifier.fillMaxWidth().background(if (selected) p.accent.copy(alpha = 0.18f) else if (active) p.accent.copy(alpha = 0.12f) else Color.Transparent).cardClickable(onClick).padding(vertical = 8.dp, horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selMode) {
                Box(Modifier.width(30.dp), contentAlignment = Alignment.Center) {
                    Checkbox(checked = selected, onCheckedChange = { onClick() }, colors = CheckboxDefaults.colors(checkedColor = p.accent))
                }
            } else if (MediaPrefs.listOrder == 0) {
                Box(
                    Modifier.size(30.dp, 54.dp).then(
                        if (canMove) Modifier.pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { dragging = true },
                                onDragEnd = { val r = Math.round(dragY / rowH); dragging = false; dragY = 0f; if (r != 0) onDragTo(r) },
                                onDragCancel = { dragging = false; dragY = 0f },
                            ) { change, d -> change.consumeAllChanges(); dragY += d.y }
                        } else Modifier,
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(AppIcons.DragHandle, null, tint = if (canMove) (if (dragging) p.accent else p.text) else p.muted.copy(alpha = 0.25f), modifier = Modifier.size(24.dp))
                }
            } else {
                Column(Modifier.width(30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(30.dp, 26.dp).then(if (onUp != null) Modifier.clickableScale(pressed = 0.8f, onClick = onUp) else Modifier), contentAlignment = Alignment.Center) {
                        Icon(AppIcons.ArrowUp, null, tint = if (onUp != null) p.text else p.muted.copy(alpha = 0.25f), modifier = Modifier.size(24.dp))
                    }
                    Box(Modifier.size(30.dp, 26.dp).then(if (onDown != null) Modifier.clickableScale(pressed = 0.8f, onClick = onDown) else Modifier), contentAlignment = Alignment.Center) {
                        Icon(AppIcons.ArrowDown, null, tint = if (onDown != null) p.text else p.muted.copy(alpha = 0.25f), modifier = Modifier.size(24.dp))
                    }
                }
            }
            Box(Modifier.padding(start = 4.dp).size(54.dp).clip(RoundedCornerShape(IconRadius)).background(p.brush), contentAlignment = Alignment.Center) {
                val art = meta?.art
                if (MediaPrefs.showCover && art != null) Image(art, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Icon(if (kind == 2) AppIcons.MusicNote else AppIcons.Videocam, null, tint = p.onGrad, modifier = Modifier.size(26.dp))
            }
            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text(title, color = if (active) p.accent else p.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                meta?.artist?.let { Text(it, color = if (active) p.accent else p.text, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(sub2, color = p.muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    if (dur > 0) Text(fmtClock(dur), color = p.muted, fontSize = 12.sp, modifier = Modifier.padding(start = 6.dp))
                }
            }
            if (!selMode) RoundIcon(AppIcons.MoreHoriz, "", p.text, 40, 22, p.trailingBg, onMenu)
        }
    }
}

@Composable
internal fun FolderTab(kind: Int, onLoaded: () -> Unit) {
    val pl = playerStr(LocalLang.current)
    val p = LocalPalette.current
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val folders = MediaLib.folders[kind] ?: emptyList()
    var scanning by remember { mutableStateOf(false) }
    var scanCount by remember { mutableStateOf(0) }
    var job by remember { mutableStateOf<Job?>(null) }
    var menu by remember { mutableStateOf<String?>(null) }
    val mime = when (kind) { 1 -> "image/*"; 2 -> "audio/*"; else -> "video/*" }

    var pending by remember { mutableStateOf<PendApply?>(null) }
    var viewing by remember { mutableStateOf<Pair<String, List<MItem>>?>(null) }

    /** mode: 0 = ask (Muat / Tambahkan window), 1 = load (overwrite warning only), 2 = add, 3 = just look at the content. */
    fun load(uri: String, name: String, mode: Int = 0) {
        job?.cancel()
        job = scope.launch {
            scanning = true
            scanCount = 0
            try {
                val r = withContext(Dispatchers.IO) { MediaScan.scanTree(ctx, Uri.parse(uri), kind, MediaPrefs.subfolders) { scanCount = it } }
                if (r.isEmpty()) toastMsg(ctx, pl.nothingFound) else {
                    when (mode) {
                        2 -> { PlayerHub.apply(kind, r, name, true); onLoaded() }
                        3 -> viewing = name to r
                        else -> pending = PendApply(r, name, mode == 1)
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
            } finally {
                scanning = false
            }
        }
    }

    val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            try { ctx.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (e: Exception) { }
            val name = uri.lastPathSegment?.substringAfterLast(':')?.substringAfterLast('/')?.ifEmpty { null } ?: pl.tabFolder
            MediaLib.addFolder(kind, uri, name)
        }
    }
    val pickFiles = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            for (u in uris) try { ctx.contentResolver.takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (e: Exception) { }
            scope.launch {
                val list = withContext(Dispatchers.IO) { uris.map { itemOfUri(ctx, it) } }
                PlayerHub.set(kind, PlayerHub.items(kind) + list, PlayerHub.label[kind] ?: "")
                onLoaded()
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f)) { PrimaryButton(pl.addFolder, !scanning) { pickFolder.launch(null) } }
            Box(Modifier.weight(1f)) { SecondaryButton(pl.addFiles, !scanning) { pickFiles.launch(arrayOf(mime, "application/octet-stream")) } }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth().clickableScale(pressed = 0.98f, ripple = false) { MediaPrefs.subfolders = !MediaPrefs.subfolders; MediaPrefs.save() }, verticalAlignment = Alignment.CenterVertically) {
            Text(pl.subfolders, color = p.text, fontSize = 15.sp, modifier = Modifier.weight(1f))
            Switch(
                checked = MediaPrefs.subfolders, onCheckedChange = { MediaPrefs.subfolders = it; MediaPrefs.save() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = p.accent, checkedTrackColor = p.accent.copy(alpha = 0.45f),
                    uncheckedThumbColor = p.muted, uncheckedTrackColor = p.muted.copy(alpha = 0.3f),
                ),
            )
        }
        if (scanning) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                CircularProgressIndicator(Modifier.size(18.dp), color = p.accent, strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text(pl.scanning + " " + pl.found(scanCount), color = p.muted, fontSize = 13.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = { job?.cancel(); scanning = false }) { Text("✕", color = p.accent) }
            }
        }
        Spacer(Modifier.height(6.dp))
        if (folders.isEmpty()) {
            EmptyState(AppIcons.Folder, pl.emptyFolders, Modifier.fillMaxWidth().padding(top = 24.dp))
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(folders, key = { _, f -> f.uri }) { _, f ->
                    AppCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().cardClickable { if (!scanning) load(f.uri, f.name) }.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(44.dp).clip(RoundedCornerShape(IconRadius)).background(p.brush), contentAlignment = Alignment.Center) {
                                Icon(AppIcons.Folder, null, tint = p.onGrad, modifier = Modifier.size(24.dp))
                            }
                            Text(f.name, color = p.text, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(horizontal = 12.dp))
                            RoundIcon(AppIcons.MoreHoriz, "", p.text, 40, 22, p.trailingBg) { menu = f.uri }
                        }
                    }
                }
            }
        }
    }
    ApplyHost(kind, pending, { pending = null }, onLoaded)
    viewing?.let { v -> ContentViewDialog(kind, v.first, v.second) { viewing = null } }
    val m = menu
    val mf = folders.firstOrNull { it.uri == m }
    if (mf != null) {
        OptionsDialog(
            mf.name, { menu = null },
            listOf(
                pl.viewFolder to { menu = null; if (!scanning) load(mf.uri, mf.name, 3); Unit },
                pl.loadFolder(kind == 1) to { menu = null; if (!scanning) load(mf.uri, mf.name, 1); Unit },
                pl.addFolderTo(kind == 1) to { menu = null; if (!scanning) load(mf.uri, mf.name, 2); Unit },
                pl.removeFolder to { MediaLib.removeFolder(kind, mf.uri); menu = null },
            ),
        )
    }
}

// ------------------------------------------------------------------ playlists / collections

@Composable
internal fun ListsTab(kind: Int, onLoaded: () -> Unit) {
    val pl = playerStr(LocalLang.current)
    val p = LocalPalette.current
    val lists = MediaLib.lists[kind] ?: MediaLib.listsOf(kind)
    var pending by remember { mutableStateOf<PendApply?>(null) }
    var viewId by remember { mutableStateOf<String?>(null) }
    var clearId by remember { mutableStateOf<String?>(null) }
    var nameDlg by remember { mutableStateOf(false) }
    var renameId by remember { mutableStateOf<String?>(null) }
    var menuId by remember { mutableStateOf<String?>(null) }
    var delId by remember { mutableStateOf<String?>(null) }
    val addLabel = if (kind == 1) pl.addCollection else pl.addPlaylist
    val nameLabel = if (kind == 1) pl.collectionName else pl.playlistName

    Column(Modifier.fillMaxSize()) {
        PrimaryButton(addLabel, true) { nameDlg = true }
        Spacer(Modifier.height(12.dp))
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            itemsIndexed(lists.chunked(3)) { _, row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (l in row) {
                        Column(Modifier.weight(1f)) {
                            val fav = l.id == MediaLib.FAV
                            Box(
                                Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(CardRadius)).background(p.iconBg)
                                    .border(1.dp, p.cardBorder, RoundedCornerShape(CardRadius))
                                    .clickableScale(pressed = 0.95f) {
                                        pending = PendApply(MediaLib.toItems(l), listTitle(pl, l))
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(if (fav) AppIcons.Heart else if (kind == 1) AppIcons.Collections else AppIcons.PlaylistMusic, null, tint = if (fav) p.accent else p.iconFg, modifier = Modifier.fillMaxSize(0.42f))
                                Box(Modifier.align(Alignment.TopEnd).padding(4.dp)) {
                                    RoundIcon(AppIcons.MoreHoriz, "", p.text, 32, 20, p.card.copy(alpha = 0.85f)) { menuId = l.id }
                                }
                            }
                            Text(listTitle(pl, l), color = p.text, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
                            Text(pl.pageInfo(l.items.size), color = p.muted, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
    ApplyHost(kind, pending, { pending = null }, onLoaded)
    if (nameDlg) NameDialog(addLabel, nameLabel, "", pl.add, { nameDlg = false }) { MediaLib.createList(kind, it); nameDlg = false }
    val rid = renameId
    val rl = lists.firstOrNull { it.id == rid }
    if (rl != null) NameDialog(pl.rename, nameLabel, rl.name, pl.save, { renameId = null }) { MediaLib.renameList(kind, rl.id, it); renameId = null }
    val ml = lists.firstOrNull { it.id == menuId }
    if (ml != null) {
        OptionsDialog(
            listTitle(pl, ml), { menuId = null },
            if (ml.id == MediaLib.FAV) listOf(
                pl.viewContent(kind, true) to { viewId = ml.id; menuId = null },
                pl.clearContent(kind, true) to { clearId = ml.id; menuId = null },
            ) else listOf(
                pl.rename to { renameId = ml.id; menuId = null },
                pl.viewContent(kind, false) to { viewId = ml.id; menuId = null },
                pl.clearContent(kind, false) to { clearId = ml.id; menuId = null },
                pl.delete to { delId = ml.id; menuId = null },
            ),
        )
    }
    lists.firstOrNull { it.id == viewId }?.let { vl -> ContentViewDialog(kind, listTitle(pl, vl), MediaLib.toItems(vl)) { viewId = null } }
    val cl = lists.firstOrNull { it.id == clearId }
    if (cl != null) {
        val ct = pl.clearContent(kind, cl.id == MediaLib.FAV)
        ConfirmDialog(ct, pl.clearAsk(listTitle(pl, cl)), ct, pl.cancel, { MediaLib.clearList(kind, cl.id); clearId = null }, { clearId = null })
    }
    val dl = lists.firstOrNull { it.id == delId }
    if (dl != null) ConfirmDialog(pl.delete, pl.deleteListAsk(dl.name), pl.delete, pl.cancel, { MediaLib.deleteList(kind, dl.id); delId = null }, { delId = null })
}


// ------------------------------------------------------------------ "Terapkan ke Galeri / Antrian"

/** [direct] = true when the user already chose "Muat ke ..." in a menu (skips the Muat / Tambahkan window). */
internal class PendApply(val list: List<MItem>, val text: String, val direct: Boolean = false)

/**
 * Loads a list into the gallery / queue of [kind]. An empty target is filled directly; otherwise the user chooses
 * Muat (replace, after a warning) or Tambahkan (append). With [PendApply.direct] only the overwrite warning is shown.
 */
@Composable
internal fun ApplyHost(kind: Int, pending: PendApply?, onClose: () -> Unit, onDone: () -> Unit) {
    val pl = playerStr(LocalLang.current)
    val p = LocalPalette.current
    var confirm by remember(pending) { mutableStateOf(pending?.direct == true) }
    val pend = pending ?: return
    val gallery = kind == 1
    LaunchedEffect(pend) {
        if (PlayerHub.items(kind).isEmpty()) {
            PlayerHub.set(kind, pend.list, pend.text)
            onClose()
            onDone()
        }
    }
    if (PlayerHub.items(kind).isEmpty()) return
    if (confirm) {
        ConfirmDialog(
            pl.applyTitle(gallery), pl.overwriteAsk(gallery), pl.load, pl.cancel,
            { PlayerHub.set(kind, pend.list, pend.text); onClose(); onDone() },
            { if (pend.direct) onClose() else confirm = false },
        )
        return
    }
    AppDialog(pl.applyTitle(gallery), onClose, buttons = { TextButton(onClick = onClose) { Text(pl.cancel, color = p.accent) } }) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { SecondaryButton(pl.load, true) { confirm = true } }
            Box(Modifier.weight(1f)) { SecondaryButton(pl.add2, true) { PlayerHub.apply(kind, pend.list, pend.text, true); onClose(); onDone() } }
        }
    }
}

// ------------------------------------------------------------------ "Lihat isi ..." preview window
