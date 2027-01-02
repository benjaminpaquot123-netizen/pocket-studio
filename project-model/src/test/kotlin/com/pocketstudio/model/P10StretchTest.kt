package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** Lot P-10, S-28a-4: « Mon tempo est presque celui de la chanson : elle ne dérive pas sur la longueur. » */
class P10StretchTest {
    @Test
    fun aTempoNearlyTheSongsDoesNotDrift() {
        // Five minutes of song at 120.04, the project at 120: how far its beats are from the project's at the end.
        val song = 120.04
        val beats = 5 * song
        val r = Remix(setId = "s", songBpm = song, followTempo = true)
        val played = beats * 60 / song * r.stretchFor(120.0)
        val drift = abs(played - beats * 60 / 120.0)
        assertTrue("the song is $drift s off after five minutes", drift < 0.005)
    }

    @Test
    fun control_theSameTempoIsNotStretched() = assertEquals(1.0, Remix(setId = "s", songBpm = 120.0, followTempo = true).stretchFor(120.0), 0.0)
}
