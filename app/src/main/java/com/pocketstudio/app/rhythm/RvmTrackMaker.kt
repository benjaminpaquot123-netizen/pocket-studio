package com.pocketstudio.app.rhythm

import com.pocketstudio.app.report.AppLog
import com.pocketstudio.model.firstTrackDeleted
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.intoFirstTrack
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.first

// Ready made tracks. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** The melodies « Écrire une mélodie » wrote since the app opened: one taken back is not written again (V1-192). */
private val melodiesWritten = java.util.WeakHashMap<RhythmViewModel, List<com.pocketstudio.model.NoteClip>>()

/**
 * A new instrument track for [kind] (a melody, chords, a bass…), named for it, with a sound
 * suited to it (the style's, when the project was made from one), selected at once; with
 * [write], eight bars of melody in the song's key in the scene shown. One step to undo.
 */
internal fun RhythmViewModel.addTrackOfBody(kind: com.pocketstudio.model.TrackKind, write: Boolean) {
    val p = project.value
    val style = (p.style ?: com.pocketstudio.app.library.styleOfProject(p.name))?.let(com.pocketstudio.model.StarterWizard::style)
    val next = com.pocketstudio.model.NewTracks.add(p, kind, style, write, melodiesWritten[this].orEmpty()) ?: run {
        _notice.value = tr("Huit pistes d'instruments au maximum : supprime-en une pour en ajouter une autre.")
        return
    }
    val added = next.tracks.firstOrNull { t -> p.tracks.none { it.id == t.id } }?.id ?: 0  // 0: it took the deleted first one's place (C18-rythme-137)
    if (write) melodiesWritten[this] = melodiesWritten[this].orEmpty() + next.track(added).notes
    val reuse = p.firstTrackDeleted && added != 0
    val id = if (reuse) 0 else added
    session.edit { userTrack(next, added).let { if (reuse) it.intoFirstTrack(added) else it } }
    pushTracks()
    pushMixer()
    pushAutomation()
    selectTrack(id)
    if (write) _notice.value = tr("Mélodie écrite : 8 mesures dans la tonalité du morceau, dans la partie %s. « Annuler » la retire.", project.value.sceneTitle(project.value.scene)).also { melodySaid = it to id }
    else saidDone(tr("Piste « %s » ajoutée.", com.pocketstudio.model.DefaultNames.shown(project.value.track(id).name)))  // V2-334
    AppLog.add("Piste ajoutée : ${project.value.track(id).name}${if (write) " (mélodie écrite)" else ""}")
}

/** V1-076: the written melody taken back (its track is gone), « Mélodie écrite… » goes with it. */
internal fun RhythmViewModel.dropMelodyNotice() {
    val (said, id) = melodySaid ?: return
    val p = project.value
    if (if (id == 0) !p.firstTrackDeleted else p.tracks.any { it.id == id }) return
    melodySaid = null
    if (_notice.value == said) dismissNotice()
}
