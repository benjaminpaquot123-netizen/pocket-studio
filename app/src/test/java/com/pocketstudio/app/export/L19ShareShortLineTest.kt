package com.pocketstudio.app.export

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Lot L19, LOT-AIDE-1 (REV-222): the Mode simple's share sheet says when the volume aimed at is not reached (the master
 * stops before crushing the hits), in the same words as the export's report; nothing when it is reached.
 */
class L19ShareShortLineTest {
    // Lot P-03, V2-198 replaces « the reason alone »: « Je lis « moins fort que la cible » : la raison et le geste à faire sont écrits à côté. »
    private val whyAndWhatToDo get() = TargetReach.why() + " Pour t'en approcher : baisse un peu les graves."

    @Test
    fun aWholeSongTargetMissedAtTheCapSaysHowLoudAndWhy() {
        assertEquals(
            TargetReach.words(-12.0, -9.0) + " " + whyAndWhatToDo,
            shareShortLine(lufs = -12.0, targetLufs = -9.0, lossDb = 6.0, wholeSong = true),
        )
    }

    @Test
    fun aDropTargetAtItsCapSaysWhy() {
        assertEquals(whyAndWhatToDo, shareShortLine(lufs = -13.0, targetLufs = -8.5, lossDb = 3.0, wholeSong = false))
    }

    @Test
    fun reachedOrRoomLeftSaysNothing() {
        assertNull(shareShortLine(lufs = -9.2, targetLufs = -9.0, lossDb = 6.0, wholeSong = true))
        assertNull(shareShortLine(lufs = -12.0, targetLufs = -9.0, lossDb = 2.0, wholeSong = true))
        assertNull(shareShortLine(lufs = -13.0, targetLufs = -8.5, lossDb = 1.5, wholeSong = false))
        assertNull(shareShortLine(lufs = -12.0, targetLufs = null, lossDb = null, wholeSong = true))
    }
}
