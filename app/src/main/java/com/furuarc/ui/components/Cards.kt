package com.furuarc.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.common.formatBytes
import com.furuarc.core.common.formatDuration
import com.furuarc.engine.Summary
import com.furuarc.engine.UiState
import com.furuarc.i18n.x
import com.furuarc.ui.theme.BlossomCard
import com.furuarc.ui.theme.BlossomMenuRow
import com.furuarc.ui.theme.LocalCardSource
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.LocalStr
import com.furuarc.ui.theme.cardClickable
import com.furuarc.ui.theme.glassShadow
import com.furuarc.ui.theme.pressScale
import com.furuarc.ui.theme.scrollJelly
import com.furuarc.ui.theme.staggeredEntrance

/** Card & button corners are small (following the cover cards in the reference design): 10dp, 8dp square icon, 16dp spacing between items. */
val CardRadius: androidx.compose.ui.unit.Dp get() = com.furuarc.ui.theme.AppStyle.cardRadius

val ControlRadius: androidx.compose.ui.unit.Dp get() = com.furuarc.ui.theme.AppStyle.controlRadius

val IconRadius: androidx.compose.ui.unit.Dp get() = com.furuarc.ui.theme.AppStyle.iconRadius

/** Spacing between items within one screen. */
val ScreenGap = 16.dp

/** Screen padding: 16dp left/right/bottom. The top is handled by [ScreenHeader] (64dp tall). */
val ScreenPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp)

/** Base card: theme-colored background, large corners, thin border. */
@Composable
fun AppCard(modifier: Modifier = Modifier, deco: Boolean = false, decoScale: Float = 1f, content: @Composable () -> Unit) {
    val p = LocalPalette.current
    val src = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val st = com.furuarc.ui.theme.AppStyle.ui
    if (st == com.furuarc.ui.theme.UiStyle.BLOSSOM) {
        BlossomCard(modifier.staggeredEntrance().scrollJelly().pressScale(src, 0.92f), src, deco, decoScale, content)
        return
    }
    val soft = st == com.furuarc.ui.theme.UiStyle.SOFT
    val classic = st == com.furuarc.ui.theme.UiStyle.CLASSIC
    Surface(
        shape = RoundedCornerShape(CardRadius),
        color = p.card,
        border = if (soft) null else BorderStroke(1.dp, p.cardBorder),
        // light mode: cards float a little above the tinted background; dark mode relies on the lighter card and its border
        elevation = if (p.dark) 0.dp else cardElevation(),
        modifier = modifier.staggeredEntrance().scrollJelly().pressScale(src, 0.92f).then(if (p.dark && cardElevation().value > 0f) Modifier.darkGlow(CardRadius) else Modifier),
    ) {
        androidx.compose.runtime.CompositionLocalProvider(LocalCardSource provides src) { content() }
    }
}

/** Card shadow depth: Classic and Soft styles cast a shadow in both modes (deeper in dark mode, where the background is almost black so the shadow stays visible). */
@Composable
fun cardElevation(): androidx.compose.ui.unit.Dp {
    val st = com.furuarc.ui.theme.AppStyle.ui
    val on = st == com.furuarc.ui.theme.UiStyle.SOFT || st == com.furuarc.ui.theme.UiStyle.CLASSIC
    return if (!on) 0.dp else if (LocalPalette.current.dark) 8.dp else 4.dp
}

/**
 * Light glow for dark mode (the mirror of the grey-black shadow of light mode): soft white rings fade out around the card and sit
 * a little lower, like a shadow made of light. Drawn with plain shapes, so it also works on Android 7 to 9 (no shadow layer needed).
 */
fun Modifier.darkGlow(radius: androidx.compose.ui.unit.Dp, reach: androidx.compose.ui.unit.Dp = 10.dp, strength: Float = 0.16f): Modifier =
    this.drawBehind {
        val steps = 10
        val stepPx = reach.toPx() / steps
        val dy = 2.dp.toPx()
        for (i in steps downTo 1) {
            val grow = stepPx * i
            val f = 1f - (i - 1) / steps.toFloat()
            drawRoundRect(
                color = Color.White.copy(alpha = strength * f * f / steps * 2.2f),
                topLeft = androidx.compose.ui.geometry.Offset(-grow, -grow + dy),
                size = androidx.compose.ui.geometry.Size(size.width + 2 * grow, size.height + 2 * grow),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius.toPx() + grow),
            )
        }
    }

