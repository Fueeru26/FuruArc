package com.furuarc.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.ui.theme.LocalNativeInput
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.Qanelas
import com.furuarc.ui.theme.clickableScale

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
