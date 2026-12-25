package com.pocketstudio.model.tuto

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot TUTO-7, SONS-38 (tutorial part). Acceptance: quand je veux une tonalité (ex. la mineur), le tuto me dit où la régler.
 * Every style's key step, at every level: its words say the way (« Y aller » ouvre la fiche Tonalité), its spot is the key
 * sheet's; reached as a user reaches it, it is not ticked already; the style's key ticks it. The panel's button side is
 * proven by Tour9TutoKeyWayInSightTest and T9S4KeyButtonNamedAsSaidTest; the keyboard side by F17ScaleKeyTest.
 */
class Tuto7Sons38KeyStepSaysWhereTest {
    @Test
    fun theKeyStepSaysWhereTheKeyIsSet() {
        val bad = mutableListOf<String>()
        var seen = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style) ?: continue
            for (level in TutoLevel.entries) {
                var p = target.blank()
                for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                    if (s.check == "key") {
                        seen++
                        val words = s.textFor(level)
                        if ("« Y aller »" !in words || "fiche Tonalité" !in words) bad += "$style ${level.code}: words « $words »"
                        if (s.spot != "tuto.key") bad += "$style ${level.code}: spot ${s.spot}"
                        if (TutoChecks.done(s, p, target)) bad += "$style ${level.code}: ticked before the key is set"
                        val set = p.copy(harmony = target.harmony)
                        if (!TutoChecks.done(s, set, target)) bad += "$style ${level.code}: the style's key does not tick it"
                    }
                    if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target, level) ?: p
                }
            }
        }
        assertTrue("no key step seen", seen > 0)
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
