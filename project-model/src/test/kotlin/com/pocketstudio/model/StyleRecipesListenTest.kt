package com.pocketstudio.model

import com.pocketstudio.model.StarterWizard.Part
import com.pocketstudio.model.StarterWizard.Role
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Listening lot 12-14 (fiche D): what the live bench measured, per track (ps_live --solo), frozen on
 * the recipes. Before: pop's pack 808 bass at -9.6 dB, 5 dB over its whole drum kit (-15.2 dB), on
 * the kick's own steps; acid techno's 303 at -17 dB under a -11 dB mix, closed (cutoff 0.30); dnb's
 * break loop at -14.2 dB over its kit (-16.8 dB), with a perc line imitating a break on top of it.
 */
class StyleRecipesListenTest {
    private fun style(id: String) = StarterWizard.style(id)!!

    private fun onsets(p: String) = p.indices.filter { p[it] != '-' && p[it] != '.' }

    @Test
    fun popKickIsPunchy() {
        val pop = style("pop")
        // The bass keeps its own pump (the music bus ducks it under the kick); a « mix.pump 808 » would only
        // reach the drums' 808 lane, which pop does not play: no such dead setting.
        assertTrue("pop bass lost its pump: ${pop.effects}", pop.effects.any { it.target == "bass" && it.insert == "PUMP" })
        assertTrue("pop mix.pump targets a part pop does not play: ${pop.mix}", "808" !in pop.mix?.pump.orEmpty())
        // The bass never starts on a kick: every kick lands clean.
        val kick = pop.lines.first { it.role == Role.Kick }
        val kickSteps = (onsets(kick.pattern) + onsets(kick.build.orEmpty())).map { it % 16 }.toSet()
        val bass = pop.melody.bassPattern
        val clash = onsets(bass).filter { it % 16 in kickSteps }
        assertEquals("bass notes on kick steps", emptyList<Int>(), clash)
    }

    @Test
    fun popMelodyIsNotNurseryRhyme() {
        val p = style("pop").melody.leadPattern
        val order = "R234567O"
        val idx = onsets(p).map { order.indexOf(p[it].uppercaseChar()) }
        // The old hook walked 5-3-2-R down the scale twice: a nursery rhyme.
        val falls = idx.windowed(3).count { (a, b, c) -> a >= 0 && b == a - 1 && c == b - 1 }
        assertEquals("falling scale runs in $p", 0, falls)
        // A pop hook leans on repeated notes (the rhythm carries it), not on a new note every time.
        val repeats = idx.zipWithNext().count { (a, b) -> a == b }
        assertTrue("repeated notes in $p: $repeats", repeats >= 2)
    }

    @Test
    fun acidTechnoAcidAudible() {
        val s = style("acid_techno")
        val acid = s.melody.acid!!
        val sound = acid.soundFrom(AcidSound())
        assertTrue("303 level ${sound.level}", sound.level >= 0.65f)
        val groove = acid.moves.first { it.param == 0 }.sections[1]!!
        assertTrue("303 groove cutoff $groove", groove.first >= 0.45f)
        assertTrue("303 cutoff base ${sound.cutoff}", sound.cutoff >= 0.45f)
    }

    @Test
    fun dnbBreakNotBuried() {
        val s = style("dnb")
        val db = s.loop?.db
        assertTrue("dnb break loop level $db (tri v29: -20)", db != null && db <= -20f)
        // One break: the perc line no longer plays a second one over the loop.
        val perc = s.lines.first { it.role == Role.Perc }.pattern
        assertTrue("dnb perc onsets per 2 bars: ${onsets(perc).size}", onsets(perc).size * 32 / perc.length <= 4)
    }

    @Test
    fun popBassTipSaysWhatPlays() {
        // D1 moved the pop bass off the kick steps: its tip says so, in the guide and in every language.
        val tip = style("pop").melody.tips[Part.Bass].orEmpty()
        assertTrue("pop bass tip still says the bass sits on the kick: $tip", "calée sur la grosse caisse" !in tip && "entre" in tip)
        val guide = javaClass.classLoader!!.getResource("guides/pop.json")!!.readText()
        assertTrue("guides/pop.json keeps the old bass tip", "calée sur la grosse caisse" !in guide && tip in guide)
        for (lang in listOf("ar", "de", "en", "es", "hi", "id", "it", "ja", "ko", "nl", "pl", "pt-BR", "tr", "zh-CN")) {
            val catalog = javaClass.classLoader!!.getResource("i18n/$lang/model.json")!!.readText()
            assertTrue("i18n/$lang/model.json has no translation of the pop bass tip", "\"$tip\":" in catalog)
        }
    }
}
