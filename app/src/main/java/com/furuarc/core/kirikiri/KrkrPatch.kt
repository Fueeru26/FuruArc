package com.furuarc.core.kirikiri

import com.furuarc.core.check.FileSource
import com.furuarc.core.common.Entry
import com.furuarc.core.common.Options
import com.furuarc.core.common.PackInput
import com.furuarc.core.common.RandomSource
import com.furuarc.core.common.readFully
import com.furuarc.formats.Xp3Format
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.OutputStream
import java.util.zip.Adler32

/**
 * Kirikiroid2 patch for classic KiriKiri (KiriKiri 2) games: every XP3 archive is rewritten as a plain archive
 * (the per-file XOR key is removed), and the Windows-only signature check (sigcheck.dll in release.ks) and the "<exe name>.cf" existence check are taken out.
 *
 * The key is detected with the Adler-32 checksum stored in the archive index, which is the checksum of the PLAIN data:
 * the right mode is the one where the decrypted data matches it (no encryption, the low byte of the file's own Adler-32,
 * or one constant byte).
 */
object KrkrPatch {
    class ArchiveResult(
        val name: String,
        val files: Int,
        /** "plain", "per-file", "xor:NN", "empty" or "?" */
        val mode: String,
        val patched: List<String>,
        /** files whose decrypted data did not match the stored checksum */
        val bad: Int,
        val outSize: Long,
        val error: String?,
    ) {
        val ok: Boolean get() = error == null && bad == 0
    }

    private class AdlerSink(private val out: OutputStream?) : OutputStream() {
        val adler = Adler32()
        var size = 0L
        override fun write(b: Int) { adler.update(b); out?.write(b); size++ }
        override fun write(b: ByteArray, off: Int, len: Int) { adler.update(b, off, len); out?.write(b, off, len); size += len }
        override fun flush() { out?.flush() }
        override fun close() { out?.close() }
    }

    private val MEDIA = setOf(
        "ogg", "tlg", "png", "jpg", "jpeg", "bmp", "webp", "wav", "mp3", "mpg", "mpeg", "wmv", "avi", "mp4", "m4a", "flac", "gif", "ttf", "otf", "webm",
    )
    private val TEXT_EXT = setOf("ks", "tjs", "txt", "csv", "ini", "asd", "ma", "cf")

    private fun adlerOf(b: ByteArray, key: Int): Long {
        val a = Adler32()
        if (key == 0) a.update(b, 0, b.size)
        else {
            val t = ByteArray(b.size) { (b[it].toInt() xor key).toByte() }
            a.update(t, 0, t.size)
        }
        return a.value
    }

    private fun readRaw(src: RandomSource, e: Entry): ByteArray {
        val bo = ByteArrayOutputStream(maxOf(16, e.size.toInt()))
        Xp3Format.extract(src, e, bo, Options())
        return bo.toByteArray()
    }

    /**
     * The "$$$ This is a protected archive. $$$ ..." entry that some publishers put first in an XP3: its size and checksum are
     * deliberately wrong (a decoy for extraction tools). It is not a game file, so it is skipped when detecting the key and not copied.
     */
    fun isDecoy(e: Entry): Boolean = e.name.startsWith("\$\$\$ This is a protected archive")

    /** null = not recognised, 0 = not encrypted, [Xp3Format.ADLER_KEY] = per-file key, 1..255 = one XOR byte for all files. */
    fun detectMode(src: RandomSource, entries: List<Entry>): Int? {
        var cand = entries.filter { it.size in 16..262144 && Xp3Format.expectedChecksum(it) != null }
        // an archive of only big files: use the smallest few
        if (cand.isEmpty()) cand = entries.filter { it.size in 16..(8L shl 20) && Xp3Format.expectedChecksum(it) != null }.sortedBy { it.size }.take(4)
        if (cand.isEmpty()) return null
        val step = maxOf(1, cand.size / 16)
        val sample = cand.filterIndexed { i, _ -> i % step == 0 }.take(16)
        var plain = 0
        var adl = 0
        val raws = ArrayList<Pair<ByteArray, Long>>()
        for (e in sample) {
            val stored = Xp3Format.expectedChecksum(e)!!
            val raw = readRaw(src, e)
            raws.add(Pair(raw, stored))
            if (adlerOf(raw, 0) == stored) plain++
            else {
                val ak = (stored and 0xff).toInt()
                if (ak != 0 && adlerOf(raw, ak) == stored) adl++
            }
        }
        val n = sample.size
        if (plain * 5 >= n * 3) return 0
        if (adl * 5 >= n * 3) return Xp3Format.ADLER_KEY
        // one constant byte for every file (try on the smallest files only)
        val votes = IntArray(256)
        val small = raws.filter { it.first.size <= 65536 }.sortedBy { it.first.size }.take(4)
        for ((raw, stored) in small) for (k in 1..255) if (adlerOf(raw, k) == stored) votes[k]++
        var best = 1
        for (k in 2..255) if (votes[k] > votes[best]) best = k
        if (small.isNotEmpty() && votes[best] * 5 >= small.size * 3) return best
        return null
    }

