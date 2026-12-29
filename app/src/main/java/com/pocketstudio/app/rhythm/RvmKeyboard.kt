package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.track

// Synth keyboard. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.shiftKeyboardOctaveBody(delta: Int) {
    _keyboardOctave.value = (_keyboardOctave.value + delta).coerceIn(1, 7)
}

internal fun RhythmViewModel.synthNoteOnBody(note: Int, velocity: Float) {
    val press = keysDown.press(note, track)
    if (NativeEngine.isAvailable) NativeEngine.synthNoteOn(note, velocity, press.track)
    if (press.alreadyHeld) playedNoteOff(press.track, note)
    playedNoteOn(press.track, note, velocity)
    // A note another chord already holds sounds again: the take ends it there and starts it anew.
    if (press.alreadyHeld) recordNoteOff(note)
    recordNoteOn(note, velocity)
}

internal fun RhythmViewModel.synthNoteOffBody(note: Int) {
    // Still held by another key (overlapping chords): it keeps sounding.
    val on = keysDown.release(note, track) ?: return
    if (NativeEngine.isAvailable) NativeEngine.synthNoteOff(note, on)
    playedNoteOff(on, note)
    recordNoteOff(note)
}

/** Safety net: releases every synth voice (leaving the synth tab or the app). */
internal fun RhythmViewModel.synthAllOffBody() {
    keysDown.clear()
    // C18T-80: silent from here, so ended in the take too; no key stays counted as down.
    heldKeys.clear()
    sustained.clear()
    heldNotes.keys.toList().forEach(this::writeNoteOff)
    if (NativeEngine.isAvailable) NativeEngine.synthAllOff()
}
