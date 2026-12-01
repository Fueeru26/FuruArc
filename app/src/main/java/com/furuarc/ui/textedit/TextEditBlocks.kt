package com.furuarc.ui.textedit

// ======================= collapsible sections (hide / unhide) =======================

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.text.TxtDoc
import com.furuarc.i18n.TextEditStr
import com.furuarc.i18n.mediaStr
import com.furuarc.jobs.MediaItem
import com.furuarc.ui.components.AppDropdown
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.DetailHint
import com.furuarc.ui.components.FileNameField
import com.furuarc.ui.components.GroupTitle
import com.furuarc.ui.components.PickerCard
import com.furuarc.ui.components.PrimaryButton
import com.furuarc.ui.components.ScreenGap
import com.furuarc.ui.components.SecondaryButton
import com.furuarc.ui.components.SectionLabel
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.panel
import com.furuarc.ui.media.CheckRow
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.tools.ErrColor
import com.furuarc.ui.tools.Hint
import com.furuarc.ui.tools.WarnColor
import com.furuarc.ui.tools.queryNameSize

/** Contents of the "Editor View" section: font size and line wrapping. */
@Composable
internal fun EditorLookBlock(ep: EditorPrefs, te: TextEditStr) {
    val sizes = listOf(12, 14, 16, 18, 20)
    SectionLabel(te.fontSize)
    SegmentedChips(sizes.map { it.toString() }, sizes.indexOf(ep.font).let { if (it < 0) 1 else it }, 14.sp) { i -> ep.saveFont(sizes[i]) }
    CheckRow(te.wrapLines, ep.wrap) { ep.saveWrap(it) }
    CheckRow(te.showLineNumbers, ep.lineNo) { ep.saveLineNo(it) }
    CheckRow(te.showWhitespace, ep.showWs) { ep.saveShowWs(it) }
    CheckRow(te.symbolBar, ep.symbols) { ep.saveSymbols(it) }
    CheckRow(te.syntaxHl, ep.hl) { ep.saveHl(it) }
    DetailHint(te.hlHint)
}

/** Encoding when opening (applies to the next file). [onReload] != null shows a button to reload the currently open file. */
@Composable
internal fun OpenEncBlock(ep: EditorPrefs, te: TextEditStr, onReload: (() -> Unit)?) {
    AppDropdown(te.openEnc, ep.enc, TxtDoc.OPEN_ENCODINGS.map { it to encLabel(te, it) }) { ep.saveEnc(it) }
    if (onReload != null) SecondaryButton(te.reload) { onReload() }
    DetailHint(te.encHint)
}

/** Encoding and line ending when saving the currently open file. */
@Composable
internal fun SaveFormatBlock(te: TextEditStr, fmt: DocFormat) {
    AppDropdown(te.saveAs, fmt.saveEnc, TxtDoc.SAVE_ENCODINGS.map { it to encLabel(te, it) }) { fmt.saveEnc = it }
    SectionLabel(te.eolLabel)
    val eols = listOf("auto", "lf", "crlf")
    SegmentedChips(listOf(te.eolAuto, "LF", "CRLF"), eols.indexOf(fmt.eol).let { if (it < 0) 0 else it }, 14.sp) { i -> fmt.eol = eols[i] }
}

// ======================= Output & Results (same as the Asset Converter) =======================

/**
 * Contents of "Output & Results": Output Folder / Overwrite Original File mode (Folder mode only), output folder,
 * "If the result file already exists", and Backup. [outFileName] != null shows the result file name field.
 */
