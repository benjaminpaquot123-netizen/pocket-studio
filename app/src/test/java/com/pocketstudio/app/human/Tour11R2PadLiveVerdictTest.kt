package com.pocketstudio.app.human

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.pocketstudio.app.padlive.PadLiveActions
import com.pocketstudio.app.padlive.PadLiveScreen
import com.pocketstudio.app.padlive.PadLiveUi
import com.pocketstudio.app.padlive.PlayedTakeUi
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadLive
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, T5-Ad-13 (tour 5, seat A/d #13, a tablet lying, 1920 x 1200): after « Enregistrer ce que je joue » ended an
 * 11-bar take, the seat's screen text showed Pad Live with no sheet, its finger on « 試聴 » met « シートを閉じる » (the take's
 * sheet's scrim) and the take was thrown away. Settled without the bench first: the app draws the take's sheet, its
 * title and its three choices in sight (its bench-side guard: [BenchTour11R2TakeSheetTest]).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-xhdpi")
class Tour11R2PadLiveVerdictTest {
    @get:Rule
    val compose = createComposeRule()

    private val pads: LivePads = PadLive.placed(LivePads(), 0, LiveStarter.PADS.mapIndexed { i, p ->
        LiveClip("s$i.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain)
    })

    private fun showTheTakeDone() {
        compose.setContent {
            PocketStudioTheme {
                PadLiveScreen(
                    PadLiveUi(pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4,
                        played = PlayedTakeUi.Done(11), emptyPad = "A13"),
                    PadLiveActions(), clockOf = { 0 }, still = true,
                )
            }
        }
        compose.waitForIdle()
    }

    /** Without the bench: the app shows the sheet the seat's finger met, its words and its choices in sight. */
    @Test
    fun theAppDrawsTheTakesSheetInSight() {
        showTheTakeDone()
        compose.onNodeWithText("Ta prise : 11 mesures").assertIsDisplayed()
        compose.onNodeWithTag("padlive_take_pad", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithTag("padlive_take_brick", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithTag("padlive_take_drop", useUnmergedTree = true).assertIsDisplayed()
    }
}
