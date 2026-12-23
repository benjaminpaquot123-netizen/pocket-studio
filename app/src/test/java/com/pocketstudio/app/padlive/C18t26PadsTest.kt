package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import kotlinx.coroutines.CompletableDeferred
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot C18T-26: Pad Live's pads keep what they are (a controller's key let go, packs, a pad's length and name). */
@RunWith(RobolectricTestRunner::class)
class C18t26PadsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun settle() = repeat(60) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }

    private fun live(bpm: Double = 124.0, beats: Int = 4, vararg pads: Pair<Int, LiveClip>): RhythmViewModel = RhythmViewModel(app).also { vm ->
        vm.livePadsSoundingForTest = emptySet()
        vm.session.edit { p ->
            val n = PadLive.newProject()
            p.copy(name = n.name, tempoBpm = bpm, beatsPerBar = beats, live = pads.fold(n.live) { l, (i, c) -> l.withAt(i, c) }, padLive = PadLiveSet(home = true))
        }
    }

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Sink()
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    /** « Tenir » held on a MIDI pad while the page changes: let go, the pad held stops, no other starts. */
    @Test
    fun aMidiPadHeldThroughAPageChangeStopsWhenLetGo() {
        val vm = live(pads = arrayOf(0 to LiveClip("a.wav", "Un", 4, hold = true), 16 to LiveClip("b.wav", "Deux", 4, hold = true)))
        val sent = ArrayList<Int>()
        vm.padLive.toggleForTest = { sent += it }
        vm.padLive.midiPad(0, true)
        vm.livePadsSoundingForTest = setOf(0)
        vm.padLive.setPage(1)
        vm.padLive.midiPad(0, false)
        assertEquals("on, then off", listOf(0, 0), sent)
    }

    /** Page B opened then page C at once: both get their sounds. */
    @Test
    fun aPageOpenedWhileAnotherFillsGetsItsPackToo() {
        val vm = live()
        val gate = CompletableDeferred<Unit>()
        vm.padLive.makerForTest = PackMaker { _, bpm, _ ->
            gate.await()
            listOf(PackSound(0, Pcm(FloatArray(96_000) { 0.2f }, 1, 48_000), "Batterie") { file -> LiveClip(file, "Batterie", 4, bpm = bpm) })
        }
        vm.padLive.setPage(1)
        vm.padLive.fillShownPage { emptyMap() }
        vm.padLive.setPage(2)
        vm.padLive.fillShownPage { emptyMap() }
        gate.complete(Unit)
        waitFor("page B filled") { vm.project.value.live.at(16) != null }
        settle()
        assertNotNull("page C shown and still empty", vm.project.value.live.at(32))
    }

    /** « Coup » tried on a loop, then « Boucle » again: the loop is as before. */
    @Test
    fun aLoopTriedAsAHitKeepsItsLength() {
        val vm = live(pads = arrayOf(0 to LiveClip("a.wav", "Boucle", 8, bpm = 124.0)))
        vm.padLive.setMode(0, com.pocketstudio.model.PadMode.SHOT)
        vm.padLive.setMode(0, com.pocketstudio.model.PadMode.LOOP)
        assertEquals("beats", 8, vm.project.value.live.at(0)?.beats)
    }

    /** A pack that could not be made is told, not only written in the log. */
    @Test
    fun aPackThatFailsIsSaid() {
        val vm = live()
        vm.padLive.makerForTest = PackMaker { _, _, _ -> error("no space left") }
        vm.padLive.loadPack("fete") { emptyMap() }
        settle()
        assertEquals("ended", null, vm.padLive.busy.value)
        assertNotNull("something said on the screen", vm.padLive.played.message.value)
    }

    /** The name wiped letter by letter: the pad keeps the name it had. */
    @Test
    fun aNameWipedLetterByLetterStays() {
        val vm = live(pads = arrayOf(0 to LiveClip("a.wav", "Kick", 1, oneShot = true)))
        listOf("Kic", "Ki", "K", "").forEach { vm.padLive.rename(0, it) }
        assertEquals("Kick", vm.project.value.live.at(0)?.name)
    }
}
