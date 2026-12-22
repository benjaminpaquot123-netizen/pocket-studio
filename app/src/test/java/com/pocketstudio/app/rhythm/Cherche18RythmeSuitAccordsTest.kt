package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Progression
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scale
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18-rythme: a track told to follow the chords after they were applied never joins the chords shown. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeSuitAccordsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private lateinit var vm: RhythmViewModel

    @Before
    fun song() {
        File(app.filesDir, "projects").deleteRecursively()
        vm = RhythmViewModel(app)
        val bar = 16 * NoteClip.TICKS_PER_STEP
        // A hand-made song in C major: four bars of a low C.
        vm.session.edit {
            Project(harmony = Harmony(0, Scale.Major), synthNotes = NoteClip(steps = 64, notes = List(4) { Note(it * bar, bar / 2, 36) })).sanitized()
        }
    }

    private fun bass() = vm.project.value.synthNotes.notes.sortedBy { it.start }.map { Math.floorMod(it.pitch, 12) }

    private fun apply(progression: Progression) { vm.tryProgression(progression); vm.applyChords() }

    @Test
    fun aTrackAskedToFollowLaterJoinsTheChordsWhenTheyAreAppliedAgain() {
        apply(Progression.Pop)
        assertEquals("nobody followed yet", listOf(0, 0, 0, 0), bass())
        vm.setFollowsChords(0, true)
        apply(Progression.Pop)
        assertEquals("C G Am F shown, played:", listOf(0, 7, 9, 5), bass())
    }

    @Test
    fun aTrackAskedToFollowLaterPlaysTheNextProgression() {
        apply(Progression.Pop)
        vm.setFollowsChords(0, true)
        apply(Progression.Sad)
        assertEquals("Am F C G shown, played:", listOf(9, 5, 0, 7), bass())
    }

    @Test
    fun control_aTrackAskedToFollowDuringTheTrialPlaysTheChords() {
        vm.tryProgression(Progression.Pop)
        vm.setFollowsChords(0, true)
        vm.applyChords()
        assertEquals(listOf(0, 7, 9, 5), bass())
    }
}
