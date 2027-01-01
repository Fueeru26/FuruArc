package com.furuarc.core.log

import android.content.Context
import android.os.Build
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Error log in a file that a normal file manager can open: `Android/media/<package>/files/furuarc-error.log`
 * (the app's own media folder; it needs no permission). Failures of operations, crashes, and every time the native (Rust)
 * code was skipped in favour of the Kotlin code are appended, newest last. The file is cut to a second file (`.old`) at 1 MB.
 * Everything here is best effort: logging never throws and never blocks the app for long.
 */
object ErrorLog {
    const val FILE_NAME = "furuarc-error.log"
    private const val MAX_BYTES = 1_000_000L
    private val lock = Any()
    private var ctx: Context? = null
    private var sessionStarted = false
    private var count = 0
    private const val MAX_ENTRIES = 300 // per session: a scan that fails on thousands of files must not fill the storage
    private val fallbackSeen = HashSet<String>()
    private val fmt get() = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

    /** Call once at start (Engine.init); also installs the crash handler, which passes the crash on to the system afterwards. */
    fun init(app: Context) {
        if (ctx != null) return
        ctx = app.applicationContext
        try {
            val prev = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { t, e ->
                write("CRASH", "thread ${t.name}", "app", e)
                prev?.uncaughtException(t, e)
            }
        } catch (_: Throwable) { }
    }

    /** The folder that holds the log (may not exist yet), or null before [init]. */
    fun dir(): File? {
        val c = ctx ?: return null
        val base = try { c.externalMediaDirs.firstOrNull { it != null } } catch (_: Throwable) { null } ?: c.getExternalFilesDir(null) ?: c.filesDir
        return File(base, "files")
    }

    fun file(): File? = dir()?.let { File(it, FILE_NAME) }

    /** A failed operation. [tag] = where (for example "Engine", "Media"). Cancellations are not errors and are ignored. */
    fun e(tag: String, msg: String, t: Throwable? = null) {
        if (t != null && isCancel(t)) return
        write("ERROR", msg, tag, t)
    }

    fun w(tag: String, msg: String, t: Throwable? = null) = write("WARN", msg, tag, t)

    /** The Rust code could not be used and Kotlin took over: logged once per [what] and session, so a loop cannot fill the file. */
    fun nativeFallback(what: String, t: Throwable?) {
        synchronized(lock) { if (!fallbackSeen.add(what)) return }
        write("WARN", "native $what failed, the Kotlin code runs instead", "NativeCore", t)
    }

    /** Removes the log files. */
    fun clear() {
        synchronized(lock) {
            try { file()?.delete(); dir()?.let { File(it, "$FILE_NAME.old").delete() } } catch (_: Throwable) { }
            sessionStarted = false
            count = 0
        }
    }

    private fun isCancel(t: Throwable): Boolean {
        var x: Throwable? = t
        var n = 0
        while (x != null && n++ < 5) {
            val name = x.javaClass.simpleName
            if (name.contains("Cancel") || x is InterruptedException) return true
            x = x.cause
        }
        return false
    }

    private fun header(): String {
        val c = ctx
        val ver = try { c?.packageManager?.getPackageInfo(c.packageName, 0)?.let { "${it.versionName} (${it.versionCode})" } } catch (_: Throwable) { null } ?: "?"
        val nat = try { com.furuarc.core.nativecore.NativeCore.available } catch (_: Throwable) { false }
        return "FuruArc $ver | ${c?.packageName} | Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) | ${Build.MANUFACTURER} ${Build.MODEL} | ${Build.SUPPORTED_ABIS.firstOrNull()} | native=$nat"
    }

    private fun write(level: String, msg: String, tag: String, t: Throwable?) {
        try {
            synchronized(lock) {
                val f = file() ?: return
                if (level != "CRASH") {
                    count++
                    if (count > MAX_ENTRIES + 1) return
                }
                f.parentFile?.mkdirs()
                if (f.exists() && f.length() > MAX_BYTES) {
                    val old = File(f.parentFile, "$FILE_NAME.old")
                    old.delete()
                    f.renameTo(old)
                    sessionStarted = false
                }
                val sb = StringBuilder()
                if (!sessionStarted) {
                    sb.append("\n######## ").append(fmt.format(Date())).append("  ").append(header()).append('\n')
                    sessionStarted = true
                }
                if (count == MAX_ENTRIES + 1) {
                    sb.append("[").append(fmt.format(Date())).append("] WARN ErrorLog: more than $MAX_ENTRIES entries in this session, the rest is not written\n")
                    f.appendText(sb.toString(), Charsets.UTF_8)
                    return
                }
                sb.append("[").append(fmt.format(Date())).append("] ").append(level).append(" ").append(tag).append(": ").append(msg).append('\n')
                if (t != null) {
                    val sw = StringWriter()
                    t.printStackTrace(PrintWriter(sw))
                    val s = sw.toString()
                    sb.append(if (s.length > 6000) s.substring(0, 6000) + "\n... (cut)\n" else s)
                }
                f.appendText(sb.toString(), Charsets.UTF_8)
            }
        } catch (_: Throwable) {
            // the log itself failed: nothing more to do
        }
    }
}
