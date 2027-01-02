package com.pocketstudio.engine

import java.io.File

/** Order must match OfflineRenderer::Result. */
enum class ExportResult { Ok, IoError, Cancelled }

/**
 * A private engine rendered faster than real time into a stereo WAV file (24-bit/48 kHz unless
 * asked otherwise). Describe the project with [NativeEngine.captureInto], call [render] on a
 * worker thread, read [report], then [close]. [progress] and [cancel] are safe from any thread
 * while rendering.
 */
class OfflineExport(
    /**
     * REV-128: a preview (a sound, a pack, a short render heard before use): a light engine whose
     * pool of long effects (echoes, reverbs, tape stops) holds a few units instead of the export's
     * full set. Same sound while the render uses no more of them; never for a song's export.
     */
    val preview: Boolean = false,
) : AutoCloseable {
    // Tests and the song bench: a sink stands in for the native engine (see CommandSink).
    private val sink = NativeEngine.sink
    internal val handle: Long = when {
        preview -> sink?.exportCreatePreview() ?: NativeEngine.exportCreatePreview()
        else -> sink?.exportCreate() ?: NativeEngine.exportCreate()
    }
    @Volatile private var closed = false

    /**
     * [fadeOutFrames]: the file's last frames fade to silence (a song's ending); 0: none.
     * [autoTail]: [tailFrames] is a cap, the tail ends once the sound has died away (under −90 dBFS).
     * [floatWav]: 32-bit float samples (a mix without limiter keeps its peaks above 0 dBFS).
     * [sampleRate] 48000 or 44100 (resampled after the master), [bits] 24 or 16 (dithered); ignored with [floatWav].
     */
    fun render(
        file: File, frames: Long, tailFrames: Long, fadeOutFrames: Long = 0, autoTail: Boolean = false, floatWav: Boolean = false,
        sampleRate: Int = SAMPLE_RATE, bits: Int = 24, finish: Finish = Finish(),
    ): ExportResult {
        sink?.let {
            if (finish != Finish()) it.exportFinish(handle, finish.values())
            return it.exportRender(handle, file.absolutePath, frames, tailFrames, fadeOutFrames, autoTail, floatWav, sampleRate, if (floatWav) 32 else bits)
        }
        NativeEngine.exportSetFinish(handle, finish.values())
        NativeEngine.exportSetFadeOut(handle, fadeOutFrames)
        NativeEngine.exportSetOptions(handle, autoTail, floatWav)
        NativeEngine.exportSetFormat(handle, sampleRate, if (floatWav) 32 else bits)
        return ExportResult.entries[NativeEngine.exportRender(handle, file.absolutePath, frames, tailFrames)]
    }

    /** What the last [render] wrote, measured on the file's own samples (fades and resampling included). */
    fun report(): ExportReport? {
        if (closed) return null
        // A sink: its own report when it renders (the bench's ps_render), else none.
        sink?.let { return it.exportReport(handle)?.let(ExportReport::of) }
        return ExportReport.of(NativeEngine.exportReport(handle))
    }

    /** Interleaved stereo at 48 kHz; empty if cancelled. Worker thread. */
    fun renderToArray(frames: Long, tailFrames: Long): FloatArray =
        sink?.exportRenderFloat(handle, frames, tailFrames) ?: NativeEngine.exportRenderFloat(handle, frames, tailFrames)

    /**
     * S7: renders as [renderToArray] does and keeps only the [report] (the live gain's estimate):
     * no samples come back, nothing big on the Java heap. False if cancelled or failed. Worker thread.
     */
    fun renderForReport(frames: Long, tailFrames: Long): Boolean =
        sink?.exportRenderReportOnly(handle, frames, tailFrames)
            ?: (ExportResult.entries.getOrNull(NativeEngine.exportRenderReport(handle, frames, tailFrames)) == ExportResult.Ok)

    /**
     * Mono at 48 kHz (the mean of both channels); empty if cancelled. Worker thread. Half the memory
     * of [renderToArray], and the stereo is never held in full (a long frozen track).
     */
    fun renderToArrayMono(frames: Long, tailFrames: Long): FloatArray {
        val s = sink ?: return NativeEngine.exportRenderFloatMono(handle, frames, tailFrames)
        val stereo = s.exportRenderFloat(handle, frames, tailFrames)
        return FloatArray(stereo.size / 2) { 0.5f * (stereo[2 * it] + stereo[2 * it + 1]) }
    }

    val progress: Float get() = when {
        closed -> 1f
        sink != null -> sink.exportProgress(handle)
        else -> NativeEngine.exportProgress(handle)
    }

    fun cancel() {
        if (closed) return
        if (sink != null) sink.exportCancel(handle) else NativeEngine.exportCancel(handle)
    }

    /** Only once [render] has returned. */
    override fun close() {
        if (closed) return
        closed = true
        sink?.let { it.exportDestroy(handle); return }
        NativeEngine.exportDestroy(handle)
    }

    /**
     * Lot E (« Master pro »), the file's final form (OfflineRenderer::Finish): a fade-in, the silence
     * cut at the start and the end, digital silence after it, the song's first frame kept (a part, a
     * selection), the 16-bit dither's noise shaped. Frames at 48 kHz.
     */
    data class Finish(
        val fadeInFrames: Long = 0,
        val trimStart: Boolean = false,
        val trimEnd: Boolean = false,
        val endSilenceFrames: Long = 0,
        val rangeStart: Long = 0,
        val noiseShaping: Boolean = false,
    ) {
        fun values(): LongArray = longArrayOf(fadeInFrames, if (trimStart) 1 else 0, if (trimEnd) 1 else 0, endSilenceFrames, rangeStart, if (noiseShaping) 1 else 0)
    }

    companion object {
        const val SAMPLE_RATE = 48000
        const val CD_RATE = 44100
        /** Lot E: 96 kHz (resampled after the master). */
        const val HIGH_RATE = 96000

        /** Frames for [bars] bars of [beatsPerBar] beats at [bpm] (swing keeps the bar length). */
        fun framesFor(bars: Int, bpm: Double, beatsPerBar: Int = 4): Long = Math.round(bars * beatsPerBar * 60.0 / bpm * SAMPLE_RATE)
    }
}

