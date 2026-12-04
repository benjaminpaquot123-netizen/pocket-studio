package com.pocketstudio.app.padlive

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.LivePads
import com.pocketstudio.ui.HelpAbout
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot L22, LOT-AIDE-2 (docs/lots/AIDE.md: « La barre de Pad Live (titre, tempo, REC) n'a pas de « ? » (pas la place à
 * 360 dp) »): on a 360 dp phone, the bar has its « ? », on the bar's line, saying what the tempo and REC do, and the
 * title « Pad Live » keeps its two words whole.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h740dp-xxhdpi")
class L22PadLiveBarHelpTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theBarHasItsHelpDotOnASmallPhone() {
        compose.setContent {
            PocketStudioTheme {
                PadLiveScreen(
                    PadLiveUi(LivePads(), List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4),
                    PadLiveActions(), clockOf = { -1 }, record = { com.pocketstudio.app.live.RecordButton(com.pocketstudio.app.live.TakeUi.Ready) {} }, still = true,
                )
            }
        }
        val dot = compose.onNodeWithTag("help_Pad Live").assertIsDisplayed()
        val about = dot.fetchSemanticsNode().config[HelpAbout]
        assertTrue("the « ? » names the tempo and REC: $about", about.containsAll(listOf("padlive_tempo", "padlive_rec")))
        // On the bar's line: between the title and ▶, above the pages.
        val d = dot.getBoundsInRoot()
        val title = compose.onNodeWithTag("padlive_title").getBoundsInRoot()
        val play = compose.onNodeWithTag("padlive_play").getBoundsInRoot()
        assertTrue("the « ? » is on the bar ($d, ▶ $play)", d.top < play.bottom && d.bottom > play.top)
        assertTrue("the « ? » after the title ($d, title $title)", d.left >= title.right)
        // Review: the « ? » costs neither the title nor REC their room at 360 dp.
        assertTrue("the title kept its room ($title)", (title.right - title.left) > androidx.compose.ui.unit.Dp(30f))
        val rec = compose.onNodeWithTag("padlive_rec").getBoundsInRoot()
        val root = compose.onNodeWithTag("padlive").getBoundsInRoot()
        assertTrue("REC stays whole on the screen ($rec, screen $root)", rec.right <= root.right && (rec.right - rec.left) > androidx.compose.ui.unit.Dp(0f))
        dot.performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Enregistrer ma performance", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Régler le tempo", substring = true).assertIsDisplayed()
    }
}
