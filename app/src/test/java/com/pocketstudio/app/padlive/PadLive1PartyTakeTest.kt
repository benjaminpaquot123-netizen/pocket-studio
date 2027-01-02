package com.pocketstudio.app.padlive

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot F45-B (Pad Live 5): LP-51 (the top of a pad plays it), LP-42 (« Tout couper » and held effects on the big pads),
 * LP-43 (« Fête »'s button says Stop while loops play, and adds no project music), LP-54 (the kept take's band stays
 * while I listen to it).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class PadLive1PartyTakeTest {
    @get:Rule
    val compose = createComposeRule()

    private val pads: LivePads = PadLive.placed(
        LivePads(), 0,
        listOf(
            LiveClip("k.wav", "Loop kick", 4, oneShot = false),
            LiveClip("c.wav", "Clap", 1, oneShot = true),
            LiveClip("a.wav", "Loop Acid", 4, oneShot = false),
            LiveClip("l.wav", "Laser", 1, oneShot = true),
        ),
    )

    private fun ui(states: List<Int> = List(LivePads.ALL) { 0 }, playing: Boolean = false, takeDone: Boolean = false, message: String? = null) =
        PadLiveUi(pads, states, page = 0, pack = "fete", playing = playing, tempoBpm = 124.0, beatsPerBar = 4, takeDone = takeDone, perfSeconds = 7, message = message)

    /** LP-51: a touch on the top of a pad (its middle's top, its mode's word) plays it; the settings do not open. */
    @Test
    fun theTopOfAPadPlaysIt() {
        val done = ArrayList<String>()
        compose.setContent {
            PocketStudioTheme {
                PadLiveScreen(ui(), PadLiveActions(touch = { pad, down -> done += "touch $pad ${if (down) "down" else "up"}" }), clockOf = { -1 }, still = true)
            }
        }
        for (pad in listOf(1, 3)) {
            for (where in listOf("top middle", "mode word")) {
                done.clear()
                compose.onNodeWithTag("padlive_pad_$pad").performTouchInput {
                    val at = if (where == "top middle") Offset(width / 2f, 6.dp.toPx()) else Offset(width - 14.dp.toPx(), 8.dp.toPx())
                    down(at)
                    up()
                }
                compose.waitForIdle()
                assertEquals("pad $pad, $where", listOf("touch $pad down", "touch $pad up"), done)
                compose.onNodeWithTag("padlive_settings").assertDoesNotExist()
            }
        }
        // The settings keep their own small button on the pad (it replaces the corner's word of PadLiveLyingTapTest).
        done.clear()
        compose.onNodeWithTag("padlive_mode_1").performTouchInput { down(center); up() }
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_settings").assertExists()
        assertTrue("the settings' button plays nothing", done.isEmpty())
    }

    /** Fresh review: right to left (Arabic), the settings' button seen top right opens them; the mode's word, top left, plays. */
    @Test
    fun theSettingsButtonFollowsRightToLeft() {
        val done = ArrayList<String>()
        compose.setContent {
            PocketStudioTheme {
                androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
                    PadLiveScreen(ui(), PadLiveActions(touch = { pad, down -> done += "touch $pad ${if (down) "down" else "up"}" }), clockOf = { -1 }, still = true)
                }
            }
        }
        compose.onNodeWithTag("padlive_pad_1").performTouchInput { down(Offset(14.dp.toPx(), 8.dp.toPx())); up() }
        compose.waitForIdle()
        assertEquals("the mode's word (top left in RTL) plays", listOf("touch 1 down", "touch 1 up"), done)
        compose.onNodeWithTag("padlive_settings").assertDoesNotExist()
        done.clear()
        compose.onNodeWithTag("padlive_pad_1").performTouchInput { down(Offset(width - 12.dp.toPx(), 12.dp.toPx())); up() }
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_settings").assertExists()
        assertTrue("the settings' button plays nothing", done.isEmpty())
    }

    /** LP-42: on the big pads, « Tout couper » and held effects (Écho, Chute, Bégaie). */
    @Test
    fun theBigPadsCutEverythingAndHoldEffects() {
        val done = ArrayList<String>()
        compose.setContent {
            PocketStudioTheme {
                PartyScreen(
                    ui(states = List(LivePads.ALL) { if (it == 0) 2 else 0 }),
                    PadLiveActions(
                        stopAll = { done += "stopAll" },
                        echo = { done += "echo $it" },
                        brake = { done += "brake $it" },
                        stutter = { done += "stutter $it" },
                    ),
                    clockOf = { -1 }, levels = PadLevels(), readLevels = null, leave = {}, still = true,
                )
            }
        }
        compose.onNodeWithTag("padlive_party_stop_all").performClick()
        compose.waitForIdle()
        assertEquals(listOf("stopAll"), done)
        for (fx in listOf("echo", "brake", "stutter")) {
            done.clear()
            compose.onNodeWithTag("padlive_fx_party_$fx").performTouchInput { down(center) }
            compose.waitForIdle()
            assertEquals("$fx held", listOf("$fx true"), done)
            compose.onNodeWithTag("padlive_fx_party_$fx").performTouchInput { up() }
            compose.waitForIdle()
            assertEquals("$fx let go", listOf("$fx true", "$fx false"), done)
        }
    }

    /** LP-43: loops playing without the project's music, « Fête »'s button says Stop and stops them (never ▶). */
    @Test
    fun theBigPadsButtonStopsLoopsWithoutAddingTheMusic() {
        val done = ArrayList<String>()
        compose.setContent {
            PocketStudioTheme {
                PartyScreen(
                    ui(states = List(LivePads.ALL) { if (it == 0 || it == 2) 2 else 0 }),
                    PadLiveActions(togglePlay = { done += "play" }, stopAll = { done += "stopAll" }),
                    clockOf = { -1 }, levels = PadLevels(), readLevels = null, leave = {}, still = true,
                )
            }
        }
        compose.onNodeWithTag("padlive_party_play").assertContentDescriptionContains("Arrêter")
        compose.onNodeWithTag("padlive_party_play").performClick()
        compose.waitForIdle()
        assertEquals(listOf("stopAll"), done)
    }

    /** LP-54: « Écouter » on the kept take: its band stays while it plays (and after a note shows). */
    @Test
    fun theKeptTakesBandStaysWhileListening() {
        var playing by mutableStateOf(false)
        var message by mutableStateOf<String?>(null)
        compose.setContent {
            PocketStudioTheme {
                PadLiveScreen(
                    ui(playing = playing, takeDone = true, message = message),
                    PadLiveActions(listenTake = { playing = true }),
                    clockOf = { -1 }, still = true,
                )
            }
        }
        compose.onNodeWithTag("padlive_perf").assertExists()
        compose.onNodeWithTag("padlive_perf_listen").performClick()
        compose.waitForIdle()
        assertTrue(playing)
        compose.onNodeWithTag("padlive_perf").assertExists()
        message = "Prise posée sur le pad A5"
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_perf").assertExists()
    }
}
