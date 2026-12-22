package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Project
import com.pocketstudio.model.sceneSteps
import java.io.File
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** CHERCHE-18, zone « rythme »: a new empty part and the 303's « Longueur » in 3/4. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeValseTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private lateinit var vm: RhythmViewModel

    @Before
    fun open() {
        NativeEngine.sink = null
        File(app.filesDir, "projects").deleteRecursively()
        ProjectStore(File(app.filesDir, "projects")).save("c18-valse", Project().sanitized())
        CurrentProject.set(app, "c18-valse")
        vm = RhythmViewModel(app)
        idle()
    }

    @After
    fun end() {
        NativeEngine.sink = null
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))

    private val p get() = vm.project.value

    /** « Nouvelle partie » made and shown: its bars are the song's. */
    private fun newPart(beats: Int): Int {
        vm.setBeatsPerBar(beats); idle()
        vm.toggleHitAtStart()
        vm.newScene(); idle()
        assertEquals("control: a second part is shown", 1, p.scene)
        return p.sceneSteps(1)
    }

    private fun RhythmViewModel.toggleHitAtStart() {
        toggleHit(0, 0); idle()
    }

    @Test
    fun aNewPartInThreeFourLastsOneBar() = assertEquals(12, newPart(3))

    @Test
    fun control_aNewPartInFourFourLastsOneBar() = assertEquals(16, newPart(4))

    /** « Longueur », « 1 mesure » of the 303. */
    private fun oneBar(beats: Int) {
        vm.setBeatsPerBar(beats); idle()
        assertEquals("control: the line is one bar already", p.stepsPerBar, p.acid.length)
        vm.setAcidBars(1); idle()
        assertEquals("« 1 mesure »", p.stepsPerBar, p.acid.length)
    }

    @Test
    fun theLinesOneBarIsABarOfThreeFour() = oneBar(3)

    @Test
    fun theLinesOneBarIsABarOfFiveFour() = oneBar(5)

    @Test
    fun control_theLinesOneBarInFourFour() = oneBar(4)
}
