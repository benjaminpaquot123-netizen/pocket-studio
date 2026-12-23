package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.*
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-80: the card of a take counts the hits that are new in the grid. */
@RunWith(RobolectricTestRunner::class)
class C18t80PriseTrioletTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Pad 1 has a triplet on its cells 5 and 6. */
    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also {
            it.playingForTest = true
            it.session.edit { p -> p.copy(drums = DrumPattern(steps = 16).toggle(1, 4).withSpread(1, 4, 3, 2)) }
            assertEquals("a triplet on two cells", 2, it.project.value.drums.lanes[1].hits[4]!!.span)
        }
    }

    private fun RhythmViewModel.at(step: Double) { recordPositionForTest = step; playedClockForTest = step }

    private fun RhythmViewModel.hits() = project.value.drums.lanes[1].hits

    private fun saidIsWritten(step: Double) {
        val vm = vm()
        val before = vm.hits()
        vm.recordTake(TakeSource.PADS)
        vm.at(step); vm.hitPad(1)
        vm.recordTake(TakeSource.PADS)
        assertEquals("hits said = hits written", (vm.hits().keys - before.keys).size, vm.noteTake.value?.hits ?: 0)
    }

    @Test
    fun theHitInsideATripletIsNotOnlySaid() = saidIsWritten(5.0)

    private val said = "Ta prise n'a ajouté aucun coup : la grille avait déjà ceux que tu as joués."

    @Test
    fun aTakeThatAddsNoHitSaysSo() {
        val vm = vm()
        vm.recordTake(TakeSource.PADS)
        vm.at(5.0); vm.hitPad(1)
        vm.recordTake(TakeSource.PADS)
        assertEquals(said, vm.notice.value)
    }

    @Test
    fun keepingHitsAlreadyThereSaysSoWithoutACard() {
        val vm = vm()
        vm.at(0.0); vm.hitPad(1)
        vm.at(8.0); vm.keepPlayed()
        assertEquals("the first time it is new", 1, vm.noteTake.value?.hits)
        vm.keepNoteTake()
        vm.at(100.0); vm.hitPad(1)
        vm.at(108.0); vm.keepPlayed()
        assertEquals("no card", null, vm.noteTake.value)
        assertEquals(said, vm.notice.value)
    }

    @Test
    fun control_aHitElsewhereIsSaidAndWritten() = saidIsWritten(8.0)
}
