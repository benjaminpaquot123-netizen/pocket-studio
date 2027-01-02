package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.EffectType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-86: « Filtre (balayage) » added, then its curve removed. */
@RunWith(RobolectricTestRunner::class)
class C18t86CourbeFiltreTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app)
    }

    private fun RhythmViewModel.effects() = project.value.mixer.channels[0].inserts.map { it.effect }

    /** The sweep brought its own filter (closed low-pass): the curve gone, the track is not left muffled. */
    @Test
    fun theSweepRemovedTakesItsFilterAway() {
        val vm = vm()
        val before = vm.effects()
        vm.addFilterAutomation(0)
        assertEquals(1, vm.project.value.automation.size)
        vm.removeAutomation(0)
        assertEquals("no curve left", 0, vm.project.value.automation.size)
        assertEquals("nor the filter it brought", before, vm.effects())
    }

    /** Control: a filter the user had put stays when a curve on it is removed. */
    @Test
    fun control_aFilterOfMyOwnStays() {
        val vm = vm()
        vm.setInsertType(0, 0, EffectType.FILTER)
        vm.addAutomation(com.pocketstudio.model.AutoTarget(com.pocketstudio.model.AutoTarget.INSERT_PARAM, 0, 0, 0))
        vm.removeAutomation(0)
        assertEquals(EffectType.FILTER, vm.effects()[0])
    }

    /** The sweep's filter, tuned by hand since: it is the user's now. */
    @Test
    fun aSweepsFilterTunedByHandStays() {
        val vm = vm()
        vm.addFilterAutomation(0)
        val slot = vm.effects().indexOf(EffectType.FILTER)
        vm.setInsertParam(0, slot, 1, 0.77f)
        vm.removeAutomation(0)
        assertEquals(EffectType.FILTER, vm.effects()[slot])
    }

    /** « Annuler » after the removal: the curve and its filter come back together. */
    @Test
    fun annulerGivesTheCurveAndItsFilterBackTogether() {
        val vm = vm()
        vm.addFilterAutomation(0)
        val with = vm.project.value
        vm.removeAutomation(0)
        vm.undo()
        assertEquals(with.automation, vm.project.value.automation)
        assertEquals(with.mixer, vm.project.value.mixer)
    }

    /** Two sweeps on two tracks: each takes its own filter. */
    @Test
    fun twoSweepsEachTakeTheirOwnFilter() {
        val vm = vm()
        vm.addFilterAutomation(0)
        vm.addFilterAutomation(1)
        vm.removeAutomation(0)
        assertTrue("the first one's gone", EffectType.FILTER !in vm.effects())
        assertTrue("the second one's stays", vm.project.value.mixer.channels[1].inserts.any { it.effect == EffectType.FILTER })
        vm.removeAutomation(0)
        assertTrue("then gone too", vm.project.value.mixer.channels[1].inserts.none { it.effect == EffectType.FILTER })
    }

    /** « Montre-moi » on screen when the sweep is removed: « Annuler » gives the project back, never the picture. */
    @Test
    fun aSweepRemovedDuringADemoNeverLeavesThePictureInAnnuler() {
        val vm = vm()
        vm.addFilterAutomation(0)
        val with = vm.project.value
        vm.tutoDemo(with.copy(name = "démonstration"))
        vm.removeAutomation(0)
        vm.undo()
        assertEquals(with.name, vm.project.value.name)
        assertEquals(with.mixer, vm.project.value.mixer)
    }
}
