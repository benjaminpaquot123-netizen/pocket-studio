package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.TempoLead
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** C18-rythme-451 and -314: what the tempo sheet leaves to undo, and the tempo banner after an « Annuler ». */
@RunWith(RobolectricTestRunner::class)
class RepRestesFilTempoTest {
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

    /** « Un tempo essayé puis remis ne laisse rien à annuler », nor anything to redo. */
    @Test
    fun severalTemposTriedThenPutBackLeaveNothingEither() {
        val vm = withAHit()
        val steps = vm.session.undoDepth
        vm.beginTempoSheet()
        listOf(121.0, 122.0, 120.0).forEach(vm::setSheetTempo)
        assertEquals(steps, vm.session.undoDepth)
        assertFalse("nothing to redo", vm.session.canRedo.value)
        vm.setSheetTempo(125.0)
        assertEquals("the sheet goes on: one step again", steps + 1, vm.session.undoDepth)
        vm.undo()
        assertEquals(120.0, vm.project.value.tempoBpm, 0.0)
        assertEquals(true, vm.hit())
    }

    /** « Revenir au tempo de Boys » is a tempo put back too. */
    @Test
    fun backToTheSoundsTempoLeavesNothingToUndo() {
        val vm = withAHit()
        vm.session.edit { it.copy(tempoBpm = 113.2, tempoLead = TempoLead("Boys", 113.2)) }
        val steps = vm.session.undoDepth
        vm.beginTempoSheet()
        vm.setSheetTempo(120.0)
        vm.backToLeadTempo()
        assertEquals(113.2, vm.project.value.tempoBpm, 0.0)
        assertEquals(steps, vm.session.undoDepth)
    }

    /** Something else changed while the sheet was open: that change is not lost with the tempo. */
    @Test
    fun control_aHitWrittenBetweenTwoTemposIsKept() {
        val vm = withAHit()
        vm.beginTempoSheet()
        vm.setSheetTempo(121.0)
        vm.toggleHit(4, 3)
        vm.setSheetTempo(120.0)
        assertEquals(true, 3 in vm.project.value.drums.lanes[4].hits)
        vm.undo()
        assertEquals(121.0, vm.project.value.tempoBpm, 0.0)
        assertEquals(true, 3 in vm.project.value.drums.lanes[4].hits)
    }

    /** A sound that set the tempo to 113, the banner shown. */
    private fun ledTo113(): RhythmViewModel {
        val vm = withAHit()
        vm.session.edit { it.copy(tempoBpm = 113.0) }
        vm.tempoLed(TempoLead("Boys", 113.0), 120.0)
        return vm
    }

    /** « Après « Annuler », la bannière du tempo ne reste pas sur un tempo qui n'est plus celui du morceau. » */
    @Test
    fun theTempoUndoneTakesItsBannerAway() {
        val vm = ledTo113()
        vm.undo()
        assertEquals(120.0, vm.project.value.tempoBpm, 0.0)
        assertNull("« Tempo calé sur Boys : 113 » over 120", vm.tempoSet.value)
    }

    @Test
    fun control_anotherChangeUndoneLeavesTheBanner() {
        val vm = ledTo113()
        vm.toggleHit(4, 3)
        vm.undo()
        assertEquals(113.0, vm.project.value.tempoBpm, 0.0)
        assertNotNull(vm.tempoSet.value)
    }
}
