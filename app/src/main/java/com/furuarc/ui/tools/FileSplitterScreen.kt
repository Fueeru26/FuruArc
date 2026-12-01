package com.furuarc.ui.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.common.FileOps
import com.furuarc.engine.Engine
import com.furuarc.i18n.fileToolsStr
import com.furuarc.jobs.defaultOutFolder
import com.furuarc.storage.TreeWriter
import com.furuarc.ui.common.PendingFile
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.DetailHint
import com.furuarc.ui.components.PickerCard
import com.furuarc.ui.components.PrimaryButton
import com.furuarc.ui.components.ScreenGap
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.panel
import com.furuarc.ui.components.rememberLazyListState
import com.furuarc.ui.theme.LocalLang
import com.furuarc.ui.theme.LocalPalette
import java.io.FileInputStream
import java.io.IOException
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.furuarc.core.common.formatFileSize

/** File Splitter: split one file into numbered parts (.001, .002, …), by size or by number of parts. */
@Composable
fun FileSplitterScreen(onBack: () -> Unit) {
    val p = LocalPalette.current
    val f = fileToolsStr(LocalLang.current)
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    var src by remember { mutableStateOf<Uri?>(null) }
    var srcName by remember { mutableStateOf<String?>(null) }
    var srcSize by remember { mutableStateOf(0L) }
    var out by remember { mutableStateOf<Uri?>(null) }
    var outName by remember { mutableStateOf<String?>(null) }
    var mode by remember { mutableStateOf(0) } // 0 = by size, 1 = by number of parts
    var unit by remember { mutableStateOf(1) } // 0 = KB, 1 = MB
    var amount by remember { mutableStateOf("50") }
    var parts by remember { mutableStateOf("2") }
    var sumIdx by remember { mutableStateOf(0) } // 0 = create checksum, 1 = none
    var baseName by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }
    var note by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    LaunchedEffect(Unit) {
        if (out == null) defaultOutFolder()?.let { out = it.first; outName = it.second }
    }

    val partSize: Long = if (mode == 0) {
        (amount.toLongOrNull() ?: 0L) * (if (unit == 0) 1024L else 1048576L)
    } else {
        FileOps.sizeForParts(srcSize, parts.toIntOrNull() ?: 0)
    }
    val count = if (src != null) FileOps.partCount(srcSize, partSize) else 0

    val pickSrc = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u ->
        if (u != null) {
            val (n, sz) = queryNameSize(ctx, u)
            src = u; srcName = n; srcSize = sz; baseName = n; note = null
        }
    }
    LaunchedEffect(Unit) {
        PendingFile.take("filetools.split")?.let { u ->
            val (n, sz) = queryNameSize(ctx, u)
            src = u; srcName = n; srcSize = sz; baseName = n; note = null
        }
    }
    val pickOut = rememberOutPicker { u, n -> out = u; outName = n }

    fun run() {
        val s = src
        val o = out
        if (s == null) { note = f.noFile to false; return }
        if (o == null) { note = f.noOut to false; return }
        val size = partSize
        val name = baseName.trim().ifEmpty { srcName ?: "file" }
        val withSum = sumIdx == 0
        busy = true; note = null; progress = 0f
        scope.launch {
            val r = withContext(Dispatchers.IO) {
                try {
                    val pfd = ctx.contentResolver.openFileDescriptor(s, "r") ?: throw IOException("open")
                    pfd.use { fd ->
                        FileInputStream(fd.fileDescriptor).use { fin ->
                            val ch = fin.channel
                            val len = ch.size()
                            if (len <= 0L) throw IOException(f.emptyFile)
                            val total = FileOps.partCount(len, size)
                            if (total < 1 || total > FileOps.MAX_PARTS) throw IOException(f.tooMany(FileOps.MAX_PARTS))
                            val tw = TreeWriter(Engine.app, o)
                            val buf = java.nio.ByteBuffer.allocate(FileOps.BUF)
                            var pos = 0L
                            val wholeMd = MessageDigest.getInstance("SHA-256")
                            val pNames = ArrayList<String>()
                            val pHashes = ArrayList<String>()
                            for (i in 1..total) {
                                val end = minOf(len, pos + size)
                                val pn = FileOps.partName(name, i, total)
                                val partMd = MessageDigest.getInstance("SHA-256")
                                val of = tw.open(pn) ?: throw IOException("output")
                                of.stream.use { os ->
                                    while (pos < end) {
                                        buf.clear()
                                        buf.limit(minOf(buf.capacity().toLong(), end - pos).toInt())
                                        val k = ch.read(buf, pos)
                                        if (k <= 0) throw IOException(f.readFail)
                                        os.write(buf.array(), 0, k)
                                        if (withSum) {
                                            wholeMd.update(buf.array(), 0, k)
                                            partMd.update(buf.array(), 0, k)
                                        }
                                        pos += k
                                        progress = pos.toFloat() / len
                                    }
                                }
                                if (withSum) {
                                    pNames.add(pn)
                                    pHashes.add(FileOps.hex(partMd.digest()))
                                }
                            }
                            if (withSum) {
                                val txt = FileOps.checksumText(name, len, FileOps.hex(wholeMd.digest()), pNames, pHashes)
                                val sf = tw.open("$name.sha256") ?: throw IOException("output")
                                sf.stream.use { it.write(txt.toByteArray(Charsets.UTF_8)) }
                            }
                            Result.success(Pair(total, len))
                        }
                    }
                } catch (e: Throwable) { Result.failure<Pair<Int, Long>>(e) }
            }
            busy = false
            val ok = r.getOrNull()
            note = if (ok != null) (f.splitDone(ok.first, name, formatFileSize(ok.second)) + (if (withSum) f.splitSumNote(name) else "")) to true
            else f.fail(r.exceptionOrNull()?.message ?: "?") to false
        }
    }

    Column(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp)) {
ScreenHeader(f.splitTitle, onBack)
LazyColumn(state = rememberLazyListState(), modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(ScreenGap)) { 
        item {
            PickerCard(AppIcons.File, f.source, srcName?.let { f.info(it, formatFileSize(srcSize)) }, AppIcons.File) { if (!busy) pickSrc.launch(arrayOf("*/*")) }
        }
        panel(f.splitBy) {
        run { SegmentedChips(f.splitModes, mode) { mode = it } }
        if (mode == 0) {
            run {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        AppTextField(value = amount, onValueChange = { v -> amount = v.filter { ch -> ch.isDigit() }.take(7) }, label = f.splitSize, number = true)
                    }
                    Box(Modifier.weight(1f)) { SegmentedChips(listOf("KB", "MB"), unit) { unit = it } }
                }
            }
        } else {
            run {
                AppTextField(value = parts, onValueChange = { v -> parts = v.filter { ch -> ch.isDigit() }.take(5) }, label = f.splitCount, number = true)
            }
        }
        if (src != null && srcSize > 0L && partSize > 0L) run {
            when {
                count > FileOps.MAX_PARTS -> Text(f.tooMany(FileOps.MAX_PARTS), color = ErrColor, fontSize = 13.sp, lineHeight = 19.sp)
                count == 1 -> Text(f.splitOne, color = WarnColor, fontSize = 13.sp, lineHeight = 19.sp)
                count > 1 -> Hint(f.splitInfo(count, formatFileSize(partSize), formatFileSize(srcSize - (count - 1).toLong() * partSize)))
                else -> {}
            }
        }
        run { DetailHint(f.splitHint) }
        run { SegmentedChips(f.sumOpts, sumIdx, 14.sp) { sumIdx = it } }
        run { AppTextField(value = baseName, onValueChange = { baseName = it }, label = f.splitBase) }
        }
        item { PickerCard(AppIcons.Folder, f.outFolder, outName, AppIcons.Folder) { if (!busy) pickOut() } }
        item { PrimaryButton(f.splitRun, src != null && !busy && count in 1..FileOps.MAX_PARTS) { run() } }
        if (busy) item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(f.splitBusy, color = p.muted, fontSize = 13.sp)
                LinearProgressIndicator(progress, Modifier.fillMaxWidth(), color = p.accent)
            }
        }
        note?.let { n -> item { NoteCard(n, f.close) { note = null } } }
    }
}
}

// ======================= folder listing (used by Merger & Bulk Rename) =======================
