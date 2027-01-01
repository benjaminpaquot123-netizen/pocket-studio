package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MASTER
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.insertOnCommands
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.usedStrips
import com.pocketstudio.app.rhythm.RhythmViewModel.SlotScenes
import com.pocketstudio.app.rhythm.RhythmViewModel.Waiting
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.acidKnobsDriven
import com.pocketstudio.model.audioPlays
import com.pocketstudio.model.insertsOf
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.partHeard
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.partView
import com.pocketstudio.model.remixCellOf
import com.pocketstudio.model.sceneSteps
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.songNextIndexLooped
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.songStepOf
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// Next part made ready while the song plays. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Sends scene [index] to the engine's waiting slot and arms the swap after [afterSteps] (0 = next
 * bar). A song [part] plays without its muted tracks.
 */
internal fun RhythmViewModel.stageScene(index: Int, afterSteps: Int, part: SongPart? = null, restartsSong: Boolean = false, songStep: Int = 0) {
    dropAloneEnd(); NativeEngine.setStaging(true)
    pushPart(project.value, index, part)
    NativeEngine.setStaging(false)
    placeRemixFor(songStep.takeIf { restartsSong })
    // A scene alone (not a song part) plays outside the song.
    NativeEngine.armSceneSwap(afterSteps, restartsSong, songStep, leavesSong = part == null && !restartsSong)
    val p = project.value
    waitingSent = Waiting(afterSteps, songStep, p.stepsPerBar, partContent(p, index, part))
    watchSwaps()
}

/** Where the remix started for the scene heard alone, and the song step it was placed on since (main thread only). */
private val remixBeforeJump = java.util.WeakHashMap<RhythmViewModel, Pair<Int, Int>>()

/**
 * S-19-1: a scene heard alone goes into the song on [songStep]: the engine starts the remix's song from the frame it was
 * given (moveStems, Engine.cpp), so that is the one of the part entered, not of the part heard. Null: a scene alone waits
 * instead, and the start is the one it was. In the song already, the engine moves it by itself.
 */
private fun RhythmViewModel.placeRemixFor(songStep: Int?) {
    if (_sessionUi.value.songIndex >= 0) return
    val p = project.value
    val before = remixBeforeJump.remove(this)?.takeIf { it.second == remixFromLive }?.first ?: remixFromLive
    remixFromLive = songStep?.let { remixFrom(p, it, p.scene) } ?: before
    if (songStep != null) remixBeforeJump[this] = before to remixFromLive
    pushRemixStart(p)
}

/** Loop and per-scene lanes' settings as [values] (lane index → 0..1) say, like the engine sets them. */
internal fun RhythmViewModel.applyAutomationState(p: Project, values: Map<Int, Float>) {
    values.forEach { (i, v) ->
        val t = p.automation.getOrNull(i)?.target ?: return@forEach
        when (t.kind) {
            AutoTarget.VOLUME -> NativeEngine.setChannelVolume(t.ch, v)
            AutoTarget.PAN -> NativeEngine.setChannelPan(t.ch, v * 2f - 1f)
            AutoTarget.SEND -> NativeEngine.setSend(t.ch, t.slot, v)
            AutoTarget.INSERT_PARAM -> NativeEngine.setInsertParam(t.ch, t.slot, t.param, v)
            AutoTarget.BUS_PARAM -> NativeEngine.setBusParam(t.slot, t.param, v)
            AutoTarget.ACID -> NativeEngine.setAcidParam(t.param, v)
            AutoTarget.MACRO -> NativeEngine.setMacro(t.ch, t.param, v)
            AutoTarget.SYNTH -> t.track?.let { NativeEngine.setSynthParam(t.param, v, it) }
            AutoTarget.PLAITS -> t.track?.let { NativeEngine.setPlaitsParam(t.param, v, it) }
            AutoTarget.LIVE ->
                if (t.param == AutoTarget.LIVE_REVERB_RETURN || t.param == AutoTarget.LIVE_ECHO_RETURN) {
                    NativeEngine.setBusReturn(t.param - AutoTarget.LIVE_REVERB_RETURN, v * 2f)
                } else {
                    NativeEngine.setPerformance(t.param, v)
                }
        }
    }
}

