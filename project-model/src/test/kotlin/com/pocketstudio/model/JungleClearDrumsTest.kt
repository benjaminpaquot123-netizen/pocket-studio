package com.pocketstudio.model

import com.pocketstudio.model.StarterWizard.Role
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot SON-JUNGLE (J1): jungle's drums were a mush. Live (ps_live, 150 s), its 2.4 written kicks a second read as
 * 6 to 9 low hits a second: the snares' body under 150 Hz, a cascade of soft ghosts on top of the humanizer's
 * own, and the break loop at -12 dB with its own kicks all hit the low band between the kicks. Most of all, the
 * kit kick layered under the pack kick hit a second low bump a step after each kick: each kick heard twice.
 */
class JungleClearDrumsTest {
    private val jungle = StarterWizard.style("jungle")!!

    @Test
    fun eachKickIsHeardOnce() {
        // One clean pack kick (a single low bump), no kit kick under it: live, the low hits read are the written kicks.
        val kick = jungle.lines.first { it.role == Role.Kick }
        assertTrue("no layer under the jungle kick: ${kick.layers}", kick.layers.isEmpty())
        assertTrue("one chosen pack kick: ${jungle.kitSounds[Role.Kick]}", jungle.kitSounds[Role.Kick] == "jungle:kick_20")
    }

    @Test
    fun theSnareLeavesTheLowsToTheKick() {
        // A low cut on the snare at 120 Hz or more (PARAM_EQ's « Coupe-bas », 20..500 Hz exponential).
        val cut = jungle.effects.firstOrNull { it.target == "snare" && it.insert == "PARAM_EQ" }
        assertNotNull("a low cut on the jungle snare", cut)
        val hz = 20.0 * Math.pow(25.0, cut!!.params[3].toDouble())
        assertTrue("snare low cut at $hz Hz", hz >= 120.0)
    }

    @Test
    fun theWrittenGhostsDoNotPileUp() {
        // The humanizer already adds two ghost snares a bar (DrumHumanizer, jungle): the written line keeps its
        // backbeats, its 2a, its roll and its late 4& but no soft cascade of its own.
        val snare = jungle.lines.single { it.role == Role.Snare }.pattern
        assertTrue("soft written ghosts in $snare", snare.count { it == 'o' } == 0)
        assertTrue("the break's snares stay: $snare", snare.count { it == 'X' } >= 4 && snare.any { it in "234" })
    }

    @Test
    fun theBreakLoopSitsUnderTheKit() {
        val db = jungle.loop?.db
        assertNotNull("jungle keeps its break loop, at its own level", db)
        assertTrue("loop at $db dB", db!! <= -20f)
    }
}
