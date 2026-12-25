package com.pocketstudio.app.rhythm

import com.pocketstudio.model.AcidPattern

// 303: bars and pages. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** New random line (locked steps kept). */
/** Pattern length in bars of the song (12 steps in 3/4, 16 in 4/4, 20 in 5/4), whole ones within the line's 128 steps: the end of a longer line is kept when shortening. */
internal fun RhythmViewModel.setAcidBarsBody(bars: Int) {
    session.edit { p ->
        val bar = p.stepsPerBar
        p.copy(acid = p.acid.copy(length = bars.coerceIn(1, AcidPattern.MAX_STEPS / bar) * bar).sanitized())
    }
    if (_selectedAcidStep.value >= project.value.acid.length) _selectedAcidStep.value = 0
    pushAcid(project.value.acid)
    sendSongPlaces()
}

/** Copies bar [from] onto bar [to] (0-based), the usual way to build a longer line. */
internal fun RhythmViewModel.copyAcidPageBody(from: Int, to: Int) {
    session.edit { p -> p.copy(acid = p.acid.copyPage(from, to, p.stepsPerBar)) }
    pushAcid(project.value.acid)
}
