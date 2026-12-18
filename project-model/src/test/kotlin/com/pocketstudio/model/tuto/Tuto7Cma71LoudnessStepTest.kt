package com.pocketstudio.model.tuto

import com.pocketstudio.model.LoudnessTarget
import com.pocketstudio.model.LoudnessTargets
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot TUTO-7, CMA-71. Acceptance: le tuto me fait régler le volume cible là où il se trouve, et le chapitre se coche quand
 * je l'ai réglé. Every style's loudness step: its words name the place (« Sortie générale », « Volume visé ») and the choice;
 * reached as a user reaches it, it is not ticked already; setting the named target ticks it, another target does not.
 */
class Tuto7Cma71LoudnessStepTest {
    private val chips = mapOf("CLUB" to "« Club »", "AUTO" to "« Auto (style) »", "STREAMING" to "« Streaming »")

    @Test
    fun theLoudnessStepSaysWhereAndTicksOnlyWhenSet() {
        val bad = mutableListOf<String>()
        var seen = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style) ?: continue
            for (level in TutoLevel.entries) {
                var p = target.blank()
                for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                    val check = s.check
                    if (check != null && check.startsWith("loudness:")) {
                        seen++
                        val name = check.removePrefix("loudness:")
                        val words = s.textFor(level)
                        if ("« Sortie générale »" !in words || "« Volume visé »" !in words || chips.getValue(name) !in words) bad += "$style ${level.code}: words « $words »"
                        if (TutoChecks.done(s, p, target)) bad += "$style ${level.code}: ticked before « Volume visé » is set (${p.mixer.target})"
                        for (t in LoudnessTarget.entries) {
                            val set = p.copy(mixer = LoudnessTargets.withTarget(p.mixer, t))
                            if (TutoChecks.done(s, set, target) != (t.name == name)) bad += "$style ${level.code}: $t gives ${!(t.name == name)}"
                        }
                    }
                    if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target, level) ?: p
                }
            }
        }
        assertTrue("no loudness step seen", seen > 0)
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
