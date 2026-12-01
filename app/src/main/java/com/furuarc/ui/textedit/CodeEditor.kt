package com.furuarc.ui.textedit

// ======================= collapsible sections (hide / unhide) =======================

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.text.Editable
import android.text.InputType
import android.text.Layout
import android.text.Spanned
import android.text.TextWatcher
import android.text.style.ForegroundColorSpan
import android.util.TypedValue
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.furuarc.core.text.Highlight
import com.furuarc.core.text.TxtDoc
import com.furuarc.i18n.TextEditStr
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.ControlRadius
import com.furuarc.ui.components.SecondaryButton
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.rememberScrollState
import com.furuarc.ui.media.CheckRow
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.components.Rounded

internal class HlSpan(color: Int) : ForegroundColorSpan(color)

/** Single thread (large stack) to compute syntax highlighting off the main thread. */
private val HL_EXEC: java.util.concurrent.ExecutorService = java.util.concurrent.Executors.newSingleThreadExecutor { r ->
    val t = Thread(null, r, "furuarc-highlight", 16L * 1024 * 1024)
    t.isDaemon = true
    t
}

internal class CodeEditText(c: Context) : EditText(c) {
    var onSel: ((Int, Int) -> Unit)? = null
    var showLines = false
    var showWs = false
    var gutterBg = 0
    var gutterFg = 0
    var digits = 2
    private val dens = c.resources.displayMetrics.density
    private val gPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var cacheOff = 0
    private var cacheLine = 1

    override fun onSelectionChanged(selStart: Int, selEnd: Int) {
        super.onSelectionChanged(selStart, selEnd)
        onSel?.invoke(selStart, selEnd)
    }

    fun resetLineCache() { cacheOff = 0; cacheLine = 1 }

    private fun gutterPx(): Int {
        if (!showLines) return 0
        gPaint.typeface = Typeface.MONOSPACE
        gPaint.textSize = this.textSize * 0.8f
        return (gPaint.measureText("0") * digits + 14f * dens).toInt()
    }

    fun applyPadding() {
        setPadding(gutterPx() + (10 * dens).toInt(), (8 * dens).toInt(), (10 * dens).toInt(), (8 * dens).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!showLines && !showWs) return
        val lay = this.layout ?: return
        val txt = this.text ?: return
        try {
            val top = this.extendedPaddingTop
            val first = lay.getLineForVertical(scrollY - top).coerceAtLeast(0)
            val last = lay.getLineForVertical(scrollY + height - top).coerceAtMost(lay.lineCount - 1)
            if (showWs) drawWhitespace(canvas, lay, txt, first, last, top)
            if (showLines) drawGutter(canvas, lay, txt, first, last, top)
        } catch (e: Exception) {
            // extra drawing must not make the editor fail
        }
    }

    private fun drawWhitespace(canvas: Canvas, lay: Layout, txt: CharSequence, first: Int, last: Int, top: Int) {
        gPaint.color = gutterFg
        gPaint.alpha = 150
        gPaint.typeface = Typeface.MONOSPACE
        gPaint.textSize = this.textSize
        gPaint.textAlign = Paint.Align.LEFT
        val spaceW = gPaint.measureText(" ")
        val padL = this.compoundPaddingLeft.toFloat()
        var budget = 3000
        for (i in first..last) {
            val s = lay.getLineStart(i)
            val e = lay.getLineEnd(i)
            val base = (lay.getLineBaseline(i) + top).toFloat()
            var o = s
            while (o < e && budget > 0) {
                val ch = txt[o]
                if (ch == ' ' || ch == '\t' || ch == '\n') {
                    budget--
                    val x = padL + lay.getPrimaryHorizontal(o)
                    if (ch == ' ') canvas.drawText("·", x + spaceW * 0.25f, base, gPaint)
                    else if (ch == '\t') canvas.drawText("→", x, base, gPaint)
                    else canvas.drawText("¶", x, base, gPaint)
                }
                o++
            }
        }
        gPaint.alpha = 255
    }

    private fun drawGutter(canvas: Canvas, lay: Layout, txt: CharSequence, first: Int, last: Int, top: Int) {
        val gw = gutterPx().toFloat()
        gPaint.style = Paint.Style.FILL
        gPaint.color = gutterBg
        canvas.drawRect(scrollX.toFloat(), scrollY.toFloat(), scrollX + gw, (scrollY + height).toFloat(), gPaint)
        gPaint.color = gutterFg
        gPaint.typeface = Typeface.MONOSPACE
        gPaint.textSize = this.textSize * 0.8f
        gPaint.textAlign = Paint.Align.RIGHT
        val startOff = lay.getLineStart(first)
        var line: Int
        var from: Int
        if (startOff >= cacheOff) { line = cacheLine; from = cacheOff } else { line = 1; from = 0 }
        for (k in from until startOff) if (txt[k] == '\n') line++
        cacheOff = startOff
        cacheLine = line
        for (i in first..last) {
            val s = lay.getLineStart(i)
            val isStart = s == 0 || txt[s - 1] == '\n'
            if (i > first && isStart) line++
            if (isStart) canvas.drawText(line.toString(), scrollX + gw - 6f * dens, (lay.getLineBaseline(i) + top).toFloat(), gPaint)
        }
    }
}

