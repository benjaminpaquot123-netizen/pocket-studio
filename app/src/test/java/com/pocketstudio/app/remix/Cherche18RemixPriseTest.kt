package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakePhase
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.Hit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone remix (red tests, nothing repaired): what a take says it wrote is what it wrote. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixPriseTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true }
    }

    @Test
    fun aTakeThatReplaysHitsAlreadyThereIsNotSaidToBeEmpty() {
        val vm = vm()
        vm.session.edit { p -> p.copy(drums = p.drums.copy(lanes = p.drums.lanes.toMutableList().also { it[0] = it[0].copy(hits = mapOf(4 to Hit(0.9f))) })) }
        vm.recordTake(TakeSource.PADS)
        vm.recordPositionForTest = 4.1
        vm.midiNote(9, 36, 0.6f, true)
        vm.recordTake(TakeSource.PADS)
        assertEquals("the hit was played again, softer", 0.6f, vm.project.value.drums.lanes[0].hits[4]!!.velocity)
        assertFalse("« Rien n'a été joué pendant la prise. » although a hit changed", vm.takeEmpty.value)
        assertEquals("« Garder » or « Refaire » is offered", TakePhase.DONE, vm.noteTake.value?.phase)
    }

    @Test
    fun aNotePlayedAgainOnEachPassIsCountedOnce() {
        val vm = vm()
        vm.recordTake(TakeSource.KEYS)
        repeat(4) {
            vm.recordPositionForTest = 1.0
            vm.synthNoteOn(60, 0.8f)
            vm.recordPositionForTest = 2.0
            vm.synthNoteOff(60)
        }
        vm.recordTake(TakeSource.KEYS)
        assertEquals("one note on the track", 1, vm.project.value.synthNotes.notes.size)
        assertEquals("the take's card counts what is there", 1, vm.noteTake.value?.notes)
    }
}
