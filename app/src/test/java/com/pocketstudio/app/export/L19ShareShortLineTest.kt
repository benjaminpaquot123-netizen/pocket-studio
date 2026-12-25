package com.pocketstudio.app.export

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Lot L19, LOT-AIDE-1 (REV-222): the Mode simple's share sheet says when the volume aimed at is not reached (the master
 * stops before crushing the hits), in the same words as the export's report; nothing when it is reached.
 */
class L19ShareShortLineTest {
    @Test
    fun aWholeSongTargetMissedAtTheCapSaysHowLoudAndWhy() {
        assertEquals(
            TargetReach.words(-12.0, -9.0) + " " + TargetReach.why(),
            shareShortLine(lufs = -12.0, targetLufs = -9.0, lossDb = 6.0, wholeSong = true),
        )
    }

    @Test
    fun aDropTargetAtItsCapSaysWhy() {
        assertEquals(TargetReach.why(), shareShortLine(lufs = -13.0, targetLufs = -8.5, lossDb = 3.0, wholeSong = false))
    }

    @Test
    fun reachedOrRoomLeftSaysNothing() {
        assertNull(shareShortLine(lufs = -9.2, targetLufs = -9.0, lossDb = 6.0, wholeSong = true))
        assertNull(shareShortLine(lufs = -12.0, targetLufs = -9.0, lossDb = 2.0, wholeSong = true))
        assertNull(shareShortLine(lufs = -13.0, targetLufs = -8.5, lossDb = 1.5, wholeSong = false))
        assertNull(shareShortLine(lufs = -12.0, targetLufs = null, lossDb = null, wholeSong = true))
    }
}
