package com.pocketstudio.app.padlive

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot P-57, N-20-2: « Je change la longueur d'une boucle live pendant ma prise : la prise gardée joue la nouvelle longueur à partir de là. » */
@RunWith(RobolectricTestRunner::class)
class P57LongueurBoucleTest : P57PadBench() {
    /** One bar per pass from step 32; at 85 the loop becomes two bars long: the engine plays the new length from this pass, begun at 80. */
    @Test
    fun aLoopMadeLongerPlaysItsNewLengthFromThere() {
        val vm = ready()
        begin(vm)
        touch(vm, 17, 0)
        sink.clock = 85
        vm.setLiveBeats(0, 8)
        idle()
        end(vm, 140)
        written(vm)
        val take = PerfExport.takeOf(vm.project.value)!!
        val played = take.spans.sortedBy { it.from }.map { Triple(it.from.toInt(), it.until.toInt(), take.clips[it.pad]!!.beats) }
        assertEquals(listOf(Triple(32, 80, 4), Triple(80, take.end, 8)), played)
    }

    /** Control: the length changed before the pad starts: one length only. */
    @Test
    fun control_changedBeforeTheTouch() {
        val vm = ready()
        begin(vm)
        vm.setLiveBeats(0, 8)
        idle()
        touch(vm, 17, 0)
        end(vm, 140)
        written(vm)
        val take = PerfExport.takeOf(vm.project.value)!!
        assertEquals(listOf(8), take.spans.map { take.clips[it.pad]!!.beats }.distinct())
    }
}
