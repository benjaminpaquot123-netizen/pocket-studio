package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Progression
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scale
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.sceneSteps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot C18T-70, from the screens' own calls: the first chords again, a track added, a repeated part cut in two. */
@RunWith(RobolectricTestRunner::class)
class C18t70SongKeepsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private lateinit var vm: RhythmViewModel
    private val bar = 16 * NoteClip.TICKS_PER_STEP

    @Before
    fun start() {
        File(app.filesDir, "projects").deleteRecursively()
        vm = RhythmViewModel(app)
    }

    private fun apply(progression: Progression) { vm.tryProgression(progression); vm.applyChords() }

    @Test
    fun theFirstChordsAppliedAgainGiveTheSameNotesAnd303Line() {
        vm.session.edit {
            Project(
                harmony = Harmony(0, Scale.Major), acidFollowChords = true,
                synthNotes = NoteClip(steps = 64, notes = List(4) { Note(it * bar, bar / 2, 36) } + Note(24, 24, 61)),
                acid = AcidPattern(length = 64, steps = List(AcidPattern.MAX_STEPS) { i -> AcidStep(gate = i < 64, octave = if (i % 2 == 1) -1 else 0) }),
            ).sanitized()
        }
        vm.setFollowsChords(0, true)
        apply(Progression.Pop)
        val first = vm.project.value
        apply(Progression.Jazz)
        assertNotEquals("the notes follow", first.synthNotes.notes, vm.project.value.synthNotes.notes)
        apply(Progression.Sad)
        apply(Progression.Pop)
        assertEquals(first.synthNotes.notes, vm.project.value.synthNotes.notes)
        assertEquals(first.acid.steps, vm.project.value.acid.steps)
    }

    /** A of eight bars with a melody, B of one bar of drums. */
    private fun longThenShort() = vm.session.edit {
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        val a = Scene("A", drums = drums, synthNotes = NoteClip(steps = 128, notes = listOf(Note(0, 96, 60))))
        Project(drums = drums, synthNotes = a.synthNotes, scenes = listOf(a, Scene("B", drums = drums)), song = listOf(SongPart(0), SongPart(1))).sanitized()
    }

    private fun lengths() = listOf(0, 1).map { vm.project.value.sceneSteps(it) }

    @Test
    fun aTrackAddedOnALongPartLeavesTheOthersAsLong() {
        longThenShort()
        assertEquals("control", listOf(128, 16), lengths())
        vm.addTrack()
        assertEquals("added", listOf(128, 16), lengths())
        vm.selectScene(1)
        assertEquals("the short part shown", listOf(128, 16), lengths())
        vm.selectScene(0)
        assertEquals("back on the long one", listOf(128, 16), lengths())
    }

    @Test
    fun aRepeatedPartCutInTwoCarriesOnItsLongMelody() {
        vm.session.edit {
            Project(
                drums = DrumPattern(steps = 64).toggle(0, 0), synthNotes = NoteClip(steps = 48, notes = listOf(Note(0, 24, 60))),
                song = listOf(SongPart(0, repeats = 4)),
            ).sanitized()
        }
        vm.splitSongPart(0, 4)
        assertEquals(listOf(1, 3), vm.project.value.song.map { it.repeats })
        assertEquals(mapOf(SongPart.inst(0) to 4), vm.project.value.song[1].from)
    }
}
