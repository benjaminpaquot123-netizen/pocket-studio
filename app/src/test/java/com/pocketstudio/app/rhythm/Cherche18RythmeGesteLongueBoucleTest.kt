package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.DrumPattern
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** C18-rythme: a gesture recorded on a song curve while the drums are past their 128th step (a loop of 16 bars). */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeGesteLongueBoucleTest {
    private fun written(bar: Int): Float? {
        val vm = RhythmViewModel(ApplicationProvider.getApplicationContext<Application>())
        val target = AutoTarget.masterVolume()
        vm.addAutomation(target)
        val index = vm.project.value.automation.indexOfFirst { it.target == target }
        vm.setAutomationMode(index, AutomationLane.SONG)
        val step = bar * vm.project.value.stepsPerBar
        assertEquals("a loop of 16 bars holds this step", true, step < DrumPattern.MAX_STEPS)
        vm.recordGesture(target, 0.7f, step = step, songStep = step)
        return vm.project.value.automation[index].songValues.getOrNull(bar)
    }

    @Test
    fun control_aGestureInTheFirstEightBarsIsWritten() = assertEquals(0.7f, written(6) ?: -1f, 1e-6f)

    @Test
    fun aGesturePastTheEighthBarIsWrittenToo() = assertEquals(0.7f, written(9) ?: -1f, 1e-6f)
}
