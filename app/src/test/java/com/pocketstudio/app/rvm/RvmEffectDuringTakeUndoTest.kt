package com.pocketstudio.app.rvm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.insertsOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * REV-117 (« à vérifier »): « Annuler » after a Live take takes the take back, and an effect put on
 * a strip during the take stays: both are not lost in one undo step.
 */
@RunWith(RobolectricTestRunner::class)
class RvmEffectDuringTakeUndoTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun undoingTheTakeKeepsTheEffectChosenMeanwhile() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(2, 4)
        vm.selectScene(0)
        listOf(0, 1).forEach(vm::addSongPart)
        val songBefore = vm.project.value.song
        vm.togglePlay()
        vm.takeClockForTest = 5
        vm.togglePerformance()
        vm.takeClockForTest = 16
        vm.tickPerformance()
        assertTrue(vm.take.value is TakeUi.Recording)
        vm.launchPad(SongPart.DRUMS, 1)
        vm.liveLaunchedForTest(LiveSlots.DRUMS, 1, 32)
        // An effect put on the first strip during the take.
        vm.setInsertType(0, 0, EffectType.EQ)
        vm.takeClockForTest = 48
        vm.togglePerformance()
        assertTrue(vm.take.value is TakeUi.Done)
        assertTrue("the take was written", vm.project.value.song != songBefore)
        vm.undo()
        assertEquals("« Annuler » takes the take back", songBefore, vm.project.value.song)
        assertEquals("the effect chosen during the take stays", EffectType.EQ, vm.project.value.insertsOf(0)[0].effect)
    }
}
