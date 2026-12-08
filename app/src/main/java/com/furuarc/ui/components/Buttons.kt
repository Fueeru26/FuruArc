package com.furuarc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.pressScale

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
