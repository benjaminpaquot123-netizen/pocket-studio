package com.pocketstudio.app.padlive

import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.app.rhythm.audioJob
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot P-57, S-20-5: « Je pose une prise en brique pendant que ses pads s'écrivent : l'appli reste « occupée » jusqu'au bout. » */
@RunWith(RobolectricTestRunner::class)
class P57OccupeeTest : P57PadBench() {
    /** A long placing under way (held by a gate) while a take's pads come to be written. */
    @Test
    fun theAppStaysBusyUntilTheBrickIsThere() {
        val vm = ready()
        begin(vm)
        touch(vm, 17, 0)
        val gate = CompletableDeferred<Unit>()
        var placed = false
        vm.audioJob("Pose du son…") { gate.await(); placed = true }
        end(vm)
        var early = false
        val until = System.currentTimeMillis() + 2_000
        while (System.currentTimeMillis() < until && !early) {
            idle()
            if (vm.sampleTask.value !is SampleTask.Busy) early = true
            Thread.sleep(10)
        }
        assertFalse("the app says it is done before the brick is there", early)
        gate.complete(Unit)
        settle { placed && padTracks(vm.project.value).any { it.clip != null } && vm.sampleTask.value is SampleTask.Idle }
        assertTrue("the brick is there", placed)
        assertTrue("and the pads are written too", padTracks(vm.project.value).any { it.clip != null })
        assertTrue(vm.sampleTask.value is SampleTask.Idle)
    }
}
