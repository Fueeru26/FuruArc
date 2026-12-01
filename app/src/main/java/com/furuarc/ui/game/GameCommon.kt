package com.furuarc.ui.game

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.documentfile.provider.DocumentFile
import com.furuarc.core.game.GAsset
import com.furuarc.core.game.GameArc
import com.furuarc.core.game.GameCache
import com.furuarc.core.game.GameExtract
import com.furuarc.core.game.GamePlayer
import com.furuarc.core.game.GameSession
import com.furuarc.core.game.GameShare
import com.furuarc.core.game.Thumbs
import com.furuarc.core.game.XItem
import com.furuarc.core.media.MItem
import com.furuarc.core.media.SpecialMedia
import com.furuarc.core.rpgm.RpgmCrypt
import com.furuarc.i18n.gameStr
import com.furuarc.ui.components.AppAlert
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.OneLineText
import com.furuarc.ui.components.SecondaryButton
import com.furuarc.ui.components.Text
import com.furuarc.ui.media.PlayerHub
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.tools.RenPager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

private val thumbGate = Semaphore(3)

internal val STAR = Color(0xFFFFC107)

internal class Loaded(val bmp: Bitmap?)

/** Tap = normal action, long press = start/change selection. The callback is always the latest. */
@Composable
internal fun Modifier.tapLong(onTap: () -> Unit, onLong: () -> Unit): Modifier {
    val t by rememberUpdatedState(onTap)
    val l by rememberUpdatedState(onLong)
    return this.pointerInput(Unit) { detectTapGestures(onLongPress = { l() }, onTap = { t() }) }
}

/** Asset thumbnail (image or video frame), loaded lazily and limited to 3 concurrent loads. */
@Composable
internal fun AssetThumb(a: GAsset, key: ByteArray?, max: Int, modifier: Modifier) {
    val ctx = LocalContext.current
    val p = LocalPalette.current
    val st by produceState<Loaded?>(null, a.id, max) {
        val k = "t|" + a.id + "|" + max
        val hit = Thumbs.get(k)
        value = if (hit != null) Loaded(hit) else thumbGate.withPermit {
            withContext(Dispatchers.IO) {
                val b = try {
                    if (a.kind == 2) (if (a.arc != null) null else Thumbs.videoFrame(ctx, a.uri, max)) else Thumbs.assetBitmap(ctx, a, key, max)
                } catch (ce: CancellationException) {
                    throw ce
                } catch (e: Throwable) {
                    null
                }
                if (b != null) { Thumbs.put(k, b); GameSession.failed.remove(a.id) }
                else if (!(a.kind == 2 && a.arc != null)) GameSession.markFailed(a.id)
                Loaded(b)
            }
        }
    }
    Box(modifier.background(p.iconBg), contentAlignment = Alignment.Center) {
        val b = st?.bmp
        if (b != null) Image(b.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Icon(if (a.kind == 2) AppIcons.Videocam else AppIcons.Image, null, tint = p.muted, modifier = Modifier.size(28.dp))
    }
}

// ------------------------------------------------------------------ actions (extract / share)

private fun toastMain(ctx: android.content.Context, msg: String) {
    Handler(Looper.getMainLooper()).post { Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show() }
}

internal class Actions(val extract: (List<XItem>) -> Unit, val share: (List<XItem>) -> Unit)

@Composable
internal fun rememberActions(): Actions {
    val ctx = LocalContext.current
    val g = gameStr(LocalLang.current)
    val idx = GameSession.index
    var pending by remember { mutableStateOf<List<XItem>?>(null) }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        val items = pending
        pending = null
        if (uri != null && items != null) {
            val name = DocumentFile.fromTreeUri(ctx, uri)?.name ?: "folder"
            GameExtract.start(ctx, items, uri, GameSession.entry?.name ?: "game", name, idx?.key)
        }
    }
    ExtractDialog()
    return remember(idx) {
        Actions(
            { items -> pending = items; pick.launch(null) },
            { items ->
                GameShare.share(ctx, items, idx?.key) { code ->
                    toastMain(ctx, when (code) { 1 -> g.shareTooMany; 2 -> g.shareTooBig; else -> g.shareFail })
                }
            },
        )
    }
}

@Composable
private fun ExtractDialog() {
    if (!GameExtract.running && !GameExtract.finished) return
    val g = gameStr(LocalLang.current)
    val p = LocalPalette.current
    val running = GameExtract.running
    AppAlert(
        onDismissRequest = { GameExtract.dismiss() },
        title = { Text(g.extractTitle, fontWeight = FontWeight.Bold, color = p.text) },
        text = {
            Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (running) {
                    Text(g.extractProg(GameExtract.done, GameExtract.total), color = p.text)
                    LinearProgressIndicator(
                        progress = if (GameExtract.total == 0) 0f else GameExtract.done.toFloat() / GameExtract.total,
                        color = p.accent, modifier = Modifier.fillMaxWidth(),
                    )
                    Text(GameExtract.current, color = p.muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                } else {
                    Text(g.extractDone(GameExtract.total, GameExtract.failed, GameExtract.folder), color = p.text)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (running) GameExtract.cancel() else GameExtract.dismiss() }) {
                OneLineText(if (running) g.extractCancel else g.ok, 14.sp, FontWeight.Bold, p.accent)
            }
        },
    )
}

