package com.pocketstudio.app.tuto

import com.pocketstudio.app.human.TutoAnchor
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * Tour 10, REV-2: a tuto test whose anchor could not do a step went on in silence (`skipped = {}`), on a project
 * missing what the anchored chapter asks. Acceptance: un test du tuto qui ne trouve pas sa cible rougit, il ne passe
 * pas en silence.
 */
class Tour10L6AnchorSaysMissTest {
    @Test
    fun theAnchorOfEveryCourseDoesEveryStep() {
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val n = TutoCourse.of(style)!!.chaptersFor(level).size
            val missed = mutableListOf<String>()
            TutoAnchor.built(TutoTarget.of(style)!!.blank(), style, level, n + 1) { missed += it }
            assertEquals("$style/$level: steps the anchor could not do", emptyList<String>(), missed)
        }
    }

    @Test
    fun aStepItCannotDoFailsTheTestByDefault() {
        // Every automation lane taken: techno's « filter » curve (last level) is built by its need, here a need that
        // cannot be built.
        val full = (1..3).flatMap { ch -> (0..AutoTarget.MACRO_THROW_ECHO).map { AutoTarget(AutoTarget.MACRO, ch, 0, it) } }
            .filter { it.isValid }.take(AutomationLane.MAX_LANES).map { AutomationLane(it, mode = AutomationLane.SONG, songValues = List(8) { 0.5f }) }
        val failed = try {
            TutoAnchor.built(TutoTarget.of("techno")!!.blank().copy(automation = full), "techno", TutoLevel.entries.last(), 99, fulfil = { _, _, _, _ -> null }); false
        } catch (e: AssertionError) {
            assertTrue(e.message.orEmpty(), e.message.orEmpty().contains("techno"))
            true
        }
        if (!failed) fail("the anchor went on in silence")
    }
}
