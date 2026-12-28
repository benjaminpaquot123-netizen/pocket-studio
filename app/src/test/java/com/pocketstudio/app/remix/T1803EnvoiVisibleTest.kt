package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.remix.WorkshopTestKit.BAR
import com.pocketstudio.app.remix.WorkshopTestKit.FRAMES
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.PieceUse
import com.pocketstudio.model.SongCuts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * V2-090: « Dès qu'un bout est choisi, je vois « Sur un pad », « Dans le morceau » et « Dans le Live » sans faire défiler. »
 * V2-046: « Je change un bout déjà posé : « Mettre à jour aussi » est visible sans défiler. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xhdpi")
class T1803EnvoiVisibleTest {
    @get:Rule
    val compose = createComposeRule()

    @get:Rule
    val tmp = TemporaryFolder()

    /** « Un bout » on a piece that serves on a pad and in a part of the song; [moved]: its « Fin » pulled. */
    private fun seen(widthDp: Int, heightDp: Int, scale: Float, moved: Boolean) {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 3)
        val piece = board.store.pieces("a").first { it.start == 2 * BAR }
        listOf(PieceUse(PieceUse.PAD, pad = 4), PieceUse(PieceUse.TRACK, part = "Refrain"))
            .forEach { board.store.use("a", piece.stem, piece.start, piece.end, it) }
        assertTrue(board.store.retouch("a", piece.id))
        val model = CutModel("a", FRAMES, 120.0, 0.0, board.savedCuts("a", FRAMES), {}, mode = AutoCut.Selection, shelf = board.store, title = "Chanson A")
            .also { it.stem = VOCALS_STEM }
        compose.setContent { T1803Kit.Screen(board, model, heightDp, scale, widthDp) }
        compose.waitForIdle()
        if (moved) compose.runOnIdle { assertTrue(model.setSpanEdge(end = true, at = 5 * BAR)) }
        compose.waitForIdle()
        val tags = listOf("cut_wave", "cut_to_pads", "cut_to_track", "cut_to_live") + if (moved) listOf("cut_span_update") else emptyList()
        assertEquals("$widthDp x $heightDp at $scale", emptyList<String>(), tags.mapNotNull { T1803Kit.hidden(compose, it) })
    }

    @Test
    fun sendsAt100() = seen(411, 480, 1f, moved = false)

    @Test
    fun sendsAt130OnANarrowShortPhone() = seen(360, 450, 1.3f, moved = false)

    @Test
    fun sendsAt130OnAShortPhone() = seen(411, 450, 1.3f, moved = false)

    @Test
    fun sendsInVeryLargeTextOnANarrowShortPhone() = seen(360, 430, 2f, moved = false)

    @Test
    fun sendsInVeryLargeTextOnAShortPhone() = seen(411, 430, 2f, moved = false)

    @Test
    fun sendsInVeryLargeTextOnATallerPhone() = seen(392, 690, 2f, moved = false)

    @Test
    fun updateAt100() = seen(411, 480, 1f, moved = true)

    @Test
    fun updateAt130OnANarrowShortPhone() = seen(360, 450, 1.3f, moved = true)

    @Test
    fun updateAt130OnAShortPhone() = seen(411, 450, 1.3f, moved = true)

    @Test
    fun updateInVeryLargeTextOnANarrowShortPhone() = seen(360, 430, 2f, moved = true)

    @Test
    fun updateInVeryLargeTextOnAShortPhone() = seen(411, 430, 2f, moved = true)

    @Test
    fun updateInVeryLargeTextOnATallerPhone() = seen(392, 690, 2f, moved = true)

    /** « Un bout » placed by the screen, on a short phone at a normal font. */
    private fun placedByTheScreen(): CutModel {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        val model = CutModel("a", FRAMES, 120.0, 0.0, SongCuts("a", emptyList()), {}, mode = AutoCut.Selection, shelf = board.store, title = "Chanson A")
            .also { it.stem = VOCALS_STEM }
        model.firstCuts(AutoCut.Phrases, 0L, FRAMES, listOf(0L until 2 * BAR, 2 * BAR until 4 * BAR))
        model.ensureSpan()
        assertFalse(model.spanChosen)
        compose.setContent { T1803Kit.Screen(board, model, 480, 1f, 411) }
        compose.waitForIdle()
        return model
    }

    private fun CutModel.pullTheEnd(by: Long) {
        val end = span!!.end
        assertTrue(beginMove(end, 1000L))
        moveTo(end + by)
    }

    private fun sendsSeen(why: String) = assertEquals(why, emptyList<String>(),
        listOf("cut_wave", "cut_to_pads", "cut_to_track", "cut_to_live").mapNotNull { T1803Kit.hidden(compose, it) })

    @Test
    fun sendsOnceThePlacedPieceIsPulledByAFinger() {
        val model = placedByTheScreen()
        compose.runOnIdle { model.pullTheEnd(BAR); model.endMove() }
        compose.waitForIdle()
        sendsSeen("the passage pulled is mine")
    }

    @Test
    fun sendsStayWhileAPieceChosenOnTheVoiceIsPulledOnTheDrums() {
        val model = placedByTheScreen()
        compose.runOnIdle { assertTrue(model.setSpanEdge(end = true, at = 3 * BAR)) }
        compose.runOnIdle { model.switchStem(0); model.pullTheEnd(BAR) }
        compose.waitForIdle()
        sendsSeen("under the finger")
        compose.runOnIdle { model.endMove() }
        compose.waitForIdle()
        sendsSeen("the finger lifted")
    }
}
