package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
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
import java.util.concurrent.TimeUnit

/** C18T-79 (from CHERCHE-18, zone « rythme »). */
@RunWith(RobolectricTestRunner::class)
class C18t79AudioTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A phone's engine as far as a microphone take reads it; the first opening can be held by [gate]. */
    private class Sink : CommandSink {
        private var next = 100L
        @Volatile private var since = -1L
        @Volatile var gate: CountDownLatch? = null
        val opened = java.util.concurrent.CopyOnWriteArrayList<Long>()
        val finished = java.util.concurrent.CopyOnWriteArrayList<Long>()

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L && type == 5) since = if (value > 0f) SystemClock.uptimeMillis() else -1L
        }
        override fun micStart(onStart: Boolean, seconds: Int, prerollFrames: Int): Long {
            val handle = synchronized(this) { 7L + opened.size.also { opened += 7L + it } }
            if (handle == 7L) gate?.await(20, TimeUnit.SECONDS)
            return handle
        }
        override fun micStatus(handle: Long): FloatArray = floatArrayOf(0f, 0f, 0f)
        override fun micFinish(handle: Long): FloatArray { finished += handle; return FloatArray(0) }
        override fun sceneSwaps(): Int = 0
        override fun playPosition(): Double = if (since < 0) -1.0 else (SystemClock.uptimeMillis() - since) * 8.0 / 1000
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 48_000)
        override fun exportDestroy(target: Long) = Unit
    }

    private val sink = Sink()

    @After
    fun tearDown() {
        sink.gate?.countDown()
        // A microphone a defect left open (aTakeCancelledWhileTheMicrophoneOpensClosesIt) must not hold the tests after it.
        sink.opened.forEach { TakeVault.app.discard(it) }
        repeat(10) { pass(50); Thread.sleep(5) }
        NativeEngine.sink = null
        ShadowMediaCodec.clearCodecs()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project, vararg files: String): RhythmViewModel {
        val id = "c18a-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, p.copy(name = MARK))
        files.forEach { f ->
            val folder = File(store.folder(id), "samples").apply { mkdirs() }
            FloatWav.write(File(folder, f), Pcm(FloatArray(48_000) { kotlin.math.sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000))
        }
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == MARK }
        files.forEach { f -> waitUntil("the sound never loaded") { vm.padSamples.native(f) != null } }
        return vm
    }

    private fun twoParts() = Project().let { p ->
        p.copy(scenes = listOf(Scene("A", p.drums.toggle(0, 0)), Scene("B", p.drums.toggle(1, 4))), scene = 0, drums = p.drums.toggle(0, 0))
    }.sanitized()

    private fun frozen(): Project {
        val p = Project(song = listOf(SongPart(0), SongPart(0)), synthNotes = NoteClip(16, listOf(Note(0, 24, 60))))
        return Freeze.frozen(p, 0, "a.wav", 4.0, "Synthé")!!
    }

    private companion object {
        const val MARK = "C18 audio"
    }

    /** « ▶ cette partie » on a part longer than its scene, then this part moved in the song: it still loops. */
    @Test
    fun aLongPartPlayedOnItsOwnStillLoopsOnceItIsMoved() {
        val vm = longPartLooping()
        vm.moveSongPart(1, 0)
        assertEquals("the order of the scenes", listOf(1, 0), vm.project.value.song.map { it.scene })
        assertEquals("the part heard", 1, vm.project.value.song[vm.sessionUi.value.songIndex].scene)
        assertEquals("the part that comes next", 1, vm.sessionUi.value.pending)
        vm.togglePlay()
    }

    /** The same part left where it is: it loops. */
    @Test
    fun control_aLongPartPlayedOnItsOwnLoops() {
        val vm = longPartLooping()
        assertEquals(1, vm.sessionUi.value.songIndex)
        assertEquals(1, vm.sessionUi.value.pending)
        vm.togglePlay()
    }

    private fun longPartLooping(): RhythmViewModel {
        val vm = open(twoParts())
        val bars = vm.project.value.let { it.sceneSteps(0) / it.stepsPerBar }.coerceAtLeast(1)
        vm.session.edit { it.copy(song = listOf(SongPart(0, bars = bars), SongPart(1, bars = bars * 2))) }
        vm.selectScene(1)
        vm.togglePart()
        assertTrue("⟳ Partie", vm.loopPart.value)
        repeat(20) { pass(20) }
        return vm
    }
}
