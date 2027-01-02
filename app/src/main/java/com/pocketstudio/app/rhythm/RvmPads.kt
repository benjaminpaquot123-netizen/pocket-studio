package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Mixer
import kotlinx.coroutines.flow.first

// Pads: hit, choose, volume, pan. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Tapping a pad plays it and makes it the pad shown in the step grid. */
internal fun RhythmViewModel.hitPadBody(lane: Int) {
    // Audit stage 3 (fuzzing): a pad out of range became the selected pad, and the next cell touched crashed.
    if (lane !in 0 until DrumPattern.PAD_COUNT) return
    if (lane != _transport.value.selectedPad) {
        closeSlicer()
        leavePadError()
    }
    _transport.value = _transport.value.copy(selectedPad = lane)
    if (NativeEngine.isAvailable) NativeEngine.triggerPad(lane, 0.9f)
    playedPad(lane, 0.9f)
    recordPad(lane, 0.9f)
}

/** The selected pad's place in the stereo field, -1..1 (a drag is one undo step). */
internal fun RhythmViewModel.setPadPanBody(pan: Float) = setPadPanOf(_transport.value.selectedPad, pan)

/** The selected pad's pan gesture ended (its journal line). */
internal fun RhythmViewModel.padPanDoneBody() = padPanDoneOf(_transport.value.selectedPad)

/** Chooses pad [lane] without sounding it (its sheet opens on it, an appui long). */
internal fun RhythmViewModel.selectPadBody(lane: Int) {
    if (lane !in 0 until DrumPattern.PAD_COUNT) return
    if (lane != _transport.value.selectedPad) {
        closeSlicer()
        leavePadError()
    }
    _transport.value = _transport.value.copy(selectedPad = lane)
}

/** Pad [lane]'s own volume (its strip's fader, 0.8 = as the kit plays it); a drag is one undo step. */
internal fun RhythmViewModel.setPadVolumeBody(lane: Int, volume: Float) {
    if (lane !in 0 until DrumPattern.PAD_COUNT) return
    editChannel(Mixer.padChannel(lane), "vol") { it.copy(volume = volume.coerceIn(0f, 1f)) }
}

/** Pad [lane]'s place in the stereo field, -1..1 (a drag is one undo step). */
internal fun RhythmViewModel.setPadPanOfBody(lane: Int, pan: Float) {
    if (lane !in 0 until DrumPattern.PAD_COUNT) return
    if (padPanFrom?.first != lane) padPanFrom = lane to project.value.drums.lanes[lane].pan
    session.edit("pad-pan-$lane") { it.copy(drums = it.drums.withPadPan(lane, pan)) }
    if (NativeEngine.isAvailable) NativeEngine.setPadPan(lane, project.value.drums.lanes[lane].pan)
}

/**
 * Pad [lane]'s pan gesture ended: one line in the bug report's journal when it moved
 * (« Pan du pad 1 · Kick : centre → G 100 »), so a pan nobody meant to touch shows there.
 */
internal fun RhythmViewModel.padPanDoneOfBody(lane: Int) {
    val from = padPanFrom?.takeIf { it.first == lane }?.second ?: return
    padPanFrom = null
    val to = project.value.drums.lanes.getOrNull(lane)?.pan ?: return
    if (from != to) com.pocketstudio.app.report.Journal.action("Pan du pad ${lane + 1} · ${padName(project.value, lane)} : ${journalPan(from)} → ${journalPan(to)}")
}

/** Pad [lane] silent or heard again (« Couper ce pad »); its hits stay. */
internal fun RhythmViewModel.togglePadMuteBody(lane: Int) {
    if (lane !in 0 until DrumPattern.PAD_COUNT) return
    editChannel(Mixer.padChannel(lane), null) { it.copy(mute = !it.mute, solo = it.solo && it.mute) }
}

/**
 * Phase 37: the selected pad loops over [length] steps of its own (a polyrhythm: 3 against 4),
 * 0 = the pattern's loop. One undo step (taps of − / + in a row merge).
 */
internal fun RhythmViewModel.setPadLengthBody(length: Int) {
    val lane = _transport.value.selectedPad
    session.edit("pad-length-$lane") { it.copy(drums = it.drums.withLaneLength(lane, length)) }
    pushLane(lane)
}
