package com.furuarc.ui.media

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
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
import com.furuarc.i18n.PlayerStr
import com.furuarc.i18n.playerStr
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.ControlRadius
import com.furuarc.ui.components.IconRadius
import com.furuarc.ui.components.Text
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.clickableScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun PChip(text: String, active: Boolean = false, onClick: () -> Unit) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(ControlRadius)
    Box(
        Modifier.clip(shape).background(if (active) p.accent.copy(alpha = 0.2f) else p.trailingBg)
            .border(1.dp, if (active) p.accent else p.cardBorder, shape)
            .clickableScale(pressed = 0.94f, onClick = onClick).padding(horizontal = 12.dp, vertical = 8.dp),
    ) { Text(text, fontSize = 13.sp, color = if (active) p.accent else p.text, maxLines = 1) }
}

/** Round icon button (no ripple clutter, press animation). */
@Composable
internal fun RoundIcon(icon: ImageVector, desc: String, tint: Color, size: Int = 44, iconSize: Int = 24, bg: Color = Color.Transparent, onClick: () -> Unit) {
    Box(
        Modifier.size(size.dp).clip(RoundedCornerShape((size / 2).dp)).background(bg).clickableScale(pressed = 0.88f, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, desc, tint = tint, modifier = Modifier.size(iconSize.dp)) }
}

@Composable
internal fun TabBar(icons: List<ImageVector>, descs: List<String>, sel: Int, onSel: (Int) -> Unit) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(ControlRadius)
    Row(
        Modifier.fillMaxWidth().clip(shape).background(p.trailingBg).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        icons.forEachIndexed { i, ic ->
            val on = i == sel
            Box(
                Modifier.weight(1f).height(44.dp).clip(shape)
                    .background(if (on) p.accent.copy(alpha = 0.22f) else Color.Transparent)
                    .clickableScale(pressed = 0.94f, ripple = false) { onSel(i) },
                contentAlignment = Alignment.Center,
            ) { Icon(ic, descs[i], tint = if (on) p.accent else p.muted, modifier = Modifier.size(24.dp)) }
        }
    }
}

/** Same layout as the Game Assets selection bar: count, select all / clear, then Favorites, list and delete icons. */
@Composable
internal fun SelectionBar(kind: Int, count: Int, onAll: () -> Unit, onClear: () -> Unit, onFav: () -> Unit, onList: () -> Unit, onDelete: () -> Unit) {
    val pl = playerStr(LocalLang.current)
    val p = LocalPalette.current
    val red = Color(0xFFE53935)
    val shape = RoundedCornerShape(ControlRadius)
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(pl.selected(count), fontWeight = FontWeight.SemiBold, color = p.text, modifier = Modifier.weight(1f))
                TextButton(onClick = onAll, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp), modifier = Modifier.height(32.dp)) { Text(pl.selAll, fontSize = 13.sp, color = p.accent, maxLines = 1) }
                TextButton(onClick = onClear, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp), modifier = Modifier.height(32.dp)) { Text(pl.selNone, fontSize = 13.sp, color = p.text, maxLines = 1) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val on = count > 0
                val alpha = if (on) 1f else 0.35f
                Box(Modifier.weight(1f).height(44.dp).clip(shape).background(p.trailingBg).then(if (on) Modifier.clickableScale(pressed = 0.94f, onClick = onFav) else Modifier), contentAlignment = Alignment.Center) {
                    Icon(AppIcons.Heart, pl.addFav, tint = p.accent.copy(alpha = alpha), modifier = Modifier.size(24.dp))
                }
                Box(Modifier.weight(1f).height(44.dp).clip(shape).background(p.trailingBg).then(if (on) Modifier.clickableScale(pressed = 0.94f, onClick = onList) else Modifier), contentAlignment = Alignment.Center) {
                    Icon(if (kind == 1) AppIcons.Collections else AppIcons.PlaylistMusic, if (kind == 1) pl.addToCollection else pl.addToPlaylist, tint = p.text.copy(alpha = alpha), modifier = Modifier.size(24.dp))
                }
                Box(Modifier.weight(1f).height(44.dp).clip(shape).background(p.trailingBg).then(if (on) Modifier.clickableScale(pressed = 0.94f, onClick = onDelete) else Modifier), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Delete, pl.removeSel, tint = red.copy(alpha = alpha), modifier = Modifier.size(24.dp))
                }
            }
        }
    }
}

/** Adds the chosen items to a list and reports the result. */
internal fun addChosen(ctx: android.content.Context, pl: PlayerStr, kind: Int, chosen: List<MItem>, l: MList) {
    val n = MediaLib.addItems(kind, l.id, chosen)
    toastMsg(ctx, if (n > 0) pl.addedTo(n, listTitle(pl, l)) else pl.alreadyIn(listTitle(pl, l)))
}

// ------------------------------------------------------------------ queue (audio / video)

@Composable
internal fun MiniBar() {
    val p = LocalPalette.current
    val cur = AudioEngine.current ?: return
    val meta = MediaMeta.cached(cur.key)
    AppCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(meta?.title ?: cur.name, color = p.text, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            RoundIcon(AppIcons.SkipPrevious, "", p.text) { AudioEngine.previous() }
            RoundIcon(if (AudioEngine.playing) AppIcons.Pause else Icons.Default.PlayArrow, "", p.accent) { AudioEngine.toggle() }
            RoundIcon(AppIcons.SkipNext, "", p.text) { AudioEngine.next() }
        }
    }
}

// ------------------------------------------------------------------ folders

@Composable
internal fun ViewRow(kind: Int, item: MItem) {
    val p = LocalPalette.current
    val ctx = LocalContext.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (kind == 1) {
            Thumb(item, Modifier.size(44.dp).clip(RoundedCornerShape(IconRadius)))
            Text(item.name, color = p.text, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(start = 10.dp))
        } else {
            val meta by produceState<MMeta?>(MediaMeta.cached(item.key), item.key) {
                if (value == null) value = withContext(Dispatchers.IO) { MediaMeta.load(ctx, item, kind == 3, 96) }
            }
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(IconRadius)).background(p.brush), contentAlignment = Alignment.Center) {
                val art = meta?.art
                if (art != null) Image(art, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Icon(if (kind == 2) AppIcons.MusicNote else AppIcons.Videocam, null, tint = p.onGrad, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(meta?.title ?: item.name, color = p.text, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val sub = meta?.artist ?: if (item.size > 0) sizeText(item.size) else ""
                if (sub.isNotEmpty()) Text(sub, color = p.muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
