package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.rhythm.AloneEngineSink
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot C18T-52: « Dans le morceau » for a piece from after bar 64,
 * the song still there but its only part taken out of the song.
 */
@RunWith(RobolectricTestRunner::class)
class C18t52FarBarTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    /** Where the piece that starts at [seconds] of the song (120 BPM: a bar is 2 s) ends up. */
    private fun placed(seconds: Long): Pair<Int, Int> {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = AloneEngineSink()
        val vm = RhythmViewModel(app)
        vm.setTempo(120.0)
        vm.session.edit { it.copy(remix = Remix("song", "Ma chanson", songBpm = 120.0, placed = true)) }
        vm.addSongPart(0)
        vm.removeSongPart(0)
        val p = vm.project.value
        assertTrue("no part is left, the song is still there", p.song.isEmpty() && p.remix.setId == "song")
        val sel = StemSelection("song", VOCALS_STEM, seconds * BOARD_RATE, (seconds + 2) * BOARD_RATE)
        val step = StemRouting.stepOf(p, sel)
        val id = runBlocking { vm.stemBoardHost.putOnNewAudioTrack(Pcm(FloatArray(BOARD_RATE * 4) { 0.2f }, 2, BOARD_RATE), "Voix 1", step, 120.0) }
        val clip = vm.project.value.audioTracks.first { it.id == id }.clip!!
        assertTrue("the message names the bar of the song", StemRouting.trackSaid(p, "Voix 1", step).contains("à la mesure ${seconds / 2 + 1}."))
        return (seconds / 2 + 1).toInt() to clip.startBar(p.stepsPerBar)
    }

    @Test
    fun aPieceOfBarTwentyIsPutOnBarTwenty() {
        val (said, put) = placed(38)
        assertEquals(20, said)
        assertEquals(said, put)
    }

    @Test
    fun aPieceOfBarEightyIsPutOnTheBarSaid() {
        val (said, put) = placed(158)
        assertEquals(80, said)
        assertEquals("the message says bar $said", said, put)
    }

    /** Past bar 256, the longest the engine loops on: it starts on that bar, whole, and the message says so. */
    @Test
    fun aPieceOfBarThreeHundredStartsOnTheLastBarSaid() {
        val p = Project(tempoBpm = 120.0)
        val step = 299 * p.stepsPerBar
        NativeEngine.sink = AloneEngineSink()
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        val id = runBlocking { vm.stemBoardHost.putOnNewAudioTrack(Pcm(FloatArray(BOARD_RATE * 4) { 0.2f }, 2, BOARD_RATE), "Voix 1", step, 120.0) }
        val clip = vm.project.value.audioTracks.first { it.id == id }.clip!!
        assertEquals("the first step of bar 256", 255 * p.stepsPerBar, clip.start)
        val said = StemRouting.trackSaid(p, "Voix 1", step)
        assertTrue(said, said.contains("à la mesure 256."))
    }
}
