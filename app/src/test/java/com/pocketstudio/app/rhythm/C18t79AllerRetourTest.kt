package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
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

/** C18T-79 (from CHERCHE-18, zone « rythme »). */
@RunWith(RobolectricTestRunner::class)
class C18t79AllerRetourTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() = CurrentProject.set(app, RhythmViewModel.PROJECT_ID)

    private fun open(p: Project): RhythmViewModel {
        val id = "c18r-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 40_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
        return vm
    }

    private val minor = Scale.values().first { it != Scale.Off }

    /** The empty 303's base after the keys [roots] chosen one after the other. */
    private fun baseAfter(vararg roots: Int): Int {
        val vm = open(Project())
        assertTrue("the 303 is empty", vm.project.value.acid.steps.none { it.gate })
        roots.forEach { vm.setHarmony(Harmony(it, minor)) }
        return vm.project.value.acid.root
    }

    @Test
    fun aKeyTriedAndSetBackLeavesTheEmpty303InItsOctave() = assertEquals(baseAfter(0), baseAfter(0, 6, 0))

    @Test
    fun theKeysTriedInARowLeaveTheEmpty303InItsOctave() = assertEquals(baseAfter(0), baseAfter(*(0..11).toList().toIntArray(), 0))

    /** Control: a near key and back. */
    @Test
    fun control_aNearKeyAndBack() = assertEquals(baseAfter(0), baseAfter(0, 2, 0))
}
