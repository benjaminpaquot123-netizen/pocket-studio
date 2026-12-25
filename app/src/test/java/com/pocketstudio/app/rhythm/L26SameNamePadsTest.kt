package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * L26 AC-6 (tour-14-compo-acidcore, gêne 6): a library sound named like another pad (« Kick 2 » put on pad 5
 * while pad 1 is « Kick 2 ») made two pads with one name. The new pad gets a name of its own.
 */
@RunWith(RobolectricTestRunner::class)
class L26SameNamePadsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    @After
    fun end() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun opened(): RhythmViewModel {
        NativeEngine.sink = BenchEngine()
        val id = "l26-names-" + System.nanoTime()
        store.save(id, Project(name = "Noms"))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        until("never opened") { vm.project.value.name == "Noms" }
        return vm
    }

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { what }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    private fun hit() = Pcm(FloatArray(4_800) { if (it < 2_400) 0.5f else 0f }, 1, 48_000)

    @Test
    fun aSoundNamedLikeAnotherPadGetsADistinctName() {
        val vm = opened()
        val first = padName(vm.project.value, 0)
        vm.selectPad(4)
        assertTrue(vm.placeOnPad(hit(), first, oneShot = true))
        until("never on the pad") { vm.project.value.drums.lanes[4].sample != null }
        val shown = padName(vm.project.value, 4)
        assertNotEquals("two pads, one name", first, shown)
        assertTrue("the chosen sound's name stays readable: $shown", shown.startsWith(first))
        assertEquals("pad 1 keeps its name", first, padName(vm.project.value, 0))
    }

    @Test
    fun aSoundWithAFreeNameKeepsItExactly() {
        val vm = opened()
        vm.selectPad(4)
        assertTrue(vm.placeOnPad(hit(), "Clap de cuisine", oneShot = true))
        until("never on the pad") { vm.project.value.drums.lanes[4].sample != null }
        assertEquals("Clap de cuisine", padName(vm.project.value, 4))
    }
}
