package com.furuarc.ui.media

// ======================= Media Asset Converter menu =======================

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.furuarc.core.common.ConflictPolicy
import com.furuarc.core.media.MediaCtl
import com.furuarc.core.media.MixedConv
import com.furuarc.engine.Engine
import com.furuarc.i18n.MediaStr
import com.furuarc.i18n.mediaStr
import com.furuarc.jobs.MediaItem
import com.furuarc.jobs.MediaJobs
import com.furuarc.jobs.MediaTask
import com.furuarc.jobs.defaultOutFolder
import com.furuarc.jobs.overall
import com.furuarc.ui.common.PendingFile
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.AppDropdown
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.ConfirmDialog
import com.furuarc.ui.components.DetailHint
import com.furuarc.ui.components.DetailLink
import com.furuarc.ui.components.PickerCard
import com.furuarc.ui.components.PrimaryButton
import com.furuarc.ui.components.ScreenGap
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.SecondaryButton
import com.furuarc.ui.components.SectionCard
import com.furuarc.ui.components.SectionLabel
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.rememberScrollState
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.LocalStr
import com.furuarc.ui.theme.RowPanel
import com.furuarc.ui.tools.ErrColor
import com.furuarc.ui.tools.Hint
import com.furuarc.ui.tools.OkColor
import com.furuarc.ui.tools.WarnColor
import com.furuarc.ui.tools.queryNameSize
import com.furuarc.ui.tools.rememberOutPicker
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.furuarc.core.common.formatFileSize
import com.furuarc.core.common.formatDuration

private class MediaLock(val locked: Boolean, val onBlocked: () -> Unit)

private val LocalMediaLock = compositionLocalOf { MediaLock(false) { } }

/** While processing runs, all controls inside are untouchable; a tap only shows a message. */
@Composable
private fun LockBox(content: @Composable () -> Unit) {
    val lk = LocalMediaLock.current
    val cb by rememberUpdatedState(lk.onBlocked)
    Box(Modifier.fillMaxWidth()) {
        content()
        if (lk.locked) {
            Box(Modifier.matchParentSize().pointerInput(lk.locked) { detectTapGestures { cb() } })
        }
    }
}

internal fun LazyListScope.litem(content: @Composable () -> Unit) {
    item { LockBox(content) }
}

private fun LazyListScope.litems(count: Int, content: @Composable (Int) -> Unit) {
    items(count) { i -> LockBox { content(i) } }
}

/** Open/closed state of each section (similar to the QnA menu in the Guide). */
internal class Sections {
    val open = mutableStateMapOf<String, Boolean>()
}

/** Item inside a section panel (same lock rule as [litem]). */
@Composable
internal fun pitem(content: @Composable () -> Unit) = LockBox(content)

@Composable
private fun pitems(count: Int, content: @Composable (Int) -> Unit) {
    for (i in 0 until count) LockBox { content(i) }
}

/**
 * A section that can be opened/closed, on its own label background (the same look as the label backgrounds of the settings).
 * The title row toggles it; the contents are only built when open.
 */
internal fun LazyListScope.section(sec: Sections, key: String, title: String, defaultOpen: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val isOpen = sec.open[key] ?: defaultOpen
    litem {
        val p = LocalPalette.current
        RowPanel(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().clickable { sec.open[key] = !isOpen }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(title, color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp, modifier = Modifier.weight(1f))
                    Text(if (isOpen) "−" else "+", color = p.accent, fontSize = 20.sp, modifier = Modifier.padding(start = 12.dp))
                }
                if (isOpen) Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { content() }
            }
        }
    }
}

/** The error message stays visible even when its section is closed, so the disabled Start button has an explanation. */
internal fun LazyListScope.closedErrors(sec: Sections, key: String, vararg errs: String?) {
    if (sec.open[key] == false) {
        for (e in errs) if (e != null) litem { RedText(e) }
    }
}

private class SampleData(val item: MediaItem, val file: File)

private fun decodeScaled(open: () -> InputStream?, maxDim: Int): Pair<ImageBitmap, String>? {
    try {
        val b = BitmapFactory.Options()
        b.inJustDecodeBounds = true
        open()?.use { BitmapFactory.decodeStream(it, null, b) }
        if (b.outWidth <= 0 || b.outHeight <= 0) return null
        var sample = 1
        while (b.outWidth / (sample * 2) >= maxDim || b.outHeight / (sample * 2) >= maxDim) sample *= 2
        val o = BitmapFactory.Options()
        o.inSampleSize = sample
        val bmp = open()?.use { BitmapFactory.decodeStream(it, null, o) } ?: return null
        return Pair(bmp.asImageBitmap(), "${b.outWidth} × ${b.outHeight}")
    } catch (e: Exception) {
        return null
    }
}

