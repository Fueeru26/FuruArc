package com.furuarc.ui.textedit

// ======================= collapsible sections (hide / unhide) =======================

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.core.common.ConflictPolicy
import com.furuarc.core.text.TxtDoc
import com.furuarc.i18n.TextEditStr
import com.furuarc.jobs.defaultOutFolder
import com.furuarc.settings.SettingsStore
import com.furuarc.ui.components.AppCard
import com.furuarc.ui.components.Text
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.RowPanel

/** Open/closed state of each section; a closed section does not compose its content. */
internal class FoldState {
    val open = mutableStateMapOf<String, Boolean>()
}

@Composable
internal fun FoldHeader(title: String, open: Boolean, onToggle: () -> Unit) {
    val p = LocalPalette.current
    AppCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().clickable { onToggle() }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 21.sp, modifier = Modifier.weight(1f))
            Text(if (open) "−" else "+", color = p.accent, fontSize = 20.sp, modifier = Modifier.padding(start = 12.dp))
        }
    }
}

/** Sections that can be opened/closed (closed by default so the screen is not too long). */
@Composable
internal fun FoldSection(fold: FoldState, key: String, title: String, defaultOpen: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val isOpen = fold.open[key] ?: defaultOpen
    // header and contents sit together on one label background
    val p = LocalPalette.current
    RowPanel(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().clickable { fold.open[key] = !isOpen }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp, modifier = Modifier.weight(1f))
                Text(if (isOpen) "−" else "+", color = p.accent, fontSize = 20.sp, modifier = Modifier.padding(start = 12.dp))
            }
            if (isOpen) Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { content() }
        }
    }
}

// ======================= editor settings =======================

/** File Text Editor settings (persisted) and the Output & Results choices (this session). */
@Stable
internal class EditorPrefs(private val st: SettingsStore) {
    var font by mutableStateOf((st.getStr("te_font", "14").toIntOrNull() ?: 14).coerceIn(10, 24))
        private set
    var wrap by mutableStateOf(st.getStr("te_wrap", "1") == "1")
        private set
    var enc by mutableStateOf(st.getStr("te_enc", "auto"))
        private set
    var backup by mutableStateOf(st.getStr("te_backup", "1") == "1")
        private set
    var pol by mutableStateOf((st.getStr("te_pol", "0").toIntOrNull() ?: 0).coerceIn(0, 2))
        private set
    /** Initial JSON view: 0 = tree, 1 = text. */
    var jsonView by mutableStateOf((st.getStr("te_jview", "0").toIntOrNull() ?: 0).coerceIn(0, 1))
        private set
    /** JSON save format from the tree view: 0 = pretty, 1 = compact. */
    var jsonFmt by mutableStateOf((st.getStr("te_jfmt", "0").toIntOrNull() ?: 0).coerceIn(0, 1))
        private set

    var symbols by mutableStateOf(st.getStr("te_sym", "1") == "1")
        private set
    var hl by mutableStateOf(st.getStr("te_hl", "1") == "1")
        private set
    /** CSV delimiter: 0 auto, 1 comma, 2 semicolon, 3 tab, 4 vertical bar. */
    var csvDelim by mutableStateOf((st.getStr("te_delim", "0").toIntOrNull() ?: 0).coerceIn(0, 4))
        private set
    var csvHeader by mutableStateOf(st.getStr("te_csvhdr", "1") == "1")
        private set
    /** CSV quoting on save: 0 follow the original file, 1 only when needed, 2 all cells. */
    var csvQuote by mutableStateOf((st.getStr("te_csvq", "0").toIntOrNull() ?: 0).coerceIn(0, 2))
        private set

    var lineNo by mutableStateOf(st.getStr("te_lines", "0") == "1")
        private set
    var showWs by mutableStateOf(st.getStr("te_ws", "0") == "1")
        private set

    /** 0 = Output Folder, 1 = Overwrite Original File (Folder mode only). */
    var outMode by mutableStateOf(0)
    var out by mutableStateOf<Uri?>(null)
    var outName by mutableStateOf<String?>(null)