/** Scene [index] as [part] plays it. Phase 37: a frozen track's notes are silent in the song (its sound plays from its audio track). */
internal fun RhythmViewModel.viewOf(p: Project, index: Int, part: SongPart?): Project {
    val frozen = if (part != null) com.pocketstudio.model.Freeze.mutedKeys(p) else emptySet()
    return if (part != null) p.partView(if (frozen.isEmpty()) part else part.copy(muted = part.muted + frozen)) else p.sceneView(index)
}

/** Everything [pushPart] sends that waits with the part, to be compared: the two change together. */
internal fun RhythmViewModel.partContent(p: Project, index: Int, part: SongPart?): List<Any?> {
    val view = viewOf(p, index, part)
    val sceneSteps = if (part != null) null else p.sceneSteps(index)
    return listOf(
        view.drums,
        view.acid.length, view.acid.root, view.acid.steps,
        view.instrumentTracks.map { it.id to it.notes },
        (0 until AudioTrack.MAX).map { audioPlays(p, it, part, index) },
        p.audioTracks.map { t -> t.id to t.clip?.engineLoopSteps(sceneSteps, p.tempoBpm) },
        (0 until LiveSlots.COUNT).map { part?.fromBars(LiveSlots.key(it)) ?: 0 },
        part?.plays(SongPart.REMIX) ?: true,
        p.remixCellOf(part?.sceneFor(SongPart.REMIX) ?: index),
        p.automation.map { lane -> if (lane.mode == AutomationLane.PER_SCENE) lane.target to lane.valuesFor(laneSceneIn(lane.target, index, part)) else null },
        (usedStrips(p) + MASTER).map { ch ->
            val on = ArrayList<Pair<Int, Boolean>>()
            insertOnCommands(p.insertsOf(ch), stripSceneIn(ch, index, part)) { slot, plays -> on += slot to plays }
            ch to on
        },
    )
}

/** The scene strip [ch]'s track plays in [part] of scene [index] (the master and the buses: the part's). */
internal fun RhythmViewModel.stripSceneIn(ch: Int?, index: Int, part: SongPart?): Int =
    ch?.takeIf { it != MASTER }?.let(this::liveSlotOfChannel)?.let { part?.sceneFor(LiveSlots.key(it)) } ?: index

/** The scene whose « Par partie » curve on [t] plays in [part] of scene [index]. */
internal fun RhythmViewModel.laneSceneIn(t: AutoTarget, index: Int, part: SongPart?): Int = when (t.kind) {
    AutoTarget.ACID -> part?.sceneFor(SongPart.ACID) ?: index
    AutoTarget.BUS_PARAM, AutoTarget.LIVE -> index
    else -> stripSceneIn(t.ch, index, part)
}

/** Per-scene automation clips: the scene's own steps (all of them, empty ones included). */
internal fun RhythmViewModel.pushPartCurves(p: Project, index: Int, part: SongPart?) = p.automation.forEachIndexed { i, lane ->
    if (lane.mode == AutomationLane.PER_SCENE) {
        lane.valuesFor(laneSceneIn(lane.target, index, part)).forEachIndexed { step, v -> NativeEngine.setAutomationPoint(i, step, v) }
    }
}

