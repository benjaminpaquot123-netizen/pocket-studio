package com.pocketstudio.app.rhythm

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot REP-DEMO, C18-rythme-60: « Une coupe que j'enlève pendant une nouvelle recherche ne revient pas. » */
class RepDemoCoupesTest {
    /** The cuts when the search began, and the attacks it finds. */
    private val was = SlicerUi("a.wav", markers = listOf(0f, 0.3f, 0.6f), busy = true)
    private val found = listOf(0f, 0.3f, 0.45f, 0.6f)

    @Test
    fun aCutTakenAwayDuringTheSearchStaysAway() {
        val now = was.copy(markers = listOf(0f, 0.6f))
        assertEquals(listOf(0f, 0.45f, 0.6f), cutsAfterSearch(found, was, now, 16))
    }

    /** The search looks at the sound again: the same attack may come back a hair beside. */
    @Test
    fun theSameAttackFoundAHairBesideStaysAwayToo() {
        val now = was.copy(markers = listOf(0f, 0.6f))
        assertEquals(listOf(0f, 0.6f), cutsAfterSearch(listOf(0f, 0.301f, 0.6f), was, now, 16))
    }

    @Test
    fun control_nothingTouchedEveryAttackIsThere() {
        assertEquals(found, cutsAfterSearch(found, was, was, 16))
    }

    @Test
    fun control_aCutPlacedDuringTheSearchStays() {
        val now = was.copy(markers = listOf(0f, 0.2f, 0.3f, 0.6f), placed = listOf(0.2f))
        assertEquals(listOf(0f, 0.2f, 0.3f, 0.45f, 0.6f), cutsAfterSearch(found, was, now, 16))
    }
}