    /**
     * Cxdec Hxv4 archives store every file under a synthetic name (one to five characters in U+5000..U+8FFF, base 16384),
     * the real name is a hash that only the game knows (see KrkrDumpX-rs, hxv4_fake_name).
     */
    fun isHxv4Name(name: String): Boolean {
        if (name.isEmpty() || name.length > 5) return false
        if (name.length > 1 && name.last().code == 0x5000) return false
        return name.all { it.code in 0x5000..0x8FFF }
    }

    fun isHxv4(entries: List<Entry>): Boolean = entries.isNotEmpty() && entries.count { isHxv4Name(it.name) } * 10 >= entries.size * 9

    fun modeName(m: Int?): String = when (m) {
        null -> "?"
        0 -> "plain"
        Xp3Format.ADLER_KEY -> "per-file"
        else -> "xor:" + String.format("%02X", m)
    }

    // ---------- script patches ----------

    private class Text(val s: String, val charset: java.nio.charset.Charset, val bom: ByteArray)

    private fun decode(b: ByteArray): Text? {
        fun starts(vararg v: Int) = b.size >= v.size && v.indices.all { (b[it].toInt() and 0xff) == v[it] }
        return when {
            starts(0xFF, 0xFE) -> Text(String(b, 2, b.size - 2, Charsets.UTF_16LE), Charsets.UTF_16LE, byteArrayOf(0xFF.toByte(), 0xFE.toByte()))
            starts(0xFE, 0xFF) -> Text(String(b, 2, b.size - 2, Charsets.UTF_16BE), Charsets.UTF_16BE, byteArrayOf(0xFE.toByte(), 0xFF.toByte()))
            starts(0xEF, 0xBB, 0xBF) -> Text(String(b, 3, b.size - 3, Charsets.UTF_8), Charsets.UTF_8, byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
            b.size >= 4 && b[1].toInt() == 0 && b[3].toInt() == 0 -> Text(String(b, Charsets.UTF_16LE), Charsets.UTF_16LE, ByteArray(0))
            else -> Text(String(b, Charsets.UTF_8), Charsets.UTF_8, ByteArray(0))
        }
    }

    private const val RELEASE_KS =
        "[eval exp=\"tf.debugsys = 'release'\"]\r\n\r\n[iscript]\r\n\r\nvar\tRELEASE\t\t= true;\r\n\r\n" +
            "// FuruArc: the signature check (sigcheck.dll) was removed. Kirikiroid2 cannot load Windows plugins and the archives were rebuilt.\r\n\r\n" +
            "[endscript]\r\n\r\n[return]\r\n"

    /** release.ks that loads sigcheck.dll: replaced by a version without the check. null = nothing to change. */
    fun patchReleaseKs(b: ByteArray): ByteArray? {
        val t = decode(b) ?: return null
        if (!t.s.contains("sigcheck.dll", ignoreCase = true)) return null
        return t.bom + RELEASE_KS.toByteArray(t.charset)
    }

    private const val AFTERINIT_ORIG = "AfterInit_k2orig.tjs"

    /**
     * Replaces sysscn/AfterInit.tjs (the original is kept as AfterInit_k2orig.tjs and run from here). Kirikiroid2 throws
     * "Not a function or invalid method/property type" inside resetSysArgRadioMenuParent (it indexes kag[] with a void menu name),
     * which stops the game at start. The helper only arranges Windows menu items, so an error in it is logged and skipped.
     * WIN32Dialog.MB_YESNO / messageBox (voice index repair prompt etc.) come from a Windows plugin and are replaced by constants and a messageBox that answers Yes / OK. registerHotKey / unregisterHotKey (print-screen hotkey) are stubbed to succeed.
     * Scripts.loadDataPack / saveDataPack / makeDataPackDigest (KiriKiri Z only) get stand-ins, backed by the .pbd -> .k2.tjs copies this patch adds. If the global SystemAction (normally created by KAGWindow_createMenus when the window opens) is missing, it is created the same way before the original script runs.
     */
    private val AFTERINIT_WRAP = """// FuruArc: Kirikiroid2 fix. The original script is AfterInit_k2orig.tjs.
(function () {
	// 1) menu helper: TJS has no closures, so the original is kept in a global
	global.FuruArcOrigReset = global.resetSysArgRadioMenuParent;
	if (typeof global.FuruArcOrigReset == "Object") {
		global.resetSysArgRadioMenuParent = function (*) {
			try {
				return (global.FuruArcOrigReset incontextof this)(*);
			} catch (ex) {
				Debug.message("resetSysArgRadioMenuParent skipped: " + ex.message);
			}
		};
	}
	// 2) WIN32Dialog: its constants and messageBox come from a Windows plugin; give them a simple stand-in (Yes / OK)
	if (typeof global.WIN32Dialog == "Object") {
		var w = global.WIN32Dialog;
		var cn = ["MB_OK", "MB_OKCANCEL", "MB_YESNOCANCEL", "MB_YESNO", "MB_ICONERROR", "MB_ICONQUESTION", "MB_ICONWARNING", "MB_ICONINFORMATION", "IDOK", "IDCANCEL", "IDYES", "IDNO"];
		var cv = [0, 1, 3, 4, 16, 32, 48, 64, 1, 2, 6, 7];
		for (var i = 0; i < cn.count; i++) {
			try {
				if (typeof w[cn[i]] == "undefined") w[cn[i]] = cv[i];
			} catch (ex) {
				Debug.message("WIN32Dialog." + cn[i] + " not set: " + ex.message);
			}
		}
		try {
			if (typeof w.messageBox == "undefined") {
				w.messageBox = function (win, text, caption, type) {
					Debug.message("WIN32Dialog.messageBox: " + text);
					return ((type & 15) == 4 || (type & 15) == 3) ? 6 : 1;
				};
			}
		} catch (ex) {
			Debug.message("WIN32Dialog.messageBox not set: " + ex.message);
		}
	}
	// 3) global hotkeys (print screen) exist only on Windows: pretend the registration worked
	var targets = [global.kag, global.Window, global.KAGWindow];
	for (var j = 0; j < targets.count; j++) {
		var t = targets[j];
		if (typeof t != "Object") continue;
		try {
			t.registerHotKey = function (*) { return true; };
			t.unregisterHotKey = function (*) { return true; };
		} catch (ex) {
			Debug.message("registerHotKey not set: " + ex.message);
		}
	}
	// 5) Scripts.loadDataPack / saveDataPack / makeDataPackDigest exist only in KiriKiri Z. Packed data (.pbd) was converted to "<name>.k2.tjs" by this patch; data the game saves is written as text
	try {
		global.FuruArcPackLog = "";
		if (typeof Scripts.loadDataPack == "undefined") {
			Scripts.loadDataPack = function (name, opt) {
				try {
					var f = name + ".k2.tjs";
					var p = "";
					if (Storages.isExistentStorage(f)) p = f;
					else if (Storages.isExistentStorage("uipsd/" + f)) p = "uipsd/" + f;
					else if (Storages.isExistentStorage(System.exePath + "uipsd/" + f)) p = System.exePath + "uipsd/" + f;
					else if (Storages.isExistentStorage(System.exePath + f)) p = System.exePath + f;
					if (p != "") {
						var r = Scripts.evalStorage(p);
						global.FuruArcPackLog += name + "=ok ";
						return r;
					}
					global.FuruArcPackLog += name + "=no-k2 ";
					Debug.message("loadDataPack: no converted copy (" + f + ") for " + name);
				} catch (ex) {
					global.FuruArcPackLog += name + "=ERR(" + ex.message.substring(0, 40) + ") ";
					Debug.message("loadDataPack failed: " + name + ": " + ex.message);
				}
				// failed: PSD-style callers (they pass an options object) read .count of the result, so give them an empty array
				if (typeof opt == "Object") return [];
			};
		}
		if (typeof Scripts.saveDataPack == "undefined") {
			Scripts.saveDataPack = function (name, obj, opt) {
				try {
					obj.saveStruct(name);
				} catch (ex) {
					Debug.message("saveDataPack failed: " + name + ": " + ex.message);
				}
			};
		}
		if (typeof Scripts.makeDataPackDigest == "undefined") {
			Scripts.makeDataPackDigest = function (*) { return 0; };
		}
	} catch (ex) {
		Debug.message("Scripts.loadDataPack not set: " + ex.message);
	}
	// 4) SystemAction is created by KAGWindow_createMenus when the window opens; if it is missing here, create it the same way
	if (typeof global.SystemAction != "Object") {
		Debug.message("FuruArc: SystemAction missing (class: " + typeof global.SystemActionClass + ", kag: " + typeof global.kag + ", createMenus: " + typeof global.KAGWindow_createMenus + ")");
		try {
			if (typeof global.KAGWindow_createMenus == "Object" && typeof global.kag == "Object") (global.KAGWindow_createMenus incontextof global.kag)();
		} catch (ex) {
			Debug.message("KAGWindow_createMenus failed: " + ex.message);
		}
		if (typeof global.SystemAction != "Object" && typeof global.SystemActionClass == "Object" && typeof global.kag == "Object") {
			try {
				var sa = new global.SystemActionClass(global.kag);
				global.kag.systemActionInstance = sa;
				global.SystemAction = sa;
				if (typeof global.kag.add == "Object") global.kag.add(sa);
			} catch (ex) {
				Debug.message("SystemAction not created: " + ex.message);
			}
		}
	}
})();
Scripts.execStorage("AfterInit_k2orig.tjs");
"""

    private val CF_CHECK = Regex("""Storages\.chopStorageExt\(\s*System\.exeName\s*\)\s*\+\s*(["'])\.cf\1""")

    /**
     * Some games refuse to start when "<exe name>.cf" is missing. Kirikiroid2 has no exe name, so the check always fails.
     * The path is replaced by one that exists (startup.tjs); the .cf file is only tested for existence by these scripts.
     * null = nothing to change.
     */
    fun patchCfCheck(b: ByteArray): ByteArray? {
        val t = decode(b) ?: return null
        if (!CF_CHECK.containsMatchIn(t.s)) return null
        val s2 = CF_CHECK.replace(t.s) { "\"startup.tjs\" /* FuruArc: .cf check skipped */" }
        return t.bom + s2.toByteArray(t.charset)
    }

    /**
     * KiriKiri Z games that also support KiriKiri 2 (they have `@if (kirikiriz)` branches and a k2compat/ folder) must take the
     * KiriKiri Z branch. Without the macro Kirikiroid2 runs the KiriKiri 2 branch, which needs windowEx.dll
     * (Window.registerExEvent), so the first error ends the game silently through the game's own System.exceptionHandler.
     * The macro is set in its own script block (Scripts.exec) so it applies to every script compiled afterwards.
     */
    private const val KZ_LINES =
        "// FuruArc: Kirikiroid2 fix. Take the KiriKiri Z branch of the scripts; registerExEvent comes from windowEx.dll (Windows only).\r\n" +
            "try { if (typeof global.Window.registerExEvent != \"Object\") global.Window.registerExEvent = function () {}; } catch (e) { try { global.Window.registerExEvent = function () {}; } catch (e2) {} }\r\n" +
            "Scripts.exec(\"@set (kirikiriz=1)\");\r\n"

    fun usesKirikiriZMacro(b: ByteArray): Boolean = decode(b)?.s?.contains("kirikiriz") == true

    /**
     * startup.tjs with the lines above in front of everything. The original bytes are kept untouched (the file is often Shift-JIS
     * without a BOM, so it is not decoded and re-encoded). null = already there.
     */
    fun patchKirikiriZStartup(b: ByteArray): ByteArray? {
        fun starts(vararg v: Int) = b.size >= v.size && v.indices.all { (b[it].toInt() and 0xff) == v[it] }
        val ascii = KZ_LINES.toByteArray(Charsets.US_ASCII)
        val marker = "FuruArc: Kirikiroid2 fix. Take the KiriKiri Z branch"
        return when {
            starts(0xFF, 0xFE) -> {
                if (String(b, 2, b.size - 2, Charsets.UTF_16LE).contains(marker)) null
                else b.copyOfRange(0, 2) + KZ_LINES.toByteArray(Charsets.UTF_16LE) + b.copyOfRange(2, b.size)
            }
            starts(0xFE, 0xFF) -> {
                if (String(b, 2, b.size - 2, Charsets.UTF_16BE).contains(marker)) null
                else b.copyOfRange(0, 2) + KZ_LINES.toByteArray(Charsets.UTF_16BE) + b.copyOfRange(2, b.size)
            }
            starts(0xEF, 0xBB, 0xBF) -> {
                if (String(b, Charsets.ISO_8859_1).contains(marker)) null
                else b.copyOfRange(0, 3) + ascii + b.copyOfRange(3, b.size)
            }
            b.size >= 4 && b[1].toInt() == 0 && b[3].toInt() == 0 -> {
                if (String(b, Charsets.UTF_16LE).contains(marker)) null else KZ_LINES.toByteArray(Charsets.UTF_16LE) + b
            }
            else -> if (String(b, Charsets.ISO_8859_1).contains(marker)) null else ascii + b
        }
    }

    private val DLL = Regex("""([A-Za-z0-9_\-]+)\.(dll|tpm)""", RegexOption.IGNORE_CASE)

    /** Plugin files a script still asks for (commented lines are ignored). */
    fun scanPlugins(b: ByteArray, into: MutableMap<String, Int>) {
        val t = decode(b) ?: return
        for (line in t.s.lineSequence()) {
            val ln = line.trimStart()
            if (ln.startsWith(";") || ln.startsWith("//")) continue
            for (m in DLL.findAll(ln)) {
                val n = m.value.lowercase()
                into[n] = (into[n] ?: 0) + 1
            }
        }
    }

    // ---------- conversion ----------

    /**
     * Rewrites one archive as a plain one into [outFile]. [tmpDir] holds the decrypted files while the new archive is built.
     * [plugins] collects the plugin files that scripts still ask for.
     */
    fun convert(
        src: RandomSource,
        name: String,
        outFile: File,
        tmpDir: File,
        plugins: MutableMap<String, Int>,
        progress: (done: Int, total: Int, file: String) -> Unit,
        cancelled: () -> Boolean,
        z: Boolean = false,
    ): ArchiveResult {
        tmpDir.deleteRecursively()
        tmpDir.mkdirs()
        try {
            val all = Xp3Format.list(src, Options())
            val decoys = all.count { isDecoy(it) }
            val entries = all.filterNot { isDecoy(it) }
            if (entries.isEmpty()) {
                // an empty archive is copied as it is
                outFile.outputStream().use { o ->
                    var pos = 0L
                    while (pos < src.length) {
                        val n = minOf(65536L, src.length - pos).toInt()
                        o.write(src.readFully(pos, n)); pos += n
                    }
                }
                return ArchiveResult(name, 0, "empty", emptyList(), 0, outFile.length(), null)
            }
            if (isHxv4(entries)) return ArchiveResult(name, entries.size, "hxv4", emptyList(), 0, 0, "hxv4")
            val mode = detectMode(src, entries)
                ?: return ArchiveResult(name, entries.size, "?", emptyList(), 0, 0, "unknown encryption")
            val key = if (mode == 0) null else mode
            val patched = ArrayList<String>()
            if (decoys > 0) patched.add("protected-archive decoy x$decoys")
            val orig = HashMap<String, Long>()
            var bad = 0
            var kzMacro = false
            var startupIdx = -1
            val files = ArrayList<File>()
            for ((i, e) in entries.withIndex()) {
                if (cancelled()) throw java.util.concurrent.CancellationException()
                progress(i, entries.size, e.name)
                val f = File(tmpDir, "$i.bin")
                val stored = Xp3Format.expectedChecksum(e)
                val sink = AdlerSink(f.outputStream().buffered(1 shl 16))
                sink.use { Xp3Format.extract(src, e, it, Options(xorKey = key)) }
                if (stored != null && sink.adler.value != stored) bad++
                val low = e.name.lowercase()
                val ext = low.substringAfterLast('.', "")
                var changed = false
                if (ext in TEXT_EXT && f.length() <= 4L * 1024 * 1024) {
                    var bytes = f.readBytes()
                    if (low.substringAfterLast('/') == "release.ks") {
                        patchReleaseKs(bytes)?.let { bytes = it; f.writeBytes(it); patched.add(e.name); changed = true }
                    }
                    if (ext == "ks" || ext == "tjs") {
                        patchCfCheck(bytes)?.let { bytes = it; f.writeBytes(it); patched.add(e.name); changed = true }
                        scanPlugins(bytes, plugins)
                        if (z && !kzMacro && usesKirikiriZMacro(bytes)) kzMacro = true
                    }
                    if (z && low == "startup.tjs") startupIdx = i
                }
                if (!changed && stored != null) orig[e.name] = stored
                files.add(f)
            }
            val names = entries.map { it.name }.toMutableList()
            if (z && kzMacro && startupIdx >= 0 && entries.any { it.name.lowercase().startsWith("k2compat/") }) {
                val sf = files[startupIdx]
                patchKirikiriZStartup(sf.readBytes())?.let {
                    sf.writeBytes(it)
                    orig.remove(entries[startupIdx].name)
                    patched.add("${entries[startupIdx].name} (KiriKiri Z branch + registerExEvent)")
                }
            }
            if (z) {
                // KiriKiri Z games: wrap the failing menu helper so that a Kirikiroid2 menu error does not stop the game
                val ai = names.indexOfFirst { it.lowercase() == "sysscn/afterinit.tjs" }
                if (ai >= 0) {
                    val oldName = names[ai]
                    val newName = oldName.substringBeforeLast('/', "") .let { if (it.isEmpty()) "" else "$it/" } + AFTERINIT_ORIG
                    names[ai] = newName
                    orig.remove(oldName)?.let { orig[newName] = it }
                    val wf = File(tmpDir, "afterinit_wrap.bin")
                    wf.writeBytes(byteArrayOf(0xFF.toByte(), 0xFE.toByte()) + AFTERINIT_WRAP.toByteArray(Charsets.UTF_16LE))
                    files.add(wf)
                    names.add(oldName)
                    patched.add("$oldName (Kirikiroid2 menu fix)")
                }
                // packed UI data (.pbd, "TJS/ns0"): Kirikiroid2 has no Scripts.loadDataPack, so every file also gets a TJS copy "<name>.k2.tjs"
                var pbdN = 0
                for ((i, e) in entries.withIndex()) {
                    if (!e.name.lowercase().endsWith(".pbd")) continue
                    val pf = files[i]
                    if (pf.length() > 8L * 1024 * 1024) continue
                    val t = PbdConvert.toTjs(pf.readBytes()) ?: continue
                    val cf = File(tmpDir, "pbd_$i.bin")
                    cf.writeBytes(byteArrayOf(0xFF.toByte(), 0xFE.toByte()) + t.toByteArray(Charsets.UTF_16LE))
                    files.add(cf)
                    names.add(e.name + ".k2.tjs")
                    pbdN++
                }
                if (pbdN > 0) patched.add("packed data (.pbd) -> TJS x$pbdN")
            }
            val mediaCount = entries.count { it.name.substringAfterLast('.', "").lowercase() in MEDIA }
            val compress = mediaCount * 2 < entries.size
            val inputs = names.indices.map { i -> PackInput(names[i], files[i].length()) { files[i].inputStream() } }
            Xp3Format.pack(inputs, outFile, Options(compress = compress, extra = mapOf("level" to "6"))) { d, t, n -> progress(d, t, n) }

            // read the new archive back and compare every file with the checksum of the original
            var badOut = 0
            FileSource(outFile).use { s2 ->
                val back = Xp3Format.list(s2, Options())
                if (back.size != names.size) return ArchiveResult(name, entries.size, modeName(mode), patched, bad, outFile.length(), "entry count differs")
                for (e in back) {
                    if (cancelled()) throw java.util.concurrent.CancellationException()
                    val sink = AdlerSink(null)
                    Xp3Format.extract(s2, e, sink, Options())
                    val want = orig[e.name] ?: Xp3Format.expectedChecksum(e)
                    if (want == null || sink.adler.value != want) badOut++
                }
            }
            return ArchiveResult(name, entries.size, modeName(mode), patched, bad + badOut, outFile.length(), null)
        } finally {
            tmpDir.deleteRecursively()
        }
    }
}
