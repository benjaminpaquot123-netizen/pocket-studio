package com.pocketstudio.model.tuto

import com.pocketstudio.model.AutomationLane
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot F06, CMA-47 (tour 8, seat a, de: « Ich mach's » left the lane on « Song » while the step asked for « Pro Teil »).
 * Acceptance: dans l'étape des courbes, le tuto parle de parties qui existent et valide quand j'ai dessiné la courbe.
 * Each curve step of every course: the part it names is made when the step comes, the lane mode its text names
 * (« Boucle », « Par partie », « Morceau ») is the one its own curve is drawn in, and that curve ticks it.
 */
class F06CurveModeTest {
    private val modes = mapOf("« Boucle »" to AutomationLane.LOOP, "« Par partie »" to AutomationLane.PER_SCENE, "« Morceau »" to AutomationLane.SONG)

    @Test
    fun theModeTheTextNamesIsTheOneTheCurveIsDrawnIn() {
        val wrong = mutableListOf<String>()
        var seen = 0
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style) ?: continue
            var p = target.blank()
            for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                if (s.check.startsWith("automation")) {
                    seen++
                    val label = TutoChecks.partsOf(s).first()
                    val text = if (level == TutoLevel.Pro) s.textPro ?: s.text else s.text
                    val shown = TutoChecks.show(s, p, target)
                    val lane = shown?.automation?.firstOrNull { TutoChecks.cutoffOf(shown, it.target, s.target.ifEmpty { "pad" }) && drawn(it) }
                    val named = modes.filterKeys { it in text }.values.toSet()
                    when {
                        TutoChecks.sceneLabelled(p, label) < 0 -> wrong += "$style ${level.code} ${s.id}: no part « $label » yet"
                        shown == null || !TutoChecks.done(s, shown, target) -> wrong += "$style ${level.code} ${s.id}: its curve does not tick it"
                        named.isNotEmpty() && lane?.mode !in named -> wrong += "$style ${level.code} ${s.id}: text names $named, curve drawn in ${lane?.mode}"
                    }
                }
                if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            }
        }
        assertTrue("curve steps found", seen >= 20)
        assertEquals("", wrong.joinToString("\n"))
    }

    private fun drawn(l: AutomationLane) =
        l.values.any { it != null } || l.sceneValues.values.any { v -> v.any { it != null } } || l.songValues.any { it != null }
}
