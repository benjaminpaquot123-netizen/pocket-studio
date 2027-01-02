package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-48, the cut screen: S-39-5, S-39-6, S-39-7, S-46-1, S-t1803-1, S-09-4. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class P48CutScreenTest {
    @get:Rule val compose = createComposeRule()

    private val beat = 24_000L
    private val bar = 4 * beat

    /** A board whose searches end when the test says so. */
    private class Slow(private val start: SongCuts) : StemBoardActions by NoStemBoardActions {
        val asked = LinkedHashMap<Pair<Int, AutoCut>, MutableList<CompletableDeferred<List<LongRange>?>>>()
        var from = 0L
        override val state = MutableStateFlow(StemBoardState())
        override fun savedCuts(setId: String, frames: Long) = start
        override fun saveCuts(cuts: SongCuts) {}
        override fun play(sel: StemSelection) { state.value = state.value.copy(playing = sel) }
        override fun play(sel: StemSelection, loop: Boolean) = play(sel)
        override fun stop() { state.value = state.value.copy(playing = null) }
        override suspend fun autoCuts(setId: String, stem: Int, mode: AutoCut, from: Long, to: Long): List<LongRange>? =
            CompletableDeferred<List<LongRange>?>().also { this.from = from; asked.getOrPut(stem to mode) { mutableListOf() } += it }.await()
    }

    private val phrases = listOf(0L until 8 * beat, 8 * beat until 16 * beat)
    private val attacks = (0L until 6L).map { (it * 2 * beat) until ((it + 1) * 2 * beat) }

    private fun show(board: StemBoardActions, model: CutModel) {
        compose.setContent { PocketStudioTheme { CutScreen(BoardTestKit.ui(), board, onClose = {}, model = model) } }
        compose.waitForIdle()
    }

    private fun pick(mode: AutoCut) {
        compose.onNodeWithTag("cut_auto").performClick()
        compose.onNodeWithTag("cut_auto_${mode.ordinal}").performClick()
        compose.waitForIdle()
    }

    private fun Slow.answer(stem: Int, mode: AutoCut, found: List<LongRange>) {
        compose.runOnIdle { asked[stem to mode]!!.last().complete(found) }
        compose.waitForIdle()
    }

    /** S-39-5: « Je zoome et la coupe s'arrête à la limite : l'appli me dit les deux choses. » */
    @Test
    fun aZoomedCutThatStopsAtTheLimitSaysBoth() {
        // One piece, in the middle: all of it is in the part shown, the 64 bars have the stem to themselves.
        val cuts = SongCuts("song", listOf(StemCuts(VOCALS_STEM, listOf(CutPiece(BoardTestKit.FRAMES / 2 - 24_000L, BoardTestKit.FRAMES / 2 + 24_000L)))))
        val board = Slow(cuts)
        show(board, CutTestKit.model(cuts))
        compose.onNodeWithTag("cut_wave").performTouchInput {
            pinch(center - Offset(40f, 0f), center - Offset(width * 0.4f, 0f), center + Offset(40f, 0f), center + Offset(width * 0.4f, 0f))
        }
        compose.waitForIdle()
        pick(AutoCut.Bars)
        // 64 very short bars: the search stopped before the end of the part shown.
        board.answer(VOCALS_STEM, AutoCut.Bars, (0L until 64L).map { board.from + it * 2_500L until board.from + (it + 1) * 2_500L })
        compose.onNodeWithTag("cut_message").assertTextContains("Coupé jusqu'à", substring = true)
        compose.onNodeWithTag("cut_message").assertTextContains("Seule la partie montrée est coupée", substring = true)
    }

    /** S-39-6: « Je demande « Attaques » puis je change de piste : le résultat m'attend sur la première. » */
    @Test
    fun attacksAskedWaitOnTheirStem() {
        val cuts = CutTestKit.cuts(4)
        val board = Slow(cuts)
        val model = CutTestKit.model(cuts)
        show(board, model)
        pick(AutoCut.Attacks)
        compose.runOnIdle { model.switchStem(DRUMS) }
        compose.waitForIdle()
        board.answer(VOCALS_STEM, AutoCut.Attacks, attacks)
        assertEquals("the other stem is not touched", 1, model.pieces.size)
        compose.runOnIdle { model.switchStem(VOCALS_STEM) }
        compose.waitForIdle()
        assertEquals("the attacks asked for wait on their stem", attacks.map { it.first to it.last + 1 }, model.pieces.take(6).map { it.start to it.end })
        assertTrue("↶ takes them back", model.canUndo)
    }

    /** S-39-6: back before they are found: they come, on a stem never cut too. */
    @Test
    fun attacksAskedGoOnWhileAnotherStemIsShown() {
        val board = Slow(SongCuts("song"))
        val model = CutTestKit.model(SongCuts("song"))
        show(board, model)
        pick(AutoCut.Attacks)
        compose.runOnIdle { model.switchStem(DRUMS) }
        compose.waitForIdle()
        compose.runOnIdle { model.switchStem(VOCALS_STEM) }
        compose.waitForIdle()
        board.answer(VOCALS_STEM, AutoCut.Attacks, attacks)
        assertEquals(attacks.map { it.first to it.last + 1 }, model.pieces.take(6).map { it.start to it.end })
    }

    /** S-39-7: « Je reviens sur une piste jamais touchée : ses premières coupes sont là tout de suite. » */
    @Test
    fun theFirstCutsOfAStemNeverTouchedAreThereOnComingBack() {
        val board = Slow(SongCuts("song"))
        val shown = mutableStateOf<CutModel?>(CutTestKit.model(SongCuts("song")))
        compose.setContent { PocketStudioTheme { shown.value?.let { CutScreen(BoardTestKit.ui(), board, onClose = {}, model = it) } } }
        compose.waitForIdle()
        val mode = board.asked.keys.single().second
        board.answer(VOCALS_STEM, mode, phrases)
        assertEquals(2, shown.value!!.pieces.size)
        compose.runOnIdle { shown.value = null }
        compose.waitForIdle()
        val again = CutTestKit.model(SongCuts("song"))
        compose.runOnIdle { shown.value = again }
        compose.waitForIdle()
        assertEquals("looked for again", 1, board.asked.values.sumOf { it.size })
        assertEquals(phrases.map { it.first to it.last + 1 }, again.pieces.map { it.start to it.end })
        assertTrue("no act of the user's", !again.canUndo)
    }

    /** S-39-6: an answer found while away is read on coming back, a stem never cut looking for its first cuts or not. */
    @Test
    fun attacksNotFoundAreStillSaidOnComingBack() {
        val board = Slow(SongCuts("song"))
        val model = CutTestKit.model(SongCuts("song"))
        show(board, model)
        pick(AutoCut.Attacks)
        compose.runOnIdle { model.switchStem(DRUMS) }
        compose.waitForIdle()
        board.answer(VOCALS_STEM, AutoCut.Attacks, emptyList())
        compose.runOnIdle { model.switchStem(VOCALS_STEM) }
        compose.waitForIdle()
        compose.onNodeWithTag("cut_message").assertTextContains("Aucune coupe trouvée", substring = true)
    }

    /** S-39-6: the same once the first cuts looked for on coming back have come. */
    @Test
    fun attacksNotFoundAreStillSaidOnceTheFirstCutsCame() {
        val board = Slow(SongCuts("song"))
        val model = CutTestKit.model(SongCuts("song"))
        show(board, model)
        val mode = board.asked.keys.single().second
        pick(AutoCut.Attacks)
        compose.runOnIdle { model.switchStem(DRUMS) }
        compose.waitForIdle()
        board.answer(VOCALS_STEM, AutoCut.Attacks, emptyList())
        compose.runOnIdle { model.switchStem(VOCALS_STEM) }
        compose.waitForIdle()
        board.answer(VOCALS_STEM, mode, phrases)
        assertEquals("the first cuts are there", 2, model.pieces.size)
        compose.onNodeWithTag("cut_message").assertTextContains("Aucune coupe trouvée", substring = true)
    }

    /** S-39-7: found after the stem was left for one already cut: kept all the same. */
    @Test
    fun firstCutsFoundOnceTheStemWasLeftAreThereOnComingBack() {
        val cuts = SongCuts("song", listOf(StemCuts(DRUMS, listOf(CutPiece(0L, bar), CutPiece(bar, 2 * bar)))))
        val board = Slow(cuts)
        val model = CutTestKit.model(cuts)
        show(board, model)
        val mode = board.asked.keys.single().second
        compose.runOnIdle { model.switchStem(DRUMS) }
        compose.waitForIdle()
        board.answer(VOCALS_STEM, mode, phrases)
        compose.runOnIdle { model.switchStem(VOCALS_STEM) }
        compose.waitForIdle()
        assertEquals("looked for again", 1, board.asked.values.sumOf { it.size })
        assertEquals(phrases.map { it.first to it.last + 1 }, model.pieces.map { it.start to it.end })
    }

    /** S-46-1: « Je touche « Boucle » puis ↶ : le son s'arrête de tourner aussi. » */
    @Test
    fun theLoopTakenBackGoesRoundNoMore() {
        val cuts = CutTestKit.cuts(3)
        val board = Slow(cuts)
        val model = CutTestKit.model(cuts)
        show(board, model)
        compose.runOnIdle { model.cursor = model.pieces[0].start }
        compose.onNodeWithTag("cut_loop").performClick()
        compose.waitForIdle()
        assertTrue(model.pieces[0].loop)
        assertNotNull("the loop is heard", board.state.value.playing)
        compose.onNodeWithTag("cut_undo").performClick()
        compose.waitForIdle()
        assertTrue(!model.pieces[0].loop)
        assertNull("the piece loops no more, its sound still goes round", board.state.value.playing)
    }

    /** S-46-1, the other way: a piece heard that ↶ does not touch goes on. */
    @Test
    fun anotherPieceHeardGoesOnAfterUndo() {
        val cuts = CutTestKit.cuts(3)
        val board = Slow(cuts)
        val model = CutTestKit.model(cuts)
        show(board, model)
        compose.runOnIdle { model.cursor = model.pieces[0].start; model.loop() }
        compose.runOnIdle { board.play(model.selection(2)!!) }
        compose.waitForIdle()
        compose.onNodeWithTag("cut_undo").performClick()
        compose.waitForIdle()
        assertNotNull(board.state.value.playing)
    }

    /** S-t1803-1: « Découpe, téléphone couché : les boutons d'envoi sont visibles sans défiler. » */
    @Test
    @Config(qualifiers = "w800dp-h360dp-land-xxhdpi")
    fun lyingDownTheSendButtonsAreInSight() {
        val cuts = CutTestKit.cuts(4)
        val board = Slow(cuts)
        val model = CutTestKit.model(cuts)
        compose.setContent { PocketStudioTheme { Box(Modifier.size(800.dp, 336.dp)) { CutScreen(BoardTestKit.ui(), board, onClose = {}, model = model) } } }
        compose.runOnIdle { model.toggleChosen(0) }
        for (mode in listOf(AutoCut.Phrases, AutoCut.Selection)) {
            compose.runOnIdle { model.mode = mode }
            compose.waitForIdle()
            for (tag in listOf("cut_to_pads", "cut_to_track", "cut_to_live")) compose.onNodeWithTag(tag).assertIsDisplayed()
        }
    }

    /** S-09-4: « Je coupe en mesures une chanson de plus de 64 mesures : mes anciens bouts placés après l'arrêt restent, ou l'appli me le dit. » */
    @Test
    fun barsThatStopEarlySayThePiecesAfterAreGone() {
        val cuts = SongCuts("song", listOf(StemCuts(VOCALS_STEM, listOf(CutPiece(0, 2 * bar), CutPiece(10 * bar, 12 * bar), CutPiece(13 * bar, 14 * bar)), auto = "Phrases")))
        val board = Slow(cuts)
        val model = CutTestKit.model(cuts)
        show(board, model)
        pick(AutoCut.Bars)
        board.answer(VOCALS_STEM, AutoCut.Bars, (0L until 64L).map { it * 6_000L until (it + 1) * 6_000L })
        assertEquals(64, model.pieces.size)
        compose.onNodeWithTag("cut_message").assertTextContains("Les bouts placés après sont enlevés", substring = true)
        compose.onNodeWithTag("cut_undo").performClick()
        compose.waitForIdle()
        assertEquals("↶ gives them back", 3, model.pieces.size)
    }

    /** S-09-4: nothing was after the stop: nothing more is said. */
    @Test
    fun barsThatStopEarlyWithNothingAfterSayOnlyTheStop() {
        val cuts = SongCuts("song", listOf(StemCuts(VOCALS_STEM, listOf(CutPiece(0, 2 * bar)), auto = "Phrases")))
        val board = Slow(cuts)
        show(board, CutTestKit.model(cuts))
        pick(AutoCut.Bars)
        board.answer(VOCALS_STEM, AutoCut.Bars, (0L until 64L).map { it * 6_000L until (it + 1) * 6_000L })
        compose.onNodeWithTag("cut_message").assertTextContains("Coupé jusqu'à", substring = true)
        assertEquals(0, compose.onAllNodesWithTag("cut_message").fetchSemanticsNodes().count { n ->
            n.config.toString().contains("Les bouts placés après")
        })
    }

    private companion object {
        const val DRUMS = 0
    }
}
