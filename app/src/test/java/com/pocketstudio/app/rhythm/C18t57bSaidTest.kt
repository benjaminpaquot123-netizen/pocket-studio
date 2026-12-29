package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.TrackKind
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-57B: what the app says once a sound is on a pad (V1-269), « Au hasard » (V1-242), a melody taken back (V1-076). */
@RunWith(RobolectricTestRunner::class)
class C18t57bSaidTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Stands in for the engine: sounds get a handle, nothing is played. */
    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = 1000L + next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 48_000)
        override fun exportDestroy(target: Long) = Unit
    }

    private lateinit var vm: RhythmViewModel

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Sink()
        vm = RhythmViewModel(app)
        idle(100)
    }

    @After
    fun tearDown() {
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    private fun idle(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle(50)
            Thread.sleep(5)
        }
    }

    private fun tone(seconds: Float = 1f) =
        Pcm(FloatArray((48_000 * seconds).toInt()) { kotlin.math.sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000)

    private fun placed(pad: Int, name: String): String? {
        assertTrue(vm.placeOnLivePad(pad, tone(), name, 120.0, false))
        waitUntil("« $name » never came") { vm.project.value.live.at(pad) != null && vm.sampleTask.value == SampleTask.Idle }
        idle(100)
        return vm.done.value
    }

    /** The voice of a song put on a pad: which pad is said. */
    @Test
    fun aSoundPutOnALivePadSaysWhichPad() = assertEquals("« Voix » est sur le pad live 3.", placed(2, "Voix"))

    /** Pad Live's other pages name their pads « B1 ». */
    @Test
    fun aSoundPutOnAnotherPageSaysWhichPad() = assertEquals("« Voix » est sur le pad B1.", placed(com.pocketstudio.model.LivePads.MAX, "Voix"))

    /** A made sound sent with « Pad live »: the app chooses the pad, so it says which one. */
    @Test
    fun aMadeSoundSentToTheLiveSaysItsPad() {
        vm.session.edit { p -> p.copy(live = p.live.with(0, LiveClip("a.wav", "A")).with(1, LiveClip("b.wav", "B"))) }
        vm.placeOnLive(tone(), "Voix")
        waitUntil("the sound never came") { vm.project.value.live.at(2) != null && vm.sampleTask.value == SampleTask.Idle }
        idle(100)
        assertEquals("« Voix » est sur le pad live 3.", vm.done.value)
    }

    /** Every pad taken: nothing is put, nothing is said to be. */
    @Test
    fun noFreePadNothingIsSaidToBeThere() {
        vm.session.edit { p -> (0 until LivePads.MAX).fold(p) { q, i -> q.copy(live = q.live.with(i, LiveClip("a.wav", "A"))) } }
        val before = vm.done.value
        vm.placeOnLive(tone(), "Voix")
        idle(500)
        assertTrue("${vm.sampleTask.value}", vm.sampleTask.value is SampleTask.Failed)
        assertEquals(before, vm.done.value)
    }

    @Test
    fun aRandomSoundIsNamedAtOnce() {
        vm.randomSynth()
        idle(100)
        val said = vm.done.value
        assertNotNull("« Au hasard » says nothing", said)
        assertTrue("$said", SoundLibrary.SYNTH.any { DefaultNames.shown(it.name) in said!! })
    }

    @Test
    fun theMelodyTakenBackTakesItsMessageAway() {
        vm.addTrackOf(TrackKind.Melody, write = true)
        idle(100)
        assertTrue("${vm.notice.value}", vm.notice.value.orEmpty().startsWith("Mélodie écrite"))
        vm.undo()
        idle(100)
        assertNull("the melody is gone, « Mélodie écrite » stays", vm.notice.value)
    }

    /** Another step taken back after the melody: the melody is still there, so is its message. */
    @Test
    fun anotherStepTakenBackKeepsTheMessage() {
        vm.addTrackOf(TrackKind.Melody, write = true)
        vm.toggleHit(0, 3)
        idle(100)
        val said = vm.notice.value
        assertTrue("$said", said.orEmpty().startsWith("Mélodie écrite"))
        vm.undo()
        idle(100)
        assertEquals(said, vm.notice.value)
    }
}
