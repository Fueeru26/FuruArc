package com.furuarc.ui.rpgm

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Checkbox
import androidx.compose.material.CheckboxDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.furuarc.app.MainViewModel
import com.furuarc.engine.UiState
import com.furuarc.i18n.r
import com.furuarc.ui.common.copyToClipboard
import com.furuarc.ui.common.openFolder
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.CancelDialog
import com.furuarc.ui.components.PageNav
import com.furuarc.ui.components.PrimaryButton
import com.furuarc.ui.components.ScreenGap
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.SecondaryButton
import com.furuarc.ui.components.SectionLabel
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.processItems
import com.furuarc.ui.components.rememberLazyListState
import com.furuarc.ui.components.rememberScrollState
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.LocalStr

@Composable
internal fun ErrorCard(msg: String) {
    AppCard(Modifier.fillMaxWidth()) {
        Text(msg, color = Color(0xFFE57373), fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(18.dp))
    }
}

@Composable
internal fun WarnCard(msg: String) {
    AppCard(Modifier.fillMaxWidth()) {
        Text(msg, color = Color(0xFFFFB74D), fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(18.dp))
    }
}

/** Page navigation (50 columns per page). */
@Composable
internal fun PagerBar(page: Int, pages: Int, onPage: (Int) -> Unit) {
    PageNav(page, pages, onPage)
}

internal const val PER_PAGE = 10 // Value Editor

internal const val TR_PER_PAGE = 50 // Translation Editor

internal val AUTO_MINUTES = listOf(1, 2, 5) // draft autosave interval (minutes)

/** "Back up original save" checkbox (unchecked by default). */
@Composable
internal fun BackupCheck(checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    val p = LocalPalette.current
    val s = LocalStr.current
    Row(
        Modifier.fillMaxWidth().clickable(enabled = enabled) { onChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = { v -> onChange(v) },
            enabled = enabled,
            colors = CheckboxDefaults.colors(checkedColor = p.accent, uncheckedColor = p.muted, checkmarkColor = p.onAccent),
        )
        Text(s.r.backupLabel, color = p.text, fontSize = 14.sp, modifier = Modifier.padding(start = 4.dp))
    }
}

/** Preview of one asset image (decoded small to save memory). */
@Composable
internal fun PreviewCard(name: String?, bytes: ByteArray) {
    val p = LocalPalette.current
    val s = LocalStr.current
    val bmp = remember(bytes) {
        try {
            val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, o)
            var sample = 1
            while (o.outWidth / sample > 1024 || o.outHeight / sample > 1024) sample *= 2
            val o2 = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, o2)?.asImageBitmap()
        } catch (e: Throwable) {
            null
        }
    }
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (bmp != null) {
                Image(bitmap = bmp, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp))
            } else {
                Text(s.r.previewFail, color = Color(0xFFE57373))
            }
            if (name != null) Text(name, color = p.muted, fontSize = 12.sp)
        }
    }
}

/** Job screen scaffold: header, cancel dialog while a process is running, and the progress/summary/log sections. */
@Composable
internal fun JobScreen(
    vm: MainViewModel,
    title: String,
    subtitle: String?,
    onBack: () -> Unit,
    tail: (LazyListScope.(UiState) -> Unit)? = null,
    listState: LazyListState? = null,
    summaryTitle: String? = null,
    okLabel: String? = null,
    onTranslate: (() -> Unit)? = null,
    body: LazyListScope.(UiState, () -> Unit) -> Unit,
) {
    val s = LocalStr.current
    val p = LocalPalette.current
    val ctx = LocalContext.current
    val st by vm.state.collectAsState()
    // 0 = no dialog, 1 = from the Cancel button, 2 = from the back button
    var confirm by remember { mutableStateOf(0) }
    val requestBack: () -> Unit = { if (st.running) confirm = 2 else onBack() }
    LaunchedEffect(st.running) { if (!st.running) confirm = 0 }
    BackHandler(enabled = st.running) { confirm = 2 }

    val ownState = rememberLazyListState()
    Column(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp)) {
ScreenHeader(title, requestBack)
LazyColumn(
        Modifier.weight(1f).fillMaxWidth(),
        state = listState ?: ownState,
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(ScreenGap),
    ) { 
        if (subtitle != null) item { SectionLabel(subtitle) }
        this.body(st) { confirm = 1 }
        processItems(
            st,
            onOpenFolder = { openFolder(ctx, vm.resultFolder(), s.openWith, s.cannotOpenFolder) },
            onCopyLog = { copyToClipboard(ctx, st.log.joinToString("\n"), s.logCopied) },
            onVerify = null,
            summaryTitle = summaryTitle ?: s.rpgmSummaryTitle(st.mode),
            okLabel = okLabel ?: s.rpgmOkLabel(st.mode),
            onTranslate = onTranslate,
        )
        if (tail != null) this.tail(st)
    }
}

    if (confirm != 0 && st.running) {
        CancelDialog(
            onConfirm = {
                val fromBack = confirm == 2
                confirm = 0
                vm.cancel()
                if (fromBack) onBack()
            },
            onDismiss = { confirm = 0 },
        )
    }
}

/** Main button, or the Cancel button while a process is running. */
internal fun LazyListScope.runButton(st: UiState, text: String, enabled: Boolean, onCancel: () -> Unit, onRun: () -> Unit) {
    item {
        val str = LocalStr.current
        if (st.running) {
            SecondaryButton(str.btnCancel, onCancel)
        } else {
            PrimaryButton(text = text, enabled = enabled, onClick = onRun)
        }
    }
}

// ---------- Decrypt / Encrypt MV & MZ assets ----------

/** Editor section title: theme-colored text in the middle with theme-colored lines on its left and right. */
@Composable
internal fun ColumnTitle(text: String) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).height(2.dp).background(p.accent))
        Text(
            text, color = p.accent, fontSize = 18.sp, fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 14.dp),
        )
        Box(Modifier.weight(1f).height(2.dp).background(p.accent))
    }
}

/** Window scaffold: [header] stays at the top and [actions] + Close button stay at the bottom; only [content] scrolls. */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
internal fun DialogFrame(
    onDismiss: () -> Unit,
    header: @Composable ColumnScope.() -> Unit = {},
    actions: @Composable ColumnScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val s = LocalStr.current
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.padding(16.dp)) {
            AppCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) {
                    Column(Modifier.padding(bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { header() }
                    Column(
                        Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) { content() }
                    Spacer(Modifier.height(14.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        actions()
                        SecondaryButton(s.btnClose, onDismiss)
                    }
                }
            }
        }
    }
}

/** A single checkbox row. */
@Composable
internal fun CheckLine(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth().clickable { onChange(!checked) }, verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = checked, onCheckedChange = { v -> onChange(v) },
            colors = CheckboxDefaults.colors(checkedColor = p.accent, uncheckedColor = p.muted, checkmarkColor = p.onAccent),
        )
        Text(label, color = p.text, fontSize = 14.sp, modifier = Modifier.padding(start = 4.dp))
    }
}
