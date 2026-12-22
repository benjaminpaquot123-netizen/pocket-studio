package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutMagnet
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.Cuts
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.coroutines.EmptyCoroutineContext

/** CHERCHE-18, zone remix (red tests, nothing repaired): the cut screen's tools on pieces off the beat, « Boucle », ↶. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class Cherche18RemixOutilsTest {
    @get:Rule val compose = createComposeRule()

    private val beat = 24_000L
    private val bar = 4 * beat

    private fun show(board: CutTestKit.Board, model: CutModel) {
        compose.setContent { CutTestKit.Screen(board, model, heightDp = 860) }
        compose.waitForIdle()
    }

    private fun said() = compose.onAllNodesWithTag("cut_message", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun phrase(vararg p: CutPiece) = SongCuts("song", listOf(StemCuts(VOCALS_STEM, p.toList(), auto = "Phrases")))

    @Test
    fun undoWhileTheDrumsAreShownNeverUndoesTheVoiceUnseen() {
        val cuts = SongCuts("song", listOf(
            StemCuts(VOCALS_STEM, (0 until 4).map { CutPiece(it * 2 * bar, (it + 1) * 2 * bar) }, auto = "Phrases"),
            StemCuts(0, listOf(CutPiece(0, 4 * bar)), auto = "Attacks"),
        ))
        val board = CutTestKit.Board(cuts)
        val model = CutTestKit.model(cuts)
        show(board, model)
        compose.runOnIdle { model.cursor = bar }
        compose.onNodeWithTag("cut_here").performClick()
        val voice = model.pieces
        assertEquals(5, voice.size)
        compose.onNodeWithTag("cut_stem_0").performClick()
        compose.waitForIdle()
        if (model.canUndo) compose.onNodeWithTag("cut_undo").performClick()
        compose.waitForIdle()
        val shown = model.stem
        compose.runOnIdle { model.stem = VOCALS_STEM }
        assertTrue("↶ on the drums took the voice's cut away, out of sight", model.pieces == voice || shown == VOCALS_STEM || said())
    }

    /** The drums opened for the first time after the voice's cut: ↶ also takes away the cuts the app just made there. */
    @Test
    fun undoWhileTheDrumsAreShownKeepsTheirFirstCuts() {
        val cuts = SongCuts("song", listOf(
            StemCuts(VOCALS_STEM, (0 until 4).map { CutPiece(it * 2 * bar, (it + 1) * 2 * bar) }, auto = "Phrases"),
        ))
        val board = object : StemBoardActions by CutTestKit.Board(cuts) {
            override suspend fun autoCuts(setId: String, stem: Int, mode: AutoCut, from: Long, to: Long) = listOf(0L until 2 * bar, 2 * bar until 4 * bar)
        }
        val model = CutTestKit.model(cuts)
        compose.setContent { PocketStudioTheme { CutScreen(BoardTestKit.ui(), board, onClose = {}, model = model) } }
        compose.waitForIdle()
        compose.runOnIdle { model.cursor = bar }
        compose.onNodeWithTag("cut_here").performClick()
        compose.onNodeWithTag("cut_stem_0").performClick()
        compose.waitUntil(5_000) { model.cutYet && model.span != null }
        compose.onNodeWithTag("cut_undo").performClick()
        compose.waitForIdle()
        assertTrue("↶ took the drums' first cuts and « Un bout » away, the drums still shown", model.stem == VOCALS_STEM || model.cutYet && model.span != null)
    }

    @Test
    fun aLoopWhoseEndIsMovedOffTheBeatNoLongerSaysLoop() {
        val cuts = CutTestKit.cuts(4)
        val board = CutTestKit.Board(cuts)
        val model = CutTestKit.model(cuts)
        show(board, model)
        compose.runOnIdle { model.cursor = beat }
        compose.onNodeWithTag("cut_loop").performClick()
        assertTrue(model.pieces[0].loop)
        compose.runOnIdle { model.magnet = CutMagnet.Free; model.cursor = 5 * beat + 7_000 }
        compose.onNodeWithTag("cut_end").performClick()
        compose.waitForIdle()
        val p = model.pieces[0]
        assertEquals(5 * beat + 7_000, p.end)
        assertTrue("5 beats and a bit still say « boucle »", !p.loop)
    }

    @Test
    fun endOnAPhraseOffTheBeatNeverLeavesASliver() {
        // A phrase from 1.2 beats to 6 beats; the head at 1.45 beats, magnet « Au temps »: the nearest beat is before the phrase.
        val start = beat + beat / 5
        val cuts = phrase(CutPiece(start, 6 * beat))
        val board = CutTestKit.Board(cuts)
        val model = CutTestKit.model(cuts)
        show(board, model)
        compose.runOnIdle { model.cursor = beat + beat * 45 / 100 }
        compose.onNodeWithTag("cut_end").performClick()
        compose.waitForIdle()
        val left = model.pieces[0].frames
        assertTrue("« Fin » left a phrase of ${left / 48} ms", left > Cuts.MIN_FRAMES)
    }

    @Test
    fun startNearTheEndOfAPhraseOffTheBeatNeverLeavesASliver() {
        // Ends at 6.4 beats; the head at 5.6: the nearest beat, 6, is inside. At 6.8 of a phrase ending at 6.9: 7, after it.
        val cuts = phrase(CutPiece(2 * beat, 6 * beat + beat * 9 / 10))
        val board = CutTestKit.Board(cuts)
        val model = CutTestKit.model(cuts)
        show(board, model)
        compose.runOnIdle { model.cursor = 6 * beat + beat * 6 / 10 }
        compose.onNodeWithTag("cut_start").performClick()
        compose.waitForIdle()
        val left = model.pieces[0].frames
        assertTrue("« Début » left a phrase of ${left / 48} ms", left > Cuts.MIN_FRAMES)
    }

    @Test
    fun cutHereInsideAPhraseCutsThatPhraseOrSaysWhyNot() {
        // Two phrases, silence between. The head inside the first one, close to its end: the nearest beat is in the silence.
        val cuts = phrase(CutPiece(0, 3 * beat + beat * 7 / 10), CutPiece(6 * beat, 10 * beat))
        val board = CutTestKit.Board(cuts)
        val model = CutTestKit.model(cuts)
        show(board, model)
        compose.runOnIdle { model.cursor = 3 * beat + beat * 6 / 10 }
        compose.onNodeWithTag("cut_here").performClick()
        compose.waitForIdle()
        assertTrue("« Couper ici » inside a phrase did nothing and said nothing", model.pieces.size == 3 || said())
    }

    @Test
    fun aToolInTheSilenceBetweenTwoPhrasesSaysWhyNothingHappens() {
        val cuts = phrase(CutPiece(0, 3 * beat), CutPiece(6 * beat, 10 * beat))
        val board = CutTestKit.Board(cuts)
        val model = CutTestKit.model(cuts)
        show(board, model)
        compose.runOnIdle { model.cursor = 4 * beat }
        compose.onNodeWithTag("cut_here").performClick()
        compose.waitForIdle()
        assertTrue("« Couper ici » between two pieces did nothing and said nothing", model.pieces.size == 3 || said())
    }
}
