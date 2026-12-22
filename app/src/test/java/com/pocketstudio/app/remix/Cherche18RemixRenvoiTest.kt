package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.SongCuts
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone remix (red tests, nothing repaired): a piece sent again after an undo or a refusal, long stretches, many phrases. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class Cherche18RemixRenvoiTest {
    @get:Rule val compose = createComposeRule()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    /** [seconds] of a song whose level at each frame is [level]. */
    private class Song(seconds: Int, private val level: (Long) -> Float) : StemSource {
        override val frames = 48_000L * seconds
        override val songBpm = 0.0
        override val firstBeatFrame = 0L
        override val fittedBpm = 0.0
        override fun read(stem: Int, start: Long, count: Long, fitted: Boolean): FloatArray {
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { level(start + it / 2) }
        }
    }

    private class Host(val real: WorkshopTestKit.RouterHost, val song: StemSource) : StemBoardHost by real {
        val drumPads = mutableListOf<Int>()
        override suspend fun <T> withSong(setId: String, block: (StemSource) -> T): T? = block(song)
        override suspend fun putOnPads(cuts: List<PadCut>) { drumPads += cuts.map { it.lane } }
    }

    private class Heard : GuideListenPlayer {
        var frames = 0
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean { frames = pcm.frames; return true }
        override fun stop() {}
        override fun heard() = 0L
    }

    private class Board(router: StemBoardRouter, val cuts: SongCuts) : StemBoardActions by router {
        override fun savedCuts(setId: String, frames: Long) = cuts
        override fun saveCuts(cuts: SongCuts) {}
    }

    private fun sel(i: Int) = StemSelection("a", VOCALS_STEM, i * 48_000L, (i + 1) * 48_000L)

    @Test
    fun aPieceTakenBackCanBePutAfterAnotherOne() {
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project("a"))
        val r = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        val before = host.p
        r.send(sel(0), StemDestination.Pad())
        host.p = before // The app's back arrow.
        r.send(sel(1), StemDestination.Pad())
        assertEquals(2, host.livePuts.size)
        r.send(sel(0), StemDestination.Pad())
        assertEquals("the first piece, on no pad, is refused: « ${r.state.value.message} »", 3, host.livePuts.size)
    }

    @Test
    fun aSilentPieceRefusedIsNotSaidToBeOnAPad() {
        val host = Host(WorkshopTestKit.RouterHost(WorkshopTestKit.project("song")), Song(60) { 0f })
        val router = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        val cuts = CutTestKit.cuts(4)
        val board = Board(router, cuts)
        val model = CutTestKit.model(cuts)
        compose.setContent {
            com.pocketstudio.ui.PocketStudioTheme { CutScreen(BoardTestKit.ui(), board, onClose = {}, model = model) }
        }
        compose.runOnIdle { if (0 !in model.chosen) model.toggleChosen(0) }
        compose.onNodeWithTag("cut_to_pads").performClick()
        compose.waitForIdle()
        assertTrue("nothing must be on a pad", host.real.livePuts.isEmpty())
        compose.runOnIdle { if (0 !in model.chosen) model.toggleChosen(0) }
        compose.onNodeWithTag("cut_to_pads").performClick()
        compose.waitForIdle()
        compose.onAllNodesWithTag("cut_pads_again").assertCountEquals(0)
    }

    @Test
    fun phrasesLeftOutAreSaid() {
        // Twelve sung phrases of 1.5 s with 1 s of silence between them: the board puts eight on the pads.
        val song = Song(30) { f -> if (f % 120_000L < 72_000L) (if (f / 60 % 2 == 0L) 0.4f else -0.4f) else 0f }
        val host = Host(WorkshopTestKit.RouterHost(WorkshopTestKit.project("a")), song)
        val r = StemBoardRouter(scope, host, StemEditor, WorkshopTestKit.Player())
        r.chop("a", VOCALS_STEM, 8)
        assertEquals(8, host.drumPads.size)
        val said = r.state.value.message.orEmpty()
        assertTrue("four phrases left out without a word: « $said »", "4" in said.replace("$", ""))
    }

    @Test
    fun aLongStretchIsHeardToItsEndOrTheScreenSaysNo() {
        val host = Host(WorkshopTestKit.RouterHost(WorkshopTestKit.project("a")), Song(100) { 0.2f })
        val heard = Heard()
        val r = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), heard)
        r.play(StemSelection("a", VOCALS_STEM, 0L, 90L * 48_000L))
        assertTrue(heard.frames > 0)
        assertTrue("90 s chosen, ${heard.frames / 48_000} s heard, nothing said", heard.frames >= 90 * 48_000 || r.state.value.message != null)
        r.stop()
    }
}
