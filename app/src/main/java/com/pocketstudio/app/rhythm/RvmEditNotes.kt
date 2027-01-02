package com.pocketstudio.app.rhythm

import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Notes of the chosen track edited. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.editNotes(key: String? = null, transform: (NoteClip) -> NoteClip) {
    val id = track
    // Phase 37: a frozen track plays its audio in the song; its notes wait for « Dégeler ».
    if (com.pocketstudio.model.Freeze.isFrozen(project.value, id)) {
        _notice.value = tr("Piste gelée : « Dégeler » pour modifier ses notes.")
        return
    }
    editTrackNotes(key, id, transform)
}

/**
 * After a take (quiet edits since [before]): the Sub and Basse 2 doubling a track it wrote in
 * follow its new notes, in the same undo step; heard at once where their scene plays.
 */
internal fun RhythmViewModel.followTakeNotes(before: Project) {
    val led = project.value.instrumentTracks.map { it.id }.filter { com.pocketstudio.model.LinkedNotes.followers(before, it).isNotEmpty() }
    if (led.isEmpty()) return
    val now = project.value
    session.editQuietly { p -> led.fold(p) { acc, id -> com.pocketstudio.model.LinkedNotes.sync(before, acc, id) } }
    if (project.value === now) return
    val scenes = takeNotes.keys.map { it.first }.toSet() + project.value.scene
    for (id in led) for (f in com.pocketstudio.model.LinkedNotes.followers(before, id)) for (scene in scenes) {
        if (scene in project.value.allScenes.indices && playsNow(LiveSlots.INST + f.id, scene)) pushNotesNow(project.value.sceneView(scene).track(f.id).notes, f.id)
    }
}
