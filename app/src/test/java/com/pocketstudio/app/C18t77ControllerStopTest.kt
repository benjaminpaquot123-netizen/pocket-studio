package com.pocketstudio.app

import com.pocketstudio.app.rhythm.*
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchMic
import com.pocketstudio.app.midi.ControllerAction
import com.pocketstudio.app.midi.MidiCommand
import com.pocketstudio.app.midi.MidiViewModel
import com.pocketstudio.app.midi.rhythmKnobHost
import com.pocketstudio.app.projects.AppViewModels
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.MutableSharedFlow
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

/** C18T-77 (from the search's own tests): ■ of a controller while ▶ still waits for the separated song. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C18t77ControllerStopTest {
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

    private fun song(): StemSet {
        val dir = StemStore.dirFor(h.app, "c18-quitte").also { it.mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, "Essai", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true))
    }

    /** ▶ touched while the separated song loads; what the song does once loaded. */
    private fun playsOnceLoaded(before: () -> Unit = {}): Boolean {
        NativeEngine.sink = engine
        h.start()
        h.vm.useSong(song())
        waitUntil("the load never started") { h.vm.remixLoading.value }
        h.vm.togglePlay()
        idle()
        assertEquals("▶ waits for the song", false, h.vm.transport.value.playing)
        before()
        engine.release.countDown()
        waitUntil("the song never loaded") { !h.vm.remixLoading.value }
        repeat(10) { idle() }
        return h.vm.transport.value.playing
    }

    @Test
    fun control_aPlayWaitingForTheSongStartsIt() {
        assertEquals(true, playsOnceLoaded())
    }

    /** ■ of a MIDI controller while ▶ still waits for the song. */
    @Test
    fun theStopOfAControllerForgetsAPlayWaitingForTheSong() {
        assertEquals("the song starts after ■", false, playsOnceLoaded { rhythmKnobHost(h.vm).act(ControllerAction.Stop) })
    }

    /** The same with the screen's own stop. */
    @Test
    fun control_theStopOfTheAppForgetsAPlayWaitingForTheSong() {
        assertEquals(false, playsOnceLoaded { h.vm.stop() })
    }

    /** The clock of another machine stops (« Suivre l'horloge »): the same, through the app's own listening. */
    @Test
    fun theStopOfAnotherMachinesClockForgetsAPlayWaitingForTheSong() {
        val playing = playsOnceLoaded {
            val midi = ViewModelProvider(AppViewModels.of(compose.activity.application))[MidiViewModel::class.java]
            @Suppress("UNCHECKED_CAST")
            val commands = MidiViewModel::class.java.getDeclaredField("_commands").apply { isAccessible = true }.get(midi) as MutableSharedFlow<MidiCommand>
            assertTrue("the app listens", commands.subscriptionCount.value > 0)
            commands.tryEmit(MidiCommand.Stop)
            idle(200)
        }
        assertEquals("the song starts after the clock's stop", false, playing)
    }
}
