package com.furuarc.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.common.formatBytes
import com.furuarc.core.common.formatDuration
import com.furuarc.engine.Summary
import com.furuarc.engine.UiState
import com.furuarc.i18n.x
import com.furuarc.ui.theme.BlossomCard
import com.furuarc.ui.theme.BlossomHeader
import com.furuarc.ui.theme.BlossomMenuRow
import com.furuarc.ui.theme.HeaderState
import com.furuarc.ui.theme.LabelSection
import com.furuarc.ui.theme.LocalCardSource
import com.furuarc.ui.theme.LocalNativeInput
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.LocalStr
import com.furuarc.ui.theme.Qanelas
import com.furuarc.ui.theme.RowPanel
import com.furuarc.ui.theme.cardClickable
import com.furuarc.ui.theme.clickableScale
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

/** 64dp-tall title bar: 24dp back icon aligned with the content edge, 22sp title. */
@Composable
fun ScreenHeader(title: String, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null, fixed: Boolean = false) {
    val p = LocalPalette.current
    val s = LocalStr.current
    // the header shrinks while the user scrolls down (see HeaderScrollConnection)
    val shrink by androidx.compose.animation.core.animateFloatAsState(if (HeaderState.collapsed && !fixed) 1f else 0f)
    Row(
        Modifier.fillMaxWidth().height((64f - 18f * shrink).dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            // 48dp touch area, but only 24dp occupies the layout so the icon aligns with the content edge
            modifier = Modifier.layout { m, c ->
                val inset = 12.dp.roundToPx()
                val pl = m.measure(c)
                layout(pl.width - 2 * inset, pl.height) { pl.place(-inset, 0) }
            },
        ) {
            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = s.back, tint = p.text)
        }
        Spacer(Modifier.width(16.dp))
        Text(title, fontSize = (22f - 4f * shrink).sp, fontWeight = FontWeight.SemiBold, color = p.text, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        if (trailing != null) trailing()
    }
}

/** Main tab title (no back button): accented, same height as [ScreenHeader]. */
@Composable
fun HomeHeader(title: String) {
    val p = LocalPalette.current
    if (com.furuarc.ui.theme.AppStyle.ui == com.furuarc.ui.theme.UiStyle.BLOSSOM) {
        BlossomHeader(title)
        return
    }
    Box(Modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.CenterStart) {
        val dark = p.background.luminance() < 0.5f
        Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = if (dark) Color.White else p.accent)
    }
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
fun SegmentedChips(items: List<String>, selected: Int, onSelect: (Int) -> Unit) = SegmentedChips(items, selected, 16.sp, onSelect)

@Composable
fun SegmentedChips(items: List<String>, selected: Int, fontSize: androidx.compose.ui.unit.TextUnit, onSelect: (Int) -> Unit) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEachIndexed { i, label ->
            val sel = i == selected
            Box(
                Modifier
                    .weight(1f)
                    .height(44.dp)
                    .buttonShadow(ControlRadius - 4.dp)
                    .clip(RoundedCornerShape(ControlRadius - 4.dp))
                    .background(if (sel) p.brush else p.softBrush)
                    .clickableScale(pressed = 0.94f) { onSelect(i) },
                contentAlignment = Alignment.Center,
            ) {
                OneLineText(
                    label,
                    fontSize = fontSize,
                    fontWeight = FontWeight.SemiBold,
                    color = if (sel) p.onGrad else p.text,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }
        }
    }
}

/** Dropdown choice: field-styled box that opens a list menu. [options] = (id, label). */
@Composable
fun AppDropdown(label: String, value: String, options: List<Pair<String, String>>, enabled: Boolean = true, showLabel: Boolean = true, onSelect: (String) -> Unit) {
    val p = LocalPalette.current
    var open by remember { mutableStateOf(false) }
    val shown = options.firstOrNull { it.first == value }?.second ?: value
    val anchorW = remember { mutableStateOf(0.dp) }
    Box(Modifier.fillMaxWidth().trackWidth(anchorW)) {
        Surface(
            shape = RoundedCornerShape(CardRadius), color = p.field,
            border = BorderStroke(1.dp, p.fieldBorder),
            modifier = Modifier.fillMaxWidth().clickableScale(enabled = enabled, pressed = 0.98f) { open = true },
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = if (showLabel) 10.dp else 0.dp).heightIn(min = if (showLabel) 0.dp else 52.dp), verticalArrangement = Arrangement.Center) {
                if (showLabel) Text(label, color = p.muted, fontSize = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (shown.isEmpty()) "-" else shown, color = p.text, fontSize = 16.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
                    )
                    Text("▾", color = p.muted, fontSize = 16.sp)
                }
            }
        }
        FieldDropdownMenu(expanded = open, anchorWidth = anchorW.value, onDismiss = { open = false }) {
            options.forEach { (id, lbl) ->
                DropdownOption(lbl, id == value) { open = false; onSelect(id) }
            }
        }
    }
}

