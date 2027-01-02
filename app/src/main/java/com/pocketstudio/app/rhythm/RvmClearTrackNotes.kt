package com.pocketstudio.app.rhythm

import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import kotlinx.coroutines.flow.map

// Notes of a track edited and cleared. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Track [id]'s notes [transform]ed (one undo step); the assistant's Sub and Basse 2 that double it
 * follow ([com.pocketstudio.model.LinkedNotes]), in the engine too.
 */
internal fun RhythmViewModel.editTrackNotes(key: String?, id: Int, transform: (NoteClip) -> NoteClip) {
    val root = sampledRoot(id)
    session.edit(key) { p ->
        if (p.instrumentTracks.none { it.id == id }) p
        else com.pocketstudio.model.LinkedNotes.sync(p, p.withTrack(p.track(id).let { it.copy(notes = transform(it.notes)) }.sanitized()), id)
    }
    // followRoots here too: notes of a part not heard now are not sent, yet they may move the root every part plays.
    (listOf(id) + com.pocketstudio.model.LinkedNotes.followers(project.value, id).map { it.id }).forEach {
        pushNotes(project.value.track(it).notes, it)
        followRoots(it)
    }
    // V1-084: the notes moved the sound's own root note ([com.pocketstudio.model.withFittedSampleRoots]): said, never silently.
    val now = sampledRoot(id)
    if (root != null && now != null && now != root) {
        val english = com.pocketstudio.app.settings.SettingsStore.state.value.englishNotes
        _notice.value = tr("La note d'origine du son passe à %s, pour suivre tes notes.", com.pocketstudio.model.RootNote.name(now, english))
    }
}

/** The root note of the sound track [id] plays, when it is a recorded one. */
private fun RhythmViewModel.sampledRoot(id: Int): Float? =
    project.value.instrumentTracks.firstOrNull { it.id == id }
        ?.takeIf { it.engine == com.pocketstudio.model.InstrumentTrack.ENGINE_SAMPLED && it.sampled.file != null }?.sampled?.root

/** Empties track [id]'s notes in the scene shown (one undo step), whichever track is open. */
internal fun RhythmViewModel.clearTrackNotesBody(id: Int) {
    if (project.value.instrumentTracks.none { it.id == id }) return
    // C18-notes-14: a frozen track plays its sound, not its notes: they wait for « Dégeler », as on the notes page.
    if (refusedFrozen(id, tr("Piste gelée : « Dégeler » pour modifier ses notes."))) return
    val gone = project.value.track(id).notes.notes.size
    editTrackNotes(null, id) { it.cleared() }
    if (gone > 0) saidDone(tr("Notes effacées : %d", gone))  // V2-195, as on the notes page
}
