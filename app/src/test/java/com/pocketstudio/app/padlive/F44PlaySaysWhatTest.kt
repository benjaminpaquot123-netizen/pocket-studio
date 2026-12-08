package com.pocketstudio.app.padlive

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.LivePads
import com.pocketstudio.ui.HelpAbout
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F44, LP-48: « Quand je touche Jouer en haut de Pad Live, je comprends ce qui va jouer (pads seuls ou musique du
 * projet). » ▶ started the project's music without a word: a touch says what plays, and the bar's « ? » explains ▶.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h740dp-xxhdpi")
class F44PlaySaysWhatTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(played: () -> Unit = {}) = compose.setContent {
        PocketStudioTheme {
            PadLiveScreen(
                PadLiveUi(LivePads(), List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4),
                PadLiveActions(togglePlay = played), clockOf = { -1 }, record = { com.pocketstudio.app.live.RecordButton(com.pocketstudio.app.live.TakeUi.Ready) {} }, still = true,
            )
        }
    }

    @Test
    fun playSaysWhatPlays() {
        var plays = 0
        show { plays++ }
        compose.onNodeWithTag("padlive_play").performClick()
        compose.waitForIdle()
        assertEquals("▶ still starts the music", 1, plays)
        compose.onNodeWithTag("padlive_message").assertIsDisplayed()
        compose.onNodeWithText("musique du projet", substring = true).assertIsDisplayed()
    }

    @Test
    fun theBarHelpExplainsPlay() {
        show()
        val dot = compose.onNodeWithTag("help_Pad Live")
        val about = dot.fetchSemanticsNode().config[HelpAbout]
        assertTrue("the « ? » names ▶: $about", "padlive_play" in about)
        dot.performClick()
        compose.waitForIdle()
        compose.onNodeWithText("pads allumés", substring = true).assertIsDisplayed()
    }
}