/** Editor controller: the text lives in the EditText (not Compose state) so large files stay smooth. */
internal class EditorCtl {
    var et: CodeEditText? = null
    var pending: String? = null
    var programmatic = false

    fun text(): String = et?.text?.toString() ?: pending ?: ""

    fun setText(s: String, keepSel: Boolean = true) {
        val e = et
        if (e == null) { pending = s; return }
        val keep = if (keepSel) e.selectionStart.coerceAtLeast(0) else 0
        programmatic = true
        try {
            e.setText(s)
            e.setSelection(keep.coerceIn(0, s.length))
        } finally {
            programmatic = false
        }
    }

    fun select(a: Int, b: Int) {
        val e = et ?: return
        val len = e.text?.length ?: 0
        e.requestFocus()
        e.setSelection(a.coerceIn(0, len), b.coerceIn(0, len))
    }

    fun selection(): IntArray {
        val e = et ?: return intArrayOf(0, 0)
        val a = e.selectionStart.coerceAtLeast(0)
        val b = e.selectionEnd.coerceAtLeast(0)
        return intArrayOf(minOf(a, b), maxOf(a, b))
    }

    var kind: String? = null
    var hlOn = true
    var hlColors = IntArray(Highlight.ROLES)
    private var hlKey = ""

    /** Recompute the line-number column width (digit count) and redraw. */
    fun refreshGutter() {
        val e = et ?: return
        val cs = e.text ?: return
        if (e.showLines) {
            val d = maxOf(2, TxtDoc.lineCount(cs).toString().length)
            if (d != e.digits) e.digits = d
        }
        e.applyPadding()
        e.invalidate()
    }

    /** Called when a new EditText is created so highlighting is recomputed for it. */
    fun resetHl() { hlKey = "" }

    /** Set the type and colors; re-highlights only if something changed. */
    fun configureHl(kind: String?, on: Boolean, colors: IntArray) {
        val key = (kind ?: "-") + on + colors.joinToString(",")
        this.kind = kind; hlOn = on; hlColors = colors
        if (key != hlKey) { hlKey = key; rehighlight() }
    }

    private val hlGen = java.util.concurrent.atomic.AtomicInteger(0)

    private fun clearHl(ed: Editable) {
        try {
            for (sp in ed.getSpans(0, ed.length, HlSpan::class.java)) ed.removeSpan(sp)
        } catch (e: Exception) {
            // highlighting must not make the editor fail
        }
    }

    /**
     * Re-highlight. Color block computation runs on a separate thread (does not freeze the screen and cannot
     * crash the app if the regex runs out of stack); only applying the result happens on the main thread.
     */
    fun rehighlight() {
        val e = et ?: return
        val ed = e.text ?: return
        val k = kind
        val gen = hlGen.incrementAndGet()
        if (!hlOn || k == null || ed.length > Highlight.MAX_CHARS) { clearHl(ed); return }
        val snap = ed.toString()
        val colors = hlColors
        HL_EXEC.execute {
            if (gen != hlGen.get()) return@execute
            val spans = Highlight.spans(snap, k)
            e.post {
                if (gen != hlGen.get() || et !== e) return@post
                val cur = e.text ?: return@post
                try {
                    clearHl(cur)
                    val len = cur.length
                    for (sp in spans) {
                        val a = sp.start.coerceIn(0, len)
                        val b = sp.end.coerceIn(0, len)
                        if (b > a) cur.setSpan(HlSpan(colors[sp.role]), a, b, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    }
                } catch (t: Throwable) {
                    // skip: text is shown without color
                }
            }
        }
    }

    fun insertAtCursor(s: String) {
        val e = et ?: return
        val a = minOf(e.selectionStart.coerceAtLeast(0), e.selectionEnd.coerceAtLeast(0))
        val b = maxOf(e.selectionStart.coerceAtLeast(0), e.selectionEnd.coerceAtLeast(0))
        e.text?.replace(a, b, s)
        e.setSelection((a + s.length).coerceAtMost(e.text?.length ?: 0))
    }

    /** Replace the range [a, b) with [s] through the Editable (recorded as a user change). */
    fun replaceRange(a: Int, b: Int, s: String) {
        val e = et ?: return
        e.text?.replace(a, b, s)
    }
}

/** Undo/redo history based on text copies (limited by count and total characters). */
internal class TextHistory {
    private val snaps = ArrayList<String>()
    private var idx = -1
    private var chars = 0L

