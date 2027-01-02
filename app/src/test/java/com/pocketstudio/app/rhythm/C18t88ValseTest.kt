package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Project
import java.io.File
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** Lot C18T-88: « 1 mesure » of the 303 is a bar of the song. */
@RunWith(RobolectricTestRunner::class)
class C18t88ValseTest {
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
    fun control_theLinesOneBarInFourFour() = oneBar(4)
}
