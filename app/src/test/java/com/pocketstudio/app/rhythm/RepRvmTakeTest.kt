package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.i18n.tr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot REP-RVM, the takes.
 * T12-38: « Quand Annuler efface ma prise, le message dit “ta prise” et me montre ↷ pour la retrouver, 14 langues. »
 * T12-69: « “Arrêter” pendant un enregistrement arrête l'enregistrement et la lecture d'un seul geste, comme annoncé. »
 */
@RunWith(RobolectricTestRunner::class)
class RepRvmTakeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true }
    }

    private fun RhythmViewModel.play(pitch: Int, from: Double, to: Double) {
        recordPositionForTest = from
        playedClockForTest = from
        synthNoteOn(pitch, 0.8f)
        recordPositionForTest = to
        playedClockForTest = to
        synthNoteOff(pitch)
    }

    private fun RhythmViewModel.take(pitch: Int, from: Double) {
        recordTake(TakeSource.KEYS)
        play(pitch, from, from + 1.0)
        recordTake(TakeSource.KEYS)
        keepNoteTake()
    }

    private val said get() = tr("Annulé : ta prise. Touche ↷ pour la retrouver.")

    @Test
    fun undoingATakeSaysMyTakeAndShowsRedo() {
        val vm = vm()
        vm.take(60, 1.0)
        assertEquals(1, vm.project.value.synthNotes.notes.size)
        vm.undo()
        assertTrue(vm.project.value.synthNotes.notes.isEmpty())
        assertEquals(said, vm.undoneSaid)
        assertTrue("↷ brings it back", vm.session.canRedo.value)
        vm.redo()
        assertEquals(1, vm.project.value.synthNotes.notes.size)
        vm.undo()
        assertEquals("the same take, taken back again", said, vm.undoneSaid)
    }

    @Test
    fun eachOfTwoTakesIsMyTakeAndAnEditIsNot() {
        val vm = vm()
        vm.take(60, 1.0)
        vm.take(64, 5.0)
        vm.setTempo(91.0)
        vm.undo()
        assertEquals(tr("Annulé : %s", tr("le tempo")), vm.undoneSaid)
        vm.undo()
        assertEquals(said, vm.undoneSaid)
        vm.undo()
        assertEquals(said, vm.undoneSaid)
        vm.setTempo(77.0)
        vm.undo()
        assertEquals("another step where the take was", tr("Annulé : %s", tr("le tempo")), vm.undoneSaid)
        vm.redo()
        vm.undo()
        assertEquals("a redone edit is no take", tr("Annulé : %s", tr("le tempo")), vm.undoneSaid)
    }

    @Test
    fun stoppingATakeThatStartedTheMusicStopsTheMusicToo() {
        val vm = vm()
        assertFalse(vm.transport.value.playing)
        vm.recordTake(TakeSource.KEYS)
        assertTrue(vm.transport.value.playing)
        vm.play(60, 1.0, 2.0)
        vm.recordTake(TakeSource.KEYS)
        assertFalse("the take ended", vm.recording.value)
        assertFalse("the music it started too, in one gesture", vm.transport.value.playing)
        assertEquals("the take is kept", 1, vm.project.value.synthNotes.notes.size)
    }

    @Test
    fun stoppingATakeOverMyMusicLetsItPlay() {
        val vm = vm()
        vm.togglePlay()
        assertTrue(vm.transport.value.playing)
        vm.recordTake(TakeSource.KEYS)
        vm.play(60, 1.0, 2.0)
        vm.recordTake(TakeSource.KEYS)
        assertFalse(vm.recording.value)
        assertTrue("music already playing goes on", vm.transport.value.playing)
        vm.togglePlay()
    }
}
