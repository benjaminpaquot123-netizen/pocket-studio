package com.pocketstudio.app.tuto

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** REP-TUTO-2, TUTOB-58: « Quand je touche pendant une démo, un message me dit que la démo garde la main. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp")
class RepTuto2DemoTouchTest {
    @get:Rule
    val compose = createComposeRule()

    private val style = "house"
    private val chapters = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro)
    private val ch = chapters.indexOfFirst { c -> c.steps.any { it.spot.isNotEmpty() && !it.manual } }
    private val st = chapters[ch].steps.indexOfFirst { it.spot.isNotEmpty() && !it.manual }

    private fun ui(open: Boolean, phase: TutoDemoPhase?) =
        TutoUi(TutoProgress(style, TutoLevel.Pro, current = chapters[ch].steps[st].id), chapters, ch, st, open = open, demo = phase)

    private fun said(): Boolean = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
        .any { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text.contains("garde la main") } }

    @Test
    fun aTouchDuringTheDemoSaysItKeepsTheHand() {
        val touched = ArrayList<String>()
        var stops = 0
        var shown by mutableStateOf(ui(true, null))
        compose.setContent {
            PocketStudioTheme {
                TutoPanel(
                    shown, canShow = true, reducedMotion = true,
                    actions = TutoActions(next = { touched += "next" }, previous = { touched += "previous" }, doIt = { touched += "doIt" }, stopDemo = { stops++ }, showMe = { stops++ }),
                )
            }
        }
        val wrong = ArrayList<String>()
        for ((open, tag) in listOf(true to "tuto_next", true to "tuto_prev", true to "tuto_do", true to "tuto_demo_caption", false to "tuto_demo_caption")) {
            shown = ui(open, null); compose.waitForIdle()
            shown = ui(open, TutoDemoPhase.SHOWING); compose.waitForIdle()
            if (said()) wrong += "open=$open $tag: said before any touch"
            val node = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true)
            if (node.fetchSemanticsNodes().isEmpty()) { wrong += "open=$open $tag: not there"; continue }
            node[0].performTouchInput { click(androidx.compose.ui.geometry.Offset(width * 0.3f, height / 2f)) }
            compose.waitForIdle()
            if (!said()) wrong += "open=$open $tag: touched, nothing said"
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
        assertEquals("the steps stay inert", emptyList<String>(), touched)
        val stop = compose.onAllNodes(hasTestTag("tuto_show"), useUnmergedTree = true)
        stop[0].performTouchInput { click() }
        compose.waitForIdle()
        assertEquals("« Arrêter » still stops", 1, stops)
        // The next demonstration starts with its own words.
        shown = ui(false, null); compose.waitForIdle()
        shown = ui(false, TutoDemoPhase.SHOWING); compose.waitForIdle()
        assertTrue("said again without a touch", !said())
    }
}
