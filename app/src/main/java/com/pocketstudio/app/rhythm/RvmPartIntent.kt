package com.pocketstudio.app.rhythm

import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.session.applyTo
import com.pocketstudio.app.session.doneText
import com.pocketstudio.app.session.refusal
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.partEnergy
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
        _notice.value = intent.refusal()
        return
    }
    if (heard == null) _sessionUi.value = SessionUi()
    followPlaybackAfterHistory(heard, p)
    AppLog.add("Partie ${index + 1} : $intent")
    _done.value = intent.doneText(title)
}