/** File name field: the [ext] extension part stays fixed on the right and cannot be edited/deleted. */
@Composable
fun FileNameField(base: String, ext: String, label: String, onChange: (String) -> Unit) {
    val p = LocalPalette.current
    AppTextField(
        value = base,
        onValueChange = { onChange(it.filter { c -> c !in "/\\:*?\"<>|" && c != '\n' }) },
        label = label,
        mono = true,
        trailing = { Text(ext, color = p.muted, fontFamily = FontFamily.Monospace, fontSize = 16.sp, modifier = Modifier.padding(end = 12.dp)) },
    )
}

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

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    mono: Boolean = false,
    number: Boolean = false,
    multiline: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
    password: Boolean = false,
) {
    // "Raw text input" (System Settings): Android EditText, so a held delete key keeps deleting
    if (LocalNativeInput.current && !password) {
        NativeTextField(value, onValueChange, label, mono, number, multiline, trailing)
        return
    }
    val p = LocalPalette.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = !multiline,
        maxLines = if (multiline) 8 else 1,
        trailingIcon = trailing,
        shape = RoundedCornerShape(ControlRadius),
        textStyle = TextStyle(
            fontFamily = if (mono) FontFamily.Monospace else Qanelas,
            fontSize = 16.sp,
        ),
        visualTransformation = if (password) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (number) KeyboardType.Number else KeyboardType.Text),
        colors = TextFieldDefaults.outlinedTextFieldColors(
            textColor = p.text,
            backgroundColor = p.field,
            cursorColor = p.accent,
            focusedBorderColor = p.accent,
            unfocusedBorderColor = p.fieldBorder,
            focusedLabelColor = p.accent,
            unfocusedLabelColor = p.muted,
        ),
        modifier = Modifier.fillMaxWidth().reportFocus(),
    )
}

/**
 * Single-line text for buttons: if too long, the font size is reduced gradually (min 10sp)
 * until it fits, so the text never wraps to a second line or gets cut off.
 */
@Composable
fun OneLineText(
    text: String,
    fontSize: TextUnit = 16.sp,
    fontWeight: FontWeight? = null,
    color: Color = Color.Unspecified,
    modifier: Modifier = Modifier,
) {
    var size by remember(text, fontSize) { mutableStateOf(fontSize.value) }
    Text(
        text,
        fontSize = size.sp,
        fontWeight = fontWeight,
        color = color,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
        textAlign = TextAlign.Center,
        modifier = modifier,
        onTextLayout = { r -> if (r.didOverflowWidth && size > 10f) size -= 0.5f },
    )
}

@Composable
fun PrimaryButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    val src = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = src,
        shape = RoundedCornerShape(ControlRadius),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = Color.Transparent,
            contentColor = p.onGrad,
            disabledBackgroundColor = Color.Transparent,
            disabledContentColor = p.disabledFg,
        ),
        elevation = ButtonDefaults.elevation(0.dp, 0.dp, 0.dp),
        modifier = Modifier.fillMaxWidth().height(44.dp).pressScale(src, 0.95f)
            .buttonShadow(ControlRadius, enabled)
            .clip(RoundedCornerShape(ControlRadius)).background(if (enabled) p.brush else androidx.compose.ui.graphics.SolidColor(p.disabledBg)),
    ) {
        OneLineText(text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit) = SecondaryButton(text, true, onClick)

@Composable
fun SecondaryButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    val src = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = src,
        shape = RoundedCornerShape(ControlRadius),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = Color.Transparent,
            contentColor = p.text,
            disabledBackgroundColor = Color.Transparent,
            disabledContentColor = p.disabledFg,
        ),
        elevation = ButtonDefaults.elevation(0.dp, 0.dp, 0.dp),
        modifier = Modifier.fillMaxWidth().height(44.dp).pressScale(src, 0.95f)
            .buttonShadow(ControlRadius, enabled)
            .clip(RoundedCornerShape(ControlRadius)).background(if (enabled) p.softBrush else androidx.compose.ui.graphics.SolidColor(p.disabledBg)),
    ) {
        OneLineText(text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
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

/**
 * Sort icon button: opens a small menu with [options]; the chosen one is marked with the accent colour.
 * Placed in the header, to the left of the search icon.
 */
@Composable
fun SortMenuButton(options: List<String>, selected: Int, modifier: Modifier = Modifier, compact: Boolean = false, onSelect: (Int) -> Unit) {
    val p = LocalPalette.current
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        if (compact) Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(20.dp)).clickableScale(pressed = 0.88f) { open = true },
            contentAlignment = Alignment.Center,
        ) { Icon(AppIcons.Sort, null, tint = if (open) p.accent else p.text, modifier = Modifier.size(24.dp)) }
        else IconButton(onClick = { open = true }) { Icon(AppIcons.Sort, null, tint = if (open) p.accent else p.text) }
        FieldDropdownMenu(expanded = open, anchorWidth = 0.dp, onDismiss = { open = false }, labelStyle = true) {
            options.forEachIndexed { i, label -> DropdownOption(label, i == selected) { open = false; onSelect(i) } }
        }
    }
}

