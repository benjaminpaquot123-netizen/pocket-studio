package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.allScenes
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-23: replays of CHERCHE-18. */
@RunWith(RobolectricTestRunner::class)
class C18t23PriseDeplaceeTest {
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

    /** Brick A dropped in place of B: the take is looked for where A went, « Refaire » leaves nothing of it. */
    @Test
    fun redoingATakeWhoseBrickReplacedAnotherTouchesOnlyIt() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.playingForTest = true }
        vm.clearScene()
        vm.toggleHit(3, 2)
        vm.recordTake(TakeSource.PADS)
        vm.recordPositionForTest = 4.0
        vm.midiNote(9, 36, 0.8f, true)
        vm.recordTake(TakeSource.PADS)
        vm.moveScene(0, 1, replace = true)
        fun hits() = vm.project.value.allScenes.map { s -> s.drums.lanes.sumOf { it.hits.size } }
        val before = hits()
        vm.redoTake()
        val after = hits()
        assertEquals("one hit less in all: $before then $after", before.sum() - 1, after.sum())
        assertEquals("the hit there before the take", true, vm.project.value.allScenes.any { 2 in it.drums.lanes[3].hits && it.drums.lanes[0].hits.isEmpty() })
    }
}
