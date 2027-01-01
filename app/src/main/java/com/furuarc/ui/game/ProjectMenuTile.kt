package com.furuarc.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.Text
import com.furuarc.ui.theme.cardClickable
import com.furuarc.ui.theme.LocalPalette

/** Tile of the Create Project menu: a small gradient icon with the title under it, on a card with the blossom flowers. */
@Composable
fun ProjectMenuTile(icon: ImageVector, title: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    // the flowers are the app's own blossom decoration (same art as the background and the other cards), small here
    AppCard(modifier, deco = true, decoScale = 0.6f) {
        Box(Modifier.fillMaxWidth().cardClickable(onClick)) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(p.brush), contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = p.onGrad, modifier = Modifier.size(28.dp))
                }
                Text(title, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, color = p.text, textAlign = TextAlign.Center, modifier = Modifier.height(40.dp))
            }
        }
    }
}
