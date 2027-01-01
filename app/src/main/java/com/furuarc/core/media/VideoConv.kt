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
import android.graphics.SurfaceTexture
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLExt
import android.opengl.EGLSurface
import android.opengl.GLES11Ext
import android.opengl.GLES20
import android.os.Build
import android.view.Surface
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit

/**
 * [format]: 0 MP4 (H.264), 1 MP4 (H.265), 2 WebM (VP9), 3 WMV (FFmpeg, see FfmpegWmv). [shortSide]: shortest side limit in px (0 = original).
 * [kbps]: video bitrate (0 = auto). [fps]: frame rate cap (0 = original, only lowers). [keepAudio]: include audio.
 */
class VideoOpts(val format: Int, val shortSide: Int, val kbps: Int, val fps: Int, val keepAudio: Boolean, val targetBytes: Long = 0L, val qualityPct: Int = 100)

/** Simple EGL + GLES: draws frames from the decoder (SurfaceTexture) onto the encoder's input surface, with automatic scaling. */
private class GlPipe(private val outSurface: Surface, private val w: Int, private val h: Int) {
    private var display: EGLDisplay = EGL14.EGL_NO_DISPLAY
    private var context: EGLContext = EGL14.EGL_NO_CONTEXT
    private var eglSurface: EGLSurface = EGL14.EGL_NO_SURFACE
    private var program = 0
    private var texId = 0
    private var aPos = 0
    private var aTex = 0
    private var uMat = 0
    private val st: SurfaceTexture
    val decoderSurface: Surface
    private val frames = Semaphore(0)
    private val mat = FloatArray(16)
    private val posBuf: FloatBuffer = floatBuf(floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f))
    private val texBuf: FloatBuffer = floatBuf(floatArrayOf(0f, 0f, 1f, 0f, 0f, 1f, 1f, 1f))

    private fun floatBuf(a: FloatArray): FloatBuffer {
        val fb = ByteBuffer.allocateDirect(a.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        fb.put(a)
        fb.position(0)
        return fb
    }

    private fun shader(type: Int, src: String): Int {
        val s = GLES20.glCreateShader(type)
        GLES20.glShaderSource(s, src)
        GLES20.glCompileShader(s)
        val ok = IntArray(1)
        GLES20.glGetShaderiv(s, GLES20.GL_COMPILE_STATUS, ok, 0)
        if (ok[0] == 0) throw IOException("Shader GL gagal dikompilasi")
        return s
    }

    init {
        display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        val ver = IntArray(2)
        if (display == EGL14.EGL_NO_DISPLAY || !EGL14.eglInitialize(display, ver, 0, ver, 1)) throw IOException("EGL tidak bisa diinisialisasi")
        val cfgAttr = intArrayOf(
            EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8, EGL14.EGL_BLUE_SIZE, 8, EGL14.EGL_ALPHA_SIZE, 8,
            EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
            0x3142, 1, // EGL_RECORDABLE_ANDROID
            EGL14.EGL_NONE,
        )
        val cfgs = arrayOfNulls<EGLConfig>(1)
        val num = IntArray(1)
        if (!EGL14.eglChooseConfig(display, cfgAttr, 0, cfgs, 0, 1, num, 0) || num[0] <= 0 || cfgs[0] == null) throw IOException("Konfigurasi EGL tidak ditemukan")
        context = EGL14.eglCreateContext(display, cfgs[0], EGL14.EGL_NO_CONTEXT, intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE), 0)
        eglSurface = EGL14.eglCreateWindowSurface(display, cfgs[0], outSurface, intArrayOf(EGL14.EGL_NONE), 0)
        if (!EGL14.eglMakeCurrent(display, eglSurface, eglSurface, context)) throw IOException("EGL gagal dipakai")

        val vs = shader(
            GLES20.GL_VERTEX_SHADER,
            "uniform mat4 uMat;\nattribute vec4 aPos;\nattribute vec4 aTex;\nvarying vec2 vTex;\n" +
                "void main() { gl_Position = aPos; vTex = (uMat * aTex).xy; }",
        )
        val fs = shader(
            GLES20.GL_FRAGMENT_SHADER,
            "#extension GL_OES_EGL_image_external : require\nprecision mediump float;\nvarying vec2 vTex;\n" +
                "uniform samplerExternalOES sTex;\nvoid main() { gl_FragColor = texture2D(sTex, vTex); }",
        )
        program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vs)
        GLES20.glAttachShader(program, fs)
        GLES20.glLinkProgram(program)
        val linked = IntArray(1)
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, linked, 0)
        if (linked[0] == 0) throw IOException("Program GL gagal di-link")
        aPos = GLES20.glGetAttribLocation(program, "aPos")
        aTex = GLES20.glGetAttribLocation(program, "aTex")
        uMat = GLES20.glGetUniformLocation(program, "uMat")

        val t = IntArray(1)
        GLES20.glGenTextures(1, t, 0)
        texId = t[0]
        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, texId)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)

        st = SurfaceTexture(texId)
        st.setOnFrameAvailableListener { frames.release() }
        decoderSurface = Surface(st)
    }

    /** Call before releaseOutputBuffer(render = true). */
    fun prepareFrame() {
        frames.drainPermits()
    }

    fun awaitFrame() {
        if (!frames.tryAcquire(5, TimeUnit.SECONDS)) throw IOException("Frame video tidak sampai ke GL (timeout)")
    }

    fun draw(ptsNs: Long) {
        st.updateTexImage()
        st.getTransformMatrix(mat)
        GLES20.glViewport(0, 0, w, h)
        GLES20.glClearColor(0f, 0f, 0f, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
        GLES20.glUseProgram(program)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, texId)
        GLES20.glUniformMatrix4fv(uMat, 1, false, mat, 0)
        GLES20.glEnableVertexAttribArray(aPos)
        GLES20.glVertexAttribPointer(aPos, 2, GLES20.GL_FLOAT, false, 8, posBuf)
        GLES20.glEnableVertexAttribArray(aTex)
        GLES20.glVertexAttribPointer(aTex, 2, GLES20.GL_FLOAT, false, 8, texBuf)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        GLES20.glDisableVertexAttribArray(aPos)
        GLES20.glDisableVertexAttribArray(aTex)
        EGLExt.eglPresentationTimeANDROID(display, eglSurface, ptsNs)
        EGL14.eglSwapBuffers(display, eglSurface)
    }

    fun release() {
        try {
            if (display != EGL14.EGL_NO_DISPLAY) {
                EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
                if (eglSurface != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(display, eglSurface)
                if (context != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(display, context)
                EGL14.eglReleaseThread()
                EGL14.eglTerminate(display)
            }
        } catch (e: Exception) { }
        try { decoderSurface.release() } catch (e: Exception) { }
        try { st.release() } catch (e: Exception) { }
        try { outSurface.release() } catch (e: Exception) { }
    }
}

object VideoConv {
    val EXTS = setOf("mp4", "mkv", "webm", "3gp", "mov", "m4v", "ts", "avi", "flv", "ogv", "wmv", "asf")

    fun outExt(format: Int): String = when (format) { 2 -> "webm"; 3 -> "wmv"; else -> "mp4" }

    private fun containerOf(format: Int): Int =
        if (format == 2) MediaMuxer.OutputFormat.MUXER_OUTPUT_WEBM else MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4

    fun convert(ctl: MediaCtl, src: Uri, o: VideoOpts, sink: () -> OutputStream?): Int {
        if (o.format == 3) return FfmpegWmv.convert(ctl, src, o, sink)
        val vTmp = File.createTempFile("vid", ".tmp", ctl.tmpDir)
        val aTmp = File.createTempFile("aud", ".tmp", ctl.tmpDir)
        val fTmp = File.createTempFile("fin", ".tmp", ctl.tmpDir)
        try {
            val rot = encodeVideo(ctl.sub(0f, 0.8f), src, o, vTmp)
            var result = vTmp
            if (o.keepAudio) {
                val audioSrc = prepareAudio(ctl.sub(0.8f, 0.93f), src, o, aTmp)
                if (audioSrc != null) {
                    muxVideoAudio(ctl.sub(0.93f, 1f), vTmp, audioSrc.first, audioSrc.second, fTmp, containerOf(o.format), rot)
                    result = fTmp
                }
            }
            ctl.check()
            val os = sink() ?: return MEDIA_SKIP
            copyFileTo(result, os)
            ctl.progress(1f)
            return MEDIA_OK
        } finally {
            vTmp.delete(); aTmp.delete(); fTmp.delete()
        }
    }

    private fun audioMime(ctx: Context, src: Uri): String? {
        val ex = MediaExtractor()
        try {
            ex.setDataSource(ctx, src, null)
            val t = findTrack(ex, "audio/")
            if (t < 0) return null
            return ex.getTrackFormat(t).getString(MediaFormat.KEY_MIME)
        } finally {
            try { ex.release() } catch (e: Exception) { }
        }
    }

    /**
     * Prepares the audio source for muxing. Returns (Uri, File?) : if File is non-null the audio is read from that file
     * (conversion result), otherwise directly from [src] (copied without re-encoding). Null = no audio.
     */
    private fun prepareAudio(ctl: MediaCtl, src: Uri, o: VideoOpts, tmp: File): Pair<Uri, File?>? {
        val mime = audioMime(ctl.ctx, src) ?: return null
        val webm = o.format == 2
        if (!webm && mime == "audio/mp4a-latm") return Pair(src, null)
        if (webm && (mime == "audio/opus" || mime == "audio/vorbis")) return Pair(src, null)
        if (webm && Build.VERSION.SDK_INT < 29) return null // WebM needs Opus; the Opus encoder only exists from Android 10
        AudioConv.convertToFile(ctl, src, AudioOpts(if (webm) 1 else 0, 128, 0, 0, 100), tmp)
        return Pair(src, tmp)
    }

    private fun encodeVideo(ctl: MediaCtl, src: Uri, o: VideoOpts, dst: File): Int {
        val ex = MediaExtractor()
        var dec: MediaCodec? = null
        var enc: MediaCodec? = null
        var muxer: MediaMuxer? = null
        var gl: GlPipe? = null
        var muxStarted = false
        try {
            try {
                ex.setDataSource(ctl.ctx, src, null)
            } catch (e: Exception) {
                throw IOException("Format file tidak didukung (${e.message})")
            }
            val tr = findTrack(ex, "video/")
            if (tr < 0) throw IOException("Tidak ada trek video di file ini")
            ex.selectTrack(tr)
            val fmt = ex.getTrackFormat(tr)
            val mime = fmt.getString(MediaFormat.KEY_MIME) ?: throw IOException("Trek video tidak dikenal")
            val w = fmtInt(fmt, MediaFormat.KEY_WIDTH, 0)
            val h = fmtInt(fmt, MediaFormat.KEY_HEIGHT, 0)
            if (w <= 0 || h <= 0) throw IOException("Ukuran video tidak diketahui")
            val rot = ((fmtInt(fmt, MediaFormat.KEY_ROTATION, 0) % 360) + 360) % 360
            val durUs = fmtLong(fmt, MediaFormat.KEY_DURATION, 0L)
            val srcFps = fmtFloat(fmt, MediaFormat.KEY_FRAME_RATE, 30f).let { if (it < 1f) 30f else it }

            var ow = w
            var oh = h
            if (o.shortSide > 0) {
                val s = minOf(w, h)
                if (s > o.shortSide) {
                    val k = o.shortSide.toDouble() / s
                    ow = Math.round(w * k).toInt()
                    oh = Math.round(h * k).toInt()
                }
            }
            ow = maxOf(2, ow and 1.inv())
            oh = maxOf(2, oh and 1.inv())
            val dropFps = o.fps > 0 && o.fps < srcFps
            val outFps = if (o.fps > 0 && o.fps < srcFps) o.fps else Math.round(srcFps).coerceIn(1, 120)
            val factor = when (o.format) { 1 -> 0.07; 2 -> 0.08; else -> 0.1 }
            var bitrate = if (o.kbps > 0) o.kbps * 1000 else (ow.toDouble() * oh * outFps * factor).toLong().coerceIn(200_000L, 50_000_000L).toInt()
            if (o.targetBytes <= 0L && o.qualityPct in 1..99) bitrate = (bitrate.toLong() * o.qualityPct / 100).coerceAtLeast(100_000L).toInt()
            if (o.targetBytes > 0L && durUs > 0L) {
                // compress: bitrate is computed from the target size (minus an estimated 128 kbps of audio), overriding the bitrate choice
                val total = (o.targetBytes * 8 / (durUs / 1_000_000.0)).toLong()
                bitrate = (total - (if (o.keepAudio) 128_000L else 0L)).coerceIn(100_000L, 50_000_000L).toInt()
            }
            val emime = when (o.format) { 1 -> "video/hevc"; 2 -> "video/x-vnd.on2.vp9"; else -> "video/avc" }

            val e = try { MediaCodec.createEncoderByType(emime) } catch (x: Exception) { throw IOException("Perangkat ini tidak punya encoder video $emime") }
            enc = e
            val ef = MediaFormat.createVideoFormat(emime, ow, oh)
            ef.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            ef.setInteger(MediaFormat.KEY_BIT_RATE, bitrate)
            ef.setInteger(MediaFormat.KEY_FRAME_RATE, outFps)
            ef.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            try {
                ef.setInteger(MediaFormat.KEY_PRIORITY, 1) // 1 = not realtime: the encoder runs as fast as possible
                ef.setInteger(MediaFormat.KEY_OPERATING_RATE, Short.MAX_VALUE.toInt())
            } catch (x: Exception) { }
            val inSurface: Surface = try {
                e.configure(ef, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                val surf = e.createInputSurface()
                e.start()
                surf
            } catch (x: Exception) {
                throw IOException("Encoder video menolak pengaturan ini (${ow}x$oh, ${bitrate / 1000} kbps): ${x.message}")
            }

            val g = GlPipe(inSurface, ow, oh)
            gl = g

            // Rotation is left to metadata (orientation hint) in the output file, not applied by the decoder
            fmt.setInteger(MediaFormat.KEY_ROTATION, 0)
            val d = try { MediaCodec.createDecoderByType(mime) } catch (x: Exception) { throw IOException("Perangkat tidak bisa mendekode video $mime") }
            dec = d
            try {
                fmt.setInteger(MediaFormat.KEY_PRIORITY, 1)
                fmt.setInteger(MediaFormat.KEY_OPERATING_RATE, Short.MAX_VALUE.toInt())
            } catch (x: Exception) { }
            try {
                d.configure(fmt, g.decoderSurface, null, 0)
                d.start()
            } catch (x: Exception) {
                throw IOException("Gagal memulai decoder video $mime: ${x.message}")
            }

            val mx = MediaMuxer(dst.absolutePath, containerOf(o.format))
            muxer = mx
            if (o.format != 2) mx.setOrientationHint(rot)
            var vTrack = -1

            val einfo = MediaCodec.BufferInfo()
            fun drainEnc(eos: Boolean) {
                var idle = 0
                while (true) {
                    val oi = e.dequeueOutputBuffer(einfo, if (eos) 10_000L else 0L)
                    if (oi == MediaCodec.INFO_TRY_AGAIN_LATER) {
                        if (!eos) return
                        if (++idle > 3000) throw IOException("Encoder video tidak merespons")
                    } else if (oi == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        vTrack = mx.addTrack(e.outputFormat)
                        mx.start()
                        muxStarted = true
                    } else if (oi >= 0) {
                        val ob = e.getOutputBuffer(oi)
                        if ((einfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) einfo.size = 0
                        if (einfo.size > 0 && muxStarted && ob != null) {
                            ob.position(einfo.offset)
                            ob.limit(einfo.offset + einfo.size)
                            mx.writeSampleData(vTrack, ob, einfo)
                        }
                        e.releaseOutputBuffer(oi, false)
                        if ((einfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) return
                    }
                }
            }

            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            var firstPts = -1L
            var nextKeepUs = 0.0
            val keepEveryUs = if (dropFps) 1_000_000.0 / o.fps else 0.0
            while (!outputDone) {
                ctl.check()
                if (!inputDone) {
                    val ii = d.dequeueInputBuffer(10_000L)
                    if (ii >= 0) {
                        val ib = d.getInputBuffer(ii) ?: throw IOException("Buffer decoder tidak tersedia")
                        val n = ex.readSampleData(ib, 0)
                        if (n < 0) {
                            d.queueInputBuffer(ii, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            d.queueInputBuffer(ii, 0, n, ex.sampleTime, 0)
                            ex.advance()
                        }
                    }
                }
                val oi = d.dequeueOutputBuffer(info, 10_000L)
                if (oi >= 0) {
                    val eosFlag = (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0
                    var render = info.size > 0
                    var rel = 0L
                    if (render) {
                        if (firstPts < 0L) firstPts = info.presentationTimeUs
                        rel = maxOf(0L, info.presentationTimeUs - firstPts)
                        if (keepEveryUs > 0.0) {
                            if (rel + 1000.0 >= nextKeepUs) {
                                nextKeepUs += keepEveryUs
                                if (nextKeepUs < rel) nextKeepUs = rel.toDouble()
                            } else {
                                render = false
                            }
                        }
                    }
                    if (render) g.prepareFrame()
                    d.releaseOutputBuffer(oi, render)
                    if (render) {
                        g.awaitFrame()
                        g.draw(rel * 1000L)
                        drainEnc(false)
                        if (durUs > 0L) ctl.progress((info.presentationTimeUs.toFloat() / durUs).coerceIn(0f, 1f))
                    }
                    if (eosFlag) outputDone = true
                }
            }
            e.signalEndOfInputStream()
            drainEnc(true)
            if (!muxStarted) throw IOException("Tidak ada frame video yang berhasil disandikan")
            mx.stop()
            muxStarted = false
            muxer = null
            mx.release()
            return rot
        } finally {
            try { dec?.stop() } catch (x: Exception) { }
            try { dec?.release() } catch (x: Exception) { }
            try { gl?.release() } catch (x: Exception) { }
            try { enc?.stop() } catch (x: Exception) { }
            try { enc?.release() } catch (x: Exception) { }
            try { muxer?.release() } catch (x: Exception) { }
            try { ex.release() } catch (x: Exception) { }
        }
    }

    /** Merge the video track from [vFile] with the audio track (from [aFile] if present, otherwise from [aUri]) into [out], in time order. */
    private fun muxVideoAudio(ctl: MediaCtl, vFile: File, aUri: Uri, aFile: File?, out: File, container: Int, rot: Int) {
        val vex = MediaExtractor()
        val aex = MediaExtractor()
        var mux: MediaMuxer? = null
        try {
            vex.setDataSource(vFile.absolutePath)
            val vt = findTrack(vex, "video/")
            if (vt < 0) throw IOException("Trek video hasil tidak ditemukan")
            vex.selectTrack(vt)
            if (aFile != null) aex.setDataSource(aFile.absolutePath) else aex.setDataSource(ctl.ctx, aUri, null)
            val at = findTrack(aex, "audio/")
            if (at < 0) throw IOException("Trek audio tidak ditemukan")
            aex.selectTrack(at)

            val m = MediaMuxer(out.absolutePath, container)
            mux = m
            if (container == MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4) m.setOrientationHint(rot)
            val vf = vex.getTrackFormat(vt)
            val af = aex.getTrackFormat(at)
            val vi = m.addTrack(vf)
            val ai = m.addTrack(af)
            m.start()

            val cap = maxOf(2 * 1024 * 1024, fmtInt(vf, MediaFormat.KEY_MAX_INPUT_SIZE, 0), fmtInt(af, MediaFormat.KEY_MAX_INPUT_SIZE, 0))
            val buf = ByteBuffer.allocate(cap)
            val info = MediaCodec.BufferInfo()
            val vDur = fmtLong(vf, MediaFormat.KEY_DURATION, 0L)
            var vt0 = vex.sampleTime
            var at0 = aex.sampleTime
            while (vt0 >= 0L || at0 >= 0L) {
                ctl.check()
                val useVideo = at0 < 0L || (vt0 in 0L..at0)
                val ex = if (useVideo) vex else aex
                val idx = if (useVideo) vi else ai
                buf.clear()
                val n = ex.readSampleData(buf, 0)
                if (n < 0) {
                    if (useVideo) vt0 = -1L else at0 = -1L
                    continue
                }
                info.set(0, n, ex.sampleTime, ex.sampleFlags)
                m.writeSampleData(idx, buf, info)
                ex.advance()
                if (useVideo) {
                    if (vDur > 0L) ctl.progress((info.presentationTimeUs.toFloat() / vDur).coerceIn(0f, 1f))
                    vt0 = ex.sampleTime
                } else {
                    at0 = ex.sampleTime
                }
            }
            m.stop()
        } finally {
            try { mux?.release() } catch (e: Exception) { }
            try { vex.release() } catch (e: Exception) { }
            try { aex.release() } catch (e: Exception) { }
        }
    }
}
