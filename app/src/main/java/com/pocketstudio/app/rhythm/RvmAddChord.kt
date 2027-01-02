package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Note

// Add a chord. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** A whole chord of the current scale on [pitch], in one tap. */
internal fun RhythmViewModel.addChordBody(start: Int, length: Int, pitch: Int) {
    val chord = project.value.harmony.chord(pitch)
    if (refusedFull(chord.map { Note(start, length, it) })) return
    editNotes { clip -> chord.fold(clip) { c, p -> c.add(Note(start, length, p)) } }
    if (NativeEngine.isAvailable && !_transport.value.playing) chord.forEach(this::previewNote)
}
