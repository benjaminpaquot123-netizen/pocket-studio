package com.pocketstudio.app.tuto

import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp")
/**
 * L28-TUTO-2, TUTOA-15: on a phone (392x852, French, 100 %), every step of the techno and house courses opens with its
 * instruction on screen and no « Lire la suite » to open first. Pas reproduit on this base: the words scroll is keyed
 * on the step, so a new step never inherits the previous one's scroll.
 */
class L28Tuto2StepWordsTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun everyStepShowsItsWordsWithoutReadMore() {
        val out = StringBuilder()
        var seen = 0
        val all = listOf("techno", "house").flatMap { st -> TutoLevel.entries.flatMap { lv -> val ch = TutoCourse.of(st)!!.chaptersFor(lv); ch.flatMapIndexed { c, x -> x.steps.indices.map { Triple(st, lv, c to it) } } } }
        var at by mutableStateOf(all.first())
        compose.setContent {
            key(at) {
                val (style, level, ci) = at
                val chapters = TutoCourse.of(style)!!.chaptersFor(level)
                val ui = TutoUi(TutoProgress(style, level, current = chapters[ci.first].steps[ci.second].id), chapters, ci.first, ci.second)
                PocketStudioTheme { TutoPanel(ui, canShow = true, actions = TutoActions(), reducedMotion = true, map = tutoMap(style)) }
            }
        }
        for (t in all) {
            val (style, level, p) = t
            val chapters = TutoCourse.of(style)!!.chaptersFor(level)
            run {
                at = t
                compose.waitForIdle()
                val more = compose.onAllNodes(hasTestTag("tuto_text_more"), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()
                val text = compose.onAllNodes(hasTestTag("tuto_text"), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()
                if (text == null || text.boundsInRoot.height <= 0f) out.append("$style/${level.name}/${chapters[p.first].steps[p.second].id}: no instruction\n") else seen++
                if (more != null && more.boundsInRoot.height > 0f) out.append("$style/${level.name}/${chapters[p.first].steps[p.second].id} more=${more.boundsInRoot} text=${text?.boundsInRoot}\n")
            }
        }
        org.junit.Assert.assertTrue("only $seen steps", seen >= 40)
        org.junit.Assert.assertTrue(out.toString(), out.isEmpty())
    }
}
