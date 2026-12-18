package com.pocketstudio.model

import com.pocketstudio.model.StarterWizard.Role
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * ECOUTE-POP-ACID (EPA-01, EPA-02): Benjamin found the pop kick strange (two kicks stacked on a
 * droning 808) and its melody old-fashioned (a nursery-rhyme scale up and down).
 */
class PopListenTest {
    private val pop = StarterWizard.style("pop")!!

    @Test
    fun theKickIsOneKickNotTwo() {
        val kick = pop.lines.first { it.role == Role.Kick }
        assertEquals("the pop kick plays its own sound only (no StudioKick layer under it)", emptyList<String>(), kick.layers)
    }

    @Test
    fun theBassLeavesRoomForTheKick() {
        val m = pop.melody
        assertTrue("the bass ducks under the kick", pop.effects.any { it.target == "bass" && it.insert == "PUMP" })
        // No note longer than three steps: the 808 does not drone under the next kick.
        var longest = 0
        var run = 0
        for (c in m.bassPattern) {
            run = when (c) { '-' -> run + 1; '.' -> 0; else -> 1 }
            longest = maxOf(longest, run)
        }
        assertTrue("longest bass note $longest steps", longest <= 3)
    }

    @Test
    fun theHookIsShortSyncopatedAndComesBack() {
        val p = pop.melody.leadPattern
        assertEquals("a two-bar cell", 32, p.length)
        val onsets = p.indices.filter { p[it] != '-' && p[it] != '.' }
        val offBeat = onsets.count { it % 4 != 0 }
        assertTrue("syncopated: $offBeat of ${onsets.size} notes off the beat", offBeat * 3 >= onsets.size * 2)
        assertEquals("the motif comes back at the start of bar 2", p.substring(0, 8), p.substring(16, 24))
        // No scale run: never three notes in a row each a step above the last.
        val order = "R234567O"
        val idx = onsets.map { order.indexOf(p[it].uppercaseChar()) }
        val runs = idx.windowed(3).count { (a, b, c) -> a >= 0 && b == a + 1 && c == b + 1 }
        assertEquals("rising scale runs", 0, runs)
    }

    @Test
    fun theHappyChordsAreTheModernLoop() {
        // vi-IV-I-V, the minor-flavoured rotation of the four chords heard on today's radios.
        assertEquals(listOf(5, 3, 0, 4), StarterWizard.progressionOf(pop, StarterWizard.Mood.Happy).second)
    }
}
