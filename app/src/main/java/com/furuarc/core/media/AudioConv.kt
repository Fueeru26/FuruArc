package com.furuarc.core.media

/*
 * Media Asset Converter engine. Everything uses built-in Android APIs (BitmapFactory, MediaCodec, MediaMuxer, EGL),
 * with no extra libraries. As a consequence, output formats are limited by the encoders Android provides:
 *  - Image : PNG, JPG, WEBP
 *  - Audio : M4A (AAC), OGG (Opus, Android 10+), WAV (PCM 16-bit); MP3, FLAC, OGG (Vorbis) via pure-Java encoders (AudioWriters.kt)
 *  - Video : MP4 (H.264 or H.265), WebM (VP9, if the device has the encoder)
 *  - Text  : UTF-8 <-> Shift-JIS/GBK/Big5/EUC-KR/EUC-JP
 */

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import com.furuarc.core.audio.FlacWriter
import com.furuarc.core.audio.Mp3Info
import com.furuarc.core.audio.Mp3Writer
import com.furuarc.core.audio.VorbisInfo
import com.furuarc.core.audio.VorbisWriter
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * [format]: 0 M4A (AAC-LC), 1 OGG (Opus), 2 WAV (PCM 16-bit), 3 MP3, 4 FLAC, 5 OGG (Vorbis). [kbps] bitrate (unused for WAV and FLAC).
 * [rate]: output sample rate, 0 = follow source. [channels]: 0 follow source (max 2), 1 mono, 2 stereo. [gainPct]: volume, 100 = unchanged.
 */
/** [qualityPct] < 100: compress quality (bitrate multiplied by the percent; WAV: sample rate lowered). [targetBytes] > 0 overrides it. */
class AudioOpts(
    val format: Int, val kbps: Int, val rate: Int, val channels: Int, val gainPct: Int,
    val targetBytes: Long = 0L, val qualityPct: Int = 100,
    /** volume normalization: 0 off, 1..3 = RMS -20/-16/-12 dBFS (peak limited to -1 dBFS). */
    val normalize: Int = 0,
    /** trim silence at the start and end (threshold about -50 dBFS). */
    val trim: Boolean = false,
    /** copy OGG loop tags (LOOPSTART/LOOPLENGTH) from the source to the OGG output (Opus or Vorbis). */
    val keepLoop: Boolean = true,
)

/** Audio conversion result: source/output sample rate and the range of source frames used ([endFrame] = -1 if not trimmed). */
class AudioResult(val inRate: Int, val outRate: Int, val startFrame: Long, val endFrame: Long)

private interface PcmSink {
    fun write(pcm: ShortArray, n: Int)
    fun finish()
    fun release()
}

/** Write 16-bit PCM to a WAV file (header filled in at the end). */
private class WavSink(file: File, private val rate: Int, private val ch: Int) : PcmSink {
    private val raf = RandomAccessFile(file, "rw")
    private var bytes = 0L

    init {
        raf.setLength(0)
        raf.write(ByteArray(44))
    }

    override fun write(pcm: ShortArray, n: Int) {
        val b = ByteArray(n * 2)
        for (i in 0 until n) {
            b[2 * i] = pcm[i].toInt().toByte()
            b[2 * i + 1] = (pcm[i].toInt() shr 8).toByte()
        }
        raf.write(b)
        bytes += b.size
    }

    override fun finish() {
        val h = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
        h.put("RIFF".toByteArray(Charsets.US_ASCII)).putInt((36L + bytes).toInt())
        h.put("WAVE".toByteArray(Charsets.US_ASCII))
        h.put("fmt ".toByteArray(Charsets.US_ASCII)).putInt(16).putShort(1.toShort()).putShort(ch.toShort())
        h.putInt(rate).putInt(rate * ch * 2).putShort((ch * 2).toShort()).putShort(16.toShort())
        h.put("data".toByteArray(Charsets.US_ASCII)).putInt(bytes.toInt())
        raf.seek(0)
        raf.write(h.array())
    }

    override fun release() {
        try { raf.close() } catch (e: Exception) { }
    }
}

