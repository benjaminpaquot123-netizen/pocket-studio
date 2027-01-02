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
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Scale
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

/**
 * C18T-N5, C18-rythme-268: « Clavier MIDI débranché pendant une prise : deux touches ramenées à la même note par la gamme
 * sont toutes les deux lâchées, la note ne dure pas jusqu'à la fin. »
 */
@RunWith(RobolectricTestRunner::class)
class C18tN5UnpluggedTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val t = NoteClip.TICKS_PER_STEP

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    /** ● Clavier, [keys] pressed two steps apart and held, [gone] at step 5, the take stopped at step 8. */
    private fun heldUntil(vararg keys: Int, gone: (MidiViewModel) -> Unit): List<Triple<Int, Int, Int>> {
        NativeEngine.sink = BenchEngine()
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.playingForTest = true }
        fun at(step: Double) { vm.recordPositionForTest = step; vm.playedClockForTest = step }
        fun pass() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        val midi = MidiViewModel(app)
        midi.harmony = Harmony(0, Scale.Major, lock = true)
        val scope = CoroutineScope(Dispatchers.Unconfined)
        scope.launch {  // as AppRoot hands them over
            midi.commands.collect { c -> if (c is MidiCommand.Note) vm.midiNote(c.channel, c.pitch, c.velocity, c.on) }
        }
        try {
            at(0.0)
            vm.recordTake(TakeSource.KEYS)
            keys.forEachIndexed { i, key ->
                at(2.0 * i)
                midi.receiveForTest(byteArrayOf(0x90.toByte(), key.toByte(), 100))
                pass()
            }
            at(5.0)
            gone(midi)
            pass()
            at(8.0)
            vm.recordTake(TakeSource.KEYS)
            return vm.project.value.synthNotes.notes.map { Triple(it.pitch, it.start, it.length) }.sortedBy { it.second }
        } finally {
            scope.cancel()
        }
    }

    private fun controller(number: Int): (MidiViewModel) -> Unit = { it.receiveForTest(byteArrayOf(0xB0.toByte(), number.toByte(), 0)) }

    private val both = listOf(Triple(60, 0, 2 * t), Triple(60, 2 * t, 3 * t))

    @Test
    fun unpluggedWithTwoKeysOnOneNoteTheNoteEndsThere() = assertEquals(both, heldUntil(60, 61) { it.disconnect() })

    @Test
    fun allNotesOffWithTwoKeysOnOneNoteTheNoteEndsThere() = assertEquals(both, heldUntil(60, 61, gone = controller(123)))

    @Test
    fun allSoundOffWithTwoKeysOnOneNoteTheNoteEndsThere() = assertEquals(both, heldUntil(60, 61, gone = controller(120)))

    @Test
    fun control_oneKeyEndsWhereItIsUnplugged() = assertEquals(listOf(Triple(60, 0, 5 * t)), heldUntil(60) { it.disconnect() })

    @Test
    fun control_twoNotesEndWhereTheyAreUnplugged() =
        assertEquals(listOf(Triple(60, 0, 5 * t), Triple(62, 2 * t, 3 * t)), heldUntil(60, 62) { it.disconnect() })
}
