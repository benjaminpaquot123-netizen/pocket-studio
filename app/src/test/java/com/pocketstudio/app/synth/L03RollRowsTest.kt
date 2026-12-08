package com.pocketstudio.app.synth

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot L03, SONS-40 (tour 9: « rouleau très petit, notes hors vue », a bass's octave not in sight): the note grid gives
 * enough rows to see a melody on a phone and on a tablet held upright, from the room the screen gives.
 */
class L03RollRowsTest {
    private fun rows(height: androidx.compose.ui.unit.Dp, row: Float) = (height.value / row).toInt()

    @Test
    fun aTallPhoneShowsTwoOctavesOfRows() {
        // A 392 x 852 dp phone held upright: about 700 dp left to the screen under the app's bars.
        val h = notesRollHeight(700.dp, landscape = false, tabletUpright = false)
        assertTrue("a phone shows ${rows(h, 20f)} rows of 20 dp, two octaves (24) asked", rows(h, 20f) >= 24)
    }

    @Test
    fun aSmallPhoneKeepsItsRoll() {
        val h = notesRollHeight(520.dp, landscape = false, tabletUpright = false)
        assertTrue("a small phone's roll shrank to $h", h >= 380.dp)
    }

    @Test
    fun aTabletUprightShowsAnOctaveAndMoreWithTheKeyboard() {
        // An 8.7" tablet held upright (600 x 960 dp): about 880 dp left.
        val h = notesRollHeight(880.dp, landscape = false, tabletUpright = true)
        assertTrue("a tablet shows ${rows(h, 28f)} rows of 28 dp, an octave and more (16) asked", rows(h, 28f) >= 16)
    }
}
