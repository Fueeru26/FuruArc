package com.furuarc.ui.game

import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.furuarc.core.common.formatBytes
import com.furuarc.core.game.GAsset
import com.furuarc.core.game.GameArc
import com.furuarc.core.game.GameFav
import com.furuarc.core.game.GameSession
import com.furuarc.core.game.toX
import com.furuarc.core.media.seekExact
import com.furuarc.i18n.gameStr
import com.furuarc.i18n.playerStr
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.SeekSlider
import com.furuarc.ui.components.SeekState
import com.furuarc.ui.components.SortMenuButton
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.rememberLazyListState
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun GameVideoScreen(onBack: () -> Unit) {
    val g = gameStr(LocalLang.current)
    val p = LocalPalette.current
    val idx = GameSession.index
    var q by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf(0) }
    var favOnly by remember { mutableStateOf(false) }
    var filt by remember { mutableStateOf(false) }
    var play by remember { mutableStateOf<GAsset?>(null) }
    var sel by remember { mutableStateOf(setOf<String>()) }
    var selMode by remember { mutableStateOf(false) }
    val fav = GameFav.set
    val acts = rememberActions()
    val all = idx?.videos ?: emptyList()
    val list = remember(all, q, sort, favOnly, fav, GameShuffle.seed) { sortFilter(all, q, sort, favOnly, fav, { it.id }, { it.path }, { it.size }) }
    var page by remember(q, sort, all, favOnly) { mutableStateOf(0) }
    val pages = pagesOf(list.size, 20)
    val pg = page.coerceIn(0, pages - 1)
    val pageItems = remember(list, pg) { list.drop(pg * 20).take(20) }
    BackHandler(enabled = play != null || selMode) { if (play != null) play = null else { sel = emptySet(); selMode = false } }
    val pa = play
    if (pa != null) {
        VideoPlayer(pa) { play = null }
        return
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        ScreenHeader(g.menuVideo, onBack, trailing = {
            SortMenuButton(g.sortOpts, sort) { if (it == 4) GameShuffle.seed = (System.nanoTime() and 0x7fffffff).toInt(); sort = it }
            IconButton(onClick = { filt = !filt; if (!filt) q = "" }) { Icon(Icons.Default.Search, g.search, tint = if (filt) p.accent else p.text) }
        })
        FilterBar(filt, q, { q = it }, g.filterHint, sort, { sort = it }, favOnly, { favOnly = it }, selMode, { selMode = !selMode; if (!selMode) sel = emptySet() }, list.size, all.size, pg, pages) { page = it }
        Spacer(Modifier.height(10.dp))
        if (selMode) {
            val chosen = all.filter { it.id in sel }
            SelectionBar(sel.size, chosen.all { it.id in fav }, { sel = list.map { it.id }.toSet() }, { sel = emptySet(); selMode = false },
                { acts.extract(chosen.map { it.toX() }) }, { acts.share(chosen.map { it.toX() }) },
                { GameFav.setFav(chosen.map { it.id }, !chosen.all { it.id in fav }) })
            Spacer(Modifier.height(8.dp))
        }
        if (all.isEmpty()) Text(g.empty, color = p.muted)
        LazyColumn(state = rememberLazyListState(), modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(pageItems, key = { it.id }) { a ->
                ItemRow(a.id in sel, a.id in fav, { GameFav.toggle(a.id) },
                    { if (selMode) sel = toggled(sel, a.id) else play = a },
                    { selMode = true; sel = toggled(sel, a.id) }) {
                    AssetThumb(a, null, 256, Modifier.width(112.dp).height(64.dp).clip(RoundedCornerShape(8.dp)))
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(a.name, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = p.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(formatBytes(a.size), fontSize = 12.sp, color = p.muted)
                    }
                }
            }
        }
    }
}

private class VRes(val path: String?)

@Composable
private fun VideoPlayer(a: GAsset, onClose: () -> Unit) {
    val g = gameStr(LocalLang.current)
    val p = LocalPalette.current
    val ctx = LocalContext.current
    val failed = remember(a.id) { mutableStateOf(false) }
    val ref = remember { arrayOfNulls<VideoView>(1) }
    var playing by remember(a.id) { mutableStateOf(true) }
    var dur by remember(a.id) { mutableStateOf(0) }
    var pos by remember(a.id) { mutableStateOf(0) }
    val seekSt = remember(a.id) { SeekState() }
    val mpRef = remember { arrayOfNulls<android.media.MediaPlayer>(1) }
    DisposableEffect(a.id) { onDispose { try { ref[0]?.stopPlayback() } catch (e: Throwable) { } } }
    // videos from archives are extracted to cache first; all failures (including out of memory) are shown as a message
    val res by produceState<VRes?>(null, a.id) {
        value = withContext(Dispatchers.IO) {
            try {
                VRes(if (a.arc != null) GameArc.toFile(ctx, a).absolutePath else null)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Throwable) {
                VRes("")
            }
        }
    }
    val r = res
    LaunchedEffect(r) {
        while (true) {
            delay(300)
            val v = ref[0]
            if (v != null && seekSt.drag == null) {
                try { pos = v.currentPosition; playing = v.isPlaying } catch (e: Throwable) { }
            }
        }
    }
    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        if (r == null) {
            Text(if (a.arc != null) g.arcPrep else g.loadingMedia, color = Color.White)
        } else if (r.path == "") {
            Text(g.playFail, color = Color.White, modifier = Modifier.padding(24.dp))
        } else {
            AndroidView(
                factory = { c ->
                    VideoView(c).also { v ->
                        ref[0] = v
                        v.setOnPreparedListener { mp -> mpRef[0] = mp; dur = mp.duration; v.start() }
                        v.setOnCompletionListener { playing = false }
                        v.setOnErrorListener { _, _, _ -> GameSession.markFailed(a.id); failed.value = true; true }
                        if (r.path != null) v.setVideoPath(r.path) else v.setVideoURI(a.uri)
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
            if (failed.value) Text(g.playFail, color = Color.White, modifier = Modifier.padding(24.dp))
            Row(Modifier.align(Alignment.BottomStart).fillMaxWidth().background(Color(0x99000000)).padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    val v = ref[0]
                    if (v != null) {
                        try {
                            if (v.isPlaying) { v.pause(); playing = false } else { v.start(); playing = true }
                        } catch (e: Throwable) { }
                    }
                }) { Icon(if (playing) AppIcons.Pause else Icons.Default.PlayArrow, null, tint = Color.White) }
                val d = dur.coerceAtLeast(1)
                SeekSlider(seekSt, pos, d, { x ->
                    val m = mpRef[0]
                    if (m != null) m.seekExact(x) else try { ref[0]?.seekTo(x) } catch (e: Throwable) { }
                    pos = x
                }, Modifier.weight(1f))
                Text(fmtMs(seekSt.shown(pos)) + " / " + fmtMs(dur), fontSize = 11.sp, color = Color.White)
            }
        }
        Row(Modifier.align(Alignment.TopStart).fillMaxWidth().background(Color(0x99000000)).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Icons.Default.Close, g.close, tint = Color.White) }
            Text(a.name, color = Color.White, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            IconButton(onClick = { openAssetInPlayer(a, GameSession.index?.key, 3) }) { Icon(AppIcons.MediaPlayer, playerStr(LocalLang.current).openInPlayer, tint = Color.White) }
        }
    }
}

// ------------------------------------------------------------------ Text
