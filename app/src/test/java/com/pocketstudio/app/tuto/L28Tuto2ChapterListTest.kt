package com.pocketstudio.app.tuto

import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * L28-TUTO-2, TUTOA-11 (tour 4, seat E c: « 5 Bass 0/2 » while on its step 2/2, no chapter marked as the one under
 * way): the chapters' list marks the chapter being played and names the step that keeps it from its tick.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class L28Tuto2ChapterListTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theChapterUnderWayIsMarkedWithTheStepLeft() {
        val chapters = TutoCourse.of("techno")!!.chaptersFor(TutoLevel.Facile)
        val ch = chapters.indexOfFirst { it.steps.size >= 2 && it.steps.any { s -> s.listening } }
        val steps = chapters[ch].steps
        val skipped = steps.indexOfFirst { it.listening }
        // Every earlier chapter done; in this one, all but its example (passed with « Suivant » unheard), on its last step.
        val done = (chapters.take(ch).flatMap { it.steps } + steps.filterIndexed { i, _ -> i != skipped }).map { it.id }.toSet()
        val ui = TutoUi(TutoProgress("techno", TutoLevel.Facile, done = done, current = steps.last().id), chapters, ch, steps.lastIndex)
        compose.setContent { PocketStudioTheme { TutoChapterList(ui, goTo = {}, setLevel = {}, quit = {}, close = {}) } }
        compose.waitForIdle()
        val said = "En cours · il reste l'étape ${skipped + 1}"
        val found = compose.onAllNodes(hasText(said, substring = true) and hasAnyAncestor(hasTestTag("tuto_chapter_$ch")), useUnmergedTree = true)
            .fetchSemanticsNodes().isNotEmpty()
        assertTrue("chapter ${ch + 1} does not say « $said »", found)
    }
}