/** CBR MP3 via a pure-Java encoder. */
private class Mp3Sink(file: File, rate: Int, ch: Int, kbps: Int) : PcmSink {
    private val os = java.io.BufferedOutputStream(java.io.FileOutputStream(file), 64 * 1024)
    private val w = Mp3Writer(os, rate, ch, kbps)
    override fun write(pcm: ShortArray, n: Int) = w.write(pcm, n)
    override fun finish() { w.finish(); os.flush() }
    override fun release() { try { os.close() } catch (e: Exception) { } }
}

/** OGG Vorbis via a pure-Java encoder; [tags] are written to the header (e.g. LOOPSTART/LOOPLENGTH). */
private class VorbisSink(file: File, rate: Int, ch: Int, bitrate: Int, tags: List<Pair<String, String>>) : PcmSink {
    private val os = java.io.BufferedOutputStream(java.io.FileOutputStream(file), 64 * 1024)
    private val w = VorbisWriter(os, rate, ch, bitrate, tags)
    override fun write(pcm: ShortArray, n: Int) = w.write(pcm, n)
    override fun finish() { w.finish(); os.flush() }
    override fun release() { try { os.close() } catch (e: Exception) { } }
}

/** Lossless FLAC (16-bit). */
private class FlacSink(file: File, rate: Int, ch: Int) : PcmSink {
    private val raf = RandomAccessFile(file, "rw").also { it.setLength(0) }
    private val w = FlacWriter(raf, rate, ch)
    override fun write(pcm: ShortArray, n: Int) = w.write(pcm, n)
    override fun finish() = w.finish()
    override fun release() { try { raf.close() } catch (e: Exception) { } }
}

/** Encode 16-bit PCM to AAC (MP4/M4A) or Opus (OGG) via MediaCodec + MediaMuxer. */
private class EncSink(file: File, format: Int, private val rate: Int, private val ch: Int, bitrate: Int) : PcmSink {
    private val enc: MediaCodec
    private val muxer: MediaMuxer
    private var track = -1
    private var started = false
    private var framesFed = 0L
    private val info = MediaCodec.BufferInfo()

