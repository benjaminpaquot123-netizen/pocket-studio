package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * S-80-2: « Deux touches du contrôleur donnent la même note : dans une case du Live et dans « Garder », chacune s'écrit
 * juste. » What P-47 left: the cell of the Acid 303 and the Live's take.
 */
@RunWith(RobolectricTestRunner::class)
class RepGelTwinKeysTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))
    private val screens = com.pocketstudio.app.TestScreens()
    private val t = NoteClip.TICKS_PER_STEP

    @After
    fun closeScreens() = screens.closeAll()

    private fun open(): RhythmViewModel {
        val drums = DrumPattern().toggle(0, 0)
        val notes = NoteClip(notes = listOf(Note(0, 24, 48)))
        val p = Project(name = "Twins", scenes = listOf(Scene("A", drums, synthNotes = notes), Scene("B")), scene = 0, drums = drums, synthNotes = notes).sanitized()
        val id = "twins-" + System.nanoTime()
        store.save(id, p)
        CurrentProject.set(app, id)
        return screens.open { RhythmViewModel(app) }
    }

    private fun RhythmViewModel.at(clock: Int, what: RhythmViewModel.() -> Unit) {
        playedClockForTest = clock.toDouble()
        takeClockForTest = clock
        what()
    }

    private fun RhythmViewModel.key(midi: Boolean, on: Boolean) = when {
        midi -> midiNote(0, 60, if (on) 0.8f else 0f, on)
        on -> liveNoteOn(0, 60, 0.8f)
        else -> liveNoteOff(0, 60)
    }

    /** The first key from 32 to 36, the second from 34 to 40. */
    private fun RhythmViewModel.twoKeys(midi: Boolean) {
        at(32) { key(midi, on = true) }
        at(34) { key(midi, on = true) }
        at(36) { key(midi, on = false) }
        at(40) { key(midi, on = false) }
    }

    /** The steps of the 303's cell the two keys gave, a step held counted with its note. */
    private fun acid(midi: Boolean): List<Int> {
        val vm = open()
        vm.at(20) { if (!transport.value.playing) togglePlay(); recordCell(SongPart.ACID, 1) }
        vm.twoKeys(midi)
        vm.at(48) { stopCellRecording() }
        val steps = vm.project.value.allScenes[1].acid.steps
        return steps.indices.filter { steps[it].gate }
    }

    /** What the Live's take wrote of the two keys: where each starts, how long it is (in steps). */
    private fun take(midi: Boolean): List<Pair<Int, Int>> {
        val vm = open()
        vm.at(5) { togglePlay(); togglePerformance() }
        vm.at(16) { tickPerformance() }
        assertTrue("set up: recording", vm.take.value is TakeUi.Recording)
        vm.twoKeys(midi)
        return vm.project.value.synthNotes.notes.filter { it.pitch == 60 }.sortedBy { it.start }.map { it.start / t to it.length / t }
    }

    private val each = listOf(0 to 2, 2 to 6)

    @Test
    fun inTheLivesTakeEachKeyIsWritten() = assertEquals(each, take(midi = false))

    @Test
    fun inTheLivesTakeEachMidiKeyIsWritten() = assertEquals(each, take(midi = true))

    @Test
    fun inTheAcidsCellEachKeyIsWritten() = assertEquals(listOf(0, 2), acid(midi = false).take(2))

    @Test
    fun inTheAcidsCellEachMidiKeyIsWritten() = assertEquals(listOf(0, 2), acid(midi = true).take(2))

    /** One key after the other: two notes as long as they were held. */
    @Test
    fun control_twoPressesOfOneKeyAreAsLongAsHeld() {
        val vm = open()
        vm.at(5) { togglePlay(); togglePerformance() }
        vm.at(16) { tickPerformance() }
        vm.at(32) { key(true, on = true) }
        vm.at(33) { key(true, on = false) }
        vm.at(36) { key(true, on = true) }
        vm.at(40) { key(true, on = false) }
        assertEquals(listOf(0 to 1, 4 to 4), vm.project.value.synthNotes.notes.filter { it.pitch == 60 }.sortedBy { it.start }.map { it.start / t to it.length / t })
    }
}
