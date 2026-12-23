package com.pocketstudio.app.acid

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** Lot REP-SYNTHE, the 303: T17-04 (a step touched shows its accent, slide and rest) and T10-Acid (a tablet lying down). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-xhdpi")
class RepSyntheAcidTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var selected by mutableIntStateOf(0)

    @After fun reset() = TutoHints.reset()

    /** The whole screen, kept only when REP_SYNTHE_SHOTS names a folder (to look at, never a reference). */
    private fun shot(name: String) {
        val dir = System.getenv("REP_SYNTHE_SHOTS") ?: return
        java.io.File(dir, name).outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun idle() = repeat(10) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(80)); compose.mainClock.advanceTimeBy(80); compose.waitForIdle() }

    private fun show(simple: Boolean = false) {
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.fillMaxSize().padding(top = 56.dp, bottom = 120.dp)) {
                    AcidScreen(AcidPattern(length = 32), playing = false, currentStep = -1, selected = selected, actions = AcidActions(selectStep = { selected = it }), simple = simple)
                }
            }
        }
        idle()
    }

    private fun bounds(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun theMarksShow(simple: Boolean, words: List<String>) {
        show(simple)
        compose.onNodeWithTag("acid_step_9").performScrollTo()
        idle()
        compose.onNodeWithTag("acid_step_9").performClick()
        idle()
        assertEquals(9, selected)
        shot("rep_synthe_303_${if (simple) "simple" else "pro"}.png")
        val page = bounds("acid")
        words.forEach { w ->
            val whole = compose.onAllNodes(hasText(w), useUnmergedTree = true).fetchSemanticsNodes().any { n ->
                n.boundsInRoot.height >= n.size.height - 1f && n.boundsInRoot.height > 0f && n.boundsInRoot.bottom <= page.bottom
            }
            assertTrue("« $w » is not whole on the screen", whole)
        }
        val cell = compose.onNodeWithTag("acid_step_9", useUnmergedTree = true).fetchSemanticsNode()
        assertTrue("the step touched left the screen: ${cell.boundsInRoot}", cell.boundsInRoot.height >= cell.size.height - 1f)
    }

    @Test fun aStepTouchedShowsItsMarks() = theMarksShow(false, listOf("Accent", "Slide", "Note"))

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-xhdpi")
    fun aStepTouchedShowsItsMarksInTheModeSimple() = theMarksShow(true, listOf("Plus fort", "Glisse", "Note"))

    // The tutorial's own steps wait on the grid: it does not move under the finger.
    @Test
    fun theTutorialsGridDoesNotMove() {
        TutoHints.active = true
        TutoHints.acid = mapOf(9 to AcidStep(note = 3, gate = true), 12 to AcidStep(note = 3, gate = true))
        show()
        compose.onNodeWithTag("acid_step_9").performScrollTo()
        idle()
        val before = bounds("acid_step_9")
        compose.onNodeWithTag("acid_step_9").performClick()
        idle()
        assertEquals(before, bounds("acid_step_9"))
    }

    // T10-Acid: a tablet lying down: the page's whole width, no giant step, no word cut.
    @Test
    @Config(qualifiers = "w1340dp-h800dp-land-hdpi")
    fun theTabletLyingDownIsFilled() {
        show()
        shot("rep_synthe_303_tablette.png")
        val d = compose.density.density
        val page = bounds("acid")
        val cells = (0..15).map { bounds("acid_step_$it") }
        val cell = cells.first()
        assertTrue("a giant step: ${cell.width / d} x ${cell.height / d} dp", cell.height / d <= 90f && cell.width / d <= 100f)
        assertTrue("the steps stop at ${cells.maxOf { it.right }} of a half page ${page.width / 2}", cells.maxOf { it.right } >= page.left + page.width / 2 - 40 * d && cells.minOf { it.left } <= page.left + 40 * d)
        val note = compose.onAllNodes(hasText("Accent"), useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("nothing on the right", note.any { it.boundsInRoot.left > page.width / 2 })
        val cut = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes().mapNotNull { n ->
            val out = ArrayList<TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(out)
            out.firstOrNull()?.takeIf { l ->
                val text = l.layoutInput.text.text
                (0 until l.lineCount).any { i ->
                    val end = l.getLineEnd(i)
                    l.isLineEllipsized(i) || l.getLineRight(i) - l.getLineLeft(i) > n.size.width + 1f || end < text.length && end > 0 && text[end - 1].isLetter() && text[end].isLetter()
                }
            }?.layoutInput?.text?.text
        }
        assertTrue("words cut: $cut", cut.isEmpty())
    }
}
