package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MASTER
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.insertOnCommands
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.usedStrips
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Freeze
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.acidKnobsDriven
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.audioPlays
import com.pocketstudio.model.insertsOf
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.liveColumnsMask
import com.pocketstudio.model.remixCellOf
import com.pocketstudio.model.sceneSteps
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.track
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// Armed cells and what has just started. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Stopped: the transport starts on [scene] (shown), the tracks outside [mask] silent from the first step. */
internal fun RhythmViewModel.startLive(scene: Int, mask: Int) {
    if (scene != project.value.scene) session.editQuietly { it.switchScene(scene) }
    _sessionUi.value = SessionUi()
    syncEngine()
    heardScene = project.value.scene
    val others = LiveSlots.ALL and mask.inv()
    // Armed before ▶: they take effect on the very first step.
    if (others != 0 && NativeEngine.isAvailable) NativeEngine.armLaunch(others, launchSteps(), -1)
    toggleTransport(songStep = aloneSongStep())
    if (others != 0) _liveGrid.value = liveNow().armed(others, -1, launchSteps())
    watchLaunches()
}

/** During the song (or a scene waiting to take over): the grid takes over, what was armed is dropped. */
internal fun RhythmViewModel.leaveSongForLive() {
    var ui = _sessionUi.value
    if (ui.songIndex < 0 && ui.pending == null && !ui.ending) return
    // A swap the 40 ms watch has not seen yet: the part it brought in is what plays.
    if (NativeEngine.isAvailable && (ui.pending != null || ui.ending) && NativeEngine.sceneSwaps() != swapsSeen) {
        swapsSeen = NativeEngine.sceneSwaps()
        onSceneSwapped()
        if (!_transport.value.playing) return  // the song just ended
        ui = _sessionUi.value
    }
    dropAloneEnd(); if (NativeEngine.isAvailable) NativeEngine.leaveSong()
    _sessionUi.value = SessionUi()
    // The part playing as the engine plays it (exact starts): what the grid and a take go on from.
    val part = project.value.song.getOrNull(ui.songIndex)
    val g = if (part != null && NativeEngine.isAvailable) gridOfPart(underWay(part), part.scene, liveTransportStep(), slotStatesNow()) else liveNow()
    partOffset = 0
    _liveGrid.value = g.cancelled(LiveSlots.ALL)
    // REP-GEL-2: the sound of a frozen instrument goes with the song: the instrument itself plays on, in the scene its slot plays.
    for (id in Freeze.frozenIds(project.value)) {
        val scene = g.slot(LiveSlots.INST + id).playing
        if (scene >= 0) pushNotesNow(project.value.sceneView(scene).track(id).notes, id)
    }
    AppLog.add("Live : le morceau ne suit plus ses parties")
}

/** [mask]'s slots take [scene]'s part (staged now) or stop (-1) on the next launch line. */
internal fun RhythmViewModel.armSlots(mask: Int, scene: Int) {
    if (scene >= 0) stopAllArmed = false  // C18-live-17: a stop more leaves « ■ Tout » as it is
    val p = project.value
    if (NativeEngine.isAvailable) {
        if (scene >= 0) {
            NativeEngine.setStaging(true)
            if (mask == LiveSlots.ALL) pushPart(p, scene, null)
            else for (k in 0 until LiveSlots.COUNT) if (mask and (1 shl k) != 0) pushSlot(p, k, scene)
            NativeEngine.setStaging(false)
        }
        NativeEngine.armLaunch(mask, launchSteps(), scene, launchGraceSteps())
    }
    for (k in 0 until LiveSlots.COUNT) if (mask and (1 shl k) != 0) stagedFrom[k] = p.takeIf { scene >= 0 }
    _liveGrid.value = liveNow().armed(mask, scene, launchSteps())
    watchLaunches()
}

/**
 * Slot [slot]'s part of [scene] to the engine (the waiting slot while staging, else the playing
 * one): its notes or clip, its per-scene curves and effects that play in some scenes only.
 */
