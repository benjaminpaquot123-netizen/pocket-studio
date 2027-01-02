package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.rhythm.HeldKeys
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.NoteClip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class HeldKeysTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /**
     * REV-79: the real view model's chord keys (not a copy of its logic), heard through a take:
     * a note shared by two chord keys keeps sounding until the last of them lets go.
     */
    @Test
    fun overlappingChordsKeepTheSharedNotesUntilTheLastKeyLetsGo() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.playingForTest = true }
        val c = vm.project.value.harmony.chord(60)
        val a = vm.project.value.harmony.chord(57)
        val shared = c.intersect(a.toSet())
        assertTrue("the two chords share notes: $c / $a", shared.isNotEmpty())
        vm.recordTake(TakeSource.KEYS)
        fun at(step: Double) {
            vm.recordPositionForTest = step
            vm.playedClockForTest = step
        }
        at(1.0); vm.synthChordOn(60)
        at(3.0); vm.synthChordOn(57)
        at(5.0); vm.synthChordOff(60)
        at(9.0); vm.synthChordOff(57)
        vm.recordTake(TakeSource.KEYS)
        val t = NoteClip.TICKS_PER_STEP
        val notes = vm.project.value.synthNotes.notes
        // Every pitch of the second chord (shared ones included) sounds until its key lets go.
        a.forEach { p ->
            val last = notes.filter { it.pitch == p }.maxByOrNull { it.start }
            assertEquals("pitch $p ends with the A key: $notes", 9 * t, last!!.start + last.length)
        }
        // Only the first chord's own notes stop with its key.
        (c - a.toSet()).forEach { p ->
            val n = notes.single { it.pitch == p }
            assertEquals("pitch $p ends with the C key: $notes", 5 * t, n.start + n.length)
        }
    }

    @Test
    fun aChordReleasesTheNotesItPressedEvenIfTheScaleChanged() {
        val keys = HeldKeys()
        keys.pressChord(62, listOf(62, 65, 69))
        assertEquals(listOf(62, 65, 69), keys.releaseChord(62))
        assertNull(keys.releaseChord(62))
    }

    @Test
    fun aPitchIsReleasedOnTheTrackItStartedOn() {
        val keys = HeldKeys()
        assertFalse(keys.press(60, track = 2).alreadyHeld)
        assertEquals(2, keys.press(60, track = 5).track)
        assertNull(keys.release(60, fallbackTrack = 5))
        assertEquals(2, keys.release(60, fallbackTrack = 5))
        // Not held (any more): released on the fallback track, as before.
        assertEquals(5, keys.release(60, fallbackTrack = 5))
    }

    @Test
    fun clearForgetsEveryHold() {
        val keys = HeldKeys()
        keys.press(60, 0)
        keys.press(60, 0)
        keys.clear()
        // A key pressed again after "all notes off" is released by a single key-up.
        keys.press(60, 1)
        assertEquals(1, keys.release(60, 0))
    }
}
