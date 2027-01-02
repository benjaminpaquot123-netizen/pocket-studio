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

/** C18-rythme-435: « J'ouvre un projet dont un son manque : un message le dit. » */
@RunWith(RobolectricTestRunner::class)
class P25SonManquantTest {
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

    private fun withSound(file: String?) = Project(drums = DrumPattern().let { d -> d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = file?.let { PadSample(it, "Mon son") }) else l }) })

    private fun settled(vm: RhythmViewModel) {
        val until = System.currentTimeMillis() + 20_000
        while (vm.samplesLoad?.isActive != false && System.currentTimeMillis() < until) { pass(20); Thread.sleep(5) }
        pass(50)
    }

    @Test
    fun aProjectWithoutOneOfItsSoundsSaysSo() {
        val p = withSound("gone-p25.wav")
        assertEquals("witness: the project names its sound", setOf("gone-p25.wav"), p.sampleFiles)
        val vm = open(p)
        settled(vm)
        assertEquals(ProjectOpening.soundsGoneNotice(1), vm.notice.value)
    }

    @Test
    fun control_aProjectWithAllItsSoundsSaysNothing() {
        val vm = open(withSound(null))
        settled(vm)
        assertNull(vm.notice.value)
    }
}
