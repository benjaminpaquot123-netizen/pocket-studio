package com.pocketstudio.app.rhythm

import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Take of notes kept. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Audit ultra round 4 (T4-26, CI 243 JourneyTest « the take's notes: [] »): the notes go to the part heard (the song
 * playing another part than the one shown), and the screen kept showing the part without them: « 4 notes » said,
 * none seen. The part that got them all is shown (the song plays on; its edits wait for that part's turn as when
 * staying on a part). Notes spread over several parts (the take crossed a part change): the screen stays.
 */
internal fun RhythmViewModel.showTheTakesPart() {
    val scenes = takeNotes.filterValues { it.isNotEmpty() }.keys.map { it.first }.toSet() +
        takeHits.map { it.first } + takeReplacedHits.keys.map { it.first }  // C18-remix-41: hits played again too
    val only = scenes.singleOrNull() ?: return
    if (only != project.value.scene && only in project.value.allScenes.indices) showSceneToEdit(only)
}

/** « Garder »: the take stays as it is (it already is in the project); the card goes. */
internal fun RhythmViewModel.keepNoteTakeBody() {
    if (_noteTake.value?.phase == com.pocketstudio.app.record.TakePhase.DONE) _noteTake.value = null
}

/** « Garder » touched on the card: the take stays, and where to find its melody is said (V1-097). */
internal fun RhythmViewModel.keepTakeAndSay() {
    val done = _noteTake.value?.phase == com.pocketstudio.app.record.TakePhase.DONE
    val ids = takeNotes.filterValues { it.isNotEmpty() }.keys.map { it.second }.toSet()
    val names = project.value.instrumentTracks.filter { it.id in ids }.map { DefaultNames.shown(it.name) }
    keepNoteTake()
    if (!done || names.isEmpty()) return
    android.widget.Toast.makeText(getApplication(), tr("Ta prise est gardée sur la piste « %s ».", names.joinToString(", ")), android.widget.Toast.LENGTH_SHORT).show()
}

/** The song shown is another one (a version put back): the take before it has nothing to redo or take out there. */
internal fun RhythmViewModel.dropTakeCard() {
    keepNoteTake()
    takeNotes = HashMap()
    takeHits = ArrayList()
    takeReplaced = HashMap()
    takeReplacedHits = HashMap()
}
