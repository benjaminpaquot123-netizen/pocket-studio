package com.pocketstudio.app.rhythm

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchMic
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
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

/** C18-rythme-259: a ▶ still waiting for the song is forgotten once the whole app is left. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C18t83QuitteTest {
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
}