@Composable
internal fun OutputBlock(
    ep: EditorPrefs,
    te: TextEditStr,
    folderMode: Boolean,
    pickOut: () -> Unit,
    outFileName: String? = null,
    onOutFileName: (String) -> Unit = {},
) {
    val p = LocalPalette.current
    val m = mediaStr(LocalLang.current)
    val inPlace = folderMode && ep.outMode == 1
    if (folderMode) SegmentedChips(m.outModes, ep.outMode, 14.sp) { ep.outMode = it }
    if (!inPlace) {
        if (folderMode) PickerCard(AppIcons.FolderUpload, m.outFolder, ep.outName, AppIcons.FolderPlus) { pickOut() }
        SectionLabel(m.conflict)
        SegmentedChips(m.conflictOpts, ep.pol, 14.sp) { ep.savePol(it) }
        if (!folderMode) PickerCard(AppIcons.FolderUpload, m.outFolder, ep.outName, AppIcons.FolderPlus) { pickOut() }
        if (outFileName != null) AppTextField(value = outFileName, onValueChange = onOutFileName, label = te.outFileName)
        if (ep.out == null) Hint(m.needOut)
        if (!folderMode) DetailHint(te.fileModeHint)
    } else {
        CheckRow(m.backupCheck, ep.backup) { ep.saveBackup(it) }
        DetailHint(te.overwriteHow)
        if (!ep.backup) Text(m.backupWarn, color = WarnColor, fontSize = 13.sp, lineHeight = 18.sp)
    }
}

/** Area title: accent text in the center with a line on the left and right ("Translation Area" style). */
@Composable
internal fun AreaTitle(text: String) = GroupTitle(text)

/** Fixed height of the Text Editor Area (the editor lives inside a scrollable page, not a new page). */
@Composable
internal fun editorAreaHeight(factor: Float = 0.6f): androidx.compose.ui.unit.Dp {
    val h = LocalConfiguration.current.screenHeightDp * factor
    return h.coerceIn(320f, 640f).dp
}

/** File title row under the area title: file name, marked with ● when there are unsaved changes. */
@Composable
internal fun AreaFileName(name: String, dirty: Boolean) {
    val p = LocalPalette.current
    Text(
        (if (dirty) "● " else "") + name, color = p.muted, fontSize = 13.sp, maxLines = 1,
        overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth(),
    )
}

/**
 * State of the panel at the top of the File Text Editor screen: Create / Edit / View choice and its inputs.
 * [handoffKind] = which file waiting in [TextViewHandoff] ("Open with") belongs to this screen.
 */
@Stable
internal class TePanel(val exts: List<String>, val handoffKind: String = "plain") {
    /** 0 = Buat, 1 = Edit (upload a file to edit), 2 = Lihat (read-only) */
    var mode by mutableStateOf(0)
    /** The file shown in the Lihat mode. */
    var viewItem by mutableStateOf<MediaItem?>(null)
    var ext by mutableStateOf(exts.first())
    var base by mutableStateOf("text_file")
    var picked by mutableStateOf<MediaItem?>(null)

    fun pickedOk(): Boolean {
        val n = picked?.name ?: return false
        return n.substringAfterLast('.', "").lowercase() in exts
    }
}

/**
 * Output & Results for the File Text Editor. [canOverwrite] = show the Output Folder / Overwrite Original File choice (Upload File).
 * With Overwrite Original File, the backup of the original file is saved to the _backup folder inside the Output Folder.
 */
@Composable
internal fun EditorOutBlock(
    ep: EditorPrefs,
    te: TextEditStr,
    pickOut: () -> Unit,
    canOverwrite: Boolean,
    outFileName: String? = null,
    onOutFileName: (String) -> Unit = {},
) {
    val m = mediaStr(LocalLang.current)
    val inPlace = canOverwrite && ep.outMode == 1
    if (canOverwrite) SegmentedChips(m.outModes, ep.outMode, 14.sp) { ep.outMode = it }
    if (!inPlace) {
        if (canOverwrite) PickerCard(AppIcons.FolderUpload, m.outFolder, ep.outName, AppIcons.FolderPlus) { pickOut() }
        SectionLabel(m.conflict)
        SegmentedChips(m.conflictOpts, ep.pol, 14.sp) { ep.savePol(it) }
        if (!canOverwrite) PickerCard(AppIcons.FolderUpload, m.outFolder, ep.outName, AppIcons.FolderPlus) { pickOut() }
        if (outFileName != null) AppTextField(value = outFileName, onValueChange = onOutFileName, label = te.outFileName)
        if (ep.out == null) Hint(m.needOut)
    } else {
        CheckRow(m.backupCheck, ep.backup) { ep.saveBackup(it) }
        if (ep.backup) {
            PickerCard(AppIcons.FolderUpload, te.backupFolder, ep.outName, AppIcons.FolderPlus) { pickOut() }
            if (ep.out == null) Hint(m.needOut)
        }
        DetailHint(te.overwriteHowFile)
        if (!ep.backup) Text(m.backupWarn, color = WarnColor, fontSize = 13.sp, lineHeight = 18.sp)
    }
}

