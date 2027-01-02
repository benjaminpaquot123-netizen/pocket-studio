package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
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

/** Lot C18T-42: the phrases that found no pad are counted aloud. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t42PhrasesTest {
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
}
