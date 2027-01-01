package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Note
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.fillAtEnd
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** P-47, S-80-3: a cell launched by hand over its own part, already playing at its fourth bar: a take is written where it is heard. */
@RunWith(RobolectricTestRunner::class)
class P47CelluleLanceeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val inst = SongPart.inst(0)

    private fun fresh(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true }
    }

    /** The engine on part [index] since song step [at]: every track's loop began where the part says (setSlotOffset). */
    private fun RhythmViewModel.swapped(index: Int, at: Int) {
        val p = project.value
        songPartSwappedForTest(index, IntArray(LiveSlots.COUNT * 3) { i ->
            when (i % 3) { 0 -> LiveSlots.ROW_TAG; 1 -> LiveSlots.NO_LAUNCH; else -> at - p.song[index].fromBars(LiveSlots.key(i / 3)) * p.stepsPerBar }
        })
    }

    @Test
    fun aCellLaunchedByHandIsWrittenFromItsOwnStart() {
        val vm = fresh()
        vm.session.edit { p -> p.copy(drums = p.drums.withSteps(64), synthNotes = p.synthNotes.copy(steps = 64), song = listOf(SongPart(0, bars = 4))).fillAtEnd(0) }
        vm.toggleRecord()
        vm.swapped(0, 0)
        vm.swapped(1, 48)
        vm.launchPad(inst, 0)
        vm.liveLaunchedForTest(LiveSlots.of(inst)!!, 0, 64)
        vm.recordPositionForTest = 2.0
        vm.recordNoteOn(60, 0.8f)
        vm.recordPositionForTest = 4.0
        vm.recordNoteOff(60)
        assertEquals(listOf(Note(2 * 24, 48, 60, 0.8f)), vm.project.value.allScenes[0].synthNotes.notes)
    }
}
