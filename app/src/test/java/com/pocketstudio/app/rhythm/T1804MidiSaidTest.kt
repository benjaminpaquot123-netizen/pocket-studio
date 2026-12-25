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
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.i18n.tr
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

/** V2-123: « J'importe un fichier MIDI : un message dit combien de notes sont entrées et sur quelle piste. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp-xhdpi")
class T1804MidiSaidTest {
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

    /** What the app says once [from] is imported, the second track (« Deux ») shown or the first. */
    private fun said(from: Project, second: Boolean): String {
        val two = Project(synthNotes = clip(60)).addTrack("Deux")!!
        val vm = open(two)
        if (second) vm.selectTrack(two.tracks.single().id)
        val file = File(app.cacheDir, "t1804.mid").apply { writeBytes(MidiFile.export(from, song = false)) }
        val before = vm.project.value
        vm.importMidi(Uri.fromFile(file))
        waitUntil("nothing was imported") { vm.project.value != before }
        pass(200)
        return listOfNotNull(vm.done.value, vm.notice.value).joinToString(" ")
    }

    @Test
    fun theNotesAndTheirTrackAreSaid() = said(Project(synthNotes = clip(72, 74, 76)), second = true).let {
        assertTrue("said: « $it »", "3 notes" in it && "Deux" in it)
    }

    @Test
    fun drumsAreSaidOnTheDrums() = said(Project(drums = DrumPattern(steps = 16).toggle(0, 0).toggle(0, 8)), second = true).let {
        assertTrue("said: « $it »", "2 notes" in it && tr("Batterie") in it && "Deux" !in it)
    }

    @Test
    fun aFileOfSeveralTracksSaysHowManyMore() {
        val more = Project(synthNotes = clip(72, 74)).addTrack("X")!!.let { p -> p.withTrack(p.track(p.tracks.single().id).copy(notes = clip(40))) }
        val it = said(more, second = false)
        assertTrue("said: « $it »", "3 notes" in it)
    }
}
