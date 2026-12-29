package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine

// Notes follow the track that moves. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** The live settings leave the old track and follow the newly selected one. */
internal fun RhythmViewModel.movePlay(from: Int, to: Int) {
    expression(NativeEngine.EXPR_BEND, 0f, from)
    expression(NativeEngine.EXPR_MOD, 0f, from)
    expression(NativeEngine.EXPR_SUSTAIN, 0f, from)
    expression(NativeEngine.EXPR_ARP_ON, 0f, from)
    // C18-remix-44: the screen's « Sustain » goes off with the track, for the take too (a pedal still down stays down).
    if (_play.value.sustain) recordSustain(false)
    _play.value = _play.value.copy(bend = 0f, mod = 0f, sustain = false)
    pushArp(to)
}