    init {
        if (format == 1 && Build.VERSION.SDK_INT < 29) throw IOException("OGG (Opus) memerlukan Android 10 ke atas")
        val mime = if (format == 1) "audio/opus" else MediaFormat.MIMETYPE_AUDIO_AAC
        val f = MediaFormat.createAudioFormat(mime, rate, ch)
        f.setInteger(MediaFormat.KEY_BIT_RATE, bitrate)
        if (format == 0) {
            f.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            f.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384 * ch)
        }
        enc = try { MediaCodec.createEncoderByType(mime) } catch (e: Exception) { throw IOException("Perangkat ini tidak punya encoder $mime") }
        try {
            enc.configure(f, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            enc.start()
        } catch (e: Exception) {
            try { enc.release() } catch (e2: Exception) { }
            throw IOException("Encoder menolak pengaturan ini: ${e.message}")
        }
        muxer = try {
            MediaMuxer(file.absolutePath, if (format == 1) MediaMuxer.OutputFormat.MUXER_OUTPUT_OGG else MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        } catch (e: Exception) {
            try { enc.stop(); enc.release() } catch (e2: Exception) { }
            throw IOException("Gagal membuat file Output: ${e.message}")
        }
    }

    private fun drain(eos: Boolean) {
        var idle = 0
        while (true) {
            val oi = enc.dequeueOutputBuffer(info, if (eos) 10_000L else 0L)
            if (oi == MediaCodec.INFO_TRY_AGAIN_LATER) {
                if (!eos) return
                if (++idle > 3000) throw IOException("Encoder tidak merespons")
            } else if (oi == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                track = muxer.addTrack(enc.outputFormat)
                muxer.start()
                started = true
            } else if (oi >= 0) {
                val ob = enc.getOutputBuffer(oi)
                if ((info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) info.size = 0
                if (info.size > 0 && started && ob != null) {
                    ob.position(info.offset)
                    ob.limit(info.offset + info.size)
                    muxer.writeSampleData(track, ob, info)
                }
                enc.releaseOutputBuffer(oi, false)
                if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) return
            }
        }
    }

    override fun write(pcm: ShortArray, n: Int) {
        var off = 0
        while (off < n) {
            val ii = enc.dequeueInputBuffer(10_000L)
            if (ii < 0) {
                drain(false)
                continue
            }
            val ib = enc.getInputBuffer(ii) ?: throw IOException("Buffer encoder tidak tersedia")
            ib.clear()
            val cap = ib.capacity() / 2
            val cnt = minOf(cap - cap % ch, n - off)
            if (cnt <= 0) throw IOException("Buffer encoder terlalu kecil")
            ib.order(ByteOrder.LITTLE_ENDIAN)
            ib.asShortBuffer().put(pcm, off, cnt)
            enc.queueInputBuffer(ii, 0, cnt * 2, framesFed * 1_000_000L / rate, 0)
            framesFed += cnt / ch
            off += cnt
            drain(false)
        }
    }

    override fun finish() {
        var queued = false
        while (!queued) {
            val ii = enc.dequeueInputBuffer(10_000L)
            if (ii >= 0) {
                enc.queueInputBuffer(ii, 0, 0, framesFed * 1_000_000L / rate, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                queued = true
            } else {
                drain(false)
            }
        }
        drain(true)
        if (!started) throw IOException("Audio kosong atau tidak bisa disandikan")
        muxer.stop()
    }

    override fun release() {
        try { enc.stop() } catch (e: Exception) { }
        try { enc.release() } catch (e: Exception) { }
        try { muxer.release() } catch (e: Exception) { }
    }
}

/**
 * PCM processor: channel mixing, volume, then linear resampling (streaming). Input is interleaved 16-bit PCM.
 * With more than 2 channels, only the first two (left/right) are taken when converting to stereo.
 */
private class PcmProc(
    private val inRate: Int,
    private val inCh: Int,
    outRate: Int,
    private val outCh: Int,
    private val gain: Float,
    private val sink: PcmSink,
) {
    private val resample = inRate != outRate
    private val step = inRate.toDouble() / outRate
    private val buf = ShortArray(8192 * outCh)
    private var bl = 0
    private var first = true
    private var idx = 0L
    private var nextPos = 0.0
    private var lastL = 0f
    private var lastR = 0f

    private fun clip(v: Float): Short {
        val x = Math.round(v)
        return (if (x > 32767) 32767 else if (x < -32768) -32768 else x).toShort()
    }

    private fun put(l: Float, r: Float) {
        buf[bl++] = clip(l)
        if (outCh == 2) buf[bl++] = clip(r)
        if (bl >= buf.size) {
            sink.write(buf, bl)
            bl = 0
        }
    }

    private fun push(l: Float, r: Float) {
        if (first) {
            first = false
            idx = 0
            while (nextPos <= 0.0) {
                put(l, r)
                nextPos += step
            }
            lastL = l; lastR = r
            return
        }
        idx++
        while (nextPos <= idx) {
            val a = (nextPos - (idx - 1)).toFloat()
            put(lastL * (1f - a) + l * a, lastR * (1f - a) + r * a)
            nextPos += step
        }
        lastL = l; lastR = r
    }

    fun feed(s: ShortArray, nShorts: Int) {
        val frames = nShorts / inCh
        for (f in 0 until frames) {
            val base = f * inCh
            var l: Float
            var r: Float
            if (outCh == 1) {
                var sum = 0
                for (c in 0 until inCh) sum += s[base + c]
                l = sum.toFloat() / inCh
                r = l
            } else if (inCh == 1) {
                l = s[base].toFloat()
                r = l
            } else {
                l = s[base].toFloat()
                r = s[base + 1].toFloat()
            }
            l *= gain
            r *= gain
            if (resample) push(l, r) else put(l, r)
        }
    }

    fun flush() {
        if (bl > 0) {
            sink.write(buf, bl)
            bl = 0
        }
    }
}

object AudioConv {
    val EXTS = setOf("mp3", "ogg", "oga", "m4a", "aac", "wav", "flac", "opus", "wma", "amr")
    private val AAC_RATES = intArrayOf(8000, 11025, 12000, 16000, 22050, 24000, 32000, 44100, 48000)
    private val OPUS_RATES = intArrayOf(8000, 12000, 16000, 24000, 48000)

    fun outExt(format: Int): String = when (format) { 1, 5 -> "ogg"; 2 -> "wav"; 3 -> "mp3"; 4 -> "flac"; else -> "m4a" }

    /** Bitrate limits (bps) per format: AAC 16/32-320 kbps, MP3 16-320, Vorbis 48-256, Opus 12-256. */
    private fun clampBitrate(format: Int, bps: Int, outCh: Int): Int = when (format) {
        0 -> bps.coerceIn(if (outCh == 1) 16000 else 32000, 320000)
        3 -> bps.coerceIn(16000, 320000)
        5 -> bps.coerceIn(48000, 256000)
        else -> bps.coerceIn(12000, 256000)
    }

    private fun nearest(v: Int, list: IntArray): Int {
        var best = list[0]
        for (x in list) if (Math.abs(x - v) < Math.abs(best - v)) best = x
        return best
    }

    fun convert(ctl: MediaCtl, src: Uri, o: AudioOpts, sink: () -> OutputStream?): Int {
        val tmp = File.createTempFile("aud", ".tmp", ctl.tmpDir)
        try {
            val r = convertToFile(ctl, src, o, tmp)
            if (o.format == 1 && o.keepLoop && r != null && r.inRate > 0) {
                val lp = OggTags.readLoop(ctl.ctx, src)
                if (lp != null) {
                    val k = r.outRate.toDouble() / r.inRate
                    val s0 = maxOf(0L, lp.start - r.startFrame)
                    var len = lp.length
                    if (r.endFrame >= 0L) len = minOf(lp.start + lp.length, r.endFrame + 1) - maxOf(lp.start, r.startFrame)
                    if (len > 0L) OggTags.writeLoop(tmp, Math.round(s0 * k), Math.round(len * k))
                }
            }
            ctl.check()
            val os = sink() ?: return MEDIA_SKIP
            copyFileTo(tmp, os)
            ctl.progress(1f)
            return MEDIA_OK
        } finally {
            tmp.delete()
        }
    }

    /** The first audio track of [src] (may be a video file) converted into [dst]. Also used by the Video Converter. */
    fun convertToFile(ctl0: MediaCtl, src: Uri, o: AudioOpts, dst: File): AudioResult? {
        if (o.format == 1 && Build.VERSION.SDK_INT < 29) throw IOException("OGG (Opus) memerlukan Android 10 ke atas")
        // normalization/silence trimming needs a scanning pass first (the first quarter of progress)
        val needScan = o.normalize > 0 || o.trim
        val scan: AudioScan? = if (needScan) AudioScanner.scan(ctl0.sub(0f, 0.25f), src, 103) else null
        val ctl: MediaCtl = if (needScan) ctl0.sub(0.25f, 1f) else ctl0
        val normGain = AudioScanner.normGain(scan, o.normalize)
        var startF = 0L
        var endF = Long.MAX_VALUE - 1
        var trimOn = false
        if (o.trim && scan != null && scan.first >= 0L && scan.last >= scan.first) {
            val pad = (scan.rate / 100).toLong()
            startF = maxOf(0L, scan.first - pad)
            endF = minOf(scan.frames - 1, scan.last + pad)
            trimOn = startF > 0L || endF < scan.frames - 1
        }
        var rInRate = 0
        var rOutRate = 0
        var frameIdx = 0L
        val ex = MediaExtractor()
        var dec: MediaCodec? = null
        var sinkObj: PcmSink? = null
        var proc: PcmProc? = null
        var success = false
        try {
            try {
                ex.setDataSource(ctl.ctx, src, null)
            } catch (e: Exception) {
                throw IOException("Format file tidak didukung (${e.message})")
            }
            val track = findTrack(ex, "audio/")
            if (track < 0) throw IOException("Tidak ada trek audio di file ini")
            ex.selectTrack(track)
            val fmt = ex.getTrackFormat(track)
            val mime = fmt.getString(MediaFormat.KEY_MIME) ?: throw IOException("Trek audio tidak dikenal")
            val durUs = fmtLong(fmt, MediaFormat.KEY_DURATION, 0L)
            var inRate = fmtInt(fmt, MediaFormat.KEY_SAMPLE_RATE, 44100)
            var inCh = fmtInt(fmt, MediaFormat.KEY_CHANNEL_COUNT, 2)
            var pcmEnc = 2 // ENCODING_PCM_16BIT

            val d = try { MediaCodec.createDecoderByType(mime) } catch (e: Exception) { throw IOException("Perangkat tidak bisa mendekode $mime") }
            dec = d
            try {
                d.configure(fmt, null, null, 0)
                d.start()
            } catch (e: Exception) {
                throw IOException("Gagal memulai decoder $mime: ${e.message}")
            }

            fun ensurePipeline() {
                if (proc != null) return
                if (inCh < 1) inCh = 1
                var outCh = when (o.channels) { 1 -> 1; 2 -> 2; else -> minOf(inCh, 2) }
                var outRate = if (o.rate > 0) o.rate else inRate
                rInRate = inRate
                val lossless = o.format == 2 || o.format == 4
                if (o.format == 0) outRate = nearest(outRate, AAC_RATES)
                else if (o.format == 1) outRate = nearest(outRate, OPUS_RATES)
                else if (o.format == 3) outRate = nearest(outRate, Mp3Info.RATES)
                else if (o.format == 5) outRate = VorbisInfo.snapRate(outRate)
                var bitrate = if (o.kbps > 0) o.kbps * 1000 else {
                    // Auto: follow the source bitrate (64-192 kbps), 128 kbps if unknown or the source is lossless; mono is smaller; Opus is more efficient
                    val srcBr = fmtInt(fmt, MediaFormat.KEY_BIT_RATE, 0)
                    var b = (if (srcBr in 32000..400000) srcBr else 128000).coerceIn(64000, 192000)
                    if (outCh == 1 && inCh >= 2) b = b * 6 / 10
                    if (o.format == 1) b = b * 3 / 4
                    b.coerceIn(32000, 256000)
                }
                if (o.targetBytes <= 0L && o.qualityPct in 1..99) {
                    if (lossless) {
                        val want = outRate * o.qualityPct / 100
                        val rates = intArrayOf(48000, 44100, 32000, 22050, 16000, 11025, 8000)
                        outRate = rates.firstOrNull { it <= want && it <= outRate } ?: 8000
                    } else {
                        bitrate = clampBitrate(o.format, (bitrate * o.qualityPct / 100), outCh)
                    }
                }
                if (o.targetBytes > 0L && durUs > 0L) {
                    val sec = durUs / 1_000_000.0
                    if (lossless) {
                        // WAV/FLAC have no bitrate: lower the sample rate (then channels) until it fits the target
                        var found = false
                        val rates = intArrayOf(48000, 44100, 32000, 22050, 16000, 11025, 8000)
                        search@ for (c in outCh downTo 1) {
                            for (r in rates) {
                                if (r <= outRate && r.toDouble() * c * 2 * sec <= o.targetBytes) {
                                    outRate = r; outCh = c; found = true
                                    break@search
                                }
                            }
                        }
                        if (!found) { outRate = 8000; outCh = 1 }
                    } else {
                        val bps = (o.targetBytes * 8 / sec).toInt()
                        bitrate = clampBitrate(o.format, bps, outCh)
                    }
                }
                if (o.format == 3 || o.format == 5) bitrate = clampBitrate(o.format, bitrate, outCh)
                val sk: PcmSink = when (o.format) {
                    2 -> WavSink(dst, outRate, outCh)
                    3 -> Mp3Sink(dst, outRate, outCh, Mp3Info.validKbps(outRate, bitrate / 1000))
                    4 -> FlacSink(dst, outRate, outCh)
                    5 -> {
                        val tags = ArrayList<Pair<String, String>>()
                        if (o.keepLoop && inRate > 0) {
                            val lp = OggTags.readLoop(ctl.ctx, src)
                            if (lp != null) {
                                val k = outRate.toDouble() / inRate
                                val s0 = maxOf(0L, lp.start - startF)
                                var len = lp.length
                                if (trimOn) len = minOf(lp.start + lp.length, endF + 1) - maxOf(lp.start, startF)
                                if (len > 0L) {
                                    tags.add("LOOPSTART" to Math.round(s0 * k).toString())
                                    tags.add("LOOPLENGTH" to Math.round(len * k).toString())
                                }
                            }
                        }
                        VorbisSink(dst, outRate, outCh, bitrate, tags)
                    }
                    else -> EncSink(dst, o.format, outRate, outCh, bitrate)
                }
                sinkObj = sk
                rOutRate = outRate
                proc = PcmProc(inRate, inCh, outRate, outCh, o.gainPct / 100f * normGain, sk)
            }

            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            var shorts = ShortArray(0)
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
                if (oi == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    val of = d.outputFormat
                    inRate = fmtInt(of, MediaFormat.KEY_SAMPLE_RATE, inRate)
                    inCh = fmtInt(of, MediaFormat.KEY_CHANNEL_COUNT, inCh)
                    pcmEnc = fmtInt(of, MediaFormat.KEY_PCM_ENCODING, 2)
                } else if (oi >= 0) {
                    if (info.size > 0) {
                        ensurePipeline()
                        val ob = d.getOutputBuffer(oi)
                        if (ob != null) {
                            ob.position(info.offset)
                            ob.limit(info.offset + info.size)
                            ob.order(ByteOrder.LITTLE_ENDIAN)
                            val count: Int
                            when (pcmEnc) {
                                4 -> { // float
                                    count = info.size / 4
                                    if (shorts.size < count) shorts = ShortArray(count)
                                    val fb = ob.asFloatBuffer()
                                    for (i in 0 until count) {
                                        val v = fb.get(i) * 32767f
                                        shorts[i] = (if (v > 32767f) 32767f else if (v < -32768f) -32768f else v).toInt().toShort()
                                    }
                                }
                                3 -> { // 8-bit unsigned
                                    count = info.size
                                    if (shorts.size < count) shorts = ShortArray(count)
                                    for (i in 0 until count) shorts[i] = (((ob.get(ob.position() + i).toInt() and 0xFF) - 128) shl 8).toShort()
                                }
                                else -> {
                                    count = info.size / 2
                                    if (shorts.size < count) shorts = ShortArray(count)
                                    ob.asShortBuffer().get(shorts, 0, count)
                                }
                            }
                            val nAll = count - count % inCh
                            if (trimOn) {
                                val frames = nAll / inCh
                                val f0 = frameIdx
                                frameIdx += frames
                                val from = maxOf(0L, startF - f0).toInt()
                                val to = minOf(frames.toLong(), endF + 1 - f0).toInt()
                                if (to > from) proc!!.feed(shorts.copyOfRange(from * inCh, to * inCh), (to - from) * inCh)
                                if (frameIdx > endF) outputDone = true
                            } else {
                                proc!!.feed(shorts, nAll)
                            }
                        }
                        if (durUs > 0L) ctl.progress((info.presentationTimeUs.toFloat() / durUs).coerceIn(0f, 1f))
                    }
                    d.releaseOutputBuffer(oi, false)
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) outputDone = true
                }
            }
            if (proc == null) throw IOException("Tidak ada data audio yang bisa didekode")
            proc!!.flush()
            sinkObj!!.finish()
            success = true
        } finally {
            try { dec?.stop() } catch (e: Exception) { }
            try { dec?.release() } catch (e: Exception) { }
            try { sinkObj?.release() } catch (e: Exception) { }
            try { ex.release() } catch (e: Exception) { }
            if (!success) dst.delete()
        }
        return AudioResult(rInRate, rOutRate, if (trimOn) startF else 0L, if (trimOn) endF else -1L)
    }
}

// ============================================================ Video ============================================================
