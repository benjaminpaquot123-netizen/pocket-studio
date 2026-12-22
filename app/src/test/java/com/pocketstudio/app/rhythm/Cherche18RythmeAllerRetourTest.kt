package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.*
import com.pocketstudio.model.StarterWizard.Role
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: a key and a kit tried, then set back as they were. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeAllerRetourTest {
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

    private fun insertsAfter(vararg kits: String): List<List<EffectType>> {
        val vm = open(Project())
        vm.chooseKit("builtin:3")
        kits.forEach { vm.chooseKit(it) }
        assertEquals(Project.KIT_V3, vm.project.value.kitVersion)
        return vm.project.value.mixer.channels.map { c -> c.inserts.map { it.effect } }
    }

    @Test
    fun theStudioKitBackHasNoEffectOfTheKitTried() = assertEquals(insertsAfter(), insertsAfter("kitdnb:jump_up", "builtin:3"))

    /** Control: the first kit tried, then Studio again. */
    @Test
    fun control_theClassicKitAndBack() = assertEquals(insertsAfter(), insertsAfter("builtin:1", "builtin:3"))

    /** The reverb sent from the snare's strip (no effect on it), after [kit]. */
    private fun snareReverbAfter(kit: String): Float {
        val vm = open(Project())
        val ch = Mixer.padChannel(Role.Snare.lane)
        vm.chooseKit("builtin:3")
        vm.setSend(ch, 0, 0.6f)
        vm.chooseKit(kit)
        return vm.project.value.mixer.channels[ch].sends[0]
    }

    @Test
    fun theDrumAndBassKitKeepsTheReverbSetOnTheSnare() = assertEquals(0.6f, snareReverbAfter("kitdnb:jump_up"), 0.001f)

    /** Control: another built-in kit leaves it alone. */
    @Test
    fun control_theClassicKitKeepsTheReverbSetOnTheSnare() = assertEquals(0.6f, snareReverbAfter("builtin:1"), 0.001f)
}