internal fun RhythmViewModel.pushSlot(p: Project, slot: Int, scene: Int) {
    if (!NativeEngine.isAvailable) return
    pushingPart = true
    try {
        val view = p.sceneView(scene)
        NativeEngine.setSlotOffset(slot, 0)  // a pad starts its part from the start
        when (slot) {
            LiveSlots.DRUMS -> pushDrumPattern(view.drums)
            LiveSlots.ACID -> {
                NativeEngine.setAcidLength(view.acid.length)
                view.acid.steps.forEachIndexed { i, st -> NativeEngine.setAcidStep(i, st.pack()) }
            }
            LiveSlots.REMIX -> NativeEngine.setRemixCell(p.remixCellOf(scene))
            in LiveSlots.AUDIO until LiveSlots.AUDIO + 4, in LiveSlots.AUDIO2 until LiveSlots.AUDIO2 + AudioTrack.MAX - 4 -> {
                val id = LiveSlots.audioOf(slot)!!
                NativeEngine.setAudioOn(id, audioPlays(p, id, null, scene))
                p.audioTracks.firstOrNull { it.id == id }?.clip?.let { NativeEngine.setAudioLoop(id, it.engineLoopSteps(p.sceneSteps(scene), p.tempoBpm)) }
            }
            else -> view.instrumentTracks.firstOrNull { it.id == slot - LiveSlots.INST }?.let { pushNotes(it.notes, it.id) }
        }
        p.automation.forEachIndexed { i, lane ->
            val owner = if (lane.target.kind == AutoTarget.ACID) LiveSlots.ACID else liveSlotOfChannel(lane.target.ch)
            if (lane.mode == AutomationLane.PER_SCENE && owner == slot && lane.target.kind != AutoTarget.BUS_PARAM) {
                lane.valuesFor(scene).forEachIndexed { step, v -> NativeEngine.setAutomationPoint(i, step, v) }
            }
        }
        // « Joue dans » of every strip of the track (the drums: their pads with their own effects too).
        for (ch in slotStrips(p, slot)) insertOnCommands(p.insertsOf(ch), scene) { s, on -> NativeEngine.setInsertOn(ch, s, on) }
    } finally {
        pushingPart = false
    }
}

/** The mixer strips in use whose sound is grid slot [slot]'s track (the drums: channel 0 and the pads' own strips). */
internal fun RhythmViewModel.slotStripsBody(p: Project, slot: Int): List<Int> = usedStrips(p).filter { liveSlotOfChannel(it) == slot }.sorted()

/**
 * The 303 launched on [scene] (a pad or a row): its knobs that no lane drives there go back to
 * the project's settings, as the song's part does ([pushAcid] with the knobs driven kept); those
 * moved on the Live page stay where the fingers left them. Without it a knob stays where the
 * last scene's curve left it.
 */
internal fun RhythmViewModel.acidSettingsOnLaunch(p: Project, scene: Int) {
    if (!liveEngine || NativeEngine.isCapturing) return
    val keep = p.acidKnobsDriven(scene, inSong = false)
    val moved = _liveAcid.value
    p.acid.sound.values().forEachIndexed { i, v ->
        if (i in keep || i in moved) return@forEachIndexed
        liveCommandsForTest?.add("acid $i $v")
        if (NativeEngine.isAvailable) NativeEngine.setAcidParam(i, v)
    }
}

internal fun RhythmViewModel.liveSlotOfChannel(ch: Int): Int? = when {
    ch == 0 || Mixer.isPad(ch) -> LiveSlots.DRUMS
    ch == 1 -> LiveSlots.ACID
    ch == 2 -> LiveSlots.INST
    ch == 3 -> LiveSlots.REMIX
    ch in 5..11 -> LiveSlots.INST + ch - 4
    else -> AudioTrack.ofChannel(ch)?.let(LiveSlots::audio)
}

/**
 * The engine launched [slot] on [scene] (-1: stopped) at transport [step]. A part staged before
 * its scene was edited gets the edits now; every column on one scene again makes it the scene
 * heard, and the screens show it.
 */
