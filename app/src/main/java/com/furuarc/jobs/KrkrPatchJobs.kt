package com.furuarc.jobs

import android.net.Uri
import android.provider.DocumentsContract
import com.furuarc.core.kirikiri.KrkrPatch
import com.furuarc.core.kirikiri.PbdConvert
import com.furuarc.engine.Engine
import com.furuarc.settings.Lang
import com.furuarc.storage.ChannelSource
import com.furuarc.storage.TreeWriter
import java.io.File
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class KrkrPatchState(
    val inName: String? = null,
    val outName: String? = null,
    val running: Boolean = false,
    val listing: Boolean = false,
    val label: String = "",
    val step: Int = 0,
    val steps: Int = 0,
    val results: List<KrkrPatch.ArchiveResult> = emptyList(),
    val plugins: Map<String, Int> = emptyMap(),
    val finished: Boolean = false,
    val error: String? = null,
)

/** Kirikiroid2 patch for classic KiriKiri games (see [KrkrPatch]): converts every XP3 of a game folder into a plain XP3 in another folder. */
object KrkrPatchJobs : KrkrJobRunner("krkrpatch", false)

/** Kirikiroid2 patch for KiriKiri Z games: same conversion; archives that use Hxv4 are recognised and reported. */
object KrkrZJobs : KrkrJobRunner("krkrz", true)

open class KrkrJobRunner(private val workName: String, private val z: Boolean) {
    private val _state = MutableStateFlow(KrkrPatchState())
    val state: StateFlow<KrkrPatchState> = _state.asStateFlow()
    private var job: Job? = null
    private var inTree: Uri? = null
    private var outTree: Uri? = null

    private class Ref(val path: String, val uri: Uri)

    private fun name(u: Uri) = DocumentsContract.getTreeDocumentId(u).substringAfterLast(':').ifEmpty { "/" }

    fun pickIn(uri: Uri) {
        cancel(); inTree = uri
        _state.value = _state.value.copy(inName = name(uri), results = emptyList(), plugins = emptyMap(), finished = false, error = null)
    }

    fun pickOut(uri: Uri) {
        cancel(); outTree = uri
        _state.value = _state.value.copy(outName = name(uri), results = emptyList(), plugins = emptyMap(), finished = false, error = null)
    }

    fun cancel() { job?.cancel(); job = null }

    fun clear() { cancel(); inTree = null; outTree = null; _state.value = KrkrPatchState() }

