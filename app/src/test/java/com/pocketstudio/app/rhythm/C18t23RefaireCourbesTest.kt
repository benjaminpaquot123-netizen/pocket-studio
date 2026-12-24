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
}
