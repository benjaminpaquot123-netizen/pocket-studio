package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.finishOrRelease
import com.pocketstudio.app.playback.PlaybackService
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.NativeSample
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// Live pads: push, start, stop and settings of a pad. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Polls the engine about 30 times a second while the screen is visible. */
internal suspend fun RhythmViewModel.pollLiveBody() {
    // The lanes' triggers are the native engine's own (a test's command sink has none).
    if (!NativeEngine.isNative) return
    NativeEngine.laneTriggers(lastTriggers)
    while (true) {
        NativeEngine.laneTriggers(triggers)
        val now = System.currentTimeMillis()
        for (i in triggers.indices) {
            if (triggers[i] != lastTriggers[i]) litUntil[i] = now + 120
            lastTriggers[i] = triggers[i]
        }
        val lit = (0 until NativeEngine.LANES).filter { litUntil[it] > now }.toSet()
        _live.value = LiveUi(NativeEngine.currentStep(), lit, NativeEngine.absoluteStep(), NativeEngine.songStep())
        awaitMovingStep()
    }
}

internal fun RhythmViewModel.pushLiveBody(p: Project) {
    followHeldPads(p)
    if (!NativeEngine.isAvailable) return
    p.live.all.take(NativeEngine.LIVE_PADS).forEachIndexed { i, clip ->
        if (clip != null) {
            NativeEngine.setClipParams(i, clip.beats, clip.oneShot, clip.gain)
            NativeEngine.setClipSound(i, clip.pitch.toFloat(), clip.reverse, clip.attack, clip.release)
        }
        val stored = clip?.let { padSamples.native(it.file) }
        val pick = fitPick("l$i", clip?.takeIf { it.follows }?.let { c -> stored?.let { TempoFits.want("l$i", c.file, it.frames, c.bpm, p.tempoBpm) } })
        NativeEngine.setClip(i, pick.sample ?: stored, refit = pick.refit)
    }
    fitLoops(p)
}

/** What a slot plays (an export takes the copy if made, without touching what the phone plays). */
internal fun RhythmViewModel.fitPick(slot: String, want: TempoFits.Want?): TempoFits.Pick =
    if (NativeEngine.isCapturing) TempoFits.Pick(tempoFits.ready(want), false) else tempoFits.pick(slot, want)

/** Every loop of [p] that follows the tempo, as it should play now. */
internal fun RhythmViewModel.fitWants(p: Project): List<TempoFits.Want> {
    val audio = p.audioTracks.mapNotNull { t ->
        val c = t.clip?.takeIf { it.follows } ?: return@mapNotNull null
        padSamples.native(c.file)?.let { TempoFits.want("a${t.id}", c.file, it.frames, c.bpm, p.tempoBpm) }
    }
    val live = p.live.all.take(NativeEngine.LIVE_PADS).mapIndexedNotNull { i, c ->
        c?.takeIf { it.follows }?.let { cl -> padSamples.native(cl.file)?.let { TempoFits.want("l$i", cl.file, it.frames, cl.bpm, p.tempoBpm) } }
    }
    return audio + live
}

/**
 * The copies the loops need at the tempo, made one by one on a worker thread once the tempo
 * settles (a « + » held, a drag), then handed to the engine as refits.
 */
internal fun RhythmViewModel.fitLoops(p: Project) {
    if (NativeEngine.isCapturing || !NativeEngine.isAvailable) return
    val wants = fitWants(p)
    val missing = tempoFits.missing(wants)
    if (missing.isEmpty()) {
        if (fitJob?.isActive != true) tempoFits.prune(wants + exportHold?.let { fitWants(it.project) }.orEmpty())
        return
    }
    if (fitJob?.isActive == true && fitFor == p.tempoBpm) return
    fitJob?.cancel()
    fitFor = p.tempoBpm
    fitJob = viewModelScope.launch {
        kotlinx.coroutines.delay(250)  // tempo nudges and drags settle first
        for (w in missing) {
            val source = padSamples.native(w.file) ?: continue
            val copy = finishOrRelease(Dispatchers.Default, NativeSample::close) { tempoFits.compute(source, w.frames) }
            if (copy == null) AppLog.add("Calage au tempo impossible pour une boucle (${w.slot})")
            tempoFits.register(w.key, copy)
            if (!isActive) break
        }
        fitFor = Double.NaN
        pushAudio()
        pushLive()
    }
}

