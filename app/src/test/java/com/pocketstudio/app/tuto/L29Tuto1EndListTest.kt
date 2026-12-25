package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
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
import org.robolectric.annotation.GraphicsMode

/**
 * L29-TUTO-1, TUTOA-37 (tour 9, seats t9-28, t9-12): five steps left, the end listed four and « … et 1 autre (liste ≡) »:
 * one more touch for one row. Acceptance: « Quand je touche la liste des étapes restantes, je les vois toutes et j'y vais. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class L29Tuto1EndListTest {
    @get:Rule
    val compose = createComposeRule()

    private val style = "jump_up"
    private val chapters = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile)
    private val all = chapters.flatMap { it.steps }

    private fun node(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()

    @Test
    @Config(qualifiers = "w360dp-h780dp")
    fun fiveLeftAreAllListed() {
        val leftSteps = all.takeLast(5)
        val left = leftSteps.map { it.id }.toSet()
        val done = all.map { it.id }.filterNot { it in left }.toSet()
        val u = TutoUi(TutoProgress(style, TutoLevel.Facile, current = all.last().id, done = done), chapters, chapters.lastIndex, chapters.last().steps.lastIndex, atEnd = true)
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f).fillMaxWidth())
                    TutoPanel(u, canShow = true, actions = TutoActions(), reducedMotion = true)
                    Box(Modifier.fillMaxWidth().height(56.dp).testTag("bottom_bar"))
                }
            }
        }
        compose.waitForIdle()
        val missing = leftSteps.filter { node("tuto_left_${it.id}") == null }.map { it.id }
        assertTrue("five left, not listed: $missing", missing.isEmpty())
        assertTrue("five left, still « … et 1 autre »", node("tuto_end_more") == null)
    }
}
