package com.pocketstudio.app.rhythm

import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.session.applyTo
import com.pocketstudio.app.session.doneFor
import com.pocketstudio.app.session.refusal
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.model.partEnergy
import com.pocketstudio.model.partPlayedTimes
import com.pocketstudio.model.sceneTitle

// Intents of a part. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Why the intent just asked for was refused, for the part sheet (it hides the notice under it); null: not refused. Main thread. */
internal var partIntentRefused: String? = null

/**
 * The part sheet: [intent] on song part [index], one undo step. What plays follows as after
 * Annuler (the part on now and the next one sent again). Nothing changed (no room for a
 * scene, a part or a curve): said why. « Toutes les 3 » shows the shared scene to edit it.
 */
internal fun RhythmViewModel.partIntentBody(index: Int, intent: com.pocketstudio.app.session.PartIntent) {
    val p = project.value
    val part = p.song.getOrNull(index) ?: return
    if (intent == com.pocketstudio.app.session.PartIntent.EditAll) {
        selectScene(part.scene)
        // V2-034: the sheet is gone, its editor open: said there, over any screen.
        val times = p.partPlayedTimes(index)
        if (times > 1) _done.value = trCount(times, "Tes changements valent pour un seul passage de %2\$s.", "Tes changements valent pour les %1\$d passages de %2\$s.", times, p.sceneTitle(part.scene))
        return
    }
    // Before the guard below: held only by a voice's take, as the copy of a simple part is.
    if (intent == com.pocketstudio.app.session.PartIntent.DuplicateWhole) {
        if (intent.applyTo(p, index) == p) _notice.value = intent.refusal(p, index) else duplicateWholePartBody(index)
        return
    }
    if (_recording.value || _audioRecording.value != null || _takeSaving.value || performanceTaking) {
        partIntentRefused = tr("Arrête d'abord l'enregistrement pour transformer une partie.")
        _notice.value = partIntentRefused
        return
    }
    if (intent is com.pocketstudio.app.session.PartIntent.Energy && p.partEnergy(index) == intent.level) return
    val title = p.sceneTitle(part.scene)
    val heard = sceneHeard()
    session.edit { intent.applyTo(it, index) }
    if (project.value == p) {
        // V2-158: an energy says its true reason, the sheet's own words.
        val energy = intent is com.pocketstudio.app.session.PartIntent.Energy || intent is com.pocketstudio.app.session.PartIntent.WholeEnergy
        _notice.value = if (energy) intent.refusal(p, index) else intent.refusal()
        return
    }
    if (heard == null) _sessionUi.value = SessionUi()
    followPlaybackAfterHistory(heard, p)
    AppLog.add("Partie ${index + 1} : $intent")
    _done.value = intent.doneFor(p, index, title)
}