/** General confirmation dialog. */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    yes: String,
    no: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val p = LocalPalette.current
    AppAlert(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold, color = p.text) },
        text = { Text(message, color = p.muted) },
        confirmButton = {
            TextButton(onClick = onConfirm) { OneLineText(yes, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = p.accent) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { OneLineText(no, fontSize = 14.sp, color = p.text) }
        },
    )
}

/**
 * Alert window used by every dialog with a title, text and buttons: same border and shadow as a label background
 * (see [RowPanel]); the width follows the screen, the height follows the content.
 */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun AppAlert(
    onDismissRequest: () -> Unit,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    confirmButton: (@Composable () -> Unit)? = null,
    dismissButton: (@Composable () -> Unit)? = null,
    buttons: (@Composable () -> Unit)? = null,
) {
    val p = LocalPalette.current
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismissRequest, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        RowPanel(Modifier.fillMaxWidth().padding(16.dp)) {
            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material.LocalContentColor provides p.text) {
                Column(Modifier.padding(start = 20.dp, end = 12.dp, top = 20.dp, bottom = 10.dp)) {
                    title?.let { t -> Box(Modifier.padding(end = 8.dp, bottom = 8.dp)) { t() } }
                    text?.let { t -> Box(Modifier.padding(end = 8.dp).weight(1f, fill = false).then(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()))) { t() } }
                    if (buttons != null) buttons()
                    else Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        dismissButton?.invoke()
                        confirmButton?.invoke()
                    }
                }
            }
        }
    }
}

/** Confirmation dialog while a process is running. */
@Composable
fun CancelDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val s = LocalStr.current
    ConfirmDialog(s.cancelTitle, s.cancelMessage, s.cancelYes, s.cancelNo, onConfirm, onDismiss)
}

/**
 * Group title for a page with several parts: accent text in the middle with a line on the left and right (the "Translation Area" label).
 * Used above each group of cards or settings.
 */
@Composable
fun GroupTitle(text: String, top: androidx.compose.ui.unit.Dp = 8.dp) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth().padding(top = top), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).height(2.dp).background(p.accent))
        Text(
            text, color = p.accent, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(horizontal = 14.dp),
        )
        Box(Modifier.weight(1f).height(2.dp).background(p.accent))
    }
}

/** A part of a lazy page on its own label background (one item); [title] = centered title with lines. */
fun androidx.compose.foundation.lazy.LazyListScope.panel(title: String?, content: @Composable ColumnScope.() -> Unit) {
    item { LabelSection(title, content = content) }
}

/** A list on a label background with 50 items per page; the page navigation shows only when there are more than [perPage] items. */
@Composable
fun <T> PagedPanel(title: String?, list: List<T>, perPage: Int = 50, resetKey: Any? = null, content: @Composable ColumnScope.(T) -> Unit) {
    var page by androidx.compose.runtime.remember(resetKey) { androidx.compose.runtime.mutableStateOf(0) }
    val n = maxOf(1, (list.size + perPage - 1) / perPage)
    val cur = page.coerceIn(0, n - 1)
    LabelSection(title) {
        if (list.size > perPage) PageNav(cur, n, { page = it })
        list.drop(cur * perPage).take(perPage).forEach { content(it) }
        if (list.size > perPage) PageNav(cur, n, { page = it })
    }
}

/** Section title (above a toggle/choice), equivalent to the Quality/Volume label style. */
@Composable
fun SectionLabel(text: String) {
    Text(text, color = LocalPalette.current.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
}

/** Text length (characters) from which a description is collapsed into "View details (?)". */
const val DETAIL_MIN_CHARS = 90

/**
 * "View details (?)" text (underlined, theme accent color, same size as the description).
 * Tap -> a window containing [text] without buttons; tap anywhere to close.
 */
@Composable
fun DetailLink(text: String, fontSize: androidx.compose.ui.unit.TextUnit = 13.sp, lineHeight: androidx.compose.ui.unit.TextUnit = 19.sp, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val id = com.furuarc.ui.theme.LocalLang.current == com.furuarc.settings.Lang.ID
    var open by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    Text(
        if (id) "Lihat detail (?)" else "See details (?)",
        color = p.accent, fontSize = fontSize, lineHeight = lineHeight,
        textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
        modifier = modifier.clickable { open = true },
    )
    if (open) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { open = false }) {
            RowPanel(Modifier.fillMaxWidth().padding(12.dp).clickable { open = false }) {
                Text(text, color = p.text, fontSize = 14.sp, lineHeight = 21.sp, modifier = Modifier.padding(16.dp))
            }
        }
    }
}

