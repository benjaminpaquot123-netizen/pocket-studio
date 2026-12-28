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
    session.edit(key) { p ->
        if (p.instrumentTracks.none { it.id == id }) p
        else com.pocketstudio.model.LinkedNotes.sync(p, p.withTrack(p.track(id).let { it.copy(notes = transform(it.notes)) }.sanitized()), id)
    }
    // followRoots here too: notes of a part not heard now are not sent, yet they may move the root every part plays.
    (listOf(id) + com.pocketstudio.model.LinkedNotes.followers(project.value, id).map { it.id }).forEach {
        pushNotes(project.value.track(it).notes, it)
        followRoots(it)
    }
}

/** Empties track [id]'s notes in the scene shown (one undo step), whichever track is open. */
internal fun RhythmViewModel.clearTrackNotesBody(id: Int) {
    if (project.value.instrumentTracks.none { it.id == id }) return
    // C18-notes-14: a frozen track plays its sound, not its notes: they wait for « Dégeler », as on the notes page.
    if (refusedFrozen(id, tr("Piste gelée : « Dégeler » pour modifier ses notes."))) return
    editTrackNotes(null, id) { it.cleared() }
}
