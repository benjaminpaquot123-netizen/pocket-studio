package com.pocketstudio.app.human

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.padlive.PadLiveActions
import com.pocketstudio.app.padlive.PadLiveScreen
import com.pocketstudio.app.padlive.PadLiveUi
import com.pocketstudio.app.padlive.PlayedTakeUi
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadLive
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Guard of the bench (verdict « banc » of T5-Ad-13, [Tour11R2PadLiveVerdictTest]): the bench's screen text reads Pad
 * Live's take sheet, as a person sees it. Tour 11, T5-Ad-13 (tour 5, seat A/d #13, a tablet lying, 1920 x 1200): after « Enregistrer ce que je joue » ended an
 * 11-bar take, the seat's screen text showed Pad Live with no sheet, its finger on « 試聴 » met « シートを閉じる » (the take's
 * sheet's scrim) and the take was thrown away. Settled without the bench first: the app draws the take's sheet, its
 * title and its three choices in sight; then the bench's own reading of that same screen must show them too.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-xhdpi")
class BenchTour11R2TakeSheetTest {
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

    /** The bench reads that same screen: the sheet's title and its choices are in its lines, as a person sees them. */
    @Test
    fun theBenchReadsTheTakesSheet() {
        showTheTakeDone()
        val screen = ApplicationProvider.getApplicationContext<android.app.Application>().resources.displayMetrics
        val lines = ScreenText(compose, screen, reads = true, rtl = false).read().lines
        val all = lines.joinToString("\n")
        assertTrue("the sheet's title in the bench's lines\n$all", lines.any { "Ta prise : 11 mesures" in it })
        assertTrue("its choices in the bench's lines\n$all", lines.any { "Sur le pad vide A13" in it } && lines.any { "Jeter la prise" in it })
    }
}
