package com.furuarc.core.media

/*
 * WMV output (ASF container, WMV2 video + WMA2 audio). Android has no WMV encoder, so this uses a small FFmpeg build
 * (tools/ffmpeg/build-ffmpeg.sh) that is packed in the APK as jniLibs/<abi>/libffmpeg.so and started as a process.
 * Without that file (a build made without the script) the conversion reports that WMV is not included.
 */

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.IOException

object FfmpegWmv {
    /** The FFmpeg program of this APK, or null if this build does not contain it. */
    fun binary(ctx: Context): File? =
        File(ctx.applicationInfo.nativeLibraryDir, "libffmpeg.so").takeIf { it.isFile }

    private class Probe(val durationSec: Double, val fps: Double, val w: Int, val h: Int, val hasAudio: Boolean)

    private val DURATION = Regex("Duration:\\s*(\\d+):(\\d+):(\\d+(?:\\.\\d+)?)")
    private val VIDEO = Regex("Video:.*?,\\s*(\\d{2,5})x(\\d{2,5})")
    private val FPS = Regex("(\\d+(?:\\.\\d+)?)\\s*fps")

    private fun probe(bin: File, input: File): Probe {
        val p = ProcessBuilder(bin.absolutePath, "-hide_banner", "-nostdin", "-i", input.absolutePath).redirectErrorStream(true).start()
        val text = p.inputStream.bufferedReader().use { it.readText() }
        p.waitFor()
        val d = DURATION.find(text)?.let { it.groupValues[1].toInt() * 3600.0 + it.groupValues[2].toInt() * 60.0 + it.groupValues[3].toDouble() } ?: 0.0
        val vLine = text.lineSequence().firstOrNull { it.contains("Video:") } ?: throw IOException("Tidak ada trek video di file ini")
        val vm = VIDEO.find(vLine)
        val fps = FPS.find(vLine)?.groupValues?.get(1)?.toDoubleOrNull() ?: 30.0
        return Probe(d, if (fps < 1.0) 30.0 else fps, vm?.groupValues?.get(1)?.toInt() ?: 0, vm?.groupValues?.get(2)?.toInt() ?: 0, text.contains("Audio:"))
    }

    fun convert(ctl: MediaCtl, src: Uri, o: VideoOpts, sink: () -> java.io.OutputStream?): Int {
        val bin = binary(ctl.ctx) ?: throw IOException("Encoder WMV tidak ada di build aplikasi ini (FFmpeg tidak disertakan)")
        val inF = File.createTempFile("wmvin", ".tmp", ctl.tmpDir)
        val outF = File.createTempFile("wmvout", ".wmv", ctl.tmpDir)
        try {
            ctl.ctx.contentResolver.openInputStream(src)?.use { i -> inF.outputStream().use { i.copyTo(it, 256 * 1024) } }
                ?: throw IOException("File sumber tidak bisa dibuka")
            ctl.check()
            val pr = probe(bin, inF)
            var ow = pr.w
            var oh = pr.h
            val s = o.shortSide
            if (s > 0 && minOf(pr.w, pr.h) > s) {
                val k = s.toDouble() / minOf(pr.w, pr.h)
                ow = Math.round(pr.w * k).toInt(); oh = Math.round(pr.h * k).toInt()
            }
            ow = maxOf(2, ow and 1.inv()); oh = maxOf(2, oh and 1.inv())
            val outFps = if (o.fps > 0 && o.fps < pr.fps) o.fps.toDouble() else pr.fps
            var kbps = if (o.kbps > 0) o.kbps.toLong() else (ow.toDouble() * oh * outFps * 0.15 / 1000).toLong().coerceIn(300L, 50_000L)
            if (o.targetBytes <= 0L && o.qualityPct in 1..99) kbps = (kbps * o.qualityPct / 100).coerceAtLeast(100L)
            if (o.targetBytes > 0L && pr.durationSec > 0.0) {
                val total = (o.targetBytes * 8 / pr.durationSec / 1000).toLong()
                kbps = (total - (if (o.keepAudio && pr.hasAudio) 128L else 0L)).coerceIn(100L, 50_000L)
            }
            val vf = if (s > 0)
                "scale='if(gt(min(iw,ih),$s),trunc(iw*$s/min(iw,ih)/2)*2,trunc(iw/2)*2)':'if(gt(min(iw,ih),$s),trunc(ih*$s/min(iw,ih)/2)*2,trunc(ih/2)*2)',setsar=1"
            else "scale='trunc(iw/2)*2':'trunc(ih/2)*2',setsar=1"
            val cmd = ArrayList<String>()
            cmd += listOf(bin.absolutePath, "-y", "-hide_banner", "-nostdin", "-loglevel", "error", "-nostats", "-progress", "pipe:1", "-i", inF.absolutePath, "-map", "0:v:0")
            val audio = o.keepAudio && pr.hasAudio
            if (audio) cmd += listOf("-map", "0:a:0")
            cmd += listOf("-vf", vf)
            if (o.fps > 0 && o.fps < pr.fps) cmd += listOf("-r", o.fps.toString())
            cmd += listOf("-c:v", "wmv2", "-b:v", "${kbps}k")
            if (audio) cmd += listOf("-c:a", "wmav2", "-b:a", "128k", "-ar", "44100", "-ac", "2") else cmd += "-an"
            cmd += listOf("-f", "asf", outF.absolutePath)

            val proc = ProcessBuilder(cmd).directory(ctl.tmpDir).start()
            val err = StringBuilder()
            val errThread = Thread { try { proc.errorStream.bufferedReader().forEachLine { if (err.length < 4000) err.append(it).append('\n') } } catch (e: Exception) { } }
            errThread.start()
            try {
                proc.inputStream.bufferedReader().forEachLine { line ->
                    if (ctl.cancelled()) { proc.destroy(); throw MediaCancelled() }
                    if (line.startsWith("out_time_us=") && pr.durationSec > 0.0) {
                        val us = line.substringAfter('=').trim().toLongOrNull() ?: return@forEachLine
                        ctl.progress((us / 1_000_000.0 / pr.durationSec).coerceIn(0.0, 1.0).toFloat() * 0.98f)
                    }
                }
                val code = proc.waitFor()
                errThread.join(2000)
                if (code != 0) throw IOException("FFmpeg gagal ($code): " + err.toString().trim().takeLast(300))
            } finally {
                proc.destroy()
            }
            ctl.check()
            val os = sink() ?: return MEDIA_SKIP
            copyFileTo(outF, os)
            ctl.progress(1f)
            return MEDIA_OK
        } finally {
            inF.delete(); outF.delete()
        }
    }
}
