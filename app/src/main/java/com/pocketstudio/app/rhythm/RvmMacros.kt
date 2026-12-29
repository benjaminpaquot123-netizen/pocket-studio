package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MASTER
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.Macros
import com.pocketstudio.model.Mixer

// Macro knobs. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

// --- Quick sound play: macros, pad XY, ready-made effects -------------------------------

/** One quick control of a track (a knob drag is one undo step). */
internal fun RhythmViewModel.setMacroBody(ch: Int, macro: Int, value: Float) = setMacros(ch, mapOf(macro to value), "macro-$ch-$macro")

/** The pad XY: two macros at once (one drag, one undo step). */
internal fun RhythmViewModel.setMacroPairBody(ch: Int, x: Int, xValue: Float, y: Int, yValue: Float) = setMacros(ch, mapOf(x to xValue, y to yValue), "macro-xy-$ch")

internal fun RhythmViewModel.setMacros(ch: Int, values: Map<Int, Float>, key: String) {
    if (ch !in 0 until Mixer.CHANNELS || ch == MASTER) return
    project.value.mixer.channels.getOrNull(ch)?.let { c ->
        values.forEach { (m, v) -> takeGesture(AutoTarget.macro(ch, m), v.coerceIn(0f, 1f), c.macros.getOrElse(m) { 0f }) }
    }
    val was = project.value
    session.edit(key) { p ->
        val channels = p.mixer.channels.toMutableList()
        channels[ch] = channels[ch].let { c -> c.copy(macros = Macros.sanitized(c.macros.mapIndexed { m, old -> values[m] ?: old })) }
        p.copy(mixer = p.mixer.copy(channels = channels))
    }
    if (NativeEngine.isAvailable) values.keys.forEach { m -> NativeEngine.setMacro(ch, m, project.value.mixer.channels[ch].macros[m]) }
    routePad(ch)
    values.forEach { (m, v) -> recordAutomation(AutoTarget.macro(ch, m), v.coerceIn(0f, 1f), was) }
}
