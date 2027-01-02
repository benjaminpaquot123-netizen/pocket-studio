package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.LIVE_EARLY_STEPS
import com.pocketstudio.app.rhythm.RhythmViewModel.LiveHeld
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveCells
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.instrumentTracks

// Notes played in the live grid. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.liveKey(id: Int, pitch: Int): Long = id.toLong() shl 8 or pitch.toLong()

/** Tests: the grid's state as the take reads it (null: [liveGrid]). */
internal fun RhythmViewModel.liveNoteHeldForTestBody(id: Int, pitch: Int): Boolean = liveKeysHeld.containsKey(liveKey(id, pitch))

/**
 * A key down on the Live page's « Notes »: it sounds on instrument track [id]; while a take
 * records, it is held until let go, then written into the scene the track plays.
 */
internal fun RhythmViewModel.liveNoteOnBody(id: Int, pitch: Int, velocity: Float) {
    if (project.value.instrumentTracks.none { it.id == id }) return
    if (_cellRecording.value?.key == com.pocketstudio.model.SongPart.ACID) return acidKeyOn(pitch, velocity)
    if (NativeEngine.isAvailable) NativeEngine.synthNoteOn(pitch, velocity, id)
    playedNoteOn(id, pitch, velocity)
    liveNoteTaken(id, pitch, velocity)
}

internal fun RhythmViewModel.liveNoteOffBody(id: Int, pitch: Int) {
    if (acidKeyOff(pitch)) return
    if (NativeEngine.isAvailable) NativeEngine.synthNoteOff(pitch, id)
    playedNoteOff(id, pitch)
    liveNoteReleased(id, pitch)
}

/**
 * A key down (on the Live page's keys or a MIDI keyboard, already sounding) into what records
 * it: the cell recording of its track, the performance take.
 */
internal fun RhythmViewModel.liveNoteTaken(id: Int, pitch: Int, velocity: Float) {
    if (_cellRecording.value?.key == com.pocketstudio.model.SongPart.inst(id)) cellHeld[liveKey(id, pitch)] = LiveHeld(playedClock(), velocity)
    // C18T-80: the take's first beat may be there before the 100 ms watch saw it.
    if (_take.value is com.pocketstudio.app.live.TakeUi.Armed) tickPerformance()
    val t = performance ?: return
    val at = takePosition()
    when (_take.value) {
        is com.pocketstudio.app.live.TakeUi.Recording -> liveKeysHeld[liveKey(id, pitch)] = LiveHeld(at, velocity)
        is com.pocketstudio.app.live.TakeUi.Armed -> if (at >= t.start - LIVE_EARLY_STEPS) liveKeysHeld[liveKey(id, pitch)] = LiveHeld(at, velocity, early = true)
        else -> Unit
    }
}

internal fun RhythmViewModel.liveNoteReleased(id: Int, pitch: Int) {
    if (liveKey(id, pitch) in played.pedalled) return  // C18-remix-106: the pedal holds it, up to [pedalUp]
    cellHeld.remove(liveKey(id, pitch))?.let { h -> cellNoteEnded(id, pitch, h, playedClock()) }
    val held = liveKeysHeld.remove(liveKey(id, pitch)) ?: return
    endLiveNote(id, pitch, held, takePosition())
}

/** A key of the take let go at [to]: written; one pressed a hair before the take starts with it, or is left out when the take did not start. */
internal fun RhythmViewModel.endLiveNote(id: Int, pitch: Int, held: LiveHeld, to: Double) {
    if (!held.early) return writeLiveNote(id, pitch, held.at, to, held.velocity)
    if (_take.value is com.pocketstudio.app.live.TakeUi.Armed) tickPerformance()
    val start = performance?.start ?: return
    if (_take.value !is com.pocketstudio.app.live.TakeUi.Recording || held.at < start - LIVE_EARLY_STEPS) return
    writeLiveNote(id, pitch, maxOf(held.at, start.toDouble()), to, held.velocity)
}

/** Step 7b: a key of Live › Notes while a 303 cell records: it sounds on the 303 and goes into the cell. */
internal fun RhythmViewModel.acidKeyOn(pitch: Int, velocity: Float) {
    acidKeys.remove(pitch); acidKeys += pitch
    if (NativeEngine.isAvailable) NativeEngine.acidLiveNote(pitch, velocity)
    cellHeld[liveKey(LiveCells.ACID_TRACK, pitch)] = LiveHeld(playedClock(), velocity)
}

/** A key let go on the 303 (false: not one of its keys): the one still held under it sounds again, sliding. */
internal fun RhythmViewModel.acidKeyOff(pitch: Int): Boolean {
    if (!acidKeys.remove(pitch)) return false
    if (NativeEngine.isAvailable) NativeEngine.acidLiveNote(acidKeys.lastOrNull() ?: -1)
    cellHeld.remove(liveKey(LiveCells.ACID_TRACK, pitch))?.let { h -> cellNoteEnded(LiveCells.ACID_TRACK, pitch, h, playedClock()) }
    return true
}

internal fun RhythmViewModel.acidKeysOff() {
    if (acidKeys.isEmpty()) return
    acidKeys.clear()
    if (NativeEngine.isAvailable) NativeEngine.acidLiveNote(-1)
}