@Composable
internal fun SelectionBar(count: Int, allFav: Boolean, onAll: () -> Unit, onClear: () -> Unit, onExtract: () -> Unit, onShare: () -> Unit, onFav: () -> Unit) {
    val g = gameStr(LocalLang.current)
    val p = LocalPalette.current
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(g.selected(count), fontWeight = FontWeight.SemiBold, color = p.text, modifier = Modifier.weight(1f))
                TextButton(onClick = onAll, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp), modifier = Modifier.height(32.dp)) { OneLineText(g.selAll, 13.sp, color = p.accent) }
                TextButton(onClick = onClear, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp), modifier = Modifier.height(32.dp)) { OneLineText(g.selNone, 13.sp, color = p.text) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { SecondaryButton(g.extract, count > 0, onExtract) }
                Box(Modifier.weight(1f)) { SecondaryButton(g.share, count > 0, onShare) }
                Box(Modifier.weight(1f)) { SecondaryButton(if (allFav) g.favDel else g.favAdd, count > 0, onFav) }
            }
        }
    }
}

// ------------------------------------------------------------------ game page

@Composable
internal fun FilterBar(
    showFilters: Boolean, query: String, onQuery: (String) -> Unit, hint: String, sort: Int, onSort: (Int) -> Unit,
    favOnly: Boolean, onFavOnly: (Boolean) -> Unit, selMode: Boolean, onSelMode: () -> Unit,
    shown: Int, total: Int, page: Int, pages: Int, onPage: (Int) -> Unit,
) {
    val g = gameStr(LocalLang.current)
    val p = LocalPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (showFilters) {
            AppTextField(query, onQuery, hint)
        }
        if (pages > 1) RenPager(page, pages, g.pageLabel(page + 1, pages, shown), onPage)
        Row(Modifier.fillMaxWidth().clickable { onFavOnly(!favOnly) }, verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = favOnly, onCheckedChange = { onFavOnly(it) }, colors = CheckboxDefaults.colors(checkedColor = p.accent))
            Text(g.favOnly, color = p.text, fontSize = 14.sp, modifier = Modifier.weight(1f))
            IconButton(onClick = onSelMode) { Icon(AppIcons.Checklist, g.selMode, tint = if (selMode) p.accent else p.text) }
        }
        Text(g.shown(shown, total), color = p.muted, fontSize = 12.sp)
    }
}

/** Random order seed; changed each time the "Random Order" option is selected. */
internal object GameShuffle { var seed by mutableStateOf(0) }

internal fun <T> sortFilter(list: List<T>, q: String, sort: Int, favOnly: Boolean, fav: Set<String>, id: (T) -> String, name: (T) -> String, size: (T) -> Long): List<T> {
    var f = if (q.isBlank()) list else list.filter { name(it).contains(q.trim(), ignoreCase = true) }
    if (favOnly) f = f.filter { id(it) in fav }
    return when (sort) {
        1 -> f.sortedByDescending { name(it).lowercase() }
        2 -> f.sortedByDescending { size(it) }
        3 -> f.sortedBy { size(it) }
        4 -> f.shuffled(java.util.Random(GameShuffle.seed.toLong()))
        else -> f.sortedBy { name(it).lowercase() }
    }
}

internal fun pagesOf(n: Int, per: Int) = maxOf(1, (n + per - 1) / per)

/** List row: tap / long press, highlight when selected, and favorite star on the right. */
@Composable
internal fun ItemRow(selected: Boolean, fav: Boolean, onStar: () -> Unit, onTap: () -> Unit, onLong: () -> Unit, content: @Composable RowScope.() -> Unit) {
    val p = LocalPalette.current
    AppCard(Modifier.fillMaxWidth()) {
        Row(
            Modifier.background(if (selected) p.accent.copy(alpha = 0.18f) else Color.Transparent).tapLong(onTap, onLong).padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            content()
            IconButton(onClick = onStar, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.Star, null, tint = if (fav) STAR else p.muted.copy(alpha = 0.4f))
            }
        }
    }
}

internal fun toggled(sel: Set<String>, id: String) = if (id in sel) sel - id else sel + id

// ------------------------------------------------------------------ Audio

/** Opens a Game Assets media file in the Media Player (extracts / decrypts it first when needed). kind: 1 image, 2 audio, 3 video. */
internal fun openAssetInPlayer(a: GAsset, key: ByteArray?, kind: Int) {
    com.furuarc.engine.Engine.scope.launch {
        val ctx = com.furuarc.engine.Engine.app
        val item: com.furuarc.core.media.MItem? = try {
            when {
                a.special -> com.furuarc.core.media.SpecialMedia.audioFile(ctx, a).let { com.furuarc.core.media.MItem(it.name, null, it.absolutePath, it.length()) }
                a.arc != null -> GameArc.toFile(ctx, a).let { com.furuarc.core.media.MItem(a.name, null, it.absolutePath, it.length()) }
                a.enc -> {
                    val f = if (key != null) GameCache.decrypted(ctx, a, key) else null
                    if (f != null) com.furuarc.core.media.MItem(RpgmCrypt.decryptedPath(a.name) ?: a.name, null, f.absolutePath, f.length()) else null
                }
                else -> com.furuarc.core.media.MItem(a.name, a.uri, null, a.size)
            }
        } catch (e: Throwable) {
            null
        }
        if (item != null) withContext(kotlinx.coroutines.Dispatchers.Main) {
            GamePlayer.stop()
            PlayerHub.openSingle(kind, item, "")
            PlayerHub.navigate?.invoke(kind)
        }
    }
}
