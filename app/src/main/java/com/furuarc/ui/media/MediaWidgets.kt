package com.furuarc.ui.media

// ======================= Media Asset Converter menu =======================

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Checkbox
import androidx.compose.material.CheckboxDefaults
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.media.MediaPresets
import com.furuarc.i18n.MediaStr
import com.furuarc.jobs.MediaItem
import com.furuarc.ui.components.AppAlert
import com.furuarc.ui.components.AppDropdown
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.DetailHint
import com.furuarc.ui.components.DlgTitle
import com.furuarc.ui.components.PrimaryButton
import com.furuarc.ui.components.SecondaryButton
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.components.Text
import com.furuarc.ui.theme.LabelSection
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.tools.ErrColor
import com.furuarc.ui.tools.Hint
import kotlin.math.roundToInt

internal fun digits(s: String, max: Int): String = s.filter { it.isDigit() }.take(max)

internal fun extOf(name: String): String = name.substringAfterLast('.', "").lowercase()

internal fun fmtDuration(sec: Long): String {
    val h = sec / 3600
    val mi = (sec % 3600) / 60
    val se = sec % 60
    return if (h > 0) "%d:%02d:%02d".format(h, mi, se) else "%02d:%02d".format(mi, se)
}

/** Compress settings. [mode] 0 = Quality (slider [pct]), 1 = Size ([kb]). [onlyOver] = only files > [thrKb] KB are compressed. */
internal class Comp(val mode: Int, val pct: Int, val kb: Long, val onlyOver: Boolean, val thrKb: Long) {
    /** (target size in bytes or 0, quality percent) for a file of size [size]. */
    fun forItem(size: Long): Pair<Long, Int> {
        if (onlyOver && size <= thrKb * 1024L) return Pair(0L, 100)
        if (mode == 0) return Pair(0L, pct)
        val t = kb * 1024L
        return Pair(if (kb > 0L && size > 0L && t < size) t else 0L, 100)
    }
}

internal fun estimateBytes(items: List<MediaItem>, c: Comp, ratio: (MediaItem, Int) -> Double): Long =
    items.sumOf { it ->
        val (t, q) = c.forItem(it.size)
        if (t > 0L) minOf(it.size, t) else (it.size * ratio(it, q)).toLong()
    }

/** True if the entered size (KB) exceeds the size of all source files (nothing can be compressed to that size). */
internal fun sizeOverSource(kbText: String, items: List<MediaItem>): Boolean {
    val kb = kbText.toLongOrNull() ?: return false
    if (items.isEmpty()) return false
    return kb * 1024L > items.maxOf { it.size }
}

@Composable
internal fun RedText(text: String) {
    Text(text, color = ErrColor, fontSize = 13.sp, lineHeight = 18.sp)
}

private fun sliderValueAt(x: Float, width: Float, thumb: Float, min: Int, max: Int): Int {
    val travel = (width - thumb).coerceAtLeast(1f)
    val f = ((x - thumb / 2f) / travel).coerceIn(0f, 1f)
    return (min + f * (max - min)).roundToInt()
}

/** Per-1% percent slider: label on the left, value on the right, thick rounded track, white thumb with an accent-colored border. */
@Composable
internal fun PercentSlider(label: String, value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    val p = LocalPalette.current
    val cb by rememberUpdatedState(onChange)
    val thumb = 30.dp
    val trackH = 24.dp
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = p.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text("$value%", color = p.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .height(40.dp)
                .pointerInput(min, max) {
                    detectTapGestures { o -> cb(sliderValueAt(o.x, size.width.toFloat(), thumb.toPx(), min, max)) }
                }
                .pointerInput(min, max) {
                    detectHorizontalDragGestures(
                        onDragStart = { o -> cb(sliderValueAt(o.x, size.width.toFloat(), thumb.toPx(), min, max)) },
                    ) { change, _ -> cb(sliderValueAt(change.position.x, size.width.toFloat(), thumb.toPx(), min, max)) }
                },
        ) {
            val frac = ((value - min).toFloat() / (max - min)).coerceIn(0f, 1f)
            val travel = maxWidth - thumb
            Box(Modifier.align(Alignment.CenterStart).fillMaxWidth().height(trackH).clip(RoundedCornerShape(trackH / 2)).background(p.outline))
            Box(Modifier.align(Alignment.CenterStart).width(thumb / 2 + travel * frac).height(trackH).clip(RoundedCornerShape(trackH / 2)).background(p.accent))
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = travel * frac)
                    .size(thumb)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(3.dp, p.accent, CircleShape),
            )
        }
    }
}

/** Checkbox with text on its right. */
@Composable
internal fun CheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth().clickable { onChange(!checked) }, verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = { onChange(it) }, colors = CheckboxDefaults.colors(checkedColor = p.accent))
        Text(label, color = p.text, fontSize = 15.sp, modifier = Modifier.padding(start = 4.dp))
    }
}

internal fun formatOptions(m: com.furuarc.i18n.MediaStr, formats: List<String>): List<Pair<String, String>> =
    listOf("0" to m.formatFollow) + formats.mapIndexed { i, f -> (i + 1).toString() to f }.sortedBy { it.second.lowercase() }

/** Format name for display: uppercase, except names that are genuinely mixed case (WebM, WebP). */
internal fun extLabel(e: String): String = when (e.lowercase()) {
    "webm" -> "WebM"
    "webp" -> "WebP"
    else -> e.uppercase()
}

