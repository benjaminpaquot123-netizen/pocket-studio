package com.pocketstudio.app.tuto

import com.pocketstudio.app.human.TutoAnchor

import com.pocketstudio.model.Project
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
        // A project with no song in it: the parts the course makes have nothing to copy.
        val failed = try {
            TutoAnchor.built(Project(), "house", TutoLevel.entries.last(), 99); false
        } catch (e: AssertionError) {
            assertTrue(e.message.orEmpty(), e.message.orEmpty().contains("house"))
            true
        }
        if (!failed) fail("the anchor went on in silence")
    }
}
