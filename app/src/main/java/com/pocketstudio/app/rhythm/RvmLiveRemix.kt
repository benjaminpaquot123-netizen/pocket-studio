package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.liveStateOf
import com.pocketstudio.model.remixCellOf

// Remix cells in the live grid. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** The grid as it plays now: every column on the scene heard when nothing was launched apart. */
internal fun RhythmViewModel.liveNow(): LiveState = _liveGrid.value ?: LiveState.on(heardScene ?: project.value.scene)

/**
 * Lot D2: a remix cell changed (a passage chosen or taken away): the remix slot plays what the
 * brick it plays now holds, at once, at its place (the song part's, else the grid's).
 */
/** Lot D2: what a remix cell's choice said (« Voix dans la case Remix de la brique C. »), or why not. */
internal fun RhythmViewModel.liveRemixSaysBody(text: String) {
    _notice.value = text
}

internal fun RhythmViewModel.liveRemixPushedBody() {
    if (!NativeEngine.isAvailable || NativeEngine.isCapturing || pushingPart) return
    val p = project.value
    val scene = playingPart()?.sceneFor(SongPart.REMIX) ?: liveNow().slot(LiveSlots.REMIX).playing
    if (scene >= 0) NativeEngine.setRemixCell(p.remixCellOf(scene))
}

/** The grid as song part [part] plays (null: scene [scene] alone), from [start] or the engine's [states]. */
internal fun RhythmViewModel.gridOfPart(part: SongPart?, scene: Int, start: Int, states: IntArray?): LiveState =
    project.value.liveStateOf(part, scene, start, states)

/** The engine's slots now (tag playing, tag waiting, start step each), or null without an engine. */
internal fun RhythmViewModel.slotStatesNow(): IntArray? {
    if (!NativeEngine.isAvailable) return slotStatesForTest
    return IntArray(NativeEngine.SLOTS * 3).also(NativeEngine::slotStates)
}

internal fun RhythmViewModel.liveTransportStep(): Int = if (NativeEngine.isAvailable) NativeEngine.transportStep().coerceAtLeast(0) else takeClockForTest.coerceAtLeast(0)

/** Tests: the engine swapped song part [index] in (its slots as [states] say), seen by the 40 ms watch. */
internal fun RhythmViewModel.songPartSwappedForTestBody(index: Int, states: IntArray) {
    val part = project.value.song.getOrNull(index) ?: return
    beforeSwap = slotScenesNow()
    slotStatesForTest = states
    heardScene = part.scene
    partOffset = 0
    _sessionUi.value = SessionUi(songIndex = index)
    _liveGrid.value = gridOfPart(part, part.scene, liveTransportStep(), slotStatesNow())
}

/** The grid slot whose track automation lane target [t] belongs to (null: the master, buses, whole mix). */
internal fun RhythmViewModel.laneSlot(t: AutoTarget): Int? = when (t.kind) {
    AutoTarget.ACID -> LiveSlots.ACID
    AutoTarget.BUS_PARAM, AutoTarget.LIVE -> null
    else -> liveSlotOfChannel(t.ch)
}

internal fun RhythmViewModel.laneSceneForTestBody(t: AutoTarget): Int? = sceneOfSlot(project.value, laneSlot(t))

/** Tests (no engine): song part [index] chosen to come next (« ensuite »), as [playSongPart] does while the song plays. */
internal fun RhythmViewModel.queueSongPartForTestBody(index: Int) {
    _sessionUi.value = _sessionUi.value.copy(queued = index)
}

/**
 * Edits of [slot]'s track wait for their scene's turn: on the live grid it plays another scene
 * than the one edited, or is stopped (else as [editsWait]).
 */
internal fun RhythmViewModel.waitsFor(slot: Int): Boolean {
    val g = _liveGrid.value
    if (g == null || !g.diverged || pushingPart || NativeEngine.isCapturing || !_transport.value.playing) return editsWait
    return g.slot(slot).playing != project.value.scene
}

internal fun RhythmViewModel.waitsForTestBody(slot: Int): Boolean = waitsFor(slot)
