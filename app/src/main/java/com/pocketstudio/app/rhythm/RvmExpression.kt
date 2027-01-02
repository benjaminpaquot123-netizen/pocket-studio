package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.track

// Bend, modulation, sustain and arpeggiator. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.expression(kind: Int, value: Float, id: Int = track) {
    if (NativeEngine.isAvailable) NativeEngine.liveExpression(kind, value, id)
}

/** -1..1, springs back to 0 (±2 semitones). */
internal fun RhythmViewModel.setBendBody(amount: Float) {
    _play.value = _play.value.copy(bend = amount)
    expression(NativeEngine.EXPR_BEND, amount * com.pocketstudio.app.midi.MidiViewModel.BEND_RANGE)
}

internal fun RhythmViewModel.setModBody(amount: Float) {
    _play.value = _play.value.copy(mod = amount)
    expression(NativeEngine.EXPR_MOD, amount)
}

internal fun RhythmViewModel.setSustainBody(on: Boolean) {
    _play.value = _play.value.copy(sustain = on)
    expression(NativeEngine.EXPR_SUSTAIN, if (on) 1f else 0f)
    recordSustain(on)  // C18-remix-44: the take holds what is heard held
}

internal fun RhythmViewModel.setArpBody(arp: ArpUi) {
    _play.value = _play.value.copy(arp = arp)
    pushArp(track)
}

internal fun RhythmViewModel.pushArp(id: Int) {
    val a = _play.value.arp
    expression(NativeEngine.EXPR_ARP_RATE, a.steps, id)
    expression(NativeEngine.EXPR_ARP_MODE, a.mode.toFloat(), id)
    expression(NativeEngine.EXPR_ARP_OCTAVES, a.octaves.toFloat(), id)
    expression(NativeEngine.EXPR_ARP_GATE, a.gate, id)
    expression(NativeEngine.EXPR_ARP_ON, if (a.on) 1f else 0f, id)
}
