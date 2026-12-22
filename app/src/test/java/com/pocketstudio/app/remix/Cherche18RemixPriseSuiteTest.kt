package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.AutoTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone remix (red tests, nothing repaired): where a take writes, and what « Refaire » takes away. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixPriseSuiteTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true }
    }

    @Test
    fun aHitRecordedOnAPadWithItsOwnLoopIsHeard() {
        val vm = vm()
        vm.clearScene()
        vm.selectPad(0)
        vm.setPadLength(12)
        assertEquals(16, vm.project.value.drums.steps)
        vm.recordTake(TakeSource.PADS)
        vm.recordPositionForTest = 13.0
        vm.midiNote(9, 36, 0.8f, true)
        vm.recordTake(TakeSource.PADS)
        val hits = vm.project.value.drums.lanes[0].hits.keys
        assertEquals("one hit written", 1, hits.size)
        assertTrue("the hit is on step ${hits.first() + 1} of a pad that loops over 12: never played", hits.first() < 12)
    }

    @Test
    fun aHitRecordedOnThePadsSecondRoundIsWrittenWhereItWasStruck() {
        val vm = vm()
        vm.clearScene()
        vm.selectPad(0)
        vm.setPadLength(12)
        vm.recordTake(TakeSource.PADS)
        vm.recordPositionForTest = 17.0
        vm.midiNote(9, 36, 0.8f, true)
        vm.recordTake(TakeSource.PADS)
        assertEquals("struck on step 6 of the pad's second round of 12", setOf(5), vm.project.value.drums.lanes[0].hits.keys)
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
