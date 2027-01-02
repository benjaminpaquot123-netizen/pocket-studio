package com.pocketstudio.app.rhythm

import com.pocketstudio.model.SongPart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner


/**
 * Lot P-55: two defects already gone before the lot, kept that way.
 * S-78-2: « Une scène jouée une seule fois, que j'allonge en route, va jusqu'à sa nouvelle fin. »
 * S-78-1: « Je coupe une partie avant la tête de lecture : la musique continue sans repartir en arrière. »
 */
@RunWith(RobolectricTestRunner::class)
class P55DejaLaTest : P55Song() {
    @Test
    fun aScenePlayedOnceMadeLongerGoesToItsNewEnd() {
        val vm = open(1, emptyList())
        vm.setSongLoops(false)
        vm.toggleWholeSong()
        idle(1_000)
        assertTrue("it plays", vm.transport.value.playing)
        vm.setDrumBars(2)
        idle(2_500)
        assertTrue("past its old end", vm.transport.value.playing)
        idle(1_000)
        assertTrue("stopped at its new end", !vm.transport.value.playing)
    }

    @Test
    fun aPartCutBehindThePlayheadGoesOn() {
        val vm = open(2, listOf(SongPart(0, repeats = 4), SongPart(1)))
        vm.toggleSong()
        idle(5_000)
        vm.splitSongPart(0, 1)
        idle(100)
        assertEquals("the second half is on, at its second bar", 1, vm.sessionUi.value.songIndex)
        assertEquals("the song's place did not move", 40, engine.songStep())
        idle(3_200)
        assertEquals("the next part comes when it was due", 2, vm.sessionUi.value.songIndex)
    }
}
