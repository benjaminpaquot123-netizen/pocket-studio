package com.pocketstudio.app.remix

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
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
 * C18-remix-81: « Pendant que j'écoute, « Enlever » et « Boucle » prennent le bout que j'entends, comme « Couper ici ». »
 * C18-remix-82: « Si je n'ai pas zoomé moi-même, « Attaques » coupe toute la chanson ; sinon l'écran dit que seule la
 * partie montrée est coupée. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t39PieceHeardTest {
    @get:Rule val compose = createComposeRule()

    private fun there(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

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
    private fun attacksAsked(zoom: Boolean = false): Pair<LongRange, Boolean> {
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
        if (zoom) {
            compose.onNodeWithTag("cut_wave").performTouchInput {
                pinch(center - Offset(40f, 0f), center - Offset(width * 0.4f, 0f), center + Offset(40f, 0f), center + Offset(width * 0.4f, 0f))
            }
            compose.waitForIdle()
        }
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

    @Test
    fun attacksAfterMyOwnZoomCutThePartShownAndSaySo() {
        val (asked, _) = attacksAsked(zoom = true)
        assertTrue("zoomed by hand, « Attaques » cut the whole song", asked.last - asked.first < BoardTestKit.FRAMES)
        compose.onNodeWithTag("cut_message").assertTextEquals("Seule la partie montrée est coupée : dézoome pour couper toute la chanson.")
    }
}