/** The patterns of scene [index] as [part] plays them (to the playing or the waiting slot); see [partContent]. */
internal fun RhythmViewModel.pushPart(p: Project, index: Int, part: SongPart?) {
    pushingPart = true
    try {
        val view = viewOf(p, index, part)
        pushDrumPattern(view.drums)
        // The 303 knobs that lanes move in this scene stay where the automation has them;
        // the others (a lane without points here) go back to the project's setting.
        pushAcid(view.acid, keep = p.acidKnobsDriven(part?.sceneFor(SongPart.ACID) ?: index, inSong = part != null))
        view.instrumentTracks.forEach { pushNotes(it.notes, it.id) }
        for (id in 0 until AudioTrack.MAX) NativeEngine.setAudioOn(id, audioPlays(p, id, part, index))
        // "Once" clips: once per song part, or once per pass of the scene played alone.
        val sceneSteps = if (part != null) null else p.sceneSteps(index)
        // Every clip's loop goes with its part (a stale one can never be left waiting).
        p.audioTracks.forEach { t -> t.clip?.let { NativeEngine.setAudioLoop(t.id, it.engineLoopSteps(sceneSteps, p.tempoBpm)) } }
        // A part written from the live grid: each track carries on where it was (else from its start).
        for (slot in 0 until LiveSlots.COUNT) NativeEngine.setSlotOffset(slot, (part?.fromBars(LiveSlots.key(slot)) ?: 0) * p.stepsPerBar)
        // The remix: silent in a part that mutes it (it keeps its place), else heard.
        NativeEngine.setRemixOn(part?.plays(SongPart.REMIX) ?: true)
        // Lot D2: the passage of the brick the remix plays in this part (-1: the whole song).
        NativeEngine.setRemixCell(p.remixCellOf(part?.sceneFor(SongPart.REMIX) ?: index))
        pushPartCurves(p, index, part)
        // « Joue dans »: each effect heard plays in this scene or lets the sound through.
        (usedStrips(p) + MASTER).forEach { ch ->
            insertOnCommands(p.insertsOf(ch), stripSceneIn(ch, index, part)) { slot, on -> NativeEngine.setInsertOn(ch, slot, on) }
        }
    } finally {
        pushingPart = false
    }
}

/** Where [part], on now, ends in the engine's count ([partOffset]). */
internal fun RhythmViewModel.stepsToEnd(part: SongPart): Int = (project.value.partSteps(part) - partOffset).coerceAtLeast(1)

/**
 * Prepares what follows the song part now playing: the next part (or the one chosen, see
 * [SessionUi.queued]), the first again when the song starts over, or the song's end.
 */
internal fun RhythmViewModel.stageSongPart() {
    // The engine may have swapped (or ended the song) since the 40 ms watch last looked: follow
    // it first, or this would stage from a part that is no longer playing.
    if (NativeEngine.isAvailable && _transport.value.playing && NativeEngine.sceneSwaps() != swapsSeen &&
        (_sessionUi.value.pending != null || _sessionUi.value.ending)
    ) {
        swapsSeen = NativeEngine.sceneSwaps()
        onSceneSwapped()
        return
    }
    val ui = _sessionUi.value
    val p = project.value
    val song = p.song
    if (song.isEmpty() || ui.songIndex < 0) return
    val playing = ui.removed ?: song.getOrNull(ui.songIndex) ?: return
    val steps = stepsToEnd(playing)
    val next = nextSongIndex(ui)
    if (next < 0) {
        // The song ends: the engine stops on the last part's last bar line.
        _sessionUi.value = ui.copy(pending = null, ending = true)
        dropAloneEnd(); NativeEngine.armSongEnd(steps)
        waitingSent = Waiting(steps, 0, p.stepsPerBar, null)
        watchSwaps()
        alignSongPosition()
        return
    }
    val upcoming = song[next]
    _sessionUi.value = ui.copy(pending = upcoming.scene, ending = false)
    // The song position follows the arrangement: a part chosen out of order (or the song
    // starting over) moves it to that part's place; the next part in order keeps it running.
    stageScene(upcoming.scene, steps, upcoming, restartsSong = true, songStep = p.songStepOf(next))
    alignSongPosition()
}

