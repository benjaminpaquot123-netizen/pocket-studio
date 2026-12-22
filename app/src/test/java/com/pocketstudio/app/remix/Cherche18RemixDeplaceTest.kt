package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.allScenes
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone remix (red tests, nothing repaired): the take's card used after its brick was moved. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixDeplaceTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun redoingATakeAfterMovingItsBrickTouchesTheRightBrick() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.playingForTest = true }
        // Brick B: a kick of its own on the first step. Brick A: empty, then a take with a kick there too.
        vm.clearScene()
        vm.selectScene(1)
        vm.clearScene()
        vm.selectPad(0)
        vm.toggleStep(0)
        vm.selectScene(0)
        assertEquals("A is empty", emptySet<Int>(), vm.project.value.allScenes[0].drums.lanes[0].hits.keys)
        assertEquals("B has its kick", setOf(0), vm.project.value.allScenes[1].drums.lanes[0].hits.keys)
        vm.recordTake(TakeSource.PADS)
        vm.recordPositionForTest = 0.0
        vm.midiNote(9, 36, 0.8f, true)
        vm.recordPositionForTest = 4.0
        vm.midiNote(9, 36, 0.8f, true)
        vm.recordTake(TakeSource.PADS)
        assertEquals("the take is in A", setOf(0, 4), vm.project.value.allScenes[0].drums.lanes[0].hits.keys)
        // A is dragged onto B: they swap. The card of the take is still there.
        vm.moveScene(0, 1)
        assertEquals("the take went with its brick", setOf(0, 4), vm.project.value.allScenes[1].drums.lanes[0].hits.keys)
        vm.redoTake()
        assertEquals(
            "B's own kick, then the taken brick emptied of the take",
            listOf(setOf(0), emptySet()),
            listOf(0, 1).map { vm.project.value.allScenes.getOrNull(it)?.drums?.lanes?.get(0)?.hits?.keys.orEmpty() },
        )
    }
}
