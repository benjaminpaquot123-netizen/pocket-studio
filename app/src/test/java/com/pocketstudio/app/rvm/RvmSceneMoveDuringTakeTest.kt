package com.pocketstudio.app.rvm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * REV-114: « Des scènes déplacées pendant une prise restent justes. » The Live take names its
 * launches by scene: a scene moved in the middle would write the take with the wrong music. As
 * for a recording, the move waits for the take's end, and it is said.
 */
@RunWith(RobolectricTestRunner::class)
class RvmSceneMoveDuringTakeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun aSceneMoveWaitsForTheLiveTakesEnd() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(2, 4)
        vm.selectScene(0)
        listOf(0, 1).forEach(vm::addSongPart)
        vm.togglePlay()
        vm.takeClockForTest = 5
        vm.togglePerformance()
        vm.takeClockForTest = 16
        vm.tickPerformance()
        assertTrue(vm.take.value is TakeUi.Recording)
        vm.launchPad(SongPart.DRUMS, 1)
        vm.liveLaunchedForTest(LiveSlots.DRUMS, 1, 32)
        val scenes = vm.project.value.allScenes
        vm.moveScene(1, 3)
        assertEquals("the scenes stay where the take heard them", scenes, vm.project.value.allScenes)
        assertNotNull("and it is said", vm.notice.value)
        vm.takeClockForTest = 48
        vm.togglePerformance()
        assertTrue(vm.take.value is TakeUi.Done)
        // After the take the move is done as usual.
        vm.moveScene(1, 3)
        assertEquals(scenes[1].drums, vm.project.value.allScenes[3].drums)
    }
}
