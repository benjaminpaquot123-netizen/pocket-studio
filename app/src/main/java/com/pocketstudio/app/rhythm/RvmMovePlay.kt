package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine

// Notes follow the track that moves. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** The live settings leave the old track and follow the newly selected one. */
internal fun RhythmViewModel.movePlay(from: Int, to: Int) {
    expression(NativeEngine.EXPR_BEND, 0f, from)
    expression(NativeEngine.EXPR_MOD, 0f, from)
    expression(NativeEngine.EXPR_SUSTAIN, 0f, from)
    expression(NativeEngine.EXPR_ARP_ON, 0f, from)
    _play.value = _play.value.copy(bend = 0f, mod = 0f, sustain = false)
    pushArp(to)
}
