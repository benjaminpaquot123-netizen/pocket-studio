package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowMediaCodec
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import kotlin.math.sin

/** C18T-81 (216): a passage sung again whose track is emptied meanwhile. The `control_` tests were green before the correction. */
@RunWith(RobolectricTestRunner::class)
class C18t81CalculTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        ShadowMediaCodec.clearCodecs()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: () -> String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what(), System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    /** The real bench engine whose sounds wait for [hold]. */
    private class Slow(val engine: BenchEngine = BenchEngine()) : CommandSink by engine {
        @Volatile var hold: CountDownLatch? = null
        @Volatile var held = false
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long {
            hold?.let { held = true; it.await(30, java.util.concurrent.TimeUnit.SECONDS) }
            return engine.sampleCreate(data, channels, sampleRate)
        }
    }

    /** « Refaire » a bar; the track emptied (or not) while the new passage is being joined. The files the track and the safety folder still hold. */
    private fun redone(emptied: Boolean): Pair<List<String>, List<String>> {
        val base = Project(tempoBpm = 120.0).addAudioTrack("Voix")!!
        val t = base.audioTracks.last()
        val id = "c18p-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, base.withAudioTrack(t.copy(clip = AudioClip("a.wav", "Voix", 4.0, loopSteps = 32, bpm = 120.0, take = 1))).copy(name = id))
        val folder = File(store.folder(id), "samples").apply { mkdirs() }
        FloatWav.write(File(folder, "a.wav"), Pcm(FloatArray(4 * 48_000) { sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000))
        CurrentProject.set(app, id)
        val sink = Slow()
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil({ "the project never opened" }) { vm.project.value.name == id }
        pass(300)
        vm.recordPunch(t.id, 1, 1)
        assertTrue("recording", vm.audioRecording.value != null)
        val gate = CountDownLatch(1)
        waitUntil({ "the recording never ends: ${vm.notice.value}" }) { vm.takeSaving.value.also { if (it) sink.hold = gate } }
        waitUntil({ "never joined: ${vm.notice.value}" }) { sink.held }
        if (emptied) vm.clearAudioClip(t.id)
        pass(20)
        sink.hold = null
        gate.countDown()
        waitUntil({ "never ends" }) { !vm.takeSaving.value }
        pass(300)
        val now = vm.project.value.audioTracks.first { it.id == t.id }
        val takes = (listOfNotNull(now.clip) + now.otherTakes).map { it.file }.filter { it != "a.wav" }
        return takes to PendingTakes.read(store.folder(id)).map { it.file }
    }

    @Test
    fun control_aRedoneBarIsKept() = assertEquals("takes", 1, redone(emptied = false).first.size)

    @Test
    fun aRedoneBarIsNeverLostWhenTheTrackIsEmptied() {
        val (takes, pending) = redone(emptied = true)
        assertTrue("the passage sung again is nowhere: on the track $takes, kept aside $pending", takes.isNotEmpty() || pending.isNotEmpty())
    }
}