/** Thin shadow of a button: a light grey-black shadow in light mode, a thin white glow in dark mode (like the card shadow, only smaller). */
@Composable
fun Modifier.buttonShadow(radius: androidx.compose.ui.unit.Dp, enabled: Boolean = true): Modifier =
    if (!enabled) this
    else if (LocalPalette.current.dark) this.darkGlow(radius, reach = 5.dp, strength = 0.12f)
    else this.shadow(2.dp, RoundedCornerShape(radius), clip = false)

/** Shadow for cards that are drawn by hand (cover cards): grey-black in light mode, a light glow in dark mode. Put it before the clip. */
@Composable
fun Modifier.cardShadow(radius: androidx.compose.ui.unit.Dp): Modifier {
    val e = cardElevation()
    return if (com.furuarc.ui.theme.AppStyle.ui == com.furuarc.ui.theme.UiStyle.BLOSSOM) this.glassShadow(radius, LocalPalette.current.dark)
    else if (e.value <= 0f) this
    else if (LocalPalette.current.dark) this.darkGlow(radius)
    else this.shadow(e, RoundedCornerShape(radius), clip = false)
}

@Composable
private fun IconBox(icon: ImageVector, soft: Boolean = false) {
    val p = LocalPalette.current
    Box(
        Modifier.size(40.dp).clip(RoundedCornerShape(IconRadius)).background(if (soft) p.softBrush else p.brush),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = if (soft) p.accent else p.onGrad, modifier = Modifier.size(24.dp))
    }
}

/** Picker card: icon, small label, large value, small button on the right. */
@Composable
fun PickerCard(
    icon: ImageVector,
    label: String,
    value: String?,
    trailingIcon: ImageVector,
    onClick: () -> Unit,
) {
    val p = LocalPalette.current
    val s = LocalStr.current
    AppCard(Modifier.fillMaxWidth()) {
        Row(
            Modifier.cardClickable(onClick).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBox(icon)
            Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
                Text(label, fontSize = 12.sp, lineHeight = 16.sp, color = p.muted)
                Text(
                    value ?: s.tapToSelect,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Medium,
                    color = p.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconBox(trailingIcon, soft = true)
        }
    }
}

val BadgeRed = Color(0xFFFF2D2D)

/** Menu card: 48dp rounded-square icon on the left, bold 16sp title + 14sp subtitle (no arrow). */
@Composable
fun MenuCard(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) = MenuCard(icon, title, subtitle, false, onClick)

/** Same as above; [badge] draws a small red dot at the top-right of the icon. */
@Composable
fun MenuCard(icon: ImageVector, title: String, subtitle: String, badge: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    if (com.furuarc.ui.theme.AppStyle.ui == com.furuarc.ui.theme.UiStyle.BLOSSOM) {
        BlossomMenuRow(icon, title, subtitle, badge, onClick)
        return
    }
    AppCard(Modifier.fillMaxWidth()) {
        Row(
            Modifier.cardClickable(onClick).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(IconRadius)).background(p.brush),
                contentAlignment = Alignment.Center,
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = p.onGrad, modifier = Modifier.size(24.dp))
                if (badge) Box(Modifier.align(Alignment.TopEnd).padding(top = 4.dp, end = 4.dp).size(10.dp).clip(androidx.compose.foundation.shape.CircleShape).background(BadgeRed))
            }
            Column(Modifier.weight(1f).padding(start = 20.dp)) {
                Text(title, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold, color = p.text)
                Text(subtitle, fontSize = 14.sp, lineHeight = 20.sp, color = p.muted)
            }
        }
    }
}

/** Wrapper card with a small label above its content. */
@Composable
fun SectionCard(label: String, content: @Composable () -> Unit) {
    val p = LocalPalette.current
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // same look as the title of a menu card
            SectionLabel(label)
            content()
        }
    }
}

