package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack

// Chosen track. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.selectTrackBody(id: Int) {
    if (id == track) return
    // C18T-80: a key still down keeps sounding on its track: its note goes on in the take, up to its release.
    // The pedal lets go of that track: what it held ends here.
    val pedal = sustained.toList()
    sustained.clear()
    pedal.forEach { writeNoteOff(it) }
    val from = track
    _selectedTrack.value = id
    forgetRootNotFound()
    NativeEngine.liveTrack = id
    movePlay(from, id)
    if (followTrackBank()) showBank()
}

/**
 * Phase 37: a track the user adds to the assistant's song keeps its notes as written when the
 * song's chords change (the assistant's own tracks follow them); « Suit les accords » changes it.
 */
internal fun RhythmViewModel.userTrack(p: Project, id: Int): Project =
    if (p.style == null) p else p.withTrack(p.track(id).copy(followChords = false))

internal fun RhythmViewModel.editTrack(key: String? = null, id: Int = track, transform: (InstrumentTrack) -> InstrumentTrack) {
    // A track deleted meanwhile (a sheet still open on it): nothing, never the first track in its place.
    session.edit(key) { p -> if (p.instrumentTracks.none { it.id == id }) p else p.withTrack(transform(p.track(id)).sanitized()) }
}

/**
 * Track [id] is frozen (its song plays a recording of it): [words] say why nothing changes.
 * A change let through would go unheard until « Dégeler » (C18-rythme-46, 49, 298).
 */
internal fun RhythmViewModel.refusedFrozen(id: Int, words: String = tr("Piste gelée : « Dégeler » pour changer son son.")): Boolean {
    if (!com.pocketstudio.model.Freeze.isFrozen(project.value, id)) return false
    _notice.value = words
    return true
}

/** Track [id] is in the project (a sheet may still be open on one just deleted). */
internal fun RhythmViewModel.hasTrack(id: Int): Boolean = project.value.instrumentTracks.any { it.id == id }
