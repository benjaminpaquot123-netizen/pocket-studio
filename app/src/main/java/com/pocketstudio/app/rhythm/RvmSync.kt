package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// Sends the whole project to the engine and follows its state. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** The audio stream (re)started: everything is sent again, instruments included. */
internal fun RhythmViewModel.engineStartedBody() {
    liveInstruments.clear()
    liveMulti.clear()
    pushedLayers.fill(null)
    pushedStacks.clear()
    pushedVoices = null
    syncEngine()
}

/**
 * L26 (REV-147 m13): another mix version is other music for the live target (the Drop mode's « settled »
 * level): its estimate starts over, as with another project. True when the version changed (the caller resets).
 */
internal fun RhythmViewModel.mixVersionSent(version: Int): Boolean {
    val changed = mixVersionInEngine >= 0 && version != mixVersionInEngine
    if (changed) loudnessResetsForTest++
    mixVersionInEngine = version
    return changed
}

/** Sends the whole project to the engine, e.g. after the audio stream (re)started. */
internal fun RhythmViewModel.syncEngineBody(p: Project) {
    val newMix = mixVersionSent(p.mixVersion)
    if (!NativeEngine.isAvailable) return
    val dropped = NativeEngine.droppedCommands
    NativeEngine.setStaging(false)  // whatever happened before, edits go to the playing scene
    NativeEngine.setTempo(p.tempoBpm)
    NativeEngine.setSwing(p.swing)
    NativeEngine.setBeatsPerBar(p.beatsPerBar)
    NativeEngine.setKitVersion(p.kitVersion)
    NativeEngine.setSoundVersion(p.soundVersion)
    NativeEngine.setMixVersion(p.mixVersion)
    // After the new version is in the queue: no block of the old mix feeds the fresh estimate.
    if (newMix) NativeEngine.resetLoudnessEstimate()
    pushPadVoices(p)
    NativeEngine.setDrumSeed(p.drumSeed)
    pushDrumPattern(p.drums)
    NativeEngine.setMetronome(_transport.value.metronome)
    pushAcid(p.acid)
    pushMixer(p)
    pushPads(p)
    pushTracks(p)
    pushAudio(p)
    pushRemix(p)
    pushAutomation(p)
    pushLive(p)
    pushLiveFxSettings(p)
    // Playing the song: the part on now keeps its muted tracks (live only: an export renders
    // the scene or the song as written, whatever plays at that moment).
    if (p === project.value && !NativeEngine.isCapturing) playingPart()?.let { pushPart(p, it.scene, it) }
    sendAgainIfDropped(dropped)
}

/**
 * The engine's queue stayed full (the stream stalled 100 ms) since [dropped]: some commands of
 * that burst were lost (stale notes or curve points). Everything is sent again a moment later
 * (three times at most in a row: a stream that stays stopped resends on its restart).
 */
internal fun RhythmViewModel.sendAgainIfDropped(dropped: Int) {
    if (NativeEngine.isCapturing) return
    if (NativeEngine.droppedCommands == dropped) {
        if (dropRetry?.isActive != true) dropRetries = 0
        return
    }
    if (dropRetries >= 3 || dropRetry?.isActive == true) return
    dropRetries++
    AppLog.add("Moteur : ${NativeEngine.droppedCommands - dropped} commandes perdues, tout est renvoyé")
    dropRetry = viewModelScope.launch {
        kotlinx.coroutines.delay(300)
        syncEngine()
        val ui = _sessionUi.value
        if (_transport.value.playing && ui.songIndex >= 0 && ui.pending != null && !ui.ending) stageSongPart()
    }
}

/** The song part playing now, or null outside song playback, its tracks as the engine plays them ([underWay]). */
internal fun RhythmViewModel.playingPart(): SongPart? {
    val i = _sessionUi.value.songIndex
    return if (i >= 0 && _transport.value.playing) (removedPlaying ?: project.value.song.getOrNull(i))?.let(this::underWay) else null
}

/** The steps the song is into the part on now. */
internal fun RhythmViewModel.stepsIntoPart(): Int =
    partOffset + if (NativeEngine.isAvailable && _transport.value.playing) NativeEngine.absoluteStep().coerceAtLeast(0) else 0

/** [part], on now, for the engine: its tracks carry on from where they were when it started counting ([partOffset]). */
internal fun RhythmViewModel.underWay(part: SongPart): SongPart {
    val bars = partOffset / project.value.stepsPerBar.coerceAtLeast(1)
    if (bars == 0) return part
    val keys = (0 until LiveSlots.COUNT).map(LiveSlots::key) + part.from.keys
    return part.copy(from = keys.associateWith { part.fromBars(it) + bars }.filterValues { it > 0 })
}

/** Polls the pads' lights about 30 times a second while their screen is visible. */
internal suspend fun RhythmViewModel.pollLiveStatesBody() {
    // The pads' states are the native engine's own (a test's command sink has none).
    if (!NativeEngine.isNative) return
    val buf = IntArray(NativeEngine.LIVE_PADS)
    while (true) {
        NativeEngine.clipStatesNow(buf)
        val now = buf.take(LivePads.ALL)
        if (now != _liveStates.value) _liveStates.value = now
        awaitMovingStep()
    }
}

/** Writes pending changes now (the app is going to the background), and the Live take recording so far. */
internal fun RhythmViewModel.flushBody() {
    keepTakeJournal()
    viewModelScope.launch { saveAndSettleTakes() }
}

/** Writes pending changes and waits for the write (before another project is opened). */
internal suspend fun RhythmViewModel.flushNowBody() = saveAndSettleTakes()
