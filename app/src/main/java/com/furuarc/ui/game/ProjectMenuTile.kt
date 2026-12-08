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

/** Square tile of the Create Project menu: a big gradient icon with the title under it, no description. */
@Composable
fun ProjectMenuTile(icon: ImageVector, title: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    AppCard(modifier) {
        Column(
            Modifier.fillMaxWidth().cardClickable(onClick).padding(horizontal = 8.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(Modifier.size(72.dp).clip(RoundedCornerShape(20.dp)).background(p.brush), contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, tint = p.onGrad, modifier = Modifier.size(40.dp))
            }
            Text(title, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, color = p.text, textAlign = TextAlign.Center, modifier = Modifier.height(40.dp))
        }
    }
}
