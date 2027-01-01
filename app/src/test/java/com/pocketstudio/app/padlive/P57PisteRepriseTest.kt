package com.pocketstudio.app.padlive

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot P-57, S-20-8: « Je refais une version avec des pads : elle ne prend pas chaque fois une nouvelle piste audio sur les huit. » */
@RunWith(RobolectricTestRunner::class)
class P57PisteRepriseTest : P57PadBench() {
    private fun take(vm: com.pocketstudio.app.rhythm.RhythmViewModel) {
        begin(vm)
        touch(vm, 17, 0)
        end(vm)
        written(vm)
    }

    @Test
    fun threeVersionsWithPadsUseOneTrack() {
        val vm = ready()
        repeat(3) { take(vm) }
        val track = padTracks(vm.project.value).single()
        assertTrue("the last one plays", track.clip != null)
        assertEquals("the others wait in « Prises »", 2, track.otherTakes.size)
    }

    /** One undo takes the last version back, its pads with it. */
    @Test
    fun undoneTheVersionBeforePlaysAgain() {
        val vm = ready()
        take(vm)
        val first = padTracks(vm.project.value).single().clip
        take(vm)
        vm.undo()
        idle()
        assertEquals(first, padTracks(vm.project.value).single().clip)
    }

    /** Control: takes that follow one another both play: each on its track. */
    @Test
    fun control_takesInARowKeepBoth() {
        val vm = ready()
        take(vm)
        vm.setTakeAppend(true)
        take(vm)
        assertEquals(2, padTracks(vm.project.value).count { it.clip != null })
    }
}