/**
 * The end-of-export report: integrated loudness in LUFS (null for silence), true peak in dBTP,
 * length in seconds, sample rate, and the gain the loudness target added (dB, 0 without one).
 */
data class ExportReport(
    val lufs: Double?,
    val truePeakDb: Double,
    val seconds: Double,
    val sampleRate: Int,
    val driveDb: Double,
    /** S5: what the clipper and the limiter took off (LU; 0 without a target). */
    val lossDb: Double = 0.0,
    /** S5: the loudness of the loudest part (the Drop), in LUFS; null without a Drop-aimed target. */
    val loudLufs: Double? = null,
    /** Lot E: the loudest 400 ms and 3 s (LUFS), the loudness range (LU), the stereo correlation (−1..1), the mono fold (LUFS). */
    val maxMomentary: Double? = null,
    val maxShortTerm: Double? = null,
    val lra: Double? = null,
    val correlation: Double? = null,
    val monoLufs: Double? = null,
) {
    /** PLR: the true peak over the integrated loudness (dB); null for silence. */
    val plr: Double? get() = lufs?.let { truePeakDb - it }

    /** How much quieter the mono fold is (LU, ≥ 0 when mono loses loudness); null for silence. */
    val monoDrop: Double? get() = lufs?.let { l -> monoLufs?.let { l - it } }

    companion object {
        fun of(values: FloatArray): ExportReport? = if (values.size < 5) null else ExportReport(
            lufs = values[NativeEngine.REPORT_LUFS].toDouble().takeIf { it > -100.0 },
            truePeakDb = values[NativeEngine.REPORT_TRUE_PEAK].toDouble(),
            seconds = values[NativeEngine.REPORT_SECONDS].toDouble(),
            sampleRate = values[NativeEngine.REPORT_RATE].toInt(),
            driveDb = values[NativeEngine.REPORT_DRIVE].toDouble(),
            lossDb = values.getOrElse(NativeEngine.REPORT_LOSS) { 0f }.toDouble(),
            loudLufs = values.getOrNull(NativeEngine.REPORT_LOUD)?.toDouble()?.takeIf { it > -100.0 },
            maxMomentary = values.getOrNull(NativeEngine.REPORT_MAX_MOMENTARY)?.toDouble()?.takeIf { it > -100.0 },
            maxShortTerm = values.getOrNull(NativeEngine.REPORT_MAX_SHORT_TERM)?.toDouble()?.takeIf { it > -100.0 },
            lra = values.getOrNull(NativeEngine.REPORT_LRA)?.toDouble(),
            correlation = values.getOrNull(NativeEngine.REPORT_CORRELATION)?.toDouble(),
            monoLufs = values.getOrNull(NativeEngine.REPORT_MONO)?.toDouble()?.takeIf { it > -100.0 },
        )
    }
}
