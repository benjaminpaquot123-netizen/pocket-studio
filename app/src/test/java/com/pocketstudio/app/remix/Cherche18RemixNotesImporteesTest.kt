package com.pocketstudio.app.remix

import android.app.Application
import android.content.Context
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
import com.pocketstudio.separation.BasicPitch
import com.pocketstudio.separation.PitchNote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** The model that hears the notes, in its place: it answers when the test lets it. */
@Implements(BasicPitch::class)
class HeldPitch {
    @Implementation
    fun transcribe(model: File, mono: FloatArray, sampleRate: Int): List<PitchNote> {
        started.countDown()
        check(gate.await(30, TimeUnit.SECONDS)) { "never let go" }
        return listOf(PitchNote(0.0, 0.5, 72, 0.9f), PitchNote(0.5, 1.0, 74, 0.9f))
    }

    companion object {
        @Volatile var started = CountDownLatch(1)
        @Volatile var gate = CountDownLatch(1)
    }
}

/** A second of sound for any file (no codec here). */
@Implements(AudioDecoder::class)
class OneSecond {
    @Implementation
    fun decode(context: Context, uri: Uri): Pcm = Pcm(FloatArray(48_000) { 0.1f }, 1, 48_000)
}

/** CHERCHE-18, zone remix (red test, nothing repaired): where the notes heard in a sound go. */
@RunWith(RobolectricTestRunner::class)
@Config(shadows = [HeldPitch::class, OneSecond::class], instrumentedPackages = ["com.pocketstudio.separation", "com.pocketstudio.app.audio"])
class Cherche18RemixNotesImporteesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun hold() {
        HeldPitch.started = CountDownLatch(1)
        HeldPitch.gate = CountDownLatch(1)
    }

    /** Two instrument tracks, the second with a tune of its own; the sound given on the first. Returns the notes of both at the end. */
    private fun heard(meanwhile: (RhythmViewModel, Int) -> Unit): Pair<List<Note>, List<Note>> {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.addTrack()
        val second = vm.project.value.instrumentTracks.last().id
        vm.selectTrack(second)
        vm.addNote(MINE)
        vm.selectTrack(0)
        vm.transcribeFile(Uri.parse("content://test/tune"))
        assertTrue("the notes are being heard", HeldPitch.started.await(30, TimeUnit.SECONDS))
        meanwhile(vm, second)
        HeldPitch.gate.countDown()
        val until = System.currentTimeMillis() + 30_000
        while (vm.transcription.value != SampleTask.Idle) {
            assertTrue("${vm.transcription.value}", System.currentTimeMillis() < until && vm.transcription.value !is SampleTask.Failed)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
        val p = vm.project.value
        return p.track(0).notes.notes to p.track(second).notes.notes
    }

    @Test
    fun control_theNotesGoOnTheTrackShown() {
        val (first, second) = heard { _, _ -> }
        assertEquals(listOf(72, 74), first.map { it.pitch })
        assertEquals(listOf(MINE), second)
    }

    @Test
    fun theNotesGoOnTheTrackTheyWereAskedForEvenIfAnotherIsShownMeanwhile() {
        val (first, second) = heard { vm, other -> vm.selectTrack(other) }
        assertEquals("the other track's own tune was replaced", listOf(MINE), second)
        assertEquals(listOf(72, 74), first.map { it.pitch })
    }

    private companion object {
        val MINE = Note(4 * NoteClip.TICKS_PER_STEP, NoteClip.TICKS_PER_STEP, 48)
    }
}
