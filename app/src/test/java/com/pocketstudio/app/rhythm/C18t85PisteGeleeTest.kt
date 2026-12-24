package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.sin

/** C18T-85, taken from the « cherche » seats: a passage redone on a frozen sound. Red before the lot's repair. */
@RunWith(RobolectricTestRunner::class)
class C18t85PisteGeleeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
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

    private val tone = Pcm(FloatArray(4 * 48_000) { sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000)

    /** A two-bar song at 120 BPM whose synth is frozen into « a.wav » (4 s). */
    private fun frozen(): RhythmViewModel {
        val base = Project(tempoBpm = 120.0, synthNotes = NoteClip(16, listOf(Note(0, 24, 60))), song = List(2) { SongPart(0) })
        val p = Freeze.frozen(base, 0, "a.wav", 4.0, "❄ Basse")!!
        val id = "c18g-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, p.copy(name = id))
        val folder = File(store.folder(id), "samples").apply { mkdirs() }
        FloatWav.write(File(folder, "a.wav"), tone)
        CurrentProject.set(app, id)
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        waitUntil({ "the project never opened" }) { vm.project.value.name == id }
        pass(300)
        assertTrue("frozen at the start", Freeze.isFrozen(vm.project.value, 0))
        return vm
    }

    /** Chief's decision on C18-rythme-327: the passage is refused, in words, before the microphone opens. */
    @Test
    fun aPassageOnAFrozenSoundIsRefusedInWords() {
        val vm = frozen()
        val before = vm.project.value.audioTracks
        vm.recordPunch(before[0].id, 1, 1)
        val opened = vm.audioRecording.value
        // (never left recording for the test after this one)
        if (opened != null) vm.stopAudioRecording()
        assertNull("the microphone opened", opened)
        val said = vm.notice.value.orEmpty()
        assertTrue("« $said »", said.contains("Dégeler"))
        pass(3_000)
        assertNull("the microphone opened later", vm.audioRecording.value)
        assertEquals("nothing moved", before, vm.project.value.audioTracks)
        assertTrue("still frozen", Freeze.isFrozen(vm.project.value, 0))
        vm.unfreezeTrack(0)
        pass(200)
        assertFalse(Freeze.isFrozen(vm.project.value, 0))
    }

    /** A whole new take there does give the instrument back. */
    @Test
    fun control_aNewTakeOnAFrozenSoundGivesTheInstrumentBack() {
        val vm = frozen()
        val t = vm.project.value.audioTracks[0]
        assertFalse(Freeze.isFrozen(vm.project.value.withTake(PendingTake(track = t.id, file = "b.wav", name = "Voix", seconds = 4.0, start = 0, song = true, bpm = 120.0, replaces = "a.wav")), 0))
    }

}
