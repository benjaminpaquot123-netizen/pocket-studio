package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.RETURN_ECHO_STEM
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.RETURN_REVERB_STEM
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Project
import com.pocketstudio.model.allLayers

// Returns exported as stems. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Lot E: the « sans les envois » files of each send's return (reverb, echo) the project uses, wherever it is fed from (C18-rythme-192). */
internal fun RhythmViewModel.returnStems(p: Project): List<Pair<String, Int?>> = listOfNotNull(
    ("reverbe" to RETURN_REVERB_STEM).takeIf { p.feedsReturn(0) },
    ("echo" to RETURN_ECHO_STEM).takeIf { p.feedsReturn(1) },
)

/** « Espace » among the quick controls: it feeds the reverb, and the echo above half (Mixer::updateTargets). */
private const val MACRO_SPACE = 3

/** True when something sends to [bus]: a strip's send or its « Espace », a layer's send, or a curve on one of them or on a throw. */
private fun Project.feedsReturn(bus: Int): Boolean {
    val space = if (bus == 0) 0f else 0.5f
    // A curve along the song has the last word on its setting: one that stays at 0 closes a send left open on its strip.
    val drawn = automation.filter { it.mode == AutomationLane.SONG && song.isNotEmpty() && it.songValues.any { v -> v != null } }.map { it.target }.toSet()
    fun heard(target: AutoTarget, value: Float?, above: Float) = (value ?: 0f) > above && target !in drawn
    val strips = mixer.channels.withIndex().any { (ch, c) ->
        heard(AutoTarget(AutoTarget.SEND, ch, bus), c.sends.getOrNull(bus), 0f) || heard(AutoTarget.macro(ch, MACRO_SPACE), c.macros.getOrNull(MACRO_SPACE), space)
    }
    return strips || allLayers.values.any { layers -> layers.any { !it.mute && (it.sends.getOrNull(bus) ?: 0f) > 0f } } ||
        automation.any { lane ->
            val above = when {
                lane.target.kind == AutoTarget.SEND && lane.target.slot == bus -> 0f
                lane.target.kind == AutoTarget.MACRO && lane.target.param == MACRO_SPACE -> space
                lane.target.kind == AutoTarget.MACRO && lane.target.param == AutoTarget.MACRO_THROW_REVERB + bus -> 0.5f
                lane.target.kind == AutoTarget.LIVE && lane.target.param == AutoTarget.LIVE_THROW_REVERB + bus -> 0.5f
                else -> return@any false
            }
            val curves = when (lane.mode) {
                AutomationLane.SONG -> listOf(lane.songValues)
                AutomationLane.PER_SCENE -> lane.sceneValues.values.toList()
                else -> listOf(lane.values)
            }
            curves.any { points -> points.any { it != null && it > above } }
        }
}

/** The bus (0 reverb, 1 echo) whose return a stem holds alone, or null. */
internal fun RhythmViewModel.returnStemBus(solo: Int?): Int? = when (solo) {
    RETURN_REVERB_STEM -> 0
    RETURN_ECHO_STEM -> 1
    else -> null
}
