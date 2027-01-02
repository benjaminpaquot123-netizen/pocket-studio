package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** S-61-3: « Un mouvement de bouton très bref s'annule en un seul appui. » */
@RunWith(RobolectricTestRunner::class)
class P25GesteCourtTest {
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

    /** ● on the curves while the song plays. */
    private fun armed(): RhythmViewModel {
        val vm = open(Project(tempoBpm = 100.0, drums = DrumPattern().toggle(0, 0)))
        vm.togglePlay()
        pass(20)
        vm.toggleAutomationRecord()
        pass(800)
        return vm
    }

    private fun pan(vm: RhythmViewModel) = vm.project.value.mixer.channels[2].pan

    /** One single move of the knob makes its curve: one touch of ↶ takes it all back, one of ↷ brings it all again. */
    @Test
    fun aVeryShortMoveIsUndoneInOneTouch() {
        val vm = armed()
        val before = vm.project.value
        vm.setChannelPan(2, 0.4f)
        val after = vm.project.value
        assertEquals(1, after.automation.size)
        vm.undo()
        assertEquals("one touch of ↶", 0f to 0, pan(vm) to vm.project.value.automation.size)
        assertEquals(before, vm.project.value)
        vm.redo()
        assertEquals("one touch of ↷", after, vm.project.value)
        vm.stop()
        pass(500)
    }

    /** The XY pad moves two settings with one finger: both curves go in one touch of ↶, and come back in one of ↷. */
    @Test
    fun aVeryShortTouchOfTheXyPadIsUndoneInOneTouch() {
        val vm = armed()
        val before = vm.project.value
        vm.setMacroPair(2, Macros.DIRT, 0.7f, Macros.COLOR, 0.2f)
        val after = vm.project.value
        assertEquals(2, after.automation.size)
        vm.undo()
        assertEquals("one touch of ↶", 0, vm.project.value.automation.size)
        assertEquals(before, vm.project.value)
        vm.redo()
        assertEquals("one touch of ↷", after, vm.project.value)
        vm.stop()
        pass(500)
    }

    /** A step made before the gesture stays. */
    @Test
    fun theStepBeforeTheGestureStays() {
        val vm = armed()
        vm.toggleHit(1, 4)
        pass(800)
        val before = vm.project.value
        listOf(0.1f, 0.3f).forEach { vm.setChannelPan(2, it) }
        vm.undo()
        assertEquals(before, vm.project.value)
        vm.undo()
        assertEquals(0f, pan(vm))
        assertNotEquals(before, vm.project.value)
        vm.stop()
        pass(500)
    }

    /** The song goes on to its next part, the screen with it: the gesture made in the part before still comes back in one touch. */
    @Test
    fun aGestureIsUndoneInOneTouchOnceTheSongWentOnToItsNextPart() {
        val vm = armed()
        val other = 1
        vm.session.showQuietly { it.switchScene(other).switchScene(0) }
        val before = vm.project.value
        vm.setChannelPan(2, 0.4f)
        val after = vm.project.value
        assertEquals(1, after.automation.size)
        vm.session.showQuietly { it.switchScene(other) }
        vm.undo()
        assertEquals("one touch of ↶", 0f to 0, pan(vm) to vm.project.value.automation.size)
        assertEquals(before, vm.project.value.switchScene(0))
        vm.session.showQuietly { it.switchScene(other) }
        vm.redo()
        assertEquals("one touch of ↷", 0.4f to 1, pan(vm) to vm.project.value.automation.size)
        assertEquals(after, vm.project.value.switchScene(0))
        vm.stop()
        pass(500)
    }
}
