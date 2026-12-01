package com.furuarc.ui.game

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.forEachGesture
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.consumeAllChanges
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.common.Options
import com.furuarc.core.common.formatBytes
import com.furuarc.core.game.GAsset
import com.furuarc.core.game.GameFav
import com.furuarc.core.game.GameSession
import com.furuarc.core.game.Thumbs
import com.furuarc.core.game.toX
import com.furuarc.core.media.SpecialMedia
import com.furuarc.i18n.gameStr
import com.furuarc.i18n.playerStr
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.SortMenuButton
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.rememberLazyListState
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette
import kotlin.math.abs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.furuarc.ui.components.Rounded

private fun dimsOf(ctx: android.content.Context, a: GAsset): String? {
    if (a.enc || a.special || a.arc != null) return null
    val o = BitmapFactory.Options()
    o.inJustDecodeBounds = true
    return try {
        ctx.contentResolver.openInputStream(a.uri)?.use { BitmapFactory.decodeStream(it, null, o) }
        if (o.outWidth > 0) o.outWidth.toString() + "×" + o.outHeight else null
    } catch (e: Exception) {
        null
    }
}

@Composable
fun GameImageScreen(onBack: () -> Unit) {
    val g = gameStr(LocalLang.current)
    val p = LocalPalette.current
    val idx = GameSession.index
    var q by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf(0) }
    var favOnly by remember { mutableStateOf(false) }
    var filt by remember { mutableStateOf(false) }
    var open by remember { mutableStateOf(-1) }
    var sel by remember { mutableStateOf(setOf<String>()) }
    var selMode by remember { mutableStateOf(false) }
    val fav = GameFav.set
    val acts = rememberActions()
    val all = idx?.images ?: emptyList()
    val list = remember(all, q, sort, favOnly, fav, GameShuffle.seed) { sortFilter(all, q, sort, favOnly, fav, { it.id }, { it.path }, { it.size }) }
    var page by remember(q, sort, all, favOnly) { mutableStateOf(0) }
    val per = 60 // 20 rows x 3 columns
    val pages = pagesOf(list.size, per)
    val pg = page.coerceIn(0, pages - 1)
    BackHandler(enabled = open >= 0 || selMode) { if (open >= 0) open = -1 else { sel = emptySet(); selMode = false } }
    if (open in list.indices) {
        ImageViewer(list, open, idx?.key, { open = it }, { open = -1 })
        return
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        ScreenHeader(g.menuImage, onBack, trailing = {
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
        val rows = remember(list, pg) { list.withIndex().toList().drop(pg * per).take(per).chunked(3) }
        LazyColumn(state = rememberLazyListState(), modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(rows) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (iv in row) {
                        val a = iv.value
                        val chosen = a.id in sel
                        Box(
                            Modifier.weight(1f).aspectRatio(1f).clip(Rounded.r8)
                                .then(if (chosen) Modifier.border(3.dp, p.accent, Rounded.r8) else Modifier)
                                .tapLong({ if (selMode) sel = toggled(sel, a.id) else open = iv.index }, { selMode = true; sel = toggled(sel, a.id) }),
                        ) {
                            AssetThumb(a, idx?.key, 256, Modifier.fillMaxSize())
                            if (a.id in fav) Icon(Icons.Default.Star, null, tint = STAR, modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(18.dp))
                            if (chosen) {
                                Box(Modifier.align(Alignment.TopStart).padding(4.dp).size(22.dp).clip(RoundedCornerShape(11.dp)).background(p.accent), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun ImageViewer(list: List<GAsset>, index: Int, key: ByteArray?, onIndex: (Int) -> Unit, onClose: () -> Unit) {
    val g = gameStr(LocalLang.current)
    val ctx = LocalContext.current
    val a = list[index]
    var scale by remember(index) { mutableStateOf(1f) }
    var off by remember(index) { mutableStateOf(Offset.Zero) }
    val st by produceState<Loaded?>(null, a.id) {
        value = withContext(Dispatchers.IO) {
            val bm = try { Thumbs.assetBitmap(ctx, a, key, 2048) } catch (ce: CancellationException) { throw ce } catch (e: Throwable) { null }
            if (bm == null) GameSession.markFailed(a.id) else GameSession.failed.remove(a.id)
            Loaded(bm)
        }
    }
    val dims by produceState<String?>(null, a.id) { value = withContext(Dispatchers.IO) { dimsOf(ctx, a) } }
    val cur = rememberUpdatedState(index)
    val isFav = a.id in GameFav.set
    Box(
        Modifier.fillMaxSize().background(Color.Black)
            .pointerInput(index) { detectTapGestures(onDoubleTap = { scale = 1f; off = Offset.Zero }) }
            .pointerInput(index) {
                forEachGesture {
                    awaitPointerEventScope {
                        awaitFirstDown(requireUnconsumed = false)
                        var totalX = 0f
                        var zoomed = false
                        do {
                            val ev = awaitPointerEvent()
                            if (ev.changes.size > 1 || scale > 1.01f) {
                                scale = (scale * ev.calculateZoom()).coerceIn(1f, 6f)
                                off = if (scale <= 1.01f) Offset.Zero else off + ev.calculatePan()
                                ev.changes.forEach { it.consumeAllChanges() }
                                zoomed = true
                            } else {
                                totalX += ev.calculatePan().x
                            }
                        } while (ev.changes.any { it.pressed })
                        if (!zoomed && abs(totalX) > 140f) {
                            val n = cur.value + if (totalX < 0) 1 else -1
                            if (n in list.indices) onIndex(n)
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val b = st?.bmp
        if (b != null) {
            Image(
                b.asImageBitmap(), null,
                Modifier.fillMaxSize().graphicsLayer(scaleX = scale, scaleY = scale, translationX = off.x, translationY = off.y),
                contentScale = ContentScale.Fit,
            )
        } else if (st != null) Text(g.imgFail + (SpecialMedia.errorOf(a.id)?.let { "\n" + it } ?: ""), color = Color.White, modifier = Modifier.padding(24.dp)) else Text(if (a.arc != null) g.arcPrep else g.loadingMedia, color = Color.White)
        Row(Modifier.align(Alignment.TopStart).fillMaxWidth().background(Color(0x99000000)).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Icons.Default.Close, g.close, tint = Color.White) }
            Column(Modifier.weight(1f)) {
                Text(a.name, color = Color.White, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    (index + 1).toString() + "/" + list.size + " · " + a.name.substringAfterLast('.', "").uppercase() + " · " + formatBytes(a.size) +
                        (dims?.let { " · $it" } ?: "") + (if (a.enc) " · " + g.encBadge else ""),
                    color = Color(0xFFCCCCCC), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = { openAssetInPlayer(a, GameSession.index?.key, 1) }) { Icon(AppIcons.MediaPlayer, playerStr(LocalLang.current).openInPlayer, tint = Color.White) }
            IconButton(onClick = { GameFav.toggle(a.id) }) { Icon(Icons.Default.Star, g.favAdd, tint = if (isFav) STAR else Color.White) }
            IconButton(onClick = { if (index > 0) onIndex(index - 1) }, enabled = index > 0) { Icon(Icons.Default.KeyboardArrowLeft, g.prev, tint = if (index > 0) Color.White else Color.Gray) }
            IconButton(onClick = { if (index < list.size - 1) onIndex(index + 1) }, enabled = index < list.size - 1) { Icon(Icons.Default.KeyboardArrowRight, g.nextImg, tint = if (index < list.size - 1) Color.White else Color.Gray) }
        }
    }
}

// ------------------------------------------------------------------ Video
