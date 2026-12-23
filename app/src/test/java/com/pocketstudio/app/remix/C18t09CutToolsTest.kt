package com.pocketstudio.app.remix

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutMagnet
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.Cuts
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.ui.PocketStudioTheme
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

/**
 * Lot C18T-09, « Découper la chanson »: what the tools do on screen, and what they say when they cannot. The red tests come
 * from the zone remix of CHERCHE-18 (Cherche18RemixOutilsTest, Cherche18RemixPlafondTest).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t09CutToolsTest {
    @get:Rule val compose = createComposeRule()

    private val beat = 24_000L
    private val bar = 4 * beat

    private fun show(board: CutTestKit.Board, model: CutModel) {
        compose.setContent { CutTestKit.Screen(board, model, heightDp = 860) }
        compose.waitForIdle()
    }

    private fun said() = compose.onAllNodesWithTag("cut_message", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun phrase(vararg p: CutPiece) = SongCuts("song", listOf(StemCuts(VOCALS_STEM, p.toList(), auto = "Phrases")))

    /** 100 bars at 120 BPM: three minutes and twenty seconds. */
    private val longFrames = 100 * bar

    private inner class LongBoard(start: SongCuts) : StemBoardActions by NoStemBoardActions {
        var kept = start
        override val state = MutableStateFlow(StemBoardState())
        override fun savedCuts(setId: String, frames: Long) = kept
        override fun saveCuts(cuts: SongCuts) { kept = cuts }
        override suspend fun autoCuts(setId: String, stem: Int, mode: AutoCut, from: Long, to: Long): List<LongRange>? =
            SongCutFinder.find(Song(), WorkshopTestKit.Edits(), stem, mode, from, to)
    }

    private inner class Song : StemSource {
        override val frames = this@C18t09CutToolsTest.longFrames
        override val songBpm = 120.0
        override val firstBeatFrame = 0L
        override val fittedBpm = 120.0
        override fun read(stem: Int, start: Long, count: Long, fitted: Boolean) = FloatArray(count.toInt() * 2) { 0.3f }
    }

    private fun showLong(pieces: List<CutPiece>): CutModel {
        val cuts = SongCuts("song", listOf(StemCuts(VOCALS_STEM, pieces, auto = "Phrases")))
        val model = CutModel("song", longFrames, 120.0, 0.0, cuts, mode = AutoCut.Phrases).also { it.stem = VOCALS_STEM }
        val peaks = StemPeakSource { StemPeaks.of(longFrames, 1) { _, n -> FloatArray(n) { 0.3f } } }
        val ui = StemBoardUi("song", "Ma chanson", longFrames, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        val board = LongBoard(cuts)
        compose.setContent { PocketStudioTheme { CutScreen(ui, board, onClose = {}, model = model) } }
        compose.waitForIdle()
        return model
    }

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
        assertEquals("↶ shows the voice it undoes", VOCALS_STEM, model.stem)
        compose.runOnIdle { model.stem = 0 }
        assertTrue("↶ took the drums' first cuts and « Un bout » away", model.cutYet && model.span != null)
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

    @Test
    fun barsOnALongSongReachItsEndOrSayTheyStop() {
        val model = showLong(listOf(CutPiece(0, 10 * bar)))
        compose.onNodeWithTag("cut_auto").performClick()
        compose.onNodeWithTag("cut_auto_${AutoCut.Bars.ordinal}").performClick()
        compose.waitForIdle()
        assertTrue("« Mesures » cut the first ${model.pieces.last().end / bar} bars out of 100, without a word", model.pieces.last().end == longFrames || said())
    }

    @Test
    fun aCutWithSixtyFourPiecesIsMadeOrRefusedInWords() {
        val model = showLong((0 until 64).map { CutPiece(it * bar, (it + 1) * bar) })
        compose.runOnIdle { model.cursor = 10 * bar + 2 * 24_000L }
        compose.onNodeWithTag("cut_here").performClick()
        compose.waitForIdle()
        assertTrue("« Couper ici » did nothing and said nothing", model.pieces.size == 65 || said())
    }

    @Test
    fun attacksOnTheBeginningKeepTheEndsPieces() {
        // 60 pieces; bars 1 to 8 on screen, cut finer: the last pieces of the song, out of sight, must stay (or be said).
        val model = showLong((0 until 60).map { CutPiece(it * bar, (it + 1) * bar) })
        val fine = (0 until 32).map { (it * 24_000L) until ((it + 1) * 24_000L) }
        compose.runOnIdle { model.applyAuto(AutoCut.Attacks, 0L, 8 * bar, fine) }
        compose.waitForIdle()
        assertTrue("the song's last pieces went: it ends at bar ${model.pieces.last().end / bar}, not 60", model.pieces.last().end == 60 * bar || said())
    }

    private fun says(text: String) = compose.onAllNodesWithText(text, substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** The voice full (64 pieces), the drums already cut in four. */
    private fun fullVoice(): CutModel {
        val cuts = SongCuts("song", listOf(
            StemCuts(VOCALS_STEM, (0 until 64).map { CutPiece(it * beat, (it + 1) * beat) }, auto = "Phrases"),
            StemCuts(0, (0 until 4).map { CutPiece(it * bar, (it + 1) * bar) }, auto = "Attacks"),
        ))
        val model = CutTestKit.model(cuts)
        show(CutTestKit.Board(cuts), model)
        compose.runOnIdle { model.cursor = 2 * bar + beat / 2 }
        compose.onNodeWithTag("cut_here").performClick()
        compose.waitForIdle()
        assertTrue("« Couper ici » on a full track says so", says("a déjà 64 bouts"))
        return model
    }

    @Test
    fun whatAToolSaidOfTheVoiceLeavesWithTheVoice() {
        fullVoice()
        compose.onNodeWithTag("cut_stem_0").performClick()
        compose.waitForIdle()
        assertTrue("« 64 bouts » is still said over the drums, which have four", !says("a déjà 64 bouts"))
    }

    @Test
    fun whatAToolSaidOfThePiecesLeavesWithThem() {
        fullVoice()
        compose.onNodeWithTag("cut_auto").performClick()
        compose.onNodeWithTag("cut_auto_${AutoCut.Selection.ordinal}").performClick()
        compose.waitForIdle()
        assertTrue("« 64 bouts » is still said in « Un bout »", !says("a déjà 64 bouts"))
    }

    @Test
    fun undoThatGoesBackToTheVoiceStopsTheDrumsSound() {
        val cuts = SongCuts("song", listOf(
            StemCuts(VOCALS_STEM, (0 until 4).map { CutPiece(it * bar, (it + 1) * bar) }, auto = "Phrases"),
            StemCuts(0, listOf(CutPiece(0, 4 * bar)), auto = "Attacks"),
        ))
        val board = CutTestKit.Board(cuts)
        val model = CutTestKit.model(cuts)
        show(board, model)
        compose.runOnIdle { model.cursor = 2 * beat }
        compose.onNodeWithTag("cut_here").performClick()
        compose.onNodeWithTag("cut_stem_0").performClick()
        compose.waitForIdle()
        val before = board.stops
        compose.onNodeWithTag("cut_undo").performClick()
        compose.waitForIdle()
        assertEquals(VOCALS_STEM, model.stem)
        assertTrue("the drums go on playing over the voice", board.stops > before)
    }

    @Test
    fun startAndEndTooNearTheOtherEdgeSayWhy() {
        for ((tool, at) in listOf("cut_start" to 4 * beat - 3_000, "cut_end" to 3_000L)) {
            val cuts = phrase(CutPiece(0, 4 * beat))
            val m = CutTestKit.model(cuts).apply { cursor = at }
            if (tool == "cut_start") assertTrue(!m.setStart()) else assertTrue(!m.setEnd())
            assertEquals(CutRefusal.Edge, m.refused)
        }
        val cuts = phrase(CutPiece(0, 4 * beat))
        val model = CutTestKit.model(cuts)
        show(CutTestKit.Board(cuts), model)
        for ((tool, at) in listOf("cut_start" to 4 * beat - 3_000, "cut_end" to 3_000L)) {
            compose.runOnIdle { model.cursor = at }
            compose.onNodeWithTag(tool).performClick()
            compose.waitForIdle()
            assertTrue("$tool changed nothing without a word", says("trop près du bord"))
            assertEquals(CutPiece(0, 4 * beat), model.pieces[0])
        }
    }

    @Test
    fun tooManyPiecesFoundAreRefusedInWords() {
        val cuts = CutTestKit.cuts(4)
        val board = object : StemBoardActions by CutTestKit.Board(cuts) {
            override suspend fun autoCuts(setId: String, stem: Int, mode: AutoCut, from: Long, to: Long) = (0 until 70).map { it * 12_000L until (it + 1) * 12_000L }
        }
        val model = CutTestKit.model(cuts)
        compose.setContent { PocketStudioTheme { CutScreen(BoardTestKit.ui(), board, onClose = {}, model = model) } }
        compose.waitForIdle()
        val before = model.pieces
        compose.onNodeWithTag("cut_auto").performClick()
        compose.onNodeWithTag("cut_auto_${AutoCut.Attacks.ordinal}").performClick()
        compose.waitForIdle()
        assertEquals(before, model.pieces)
        assertTrue("70 pieces were refused without a word", says("Trop de bouts"))
        assertEquals("the menu names a cut that was refused", model.auto, model.mode)
    }
}
