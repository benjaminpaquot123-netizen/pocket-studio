package com.pocketstudio.app.padlive

import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadLive
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, lot R, T5-Ad-43 (« En ouvrant Pad Live, aucun pad ne joue tout seul », recette tel-05 of 2026-11-08):
 * replayed on the screen itself, its clock running as on the phone. Opened and left alone for three seconds, Pad Live
 * asks nothing of the engine: no pad touched, no play, no tempo, no page. (The route's side, no welcome hit, is held by
 * [PadLiveSilentOpenTest] since tour 6, P2, which came after that phone test.)
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class T11RPadLiveOpensSilentTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun openedAndLeftAloneNothingPlays() {
        val asked = mutableListOf<String>()
        val actions = PadLiveActions(
            touch = { pad, down -> asked += "touch $pad $down" },
            togglePlay = { asked += "play" },
            nudgeTempo = { asked += "tempo $it" },
            setPage = { asked += "page $it" },
            played = { asked += "played" },
            stopAll = { asked += "stopAll" },
        )
        val pads = PadLive.placed(LivePads(), 0, LiveStarter.PADS.map { p -> LiveClip("x.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain) })
        val ui = PadLiveUi(pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4)
        compose.mainClock.autoAdvance = false
        compose.setContent { PocketStudioTheme { PadLiveScreen(ui, actions, clockOf = { -1 }) } }
        compose.mainClock.advanceTimeBy(3_000)
        compose.waitForIdle()
        assertEquals("Pad Live opened, untouched: nothing asked of the engine", emptyList<String>(), asked)
    }
}
