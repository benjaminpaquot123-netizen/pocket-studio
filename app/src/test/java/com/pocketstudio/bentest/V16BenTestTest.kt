package com.pocketstudio.bentest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * « Contrôler puis découvrir » in « BenStudio Test » (lot BENTEST-V16): the fixes since v15 have their checks, and
 * with the v15 checks not yet seen green they are played first; then only the scenarios never played on the phone;
 * the screen-off step last. « Tout tester » still plays everything.
 */
class V16BenTestTest {
    private val tout = listOf("ouverture", "accueil", "styles", Retest.DERNIERE).map { Etape(it, it, 1_000) { "ok" } }
    private val all = Retest.avecScenarios(tout, Scenarios.liste(Scenarios.COMPLET).map { s -> Etape(s.id, s.label, s.maxMs) { "ok" } })
    private val ids = Retest.proposees(all).map { it.name }
    private val controles = Retest.CONTROLES // v19 checks lead since BENTEST-V19

    @Test
    fun eachV16FixHasItsCheckWithAPlainFrenchTitle() {
        val v16 = ScenariosV16.LISTE.map { it.id }
        assertEquals(v16.size, v16.toSet().size)
        assertTrue(v16.all { it.startsWith("v16_fix_") })
        val toutes = Scenarios.TOUTES.map { it.id }
        assertTrue(v16.all { it in toutes })
        assertEquals(toutes.size, toutes.toSet().size)
        for (s in ScenariosV16.LISTE) {
            assertTrue(s.id, s.code.isNotBlank() && s.oracle.isNotBlank() && s.estimeS > 0 && s.estimeS * 1000L <= s.maxMs)
            val titre = s.label
            assertTrue(s.id, titre.isNotBlank() && '_' !in titre && !Regex("(?i)\\b(check|play|song|part|fix)\\b").containsMatchIn(titre))
            val r = s.geste!!
            assertTrue(s.id, r.startsWith(ScenariosV16.PREFIXE))
            for (op in r.removePrefix(ScenariosV16.PREFIXE).split(';')) assertTrue("${s.id} : $op", op.substringBefore('=') in ScenariosTour10.OPS)
        }
        // The lot's table names every check, and every fix since v15 has its line (check or the reason it has none).
        val doc = listOf(File("../docs/lots/BENTEST-V16.md"), File("docs/lots/BENTEST-V16.md")).first { it.exists() }.readText()
        for (id in v16) assertTrue(id, id in doc)
        for (code in listOf("C1", "C2", "C3", "C4", "C5", "C6", "C11", "S-g21", "B1", "B2", "B3", "B4", "B5", "B6", "B7", "R5", "R6", "R7", "FIX-TE", "FIX-TE2", "FIX-CM", "FIX-CM2", "CAPTURES")) {
            assertTrue(code, "| $code " in doc)
        }
        assertTrue("sans geste" in doc && "œil de Benjamin" in doc && "écoute de Benjamin" in doc)
    }

    @Test
    fun withoutAKeptRunTheChecksComeFirstThenEverythingElseTheScreenOffLast() {
        val choix = Retest.controlerPuisDecouvrir(ids, emptyMap())
        val joue = Robot.subset(all, Robot.TOUT, choix).map { it.name }
        // Lot C2 (v23): the scenarios v23 passed are never played again, nor the 12 robot steps it saw green, nor (lot BENTEST-V33) what v32 passed
        // (replaces this test's earlier list, which still offered them).
        val reste = ids.filter { it !in controles && it != Retest.DERNIERE && it !in Scenarios.PASSES_V23 && it !in Scenarios.PASSES_V32 }
        assertEquals((listOf("ouverture") + controles + reste + Retest.DERNIERE).filter { it !in Scenarios.VERTS_ROBOT_V23 && it !in Scenarios.PASSES_V32 }, joue)
    }

    @Test
    fun withAKeptRunTheChecksNotGreenComeFirstThenOnlyTheNeverPlayed() {
        val neufs = ids.filter { it !in controles && it != Retest.DERNIERE && it !in Scenarios.PASSES_V23 && it !in Scenarios.PASSES_V32 }.let { listOf(it[3], it[it.size - 2]) }
        val rouge = ids.first { it !in controles && it !in neufs && it != Retest.DERNIERE }
        val feux = ids.filter { it !in neufs && !it.startsWith("v16_") }.associateWith { Feu.VERT } +
            mapOf(rouge to Feu.ROUGE, ScenariosV15.CORRECTIFS[1] to Feu.GRIS, ScenariosV15.CORRECTIFS[2] to Feu.ROUGE, ScenariosV16.CORRECTIFS[0] to Feu.ROUGE)
        val joue = Robot.subset(all, Robot.TOUT, Retest.controlerPuisDecouvrir(ids, feux)).map { it.name }
        val aControler = listOf(ScenariosV15.CORRECTIFS[1], ScenariosV15.CORRECTIFS[2]) + ScenariosV16.CORRECTIFS
        assertEquals((listOf("ouverture") + aControler + neufs + Retest.DERNIERE).filter { it !in Scenarios.VERTS_ROBOT_V23 && it !in Scenarios.PASSES_V32 }, joue)
        // The home says it before the touch.
        assertEquals(
            "À contrôler : ${controles.size - aControler.size} vérifiés, ${aControler.size} à revoir · Jamais joués : 2",
            Retest.texteControler(ids, feux),
        )
        // « Tout tester » keeps every step but the scenarios v23 passed and the robot steps it saw green (lot C2).
        assertEquals(all.filter { it.name !in Scenarios.PASSES_V23 && it.name !in Scenarios.VERTS_ROBOT_V23 && it.name !in Scenarios.PASSES_V32 }, Robot.subset(all, Robot.TOUT, null))
    }

    @Test
    fun theChecklistShowsOneGroupToCheckOnTop() {
        assertEquals(Retest.A_CONTROLER, Retest.groupe(ScenariosV15.CORRECTIFS[0]))
        assertEquals(Retest.A_CONTROLER, Retest.groupe(ScenariosV16.CORRECTIFS[0]))
        assertEquals(Retest.A_CONTROLER, Retest.GROUPES.first())
        assertTrue(ScenariosV16.CORRECTIFS.all { it in ids })
        assertEquals(ids.size, ids.toSet().size)
    }
}
