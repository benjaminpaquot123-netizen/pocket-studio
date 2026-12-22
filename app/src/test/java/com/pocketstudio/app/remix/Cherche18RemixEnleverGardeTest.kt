package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.rhythm.RhythmViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import com.pocketstudio.model.Note
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * CHERCHE-18, zone remix (red tests, nothing repaired): « Enlever » after « Garder ce que je viens
 * de jouer » takes away what was kept, and nothing that was in the melody before.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixEnleverGardeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = false }
    }

    /** Key [pitch] held from sixteenth [from] to [to] of the free clock: no take, the music stopped. */
    private fun RhythmViewModel.touch(pitch: Int, from: Double, to: Double) {
        playedClockForTest = from
        synthNoteOn(pitch, 0.8f)
        playedClockForTest = to
        synthNoteOff(pitch)
    }

    /** Pitch and start of the shown melody's notes. */
    private fun RhythmViewModel.melody() = project.value.synthNotes.notes.map { it.pitch to it.start }.toSet()

    /** The user's own C on the « 1 », a sixteenth long, then a phrase starting on [key] and kept. */
    private fun keptOver(key: Int): RhythmViewModel {
        val vm = vm()
        vm.session.edit { p -> p.copy(synthNotes = p.synthNotes.copy(notes = listOf(Note(0, 24, 60, 0.8f)))) }
        assertEquals("the melody before", setOf(60 to 0), vm.melody())
        vm.touch(key, 100.0, 103.0)
        vm.touch(67, 104.0, 106.0)
        vm.keepPlayed(TakeSource.KEYS)
        assertTrue("the phrase is kept: ${vm.melody()}", (67 to 96) in vm.melody())
        return vm
    }

    /** The control: a phrase starting on another key goes, the user's note stays. */
    @Test
    fun takingAwayAPhraseOnAnotherKeyLeavesTheNoteThatWasThere() {
        val vm = keptOver(64)
        vm.redoTake()
        assertEquals("the melody of before", setOf(60 to 0), vm.melody())
    }

    @Test
    fun takingAwayAPhraseOnTheSameKeyLeavesTheNoteThatWasThere() {
        val vm = keptOver(60)
        vm.redoTake()
        assertEquals("« Enlever » took the user's own note away with the phrase", setOf(60 to 0), vm.melody())
    }

    /** A loop cut from four bars to one keeps its later notes aside; keeping a longer phrase brings them back. */
    @Test
    fun takingAwayALongPhraseLeavesTheNotesKeptPastTheLoop() {
        val vm = vm()
        vm.session.edit { p -> p.copy(synthNotes = p.synthNotes.withSteps(64).copy(notes = listOf(Note(0, 24, 60, 0.8f), Note(24 * 20, 24, 62, 0.8f)))) }
        vm.session.edit { p -> p.copy(synthNotes = p.synthNotes.withSteps(16)) }
        assertEquals("the second bar's note waits past the loop", 1, vm.project.value.synthNotes.hidden.size)
        vm.touch(72, 100.0, 102.0)
        vm.touch(74, 130.0, 132.0)
        vm.keepPlayed(TakeSource.KEYS)
        assertTrue("it is back with the longer loop: ${vm.melody()}", (62 to 24 * 20) in vm.melody())
        vm.redoTake()
        val clip = vm.project.value.synthNotes
        assertEquals(
            "« Enlever » took the user's note of the second bar away for good",
            setOf(60 to 0, 62 to 24 * 20), (clip.notes + clip.hidden).map { it.pitch to it.start }.toSet(),
        )
    }
}
