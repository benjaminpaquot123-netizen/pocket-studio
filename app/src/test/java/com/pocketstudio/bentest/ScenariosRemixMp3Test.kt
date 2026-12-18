package com.pocketstudio.bentest

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Lot SCEN-REMIX-MP3-V37 (Benjamin: scenarios that make a song in the Remix from his two example MP3s, in Simple and
 * in Pro, with many variants). Each scenario says which example to import and its gestures in plain words, ends on a
 * song reopened from the home, and has an answer the person reads. The repository is public: only the two generic
 * file names may appear, never a link, a title or a length.
 */
@RunWith(RobolectricTestRunner::class)
class ScenariosRemixMp3Test {
    private val liste = ScenariosRemixMp3.LISTE
    private val generic = setOf("remix-exemple-1.mp3", "remix-exemple-2.mp3")

    private fun recipe(s: Scenarios.Scenario) = s.geste.orEmpty().removePrefix(ScenariosRemix.PREFIXE)
    private fun ops(s: Scenarios.Scenario) = recipe(s).split(';').filter { it.isNotBlank() }
    private fun simple(s: Scenarios.Scenario) = "tap=mode_card_simple" in ops(s)
    private fun tsv() = File("../docs/audits/ultra/SCENARIOS-V37.tsv").readLines()

    /** RXMP3-01: a « Remix MP3 » series of 12 or more under the Remix button, each saying which MP3 and ending reopened. */
    @Test
    fun aSeriesOfTwelveScenariosEachSayingWhichMp3() {
        assertTrue("au moins 12 scénarios : ${liste.size}", liste.size >= 12)
        val ids = liste.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertEquals("Remix MP3", ScenariosRemixMp3.SERIE)
        assertTrue(ScenariosRemix.LISTE.containsAll(liste))
        assertTrue(Scenarios.liste(ScenariosRemix.PAQUET).map { it.id }.containsAll(ids))
        for (s in liste) {
            assertTrue(s.id, s.id.startsWith("remix_mp3_") && s.geste.orEmpty().startsWith(ScenariosRemix.PREFIXE))
            assertTrue("${s.id}: quel MP3", generic.any { it in s.label })
            // REMIX-IMPORT (2026-12-17) replaces « l'import dit en mots simples »: the songs are brought once, by the
            // first step of the Remix run (ScenariosRemixTest), so a scenario plays the song already split, never re-imports.
            assertTrue("${s.id}: ne redemande pas d'importer", !Regex("[Ii]mporte").containsMatchIn(s.label + s.geste))
            assertTrue("${s.id}: la chanson déjà séparée", "déjà" in s.label)
            // Ends on the song reopened from the home (« Continuer »): saved and reopenable.
            val last = ops(s).indexOfLast { it == "tap=launch_continue" }
            assertTrue("${s.id}: finit rouvert", last >= 0 && ops(s).subList(0, last).contains("choix"))
            assertTrue("${s.id}: rouvert dans l'oracle", "rouv" in s.oracle)
            for (op in ops(s)) assertTrue("${s.id}: $op", op.substringBefore('=') in ScenariosTour10.OPS)
        }
    }

    /** RXMP3-02: half in Simple, half in Pro; Pro touches the separate parts, the cuts and the mix. */
    @Test
    fun halfSimpleHalfProAndProTouchesPartsCutsMix() {
        val (s, p) = liste.partition(::simple)
        assertTrue("Simple ${s.size}, Pro ${p.size}", s.size >= 6 && p.size >= 6 && kotlin.math.abs(s.size - p.size) <= 1)
        for (x in p) assertTrue(x.id, "tap=mode_card_pro" in ops(x))
        for (x in s) assertTrue(x.id, "Simple" in x.label)
        for (x in p) assertTrue(x.id, "Pro" in x.label)
        val pro = p.joinToString(";") { recipe(it) }
        for (t in listOf("stem_mute_", "stem_solo_", "stem_volume_|stem_pad_|stem_live_", "cut_auto", "tab_Mix")) {
            assertTrue("Pro ne touche pas $t", Regex(t).containsMatchIn(pro))
        }
        // Voice, drums, bass and the others: the four parts (0 drums, 1 bass, 2 others, 3 voice) all touched in Pro.
        for (i in 0..3) assertTrue("piste $i jamais touchée en Pro", Regex("stem_[a-z]+_$i(;|$)").containsMatchIn(pro))
        for (x in p) assertTrue("${x.id}: ni piste, ni coupe, ni mix", Regex("stem_|cut_|tab_Mix").containsMatchIn(recipe(x)))
    }

