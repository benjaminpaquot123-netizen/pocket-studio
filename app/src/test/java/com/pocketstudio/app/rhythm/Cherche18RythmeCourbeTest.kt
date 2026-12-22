package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone « rythme »: the curves drawn part by part, looked at in another mode and back. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeCourbeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun lane(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.addAutomation(AutoTarget(AutoTarget.VOLUME, 0))
        vm.setAutomationPoint(0, 2, 0.3f)
        return vm
    }

    private fun RhythmViewModel.value(step: Int) = project.value.automation[0].valuesFor(project.value.scene)[step]

    /** Control: the first time « Par partie » is chosen, each part starts from the loop's curve. */
    @Test
    fun control_theFirstTimeEachPartStartsFromTheLoop() {
        val vm = lane()
        vm.setAutomationMode(0, AutomationLane.PER_SCENE)
        assertEquals(0.3f, vm.value(2))
    }

    private fun thereAndBack(mode: Int) {
        val vm = lane()
        vm.setAutomationMode(0, AutomationLane.PER_SCENE)
        vm.setAutomationPoint(0, 4, 0.7f)
        assertEquals("drawn on the part", 0.7f, vm.value(4))
        vm.setAutomationMode(0, mode)
        vm.setAutomationMode(0, AutomationLane.PER_SCENE)
        assertEquals("still drawn on the part", 0.7f, vm.value(4))
    }

    @Test
    fun theCurvesOfThePartsAreStillThereAfterLookingAtTheSong() = thereAndBack(AutomationLane.SONG)

    @Test
    fun theCurvesOfThePartsAreStillThereAfterLookingAtTheLoop() = thereAndBack(AutomationLane.LOOP)
}
