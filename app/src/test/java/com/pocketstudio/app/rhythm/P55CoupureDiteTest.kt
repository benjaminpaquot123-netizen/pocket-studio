package com.pocketstudio.app.rhythm

import com.pocketstudio.model.SongPart
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner


/**
 * Lot P-55: a repeated part is named with its place.
 * S-annuler-3: « J'écoute une partie répétée : le message dit laquelle joue. »
 */
@RunWith(RobolectricTestRunner::class)
class P55CoupureDiteTest : P55Song() {
    @Test
    fun cuttingATrackInARepeatedPartSaysWhichOne() {
        val vm = open(2, listOf(SongPart(0), SongPart(1), SongPart(0)))
        vm.renameScene(0, "Refrain")
        fun said(index: Int): String {
            vm.togglePartTrack(index, SongPart.DRUMS)
            return vm.done.value.orEmpty().also { idle(100) }
        }
        val first = said(0)
        val last = said(2)
        assertTrue(first, "Refrain" in first && "ne joue plus" in first)
        assertNotEquals("the two Refrains are told apart", first, last)
        assertTrue("its rank in the song: $last", "3" in last)
        assertTrue("played again there: ${said(2)}", "3" in vm.done.value.orEmpty())
    }
}
