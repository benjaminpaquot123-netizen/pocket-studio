package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.padlive.PlayedTakeUi
import com.pocketstudio.app.padlive.ResampleSource
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import java.io.File
import java.time.Duration
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** CHERCHE-18, zone « rythme »: how long a sound laid in a cell or on a live pad loops. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeLongueursTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Recorder(private val frames: Int) : ResampleSource {
        @Volatile var state = 0
        override fun start(seconds: Int): Long = 7L
        override fun status(handle: Long): LongArray = longArrayOf(state.toLong(), if (state >= 1) frames.toLong() else 0L)
        override fun stop(handle: Long) { state = 2 }
        override fun finish(handle: Long): FloatArray = FloatArray(frames * 2) { i -> 0.25f * sin(i * 0.003f) }
    }

    @Before
    fun start() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = BenchEngine()
    }

    @After
    fun end() {
        NativeEngine.sink = null
    }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    /** « Enregistrer ce que je joue » for [bars] bars of [beats] beats at 120 BPM. */
    private fun played(bars: Int, beats: Int): RhythmViewModel {
        val recorder = Recorder(bars * beats * 24_000)
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        vm.padLive.toggleForTest = {}
        vm.padLive.played.sourceForTest = recorder
        vm.session.edit { p ->
            p.copy(tempoBpm = 120.0, beatsPerBar = beats, padLive = PadLiveSet(home = true), live = PadLive.newProject().live.withAt(0, LiveClip("k.wav", "Kick", beats)))
        }
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        vm.padLive.played.press()
        waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
        assertEquals("control: the bars said", PlayedTakeUi.Done(bars), vm.padLive.played.ui.value)
        return vm
    }

    /** « Dans une brique du Live »: the bars the brick loops on. */
    private fun barsInABrick(bars: Int): Double {
        val vm = played(bars, 4)
        assertTrue(vm.padLive.played.placeInBrick())
        waitFor("the take in a brick") { vm.project.value.audioTracks.any { it.clip != null } }
        return vm.project.value.audioTracks.first { it.clip != null }.clip!!.loopSteps / vm.project.value.stepsPerBar.toDouble()
    }

    @Test
    fun aTakeOfThreeBarsLoopsOnThreeBarsInItsBrick() = assertEquals(3.0, barsInABrick(3), 0.0)

    @Test
    fun aTakeOfFiveBarsKeepsItsFifthBarInItsBrick() = assertEquals(5.0, barsInABrick(5), 0.0)

    @Test
    fun control_aTakeOfTwoBarsLoopsOnTwoBarsInItsBrick() = assertEquals(2.0, barsInABrick(2), 0.0)

    /** « Sur un pad »: the beats the pad loops on. */
    private fun beatsOnAPad(bars: Int, beats: Int): Int {
        val vm = played(bars, beats)
        assertTrue(vm.padLive.played.placeOnPad())
        waitFor("on its pad") { vm.project.value.live.at(1) != null }
        return vm.project.value.live.at(1)!!.beats
    }

    @Test
    fun aLongTakeInFiveFourKeepsItsLastBarsOnItsPad() = assertEquals(80, beatsOnAPad(16, 5))

    @Test
    fun control_aLongTakeInFourFourKeepsItsLastBarsOnItsPad() = assertEquals(64, beatsOnAPad(16, 4))

    private fun tone(seconds: Double) =
        Pcm(FloatArray((seconds * 48_000).toInt() * 2) { i -> (0.3 * sin(2 * PI * 220 * (i / 2) / 48_000.0)).toFloat() }, 2, 48_000)

    /** A one-bar loop at 120 BPM laid on a live pad. */
    private fun oneBarLoop(beats: Int): Int {
        val id = "c18-longueurs-$beats"
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(name = id, beatsPerBar = beats, tempoBpm = 120.0, drums = DrumPattern().toggle(0, 0)).sanitized())
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        waitFor("opened") { vm.project.value.name == id }
        assertEquals("control: the metre", beats, vm.project.value.beatsPerBar)
        runBlocking { vm.stemBoardHost.putOnLivePad(tone(beats * 0.5), "Boucle", 3, 120.0) }
        return vm.project.value.live.clips[3]!!.beats
    }

    @Test
    fun aBarOfThreeFourLoopsOnThreeBeats() = assertEquals(3, oneBarLoop(3))

    @Test
    fun aBarOfFiveFourLoopsOnFiveBeats() = assertEquals(5, oneBarLoop(5))

    @Test
    fun control_aBarOfFourFourLoopsOnFourBeats() = assertEquals(4, oneBarLoop(4))
}
