package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.MidiFile
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration

/** C18T-AILLEURS R21 and 02a: work lost without a word. Red on the base. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp-xhdpi")
class C18t21MidiTrackTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 30_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "ail-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    private fun clip(vararg pitches: Int) = NoteClip(steps = 16, notes = pitches.mapIndexed { i, k -> Note(i * 96, 96, k) })

    /** The pitches of the first and of the second track after « Importer des notes » (a file holding one 72), [shown] on screen. */
    private fun afterImport(shown: Int, then: Int? = null): Pair<List<Int>, List<Int>> {
        val two = Project(synthNotes = clip(60, 62)).addTrack("Deux")!!
        val second = two.tracks.single().id
        val vm = open(two.withTrack(two.track(second).copy(notes = clip(48))))
        if (shown == 1) vm.selectTrack(second)
        val file = File(app.cacheDir, "ail.mid").apply { writeBytes(MidiFile.export(Project(synthNotes = clip(72)), song = false)) }
        vm.importMidi(Uri.fromFile(file))
        if (then != null) vm.selectTrack(then)
        val pitches = { id: Int -> vm.project.value.track(id).notes.notes.map { it.pitch } }
        waitUntil("nothing was imported: ${vm.transcription.value}") { pitches(0) == listOf(72) || pitches(second) == listOf(72) }
        return pitches(0) to pitches(second)
    }

    @Test
    fun controlNotesImportedOnTheFirstTrackLandThere() = assertEquals(listOf(72) to listOf(48), afterImport(shown = 0))

    @Test
    fun notesImportedOnTheSecondTrackLeaveTheFirstAlone() = assertEquals(listOf(60, 62) to listOf(72), afterImport(shown = 1))

    /** The other track shown while the file is still being read: the notes go where they were asked. */
    @Test
    fun theTrackChangedMeanwhileDoesNotTakeTheNotes() = assertEquals(listOf(60, 62) to listOf(72), afterImport(shown = 1, then = 0))
}