    fun reset(s: String) {
        snaps.clear(); snaps.add(s); idx = 0; chars = s.length.toLong()
    }

    fun commit(s: String) {
        if (idx >= 0 && snaps[idx] == s) return
        while (snaps.size > idx + 1) chars -= snaps.removeAt(snaps.size - 1).length
        snaps.add(s); idx++; chars += s.length
        while ((snaps.size > 60 || chars > 80_000_000L) && snaps.size > 1) {
            chars -= snaps.removeAt(0).length; idx--
        }
    }

    fun undo(current: String): String? {
        commit(current)
        if (idx <= 0) return null
        idx--
        return snaps[idx]
    }

    fun redo(): String? {
        if (idx < 0 || idx >= snaps.size - 1) return null
        idx++
        return snaps[idx]
    }
}

@Composable
internal fun CodeEditor(
    ctl: EditorCtl,
    fontSp: Int,
    wrap: Boolean,
    modifier: Modifier,
    onChanged: () -> Unit,
    onSelection: (Int, Int) -> Unit,
    kind: String? = null,
    highlight: Boolean = true,
    showLines: Boolean = false,
    showWs: Boolean = false,
    readOnly: Boolean = false,
) {
    val p = LocalPalette.current
    val hlColors = intArrayOf(
        p.muted.toArgb(),
        (if (p.dark) 0xFF81C784 else 0xFF2E7D32).toInt(),
        (if (p.dark) 0xFFFFB74D else 0xFFE65100).toInt(),
        (if (p.dark) 0xFFCE93D8 else 0xFF7B1FA2).toInt(),
        p.accent.toArgb(),
        (if (p.dark) 0xFF4FC3F7 else 0xFF0277BD).toInt(),
    )
    val density = LocalDensity.current.density
    val accentArgb = p.accent.toArgb()
    val latestChanged by rememberUpdatedState(onChanged)
    val latestSel by rememberUpdatedState(onSelection)
    Box(modifier.border(1.dp, p.outline, RoundedCornerShape(ControlRadius))) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { c ->
                val et = CodeEditText(c)
                et.background = null
                et.typeface = Typeface.MONOSPACE
                et.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                et.imeOptions = EditorInfo.IME_FLAG_NO_EXTRACT_UI
                et.setSingleLine(false)
                et.gravity = Gravity.TOP or Gravity.START
                et.setPadding((10 * density).toInt(), (8 * density).toInt(), (10 * density).toInt(), (8 * density).toInt())
                et.isVerticalScrollBarEnabled = true
                // a finger swipe inside the editor scrolls its own text (not the page behind it) as long as it can still scroll
                et.setOnTouchListener { v, ev ->
                    when (ev.actionMasked) {
                        android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_MOVE ->
                            if (v.canScrollVertically(1) || v.canScrollVertically(-1) || v.canScrollHorizontally(1) || v.canScrollHorizontally(-1))
                                v.parent?.requestDisallowInterceptTouchEvent(true)
                        android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL ->
                            v.parent?.requestDisallowInterceptTouchEvent(false)
                    }
                    false
                }
                et.highlightColor = (accentArgb and 0x00FFFFFF) or 0x59000000
                if (Build.VERSION.SDK_INT >= 29) {
                    val cursor = GradientDrawable()
                    cursor.setColor(accentArgb)
                    cursor.setSize((2 * density).toInt().coerceAtLeast(2), (20 * density).toInt())
                    et.textCursorDrawable = cursor
                }
                ctl.pending?.let {
                    ctl.programmatic = true
                    et.setText(it)
                    ctl.programmatic = false
                    ctl.pending = null
                }
                val hlRun = Runnable { ctl.rehighlight(); ctl.refreshGutter() }
                if (readOnly) {
                    et.keyListener = null
                    et.setTextIsSelectable(true)
                    et.showSoftInputOnFocus = false
                }
                et.addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                    override fun afterTextChanged(s: Editable?) {
                        et.resetLineCache()
                        et.removeCallbacks(hlRun)
                        et.postDelayed(hlRun, 400)
                        if (!ctl.programmatic) latestChanged()
                    }
                })
                et.onSel = { a, b -> latestSel(a, b) }
                ctl.et = et
                ctl.resetHl()
                et
            },
            update = { et ->
                et.setTextColor(p.text.toArgb())
                et.setTextSize(TypedValue.COMPLEX_UNIT_SP, fontSp.toFloat())
                et.setHorizontallyScrolling(!wrap)
                val gutterChanged = et.showLines != showLines
                et.showLines = showLines
                et.showWs = showWs
                et.gutterBg = p.background.toArgb()
                et.gutterFg = p.muted.toArgb()
                if (gutterChanged) ctl.refreshGutter() else et.invalidate()
                ctl.configureHl(kind, highlight, hlColors)
            },
        )
    }
}

