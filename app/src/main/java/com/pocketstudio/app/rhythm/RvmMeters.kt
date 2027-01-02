package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

// Meters, spectrum and tuner. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Polls meter peaks about 20 times a second while the mixer or an effects box is visible.
 * Several watchers at once (a box inside the mixer): one of them reads, the others wait and
 * take over when it goes (all on the main thread).
 */
internal suspend fun RhythmViewModel.pollMetersBody() {
    // The meters are the native engine's only (a test's command sink has none: « Prêt à partager ? » opened
    // with the bench's engine plugged in threw here and froze the screen, lot « tuto 5 »).
    if (!NativeEngine.isNative) return
    val n = NativeEngine.MIXER_CHANNELS
    val me = Any()
    try {
        while (true) {
            if (meterPoller == null) meterPoller = me
            if (meterPoller === me) {
                NativeEngine.mixerMeters(meterFresh)
                // Published only when a bar moves: stopped, the mixer is left alone.
                if (com.pocketstudio.app.mixer.holdMeterPeaks(meterPeaks, meterFresh)) _meters.value = meterPeaks.copyOf()
                // The compressors' reduction: at once when it deepens, back up by 1 dB a reading (20 dB/s).
                NativeEngine.insertReductions(reductionFresh)
                var moved = false
                for (i in reductionShown.indices) {
                    val next = if (reductionFresh[i] < reductionShown[i]) reductionFresh[i] else minOf(0f, reductionShown[i] + 1f)
                    if (next != reductionShown[i]) {
                        reductionShown[i] = next
                        moved = true
                    }
                }
                if (moved) _reductions.value = reductionShown.copyOf()
                NativeEngine.loudnessMeters(loudnessFresh)
                loudnessFresh[NativeEngine.LOUDNESS_RECENT_PEAK] = recentPeak.update(loudnessFresh[NativeEngine.LOUDNESS_RECENT_PEAK])
                if (!loudnessFresh.contentEquals(_loudness.value)) _loudness.value = loudnessFresh.copyOf()
            }
            awaitMeterStep()
        }
    } finally {
        if (meterPoller === me) meterPoller = null
    }
}

/** Spectrum of the output about 15 times a second while the analyser is shown. */
internal suspend fun RhythmViewModel.pollSpectrumBody() {
    // The scope is the native engine's only (a test's command sink has none, as for the meters).
    if (!NativeEngine.isNative) return
    val buf = FloatArray(NativeEngine.SCOPE_FRAMES)
    var smooth: FloatArray? = null
    try {
        while (true) {
            NativeEngine.readScope(false, buf)
            val fresh = withContext(Dispatchers.Default) { com.pocketstudio.app.analysis.Spectrum.bands(buf, OfflineExport.SAMPLE_RATE) }
            // Bars fall gently, rise at once.
            smooth = smooth?.let { old -> FloatArray(fresh.size) { maxOf(fresh[it], old[it] - 3f) } } ?: fresh
            _spectrum.value = smooth
            kotlinx.coroutines.delay(66)
        }
    } finally {
        _spectrum.value = null
    }
}

/** Listens to the microphone while the tuner is shown (needs the permission). */
internal suspend fun RhythmViewModel.runTunerBody() {
    // The tuner's microphone is the native engine's only (a test's command sink has none).
    if (!NativeEngine.isNative || _audioRecording.value != null) {
        _tunerMic.value = false
        return
    }
    _tunerMic.value = null
    var open = false
    val buf = FloatArray(NativeEngine.SCOPE_FRAMES)
    try {
        // Opened and closed on one thread, in order: leaving and coming back never closes the new one.
        open = withContext(micThread + kotlinx.coroutines.NonCancellable) { NativeEngine.micOpen() }
        _tunerMic.value = open
        if (!open) return
        while (true) {
            NativeEngine.readScope(true, buf)
            val reading = withContext(Dispatchers.Default) { com.pocketstudio.app.analysis.PitchDetector.detect(buf, OfflineExport.SAMPLE_RATE) }
            // Hold the last note a moment when the sound fades, so the needle does not vanish at once.
            if (reading != null) _tuner.value = reading
            kotlinx.coroutines.delay(80)
        }
    } finally {
        _tuner.value = null
        // Always let go: the engine counts its listeners, so a take that started meanwhile keeps the microphone.
        if (open) withContext(micThread + kotlinx.coroutines.NonCancellable) { NativeEngine.micClose() }
    }
}

internal fun RhythmViewModel.meterPadsBody(lanes: Set<Int>) {
    if (lanes == meteredPads) return
    meteredPads = lanes
    if (NativeEngine.isAvailable) pushMixer()
}

/** Pad [lane] goes through its own strip for its meter alone (never in an export). */
internal fun RhythmViewModel.metered(lane: Int): Boolean = lane in meteredPads && !NativeEngine.isCapturing

/** Tests: the meters and the loudness as the engine would give them (Robolectric has no engine). */
internal fun RhythmViewModel.showMetersForTestBody(meters: FloatArray, loudness: FloatArray?) {
    _meters.value = meters.copyOf()
    loudness?.let { _loudness.value = it.copyOf() }
}
