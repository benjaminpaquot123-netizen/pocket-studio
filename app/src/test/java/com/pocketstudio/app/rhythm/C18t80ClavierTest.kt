package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.midi.MidiCommand
import com.pocketstudio.app.midi.MidiViewModel
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-80: every note of a plugged keyboard is in the take, with its length. */
@RunWith(RobolectricTestRunner::class)
class C18t80ClavierTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val t = NoteClip.TICKS_PER_STEP

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun vm(prepare: (Project) -> Project = { it }): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true; it.session.edit { p -> prepare(p) } }
    }

    private fun RhythmViewModel.at(step: Double) { recordPositionForTest = step; playedClockForTest = step }

    private fun NoteClip.spans() = notes.map { Triple(it.pitch, it.start, it.length) }.sortedBy { it.second }

    /** ● Clavier: C then C sharp, the first let go once the second is down (a legato), scale lock on or off. */
    private fun legato(lock: Boolean): List<Triple<Int, Int, Int>> {
        NativeEngine.sink = BenchEngine()
        val vm = vm()
        val midi = MidiViewModel(app)
        midi.harmony = Harmony(0, Scale.Major, lock = lock)
        val scope = CoroutineScope(Dispatchers.Unconfined)
        scope.launch {  // as AppRoot hands them over
            midi.commands.collect { c -> if (c is MidiCommand.Note) vm.midiNote(c.channel, c.pitch, c.velocity, c.on) }
        }
        fun key(step: Double, on: Boolean, pitch: Int) {
            vm.at(step)
            midi.receiveForTest(byteArrayOf(if (on) 0x90.toByte() else 0x80.toByte(), pitch.toByte(), if (on) 100 else 0))
            pass(50)
        }
        try {
            vm.recordTake(TakeSource.KEYS)
            key(0.0, true, 60)
            key(2.0, true, 61)
            key(3.0, false, 60)
            key(5.0, false, 61)
            vm.at(8.0)
            vm.recordTake(TakeSource.KEYS)
            return vm.project.value.synthNotes.spans()
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun twoKeysOnTheSameNoteOfTheScaleAreBothInTheTake() =
        assertEquals(listOf(Triple(60, 0, 2 * t), Triple(60, 2 * t, 3 * t)), legato(lock = true))

    @Test
    fun control_theSameKeysWithoutTheScaleLock() =
        assertEquals(listOf(Triple(60, 0, 3 * t), Triple(61, 2 * t, 3 * t)), legato(lock = false))

    /** The keys page left with a key down (all is silent): the next presses of that note have their own length. */
    @Test
    fun aNoteCutByLeavingTheKeysHoldsNoLaterOne() {
        val vm = vm()
        vm.recordTake(TakeSource.KEYS)
        vm.at(0.0); vm.synthNoteOn(60, 0.8f)
        vm.at(2.0); vm.synthAllOff()
        vm.at(4.0); vm.synthNoteOn(60, 0.8f)
        vm.at(5.0); vm.synthNoteOff(60)
        vm.at(8.0)
        vm.recordTake(TakeSource.KEYS)
        assertEquals(listOf(Triple(60, 0, 2 * t), Triple(60, 4 * t, t)), vm.project.value.synthNotes.spans())
    }

    /** Free playing, a MIDI key held one step, the track changed under it or not, « Garder » eleven steps later. */
    private fun keptLength(changed: Boolean): Int {
        val vm = vm { it.addTrack("Deux", 0)!! }
        val first = vm.selectedTrack.value
        val second = vm.project.value.instrumentTracks.last().id
        vm.at(0.0); vm.midiNote(0, 60, 0.8f, true)
        if (changed) vm.selectTrack(second)
        vm.at(1.0); vm.midiNote(0, 60, 0f, false)
        vm.at(12.0); vm.keepPlayed()
        val clip = vm.project.value.instrumentTracks.first { it.id == first }.notes
        return clip.notes.single { it.pitch == 60 }.length
    }

    @Test
    fun aKeyLetGoOnAnotherTrackEndsInWhatIsKept() = assertEquals("ticks", t, keptLength(changed = true))

    @Test
    fun control_aKeyLetGoOnItsTrackEndsInWhatIsKept() = assertEquals("ticks", t, keptLength(changed = false))
}