/**
 * "Compress ..." section: Quality/Size toggle. Quality = slider 1..100 (default 100 = no compression) that lowers quality;
 * Size = Estimated size (KB) field that targets the output size. Folder mode: the option only compresses files above the KB limit.
 */
internal fun LazyListScope.compressBlock(
    m: com.furuarc.i18n.MediaStr,
    title: String,
    hint: String,
    mode: Int, onMode: (Int) -> Unit,
    pct: Int, onPct: (Int) -> Unit,
    kb: String, onKb: (String) -> Unit,
    unit: Int, onUnit: (Int) -> Unit,
    items: List<MediaItem>,
    isFolder: Boolean,
    onlyOver: Boolean, onOnlyOver: (Boolean) -> Unit,
    thr: String, onThr: (String) -> Unit,
) {
    litem {
    LabelSection(title) {
    run { SegmentedChips(m.compModes, mode, 14.sp) { onMode(it) } }
    if (mode == 0) {
        run { PercentSlider(m.compPercent, pct, 1, 100, onPct) }
    } else {
        val mult = if (unit == 1) 1024L else 1L
        val shown = if (kb.isEmpty()) "" else (kb.toLong() / mult).toString()
        run {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    AppTextField(
                        value = shown,
                        onValueChange = { v ->
                            val d = digits(v, 7)
                            onKb(if (d.isEmpty()) "" else (d.toLong() * mult).toString())
                        },
                        label = m.compSize, number = true,
                    )
                }
                Box(Modifier.weight(1f)) {
                    SegmentedChips(listOf("KB", "MB"), unit) { u ->
                        onUnit(u)
                        onKb(if (shown.isEmpty()) "" else (shown.toLong() * (if (u == 1) 1024L else 1L)).toString())
                    }
                }
            }
        }
        if (sizeOverSource(kb, items)) run { RedText(m.compOver) }
    }
    run { DetailHint(hint + " " + m.compHint) }
    if (isFolder) {
        run { CheckRow(m.onlyOver, onlyOver, onOnlyOver) }
        if (onlyOver) {
            run { AppTextField(value = thr, onValueChange = { onThr(digits(it, 9)) }, label = m.onlyOverKb, number = true) }
            run { DetailHint(m.onlyOverHint) }
        }
    }
    }
    }
}

// ======================= settings presets =======================

internal fun Map<String, String>.int(k: String, d: Int): Int = this[k]?.toIntOrNull() ?: d

internal fun Map<String, String>.str(k: String, d: String): String = this[k] ?: d

internal fun Map<String, String>.flag(k: String, d: Boolean): Boolean = this[k]?.let { it == "1" } ?: d

internal fun flagStr(b: Boolean): String = if (b) "1" else "0"

@Composable
private fun PresetBlock(
    kind: Int, m: MediaStr,
    builtins: List<Pair<String, Map<String, String>>>,
    snapshot: () -> Map<String, String>,
    restore: (Map<String, String>) -> Unit,
) {
    var ver by remember { mutableStateOf(0) }
    val users = remember(ver) { MediaPresets.list(kind) }
    val options = ArrayList<Pair<String, String>>()
    builtins.forEachIndexed { i, b -> options.add(Pair("b:$i", m.presetBuiltin(b.first))) }
    for (u in users) options.add(Pair("u:" + u.first, if (u.first == MediaPresets.LAST) m.presetLast else u.first))
    var sel by remember { mutableStateOf("") }
    var naming by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AppDropdown(m.presetPick, sel, options) { sel = it }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f)) {
                SecondaryButton(m.presetApply, sel.isNotEmpty()) {
                    if (sel.startsWith("b:")) {
                        builtins.getOrNull(sel.substring(2).toIntOrNull() ?: -1)?.let { restore(it.second) }
                    } else if (sel.startsWith("u:")) {
                        val n = sel.substring(2)
                        users.firstOrNull { it.first == n }?.let { restore(MediaPresets.decode(it.second)) }
                    }
                }
            }
            Box(Modifier.weight(1f)) {
                SecondaryButton(m.presetDelete, sel.startsWith("u:") && sel != "u:" + MediaPresets.LAST) {
                    MediaPresets.delete(kind, sel.substring(2))
                    sel = ""
                    ver++
                }
            }
        }
        PrimaryButton(m.presetSave, true) { name = ""; naming = true }
        Hint(m.presetHint)
    }
    if (naming) {
        AppAlert(
            onDismissRequest = { naming = false },
            title = { DlgTitle(m.presetSave) },
            text = { AppTextField(value = name, onValueChange = { name = it.take(40) }, label = m.presetName) },
            confirmButton = {
                TextButton(onClick = {
                    val n = name.trim()
                    if (n.isNotEmpty() && n != MediaPresets.LAST) {
                        MediaPresets.save(kind, n, snapshot())
                        sel = "u:$n"
                        ver++
                        naming = false
                    }
                }) { Text(m.presetSaveBtn) }
            },
            dismissButton = { TextButton(onClick = { naming = false }) { Text(m.presetCancel) } },
        )
    }
}

internal fun LazyListScope.presetSection(
    sec: Sections, kind: Int, m: MediaStr,
    builtins: List<Pair<String, Map<String, String>>>,
    snapshot: () -> Map<String, String>,
    restore: (Map<String, String>) -> Unit,
) {
    section(sec, "preset", m.secPreset) {
        pitem { PresetBlock(kind, m, builtins, snapshot, restore) }
    }
}

// ======================= Audio Asset Converter =======================
