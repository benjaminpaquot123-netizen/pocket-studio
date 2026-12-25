package com.pocketstudio.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot L28, REV-110: the remix switched off in a part still showed its four stems lit in the song's drawing.
 * Acceptance: « Une colonne Remix coupée n'apparaît plus dans la bande du morceau. »
 */
class L28RemixMutedColumnTest {
    @Test
    fun aRemixSwitchedOffInAPartDarkensItsStemsToo() {
        val off = SongPart(0, muted = setOf(SongPart.REMIX))
        assertFalse(off.shows(SongPart.REMIX))
        for (stem in 0 until Remix.STEMS) assertFalse("stem $stem dark with its remix", off.shows(Remix.stemKey(stem)))
        assertTrue("other tracks untouched", off.shows("drums"))
    }

    @Test
    fun aRemixOnShowsItsStems() {
        val on = SongPart(0)
        for (stem in 0 until Remix.STEMS) assertTrue(on.shows(Remix.stemKey(stem)))
        assertFalse("a stem muted on its own stays dark", SongPart(0, muted = setOf(Remix.stemKey(1))).shows(Remix.stemKey(1)))
    }
}