    private fun listXp3(root: Uri, out: MutableList<Ref>) {
        val resolver = Engine.app.contentResolver
        val proj = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME, DocumentsContract.Document.COLUMN_MIME_TYPE,
        )
        fun walk(docId: String, prefix: String) {
            val kids = DocumentsContract.buildChildDocumentsUriUsingTree(root, docId)
            val dirs = ArrayList<Pair<String, String>>()
            resolver.query(kids, proj, null, null, null)?.use { c ->
                while (c.moveToNext()) {
                    val did = c.getString(0) ?: continue
                    val nm = c.getString(1) ?: continue
                    if (c.getString(2) == DocumentsContract.Document.MIME_TYPE_DIR) dirs.add(Pair(did, nm))
                    else if (nm.lowercase().endsWith(".xp3") || (z && nm.lowercase().endsWith(".pbd"))) out.add(Ref(prefix + nm, DocumentsContract.buildDocumentUriUsingTree(root, did)))
                }
            }
            for ((d, n) in dirs) walk(d, "$prefix$n/")
        }
        walk(DocumentsContract.getTreeDocumentId(root), "")
    }

    /** Loose packed data file (.pbd) of a KiriKiri Z game: writes "<name>.k2.tjs" next to it in the output folder. */
    private fun convertPbd(r: Ref, writer: TreeWriter): KrkrPatch.ArchiveResult {
        return try {
            val bytes = Engine.app.contentResolver.openInputStream(r.uri)?.use { it.readBytes() } ?: throw java.io.IOException("open")
            if (bytes.size > 8 * 1024 * 1024) return KrkrPatch.ArchiveResult(r.path, 1, "pbd", listOf("skipped (too large)"), 0, 0, null)
            val t = PbdConvert.toTjs(bytes)
                ?: return KrkrPatch.ArchiveResult(r.path, 1, "pbd", listOf("not converted (encrypted or unknown format)"), 0, 0, null)
            val data = byteArrayOf(0xFF.toByte(), 0xFE.toByte()) + t.toByteArray(Charsets.UTF_16LE)
            val o = writer.open(r.path + ".k2.tjs") ?: throw java.io.IOException("output")
            o.stream.use { it.write(data) }
            KrkrPatch.ArchiveResult(r.path, 1, "pbd", listOf("-> " + r.path.substringAfterLast('/') + ".k2.tjs"), 0, data.size.toLong(), null)
        } catch (e: Exception) {
            KrkrPatch.ArchiveResult(r.path, 1, "pbd", emptyList(), 0, 0, e.message ?: e.javaClass.simpleName)
        }
    }

    fun start() {
        val inUri = inTree ?: return
        val outUri = outTree ?: return
        cancel()
        _state.update { it.copy(running = true, listing = true, finished = false, results = emptyList(), plugins = emptyMap(), error = null, step = 0, steps = 0, label = "") }
        job = Engine.scope.launch {
            val ctx = coroutineContext
            val work = File(Engine.app.cacheDir, workName)
            try {
                work.deleteRecursively(); work.mkdirs()
                val refs = ArrayList<Ref>()
                listXp3(inUri, refs)
                refs.sortBy { it.path.lowercase() }
                _state.update { it.copy(listing = false, steps = refs.size) }
                val writer = TreeWriter(Engine.app, outUri)
                val plugins = HashMap<String, Int>()
                val results = ArrayList<KrkrPatch.ArchiveResult>()
                for ((i, r) in refs.withIndex()) {
                    ctx.ensureActive()
                    _state.update { it.copy(step = i, label = r.path) }
                    if (r.path.lowercase().endsWith(".pbd")) {
                        results.add(convertPbd(r, writer))
                        _state.update { it.copy(results = results.toList()) }
                        continue
                    }
                    val outFile = File(work, "out.xp3")
                    val res = try {
                        val pfd = Engine.app.contentResolver.openFileDescriptor(r.uri, "r") ?: throw java.io.IOException("open")
                        ChannelSource(pfd).use { src ->
                            KrkrPatch.convert(
                                src, r.path, outFile, File(work, "tmp"), plugins,
                                { d, t, f -> _state.update { s -> s.copy(label = r.path + " (" + (d + 1).coerceAtMost(t) + "/" + t + ") " + f.substringAfterLast('/')) } },
                                { !ctx.isActive },
                                z,
                            )
                        }
                    } catch (e: kotlin.coroutines.cancellation.CancellationException) {
                        throw e
                    } catch (e: Throwable) {
                        com.furuarc.core.log.ErrorLog.e("KrkrPatch", "job failed", e)
                        KrkrPatch.ArchiveResult(r.path, 0, "?", emptyList(), 0, 0, e.message ?: e.javaClass.simpleName)
                    }
                    var final = res
                    if (res.error == null) {
                        try {
                            val o = writer.open(r.path) ?: throw java.io.IOException("output")
                            o.stream.use { os -> outFile.inputStream().use { it.copyTo(os, 1 shl 16) } }
                        } catch (e: Throwable) {
                            com.furuarc.core.log.ErrorLog.e("KrkrPatch", "job failed", e)
                            final = KrkrPatch.ArchiveResult(res.name, res.files, res.mode, res.patched, res.bad, res.outSize, e.message ?: e.javaClass.simpleName)
                        }
                    }
                    outFile.delete()
                    results.add(final)
                    _state.update { it.copy(results = results.toList(), plugins = plugins.toMap()) }
                }
                _state.update { it.copy(running = false, finished = true, step = refs.size, label = "") }
            } catch (e: kotlin.coroutines.cancellation.CancellationException) {
                _state.update { it.copy(running = false, listing = false) }
                throw e
            } catch (e: Throwable) {
                com.furuarc.core.log.ErrorLog.e("KrkrPatch", "job failed", e)
                _state.update { it.copy(running = false, listing = false, error = e.message ?: e.javaClass.simpleName) }
            } finally {
                work.deleteRecursively()
            }
        }
    }

    fun reportText(): String {
        val st = _state.value
        val id = Engine.lang == Lang.ID
        val sb = StringBuilder()
        sb.append(if (id) "Patch Kirikiroid2\n" else "Kirikiroid2 patch\n")
        sb.append(if (id) "Folder game: " else "Game folder: ").append(st.inName ?: "-").append('\n')
        for (r in st.results) {
            sb.append("- ").append(r.name).append(": ").append(r.mode).append(", ").append(r.files).append(if (id) " file" else " files")
            if (r.patched.isNotEmpty()) sb.append(", patched: ").append(r.patched.joinToString())
            if (r.bad > 0) sb.append(", checksum mismatch: ").append(r.bad)
            if (r.error != null) sb.append(", ERROR: ").append(r.error)
            sb.append('\n')
        }
        if (st.plugins.isNotEmpty()) {
            sb.append(if (id) "Plugin yang masih dipanggil skrip:\n" else "Plugins still requested by scripts:\n")
            for ((k, v) in st.plugins.toSortedMap()) sb.append("- ").append(k).append(" (").append(v).append("x)\n")
        }
        return sb.toString()
    }
}
