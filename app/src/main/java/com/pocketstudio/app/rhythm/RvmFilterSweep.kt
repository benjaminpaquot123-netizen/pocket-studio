package com.pocketstudio.app.rhythm

import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.EffectType

// Filter and its curve. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** « Filtre (balayage) »: a filter on the track's first free slot, its cutoff automated. */
internal fun RhythmViewModel.addFilterAutomationBody(ch: Int) {
    val c = project.value.mixer.channels.getOrNull(ch) ?: return
    val slot = c.inserts.indexOfFirst { it.effect == com.pocketstudio.model.EffectType.NONE }
    if (slot < 0 || project.value.automation.size >= AutomationLane.MAX_LANES) return
    setInsertType(ch, slot, com.pocketstudio.model.EffectType.FILTER)
    addAutomation(AutoTarget(AutoTarget.INSERT_PARAM, ch, slot, 0))
}