internal fun RhythmViewModel.onLaunched(slot: Int, scene: Int, step: Int) {
    if (!_transport.value.playing || slot !in 0 until LiveSlots.COUNT) return
    val was = liveNow()
    val g = was.launched(slot, scene, step, project.value.liveColumnsMask)
    _liveGrid.value = g
    if (_take.value.running) performance?.launched(slot, scene, step)
    val p = project.value
    val from = stagedFrom[slot]
    stagedFrom[slot] = null
    if (scene >= 0 && scene == p.scene && from != null && from !== p) pushSlot(p, slot, scene)
    if (slot == LiveSlots.ACID && scene >= 0) acidSettingsOnLaunch(p, scene)
    // Every track brought to another scene pad by pad: the master and the buses follow that
    // row too (a whole row launched brought its own with it), as the song's part plays them.
    if (g.row != was.row && was.pendingRow != g.row) pushRowMaster(p, g.row)
    if (!g.diverged && !g.hasPending) {
        heardScene = g.row
        if (g.row != project.value.scene && g.row in project.value.allScenes.indices) session.editQuietly { it.switchScene(g.row) }
        if (NativeEngine.isAvailable) swapsSeen = NativeEngine.sceneSwaps()
    }
    // « ■ Tout » (4A): its last block stopped on the line, the transport stops there too.
    if (stopAllArmed && !g.hasPending) {
        stopAllArmed = false
        // V1-112: the music is cut, the pads and the effects that sound on their own with it, and the take goes on (« ■ Fin » ends it).
        // S-41-4: only a take that already has music in it; one still armed, or starting on this very line, would write silence: it is cancelled.
        val take = _take.value
        if (take is com.pocketstudio.app.live.TakeUi.Recording && take.start < step) {
            stopLive()
            liveEffectsToRest()
            return
        }
        if (take.running) cancelPerformance()
        AppLog.add("■ Tout : tout est arrêté, la lecture aussi")
        toggleTransport(songStep = aloneSongStep())
    }
}

internal fun RhythmViewModel.liveLaunchedForTestBody(slot: Int, scene: Int, step: Int) = onLaunched(slot, scene, step)

/** The master's and buses' part of scene [scene] (« Joue dans » of the master, their per-scene curves) to the engine. */
internal fun RhythmViewModel.pushRowMaster(p: Project, scene: Int) {
    liveCommandsForTest?.add("master $scene")
    if (!NativeEngine.isAvailable) return
    insertOnCommands(p.insertsOf(MASTER), scene) { s, on -> NativeEngine.setInsertOn(MASTER, s, on) }
    p.automation.forEachIndexed { i, lane ->
        if (lane.mode == AutomationLane.PER_SCENE && laneSlot(lane.target) == null) {
            lane.valuesFor(scene).forEachIndexed { step, v -> NativeEngine.setAutomationPoint(i, step, v) }
        }
    }
}

/** Reads the launches the engine made since the last look ([apply] false: forgets them). */
internal fun RhythmViewModel.drainLaunches(apply: Boolean = true) {
    if (!NativeEngine.isAvailable) return
    var total = 0
    while (true) {
        val n = NativeEngine.drainLaunchEvents(launchBuf)
        if (apply) for (i in 0 until n) onLaunched(launchBuf[i * 3], launchBuf[i * 3 + 1], launchBuf[i * 3 + 2])
        total += n
        if (n < launchBuf.size / 3) break
    }
    // Its queue full (the app asleep), some were lost: the engine's own state says where each slot is.
    if (apply && total >= 256) resyncLiveFromEngine()
}

internal fun RhythmViewModel.resyncLiveFromEngine() {
    val buf = IntArray(NativeEngine.SLOTS * 3)
    NativeEngine.slotStates(buf)
    val g = liveNow()
    _liveGrid.value = g.copy(slots = List(LiveSlots.COUNT) { k ->
        val tag = buf[k * 3]
        val pending = buf[k * 3 + 1]
        com.pocketstudio.model.LiveSlot(
            playing = if (tag == NativeEngine.ROW_TAG) g.row else tag,
            pending = pending.takeIf { it != NativeEngine.NO_LAUNCH },
            start = buf[k * 3 + 2],
        )
    })
}

/** Follows the engine's launches while some wait (also with the screen off). */
internal fun RhythmViewModel.watchLaunches() {
    if (!NativeEngine.isAvailable || launchWatch?.isActive == true) return
    launchWatch = viewModelScope.launch {
        while (_transport.value.playing && _liveGrid.value?.hasPending == true) {
            drainLaunches()
            kotlinx.coroutines.delay(30)
        }
    }
}

/** Polls the grid's clock and launches about 30 times a second while the Live page is shown. */
internal suspend fun RhythmViewModel.pollLiveGridBody() {
    if (!NativeEngine.isAvailable) return
    while (true) {
        val step = if (_transport.value.playing) NativeEngine.transportStep() else -1
        if (step != _liveClock.value) _liveClock.value = step
        if (_transport.value.playing) drainLaunches()
        awaitMovingStep()
    }
}
