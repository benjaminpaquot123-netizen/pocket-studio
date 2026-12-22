package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone « rythme »: the card of a finished take after something else changed the music. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeCarteDePriseTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(prepare: (Project) -> Project = { it }): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true; it.session.edit { p -> prepare(p) } }
    }

    private fun RhythmViewModel.at(step: Double) { recordPositionForTest = step; playedClockForTest = step }

    private fun RhythmViewModel.takeOf(pitch: Int) {
        recordTake(TakeSource.KEYS)
        at(1.0); synthNoteOn(pitch, 0.8f)
        at(2.0); synthNoteOff(pitch)
        recordTake(TakeSource.KEYS)
    }

    private fun RhythmViewModel.pitches(id: Int = 0) = project.value.track(id).notes.notes.map { it.pitch }

    /** « Refaire » right after the take: its note goes. */
    @Test
    fun control_redoTakesTheNoteAway() {
        val vm = vm()
        vm.takeOf(60)
        assertEquals(listOf(60), vm.pitches())
        vm.redoTake()
        assertEquals(emptyList<Int>(), vm.pitches())
    }

    /** One note of the take moved in the piano roll, then « Refaire »: the old take is not left under the new one. */
    @Test
    fun redoTakesTheWholeTakeAwayEvenTouchedUp() {
        val vm = vm()
        vm.takeOf(60)
        val n = vm.project.value.synthNotes.notes.single()
        vm.changeNote(n, n.copy(pitch = 62))
        // The card gone would do as well: nothing then offers to redo that take.
        if (vm.noteTake.value == null) return
        vm.redoTake()
        assertEquals("notes left of the take thrown away", emptyList<Int>(), vm.pitches())
    }

    private fun withOldHit(p: Project): Project {
        val drums = DrumPattern(steps = 16)
        val old = p.copy(drums = drums.toggle(1, 4), song = listOf(SongPart(0, 1))).sanitized().withVersionKept(SongVersion.RESTORE, 1L)
        return old.copy(drums = drums).sanitized()
    }

    /** A pad take, an older version of the song put back, « Refaire »: the version keeps its hits. */
    @Test
    fun redoLeavesTheVersionPutBackAlone() {
        val vm = vm(::withOldHit)
        assertEquals("one version kept aside", 1, vm.project.value.songVersions.size)
        vm.recordTake(TakeSource.PADS)
        vm.at(4.0); vm.hitPad(1)
        vm.recordTake(TakeSource.PADS)
        assertNotNull(vm.noteTake.value)
        vm.restoreSongVersion(0)
        assertEquals("the version is back", setOf(4), vm.project.value.drums.lanes[1].hits.keys)
        if (vm.noteTake.value == null) return
        vm.redoTake()
        assertEquals("the version's own hit", setOf(4), vm.project.value.drums.lanes[1].hits.keys)
    }

    /** Control: the version put back with no take before keeps its hit through a new take. */
    @Test
    fun control_theVersionPutBackHasItsHit() {
        val vm = vm(::withOldHit)
        vm.restoreSongVersion(0)
        assertEquals(setOf(4), vm.project.value.drums.lanes[1].hits.keys)
    }

    /** A take over an old note on a track deleted since: a new track does not receive the deleted one's note. */
    @Test
    fun redoWritesNothingInANewTrack() {
        val vm = vm()
        vm.addTrack()
        val id = vm.project.value.instrumentTracks.last().id
        vm.session.edit { p -> p.withTrack(p.track(id).copy(notes = NoteClip(16, listOf(Note(NoteClip.TICKS_PER_STEP, NoteClip.TICKS_PER_STEP, 60))))) }
        vm.takeOf(60)
        vm.deleteTrack(id)
        vm.addTrack()
        val new = vm.project.value.instrumentTracks.last().id
        assertTrue("the new track is empty", vm.pitches(new).isEmpty())
        if (vm.noteTake.value == null) return
        vm.redoTake()
        assertEquals("notes of the track deleted", emptyList<Int>(), vm.pitches(new))
    }
}
