package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.rhythm.AloneEngineSink
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Cuts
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
 * CHERCHE-18, zone remix (red test, nothing repaired): « Dans le morceau » for the pieces of the automatic cut
 * « Mesures », the project at the song's own tempo.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixPileMesureTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    /** At [bpm], the step each of the song's first eight bars is put on, and whether the message names that bar. */
    private fun bars(bpm: Double) {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = AloneEngineSink()
        val vm = RhythmViewModel(app)
        vm.setTempo(bpm)
        vm.session.edit { it.copy(remix = Remix("song", "Ma chanson", songBpm = bpm, placed = true)) }
        val p = vm.project.value
        val beat = BOARD_RATE * 60.0 / bpm
        val cut = Cuts.bars(0L, (beat * 4 * 8).toLong(), beat, 0L, 4)
        assertTrue(cut.size >= 7)
        val steps = cut.map { StemRouting.stepOf(p, StemSelection("song", VOCALS_STEM, it.first, it.last + 1)) }
        val said = steps.map { StemRouting.trackSaid(p, "Voix 1", it).substringAfter("à la mesure ").takeWhile(Char::isDigit).toInt() }
        // The second bar, really put on a track of the project.
        val pcm = Pcm(FloatArray(BOARD_RATE * 2) { 0.2f }, 2, BOARD_RATE)
        val id = runBlocking { vm.stemBoardHost.putOnNewAudioTrack(pcm, "Voix 1", steps[1], bpm) }
        val clip = vm.project.value.audioTracks.first { it.id == id }.clip!!
        assertEquals("the bars the messages name at $bpm BPM", cut.indices.map { it + 1 }, said)
        assertEquals("the steps at $bpm BPM", cut.indices.map { it * p.stepsPerBar }, steps)
        assertEquals("bar 2's clip", 2, clip.startBar(p.stepsPerBar))
    }

    @Test
    fun atAHundredAndTwentyFourEachBarGoesOnItsBar() = bars(124.0)

    @Test
    fun atAHundredAndTwentyEachBarGoesOnItsBar() = bars(120.0)
}
