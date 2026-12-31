package com.pocketstudio.app.padlive

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot P-57, S-20-7: « Je ferme le morceau pendant « Écriture des pads live… » : mes pads sont gardés, ou l'appli me prévient. » */
@RunWith(RobolectricTestRunner::class)
class P57FermePendantPadsTest : P57PadBench() {
    @Test
    fun theProjectClosedWhileThePadsAreWrittenKeepsThem() {
        val vm = ready()
        begin(vm)
        touch(vm, 17, 0)
        end(vm)
        assertTrue("control: being written", vm.padsWritings.any { it.job?.isActive == true })
        close()
        val again = open()
        settle { again.project.value.liveTake.isNotEmpty() }
        val p = again.project.value
        assertTrue("the pads are on their track: ${p.audioTracks}", padTracks(p).any { it.clip != null })
        assertTrue("and can be split", PerfExport.takeOf(p) != null)
    }

    /** Control: closed once they are written, nothing is written twice. */
    @Test
    fun control_closedOnceWritten() {
        val vm = ready()
        begin(vm)
        touch(vm, 17, 0)
        end(vm)
        written(vm)
        close()
        val again = open()
        settle { again.project.value.liveTake.isNotEmpty() }
        assertEquals(1, padTracks(again.project.value).size)
    }
}
