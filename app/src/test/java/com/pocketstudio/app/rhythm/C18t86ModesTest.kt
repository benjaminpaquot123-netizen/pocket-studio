package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-86: what the Mode Pro leaves behind in the Mode simple. */
@RunWith(RobolectricTestRunner::class)
class C18t86ModesTest {
    @get:Rule
    val pristine = BenchPristineRule()
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        SettingsStore.update(app) { it.copy(simpleMode = false) }
        NativeEngine.sink = null
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun open(p: Project): RhythmViewModel {
        NativeEngine.sink = BenchEngine()
        val id = "modes-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 10_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            pass(20); Thread.sleep(5)
        }
        vm.engineStarted()
        return vm
    }

    /** The drums' fader moved while playing; [armed]: « Enregistrer » of the curves was left on in the Mode Pro. */
    private fun curvesAfterAFader(armed: Boolean, simple: Boolean): Int {
        SettingsStore.update(app) { it.copy(simpleMode = false) }
        val vm = open(Project(tempoBpm = 100.0))
        if (armed) vm.toggleAutomationRecord()
        SettingsStore.update(app) { it.copy(simpleMode = simple) }
        pass(200)
        vm.togglePlay()
        pass(800)
        vm.setChannelVolume(0, 0.3f)
        val curves = vm.project.value.automation.size
        vm.togglePlay()
        pass(50)
        return curves
    }

    @Test
    fun control_theModeProRecordsTheFader() = assertEquals(1, curvesAfterAFader(armed = true, simple = false))

    @Test
    fun control_theModeSimpleRecordsNothingByItself() = assertEquals(0, curvesAfterAFader(armed = false, simple = true))

    @Test
    fun theModeSimpleDoesNotRecordCurvesItCannotShow() = assertEquals(0, curvesAfterAFader(armed = true, simple = true))

    /** The 303's own take writes its knobs as curves in both modes: it goes through the same recording. */
    @Test
    fun the303sTakeStillWritesItsKnobsInModeSimple() {
        SettingsStore.update(app) { it.copy(simpleMode = true) }
        val vm = open(Project(tempoBpm = 100.0))
        pass(200)
        vm.recordTake(com.pocketstudio.app.record.TakeSource.ACID)
        pass(6_000)
        assertEquals("the take is on", com.pocketstudio.app.record.TakeSource.ACID, vm.noteTake.value?.source)
        vm.setAcidSound(0, 0.9f)
        assertTrue("the knob's curve", vm.project.value.automation.any { it.target.kind == com.pocketstudio.model.AutoTarget.ACID })
    }
}
