package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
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

/** CHERCHE-18, zone « rythme »: a volume recorded in the middle of the song leaves the bars before it as heard. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeGesteTest {
    @get:Rule
    val pristine = BenchPristineRule()
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun recorded(): Pair<Float, List<Float>> {
        NativeEngine.sink = BenchEngine()
        val id = "geste-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(name = id, song = List(3) { SongPart(0) }, tempoBpm = 100.0))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 10_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            pass(20); Thread.sleep(5)
        }
        vm.engineStarted()
        val heard = vm.project.value.mixer.channels[0].volume
        vm.toggleSong()
        pass(20)
        vm.toggleAutomationRecord()
        pass(3_000)  // the song's second bar
        vm.setChannelVolume(0, 0.3f)
        return heard to vm.project.value.automation.single().songCurve(3)
    }

    @Test
    fun control_theBarOfTheGestureTakesIt() = assertEquals(0.3f, recorded().second[1], 0.001f)

    @Test
    fun theBarBeforeTheGestureKeepsItsVolume() {
        val (heard, curve) = recorded()
        assertEquals("bar 1, before the gesture: $curve", heard, curve[0], 0.001f)
    }
}