/** A live pad tapped; [velocity]: its strength (a controller's pad), the loop or hit it starts plays that loud. */
internal fun RhythmViewModel.toggleLiveBody(pad: Int, velocity: Float) {
    if (project.value.live.at(pad) == null) return
    // Started with the transport stopped (their clock runs on its own): the music plays all the same.
    val starts = !_transport.value.playing && pad !in padsSoundingNow()
    val v = velocity.takeIf { it.isFinite() && it > 0f }?.coerceAtMost(1f) ?: 1f
    padOrders(pad)
    if (NativeEngine.isAvailable) NativeEngine.toggleClip(pad, v)
    livePadTapped(pad, v)
    liveToggledForTest?.invoke(pad)
    if (starts) watchPadsAlone()
}

/**
 * Pad Live B2: the row of pads from [first] ([count] pads) launched together: [starting] start on
 * the next bar line, [stopping] stop (its loops were all on), as the engine does it
 * ([NativeEngine.launchClipRow]); a take writes each of them.
 */
internal fun RhythmViewModel.launchLiveRowBody(first: Int, count: Int, starting: List<Int>, stopping: List<Int>) {
    if (starting.isEmpty() && stopping.isEmpty()) return
    val starts = !_transport.value.playing && starting.isNotEmpty() && padsSoundingNow().isEmpty()
    (first until first + count).forEach { padOrders(it) }
    dropAloneEnd(); if (NativeEngine.isAvailable) NativeEngine.launchClipRow(first, count)
    stopping.forEach { livePadTapped(it) }
    starting.forEach { livePadTapped(it, bar = true) }
    if (starts) watchPadsAlone()
}

/** The live pads sounding or waiting now, as the engine says. */
internal fun RhythmViewModel.padsSoundingNowBody(): Set<Int> {
    livePadsSoundingForTest?.let { return it }
    if (!NativeEngine.isAvailable) return emptySet()
    val buf = IntArray(NativeEngine.LIVE_PADS)
    NativeEngine.clipStatesNow(buf)
    return buf.indices.filterTo(HashSet()) { buf[it] != 0 }
}

/** A pad started with the transport stopped: [padsAlone] until they are all off (or ▶ takes over). */
internal fun RhythmViewModel.watchPadsAlone() {
    setPadsAlone(true)
    if (padsWatch?.isActive == true) return
    padsWatch = viewModelScope.launch {
        do { kotlinx.coroutines.delay(250) } while (!_transport.value.playing && padsSoundingNow().isNotEmpty())
        setPadsAlone(false)
    }
}

internal fun RhythmViewModel.setPadsAlone(on: Boolean) {
    if (_padsAlone.value == on) return
    _padsAlone.value = on
    AppLog.add(if (on) "Pads live sans lecture : le son reste ouvert" else "Pads live arrêtés")
    // The service holds the headphones' and the calls' stops (they call stopLive) and the background.
    val app = getApplication<Application>()
    if (on) PlaybackService.start(app) else if (!_transport.value.playing) PlaybackService.stopAfterTakes(app)
}

/**
 * C18-live-47: pad [pad] silenced, not struck (another of its group is): a loop stops, and so does a hit still sounding
 * (a plain touch would strike it again). The engine only stops loops: the hit is one for that instant.
 * S-20-4: the hit may end before the order reaches the engine, which then starts it: too quiet to be heard, and it is
 * taken back at once.
 */
