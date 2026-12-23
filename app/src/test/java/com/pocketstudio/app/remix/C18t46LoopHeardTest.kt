package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * C18T-46, from CHERCHE-18: « Découper la chanson », a piece is being heard and « Boucle » is touched. The real cut
 * screen on the real [StemBoardRouter]; only the song and the loudspeaker are stand-ins.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h860dp")
class C18t46LoopHeardTest {
    @get:Rule
    val compose = createComposeRule()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    private object Song : StemSource {
        override val frames = BoardTestKit.FRAMES
        override val songBpm = 120.0
        override val firstBeatFrame = 0L
        override val fittedBpm = 120.0
        override fun read(stem: Int, start: Long, count: Long, fitted: Boolean) =
            FloatArray((minOf(count, frames - start).coerceAtLeast(0) * 2).toInt()) { 0.1f }
    }

    private class Host : StemBoardHost {
        override fun project() = Project()
        override suspend fun <T> withSong(setId: String, block: (StemSource) -> T): T? = block(Song)
        override fun busy() = false
        override suspend fun putOnPads(cuts: List<PadCut>) = Unit
        override suspend fun putOnNewInstrument(pcm: Pcm, name: String): Int? = null
        override suspend fun putOnNewAudioTrack(pcm: Pcm, name: String, atStep: Int, bpm: Double): Int? = null
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double) = Unit
        override suspend fun putInRemixCell(pcm: Pcm, name: String, scene: Int, bpm: Double, stem: Int, fromSeconds: Double) = Unit
        override fun songStepNow() = -1
        override fun pauseMusic() = Unit
    }

    private class Edits : StemEdits {
        override fun cut(stem: Pcm, sel: StemSelection) = stem
        override fun phrases(stem: Pcm, beatFrames: Long?, max: Int): List<LongRange> = emptyList()
        override fun phrases(stem: Pcm, beatFrames: Long?, max: Int, firstBeatFrame: Long): List<LongRange> = emptyList()
    }

    /** The loudspeaker: what sounds now ([ended] is called when it comes to its end). */
    private class Player : GuideListenPlayer {
        var ended: (() -> Unit)? = null
        var plays = 0
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean {
            plays++
            this.ended = ended
            return true
        }
        override fun stop() { ended = null }
        override fun heard(): Long = 0L
    }

    private val player = Player()
    private val board = StemBoardRouter(scope, Host(), Edits(), player)
    private var model = CutTestKit.model(CutTestKit.cuts(3))

    private fun show() = compose.setContent {
        PocketStudioTheme { Box(Modifier.size(411.dp, 860.dp)) { CutScreen(BoardTestKit.ui(), board, onClose = {}, model = model) } }
    }

    private fun tap(tag: String) {
        compose.onNodeWithTag(tag, useUnmergedTree = true).also { runCatching { it.performScrollTo() } }.performClick()
        compose.waitForIdle()
    }

    /** The piece comes to its end: does it start again? */
    private fun startsAgain(): Boolean {
        val before = player.plays
        runCatching { compose.waitUntil(5_000) { player.ended != null } }
        player.ended?.invoke()
        compose.waitForIdle()
        return player.plays > before
    }

    @Test
    fun loopTouchedWhileThePieceIsHeardLoopsIt() {
        show()
        tap("cut_piece_0")
        tap("cut_piece_play_0")
        assertEquals("the piece is heard", 0L, board.state.value.playing?.startFrame)
        tap("cut_loop")
        assertTrue("« Boucle » marked the piece heard", model.pieces[0].loop)
        assertNotNull("« Boucle » touched while the piece is heard: it falls silent", board.state.value.playing)
        assertTrue("it goes round", startsAgain())
    }

    /** Three bars become a clean loop of four: what is heard goes on, and the clean loop comes at its end. */
    @Test
    fun loopThatMovesTheEndsOfThePieceHeardDoesNotCutIt() {
        val threeBars = CutPiece(0, 3 * 4 * 24_000L)
        model = CutTestKit.model(SongCuts("song", listOf(StemCuts(VOCALS_STEM, listOf(threeBars), auto = "Phrases"))))
        show()
        tap("cut_piece_play_0")
        compose.waitUntil(5_000) { player.ended != null }
        val before = player.plays
        tap("cut_loop")
        val loop = model.pieces[0]
        assertTrue("« Boucle » marked the piece heard", loop.loop)
        assertTrue("the case asks for ends that move", loop.end != threeBars.end)
        assertEquals("what is heard was cut and started again", before, player.plays)
        assertNotNull("it falls silent", board.state.value.playing)
        assertTrue("it goes round", startsAgain())
        assertEquals("the clean loop is what goes round", loop.end, board.state.value.playing?.endFrame)
        assertTrue("and it goes round again", startsAgain())
    }

    /** From silence, the same « Boucle » plays the piece and goes round. */
    @Test
    fun control_loopTouchedInSilenceLoopsIt() {
        show()
        tap("cut_piece_0")
        board.stop()
        tap("cut_loop")
        assertTrue(model.pieces[0].loop)
        assertNotNull(board.state.value.playing)
        assertTrue(startsAgain())
    }
}
