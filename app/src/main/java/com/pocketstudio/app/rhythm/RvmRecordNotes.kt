package com.pocketstudio.app.rhythm

import com.pocketstudio.app.Metrics
import com.pocketstudio.app.rhythm.RhythmViewModel.HeldNote
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Notes written while recording. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** « Ma mélodie »'s take written: every part where it has nothing plays it (with the take, one undo step). */
internal fun RhythmViewModel.spreadMelody() {
    val id = com.pocketstudio.model.SimpleMelody.trackOf(project.value)
        // V2-056: the eight tracks taken, the take went on the user's own melody.
        ?: track.takeIf { id -> project.value.instrumentTracks.any { it.id == id && isMelodyName(it.name) } } ?: return
    val scenes = takeNotes.filter { (k, v) -> k.second == id && v.isNotEmpty() }.keys.map { it.first }.distinct()
    if (scenes.isEmpty()) return
    scenes.forEach { scene -> session.editQuietly { com.pocketstudio.model.SimpleMelody.spread(it, id, scene) } }
    if (!NativeEngine.isCapturing) playingPart()?.let { pushPart(project.value, it.scene, it) }
}

/** The place a gesture is heard at, in sixteenths of the playing scene, or null when nothing is recorded (not armed, stopped). */
internal fun RhythmViewModel.recordPosition(): Double? {
    if (!_recording.value || !_transport.value.playing) return null
    recordPositionForTest?.let { return it }
    if (!NativeEngine.isAvailable) return null
    // What is heard lags what is rendered by the output latency (much more over Bluetooth).
    val latencyMs = Metrics.streamInfo.value.outputLatencyMs.takeIf { it > 0 } ?: 0.0
    return NativeEngine.playPosition() - latencyMs / 1000.0 * project.value.tempoBpm / 15.0
}

/** [p] with [edit] made in scene [scene] (shown or not), the scene shown kept. */
internal fun RhythmViewModel.inScene(p: Project, scene: Int, edit: (Project) -> Project): Project =
    if (scene == p.scene || scene !in p.allScenes.indices) edit(p) else edit(p.switchScene(scene)).switchScene(p.scene)

/** A note played live (keyboard or MIDI) while recording: remembered until released. */
/** Track [id]'s loop in scene [scene], in ticks. */
internal fun RhythmViewModel.clipTicks(id: Int, scene: Int): Int = project.value.sceneView(scene).track(id).notes.ticks

internal fun RhythmViewModel.recordNoteOnBody(pitch: Int, velocity: Float) {
    val id = track
    if (_noteTake.value != null && _recording.value) takeKeys++
    if (_recording.value) heldKeys[pitch] = (heldKeys[pitch] ?: 0) + 1
    val at = recordAt(LiveSlots.INST + id) { clipTicks(id, it) }
    if (at == null) {
        sayTooEarly()
        takeDropped { "key $pitch: ${whyNotRecorded()}" }
        return
    }
    // The same note again while the pedal or another key held the one before: that one ends here.
    sustained.remove(pitch)
    writeNoteOff(pitch)
    heldNotes[pitch] = HeldNote(at.second, velocity, id, at.first)
}

/**
 * The sustain pedal (MIDI CC 64) down or up: while it is down, a key released keeps its note
 * going, written in the take with the length heard (up to the pedal's release).
 */
internal fun RhythmViewModel.recordSustainBody(down: Boolean) {
    sustainDown = down
    if (down) return
    pedalUp()
    val released = sustained.toList()
    sustained.clear()
    released.forEach { writeNoteOff(it) }
}

/** Why a gesture is not recorded now (the take's journal line). */
internal fun RhythmViewModel.whyNotRecorded(): String = when {
    !_recording.value -> "not armed"
    !_transport.value.playing -> "transport stopped"
    else -> recordPosition()?.let { String.format(java.util.Locale.ROOT, "position %.2f (before the take's first step)", it) }
        ?: "no position (engine ${if (NativeEngine.isAvailable) "on" else "off"})"
}

/** V1-027: played during the count-in, it is not in the take: said once a take (a short line, never a window over the keys). */
internal fun RhythmViewModel.sayTooEarly() {
    if (_noteTake.value == null || takeDrops.isNotEmpty() || (recordPosition() ?: return) >= 0) return
    android.widget.Toast.makeText(getApplication(), tr("La prise commence après le décompte."), android.widget.Toast.LENGTH_SHORT).show()
}

internal fun RhythmViewModel.takeDropped(why: () -> String) {
    if (_noteTake.value == null || !_recording.value) return
    val said = why()
    // S06: a loop found full is always kept, four keys touched too early or not: it is what the user is told.
    if (takeDrops.size < 4 || ("clip full" in said && takeDrops.none { "clip full" in it })) takeDrops += said
}

internal fun RhythmViewModel.recordNoteOffBody(pitch: Int) {
    val down = (heldKeys.remove(pitch) ?: 0) - 1
    if (down > 0) {
        heldKeys[pitch] = down
        return
    }
    if (sustainDown && pitch in heldNotes) {
        sustained += pitch
        return
    }
    writeNoteOff(pitch)
}

/** MIDI notes arrive here too (they already sound): recorded when armed. */
internal fun RhythmViewModel.midiNoteBody(channel: Int, pitch: Int, velocity: Float, on: Boolean) {
    if (channel == 9) {
        if (on && pitch in 36 until 36 + DrumPattern.PAD_COUNT) {
            playedPad(pitch - 36, velocity)
            recordPad(pitch - 36, velocity)
            if (_cellRecording.value?.key == com.pocketstudio.model.SongPart.DRUMS) {
                cellHits += com.pocketstudio.model.PlayedMemory.KeptHit(pitch - 36, velocity, playedClock())
            }
        }
    } else if (on) {
        // n° 9: an Acid 303 cell recording: the keyboard plays the 303 into it (MidiViewModel.keysToAcid).
        if (_cellRecording.value?.key == com.pocketstudio.model.SongPart.ACID) {
            midiKeyTrack.remove(pitch)?.let { liveNoteReleased(it, pitch) }
            acidKeyOn(pitch, velocity)
            return
        }
        playedNoteOn(track, pitch, velocity)
        recordNoteOn(pitch, velocity)
        // Step 4f: on the Live page, a cell recording and a take keep the keyboard's notes too.
        midiKeyTrack.remove(pitch)?.let { liveNoteReleased(it, pitch) }
        midiKeyTrack[pitch] = track
        liveNoteTaken(track, pitch, velocity)
    } else {
        if (acidKeyOff(pitch)) return
        playedNoteOff(midiKeyTrack[pitch] ?: track, pitch)
        recordNoteOff(pitch)
        liveNoteReleased(midiKeyTrack.remove(pitch) ?: track, pitch)
    }
}