// ======================= Find & Replace =======================

/** State of the Find & Replace panel for one editor. */
@Stable
internal class FindState(private val te: TextEditStr, private val ctl: EditorCtl) {
    var open by mutableStateOf(false)
    var q by mutableStateOf("")
    var rep by mutableStateOf("")
    var caseS by mutableStateOf(false)
    var useRe by mutableStateOf(false)
    var msg by mutableStateOf<String?>(null)

    private fun query() = TxtDoc.Query(q, caseS, useRe)

    fun step(forward: Boolean) {
        val query = query()
        if (TxtDoc.regexError(query) != null) { msg = te.badRegex; return }
        if (q.isEmpty()) { msg = null; return }
        val t = ctl.text()
        val sel = ctl.selection()
        val r = if (forward) TxtDoc.findNext(t, query, sel[1]) else TxtDoc.findPrev(t, query, sel[0])
        if (r == null) { msg = te.noMatch; return }
        ctl.select(r[0], r[1])
        msg = te.matchCount(TxtDoc.count(t, query))
    }

    fun replaceCurrent() {
        if (q.isEmpty()) return
        val query = query()
        if (TxtDoc.regexError(query) != null) { msg = te.badRegex; return }
        val t = ctl.text()
        val sel = ctl.selection()
        val hit = if (sel[1] > sel[0]) TxtDoc.findNext(t, query, sel[0]) else null
        if (hit != null && hit[0] == sel[0] && hit[1] == sel[1]) {
            val r = TxtDoc.replaceOne(t.substring(sel[0], sel[1]), query, rep)
            if (r == null) { msg = te.badRegex; return }
            ctl.replaceRange(sel[0], sel[1], r)
            val n = TxtDoc.findNext(ctl.text(), query, sel[0] + r.length)
            if (n != null) ctl.select(n[0], n[1])
            msg = null
        } else {
            step(true)
        }
    }

    /** true if the text changed. */
    fun replaceAll(): Boolean {
        if (q.isEmpty()) return false
        val query = query()
        val r = TxtDoc.replaceAll(ctl.text(), query, rep)
        if (r == null) { msg = te.badRegex; return false }
        if (r.second == 0) { msg = te.noMatch; return false }
        ctl.setText(r.first)
        msg = te.replacedCount(r.second)
        return true
    }
}

/** Find & Replace panel (opened/closed with the Find button). */
@Composable
internal fun FindPanel(te: TextEditStr, f: FindState, readOnly: Boolean = false, onReplaceAll: () -> Unit) {
    val p = LocalPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        AppTextField(value = f.q, onValueChange = { f.q = it; f.msg = null }, label = te.findLabel, mono = true)
        if (!readOnly) AppTextField(value = f.rep, onValueChange = { f.rep = it }, label = te.replaceLabel, mono = true)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { CheckRow(te.caseSensitive, f.caseS) { f.caseS = it } }
            Box(Modifier.weight(1f)) { CheckRow(te.useRegex, f.useRe) { f.useRe = it } }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { SecondaryButton("‹") { f.step(false) } }
            Box(Modifier.weight(2.2f)) { SecondaryButton(te.nextBtn) { f.step(true) } }
            if (!readOnly) Box(Modifier.weight(2f)) { SecondaryButton(te.replaceBtn) { f.replaceCurrent() } }
            if (!readOnly) Box(Modifier.weight(2.4f)) { SecondaryButton(te.replaceAllBtn) { onReplaceAll() } }
        }
        val m = f.msg
        if (m != null) Text(m, color = p.muted, fontSize = 12.sp)
    }
}

private val SYMBOLS = listOf("⇥", "{", "}", "[", "]", "(", ")", "\"", "'", ":", ";", "=", "<", ">", "/", "\\", "#", "*", "_", "-", "&", "|", "!", "?", ",", "`")

/** Row of symbol buttons above the keyboard; tap to insert at the cursor position (⇥ = Tab). */
@Composable
internal fun SymbolBar(ctl: EditorCtl) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (sym in SYMBOLS) {
            Box(
                Modifier.clip(Rounded.r8).background(p.card).border(1.dp, p.outline, Rounded.r8)
                    .clickable { ctl.insertAtCursor(if (sym == "⇥") "\t" else sym) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(sym, color = p.text, fontSize = 16.sp, fontFamily = FontFamily.Monospace)
            }
        }
    }
}
