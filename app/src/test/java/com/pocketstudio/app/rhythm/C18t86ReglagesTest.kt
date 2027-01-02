package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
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
import java.io.File
import java.time.Duration

/** C18T-86: a quick knob or a synth's knob moved while « Enregistrer » is on. */
@RunWith(RobolectricTestRunner::class)
class C18t86ReglagesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        NativeEngine.sink = null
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

    private fun open(p: Project, sink: CommandSink): RhythmViewModel {
        val id = "c18y-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        pass(500)
        return vm
    }

    // --- « Enregistrer » on the Courbes card.

    private fun recorded(target: AutoTarget, gesture: (RhythmViewModel) -> Unit) {
        val vm = open(Project(tempoBpm = 100.0, drums = DrumPattern().toggle(0, 0)), BenchEngine())
        vm.togglePlay()
        pass(20)
        vm.toggleAutomationRecord()
        pass(800)
        gesture(vm)
        val lanes = vm.project.value.automation
        vm.stop()
        pass(500)
        assertEquals("the curve written by the gesture (notice: ${vm.notice.value})", listOf(target), lanes.map { it.target })
    }

    @Test
    fun aQuickKnobTurnedIsRecorded() = recorded(AutoTarget.macro(2, 0)) { it.setMacro(2, 0, 0.7f) }

    @Test
    fun aSynthKnobTurnedIsRecorded() = recorded(AutoTarget.synth(0, 0)) { it.setSynthParam(0, 0.7f) }

    @Test
    fun aPlaitsKnobTurnedIsRecorded() = recorded(AutoTarget.plaits(0, 2)) { it.setPlaitsParam(2, 0.7f) }

    /** Plaits' model takes no curve: said, and nothing written. */
    @Test
    fun aPlaitsModelChosenIsSaidNotToBeRecorded() {
        val vm = open(Project(tempoBpm = 100.0, drums = DrumPattern().toggle(0, 0)), BenchEngine())
        vm.togglePlay()
        pass(20)
        vm.setPlaitsModel(3)
        assertEquals("« Enregistrer » off: nothing to say", null, vm.notice.value)
        vm.toggleAutomationRecord()
        pass(800)
        vm.setPlaitsModel(5)
        val said = vm.notice.value
        vm.stop()
        pass(500)
        assertEquals("Ce réglage ne s'enregistre pas sur une courbe.", said)
        assertTrue(vm.project.value.automation.isEmpty())
    }

    @Test
    fun control_aPanTurnedIsRecorded() = recorded(AutoTarget(AutoTarget.PAN, 2)) { it.setChannelPan(2, 0.4f) }
}
