package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLiveSet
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

/** CHERCHE-18, zone live: the ready-to-play pads through Annuler, and a pack loaded while a pad sounds. */
@RunWith(RobolectricTestRunner::class)
class Cherche18LivePretsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private var last: RhythmViewModel? = null

    /** In the engine's place: renders as many frames as asked, keeps each sound's real length. */
    private class Sink : CommandSink {
        private val lengths = ArrayList<Long>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long {
            lengths += (data.size / channels).toLong()
            return lengths.size.toLong()
        }
        @Synchronized override fun sampleFrames(handle: Long): Long = lengths[handle.toInt() - 1]
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = 1L
        override fun exportCreatePreview(): Long = 1L
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray =
            FloatArray(((frames + tailFrames) * 2).toInt()) { 0.1f * kotlin.math.sin(it * 0.05f) }
        override fun exportDestroy(target: Long) = Unit
    }

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Sink()
    }

    @After
    fun quiet() {
        last?.stop()
        ClosingSaves.awaitIdleBlocking(15_000)
        shadowOf(Looper.getMainLooper()).idle()
        NativeEngine.sink = null
    }

    private fun vm() = RhythmViewModel(app).also { it.livePadsSoundingForTest = emptySet(); last = it }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    /** The tempo changed, the live pads opened (they fill by themselves), Annuler: the tempo goes back, the pads stay. */
    @Test
    fun undoingAnOlderChangeKeepsTheReadyPads() {
        val vm = vm()
        val tempo = vm.project.value.tempoBpm
        vm.setTempo(tempo + 7)
        vm.fillLiveStarter(SoundLibraryViewModel(app)::liveStarter)
        waitFor("the pads filled") { vm.project.value.live.at(0) != null }
        vm.undo()
        assertEquals("undone", tempo, vm.project.value.tempoBpm, 0.001)
        assertNotNull("the ready pads stay", vm.project.value.live.at(0))
    }

    /** Witness: a change made once the pads are there, undone, leaves them. */
    @Test
    fun undoingAChangeMadeAfterThemKeepsTheReadyPads() {
        val vm = vm()
        vm.fillLiveStarter(SoundLibraryViewModel(app)::liveStarter)
        waitFor("the pads filled") { vm.project.value.live.at(0) != null }
        vm.setTempo(vm.project.value.tempoBpm + 7)
        vm.undo()
        assertNotNull(vm.project.value.live.at(0))
    }

    /** What is touched on the first pad ([was]) when a pack takes its place while it sounds. */
    private fun touchedByAPack(was: LiveClip): List<Int> {
        val vm = vm()
        vm.session.edit { it.copy(live = LivePads().withAt(0, was), padLive = PadLiveSet(home = true)) }
        val sent = ArrayList<Int>()
        vm.padLive.toggleForTest = { sent += it }
        vm.padLive.makerForTest = PackMaker { _, bpm, _ ->
            listOf(PackSound(0, Pcm(FloatArray(96_000) { 0.2f }, 1, 48_000), "Batterie") { file -> LiveClip(file, "Batterie", 4, bpm = bpm) })
        }
        vm.livePadsSoundingForTest = setOf(0)
        vm.padLive.loadPack("techno") { emptyMap() }
        waitFor("the pack") { vm.project.value.live.at(0)?.name == "Batterie" }
        return sent
    }

    /** A « Coup » still ringing is not hit again: hit, it waits its turn, and the pack's loop takes it and goes round. */
    @Test
    fun aPackLoadedWhileACoupRingsDoesNotStartItsSound() = assertEquals(emptyList<Int>(), touchedByAPack(LiveClip("c.wav", "Clap", 1, oneShot = true)))

    /** Witness: a loop that plays is touched, which stops it. */
    @Test
    fun aPackLoadedWhileALoopPlaysStopsIt() = assertEquals(listOf(0), touchedByAPack(LiveClip("b.wav", "Basse", 4)))
}