    fun saveFont(v: Int) { font = v; st.putStr("te_font", v.toString()) }
    fun saveWrap(v: Boolean) { wrap = v; st.putStr("te_wrap", if (v) "1" else "0") }
    fun saveEnc(v: String) { enc = v; st.putStr("te_enc", v) }
    fun saveBackup(v: Boolean) { backup = v; st.putStr("te_backup", if (v) "1" else "0") }
    fun savePol(v: Int) { pol = v; st.putStr("te_pol", v.toString()) }
    fun saveJsonView(v: Int) { jsonView = v; st.putStr("te_jview", v.toString()) }
    fun saveJsonFmt(v: Int) { jsonFmt = v; st.putStr("te_jfmt", v.toString()) }
    fun saveLineNo(v: Boolean) { lineNo = v; st.putStr("te_lines", if (v) "1" else "0") }
    fun saveShowWs(v: Boolean) { showWs = v; st.putStr("te_ws", if (v) "1" else "0") }
    fun saveSymbols(v: Boolean) { symbols = v; st.putStr("te_sym", if (v) "1" else "0") }
    fun saveHl(v: Boolean) { hl = v; st.putStr("te_hl", if (v) "1" else "0") }
    fun saveCsvDelim(v: Int) { csvDelim = v; st.putStr("te_delim", v.toString()) }
    fun saveCsvHeader(v: Boolean) { csvHeader = v; st.putStr("te_csvhdr", if (v) "1" else "0") }
    fun saveCsvQuote(v: Int) { csvQuote = v; st.putStr("te_csvq", v.toString()) }

    fun policy(): ConflictPolicy = when (pol) { 1 -> ConflictPolicy.OVERWRITE; 2 -> ConflictPolicy.SKIP; else -> ConflictPolicy.RENAME }
}

@Composable
internal fun rememberEditorPrefs(): EditorPrefs {
    val ctx = LocalContext.current
    val ep = remember { EditorPrefs(SettingsStore(ctx)) }
    // default output folder from Tool Settings, same as the Asset Converter
    LaunchedEffect(Unit) {
        if (ep.out == null) defaultOutFolder()?.let { ep.out = it.first; ep.outName = it.second }
    }
    return ep
}

/** Per-document choices: encoding and line ending when saving. */
@Stable
internal class DocFormat {
    var saveEnc by mutableStateOf("same")
    /** auto = follow the original file, lf, crlf */
    var eol by mutableStateOf("auto")
}

internal fun encLabel(te: TextEditStr, e: String): String = when (e) {
    "auto" -> te.encAuto
    "same" -> te.encSame
    "utf8" -> "UTF-8"
    "utf8bom" -> "UTF-8 (BOM)"
    "sjis" -> "Shift-JIS"
    "gbk" -> "GBK"
    "big5" -> "Big5"
    "euckr" -> "EUC-KR"
    "utf16le" -> "UTF-16 LE (BOM)"
    "utf16be" -> "UTF-16 BE (BOM)"
    else -> e
}

internal fun encDisplay(te: TextEditStr, d: TxtDoc.Loaded): String =
    encLabel(te, if (d.enc == "utf8" && d.bom) "utf8bom" else d.enc)

/** Auto-draft of unsaved changes (stored in the app's private folder). */
internal object Drafts {
    private fun file(ctx: Context, key: String): java.io.File {
        val dir = java.io.File(ctx.filesDir, "text_drafts")
        dir.mkdirs()
        return java.io.File(dir, Integer.toHexString(key.hashCode()) + "_" + key.length)
    }

    fun save(ctx: Context, key: String, text: String) {
        try { file(ctx, key).writeText(text, Charsets.UTF_8) } catch (e: Exception) { }
    }

    fun load(ctx: Context, key: String): String? = try {
        val f = file(ctx, key)
        if (f.isFile) f.readText(Charsets.UTF_8) else null
    } catch (e: Exception) {
        null
    }

    fun clear(ctx: Context, key: String) {
        try { file(ctx, key).delete() } catch (e: Exception) { }
    }
}

// ======================= Create File / Upload File (replaces File/Folder mode) =======================
