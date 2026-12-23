package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** CHERCHE-18, zone « rythme »: the undo step of the tempo sheet. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeFeuilleTempoTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A project at 120 whose last gesture is a hit written on an empty step. */
    private fun withAHit(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.session.edit { it.copy(tempoBpm = 120.0) }
        vm.toggleHit(5, 7)
        return vm
    }

    private fun RhythmViewModel.hit() = 7 in project.value.drums.lanes[5].hits

    @Test
    fun aTempoTriedThenPutBackLeavesNothingToUndo() {
        val vm = withAHit()
        assertEquals("control: the hit is there", true, vm.hit())
        vm.beginTempoSheet()
        vm.setSheetTempo(121.0)
        vm.setSheetTempo(120.0)
        vm.undo()
        assertEquals("the undo takes the last gesture that changed something", false, vm.hit())
    }

    @Test
    fun control_aTempoChangedInTheSheetIsOneUndo() {
        val vm = withAHit()
        vm.beginTempoSheet()
        vm.setSheetTempo(121.0)
        vm.setSheetTempo(122.0)
        vm.undo()
        assertEquals(120.0, vm.project.value.tempoBpm, 0.0)
        assertEquals(true, vm.hit())
        vm.undo()
        assertEquals(false, vm.hit())
    }
}
