package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Remix
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.slotLoopSteps
import java.io.File
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** P-47, S-03-1: a Remix cell of before, cut in three, its beats not written down: its ring and a take follow its sound. */
@RunWith(RobolectricTestRunner::class)
class P47VieilleCaseTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() { NativeEngine.sink = null }

    /** The bench's engine, its sounds lasting [frames] (they last a second each there). */
    private class Lasting(private val frames: Long, bench: BenchEngine = BenchEngine()) : CommandSink by bench {
        override fun sampleFrames(handle: Long): Long = frames
    }

    private fun idle() { repeat(20) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20)); Thread.sleep(3) } }

    /** A project in three, whose cell holds two bars of [seconds] at 120 BPM. */
    private fun open(seconds: Int): RhythmViewModel {
        NativeEngine.sink = Lasting(seconds * 48_000L)
        val id = "vieille-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        val drums = DrumPattern(steps = 12).toggle(0, 0)
        store.save(id, Project(
            name = id, tempoBpm = 120.0, beatsPerBar = 3, drums = drums, scenes = listOf(Scene("A", drums)), scene = 0,
            remix = Remix("s", "Chanson", cells = listOf(RemixCell(0, "case.wav", "Voix", bars = 2, bpm = 120.0))),
        ).sanitized())
        FloatWav.write(File(File(store.folder(id), "samples").apply { mkdirs() }, "case.wav"), Pcm(FloatArray(seconds * 48_000) { 0.1f }, 1, 48_000))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val end = System.currentTimeMillis() + 25_000
        while (vm.project.value.name != id || vm.padSamples.native("case.wav") == null) {
            assertTrue("never opened", System.currentTimeMillis() < end)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20)); Thread.sleep(3)
        }
        vm.engineStarted()  // as the phone does once its audio is open
        idle()
        return vm
    }

    @Test
    fun aCellCutInThreeTurnsOnSixBeats() {
        val vm = open(seconds = 3)
        assertEquals(24, vm.project.value.slotLoopSteps(SongPart.REMIX, 0))
        assertFalse("nothing to undo", vm.session.canUndo.value)
    }

    /** Four beats are what a cell without them means: nothing is added to the project. */
    @Test
    fun aCellCutInFourIsLeftAsItWas() = assertEquals(0, open(seconds = 4).project.value.remix.cells.single().beats)

    @Test
    fun control_aCellCutInFourStaysOnEightBeats() = assertEquals(32, open(seconds = 4).project.value.slotLoopSteps(SongPart.REMIX, 0))
}
