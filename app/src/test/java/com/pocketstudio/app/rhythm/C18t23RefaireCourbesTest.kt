package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.AutoTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-23: replays of CHERCHE-18. */
@RunWith(RobolectricTestRunner::class)
class C18t23RefaireCourbesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true }
    }

    @Test
    fun redoingAnAcidTakeKeepsTheCurvesDrawnSince() {
        val vm = vm()
        vm.recordTake(TakeSource.ACID)
        vm.recordGesture(AutoTarget.acid(0), 0.5f, 0, -1)
        vm.recordTake(TakeSource.ACID)
        assertEquals("the take wrote moves", true, vm.noteTake.value?.moves)
        // The card is still there; a volume curve is drawn on another track.
        val volume = AutoTarget(AutoTarget.VOLUME, 0)
        vm.addAutomation(volume)
        vm.setAutomationPoint(vm.project.value.automation.indexOfFirst { it.target == volume }, 4, 0.3f)
        vm.redoTake()
        assertTrue("the curve drawn after the take went with it", vm.project.value.automation.any { it.target == volume })
    }

    /** Control: what the take itself wrote does go, the curve drawn since or not. */
    @Test
    fun redoingAnAcidTakeTakesItsOwnMovesAway() {
        for (drawn in listOf(false, true)) {
            val vm = vm()
            val cutoff = AutoTarget.acid(0)
            val before = vm.project.value.automation.firstOrNull { it.target == cutoff }
            vm.recordTake(TakeSource.ACID)
            vm.recordGesture(cutoff, 0.5f, 0, -1)
            vm.recordTake(TakeSource.ACID)
            if (drawn) vm.setAutomationPoint(vm.project.value.automation.indexOfFirst { it.target == cutoff }, 9, 0.3f)
            vm.recordingStoppedValues(cutoff).let { assertTrue("written: $it", 0.5f in it) }
            vm.redoTake()
            val left = vm.recordingStoppedValues(cutoff)
            assertTrue("the take's move is left (drawn since: $drawn): $left", 0.5f !in left)
            assertEquals("the point drawn since", drawn, 0.3f in left)
            if (!drawn) assertEquals(before, vm.project.value.automation.firstOrNull { it.target == cutoff })
        }
    }

    private fun RhythmViewModel.recordingStoppedValues(target: AutoTarget): List<Float> =
        project.value.automation.filter { it.target == target }.flatMap { it.values + it.sceneValues.values.flatten() }.filterNotNull()
}
