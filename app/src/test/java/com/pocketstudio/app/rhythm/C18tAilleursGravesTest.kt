package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import android.os.Looper
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.ui.SimpleTrack
import com.pocketstudio.app.ui.SimpleTracksActions
import com.pocketstudio.app.ui.SimpleTracksCard
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.MidiFile
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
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
class C18tAilleursGravesTest {
    @get:Rule
    val compose = createComposeRule()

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
    private fun afterImport(shown: Int): Pair<List<Int>, List<Int>> {
        val two = Project(synthNotes = clip(60, 62)).addTrack("Deux")!!
        val second = two.tracks.single().id
        val vm = open(two.withTrack(two.track(second).copy(notes = clip(48))))
        if (shown == 1) vm.selectTrack(second)
        val file = File(app.cacheDir, "ail.mid").apply { writeBytes(MidiFile.export(Project(synthNotes = clip(72)), song = false)) }
        vm.importMidi(Uri.fromFile(file))
        val pitches = { id: Int -> vm.project.value.track(id).notes.notes.map { it.pitch } }
        waitUntil("nothing was imported: ${vm.transcription.value}") { pitches(0) == listOf(72) || pitches(second) == listOf(72) }
        return pitches(0) to pitches(second)
    }

    @Test
    fun controlNotesImportedOnTheFirstTrackLandThere() = assertEquals(listOf(72) to listOf(48), afterImport(shown = 0))

    @Test
    fun notesImportedOnTheSecondTrackLeaveTheFirstAlone() = assertEquals(listOf(60, 62) to listOf(72), afterImport(shown = 1))

    /** « Mes pistes » wired as AppRoot does (`delete` straight to `removeAudioTrack`), its « Supprimer la piste » touched. */
    private fun deleteFromMyTracks(recording: Boolean): RhythmViewModel {
        val vm = open(Project(audioTracks = listOf(AudioTrack(0, "Voix"))))
        if (recording) {
            vm.recordAudio(0)
            assertNotNull("no take is running", vm.audioRecording.value)
        }
        compose.setContent {
            PocketStudioTheme {
                SimpleTracksCard(
                    listOf(SimpleTrack("audio:0", 0, "Voix", Color.Red, 0.8f, mute = false, solo = false, deletable = true)),
                    SimpleTracksActions(delete = { key -> vm.removeAudioTrack(key.removePrefix("audio:").toInt()) }),
                )
            }
        }
        compose.onNodeWithTag("simple_volume_audio:0").performClick()
        compose.onNodeWithTag("simple_track_delete").performClick()
        compose.waitForIdle()
        return vm
    }

    @Test
    fun controlATrackAtRestIsDeletedAtOnce() {
        val vm = deleteFromMyTracks(recording = false)
        assertTrue(vm.project.value.audioTracks.isEmpty())
        assertNull(vm.audioRecording.value)
    }

    /** One touch must not throw the running take away: « Jeter cette prise ? » comes first, as on « Annuler ». */
    @Test
    fun aTrackDeletedWhileItRecordsDoesNotLoseItsTake() {
        val vm = deleteFromMyTracks(recording = true)
        assertNotNull("the running take was thrown away without a question", vm.audioRecording.value)
    }
}
