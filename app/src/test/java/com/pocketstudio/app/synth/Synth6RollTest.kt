package com.pocketstudio.app.synth

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot SYNTH-6, SONS-40: the note grid (tablet, phone, bass) shows enough rows to see my melody, even in « Tout voir ».
 * A tall phone kept 380 dp (19 rows of 20 dp: a bass and its lead out of sight); an upright tablet kept 300 dp above
 * its keyboard (10 rows of 28 dp).
 */
class Synth6RollTest {
    @Test
    fun aTallPhoneGridShowsTwoOctavesOfRows() {
        val h = notesRollHeight(780.dp, landscape = false, tabletUpright = false, tuto = false)
        assertTrue("a 780 dp phone box: the grid is $h, two octaves of 20 dp rows need 480 dp", h >= 480.dp)
        assertTrue("never taller than the page's box (T12-18)", h <= 780.dp - 48.dp)
    }

    @Test
    fun aSmallBoxKeepsTheT1218Cap() {
        assertEquals(172.dp, notesRollHeight(220.dp, landscape = false, tabletUpright = false, tuto = false))
        assertEquals(380.dp, notesRollHeight(500.dp, landscape = false, tabletUpright = false, tuto = false))
    }

    @Test
    fun theTutorialKeepsItsFrame() {
        assertEquals(380.dp, notesRollHeight(780.dp, landscape = false, tabletUpright = false, tuto = true))
    }

    @Test
    fun anUprightTabletGridKeepsSixteenRowsOverItsKeyboard() {
        // 880 dp: 400 dp left over the keyboard (14 rows): the grid takes the screen instead, keyboard a scroll away.
        val h = notesRollHeight(880.dp, landscape = false, tabletUpright = true, tuto = false)
        assertTrue("an upright tablet's grid is $h: 16 rows of 28 dp need 448 dp", h >= 448.dp)
        assertEquals(640.dp, notesRollHeight(1280.dp, landscape = false, tabletUpright = true, tuto = false))
    }
}
