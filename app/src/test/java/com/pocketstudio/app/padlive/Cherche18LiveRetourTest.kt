package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LiveFxSettings
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/** CHERCHE-18, zone live: ↶ right after a take or a tempo set by a sound, and « Tout couper » during a « Montée ». */
@RunWith(RobolectricTestRunner::class)
class Cherche18LiveRetourTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Silent : CommandSink {
        private var next = 1L
        @Volatile var clock = -1
        @Volatile var mark = -1
        override fun sceneSwaps(): Int = 0
        override fun transportStep(): Int = clock
        override fun transportPosition(): Double = clock.toDouble()
        override fun songMarkStep(): Int = mark
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private var vmUnderTest: RhythmViewModel? = null

    @After
    fun noEngine() {
        vmUnderTest?.let {
            it.livePadsSoundingForTest = emptySet()
            it.stop()
        }
        ClosingSaves.awaitIdleBlocking(15_000)
        shadowOf(Looper.getMainLooper()).idle()
        NativeEngine.sink = null
    }

    private fun settle(done: () -> Boolean) {
        val until = System.currentTimeMillis() + 15_000
        while (System.currentTimeMillis() < until && !done()) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(20)
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun shape(p: Project) = Triple(p.audioTracks.map { it.name to it.clip?.file }, p.song.size, p.live.all.map { it?.name })

    private fun hasPads(p: Project) = p.audioTracks.any { it.name == "Pads live" }

    private class Taken(val vm: RhythmViewModel, val before: Triple<*, *, *>)

    /** A take with pads, just ended by its button: its audio track is still being written. */
    private fun takeJustEnded(): Taken {
        File(app.filesDir, "projects").deleteRecursively()
        val sink = Silent()
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app).also { it.playingForTest = true }
        vmUnderTest = vm
        vm.playingForTest = false
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(2, 4)
        vm.selectScene(0)
        listOf(0, 1).forEach(vm::addSongPart)
        val rate = 48_000
        val tone = FloatArray(rate) { i -> 0.5f * kotlin.math.sin(2.0 * Math.PI * 220.0 * i / rate).toFloat() }
        listOf(0, 1).forEach { pad ->
            val (sample, prepared) = vm.padSamples.add(Pcm(tone, 1, rate), "Son $pad")
            vm.padSamples.register(prepared)
            vm.session.edit { it.copy(live = it.live.with(pad, LiveClip(sample.file, "Son $pad", beats = 4))) }
        }
        shadowOf(Looper.getMainLooper()).idle()
        val before = shape(vm.project.value)
        val depth = vm.session.undoDepth

        vm.togglePlay()
        sink.clock = 5
        vm.togglePerformance()
        sink.clock = 16
        sink.mark = 16
        vm.tickPerformance()
        assertTrue(vm.take.value is TakeUi.Recording)
        // Many taps, two pads (each starts on the next bar line): pad 0 plays twice, pad 1 once, all in the same take.
        listOf(17 to 0, 18 to 1, 40 to 0, 50 to 0).forEach { (at, pad) ->
            sink.clock = at
            vm.toggleLive(pad)
        }
        sink.clock = 80
        vm.togglePerformance()
        assertTrue("ended: ${vm.take.value}", vm.take.value is TakeUi.Done)
        assertFalse("the pads' track is still being written", hasPads(vm.project.value))
        return Taken(vm, before)
    }

    /** The reference: ↶ once the track is written, then ↷. */
    @Test
    fun undoOnceTheTrackIsWrittenTakesAllAway() {
        val t = takeJustEnded()
        settle { hasPads(t.vm.project.value) }
        assertTrue("written", hasPads(t.vm.project.value))
        t.vm.undo()
        settle { !hasPads(t.vm.project.value) }
        assertEquals(t.before, shape(t.vm.project.value))
        assertTrue("↷", t.vm.session.canRedo.value)
    }

    @Test
    fun undoWhileTheTrackIsWrittenTakesAllAwayToo() {
        val t = takeJustEnded()
        t.vm.undo()
        assertEquals("undone at once", t.before, shape(t.vm.project.value))
        // The writing ends (it takes well under a second here).
        var idle = 0
        settle { if (t.vm.sampleTask.value == null) idle++ else idle = 0; hasPads(t.vm.project.value) || idle > 100 }
        assertFalse("the undone take's pads come back on a track (↷ possible: ${t.vm.session.canRedo.value})", hasPads(t.vm.project.value))
        assertTrue("↷ gives the take back", t.vm.session.canRedo.value)
    }

    @Test
    fun aTakeUndoneIsNoLongerSaidWritten() {
        val t = takeJustEnded()
        settle { hasPads(t.vm.project.value) }
        t.vm.undo()
        settle { !hasPads(t.vm.project.value) }
        assertFalse("the screen still says the take is kept: ${t.vm.take.value}", t.vm.take.value is TakeUi.Done)
    }

    private fun tempoSetBySound(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Silent()
        // An empty project: nothing in it has a tempo yet.
        ProjectStore(File(app.filesDir, "projects")).save("vide", Project(name = "Vide").sanitized())
        CurrentProject.set(app, "vide")
        val vm = RhythmViewModel(app)
        vmUnderTest = vm
        val tone = Pcm(FloatArray((8 * 60.0 / 113 * 48_000).toInt()) { i -> 0.3f * kotlin.math.sin(2.0 * Math.PI * 220.0 * i / 48_000).toFloat() }, 1, 48_000)
        assertTrue(vm.placeOnLivePad(0, tone, "Boucle", known = 113.0))
        settle { vm.tempoSet.value != null }
        assertEquals(113.0, vm.project.value.tempoBpm, 0.0)
        assertNotNull(vm.tempoSet.value)
        return vm
    }

    @Test
    fun theTempoBannerGoesWithTheSoundUndone() {
        val vm = tempoSetBySound()
        vm.undo()
        shadowOf(Looper.getMainLooper()).idle()
        assertNull("the sound", vm.project.value.live.clips[0])
        assertEquals("the tempo", 120.0, vm.project.value.tempoBpm, 0.0)
        assertNull("the banner still says the tempo is set by it", vm.tempoSet.value)
    }

    @Test
    fun cutEverythingAlsoCutsTheRiserWhenPadsPlayAlone() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vmUnderTest = vm
        vm.liveCommandsForTest = mutableListOf()
        vm.livePadsSoundingForTest = setOf(0)
        vm.liveRiser()
        val riser = vm.liveCommandsForTest!!.last().split(' ')[1]
        vm.liveCommandsForTest!!.clear()
        vm.cutEverything()
        // Any way to cut it will do: every effect put back, or the Montée alone.
        val cut = vm.liveCommandsForTest!!.any { it.startsWith("perf ${LiveFxSettings.ENGINE_RESET_ALL} ") || it == "perf $riser 0.0" }
        assertTrue("the Montée goes on: ${vm.liveCommandsForTest}", cut)
    }
}