    /** RXMP3-03: real variants, not copies. */
    @Test
    fun theVariantsAreRealOnes() {
        val recipes = liste.map(::recipe)
        assertEquals(recipes.size, recipes.toSet().size)
        val all = recipes.joinToString(";")
        assertTrue("tempo changé", Regex("tap=tempo_(plus|minus)").containsMatchIn(all))
        assertTrue("au tempo", "remix_follow_tempo" in all)
        assertTrue("trois coupes différentes", Regex("cut_auto_(\\d)").findAll(all).map { it.groupValues[1] }.toSet().size >= 3)
        assertTrue("annuler puis refaire", Regex("top_undo|cut_undo").containsMatchIn(all) && "top_redo" in all)
        assertTrue("quitter en plein travail et rouvrir", liste.count { s -> ops(s).count { it == "tap=launch_continue" } >= 1 && "memoprojet" in ops(s) } >= 2)
        assertTrue("courte et longue", liste.any { "courte" in it.label } && liste.any { "longue" in it.label })
        assertTrue("les deux MP3 mêlés", liste.any { s -> generic.all { it in s.label } })
        for (n in generic) assertTrue("$n jamais utilisé", liste.count { n in it.label } >= 4)
        // A different order: not every scenario starts the same way after its mode.
        val setup = setOf("tap=top_mode", "tap=mode_card_simple", "vu=remix_back@8000")
        val firsts = liste.map { s -> ops(s).dropWhile { !it.startsWith("grissans=") }.drop(1).firstOrNull {
            // REMIX-FABLE-V376: the tidying after a song is loaded (tuto quit, notice and cut closed, « pasvu ») is setup too.
            it !in setup && it !in ScenariosRemix.MISE_EN_PLACE && !it.startsWith("pasvu=")
        } }
        assertTrue("ordre des étapes : $firsts", firsts.toSet().size >= 6)
        val styles = liste.map { it.label.substringBefore(':') }.toSet()
        assertTrue("styles ou recettes : ${styles.size}", styles.size >= liste.size)
    }

    /** RXMP3-04: an answer read by the person: what to hear or see. */
    @Test
    fun everyScenarioHasAnAnswerToHearOrSee() {
        for (s in liste) {
            assertTrue("${s.id}: oracle", s.oracle.length >= 40)
            assertTrue("${s.id}: ce qu'on entend ou voit", Regex("silence|satur|durée|piste|bout").containsMatchIn(s.oracle))
        }
        assertTrue(liste.count { "sans silence ni saturation" in it.oracle } >= 6)
        assertTrue(liste.any { "durée" in it.oracle })
        // What the robot can judge, it judges: the sound goes out and stays clean in most of them.
        assertTrue(liste.count { "sonne" in ops(it) } >= 10)
    }

    /** RXMP3-05: one line per scenario in SCENARIOS-V37.tsv, lot S5, robot or Benjamin's ear. */
    @Test
    fun eachScenarioHasItsLineInTheV37Table() {
        val lines = tsv()
        val width = lines.first().split('\t').size
        val mine = lines.filter { it.startsWith("v37_rxmp3_") }.map { it.split('\t') }
        for (row in mine) {
            assertEquals(row[0], width, row.size)
            assertEquals(row[0], "S5", row[8])
            assertTrue(row[0], row[6] == "robot sur téléphone" || row[6] == "oreille de Benjamin seulement")
        }
        val ids = mine.map { it[0] }
        assertEquals(ids.size, ids.toSet().size)
        for (s in liste) assertTrue("${s.id} sans ligne", "v37_rxmp3_" + s.id.removePrefix("remix_mp3_") in ids)
        assertTrue("une écoute à l'oreille", mine.any { it[6] == "oreille de Benjamin seulement" })
    }

    /** Public repository: only the two generic names, no link, no length, no page id. */
    @Test
    fun noTraceOfTheRealFiles() {
        val texts = liste.flatMap { listOf(it.label, it.oracle, recipe(it)) } +
            File("src/benTest/java/com/pocketstudio/bentest/ScenariosRemixMp3.kt").readText() +
            tsv().filter { it.startsWith("v37_rxmp3_") }
        for (t in texts) {
            assertTrue(t, !Regex("https?://|claude\\.ai|artifact", RegexOption.IGNORE_CASE).containsMatchIn(t))
            for (m in Regex("[\\w.-]+\\.mp3", RegexOption.IGNORE_CASE).findAll(t)) assertTrue(m.value, m.value in generic)
            assertTrue(t, !Regex("\\b\\d{1,2}:\\d{2}\\b").containsMatchIn(t))
        }
    }
}
