package com.pocketstudio.app.live

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.StemMix
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F12 (Live lane):
 * - CMA-102: a remix cell launched while Mix cuts the remix gives its sound back (once);
 * - LP-16, replaced by REP-V1-GRAVES (V1-001): a remix brick with no passage keeps the whole song, a touch launches it;
 * - LP-22: « Annuler » on the take asks before wiping the song and its « Pads live » track;
 * - CMA-103: from ● to ■ Fin (armed, recording, a limit said, writing) the grid never moves, upright or lying down.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class F12LiveTest {
    @get:Rule
    val compose = createComposeRule()

    private val drums = DrumPattern().toggle(0, 0).toggle(2, 4)

    private fun song(remix: Remix = Remix()): Project = Project(
        tempoBpm = 113.0, drums = drums,
        scenes = listOf(Scene("A", drums, label = "Intro"), Scene("B", drums, label = "Couplet"), Scene("C", drums, label = "Refrain")),
        song = listOf(SongPart(0), SongPart(1)),
        remix = remix,
    ).sanitized()

    /** A song set to remix: a passage in brick B only (A and C still empty). */
    private fun remixSong(stems: List<StemMix> = List(Remix.STEMS) { StemMix() }) = song(
        Remix("boys", "Boys", songBpm = 113.0, seconds = 180.0, stems = stems, cells = listOf(RemixCell(1, "v.wav", "Voix", 2, 113.0, 3, 42.0))),
    )

    private fun said(tag: String): String =
        compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString().orEmpty()

    private fun remixPad(scene: Int) = "live_pad_${SongPart.REMIX}_$scene"

    @Test
    fun undoingTheTakeAsksFirst() {
        val calls = mutableListOf<String>()
        compose.setContent {
            PocketStudioTheme {
                LiveScreen(LiveScreenUi(song(), take = TakeUi.Done(parts = 2, settings = 1, firstPart = 0)), LiveActions(undoTake = { calls += "undo" }))
            }
        }
        compose.onNodeWithTag("live_take_undo").performClick()
        compose.onNodeWithTag("live_take_undo_dialog").assertIsDisplayed()
        assertEquals("nothing wiped before the answer", emptyList<String>(), calls)
        // « Garder »: the take stays.
        compose.onNodeWithTag("live_take_undo_keep").performClick()
        compose.onNodeWithTag("live_take_undo_dialog").assertDoesNotExist()
        assertEquals(emptyList<String>(), calls)
        // « Effacer »: now it goes.
        compose.onNodeWithTag("live_take_undo").performClick()
        compose.onNodeWithTag("live_take_undo_confirm").performClick()
        assertEquals(listOf("undo"), calls)
        compose.onNodeWithTag("live_take_undo_dialog").assertDoesNotExist()
    }

    private fun gridStaysPut() {
        var take by mutableStateOf<TakeUi>(TakeUi.Ready)
        compose.setContent {
            PocketStudioTheme { LiveScreen(LiveScreenUi(song(), LiveState.on(0), clock = 5, take = take), LiveActions()) }
        }
        val pad = "live_pad_${LiveSlots.key(LiveSlots.DRUMS)}_0"
        fun top(): Float = compose.onNodeWithTag(pad, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.top
        val before = top()
        for (t in listOf(TakeUi.Armed(16, 11), TakeUi.Recording(16, 42, 21), TakeUi.Recording(16, 50, 23, warning = "Plus que 2 mesures avant la fin du morceau : la prise s'arrêtera là."), TakeUi.Writing, TakeUi.Ready)) {
            take = t
            compose.waitForIdle()
            assertEquals("the grid moved at $t", before, top(), 0.5f)
        }
    }

    @Test
    fun recordingNeverMovesTheGridUpright() = gridStaysPut()

    @Test
    @Config(qualifiers = "w890dp-h400dp-xxhdpi")
    fun recordingNeverMovesTheGridLyingDown() = gridStaysPut()

    /**
     * REP-V1-GRAVES (V1-001) replaces `anEmptyRemixBrickSaysEmptyAndPicksAPassage`: a passage put in brick B made the
     * other bricks say « vide » although the engine plays them the whole song. They keep it, and a touch launches it.
     */
    @Test
    fun aRemixBrickWithNoPassageKeepsTheSongAndIsLaunched() {
        val launched = mutableListOf<String>()
        val grid = LiveState.on(0).launched(LiveSlots.REMIX, 1, 16)
        compose.setContent {
            PocketStudioTheme {
                LiveScreen(
                    LiveScreenUi(remixSong(), grid, clock = 22, playing = true),
                    LiveActions(launchPad = { k, s -> launched += "$k $s" }, press = { k, s -> launched += "press $k $s"; false }),
                )
            }
        }
        // Only the brick launched plays; the bricks with no passage hold the whole song, ready.
        assertTrue(said(remixPad(1)), said(remixPad(1)).endsWith("joue"))
        assertTrue(said(remixPad(0)), said(remixPad(0)).endsWith("prêt"))
        assertTrue(said(remixPad(2)), said(remixPad(2)).endsWith("prêt"))
        // A touch launches it, as on any other pad with something in it: no menu.
        compose.onNodeWithTag(remixPad(0)).performClick()
        compose.onNodeWithTag("remix_cell_menu").assertDoesNotExist()
        assertEquals(listOf("press ${SongPart.REMIX} 0", "${SongPart.REMIX} 0"), launched)
    }

    @Test
    fun aRemixCellLaunchedWhileCutInMixIsHeard() {
        val calls = mutableListOf<String>()
        val actions = LiveActions(launchPad = { k, s -> calls += "launch $k $s" }, toggleMute = { calls += "sound $it" })
        // The song imported « muette » (its four parts muted in Mix): the launch gives the sound back, once.
        compose.setContent {
            PocketStudioTheme { LiveScreen(LiveScreenUi(remixSong(List(Remix.STEMS) { StemMix(mute = true) }), LiveState.on(0)), actions) }
        }
        compose.onNodeWithTag(remixPad(1)).performClick()
        compose.onNodeWithTag(remixPad(1)).performClick()
        assertEquals(listOf("sound ${SongPart.REMIX}", "launch ${SongPart.REMIX} 1", "launch ${SongPart.REMIX} 1"), calls)
    }

    @Test
    fun aRemixCellHeardAlreadyLeavesTheMutesAlone() {
        val calls = mutableListOf<String>()
        compose.setContent {
            PocketStudioTheme {
                LiveScreen(
                    LiveScreenUi(remixSong(), LiveState.on(0)),
                    LiveActions(launchPad = { k, s -> calls += "launch $k $s" }, toggleMute = { calls += "sound $it" }),
                )
            }
        }
        compose.onNodeWithTag(remixPad(1)).performClick()
        assertEquals(listOf("launch ${SongPart.REMIX} 1"), calls)
    }
}
