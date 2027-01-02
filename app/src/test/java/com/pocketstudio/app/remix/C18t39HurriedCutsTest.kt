package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.SongCuts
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

/**
 * C18-remix-09: « La dernière découpe demandée est celle que je garde. »
 * C18-remix-10: « Ce que je coupe pendant que l'appli cherche reste. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t39HurriedCutsTest {
    @get:Rule val compose = createComposeRule()

    private val beat = 24_000L

    private class Slow(start: SongCuts) : StemBoardActions by NoStemBoardActions {
        val asked = LinkedHashMap<Pair<Int, AutoCut>, MutableList<CompletableDeferred<List<LongRange>?>>>()
        var kept = start
        override val state = MutableStateFlow(StemBoardState())
        override fun savedCuts(setId: String, frames: Long) = kept
        override fun saveCuts(cuts: SongCuts) { kept = cuts }
        override suspend fun autoCuts(setId: String, stem: Int, mode: AutoCut, from: Long, to: Long): List<LongRange>? =
            CompletableDeferred<List<LongRange>?>().also { asked.getOrPut(stem to mode) { mutableListOf() } += it }.await()
    }

    private val phrases = listOf(0L until 8 * beat, 8 * beat until 16 * beat)
    private val bars = (0L until 15L).map { (it * 4 * beat) until ((it + 1) * 4 * beat) }

    private fun pick(mode: AutoCut) {
        compose.onNodeWithTag("cut_auto").performClick()
        compose.onNodeWithTag("cut_auto_${mode.ordinal}").performClick()
        compose.waitForIdle()
    }

    @Test
    fun theLastAutoCutAskedIsTheOneKept() {
        val cuts = CutTestKit.cuts(4)
        val board = Slow(cuts)
        val model = CutTestKit.model(cuts)
        compose.setContent { PocketStudioTheme { CutScreen(BoardTestKit.ui(), board, onClose = {}, model = model) } }
        compose.waitForIdle()
        pick(AutoCut.Phrases)
        pick(AutoCut.Bars)
        assertEquals(setOf(AutoCut.Phrases, AutoCut.Bars), board.asked.keys.map { it.second }.toSet())
        compose.runOnIdle { board.asked[VOCALS_STEM to AutoCut.Bars]!!.single().complete(bars) }
        compose.waitForIdle()
        assertEquals(15, model.pieces.size)
        compose.runOnIdle { board.asked[VOCALS_STEM to AutoCut.Phrases]!!.single().complete(phrases) }
        compose.waitForIdle()
        assertEquals("the menu says « Mesures » (${model.mode}), the pieces are the phrases'", 15, model.pieces.size)
    }

    @Test
    fun aCutMadeByHandWhileTheFirstCutsAreSoughtStays() {
        // A stem never cut: its first cuts are sought (seconds on a real song); « Couper ici » meanwhile.
        val cuts = SongCuts("song")
        val board = Slow(cuts)
        val model = CutTestKit.model(cuts)
        compose.setContent { PocketStudioTheme { CutScreen(BoardTestKit.ui(), board, onClose = {}, model = model) } }
        compose.waitForIdle()
        compose.runOnIdle { model.cursor = 5 * beat }
        compose.onNodeWithTag("cut_here").performClick()
        compose.waitForIdle()
        assertEquals(2, model.pieces.size)
        compose.runOnIdle { board.asked.values.first().first().complete(phrases) }
        compose.waitForIdle()
        assertTrue("the cut made by hand went, replaced by the first auto cuts", model.pieces.any { it.end == 5 * beat || it.start == 5 * beat })
    }

    /** « Attaques » on a part never cut, then « Un bout » before they are found: the attacks are no longer wanted. */
    @Test
    fun onePieceAskedLastDropsTheAttacksStillSought() {
        val cuts = SongCuts("song")
        val board = Slow(cuts)
        val model = CutTestKit.model(cuts)
        compose.setContent { PocketStudioTheme { CutScreen(BoardTestKit.ui(), board, onClose = {}, model = model) } }
        compose.waitForIdle()
        pick(AutoCut.Attacks)
        pick(AutoCut.Selection)
        compose.runOnIdle { board.asked[VOCALS_STEM to AutoCut.Attacks]!!.single().complete(bars) }
        compose.waitForIdle()
        assertTrue("the attacks came in with a step of ↶", !model.canUndo && model.pieces.size != bars.size)
        // The part gets its own first cuts, as if « Attaques » had never been asked for.
        compose.runOnIdle { board.asked.filterKeys { it.second != AutoCut.Attacks }.values.flatten().forEach { it.complete(phrases) } }
        compose.waitForIdle()
        assertEquals(phrases.map { it.first to it.last + 1 }, model.pieces.map { it.start to it.end })
        assertTrue(!model.canUndo)
        assertTrue(model.span != null)
    }

    @Test
    fun aLoopMadeWhileThePiecesAreSoughtStays() {
        val cuts = CutTestKit.cuts(4)
        val board = Slow(cuts)
        val model = CutTestKit.model(cuts)
        compose.setContent { PocketStudioTheme { CutScreen(BoardTestKit.ui(), board, onClose = {}, model = model) } }
        compose.waitForIdle()
        pick(AutoCut.Phrases)
        val before = model.pieces.map { it.start to it.end }
        compose.runOnIdle { model.cursor = model.pieces.first().start; model.loop() }
        assertEquals("the loop alone changed", before, model.pieces.map { it.start to it.end })
        assertTrue(model.pieces.any { it.loop })
        compose.runOnIdle { board.asked[VOCALS_STEM to AutoCut.Phrases]!!.single().complete(phrases) }
        compose.waitForIdle()
        assertTrue("« Boucle » went, replaced by the phrases", model.pieces.any { it.loop })
    }
}