/** Follows the engine's scene swaps (also with the screen off, while the transport runs). */
internal fun RhythmViewModel.watchSwaps() {
    if (swapWatch?.isActive == true) return
    swapsSeen = NativeEngine.sceneSwaps()
    swapWatch = viewModelScope.launch {
        while (NativeEngine.isAvailable && _transport.value.playing && (_sessionUi.value.pending != null || _sessionUi.value.songIndex >= 0)) {
            val swaps = NativeEngine.sceneSwaps()
            if (swaps != swapsSeen) {
                swapsSeen = swaps
                onSceneSwapped()
            }
            kotlinx.coroutines.delay(40)
        }
    }
}

internal fun RhythmViewModel.onSceneSwapped() {
    val ui = _sessionUi.value
    if (ui.ending) {
        songEnded()
        return
    }
    val now = ui.pending ?: return
    beforeSwap = slotScenesNow()
    heardScene = now
    partOffset = 0
    val song = project.value.song
    val index = when {
        song.isEmpty() -> -1
        ui.songIndex >= 0 -> songNextIndexLooped(ui.songIndex, ui.queued, song.size, loops = true, loop = if (recordingSong) null else loopNow())
        else -> ui.queued.takeIf { it in song.indices } ?: -1  // the song starts from the part chosen
    }
    // A whole scene (a song part) took over: the live grid plays it as the engine does, each
    // track on its scene of the part (a muted one stopped), from the step it really started on.
    _liveGrid.value = gridOfPart(song.getOrNull(index)?.takeIf { it.scene == now }, now, liveTransportStep(), slotStatesNow())
    stagedFrom.fill(null)
    // The engine already plays it: only the screens follow (no undo step).
    if (screensFollow(ui)) session.showQuietly { it.switchScene(now) }
    // Edits the waiting copy missed ("rester sur ma scène", a track removed everywhere): it plays now.
    if (restageJob?.isActive == true) {
        restageJob?.cancel()
        val part = song.getOrNull(index)?.takeIf { it.scene == now }
        if (partContent(project.value, now, part) != waitingSent?.content) pushPart(project.value, now, part)
    }
    if (index >= 0) {
        _sessionUi.value = SessionUi(songIndex = index)
        if (placesWait) pushPlaces()
        stageSongPart()
    } else {
        _sessionUi.value = SessionUi()
    }
}

/** The engine stopped on the song's last bar line: the app stops too (a microphone take is kept). */
internal fun RhythmViewModel.songEnded() {
    AppLog.add("Fin du morceau")
    // V2-080: the pads' loops keep to the music, and stop with it: said, where one was playing.
    val loops = padsSoundingNow().any { project.value.live.at(it)?.oneShot == false }
    val said = _notice.value
    if (_audioRecording.value != null) stopAudioRecording()
    else if (_transport.value.playing) toggleTransport()
    // Played to its end: ▶ starts it from the top again.
    _playFrom.value = 0
    playFromChosen = -1
    if (loops && _notice.value === said) _notice.value = tr("La musique s'arrête : les boucles de tes pads aussi.")
}

/** The steps of its loop grid slot [slot] had already played when the part heard began on [scene] (« Fill à la fin »: 3 bars). */
internal fun RhythmViewModel.slotFrom(p: Project, slot: Int, scene: Int): Int {
    val part = partHeard() ?: return 0
    val key = LiveSlots.key(slot)
    return if (part.sceneFor(key) == scene) part.fromBars(key) * p.stepsPerBar else 0
}

internal fun RhythmViewModel.slotScenesNow(): SlotScenes {
    val p = project.value
    val scenes = IntArray(LiveSlots.COUNT) { s -> sceneOfSlot(p, s) ?: -1 }
    return SlotScenes(scenes, IntArray(LiveSlots.COUNT) { s -> slotFrom(p, s, scenes[s]) }, partHeard()?.let(this::stepsToEnd) ?: p.sceneSteps(engineScene(p)))
}
