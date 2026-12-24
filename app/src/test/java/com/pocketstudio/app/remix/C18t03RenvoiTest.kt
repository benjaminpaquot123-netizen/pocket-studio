package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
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

/** C18-remix-20 and C18-remix-23: a piece taken back can be put again, a listening cut short is said. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t03RenvoiTest {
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
