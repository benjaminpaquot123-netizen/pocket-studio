package com.pocketstudio.app.synth

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.Freeze
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone « notes »: ● on the keyboard (a take over a short loop, or on a frozen track). */
@RunWith(RobolectricTestRunner::class)
class Cherche18NotesTakeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()

    @After
    fun closeScreens() = screens.closeAll()

    private fun open(freeze: Boolean): RhythmViewModel {
        var p = Project(song = listOf(SongPart(0))).addTrack("Basse")!!
        p = p.copy(tracks = p.tracks.map { it.copy(notes = NoteClip(notes = listOf(Note(0, 48, 40)))) })
        if (freeze) p = Freeze.frozen(p, 1, "frozen-take-c18.wav", 2.0, "Basse gelée")!!
        val id = "take-c18-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, p.sanitized())
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        val vm = screens.open { RhythmViewModel(app) }
        vm.selectTrack(1)
        assertEquals("witness: frozen or not", freeze, Freeze.isFrozen(vm.project.value, 1))
        return vm
    }

    /** ● then one key, played while the song runs. */
    private fun take(vm: RhythmViewModel) {
        vm.toggleRecord(notes = true)
        vm.recordPositionForTest = 4.0
        vm.recordNoteOn(60, 0.8f)
        vm.recordPositionForTest = 6.0
        vm.recordNoteOff(60)
        vm.toggleRecord()
    }

    /** The bars of [clip] in which a note starts (16 steps a bar). */
    private fun halves(clip: NoteClip) = clip.notes.map { it.start / (8 * NoteClip.TICKS_PER_STEP) }.toSet()

    @Test
    fun witnessAOneBarLoopIsRepeatedOverTheFourBars() {
        val grown = TakeLoop.grown(NoteClip(steps = 16, notes = listOf(Note(0, 24, 40), Note(192, 24, 43))))!!
        assertEquals(64, grown.steps)
        assertEquals((0..7).toSet(), halves(grown))
    }

    /** A loop of half a bar (« − » down to 8 steps): it sounds the same over the four bars of the take. */
    @Test
    fun aHalfBarLoopIsRepeatedOverTheFourBars() {
        val grown = TakeLoop.grown(NoteClip(steps = 8, notes = listOf(Note(0, 24, 40))))!!
        assertEquals(64, grown.steps)
        assertEquals("the last bars are silent: the loop does not sound the same", (0..7).toSet(), halves(grown))
    }

    @Test
    fun witnessATakeOnATrackThatIsNotFrozen() {
        val vm = open(freeze = false)
        take(vm)
        assertEquals(64, vm.project.value.track(1).notes.steps)
        assertTrue(vm.project.value.track(1).notes.notes.any { it.pitch == 60 })
    }

    /** ● on a frozen track: its loop does not grow, so « Tu as 4 mesures… » is not said. */
    @Test
    fun aFrozenTracksLoopIsNotSaidToHaveGrown() {
        val vm = open(freeze = true)
        vm.toggleRecord(notes = true)
        assertEquals("witness: the loop did not grow", 16, vm.project.value.track(1).notes.steps)
        assertFalse("the app says four bars, the loop has one", vm.takeLoopGrown.value)
    }

    /** The app says « Piste gelée : « Dégeler » pour modifier ses notes »: ● does not change them either. */
    @Test
    fun aTakeLeavesAFrozenTracksNotes() {
        val vm = open(freeze = true)
        val before = vm.project.value.track(1).notes.notes
        take(vm)
        assertEquals("notes changed under the frozen audio, never heard", before, vm.project.value.track(1).notes.notes)
    }
}
