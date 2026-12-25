package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.RETURN_ECHO_STEM
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.RETURN_REVERB_STEM
import com.pocketstudio.model.Project

// Returns exported as stems. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Lot E: the « sans les envois » files of each send's return (reverb, echo) the project uses. */
internal fun RhythmViewModel.returnStems(p: Project): List<Pair<String, Int?>> = listOfNotNull(
    ("reverbe" to RETURN_REVERB_STEM).takeIf { p.mixer.channels.any { c -> (c.sends.getOrNull(0) ?: 0f) > 0f } },
    ("echo" to RETURN_ECHO_STEM).takeIf { p.mixer.channels.any { c -> (c.sends.getOrNull(1) ?: 0f) > 0f } },
)

/** The bus (0 reverb, 1 echo) whose return a stem holds alone, or null. */
internal fun RhythmViewModel.returnStemBus(solo: Int?): Int? = when (solo) {
    RETURN_REVERB_STEM -> 0
    RETURN_ECHO_STEM -> 1
    else -> null
}
