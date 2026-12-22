package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone live: the page shown through Annuler, and the ready-to-play pads at a very fast or slow tempo. */
@RunWith(RobolectricTestRunner::class)
class Cherche18LivePageTest {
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

    /** A setting changed on page A, page C shown, Annuler: the setting goes back, page C stays. */
    @Test
    fun undoingAnOlderChangeKeepsThePageShown() {
        val vm = vm()
        val tempo = vm.project.value.tempoBpm
        vm.setTempo(tempo + 7)
        vm.padLive.setPage(2)
        vm.undo()
        assertEquals("undone", tempo, vm.project.value.tempoBpm, 0.001)
        assertEquals("page C stays", 2, vm.project.value.padLive.page)
    }

    /** Witness: the page chosen before the change stays. */
    @Test
    fun undoingAChangeMadeOnThePageShownKeepsIt() {
        val vm = vm()
        vm.padLive.setPage(2)
        vm.setTempo(vm.project.value.tempoBpm + 7)
        vm.undo()
        assertEquals(2, vm.project.value.padLive.page)
    }

    /** The kick loop of « Pads prêts à jouer » made in a song at [bpm]: the seconds it lasts, and the seconds its beats take. */
    private fun kickLoop(bpm: Double): Pair<Double, Double> {
        val vm = vm()
        val library = SoundLibraryViewModel(app)
        vm.setTempo(bpm)
        vm.fillLiveStarter(library::liveStarter)
        val until = System.currentTimeMillis() + 20_000
        while (vm.project.value.live.at(0) == null) {
            assertTrue("never filled", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
        val clip: LiveClip = vm.project.value.live.at(0)!!
        assertTrue("a loop that follows the tempo", clip.follows)
        val made = vm.padSamples.native(clip.file)!!.frames / 48_000.0
        return made to clip.beats * 60.0 / clip.bpm
    }

    @Test
    fun theReadyLoopsLastTheirBeatsInAVeryFastSong() = kickLoop(240.0).let { (made, beats) -> assertEquals("seconds", beats, made, 0.01) }

    @Test
    fun theReadyLoopsLastTheirBeatsInAVerySlowSong() = kickLoop(45.0).let { (made, beats) -> assertEquals("seconds", beats, made, 0.01) }

    /** Witness: at an everyday tempo they do. */
    @Test
    fun theReadyLoopsLastTheirBeatsAtAnEverydayTempo() = kickLoop(140.0).let { (made, beats) -> assertEquals("seconds", beats, made, 0.01) }
}
