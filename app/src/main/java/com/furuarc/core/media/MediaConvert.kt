package com.furuarc.core.media

/*
 * Media Asset Converter engine. Everything uses built-in Android APIs (BitmapFactory, MediaCodec, MediaMuxer, EGL),
 * with no extra libraries. As a consequence, output formats are limited by the encoders Android provides:
 *  - Image : PNG, JPG, WEBP
 *  - Audio : M4A (AAC), OGG (Opus, Android 10+), WAV (PCM 16-bit); MP3, FLAC, OGG (Vorbis) via pure-Java encoders (AudioWriters.kt)
 *  - Video : MP4 (H.264 or H.265), WebM (VP9, if the device has the encoder)
 *  - Text  : UTF-8 <-> Shift-JIS/GBK/Big5/EUC-KR/EUC-JP
 */

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.os.Build
import java.io.File
import java.io.FileInputStream
import java.io.OutputStream
import java.util.concurrent.Semaphore

/** Thrown when the user cancels the process. */
class MediaCancelled : RuntimeException("cancelled")

/** Result of converting one file. */
const val MEDIA_OK = 0

const val MEDIA_SAME = 1

const val MEDIA_SKIP = 2

/** Context of one job: Context, temp folder, cancellation check, and a 0..1 progress reporter. */
class MediaCtl(
    val ctx: Context,
    val tmpDir: File,
    val cancelled: () -> Boolean,
    val progress: (Float) -> Unit,
) {
    /**
     * For a conversion that makes several files from one source: opens a file by [name] inside a folder named like the result
     * (null result = skipped). Set by the job runner; null where the caller can only take one output stream.
     */
    var folderSink: ((String) -> OutputStream?)? = null

    fun check() {
        if (cancelled()) throw MediaCancelled()
    }

    /** Progress reporter mapped onto the [from]..[to] range of the parent progress. */
    fun sub(from: Float, to: Float): MediaCtl =
        MediaCtl(ctx, tmpDir, cancelled) { p -> progress(from + (to - from) * p.coerceIn(0f, 1f)) }.also { it.folderSink = folderSink }
}

internal fun copyFileTo(f: File, os: OutputStream) {
    os.use { out -> FileInputStream(f).use { ins -> ins.copyTo(out, 256 * 1024) } }
}

internal fun findTrack(ex: MediaExtractor, prefix: String): Int {
    for (i in 0 until ex.trackCount) {
        val m = ex.getTrackFormat(i).getString(MediaFormat.KEY_MIME) ?: continue
        if (m.startsWith(prefix)) return i
    }
    return -1
}

internal fun fmtInt(f: MediaFormat, key: String, def: Int): Int =
    try { if (f.containsKey(key)) f.getInteger(key) else def } catch (e: Exception) { def }

internal fun fmtFloat(f: MediaFormat, key: String, def: Float): Float {
    if (!f.containsKey(key)) return def
    return try { f.getInteger(key).toFloat() } catch (e: Exception) {
        try { f.getFloat(key) } catch (e2: Exception) { def }
    }
}

internal fun fmtLong(f: MediaFormat, key: String, def: Long): Long =
    try { if (f.containsKey(key)) f.getLong(key) else def } catch (e: Exception) { def }

// ============================================================ Image ============================================================

/** "Follow Source" mapping: the output format matching the source extension, or null if Android cannot encode it. */
object MediaFormats {
    fun audio(ext: String): Int? = when (ext.lowercase()) {
        "m4a" -> 0
        "opus" -> if (Build.VERSION.SDK_INT >= 29) 1 else null
        "wav" -> 2
        "mp3" -> 3
        "flac" -> 4
        "ogg", "oga" -> 5
        else -> null
    }

    fun image(ext: String): Int? = when (ext.lowercase()) { "png" -> 0; "jpg", "jpeg" -> 1; "webp" -> 2; else -> null }

    fun video(ext: String): Int? = when (ext.lowercase()) { "mp4", "m4v" -> 0; "webm" -> 2; "wmv", "asf" -> 3; else -> null }
}

/** File grouping for the Mixed Asset Converter: 0 audio, 1 image, 2 video, -1 unrecognized. Video extensions are checked first (e.g. .mp4 = video). */
object MixedConv {
    val EXTS: Set<String> get() = VideoConv.EXTS + AudioConv.EXTS + ImageConv.EXTS

    fun classOf(name: String): Int {
        val e = name.substringAfterLast('.', "").lowercase()
        return when {
            VideoConv.EXTS.contains(e) -> 2
            AudioConv.EXTS.contains(e) -> 0
            ImageConv.EXTS.contains(e) -> 1
            else -> -1
        }
    }

    /** Processing order: audio, images, files copied as-is, then video (slowest, so results appear sooner). */
    fun rank(name: String): Int = when (classOf(name)) { 0 -> 0; 1 -> 1; 2 -> 3; else -> 2 }

    /** Video is processed one at a time (hardware codec); other files may run in parallel. */
    val videoGate = java.util.concurrent.Semaphore(1)
}
