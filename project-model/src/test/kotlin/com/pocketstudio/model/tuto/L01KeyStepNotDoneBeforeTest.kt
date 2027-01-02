package com.pocketstudio.model.tuto

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot L01, SEA-06 (« Tonart auf A dorisch » ticked with nothing done). Acceptance: quand le tuto demande la tonalité
 * La dorien, l'étape ne se valide que si la tonalité est vraiment La dorien. Each course's key step, reached through
 * its earlier steps as the demo makes them, is not done yet; a near key (same root other scale, same scale other root)
 * does not tick it; the asked one does.
 */
class L01KeyStepNotDoneBeforeTest {
    @Test
    fun theKeyStepTicksOnlyOnTheAskedKey() {
        val bad = mutableListOf<String>()
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style) ?: continue
            var p = target.blank()
            for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                if (s.check == "key") {
                    val h = target.harmony
                    if (TutoChecks.done(s, p, target)) bad += "$style/${level.code}/${s.id}: done before the key is set (${p.harmony})"
                    val otherScale = com.pocketstudio.model.Scale.entries.first { it != h.scale && it != com.pocketstudio.model.Scale.Off }
                    if (TutoChecks.done(s, p.copy(harmony = h.copy(scale = otherScale)), target)) bad += "$style/${level.code}: done on $otherScale"
                    if (TutoChecks.done(s, p.copy(harmony = h.copy(root = (h.root + 2) % 12)), target)) bad += "$style/${level.code}: done on another root"
                    if (!TutoChecks.done(s, p.copy(harmony = h), target)) bad += "$style/${level.code}: not done on the asked key"
                    break
                }
                if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            }
        }
        assertTrue("${bad.size} key steps:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
