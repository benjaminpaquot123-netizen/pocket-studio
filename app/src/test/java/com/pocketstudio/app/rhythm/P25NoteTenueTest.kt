package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18-remix-101: « La note que je tiens quand j'arrête la musique garde sa vraie longueur. » */
@RunWith(RobolectricTestRunner::class)
class P25NoteTenueTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun open(p: Project): RhythmViewModel {
        val id = "p25-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 40_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
        vm.engineStarted()
        return vm
    }

    /** A key held for a second (8 steps at 120) as ■ is touched. */
    @Test
    fun aKeyHeldAsTheMusicStopsKeepsItsLength() {
        val vm = open(Project(tempoBpm = 120.0, drums = DrumPattern(steps = 32).toggle(0, 0), synthNotes = NoteClip(steps = 32)))
        vm.togglePlay()
        pass(300)
        vm.toggleRecord(notes = true)
        pass(100)
        vm.synthNoteOn(60, 0.8f)
        pass(1_000)
        vm.togglePlay()
        pass(50)
        vm.synthNoteOff(60)
        pass(200)
        assertFalse("witness: stopped", vm.transport.value.playing)
        val steps = vm.project.value.synthNotes.notes.single().length.toDouble() / NoteClip.TICKS_PER_STEP
        assertEquals(8.0, steps, 1.0)
    }
}
