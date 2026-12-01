package com.furuarc.ui.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.game.GameLibrary
import com.furuarc.core.game.GameSession
import com.furuarc.i18n.gameStr
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.BusyBar
import com.furuarc.ui.components.MenuCard
import com.furuarc.ui.components.ScreenGap
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.SecondaryButton
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.rememberScrollState
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette

/** Single game page: 4 menus (Audio, Images, Video, Text) then the game info card. */
@Composable
fun GameScreen(onAudio: () -> Unit, onImage: () -> Unit, onVideo: () -> Unit, onText: () -> Unit, onBack: () -> Unit) {
    val g = gameStr(LocalLang.current)
    val p = LocalPalette.current
    val e = GameSession.entry
    val idx = GameSession.index
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        ScreenHeader(e?.name ?: "", onBack, trailing = {
            IconButton(onClick = { GameSession.reload() }) { Icon(Icons.Default.Refresh, g.retry, tint = p.text) }
        })
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(ScreenGap)) {
            if (GameSession.loading) {
                Text(g.scanning, color = p.muted)
                BusyBar()
            }
            val err = GameSession.error
            if (err != null) {
                Text(g.loadFail(err), color = Color(0xFFE57373))
                SecondaryButton(g.retry) { GameSession.reload() }
            }
            if (GameSession.updating) {
                Text(g.updating, color = p.muted, fontSize = 13.sp)
                BusyBar()
            }
            GameSession.arcProgress?.let { ap ->
                Text(g.arcScanning(ap.first, ap.second, ap.third), color = p.muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                BusyBar()
            }
            if (idx != null) {
                MenuCard(AppIcons.MusicNote, g.menuAudio, g.count(idx.audio.size), onAudio)
                MenuCard(AppIcons.Image, g.menuImage, g.count(idx.images.size), onImage)
                MenuCard(AppIcons.Videocam, g.menuVideo, g.count(idx.videos.size), onVideo)
                MenuCard(AppIcons.Description, g.menuText, GameSession.texts?.let { g.count(it.size) } ?: g.scanning, onText)
                val bad = idx.arcs.filter { it.error != null }
                AppCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                        val f = if (e != null) GameLibrary.displayCover(e) else null
                        Box(Modifier.width(96.dp).aspectRatio(0.7f).clip(RoundedCornerShape(10.dp)).background(p.iconBg), contentAlignment = Alignment.Center) {
                            if (f != null) FileImage(f, Modifier.fillMaxSize()) else Icon(AppIcons.Library, null, tint = p.muted, modifier = Modifier.size(32.dp))
                        }
                        Column(Modifier.weight(1f).padding(start = 16.dp)) {
                            Text(g.infoEngine, color = p.text, fontSize = 15.sp)
                            Text(idx.engine.ifEmpty { g.infoUnknown }, color = p.accent, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(12.dp))
                            Text(g.infoFiles(idx.files), color = p.text, fontSize = 14.sp, lineHeight = 22.sp)
                            Text(g.infoArcOk(idx.arcs.size - bad.size), color = p.text, fontSize = 14.sp, lineHeight = 22.sp)
                            Text(g.infoArcBad(bad.size), color = p.text, fontSize = 14.sp, lineHeight = 22.sp)
                            val totalMedia = idx.audio.size + idx.images.size + idx.videos.size
                            val staticBad = if (idx.key == null) (idx.audio + idx.images).count { it.enc && !GameSession.failed.containsKey(it.id) } else 0
                            val badMedia = minOf(totalMedia, GameSession.failed.size + staticBad)
                            Text(g.infoMedia(totalMedia - badMedia), color = p.text, fontSize = 14.sp, lineHeight = 22.sp)
                            Text(g.infoMediaBad(badMedia), color = p.text, fontSize = 14.sp, lineHeight = 22.sp)
                        }
                    }
                }
                bad.take(5).forEach { Text(it.path.substringAfterLast('/') + ": " + it.error, color = Color(0xFFE57373), fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                val hasEnc = idx.audio.any { it.enc } || idx.images.any { it.enc }
                if (hasEnc) Text(if (idx.key != null) g.encNote else g.noKey, color = p.muted, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

// ------------------------------------------------------------------ common list parts
