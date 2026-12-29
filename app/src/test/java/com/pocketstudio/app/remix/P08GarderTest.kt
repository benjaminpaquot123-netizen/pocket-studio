package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot P-08: « Garder ce que je viens de jouer », and a loop that has no room left. */
@RunWith(RobolectricTestRunner::class)
class P08GarderTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun end() {
        NativeEngine.sink = null
    }

    private fun vm(prepare: (Project) -> Project = { it }): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true; it.session.edit { p -> prepare(p) } }
    }

    private fun RhythmViewModel.at(step: Double) { recordPositionForTest = step; playedClockForTest = step }

    private fun RhythmViewModel.key(from: Double, to: Double, pitch: Int = 60) {
        at(from); synthNoteOn(pitch, 0.8f)
        at(to); synthNoteOff(pitch)
    }

    private fun RhythmViewModel.take(play: () -> Unit) {
        recordTake(TakeSource.KEYS)
        play()
        recordTake(TakeSource.KEYS)
    }

    private val RhythmViewModel.melody get() = project.value.synthNotes.notes

    private fun RhythmViewModel.addAndPlay(pitch: Int = 60): Int {
        addTrack()
        val id = project.value.instrumentTracks.last().id
        selectTrack(id)
        key(0.0, 1.0, pitch)
        return id
    }

    /** S-80-5. */
    @Test
    fun aTrackUndoneThenRedoneStillHasWhatWasPlayedOnIt() {
        val vm = vm()
        val id = vm.addAndPlay()
        vm.undo()
        assertTrue("the track is gone", vm.project.value.instrumentTracks.none { it.id == id })
        assertEquals("nothing to keep without it", false, vm.canKeepPlayed.value)
        vm.redo()
        assertEquals("offered again", true, vm.canKeepPlayed.value)
        vm.at(8.0)
        vm.keepPlayed()
        assertEquals(listOf(60), vm.project.value.track(id).notes.notes.map { it.pitch })
    }

    /** S-80-5: « supprimer », then Annuler. */
    @Test
    fun aTrackDeletedThenBroughtBackStillHasWhatWasPlayedOnIt() {
        val vm = vm()
        val id = vm.addAndPlay()
        vm.deleteTrack(id)
        vm.undo()
        vm.at(8.0)
        vm.keepPlayed()
        assertEquals(listOf(60), vm.project.value.track(id).notes.notes.map { it.pitch })
    }

    /** S-80-5: another track under the same number in between: each keeps its own. */
    @Test
    fun aTrackBroughtBackNeverGetsWhatWasPlayedOnAnother() {
        val vm = vm()
        val id = vm.addAndPlay(60)
        vm.deleteTrack(id)
        assertEquals("the number comes back", id, vm.addAndPlay(72))
        repeat(20) { if (vm.project.value.instrumentTracks.any { it.id == id }) vm.undo() }
        vm.undo()
        assertTrue("the first one is back", vm.project.value.instrumentTracks.any { it.id == id })
        vm.at(8.0)
        vm.keepPlayed()
        assertEquals(listOf(60), vm.project.value.track(id).notes.notes.map { it.pitch })
    }

    /** S-prises-2: one key tried after the phrase, the music stopped in between. */
    @Test
    fun aKeyTriedAfterwardsLeavesThePhraseToKeep() {
        val vm = vm()
        vm.togglePlay()
        vm.key(0.0, 2.0, 60); vm.key(4.0, 6.0, 64); vm.key(8.0, 9.0, 67)
        vm.togglePlay()
        vm.key(9_000.0, 9_001.0, 72)
        vm.keepPlayed(TakeSource.KEYS)
        assertEquals(listOf(60, 64, 67), vm.melody.map { it.pitch })
    }

    /** S-prises-2: a real take in between. */
    @Test
    fun aTakeLeavesWhatWasPlayedBeforeItToKeep() {
        val vm = vm()
        vm.key(0.0, 2.0, 60); vm.key(4.0, 6.0, 64)
        vm.take { vm.key(8.0, 9.0, 72) }
        vm.keepNoteTake()
        assertEquals("offered", true, vm.canKeepPlayed.value)
        vm.keepPlayed(TakeSource.KEYS)
        assertEquals("the phrase, and the take once", listOf(60, 64, 72), vm.melody.map { it.pitch }.sorted())
    }

    /** S-35-2. */
    @Test
    fun keepingOnAFrozenTrackIsRefusedAndSaid() {
        val vm = vm { it.copy(tracks = listOf(InstrumentTrack(1, "Basse", notes = NoteClip(notes = listOf(Note(0, 24, 40))))), song = listOf(SongPart(0))) }
        vm.session.edit { p -> Freeze.frozen(p, 1, "p08.wav", 2.0, "Basse gelée")!! }
        vm.selectTrack(1)
        vm.key(4.0, 5.0, 72)
        val before = vm.project.value
        vm.keepPlayed(TakeSource.KEYS)
        assertEquals(tr("Piste gelée : « Dégeler » pour modifier ses notes."), vm.notice.value)
        assertEquals(before, vm.project.value)
        assertEquals("still there once unfrozen", true, vm.canKeepPlayed.value)
        assertNull("no card", vm.noteTake.value)
    }

    /** S-prises-1: the pads are kept in the grid's own length, the keys' loop goes back to its own. */
    @Test
    fun takingAwayWhatWasKeptGivesTheLoopsBackTheirLength() {
        val vm = vm()
        val before = vm.project.value
        vm.at(0.0); vm.hitPad(2)
        vm.key(0.0, 1.0); vm.key(50.0, 51.0)
        vm.keepPlayed()
        assertEquals("the loop grew", 64, vm.project.value.synthNotes.steps)
        assertEquals("the grid did not", before.drums.steps, vm.project.value.drums.steps)
        vm.redoTake()
        assertEquals(before.synthNotes, vm.project.value.synthNotes)
        assertEquals(before.drums, vm.project.value.drums)
    }

    private val full = NoteClip(256, (0 until 256).flatMap { s -> listOf(Note(s * 24, 12, 60), Note(s * 24, 12, 64)) })

    /** 502 of the notes wait past the loop's end. */
    private val hiddenFull get() = full.withSteps(16).also { assertEquals(512, it.notes.size + it.hidden.size) }

    private val hiddenWords get() = tr("La boucle est pleine (%d notes), et des notes cachées après sa fin comptent aussi : allonge la boucle pour les voir et les effacer.", NoteClip.MAX_NOTES)

    /** S-91-6. */
    @Test
    fun aFullLoopSaysItsHiddenNotesCount() {
        val vm = vm { it.copy(synthNotes = hiddenFull) }
        vm.addNote(Note(0, 24, 72))
        assertEquals(hiddenWords, vm.notice.value)
    }

    /** S-91-6: at the end of a take. */
    @Test
    fun aTakeInALoopFullOfHiddenNotesSaysTheyCount() {
        val vm = vm { it.copy(synthNotes = hiddenFull) }
        vm.take { vm.key(3.0, 6.0, 72) }
        assertEquals(hiddenWords, vm.notice.value)
    }

    @Test
    fun control_aFullLoopWithNothingHiddenKeepsItsWords() {
        val vm = vm { it.copy(synthNotes = full) }
        vm.addNote(Note(0, 24, 72))
        assertEquals(tr("La boucle est pleine (%d notes) : efface des notes pour en ajouter.", NoteClip.MAX_NOTES), vm.notice.value)
    }

    /** S-91-9: four keys in the count-in filled the take's report. */
    @Test
    fun aLoopFullAfterFourKeysTooEarlyIsStillSaid() {
        val vm = vm { it.copy(synthNotes = full) }
        vm.take {
            repeat(4) { vm.key(-6.0 + it, -5.5 + it, 72) }
            vm.key(3.0, 6.0, 72)
        }
        assertEquals(tr("La boucle est pleine (%d notes) : efface des notes pour en ajouter.", NoteClip.MAX_NOTES), vm.notice.value)
    }

    /** C18-rythme-110. */
    @Test
    fun theFirstTrackHeardAgainFromTheLiveIsSaidByItsName() {
        val key = SongPart.inst(0)
        val ch = InstrumentTrack.mixerChannel(0)
        val vm = vm { p -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(mute = true) else c })) }
        vm.toggleLiveMute(key)
        assertEquals(tr("« %s » était coupé dans Mix : il joue de nouveau.", DefaultNames.shown(vm.project.value.synthTrackName)), vm.notice.value)
    }
}
