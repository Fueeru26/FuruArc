package com.furuarc.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.LocalStr
import com.furuarc.ui.theme.RowPanel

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
