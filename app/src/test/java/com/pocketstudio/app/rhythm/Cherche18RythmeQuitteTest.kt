package com.pocketstudio.app.rhythm

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchMic
import com.pocketstudio.app.midi.ControllerAction
import com.pocketstudio.app.midi.rhythmKnobHost
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addAudioTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** CHERCHE-18, zone « rythme »: the whole app is left (Home, a call) while something waits or records. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Cherche18RythmeQuitteTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    /** The bench engine, whose song loads for as long as the test says. */
    private class SlowSong(private val bench: BenchEngine = BenchEngine()) : CommandSink by bench {
        val release = CountDownLatch(1)
        override fun stemsLoad(paths: Array<String>): Long {
            release.await(60, TimeUnit.SECONDS)
            return bench.stemsFromPcm(FloatArray(2 * 48_000 * 20) { 0.1f })
        }
    }

    private val engine = SlowSong()

    @After
    fun end() {
        engine.release.countDown()
        if (h.vm.transport.value.playing) h.vm.togglePlay()
        h.vm.stopNoteRecording(); h.vm.stopRecording(); h.vm.stopCellRecording()
        idle(300)
        BenchMic.unplug()
        NativeEngine.sink = null
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle(); Thread.sleep(5)
        }
    }

    private fun leave() {
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        idle()
    }

    private fun song(): StemSet {
        val dir = StemStore.dirFor(h.app, "c18-quitte").also { it.mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, "Essai", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true))
    }

    /** ▶ touched while the separated song loads, [away] or not when the load ends. */
    private fun playsOnceLoaded(away: Boolean, before: () -> Unit = {}): Boolean {
        NativeEngine.sink = engine
        h.start()
        h.vm.useSong(song())
        waitUntil("the load never started") { h.vm.remixLoading.value }
        h.vm.togglePlay()
        idle()
        assertEquals("▶ waits for the song", false, h.vm.transport.value.playing)
        before()
        if (away) leave()
        engine.release.countDown()
        waitUntil("the song never loaded") { !h.vm.remixLoading.value }
        repeat(10) { idle() }
        return h.vm.transport.value.playing
    }

    @Test
    fun aPlayStillWaitingForTheSongIsForgottenWhenTheAppIsLeft() {
        assertEquals("the song starts by itself, the app left", false, playsOnceLoaded(away = true))
    }

    @Test
    fun control_aPlayWaitingForTheSongStartsIt() {
        assertEquals(true, playsOnceLoaded(away = false))
    }

    /** What the microphone still gives in the second after the app is left. */
    private fun heardOnceLeft(record: (RhythmViewModel) -> Unit): Long {
        NativeEngine.sink = engine
        BenchMic.plugIn()
        h.start()
        val before = BenchMic.delivered
        record(h.vm)
        waitUntil("the microphone never opened") { idle(100); BenchMic.delivered > before }
        leave()
        Thread.sleep(300); idle(100); Thread.sleep(300)  // the read under way ends
        val left = BenchMic.delivered
        repeat(10) { idle(100); Thread.sleep(20) }
        return BenchMic.delivered - left
    }

    @Test
    fun theMicrophoneOfNotesFromSoundClosesWhenTheAppIsLeft() {
        assertEquals("frames still heard, the app left", 0L, heardOnceLeft { it.recordNotes() })
    }

    /** « Jouer et enregistrer ici » on the empty cell of an audio track. */
    @Test
    fun theMicrophoneOfALiveCellClosesWhenTheAppIsLeft() {
        assertEquals("frames still heard, the app left", 0L, heardOnceLeft { vm ->
            vm.session.edit { it.copy(scenes = listOf(Scene("A"), Scene("B"))).sanitized().addAudioTrack("Voix")!! }
            vm.recordCell(SongPart.audio(vm.project.value.audioTracks.first().id), 1)
        })
    }

    /** ■ of a MIDI controller while ▶ still waits for the song. */
    @Test
    fun theStopOfAControllerForgetsAPlayWaitingForTheSong() {
        assertEquals("the song starts after ■", false, playsOnceLoaded(away = false) { rhythmKnobHost(h.vm).act(ControllerAction.Stop) })
    }

    /** The same with the screen's own stop. */
    @Test
    fun control_theStopOfTheAppForgetsAPlayWaitingForTheSong() {
        assertEquals(false, playsOnceLoaded(away = false) { h.vm.stop() })
    }

    @Test
    fun control_theMicrophoneOfAPadClosesWhenTheAppIsLeft() {
        assertEquals(0L, heardOnceLeft { it.startRecording() })
    }
}
