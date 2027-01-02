package com.pocketstudio.app.rhythm

import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.withSweepMark

// Filter and its curve. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** « Filtre (balayage) »: a filter on the track's first free slot, its cutoff automated; one undo step for both (C18-morceau-15). */
internal fun RhythmViewModel.addFilterAutomationBody(ch: Int) {
    // « Montre-moi » on screen: the project itself back first, or Annuler would bring its picture.
    endTutoDemoShown()
    val c = project.value.mixer.channels.getOrNull(ch) ?: return
    val slot = c.inserts.indexOfFirst { it.effect == com.pocketstudio.model.EffectType.NONE }
    if (slot < 0 || project.value.automation.size >= AutomationLane.MAX_LANES) return
    val before = project.value
    val depth = session.undoDepth
    setInsertType(ch, slot, com.pocketstudio.model.EffectType.FILTER)
    // Refused (no room for one more effect): no curve on an empty slot.
    if (project.value.mixer.channels[ch].inserts[slot].effect != com.pocketstudio.model.EffectType.FILTER) return
    addAutomation(AutoTarget(AutoTarget.INSERT_PARAM, ch, slot, 0))
    // Its mark is saved with the project: reopened, the curve still takes it away (C18-rythme-420).
    session.edit { p -> p.withSweepMark(ch, slot, true) }
    session.commitQuietEdits(before, depth)
}