/** Sample comparison: side-by-side images, or playable audio (source and result). */
@Composable
private fun SampleDialog(kind: Int, data: SampleData, onClose: () -> Unit) {
    val p = LocalPalette.current
    val m = mediaStr(LocalLang.current)
    val ctx = LocalContext.current
    val outSize = data.file.length()
    var srcBmp by remember { mutableStateOf<Pair<ImageBitmap, String>?>(null) }
    var outBmp by remember { mutableStateOf<Pair<ImageBitmap, String>?>(null) }
    var playing by remember { mutableStateOf(0) } // 0 = idle, 1 = source, 2 = result
    val player = remember { arrayOfNulls<MediaPlayer>(1) }
    fun stop() {
        try { player[0]?.release() } catch (e: Exception) { }
        player[0] = null
        playing = 0
    }
    fun play(which: Int) {
        stop()
        try {
            val mp = MediaPlayer()
            if (which == 1) mp.setDataSource(ctx, data.item.uri) else mp.setDataSource(data.file.absolutePath)
            mp.setOnCompletionListener { stop() }
            mp.setOnErrorListener { _, _, _ -> stop(); true }
            mp.setOnPreparedListener { it.start() }
            player[0] = mp
            playing = which
            mp.prepareAsync()
        } catch (e: Exception) {
            stop()
        }
    }
    DisposableEffect(Unit) { onDispose { stop() } }
    if (kind == 1) {
        LaunchedEffect(data) {
            withContext(Dispatchers.IO) {
                srcBmp = decodeScaled({ ctx.contentResolver.openInputStream(data.item.uri) }, 900)
                outBmp = decodeScaled({ FileInputStream(data.file) }, 900)
            }
        }
    }
    Dialog(onDismissRequest = { onClose() }) {
        RowPanel(Modifier.fillMaxWidth().padding(12.dp)) {
            Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(m.sampleTitle(data.item.name), color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    m.compare(formatFileSize(data.item.size), formatFileSize(outSize), m.changeText(if (data.item.size > 0L) (outSize - data.item.size) * 100.0 / data.item.size else 0.0)),
                    color = p.text, fontSize = 14.sp, lineHeight = 20.sp,
                )
                if (kind == 1) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for ((label, bm) in listOf(Pair(m.sampleSrc, srcBmp), Pair(m.sampleOut, outBmp))) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(label + (bm?.let { " · " + it.second } ?: ""), color = p.muted, fontSize = 12.sp)
                                Box(Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(8.dp)).background(p.iconBg), contentAlignment = Alignment.Center) {
                                    if (bm != null) Image(bm.first, null, Modifier.fillMaxWidth().height(170.dp), contentScale = ContentScale.Fit)
                                }
                            }
                        }
                    }
                } else {
                    for ((which, label) in listOf(Pair(1, m.sampleSrc), Pair(2, m.sampleOut))) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(label, color = p.text, fontSize = 15.sp, modifier = Modifier.weight(1f))
                            Box(Modifier.width(140.dp)) {
                                SecondaryButton(if (playing == which) m.sampleStop else m.samplePlay) { if (playing == which) stop() else play(which) }
                            }
                        }
                    }
                }
                PrimaryButton(m.sampleClose, true) { stop(); onClose() }
            }
        }
    }
}

/** Result row: name, size before/after, and a cancel button. */
@Composable
private fun ResultRow(m: MediaStr, r: com.furuarc.jobs.MediaResult, onUndo: () -> Unit) {
    val p = LocalPalette.current
    AppCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(r.outName, color = p.text, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val ch = if (r.inBytes > 0L) m.changeText((r.outBytes - r.inBytes) * 100.0 / r.inBytes) else ""
                Text(formatFileSize(r.inBytes) + " → " + formatFileSize(r.outBytes) + (if (ch.isEmpty()) "" else " ($ch)"), color = p.muted, fontSize = 12.sp)
            }
            when (r.status) {
                0 -> if (r.canUndo) {
                    Box(Modifier.width(110.dp).padding(start = 8.dp)) { SecondaryButton(m.resUndo) { onUndo() } }
                } else {
                    Text(m.resNoUndo, color = p.muted, fontSize = 12.sp, modifier = Modifier.padding(start = 8.dp))
                }
                1 -> Text(m.resUndone, color = p.muted, fontSize = 13.sp, modifier = Modifier.padding(start = 8.dp))
                else -> Column(Modifier.padding(start = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(m.resUndoFail, color = ErrColor, fontSize = 12.sp)
                    Box(Modifier.width(110.dp)) { SecondaryButton(m.resUndo) { onUndo() } }
                }
            }
        }
    }
}

