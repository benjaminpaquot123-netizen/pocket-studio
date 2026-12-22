package com.pocketstudio.app.remix

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * CHERCHE-18, zone remix (red tests, nothing repaired): what is asked is what happens: the model asked again after a
 * failure, « Mes bouts » emptied or a song deleted from it, the cut screen's tools while a piece is heard, « Attaques »
 * right after the screen opened.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class Cherche18RemixDemandesTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    // --- The model asked for again ---------------------------------------------------------------

    /** How many times the song's choice opened by itself, the model asked for while the page says [before]. */
    private fun choicesOpened(before: SeparationState): Int {
        var picks = 0
        var downloads = 0
        var installed by mutableStateOf(false)
        var state by mutableStateOf(before)
        compose.setContent {
            PocketStudioTheme { RemixScreen(RemixUi(installed, state, emptyList(), home = true), RemixActions(pickSong = { picks++ }, downloadModel = { downloads++ })) }
        }
        compose.onNodeWithTag("remix_download_thumb").performClick()
        compose.onNodeWithTag("remix_model_ask_ok").performClick()
        compose.waitForIdle()
        assertEquals(1, downloads)
        state = SeparationState.DownloadingModel(0.5f)
        compose.waitForIdle()
        installed = true
        state = SeparationState.Idle
        compose.waitForIdle()
        return picks
    }

    @Test
    fun controlAFirstDownloadOpensTheSongsChoice() = assertEquals(1, choicesOpened(SeparationState.Idle))

    @Test
    fun aDownloadAskedAgainAfterAFailureOpensTheSongsChoice() = assertEquals(1, choicesOpened(SeparationState.Failed("x")))

    @Test
    fun aDownloadAskedAgainAfterACancelOpensTheSongsChoice() = assertEquals(1, choicesOpened(SeparationState.Cancelled(download = true)))

    // --- « Mes bouts » ---------------------------------------------------------------------------

    private fun openMyPieces() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 1)
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A", bytes = 1_000)
        compose.setContent { PocketStudioTheme { MyPiecesHost(board, listOf(set), onGo = {}) { Text("le morceau") } } }
        compose.waitForIdle()
        compose.onNodeWithTag("my_pieces").performClick()
        compose.onNodeWithTag("workshop_song_delete_a").performClick()
        compose.waitForIdle()
    }

    private fun there(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun myPiecesEmptiedNeverOffersADeadButton() {
        openMyPieces()
        compose.onNodeWithTag("workshop_delete_confirm").performClick()
        compose.waitForIdle()
        if (!there("workshop_empty_cut")) return
        compose.onNodeWithTag("workshop_empty_cut").performClick()
        compose.waitForIdle()
        assertTrue("« Découper une chanson » did nothing: the same empty sheet, the same button", !there("workshop_empty_cut"))
    }

    /** Nothing in [MyPiecesHost] can delete the separated tracks: it must not promise it. */
    @Test
    fun myPiecesNeverPromisesToEraseTheTracksItKeeps() {
        openMyPieces()
        val promised = compose.onAllNodes(
            hasText("pistes séparées seront effacés", substring = true) and hasAnyAncestor(hasTestTag("workshop_delete_dialog")), useUnmergedTree = true,
        ).fetchSemanticsNodes().isNotEmpty()
        compose.onNodeWithTag("workshop_delete_confirm").performClick()
        compose.waitForIdle()
        val left = java.io.File(tmp.root, "stems").walkTopDown().count { it.isFile }
        assertTrue("« ses pistes séparées seront effacés », and $left files of them are still there", !promised || left == 0)
    }

    // --- The cut screen --------------------------------------------------------------------------

    /** Four pieces, the orange line in the first one, the third one heard. */
    private fun hearingTheThird(): CutModel {
        val cuts = CutTestKit.cuts(4)
        val board = CutTestKit.Board(cuts)
        val model = CutTestKit.model(cuts)
        compose.setContent { CutTestKit.Screen(board, model, heightDp = 860) }
        compose.waitForIdle()
        compose.runOnIdle {
            model.cursor = 1_000L
            val third = model.pieces[2]
            board.state.value = StemBoardState(playing = StemSelection("song", VOCALS_STEM, 0L, BoardTestKit.FRAMES), playFrame = (third.start + third.end) / 2)
        }
        compose.waitForIdle()
        return model
    }

    @Test
    fun controlCutHereCutsThePieceHeard() {
        val model = hearingTheThird()
        val third = model.pieces[2]
        compose.onNodeWithTag("cut_here").performClick()
        compose.waitForIdle()
        assertEquals(5, model.pieces.size)
        assertEquals(third.start, model.pieces[2].start)
        assertTrue(model.pieces[2].end < third.end)
    }

    @Test
    fun removeTakesThePieceHeard() {
        val model = hearingTheThird()
        val before: List<CutPiece> = model.pieces
        compose.onNodeWithTag("cut_remove").performClick()
        compose.waitForIdle()
        assertEquals("piece 3 is heard, « Enlever » takes it", before - before[2], model.pieces)
    }

    @Test
    fun loopTakesThePieceHeard() {
        val model = hearingTheThird()
        compose.onNodeWithTag("cut_loop").performClick()
        compose.waitForIdle()
        assertEquals("piece 3 is heard, « Boucle » loops it", listOf(2), model.pieces.indices.filter { model.pieces[it].loop })
    }

    /** What « Attaques » looked at, right after the screen opened on « Un bout »; [said]: it spoke of a part. */
    private fun attacksAsked(): Pair<LongRange, Boolean> {
        var asked: LongRange? = null
        val cuts = CutTestKit.cuts(7)
        val board = object : StemBoardActions by CutTestKit.Board(cuts) {
            override suspend fun autoCuts(setId: String, stem: Int, mode: AutoCut, from: Long, to: Long): List<LongRange> {
                asked = from..to
                return listOf(from until (from + to) / 2, (from + to) / 2 until to)
            }
        }
        val model = CutModel("song", BoardTestKit.FRAMES, 120.0, 0.0, cuts).also { it.stem = VOCALS_STEM }
        compose.setContent { PocketStudioTheme { CutScreen(BoardTestKit.ui(), board, onClose = {}, model = model) } }
        compose.waitForIdle()
        assertTrue("the screen opens on « Un bout »", model.single)
        compose.onNodeWithTag("cut_auto").performClick()
        compose.onNodeWithTag("cut_auto_${AutoCut.Attacks.ordinal}").performClick()
        compose.waitForIdle()
        return asked!! to there("cut_message")
    }

    @Test
    fun attacksRightAfterOpeningCutTheWholeSongOrSayWhichPart() {
        val (asked, said) = attacksAsked()
        assertTrue(
            "nothing zoomed by hand, « Attaques » cut ${asked.first / 48_000}..${asked.last / 48_000} s of ${BoardTestKit.FRAMES / 48_000} and said nothing",
            said || asked == 0L..BoardTestKit.FRAMES,
        )
    }
}
