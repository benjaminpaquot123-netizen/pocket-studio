package com.pocketstudio.app.session

import com.pocketstudio.model.SongPart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot L28, acidcore gêne 12: a part said « × 16 », the next « 32 mes. », and − / + were grey on the second without a
 * reason. Acceptance: « Chaque partie dit sa longueur en mesures de la même façon, et − / + changent la longueur de
 * toutes les parties. »
 */
class L28PartLengthWordsTest {
    @Test
    fun everyPartSaysItsLengthInBarsFirst() {
        val repeated = partLengthWords(SongPart(0, 4), 16)
        val own = partLengthWords(SongPart(0, 1, bars = 32), 32)
        assertTrue(repeated, repeated.startsWith("16 mes."))
        assertTrue(own, own.startsWith("32 mes."))
        assertTrue("the repeats still said: $repeated", repeated.contains("× 4") || repeated.contains("× 4"))
        assertFalse("one time is not said: ${partLengthWords(SongPart(0, 1), 4)}", partLengthWords(SongPart(0, 1), 4).contains("×"))
    }

    @Test
    fun minusAndPlusChangeAPartOfItsOwnLength() {
        val own = SongPart(0, 1, bars = 32)
        assertEquals(PartIntent.Bars(33), own.lengthStep(32, +1))
        assertEquals(PartIntent.Bars(31), own.lengthStep(32, -1))
        assertEquals("one bar at least", null, SongPart(0, 1, bars = 1).lengthStep(1, -1))
        assertEquals("repeats go through their own way", null, SongPart(0, 2).lengthStep(8, +1))
    }
}
