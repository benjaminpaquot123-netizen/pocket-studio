package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakePhase
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.Hit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-23: replays of CHERCHE-18. */
@RunWith(RobolectricTestRunner::class)
class C18t23PriseRejoueeTest {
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
}
