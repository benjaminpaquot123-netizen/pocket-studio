package com.pocketstudio.app.mixer

import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.partView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot REP-MIX, T12-74: « Qui joue où » names only the tracks with notes or a sound in that part. */
@RunWith(RobolectricTestRunner::class)
class RepMixWhoPlaysTest {
    @Test
    fun anEmptyProjectPlaysNothing() {
        val who = whoPlaysWhere(Project().copy(song = listOf(SongPart(0))).sanitized())
        assertEquals("empty tracks named: $who", emptyList<String>(), who.single().second)
    }

    @Test
    fun eachPartNamesTheTracksWithSomethingInIt() {
        val p = com.pocketstudio.app.nav.acidTechnoSong()
        val who = whoPlaysWhere(p)
        assertEquals(p.song.size, who.size)
        assertTrue("nobody plays anywhere: $who", who.any { it.second.isNotEmpty() })
        p.song.forEachIndexed { i, part ->
            val v = p.partView(part)
            val drums = part.plays(SongPart.DRUMS) && v.drums.lanes.any { l -> l.hits.keys.any { it < v.drums.steps } }
            val acid = part.plays(SongPart.ACID) && v.acid.steps.take(v.acid.length).any { it.gate }
            assertEquals("part $i drums: ${who[i]}", drums, "Batterie" in who[i].second)
            assertEquals("part $i acid: ${who[i]}", acid, DefaultNames.shown(DefaultNames.ACID) in who[i].second)
        }
    }
}