/** Top panel: Create / Edit / View toggle, format dropdown, file name, Output & Results, buttons, and the "Lihat detail (?)" note. */
@Composable
internal fun TePanelUi(
    panel: TePanel,
    ep: EditorPrefs,
    te: TextEditStr,
    fold: FoldState,
    busy: Boolean,
    pickOut: () -> Unit,
    createNote: String?,
    onCreate: (String) -> Unit,
    onEdit: (MediaItem) -> Unit,
) {
    val ctx = LocalContext.current
    val m = mediaStr(LocalLang.current)
    val pickFile = rememberRwFilePicker { u ->
        val ns = queryNameSize(ctx, u)
        panel.picked = MediaItem(u, ns.first, "", ns.second)
    }
    val pickView = rememberRwFilePicker { u ->
        val ns = queryNameSize(ctx, u)
        panel.viewItem = MediaItem(u, ns.first, "", ns.second)
    }
    // a file handed over by "Open with" / "Find features by file" opens straight in the Lihat mode
    LaunchedEffect(panel, TextViewHandoff.token) {
        TextViewHandoff.take(panel.handoffKind)?.let { u ->
            val ns = queryNameSize(ctx, u)
            panel.viewItem = MediaItem(u, ns.first, "", ns.second)
            panel.mode = 2
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(ScreenGap)) {
        SegmentedChips(te.panelModes, panel.mode, 14.sp) { if (!busy) panel.mode = it }
        if (panel.mode == 0) {
            if (panel.exts.size > 1) {
                AppDropdown(te.fileFormat, panel.ext, panel.exts.map { it to ("." + it) }) { panel.ext = it }
            }
            FileNameField(panel.base, "." + panel.ext, te.createName) { panel.base = it }
            FoldSection(fold, "out", m.secOut) { EditorOutBlock(ep, te, pickOut, false) }
            PrimaryButton(te.createBtn, !busy && ep.out != null) {
                onCreate(panel.base.trim().ifEmpty { "text_file" } + "." + panel.ext)
            }
            DetailHint(te.createHow(createNote))
        } else if (panel.mode == 1) {
            PickerCard(AppIcons.File, te.uploadLabel, panel.picked?.name, AppIcons.FolderPlus) { if (!busy) pickFile() }
            if (panel.picked != null && !panel.pickedOk()) {
                Text(te.unsupportedFormat, color = ErrColor, fontSize = 13.sp, lineHeight = 18.sp)
            }
            FoldSection(fold, "out", m.secOut) { EditorOutBlock(ep, te, pickOut, true) }
            PrimaryButton(te.editBtn, !busy && panel.pickedOk()) { panel.picked?.let { onEdit(it) } }
            DetailHint(te.editHow)
        } else {
            // Lihat: only the upload field; the content appears below it, read-only, with Edit | Copy under it
            PickerCard(AppIcons.File, te.uploadLabel, panel.viewItem?.name, AppIcons.FolderPlus) { if (!busy) pickView() }
            val vi = panel.viewItem
            if (vi != null) TeViewPane(vi, te, ep) { panel.picked = vi; panel.mode = 1; if (panel.pickedOk()) onEdit(vi) }
            DetailHint(te.viewHow)
        }
    }
}
