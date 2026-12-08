package com.furuarc.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.common.formatBytes
import com.furuarc.core.common.formatDuration
import com.furuarc.engine.UiState
import com.furuarc.i18n.x
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.LocalStr

/** Indeterminate progress indicator with a caption below it. */
@Composable
fun BusyBar() {
    val p = LocalPalette.current
    val x = LocalStr.current.x
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        LinearProgressIndicator(Modifier.fillMaxWidth(), color = p.accent)
        Text(x.processing, color = p.muted, fontSize = 13.sp)
    }
}

/** Thin accent-coloured bar without a caption: indeterminate when [progress] is null, otherwise 0..1. */
@Composable
fun AccentBar(progress: Float? = null) {
    val p = LocalPalette.current
    if (progress == null) LinearProgressIndicator(Modifier.fillMaxWidth(), color = p.accent)
    else LinearProgressIndicator(progress, Modifier.fillMaxWidth(), color = p.accent)
}

/** Progress bar + "Processing … NN%" + size/estimated remaining time + the file currently being processed. */
@Composable
fun ProgressBlock(s: UiState) {
    val p = LocalPalette.current
    val str = LocalStr.current
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LinearProgressIndicator(
            progress = s.progress,
            color = p.accent,
            backgroundColor = p.trailingBg,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (s.running) str.processing else str.finished,
                fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.muted, modifier = Modifier.weight(1f),
            )
            Text(
                "${(s.progress * 100).toInt().coerceIn(0, 100)}%",
                fontSize = 13.sp, fontWeight = FontWeight.Bold, color = p.accent,
            )
        }
        if (s.running && s.totalBytes > 0) {
            var line = str.bytesProgress(formatBytes(s.doneBytes), formatBytes(s.totalBytes))
            if (s.etaSec >= 0) line += " · " + str.etaLeft(formatDuration(s.etaSec))
            Text(line, fontSize = 12.sp, color = p.muted)
        }
        if (s.current.isNotEmpty()) {
            Text(s.current, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp, color = p.text)
        }
    }
}
