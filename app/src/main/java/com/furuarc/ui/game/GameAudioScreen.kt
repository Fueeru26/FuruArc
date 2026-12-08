package com.furuarc.ui.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.common.formatBytes
import com.furuarc.core.game.GameFav
import com.furuarc.core.game.GamePlayer
import com.furuarc.core.game.GameSession
import com.furuarc.core.game.toX
import com.furuarc.core.media.SpecialMedia
import com.furuarc.i18n.gameStr
import com.furuarc.i18n.playerStr
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.SeekSlider
import com.furuarc.ui.components.SeekState
import com.furuarc.ui.components.SortMenuButton
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.rememberLazyListState
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette
import kotlinx.coroutines.delay

@Composable
fun GameAudioScreen(onBack: () -> Unit) {
    val g = gameStr(LocalLang.current)
    val p = LocalPalette.current
    val idx = GameSession.index
    DisposableEffect(Unit) { onDispose { GamePlayer.stop() } }
    var q by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf(0) }
    var favOnly by remember { mutableStateOf(false) }
    var filt by remember { mutableStateOf(false) }
    var sel by remember { mutableStateOf(setOf<String>()) }
    var selMode by remember { mutableStateOf(false) }
    val fav = GameFav.set
    val acts = rememberActions()
    val all = idx?.audio ?: emptyList()
    val list = remember(all, q, sort, favOnly, fav, GameShuffle.seed) { sortFilter(all, q, sort, favOnly, fav, { it.id }, { it.path }, { it.size }) }
    var page by remember(q, sort, all, favOnly) { mutableStateOf(0) }
    val pages = pagesOf(list.size, 50)
    val pg = page.coerceIn(0, pages - 1)
    val pageItems = remember(list, pg) { list.drop(pg * 50).take(50) }
    val cur = GamePlayer.current
    BackHandler(enabled = selMode) { sel = emptySet(); selMode = false }
    LaunchedEffect(cur, GamePlayer.playing) {
        while (GamePlayer.playing) { GamePlayer.tick(); delay(300) }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        ScreenHeader(g.menuAudio, onBack, trailing = {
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
                val active = cur?.id == a.id
                ItemRow(a.id in sel, a.id in fav, { GameFav.toggle(a.id) },
                    { if (selMode) sel = toggled(sel, a.id) else GamePlayer.play(a, idx?.key) },
                    { selMode = true; sel = toggled(sel, a.id) }) {
                    Icon(AppIcons.MusicNote, null, tint = if (active) p.accent else p.iconFg, modifier = Modifier.size(24.dp))
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(a.name, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = if (active) p.accent else p.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(a.path.substringBeforeLast('/', "") + (if (a.path.contains('/')) " · " else "") + formatBytes(a.size) + (if (a.enc) " · " + g.encBadge else ""), fontSize = 12.sp, color = p.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        if (cur != null) {
            Spacer(Modifier.height(8.dp))
            AppCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(cur.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.text, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        IconButton(onClick = { openAssetInPlayer(cur, idx?.key, 2) }, modifier = Modifier.size(32.dp)) { Icon(AppIcons.MediaPlayer, playerStr(LocalLang.current).openInPlayer, tint = p.accent) }
                    }
                    if (GamePlayer.failed) {
                        Text(g.playFail + (SpecialMedia.errorOf(cur.id)?.let { "\n" + it } ?: ""), color = Color(0xFFE57373), fontSize = 12.sp)
                    } else if (GamePlayer.preparing) {
                        Text(if (cur.arc != null) g.arcPrep else g.loadingMedia, color = p.muted, fontSize = 12.sp)
                    } else {
                        val seekSt = remember(cur.id) { SeekState() }
                        val dur = GamePlayer.duration.coerceAtLeast(1)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                if (!GamePlayer.playing && GamePlayer.position == 0) GamePlayer.play(cur, idx?.key) else GamePlayer.toggle()
                            }) {
                                Icon(if (GamePlayer.playing) AppIcons.Pause else Icons.Default.PlayArrow, null, tint = p.accent)
                            }
                            SeekSlider(seekSt, GamePlayer.position, dur, { GamePlayer.seek(it) }, Modifier.weight(1f))
                            Text(fmtMs(seekSt.shown(GamePlayer.position)) + " / " + fmtMs(GamePlayer.duration), fontSize = 11.sp, color = p.muted)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

internal fun fmtMs(ms: Int): String {
    val s = ms / 1000
    return String.format("%d:%02d", s / 60, s % 60)
}

// ------------------------------------------------------------------ Images
