package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * RESTES-1, CMA-97: « L'aide sur les pads décrit le bouton tel qu'il est à l'écran. » The « ? » of the
 * song's pads card used to show the Pad Live screen's words (4 pages of 16 pads); it now tells what the card does.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Restes1Cma97PadsHelpTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun thePadsCardHelpTellsWhatTheCardDoes() {
        val pads = LivePads(8).with(0, LiveClip("a.wav", "Batterie", 8))
        compose.setContent { PocketStudioTheme { LivePadsCard(LivePadsUi(pads, List(8) { 0 }, editing = null), LivePadsActions()) } }
        val dot = SemanticsMatcher("a help dot") { n ->
            SemanticsProperties.TestTag in n.config && n.config[SemanticsProperties.TestTag].startsWith("help_")
        }
        val dots = compose.onAllNodes(dot).fetchSemanticsNodes()
        assertEquals("one « ? » on the card", 1, dots.size)
        compose.onAllNodes(dot)[0].performClick()
        compose.waitForIdle()
        assertEquals("the help does not talk about Pad Live's pages", 0,
            compose.onAllNodesWithText("4 pages", substring = true).fetchSemanticsNodes().size)
        val cardWords = "Touche un pad pour lancer son son, retouche-le pour l'arrêter."
        assertTrue("the help says what a touch on the card's pads does",
            compose.onAllNodesWithText(cardWords, substring = true).fetchSemanticsNodes().size >= 2)
    }
}