/**
 * Skeleton of all converters: File/Folder buttons (File allows multiple), source choice, converter-specific [options],
 * rule for when the output file already exists, output folder, progress, and result summary.
 * [fixedExts] = extensions processed in Folder mode; null = the user fills them in (text converter).
 */
@Composable
internal fun MediaScaffold(
    kind: Int,
    title: String,
    onBack: () -> Unit,
    fixedExts: Set<String>?,
    defaultTextExts: String,
    optionsValid: Boolean,
    makeTask: () -> MediaTask,
    onItems: (List<MediaItem>) -> Unit = {},
    onFolderMode: (Boolean) -> Unit = {},
    estimate: (List<MediaItem>) -> Long? = { null },
    extraEstimate: (List<MediaItem>) -> String? = { null },
    folderOnly: Boolean = false,
    mixed: MixedFilter? = null,
    onScan: (List<MediaItem>) -> Unit = {},
    onInPlace: (Boolean) -> Unit = {},
    options: LazyListScope.(Sections) -> Unit,
) {
    val p = LocalPalette.current
    val m = mediaStr(LocalLang.current)
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val st by MediaJobs.state.collectAsState()
    val mine = st.kind == kind
    val running = mine && st.running
    val str = LocalStr.current
    var confirmBack by remember { mutableStateOf(false) }
    var confirmCancel by remember { mutableStateOf(false) }
    var confirmDiscard by remember { mutableStateOf(false) }
    val requestBack: () -> Unit = { if (running) confirmBack = true else onBack() }
    LaunchedEffect(running) { if (!running) { confirmBack = false; confirmCancel = false } }
    BackHandler(enabled = running) { confirmBack = true }
    var sampling by remember { mutableStateOf(false) }
    val lock = MediaLock(running || sampling) {
        android.widget.Toast.makeText(ctx, if (running) m.busyNote else m.sampleBusy, android.widget.Toast.LENGTH_SHORT).show()
    }
    val sec = remember { Sections() }
    var fmtSel by remember { mutableStateOf("") } // Input Format (Folder mode): "" = all available formats
    var outMode by remember { mutableStateOf(0) } // 0 = Output Folder, 1 = Overwrite Original Files (Folder mode)
    var backup by remember { mutableStateOf(true) }
    var resShown by remember { mutableStateOf(50) }
    var sample by remember { mutableStateOf<SampleData?>(null) }
    var sampleErr by remember { mutableStateOf<String?>(null) }
    var notifAsked by remember { mutableStateOf(false) }
    var showCompat by remember { mutableStateOf(false) }
    var ranInPlace by remember { mutableStateOf(false) }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    var srcMode by remember { mutableStateOf(if (folderOnly) 1 else 0) } // 0 = File, 1 = Folder
    var fileItems by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var folderUri by remember { mutableStateOf<Uri?>(null) }
    var folderName by remember { mutableStateOf<String?>(null) }
    var folderRoot by remember { mutableStateOf("") }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    var recIdx by remember { mutableStateOf(0) }
    var allFolderFiles by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var scanning by remember { mutableStateOf(false) }
    var extText by remember { mutableStateOf(defaultTextExts) }
    var polIdx by remember { mutableStateOf(0) }
    var out by remember { mutableStateOf<Uri?>(null) }
    var outName by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (out == null) defaultOutFolder()?.let { out = it.first; outName = it.second }
    }

    val pickFiles = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                fileItems = withContext(Dispatchers.IO) {
                    uris.map { u ->
                        val (n, sz) = queryNameSize(ctx, u)
                        MediaItem(u, n, "", sz)
                    }
                }
            }
        }
    }
    LaunchedEffect(Unit) {
        PendingFile.take("media.", "special:")?.let { u ->
            fileItems = withContext(Dispatchers.IO) { val (n, sz) = queryNameSize(ctx, u); listOf(MediaItem(u, n, "", sz)) }
        }
    }
    val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { u ->
        if (u != null) {
            try { ctx.contentResolver.takePersistableUriPermission(u, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION) } catch (e: Exception) { }
            folderUri = u
            folderName = DocumentsContract.getTreeDocumentId(u).substringAfterLast(':').ifEmpty { "/" }
            folderRoot = DocumentsContract.getTreeDocumentId(u).substringAfterLast(':').substringAfterLast('/').ifEmpty { "folder" }
            fmtSel = ""
        }
    }
    val pickOut = rememberOutPicker { u, n -> out = u; outName = n }

    LaunchedEffect(folderUri, recIdx) {
        val u = folderUri
        if (u == null) {
            allFolderFiles = emptyList()
        } else {
            scanning = true
            allFolderFiles = withContext(Dispatchers.IO) { try { listMediaFolder(ctx, u, recIdx == 1, folderRoot) } catch (e: Exception) { emptyList() } }
            scanning = false
        }
    }

    val extSet = remember(extText, fixedExts) { fixedExts ?: parseExts(extText) }
    val foundExts = remember(allFolderFiles, extSet) {
        allFolderFiles.map { it.name.substringAfterLast('.', "").lowercase() }.filter { extSet.contains(it) }.distinct().sorted()
    }
    val folderItems = remember(allFolderFiles, extSet, fmtSel, mixed) {
        allFolderFiles.filter {
            val e = it.name.substringAfterLast('.', "").lowercase()
            if (mixed != null) {
                val c = MixedConv.classOf(it.name)
                if (c < 0) mixed.copyOthers && fmtSel.isEmpty() else (fmtSel.isEmpty() || e == fmtSel) && mixed.allows(c)
            } else {
                extSet.contains(e) && (fmtSel.isEmpty() || e == fmtSel)
            }
        }
    }
    LaunchedEffect(allFolderFiles) { onScan(allFolderFiles) }
    val fmtMissing = srcMode == 1 && fixedExts != null && fmtSel.isNotEmpty() && folderUri != null && !scanning && !foundExts.contains(fmtSel)
    val items = if (srcMode == 0) fileItems else folderItems
    val totalSize = items.sumOf { it.size }
    LaunchedEffect(items) { onItems(items) }
    LaunchedEffect(srcMode) { onFolderMode(srcMode == 1) }
    LaunchedEffect(running) {
        while (running) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val inPlaceMode = outMode == 1 && srcMode == 1
    val inPlaceActive = inPlaceMode && folderUri != null
    LaunchedEffect(inPlaceMode) { onInPlace(inPlaceMode) }
    val makeSample: () -> Unit = {
        sampleErr = null
        scope.launch {
            sampling = true
            val task = makeTask()
            val item = items[0]
            val dir = File(ctx.cacheDir, "media_sample")
            dir.deleteRecursively()
            dir.mkdirs()
            val tmpd = File(ctx.cacheDir, "media_sample_tmp")
            tmpd.deleteRecursively()
            tmpd.mkdirs()
            val outFile = File(dir, task.outName(item.name))
            val err: String? = withContext(Dispatchers.IO) {
                try {
                    val ctl = MediaCtl(ctx, tmpd, { false }) { }
                    task.run(ctl, item) { FileOutputStream(outFile) }
                    null
                } catch (e: Throwable) {
                    e.message ?: e.javaClass.simpleName
                }
            }
            tmpd.deleteRecursively()
            sampling = false
            if (err != null) sampleErr = err else sample = SampleData(item, outFile)
        }
    }
    val est = if (items.isEmpty() || running) null else estimate(items)
    val larger = if (mine && st.finished) st.results.count { it.status == 0 && it.canUndo && it.outBytes > it.inBytes } else 0
    val selHint: String? = when {
        scanning -> m.scanning
        items.isNotEmpty() && srcMode == 1 -> {
            val counts = items.groupingBy { it.name.substringAfterLast('.', "").lowercase() }.eachCount().entries
                .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
                .joinToString(", ") { "${it.value} ${extLabel(it.key)}" }
            m.selectedFmt(items.size, formatFileSize(totalSize), counts)
        }
        items.isNotEmpty() -> m.selected(items.size, formatFileSize(totalSize))
        srcMode == 1 && folderUri != null -> m.folderEmpty
        else -> null
    }

    CompositionLocalProvider(LocalMediaLock provides lock) {
    Column(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp)) {
ScreenHeader(title, requestBack)
LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(ScreenGap)) { 
        if (!folderOnly) litem { SegmentedChips(m.srcModes, srcMode) { i -> if (!running) srcMode = i } }
        litem {
            if (srcMode == 0) {
                PickerCard(
                    icon = AppIcons.File,
                    label = m.pickFiles,
                    value = if (fileItems.isEmpty()) null else if (fileItems.size == 1) fileItems[0].name else "${fileItems[0].name} +${fileItems.size - 1}",
                    trailingIcon = AppIcons.FolderPlus,
                    onClick = { if (!running) pickFiles.launch(arrayOf("*/*")) },
                )
            } else {
                PickerCard(
                    icon = AppIcons.Folder,
                    label = m.pickFolder,
                    value = folderName,
                    trailingIcon = AppIcons.FolderPlus,
                    onClick = { if (!running) pickFolder.launch(null) },
                )
            }
        }
        if (srcMode == 1) {
            litem { SegmentedChips(m.recursive, recIdx, 14.sp) { i -> if (!running) recIdx = i } }
            if (fixedExts == null) {
                litem { AppTextField(value = extText, onValueChange = { extText = it }, label = m.extFilter) }
                litem { Hint(m.extFilterHint) }
            } else {
                litem {
                    AppDropdown(m.fmtInput, fmtSel, listOf("" to m.fmtAll) + fixedExts.map { it to extLabel(it) }.sortedBy { it.second }) { if (!running) fmtSel = it }
                }
                if (fmtMissing) litem { RedText(m.fmtMissing) }
                item { DetailHint(m.folderInputHint) }
            }
        }
        if (selHint != null) litem { Hint(selHint) }

        options(sec)

        section(sec, "out", m.secOut) {
            if (srcMode == 1) pitem { SegmentedChips(m.outModes, outMode, 14.sp) { outMode = it } }
            if (!inPlaceMode) {
                if (srcMode == 1) pitem { PickerCard(AppIcons.FolderUpload, m.outFolder, outName, AppIcons.FolderPlus) { pickOut() } }
                pitem { SectionLabel(m.conflict) }
                pitem { SegmentedChips(m.conflictOpts, polIdx, 14.sp) { i -> polIdx = i } }
                if (srcMode == 0) pitem { PickerCard(AppIcons.FolderUpload, m.outFolder, outName, AppIcons.FolderPlus) { pickOut() } }
            } else {
                pitem { CheckRow(m.backupCheck, backup) { backup = it } }
                pitem { DetailHint(m.overwriteHow) }
                if (!backup) pitem { Text(m.backupWarn, color = WarnColor, fontSize = 13.sp, lineHeight = 18.sp) }
            }
            if (srcMode == 1 && kind <= 1) {
                pitem {
                    SecondaryButton(m.sampleBtn, items.isNotEmpty() && optionsValid && !scanning && !MediaJobs.isRunning() && !sampling) { makeSample() }
                }
                pitem { DetailHint(m.sampleHint) }
            }
        }

        if (est != null && totalSize > 0L) {
            litem {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(m.estimate(formatFileSize(totalSize), formatFileSize(est), m.changeText((est - totalSize) * 100.0 / totalSize)), color = p.text, fontSize = 14.sp, lineHeight = 20.sp)
                    Text(m.estimateNote, color = p.muted, fontSize = 12.sp)
                    if (est != totalSize) extraEstimate(items)?.let { DetailLink(it, 12.sp, 17.sp) }
                }
            }
        }

        if (sampling) litem { Hint(m.sampleMaking) }
        sampleErr?.let { e -> litem { RedText(m.sampleFail(e)) } }
        item {
            if (running) {
                SecondaryButton(m.cancel) { confirmCancel = true }
            } else {
                PrimaryButton(m.run, items.isNotEmpty() && (out != null || inPlaceActive) && !scanning && optionsValid && !MediaJobs.isRunning() && !sampling) {
                    // notification permission (Android 13+) is only requested when Background Processing is enabled in Settings
                    if (Engine.bgEnabled && !notifAsked && Build.VERSION.SDK_INT >= 33 &&
                        ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) {
                        notifAsked = true
                        try { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) } catch (e: Exception) { }
                    }
                    sampleErr = null
                    resShown = 50
                    ranInPlace = inPlaceActive
                    val o = if (inPlaceActive) folderUri else out
                    if (o != null) {
                        val policy = if (inPlaceActive) ConflictPolicy.OVERWRITE else when (polIdx) { 1 -> ConflictPolicy.OVERWRITE; 2 -> ConflictPolicy.SKIP; else -> ConflictPolicy.RENAME }
                        MediaJobs.start(kind, items, o, policy, makeTask(), inPlaceActive, inPlaceActive, backup)
                    }
                }
            }
        }
        if (out == null && !inPlaceMode) litem { Hint(m.needOut) }
        if (running) {
            litem {
                AppCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(m.progress(minOf(st.index + 1, st.total), st.total, st.currentName), color = p.text, fontSize = 14.sp, maxLines = 2)
                        val f = st.overall()
                        LinearProgressIndicator(f, Modifier.fillMaxWidth(), color = p.accent)
                        val pctI = (f * 100).toInt()
                        val elapsed = now - st.startedAt
                        val label = if (f >= 0.02f && elapsed > 2000L) {
                            m.eta(pctI, formatDuration((elapsed * (1.0 - f) / f / 1000.0).toLong()))
                        } else {
                            "$pctI% · " + m.etaCalc()
                        }
                        Text(label, color = p.muted, fontSize = 13.sp)
                    }
                }
            }
        }
        if (mine && st.finished) {
            litem {
                SectionCard(m.resultTitle) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(if (st.cancelled) m.cancelledNote else m.doneNote, color = if (st.cancelled || st.failed > 0) WarnColor else OkColor, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(m.counts(st.ok, st.same, st.skipped, st.failed), color = p.text, fontSize = 14.sp, lineHeight = 20.sp)
                        if (st.inBytes > 0L) {
                            Text(
                                m.compare(formatFileSize(st.inBytes), formatFileSize(st.outBytes), m.changeText((st.outBytes - st.inBytes) * 100.0 / st.inBytes)),
                                color = p.text, fontSize = 14.sp, lineHeight = 20.sp,
                            )
                        }
                        for (x in st.extStats) {
                            Text(
                                m.extStat(x.ext, x.count, formatFileSize(x.inBytes), formatFileSize(x.outBytes), m.changeText(if (x.inBytes > 0L) (x.outBytes - x.inBytes) * 100.0 / x.inBytes else 0.0)),
                                color = p.muted, fontSize = 13.sp, lineHeight = 18.sp,
                            )
                        }
                        if (st.errors.isNotEmpty()) {
                            Text(m.errorsTitle, color = p.muted, fontSize = 12.sp)
                            st.errors.take(20).forEach { e -> Text(e, color = ErrColor, fontSize = 13.sp, lineHeight = 18.sp) }
                            if (st.errors.size > 20) Text(m.moreErrors(st.errors.size - 20), color = p.muted, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        if (larger > 0) {
            litem { SecondaryButton(m.discardBtn(larger)) { confirmDiscard = true } }
            item { DetailHint(m.discardHint) }
        }
        if (mine && st.finished && st.results.isNotEmpty()) {
            litem { SecondaryButton(m.compatBtn) { showCompat = true } }
            val fu = folderUri
            if (!st.cancelled && ranInPlace && fu != null) {
                litem { SecondaryButton(m.repackBtn) { com.furuarc.jobs.Pipeline.onRepack?.invoke(fu) } }
                item { DetailHint(m.repackHint) }
            }
        }
        if (mine && st.finished && st.results.isNotEmpty()) {
            section(sec, "results", m.secResults(st.results.size)) {
                pitem { Hint(m.resUndoHint) }
                pitems(minOf(resShown, st.results.size)) { i ->
                    ResultRow(m, st.results[i]) { MediaJobs.undo(i) }
                }
                if (st.results.size > resShown) pitem { SecondaryButton(m.resMore) { resShown += 50 } }
            }
        }
        litem { Hint(m.bgNote) }
    }
}
    if (showCompat) CompatDialog(st.results) { showCompat = false }
    val sd = sample
    if (sd != null) {
        SampleDialog(kind, sd) { sd.file.delete(); sample = null }
    }
    if (confirmCancel) {
        ConfirmDialog(
            str.cancelTitle, m.cancelRunConfirm, str.cancelYes, str.cancelNo,
            onConfirm = { confirmCancel = false; MediaJobs.cancel() },
            onDismiss = { confirmCancel = false },
        )
    }
    if (confirmDiscard) {
        ConfirmDialog(
            m.discardTitle, m.discardConfirm(larger), m.discardYes, m.discardNo,
            onConfirm = { confirmDiscard = false; MediaJobs.discardLarger() },
            onDismiss = { confirmDiscard = false },
        )
    }
    if (confirmBack) {
        ConfirmDialog(
            str.cancelTitle, m.backConfirm, str.cancelYes, str.cancelNo,
            onConfirm = { confirmBack = false; MediaJobs.cancel(); onBack() },
            onDismiss = { confirmBack = false },
        )
    }
    }
}