/** Long description that gets collapsed: [DetailLink]. */
@Composable
fun DetailHint(text: String) = DetailLink(text, 13.sp, 19.sp)


/** Dialog title with spacing to the content below it (built inside the title slot so the spacing is exact). */
@Composable
fun DlgTitle(text: String) {
    val p = LocalPalette.current
    Column {
        Text(text, fontWeight = FontWeight.Bold, color = p.text)
        Spacer(Modifier.height(14.dp))
    }
}


/** Wide dialog window (follows the screen width) with title, content, and button row; its size adapts to the content. */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun AppDialog(title: String, onDismiss: () -> Unit, buttons: @Composable RowScope.() -> Unit, content: @Composable ColumnScope.() -> Unit) =
    AppDialogW(title, onDismiss, 12.dp, buttons, content)

/** Same as [AppDialog] with a custom horizontal margin [hPad] (smaller = wider window). */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun AppDialogW(title: String, onDismiss: () -> Unit, hPad: androidx.compose.ui.unit.Dp, buttons: @Composable RowScope.() -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalPalette.current
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        RowPanel(Modifier.fillMaxWidth().padding(horizontal = hPad, vertical = 24.dp)) {
            Column(Modifier.clearFocusOnOutsideTap().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = p.text)
                content()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically, content = buttons)
            }
        }
    }
}

/** Page navigation: ‹  Page x / y  ›. The center text can be tapped to open the "Go to page" dialog. [page] is 0-based. */
@Composable
fun PageNav(page: Int, pages: Int, onPage: (Int) -> Unit, modifier: Modifier = Modifier.fillMaxWidth()) {
    val p = LocalPalette.current
    val lang = com.furuarc.ui.theme.LocalLang.current
    var dlg by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    val word = when (lang) {
        com.furuarc.settings.Lang.ID -> "Halaman"
        com.furuarc.settings.Lang.JA -> "ページ"
        com.furuarc.settings.Lang.ZH -> "第"
        com.furuarc.settings.Lang.KO -> "페이지"
        else -> "Page"
    }
    val label = if (lang == com.furuarc.settings.Lang.ZH) "第 ${page + 1} / $pages 页" else "$word ${page + 1} / $pages"
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { SecondaryButton("‹", page > 0) { onPage(page - 1) } }
        Box(
            Modifier.weight(2f).clip(RoundedCornerShape(8.dp)).clickable { text = (page + 1).toString(); dlg = true }.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) { Text(label, color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, textAlign = TextAlign.Center, maxLines = 1) }
        Box(Modifier.weight(1f)) { SecondaryButton("›", page < pages - 1) { onPage(page + 1) } }
    }
    if (dlg) {
        val title = when (lang) {
            com.furuarc.settings.Lang.ID -> "Pergi ke halaman"
            com.furuarc.settings.Lang.JA -> "ページへ移動"
            com.furuarc.settings.Lang.ZH -> "转到页面"
            com.furuarc.settings.Lang.KO -> "페이지로 이동"
            else -> "Go to page"
        }
        val go = when (lang) {
            com.furuarc.settings.Lang.ID -> "Pergi"
            com.furuarc.settings.Lang.JA -> "移動"
            com.furuarc.settings.Lang.ZH -> "转到"
            com.furuarc.settings.Lang.KO -> "이동"
            else -> "Go"
        }
        val cancel = when (lang) {
            com.furuarc.settings.Lang.ID -> "Batal"
            com.furuarc.settings.Lang.JA -> "キャンセル"
            com.furuarc.settings.Lang.ZH -> "取消"
            com.furuarc.settings.Lang.KO -> "취소"
            else -> "Cancel"
        }
        val target = text.toIntOrNull()
        val doGo = {
            val n = text.toIntOrNull()
            if (n != null) { onPage((n - 1).coerceIn(0, pages - 1)); dlg = false }
        }
        androidx.compose.ui.window.Dialog(onDismissRequest = { dlg = false }) {
            RowPanel(Modifier.padding(12.dp)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = p.text)
                    AppTextField(text, { s -> text = s.filter { it.isDigit() }.take(6) }, "1 – $pages", number = true)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material.TextButton(onClick = { dlg = false }) { Text(cancel, color = p.text, fontSize = 14.sp) }
                        androidx.compose.material.TextButton(enabled = target != null, onClick = { doGo() }) {
                            Text(go, color = if (target != null) p.accent else p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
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
