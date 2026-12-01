package com.pocketstudio.app.export

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 11, MISC-04 (screens review, tour 10): on « Partager », the lines under the edge (« Autres fichiers », the
 * project's .zip) only faded out: nothing said a button waited below. While more waits below, a hint says so in words
 * (« ↓ La suite »), and a touch on it brings the rest up; at the end, it goes.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
class Tour11ShareMoreBelowTest {
    @get:Rule
    val compose = createComposeRule()

    private val ui = ShareSheetUi(
        name = "Mon morceau", seconds = 158, parts = 4, checks = listOf(ShareCheck.Short(25)), projectName = "Mon morceau", lufs = -12.0,
    )

    @Test
    fun aHintSaysMoreWaitsBelow() {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxWidth().height(430.dp)) { ShareSheetContent(ui, ShareSheetActions(sendProject = {}), page = true, simple = true) }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("share_more_below", useUnmergedTree = true).assertIsDisplayed()
        assertTrue(compose.onAllNodesWithTag("share_more_below", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        compose.onNodeWithTag("share_more_below", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        assertEquals("the hint is gone once the end is in sight", 0,
            compose.onAllNodesWithTag("share_more_below", useUnmergedTree = true).fetchSemanticsNodes().size)
        assertTrue(tr("La suite").isNotBlank())
    }

    /**
     * Correctif RER (CI 46745692943, ScreenScanTest census ShareScreenshotTest.loopPro, HELP 13 > 10 + 2): the hint is a
     * control of its own, so its words must say what it does (the census reads [com.pocketstudio.ui.HelpAbout]), and it
     * must not lie over another button wholly in sight (it would take its touches).
     */
    @Test
    fun theHintExplainsItselfAndCoversNoButton() {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxWidth().height(430.dp)) { ShareSheetContent(ui, ShareSheetActions(sendProject = {}), page = true, simple = true) }
            }
        }
        compose.waitForIdle()
        assertHintAlone()
    }

    /** The Pro's sheet as ShareScreenshotTest.loopPro draws it: « Autres fichiers » wholly in sight just above the fade. */
    @Test
    @Config(qualifiers = "w400dp-h890dp-xxhdpi", fontScale = 1f)
    fun theHintCoversNoButtonOnTheProSheet() {
        val loop = ShareSheetUi(
            "Mon morceau", seconds = 32, parts = 0, checks = listOf(ShareCheck.NoSong(16)), projectName = "Mon projet 1",
            loop = LoopPick(16, LoopPick.BARS), format = com.pocketstudio.app.rhythm.ExportFormat.Wav,
            target = com.pocketstudio.app.mixer.TargetPick(com.pocketstudio.model.TargetChoice.OFF),
        )
        compose.setContent { PocketStudioTheme { Box(Modifier.fillMaxSize()) { ShareSheetContent(loop, ShareSheetActions(sendProject = {})) } } }
        compose.waitForIdle()
        assertHintAlone()
    }

    /**
     * Correctif RER-2 (CI 46761876775, BenchSelfTest#chipsTogglesAndDrawnMarksAreWrittenAsDrawn): on a line of its own
     * under what scrolls, the hint took a line from it, and the warning « Rien à entendre » fell below the edge with its
     * icon. The hint costs no line: it sits on the title's line (« Prêt à partager ? »), at the top of what scrolls.
     */
    @Test
    fun theHintTakesNoLineFromWhatScrolls() {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxWidth().height(430.dp)) { ShareSheetContent(ui, ShareSheetActions(sendProject = {}), page = true, simple = true) }
            }
        }
        compose.waitForIdle()
        val hint = compose.onNodeWithTag("share_more_below", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val title = compose.onNode(androidx.compose.ui.test.hasText(tr("Prêt à partager ?")), useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue("« ↓ La suite » ($hint) sits on the title's line ($title)", hint.center.y in title.top..title.bottom)
    }

    private fun assertHintAlone() {
        val hint = compose.onNodeWithTag("share_more_below", useUnmergedTree = true).fetchSemanticsNode()
        val all = compose.onAllNodes(SemanticsMatcher("any") { true }, useUnmergedTree = true).fetchSemanticsNodes()
        val explained = all.flatMap { it.config.getOrNull(com.pocketstudio.ui.HelpAbout).orEmpty() }
        assertTrue("« ↓ La suite » says itself what it does (HelpAbout): $explained", "share_more_below" in explained)
        val covered = all.filter { n ->
            n.id != hint.id && n.config.contains(SemanticsActions.OnClick) &&
                n.boundsInRoot.width >= n.size.width - 1f && n.boundsInRoot.height >= n.size.height - 1f &&
                !n.boundsInRoot.intersect(hint.boundsInRoot).let { it.width <= 0f || it.height <= 0f }
        }.map { it.config.getOrNull(SemanticsProperties.TestTag) ?: it.id.toString() }
        assertTrue("« ↓ La suite » lies over $covered", covered.isEmpty())
    }
}
