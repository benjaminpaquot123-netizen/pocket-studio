package com.pocketstudio.app.rhythm

import com.pocketstudio.app.report.AppLog
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.MidiMapping
import kotlin.math.roundToInt

// Learned knobs and faders. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.learnBody(target: AutoTarget?) {
    _learning.value = target
}

internal fun RhythmViewModel.removeMappingBody(controller: Int) = session.edit { p -> p.copy(midiMap = p.midiMap.filterNot { it.controller == controller }) }

/**
 * A knob moved on the MIDI controller: learnt now, or applied to its setting. False when no
 * MIDI learn mapping takes it (the screen's automatic knobs may, phase 39).
 */
internal fun RhythmViewModel.midiControlBody(channel: Int, controller: Int, value: Int): Boolean {
    if (controller == com.pocketstudio.app.midi.MidiViewModel.CC_MOD_WHEEL || controller == com.pocketstudio.app.midi.MidiViewModel.CC_SUSTAIN) {
        // The pedal holds the notes of a take too (the engine already holds the sound).
        if (controller == com.pocketstudio.app.midi.MidiViewModel.CC_SUSTAIN && channel != 9) recordSustain(value >= 64)
        // Played by the engine already; C18-notes-16: and, learnt, it moves its setting too.
        if (_learning.value == null && project.value.midiMap.none { it.controller == controller }) return true
    }
    _learning.value?.let { target ->
        _learning.value = null
        session.edit { p ->
            p.copy(midiMap = (p.midiMap.filterNot { it.controller == controller || it.target == target } + MidiMapping(controller, target)).take(MidiMapping.MAX))
        }
        AppLog.add("MIDI learn : bouton $controller")
        return true
    }
    val mapping = project.value.midiMap.firstOrNull { it.controller == controller } ?: return false
    val v = value / 127f
    val t = mapping.target
    when (t.kind) {
        AutoTarget.VOLUME -> setChannelVolume(t.ch, v)
        AutoTarget.PAN -> setChannelPan(t.ch, v * 2f - 1f)
        AutoTarget.SEND -> setSend(t.ch, t.slot, v)
        AutoTarget.INSERT_PARAM -> setInsertParam(t.ch, t.slot, t.param, v)
        AutoTarget.BUS_PARAM -> setBusParam(t.slot, t.param, v)
        // During a take the 303 plays as on the Live page (heard, written into the song, its saved
        // settings kept for the rest of the song).
        AutoTarget.ACID -> if (performanceTaking && t.param in AutoTarget.ACID_PARAMS) setLiveAcid(t.param, v) else setAcidSound(t.param, v)
        MidiMapping.SYNTH -> setSynthParam(t.param, v)
        MidiMapping.PLAITS -> setPlaitsParam(t.param, v)
        // The live effects as the Live page plays them (followed, held against song curves, written into a take).
        MidiMapping.PERFORMANCE -> livePerformance(
            t.param,
            if (t.param in AutoTarget.LIVE_ON_OFF && t.param != AutoTarget.LIVE_DIVISION) (if (v > 0.5f) 1f else 0f) else v,
        )
        MidiMapping.TEMPO -> setTempo((60.0 + 140.0 * v).roundToInt().toDouble())
    }
    return true
}
