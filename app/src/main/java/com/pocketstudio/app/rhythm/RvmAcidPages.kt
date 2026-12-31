package com.pocketstudio.app.rhythm

import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.guide.GuideAnalyzer
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.songBars

// 303: bars and pages. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** New random line (locked steps kept). */
/** Pattern length in bars of the song (12 steps in 3/4, 16 in 4/4, 20 in 5/4), whole ones within the line's 128 steps: the end of a longer line is kept when shortening. */
internal fun RhythmViewModel.setAcidBarsBody(bars: Int) {
    val before = project.value
    session.edit { p ->
        val bar = p.stepsPerBar
        p.copy(acid = p.acid.copy(length = bars.coerceIn(1, AcidPattern.MAX_STEPS / bar) * bar).sanitized())
    }
    if (_selectedAcidStep.value >= project.value.acid.length) _selectedAcidStep.value = 0
    pushAcid(project.value.acid)
    sendSongPlaces()
    // V2-039: the song's parts last as long as their longest loop: its new length is said.
    val now = project.value
    if (now.song.isNotEmpty() && now.songBars != before.songBars) saidDone(tr("Ton morceau dure maintenant %s.", GuideAnalyzer.duration(now)))
}

/** « déjà pareilles » as last said: the next copy takes it away. */
private var sameBarsSaid: String? = null

/** Copies bar [from] onto bar [to] (0-based), the usual way to build a longer line. */
internal fun RhythmViewModel.copyAcidPageBody(from: Int, to: Int) {
    val before = project.value
    val filled = before.acid.steps.drop(to * before.stepsPerBar).take(before.stepsPerBar).any { it.gate }
    session.edit { p -> p.copy(acid = p.acid.copyPage(from, to, p.stepsPerBar)) }
    if (project.value.acid == before.acid) {
        sameBarsSaid = tr("Mesures %1\$d et %2\$d : déjà pareilles, rien n'a changé.", from + 1, to + 1)
        _notice.value = sameBarsSaid
        return
    }
    pushAcid(project.value.acid)
    // « déjà pareilles » said before is no longer true beside the copy; any other message stays.
    sameBarsSaid?.let { _notice.compareAndSet(it, null) }
    // V1-051, V1-154: said, with « Annuler »; a bar already filled is named as replaced.
    saidDone(
        if (filled) tr("Mesure %1\$d : elle était remplie, elle est remplacée par la mesure %2\$d.", to + 1, from + 1)
        else tr("Mesure %1\$d : copiée dans la mesure %2\$d.", from + 1, to + 1),
    )
}
