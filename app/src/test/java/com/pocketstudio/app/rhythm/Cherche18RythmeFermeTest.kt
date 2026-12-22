package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.PendingTakes
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.TakeJournalStore
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.withAudioTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.sin

/** CHERCHE-18, zone « rythme »: the app closed or the phone full while a take is written, then the project opened again. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeFermeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))
    private val screen = ViewModelStore()
    private lateinit var id: String

    @After
    fun tearDown() {
        screen.clear()
        TakeVault.app.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: () -> String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what(), System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    /** A project with one voice track, holding a take of four bars (8 s) or nothing. */
    private fun open(sung: Boolean): Pair<RhythmViewModel, Int> {
        id = "c18f-${System.nanoTime()}"
        val base = Project(tempoBpm = 120.0).addAudioTrack("Voix")!!
        val t = base.audioTracks.last()
        val clip = if (sung) AudioClip("a.wav", "Voix", 8.0, loopSteps = 64, bpm = 120.0, take = 1) else null
        store.save(id, base.withAudioTrack(t.copy(clip = clip)).copy(name = id))
        val folder = File(store.folder(id), "samples").apply { mkdirs() }
        if (sung) FloatWav.write(File(folder, "a.wav"), Pcm(FloatArray(8 * 48_000) { sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000))
        CurrentProject.set(app, id)
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        screen.put("vm", vm)
        waitUntil({ "the project never opened" }) { vm.project.value.name == id }
        pass(300)
        return vm to t.id
    }

    private fun reopened(track: Int): AudioTrack {
        screen.clear()
        TakeVault.app.awaitIdleBlocking(15_000)
        ClosingSaves.awaitIdleBlocking(15_000)
        return ProjectOpener(id, store, TakeJournalStore(app.filesDir)).open().project.audioTracks.first { it.id == track }
    }

    /** « Refaire mes. 2-2 » of a take of four bars, the app closed [writing] the passage, or once it is joined. */
    private fun redoneThenClosed(whenClosed: (RhythmViewModel) -> Boolean): AudioTrack {
        val (vm, track) = open(sung = true)
        vm.recordPunch(track, 2, 2)
        assertTrue("recording", vm.audioRecording.value != null)
        waitUntil({ "never there: ${vm.notice.value}" }) { whenClosed(vm) }
        return reopened(track)
    }

    @Test
    fun control_aPassageSungAgainKeepsTheRestOfTheVoice() {
        val t = redoneThenClosed { vm -> !vm.takeSaving.value && vm.audioRecording.value == null }
        assertTrue("a take was made: ${t.clip}", t.clip!!.file != "a.wav")
        assertTrue("the whole voice: ${t.clip}", t.clip!!.seconds > 7.5)
    }

    @Test
    fun aPassageSungAgainKeepsTheRestOfTheVoiceWhenTheAppCloses() {
        val t = redoneThenClosed { vm -> vm.takeSaving.value }
        assertTrue("the voice is cut down to the passage: ${t.clip}, others ${t.otherTakes.map { it.file }}", t.clip!!.seconds > 7.5)
    }

    @Test
    fun aPassageSungAgainKeepsTheRestOfTheVoiceWhenTheAppClosesDuringTheRecording() {
        val t = redoneThenClosed { vm -> (vm.audioRecording.value?.seconds ?: 0f) > 1f }
        assertTrue("the voice is cut down to the passage: ${t.clip}, others ${t.otherTakes.map { it.file }}", t.clip!!.seconds > 7.5)
    }

    /** A take on an empty track, undone, the project saved then opened again; the first save of the take fails when the phone is [full]. */
    private fun undoneThenReopened(full: Boolean): AudioTrack {
        val (vm, track) = open(sung = false)
        vm.recordAudio(track)
        waitUntil({ "no recording: ${vm.notice.value}" }) { (vm.audioRecording.value?.seconds ?: 0f) > 1f }
        val tmp = File(store.folder(id), "project.json.tmp")
        if (full) File(tmp.apply { delete(); mkdirs() }, "full").writeText("x")
        vm.stopAudioRecording()
        waitUntil({ "the take never ends: ${vm.notice.value}" }) { !vm.takeSaving.value }
        assertTrue("the take is on its track", vm.project.value.audioTracks.first { it.id == track }.clip != null)
        assertEquals("the take waits", if (full) 1 else 0, PendingTakes.read(store.folder(id)).size)
        tmp.deleteRecursively()
        vm.undo()
        assertEquals("undone", null, vm.project.value.audioTracks.first { it.id == track }.clip)
        vm.flush()
        pass(500)
        return reopened(track)
    }

    @Test
    fun control_aTakeUndoneStaysUndone() = assertEquals(null, undoneThenReopened(full = false).clip)

    @Test
    fun aTakeUndoneStaysUndoneAfterAFullPhone() = assertEquals(null, undoneThenReopened(full = true).clip)
}