@Composable
fun InfoCard(lines: List<Pair<String, String>>) {
    val p = LocalPalette.current
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            lines.forEach { line ->
                Row {
                    Text(line.first + ": ", color = p.muted)
                    Text(line.second, color = p.text, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** Result summary card + Open folder / Copy log buttons. */
@Composable
fun SummaryCard(
    sum: Summary,
    onOpenFolder: () -> Unit,
    onCopyLog: () -> Unit,
    onVerify: (() -> Unit)?,
    title: String? = null,
    okLabel: String? = null,
    onTranslate: (() -> Unit)? = null,
) {
    val p = LocalPalette.current
    val s = LocalStr.current
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                title ?: if (sum.pack) s.summaryPack else s.summaryUnpack,
                fontSize = 18.sp, fontWeight = FontWeight.Bold, color = p.accent,
            )
            val rows = ArrayList<Pair<String, String>>()
            if (sum.pack) {
                rows.add(Pair(s.infoFiles, sum.ok.toString()))
                if (sum.skipped > 0) rows.add(Pair(s.sumSkipped, sum.skipped.toString()))
            } else {
                rows.add(Pair(okLabel ?: s.sumOk, sum.ok.toString()))
                rows.add(Pair(s.sumFailed, sum.failed.toString()))
                rows.add(Pair(s.sumSkipped, sum.skipped.toString()))
            }
            rows.add(Pair(s.sumSize, formatBytes(sum.bytes)))
            rows.add(Pair(s.sumTime, formatDuration(sum.seconds.toLong())))
            rows.forEach { r ->
                Row {
                    Text(r.first + ": ", color = p.muted)
                    Text(r.second, color = p.text, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) { SecondaryButton(s.btnOpenFolder, onOpenFolder) }
                Box(Modifier.weight(1f)) { SecondaryButton(s.btnCopyLog, onCopyLog) }
            }
            if (onTranslate != null) SecondaryButton(s.x.btnTranslateText, onTranslate)
            if (onVerify != null) SecondaryButton(if (sum.pack) s.x.btnVerifyPack else s.btnVerify, onVerify)
        }
    }
}

/** Result / progress of "Check extraction result". */
@Composable
fun VerifyCard(st: UiState) {
    val p = LocalPalette.current
    val s = LocalStr.current
    val r = st.verifyResult
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (st.verifyPack) s.x.vPackTitle else s.vTitle, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = p.accent)
            if (st.verifying) {
                LinearProgressIndicator(
                    progress = if (st.verifyTotal == 0) 0f else st.verifyDone / st.verifyTotal.toFloat(),
                    color = p.accent,
                    backgroundColor = p.trailingBg,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(s.vChecking(st.verifyDone, st.verifyTotal), color = p.muted, fontSize = 13.sp)
            } else if (r != null) {
                val rows = ArrayList<Pair<String, String>>()
                if (st.verifyPack) {
                    val x = s.x
                    rows.add(Pair(x.vPackChecked, r.checked.toString()))
                    rows.add(Pair(x.vPackSizeOk, r.sizeOk.toString()))
                    rows.add(Pair(x.vPackSizeBad, r.sizeBad.toString()))
                    rows.add(Pair(x.vPackMissing, r.unreadable.toString()))
                    rows.add(Pair(x.vPackContent, r.sumOk.toString() + " / " + r.sumChecked))
                    rows.forEach { row ->
                        Row {
                            Text(row.first + ": ", color = p.muted, fontSize = 14.sp)
                            Text(row.second, color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    }
                    Text(
                        if (r.problems.isEmpty()) x.vPackAllOk else x.vPackProblems(r.problems.size),
                        color = if (r.problems.isEmpty()) p.accent else Color(0xFFE57373),
                        fontWeight = FontWeight.Bold,
                    )
                    r.problems.take(20).forEach { line -> Text(line, color = p.muted, fontSize = 12.sp) }
                    if (r.problems.size > 20) Text("… +${r.problems.size - 20}", color = p.muted, fontSize = 12.sp)
                    Text(x.vPackNote, color = p.muted, fontSize = 12.sp, lineHeight = 17.sp)
                } else {
                rows.add(Pair(s.vChecked, r.checked.toString()))
                rows.add(Pair(s.vSizeOk, r.sizeOk.toString()))
                rows.add(Pair(s.vSizeBadLbl, r.sizeBad.toString()))
                rows.add(Pair(s.vUnreadableLbl, r.unreadable.toString()))
                rows.add(Pair(s.vTotal, formatBytes(r.actualBytes) + " / " + formatBytes(r.expectedBytes)))
                rows.add(Pair(s.vAdler, if (r.sumChecked > 0) s.vAdlerFmt(r.sumOk, r.sumChecked) else s.vAdlerNA))
                rows.forEach { row ->
                    // long rows (total size, checksum): the value moves to a new line so it is not cut off
                    if (row.first == s.vTotal || row.first == s.vAdler) {
                        Column {
                            Text(row.first + ":", color = p.muted, fontSize = 14.sp)
                            Text(row.second, color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    } else Row {
                        Text(row.first + ": ", color = p.muted, fontSize = 14.sp)
                        Text(row.second, color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }
                val bad = r.sizeBad + r.unreadable + r.sumBad
                Text(
                    if (bad == 0) s.vAllOk else s.vProblems(bad),
                    color = if (bad == 0) p.accent else Color(0xFFE57373),
                    fontWeight = FontWeight.Bold,
                )
                if (r.sumBad > 0) Text(s.vXorHint, color = p.muted, fontSize = 12.sp)
                r.problems.take(20).forEach { line -> Text(line, color = p.muted, fontSize = 12.sp) }
                if (r.problems.size > 20) Text("… +${r.problems.size - 20}", color = p.muted, fontSize = 12.sp)
                }
            }
        }
    }
}

/** Bottom section content of the process screen: progress, summary, checks, then log. Used inside a LazyColumn. */
fun LazyListScope.processItems(
    s: UiState,
    onOpenFolder: () -> Unit,
    onCopyLog: () -> Unit,
    onVerify: (() -> Unit)?,
    summaryTitle: String? = null,
    okLabel: String? = null,
    onTranslate: (() -> Unit)? = null,
) {
    if (s.running || s.done) item(key = "progress") { ProgressBlock(s) }
    val sum = s.summary
    if (sum != null && s.done && !s.running) {
        item(key = "summary") {
            SummaryCard(sum, onOpenFolder, onCopyLog, if (s.verifying) null else onVerify, summaryTitle, okLabel, onTranslate)
        }
        if (s.verifying || s.verifyResult != null) item(key = "verify") { VerifyCard(s) }
    }
    items(s.log) { line -> Text(line, fontSize = 12.sp, color = LocalPalette.current.muted) }
}

/** Small illustration for empty lists: soft concentric circles with an icon and a few decorative dots. */
@Composable
fun EmptyArt(icon: ImageVector, size: androidx.compose.ui.unit.Dp = 112.dp) {
    val p = LocalPalette.current
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize().clip(androidx.compose.foundation.shape.CircleShape).background(p.accent.copy(alpha = 0.08f)))
        Box(Modifier.fillMaxSize(0.74f).clip(androidx.compose.foundation.shape.CircleShape).background(p.accent.copy(alpha = 0.14f)))
        Box(Modifier.fillMaxSize(0.48f).clip(androidx.compose.foundation.shape.CircleShape).background(p.iconBg), contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = null, tint = p.iconFg, modifier = Modifier.fillMaxSize(0.55f))
        }
        Box(Modifier.align(Alignment.TopEnd).padding(top = size * 0.08f, end = size * 0.12f).size(size * 0.09f).clip(androidx.compose.foundation.shape.CircleShape).background(p.accent.copy(alpha = 0.45f)))
        Box(Modifier.align(Alignment.BottomStart).padding(bottom = size * 0.14f, start = size * 0.06f).size(size * 0.06f).clip(androidx.compose.foundation.shape.CircleShape).background(p.accent.copy(alpha = 0.30f)))
        Box(Modifier.align(Alignment.TopStart).padding(top = size * 0.20f, start = size * 0.10f).size(size * 0.04f).clip(androidx.compose.foundation.shape.CircleShape).background(p.accent.copy(alpha = 0.55f)))
    }
}

/** Illustrated "nothing here" block used where a list is empty. */
@Composable
fun EmptyState(icon: ImageVector, text: String, modifier: Modifier = Modifier.fillMaxWidth()) {
    val p = LocalPalette.current
    Column(modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        EmptyArt(icon, 96.dp)
        Spacer(Modifier.height(8.dp))
        Text(text, color = p.muted, fontSize = 14.sp, lineHeight = 20.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}