internal fun RhythmViewModel.cutLiveBody(pad: Int) {
    val clip = project.value.live.at(pad) ?: return
    if (!clip.oneShot) return toggleLive(pad)
    if (NativeEngine.isAvailable && pad in padsSoundingNow()) {
        val order = padOrders(pad)
        silenceHit(pad, clip)
        viewModelScope.launch {
            repeat(CUT_CHECKS) {
                kotlinx.coroutines.delay(CUT_CHECK_MS)
                // Touched again since: that touch decides.
                if (!NativeEngine.isAvailable || padOrders[this@cutLiveBody]?.get(pad) != order) return@launch
                val states = IntArray(NativeEngine.LIVE_PADS).also(NativeEngine::clipStatesNow)
                if (states[pad] == 0) return@launch
                project.value.live.at(pad)?.takeIf { it.oneShot && it.file == clip.file }?.let { silenceHit(pad, it) } ?: return@launch
            }
        }
    }
    livePadTapped(pad, cut = true)
    liveToggledForTest?.invoke(pad)
}

private fun silenceHit(pad: Int, clip: LiveClip) {
    NativeEngine.setClipParams(pad, clip.beats, false, clip.gain)
    NativeEngine.toggleClip(pad, UNHEARD)
    NativeEngine.setClipParams(pad, clip.beats, true, clip.gain)
}

/** S-20-4: a strength nobody hears (the engine takes 0 for « full »), and when a hit cut is looked at again. */
private const val UNHEARD = 0.000001f
private const val CUT_CHECK_MS = 40L
private const val CUT_CHECKS = 3

/** S-20-4: how many orders each pad got (main thread): a pad touched since it was cut is left alone. */
private val padOrders = java.util.WeakHashMap<RhythmViewModel, IntArray>()

/** One more order for pad [pad]; its number. */
private fun RhythmViewModel.padOrders(pad: Int): Int {
    val orders = padOrders.getOrPut(this) { IntArray(NativeEngine.LIVE_PADS) }
    if (pad !in orders.indices) return 0
    return ++orders[pad]
}

internal fun RhythmViewModel.stopLiveBody() {
    if (NativeEngine.isAvailable) NativeEngine.toggleClip(-1)
    livePadTapped(-1)
    liveStoppedForTest?.invoke()
}

internal fun RhythmViewModel.editLiveBody(pad: Int, key: String?, transform: (LiveClip) -> LiveClip) {
    val clip = project.value.live.at(pad) ?: return
    session.edit(key) { p -> p.copy(live = p.live.withAt(pad, transform(clip).sanitized())) }
    pushLive()
}

internal fun RhythmViewModel.setLiveBeatsBody(pad: Int, beats: Int) = editLive(pad) { it.copy(beats = beats) }

internal fun RhythmViewModel.setLiveOneShotBody(pad: Int, oneShot: Boolean) = editLive(pad) { it.copy(oneShot = oneShot) }

internal fun RhythmViewModel.setLiveGainBody(pad: Int, gain: Float) = editLive(pad, "live-gain-$pad") { it.copy(gain = gain) }

internal fun RhythmViewModel.clearLiveBody(pad: Int) {
    session.edit { p -> p.copy(live = p.live.withAt(pad, null)) }
    pushLive()
}

/** An audio file from the phone onto live pad [pad]. */
internal fun RhythmViewModel.importLiveBody(pad: Int, uri: Uri) = sampleJob(tr("Lecture du fichier…"), live = pad) {
    val app = getApplication<Application>()
    val name = PadSamples.nameFrom(displayName(app, uri))
    val pcm = try {
        AudioDecoder.decode(app, uri)
    } catch (e: AudioDecoder.TooLongException) {
        throw UserMessage(tr("Ce fichier est trop long : choisis un son plus court."))
    } catch (e: Exception) {
        throw UserMessage(tr("Ce fichier n'a pas pu être lu (%s).", e.message ?: tr("format inconnu")))
    }
    AppLog.add("Pad live ${pad + 1} : « $name », ${"%.1f".format(pcm.seconds)} s")
    padSamples.add(pcm, name).also { sayFileCut(pcm) }
}
