package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.Hit
import com.pocketstudio.model.MidiFile
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot C18T-91A (AIL-31, how grave it was): Annuler after a MIDI import gives the beat it replaced back, in one step. */
@RunWith(RobolectricTestRunner::class)
class C18t91aMidiUndoTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() = CurrentProject.set(app, RhythmViewModel.PROJECT_ID)

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    private fun beat(vararg steps: Int) = Project().let { p ->
        p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(hits = steps.associateWith { Hit(1f) }) else l }))
    }

    @Test
    fun annulerGivesBackTheBeatAMidiFileReplaced() {
        val id = "c18t91a-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, beat(0, 6, 10).copy(name = id))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        val before = vm.project.value.drums
        val file = File(app.cacheDir, "c18t91a.mid")
        file.writeBytes(MidiFile.export(beat(0, 4, 8, 12).copy(synthNotes = NoteClip(notes = listOf(Note(0, 4, 60)))), song = false))
        vm.importMidi(Uri.fromFile(file))
        waitUntil("nothing imported: ${vm.sampleTask.value}") { vm.project.value.synthNotes.notes.isNotEmpty() }
        assertEquals(setOf(0, 4, 8, 12), vm.project.value.drums.lanes[0].hits.keys)
        vm.undo()
        waitUntil("the notes are still there") { vm.project.value.synthNotes.notes.isEmpty() }
        assertEquals(before, vm.project.value.drums)
    }
}
