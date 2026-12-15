package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Remix audit 1215, P8: « Après « Sur une piste », un bandeau me dit où le bout est posé et me propose « Voir ». »
 * The message gave a bar alone (« à la mesure 5 »), with no part and no way to the song. It now says the song's bar
 * and the part it falls in, as the Remix's placement already says it (« au début de « Refrain » », « dans « … » »),
 * and « Voir » takes the user to the song.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class TrackSendSaysWhereTest {
    @get:Rule
    val compose = createComposeRule()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    private class Source : StemSource {
        override val frames = 48_000L * 30
        override val songBpm = 120.0
        override val firstBeatFrame = 0L
        override val fittedBpm = 120.0
        override fun read(stem: Int, start: Long, count: Long, fitted: Boolean): FloatArray {
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { 0.3f }
        }
    }

    private class Host(var p: Project) : StemBoardHost {
        val steps = ArrayList<Int>()
        override fun project() = p
        override suspend fun <T> withSong(setId: String, block: (StemSource) -> T): T? = block(Source())
        override fun busy() = false
        override suspend fun putOnPads(cuts: List<PadCut>) {}
        override suspend fun putOnNewInstrument(pcm: Pcm, name: String): Int? = 1
        override suspend fun putOnNewAudioTrack(pcm: Pcm, name: String, atStep: Int, bpm: Double): Int? {
            steps += atStep
            return 2
        }
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double) {}
        override fun songStepNow() = -1
        override fun pauseMusic() {}
    }

    private class Edits : StemEdits {
        override fun cut(stem: Pcm, sel: StemSelection): Pcm =
            Pcm(stem.data.copyOfRange((sel.startFrame * stem.channels).toInt(), (sel.endFrame * stem.channels).toInt()), stem.channels, stem.sampleRate)
        override fun phrases(stem: Pcm, beatFrames: Long?, max: Int): List<LongRange> = emptyList()
    }

    private class Player : GuideListenPlayer {
        override fun play(pcm: Pcm, ended: () -> Unit) = true
        override fun stop() {}
        override fun heard() = 0L
    }

    /** Part 1 plays A for four bars (steps 0 to 63), part 2 the « Refrain » for four (64 to 127). */
    private fun song(): Project {
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        return Project(
            tempoBpm = 120.0, drums = drums,
            scenes = listOf(Scene("A", drums), Scene("B", drums, label = "Refrain")), scene = 0,
            song = listOf(SongPart(0, repeats = 4), SongPart(1, repeats = 4)),
            remix = Remix("song", "Ma chanson", songBpm = 120.0),
        ).sanitized()
    }

    private fun sel(start: Long = 96_000, end: Long = 120_000) = StemSelection("song", 3, start, end)

    @Test
    fun oneStretchOnATrackSaysTheBarAndThePartAndKeepsTheTrackForVoir() {
        val host = Host(song())
        val r = StemBoardRouter(scope, host, Edits(), Player())
        r.send(sel(), StemDestination.Track(atStep = 64))
        assertEquals("« Voix 1 » est sur une nouvelle piste audio, à la mesure 5, au début de « Refrain ».", r.state.value.message)
        assertEquals(2, r.state.value.placed)
        // « OK » (or « Voir ») takes both away.
        r.dismissMessage()
        assertNull(r.state.value.message)
        assertNull(r.state.value.placed)
        // Inside a part.
        r.send(sel(), StemDestination.Track(atStep = 80))
        assertEquals("« Voix 1 » est sur une nouvelle piste audio, à la mesure 6, dans « Refrain ».", r.state.value.message)
        // After the song's end: the bar alone, as before.
        r.send(sel(), StemDestination.Track(atStep = 200))
        assertEquals("« Voix 1 » est sur une nouvelle piste audio, à la mesure 13.", r.state.value.message)
        assertEquals(2, r.state.value.placed)
        // Something else said: nothing to see any more.
        r.sendPieces(emptyList(), StemDestination.Track())
        assertNull(r.state.value.placed)
        // No song made: the bar alone.
        host.p = song().copy(song = emptyList())
        r.send(sel(), StemDestination.Track(atStep = 32))
        assertEquals("« Voix 1 » est sur une nouvelle piste audio, à la mesure 3.", r.state.value.message)
        assertEquals(2, r.state.value.placed)
    }

    @Test
    fun severalPiecesOnATrackSayWhereTheFirstOneIs() {
        val host = Host(song())
        val r = StemBoardRouter(scope, host, Edits(), Player())
        // 2 s into the song at 120 BPM: bar 2, in part A.
        r.sendPieces(listOf(sel(), sel(start = 200_000, end = 210_000)), StemDestination.Track())
        assertEquals(16, host.steps.single())
        assertEquals("2 bouts sur la nouvelle piste audio « Voix 1 », à leur place dans la chanson : le premier à la mesure 2, dans « A ».", r.state.value.message)
        assertEquals(2, r.state.value.placed)
    }

    private class Actions : StemBoardActions {
        override val state = MutableStateFlow(StemBoardState())
        var dismissed = 0
        override fun play(sel: StemSelection) {}
        override fun stop() {}
        override fun send(sel: StemSelection, dest: StemDestination) {}
        override fun chop(setId: String, stem: Int, max: Int) {}
        override fun dismissMessage() {
            dismissed++
            state.update { it.copy(message = null, placed = null) }
        }
    }

    private val frames = 60L * BOARD_RATE
    private val peaks = StemPeakSource { _ -> StemPeaks.of(frames, 1) { _, count -> FloatArray(count) { 0.3f } } }

    private fun show(actions: Actions, seen: IntArray) {
        val board = StemBoardUi("song", "Ma chanson", frames, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        val remix = Remix("song", "Ma chanson", 120.0, 0.0)
        val remixActions = RemixActions(board = actions, seeSong = { seen[0]++ })
        compose.setContent {
            PocketStudioTheme { RemixScreen(RemixUi(true, SeparationState.Idle, emptyList(), remix = remix, board = board), remixActions) }
        }
        compose.onNodeWithTag("remix_open_board").performScrollTo().performClick()
        compose.onNodeWithTag("board").assertExists()
    }

    @Test
    fun theBoardOffersVoirWhichTakesToTheSong() {
        val actions = Actions()
        val seen = intArrayOf(0)
        show(actions, seen)
        // A message with nothing placed: no « Voir ».
        actions.state.value = StemBoardState(message = "Coche d'abord un ou plusieurs bouts.")
        compose.onNodeWithTag("board_message").assertExists()
        compose.onNodeWithTag("board_message_see").assertDoesNotExist()
        actions.state.value = StemBoardState(message = "« Voix 1 » est sur une nouvelle piste audio, à la mesure 5, au début de « Refrain ».", placed = 2)
        compose.onNodeWithTag("board_message_see").performScrollTo().assertTextEquals("Voir").performClick()
        assertEquals(1, seen[0])
        compose.onNodeWithTag("board_message").assertDoesNotExist()
    }

    @Test
    fun theCutOffersVoirAndLeavesTimeToTouchIt() {
        val actions = Actions()
        val seen = intArrayOf(0)
        show(actions, seen)
        compose.onNodeWithTag("board_cut").performScrollTo().performClick()
        compose.onNodeWithTag("cut_screen").assertExists()
        compose.mainClock.autoAdvance = false
        actions.state.value = StemBoardState(message = "« Voix 1 » est sur une nouvelle piste audio, à la mesure 5, au début de « Refrain ».", placed = 2)
        compose.mainClock.advanceTimeBy(5_000)
        // A message that offers something stays longer than one that only says (four seconds, CMA-05).
        compose.onNodeWithTag("cut_message_see").assertExists()
        compose.mainClock.advanceTimeBy(6_000)
        compose.onNodeWithTag("cut_message_see").assertDoesNotExist()
        compose.mainClock.autoAdvance = true
        actions.state.value = StemBoardState(message = "« Voix 1 » est sur une nouvelle piste audio, à la mesure 5, au début de « Refrain ».", placed = 2)
        compose.onNodeWithTag("cut_message_see").assertTextEquals("Voir").performClick()
        assertEquals(1, seen[0])
        compose.onNodeWithTag("cut_message").assertDoesNotExist()
    }
}
