package com.furuarc.ui.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.common.formatBytes
import com.furuarc.core.game.GameFav
import com.furuarc.core.game.GameScan
import com.furuarc.core.game.GameSession
import com.furuarc.core.game.TextDoc
import com.furuarc.core.game.TextItem
import com.furuarc.core.game.toX
import com.furuarc.i18n.gameStr
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.BusyBar
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.components.SortMenuButton
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.rememberLazyListState
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun GameTextScreen(onBack: () -> Unit) {
    val g = gameStr(LocalLang.current)
    val p = LocalPalette.current
    val texts = GameSession.texts
    var q by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf(0) }
    var favOnly by remember { mutableStateOf(false) }
    var filt by remember { mutableStateOf(false) }
    var open by remember { mutableStateOf<TextItem?>(null) }
    var sel by remember { mutableStateOf(setOf<String>()) }
    var selMode by remember { mutableStateOf(false) }
    val fav = GameFav.set
    val acts = rememberActions()
    val all = texts ?: emptyList()
    val list = remember(all, q, sort, favOnly, fav, GameShuffle.seed) { sortFilter(all, q, sort, favOnly, fav, { it.id }, { it.path }, { it.size }) }
    var page by remember(q, sort, all, favOnly) { mutableStateOf(0) }
    val pages = pagesOf(list.size, 50)
    val pg = page.coerceIn(0, pages - 1)
    val pageItems = remember(list, pg) { list.drop(pg * 50).take(50) }
    BackHandler(enabled = open != null || selMode) { if (open != null) open = null else { sel = emptySet(); selMode = false } }
    val oi = open
    if (oi != null) {
        TextViewer(oi) { open = null }
        return
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        ScreenHeader(g.menuText, onBack, trailing = {
            SortMenuButton(g.sortOpts, sort) { if (it == 4) GameShuffle.seed = (System.nanoTime() and 0x7fffffff).toInt(); sort = it }
            IconButton(onClick = { filt = !filt; if (!filt) q = "" }) { Icon(Icons.Default.Search, g.search, tint = if (filt) p.accent else p.text) }
        })
        if (texts == null) {
            Text(g.textScanning, color = p.muted, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            BusyBar()
            Spacer(Modifier.height(8.dp))
        }
        FilterBar(filt, q, { q = it }, g.filterHint, sort, { sort = it }, favOnly, { favOnly = it }, selMode, { selMode = !selMode; if (!selMode) sel = emptySet() }, list.size, all.size, pg, pages) { page = it }
        Spacer(Modifier.height(10.dp))
        if (selMode) {
            val chosen = all.filter { it.id in sel }
            SelectionBar(sel.size, chosen.all { it.id in fav }, { sel = list.map { it.id }.toSet() }, { sel = emptySet(); selMode = false },
                { acts.extract(chosen.map { it.toX() }) }, { acts.share(chosen.map { it.toX() }) },
                { GameFav.setFav(chosen.map { it.id }, !chosen.all { it.id in fav }) })
            Spacer(Modifier.height(8.dp))
        }
        if (texts != null && all.isEmpty()) Text(g.empty, color = p.muted)
        LazyColumn(state = rememberLazyListState(), modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(pageItems, key = { it.id }) { t ->
                ItemRow(t.id in sel, t.id in fav, { GameFav.toggle(t.id) },
                    { if (selMode) sel = toggled(sel, t.id) else open = t },
                    { selMode = true; sel = toggled(sel, t.id) }) {
                    Icon(AppIcons.Description, null, tint = p.iconFg, modifier = Modifier.size(24.dp))
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(t.name, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = p.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        val badge = when (t.type) { 1 -> g.badgeScript; 2 -> g.badgeData; else -> g.badgeText }
                        Text(badge + " · " + formatBytes(t.size) + (if (t.path.contains('/')) " · " + t.path.substringBeforeLast('/') else ""), fontSize = 12.sp, color = p.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

private val ENC_VALUES = listOf("auto", "UTF-8", "Shift_JIS", "GBK", "UTF-16LE")

@Composable
private fun TextViewer(item: TextItem, onClose: () -> Unit) {
    val g = gameStr(LocalLang.current)
    val p = LocalPalette.current
    val ctx = LocalContext.current
    var enc by remember(item) { mutableStateOf(0) }
    var mode by remember(item) { mutableStateOf(if (item.type == 0) 1 else 0) }
    var q by remember(item) { mutableStateOf("") }
    val doc by produceState<TextDoc?>(null, item, enc, mode) {
        value = null
        value = withContext(Dispatchers.IO) { GameScan.readText(ctx, item, ENC_VALUES[enc], mode == 1) }
    }
    val d = doc
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        ScreenHeader(item.name, onClose)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (item.type != 0 && d != null && d.canRaw) SegmentedChips(g.modeOpts, mode, 14.sp) { mode = it }
            if (mode == 1) SegmentedChips(g.encOpts, enc, 12.sp) { enc = it }
            AppTextField(q, { q = it }, g.textFilter)
        }
        Spacer(Modifier.height(8.dp))
        when {
            d == null -> { BusyBar(); Text(if (item.arc != null) g.arcPrep else g.loadingMedia, color = p.muted, fontSize = 13.sp) }
            d.error != null -> Text(if (d.error == "big") g.tooBig else g.readFail(d.error), color = Color(0xFFE57373))
            d.units != null -> {
                val u = remember(d, q) { if (q.isBlank()) d.units else d.units.filter { it.text.contains(q.trim(), true) || (it.speaker ?: "").contains(q.trim(), true) } }
                Text(g.dialogCount(d.units.size), color = p.muted, fontSize = 12.sp)
                if (d.units.isEmpty()) Text(g.noDialog, color = p.muted)
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(u) { t ->
                        AppCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(10.dp)) {
                                if (t.speaker != null) Text(t.speaker, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = p.accent)
                                Text(t.text, fontSize = 14.sp, color = p.text)
                            }
                        }
                    }
                }
            }
            d.lines != null -> {
                val ln = remember(d, q) {
                    val all = d.lines.withIndex().toList()
                    if (q.isBlank()) all else all.filter { it.value.contains(q.trim(), true) }
                }
                if (d.truncated) Text(g.truncated, color = p.muted, fontSize = 12.sp)
                LazyColumn(Modifier.weight(1f)) {
                    items(ln) { l ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
                            Text((l.index + 1).toString(), fontSize = 11.sp, color = p.muted, fontFamily = FontFamily.Monospace, modifier = Modifier.width(40.dp))
                            Text(l.value, fontSize = 13.sp, color = p.text, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
    }
}
