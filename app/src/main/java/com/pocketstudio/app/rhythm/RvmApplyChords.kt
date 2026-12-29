package com.pocketstudio.app.rhythm

import com.pocketstudio.app.report.AppLog
import com.pocketstudio.model.i18n.tr

// Chords of the song applied. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

private fun chordsInPlace() = tr("Accords du morceau") + " : " + tr("déjà en place")

/** « Appliquer à tout le morceau »: the chords tried become one undo step (« Fait : … Annuler »). */
internal fun RhythmViewModel.applyChordsBody() {
    val before = chordBefore ?: return
    val tried = _chordTry.value
    endChordTrial()
    if (project.value == before) {
        // V1-133: the chords the song already has: nothing to undo, but never a sheet that closes without a word.
        _notice.value = chordsInPlace()
        return
    }
    session.commitQuietEdits(before, chordDepth)
    // « déjà en place » said before is no longer true beside « Fait »; any other message stays.
    _notice.compareAndSet(chordsInPlace(), null)
    val p = project.value
    val english = com.pocketstudio.app.settings.SettingsStore.state.value.englishNotes
    // Lot 6, U14 (seat F a, screen 30): the chords the song got, not the whole progression: parts shorter than it
    // go on through it in turn (DIALOG-71: two 1-bar parts on Do Sol La m Fa: Do Sol).
    val placed = com.pocketstudio.model.ChordTrack.songScenes(p).flatMap { com.pocketstudio.model.ChordTrack.chordsOf(p, it) }.toSet()
    val names = tried?.progression?.let { pr ->
        val degrees = com.pocketstudio.model.ChordTrack.degreesOf(p, pr)
        (if (degrees.all { it in placed }) degrees else degrees.filter { it in placed }.distinct()).takeIf { it.isNotEmpty() }
            ?.joinToString(" ") { com.pocketstudio.model.ChordTrack.name(p, it, english) }
    }
    _done.value = if (names != null) tr("Fait : accords du morceau %s", names) else tr("Fait : accords du morceau changés")
    AppLog.add("Accords du morceau : ${tried?.progression ?: tried?.chords}")
}
