package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.EffectType
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone « rythme »: « Filtre (balayage) » added, then its curve removed. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeCourbeFiltreTest {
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
}
