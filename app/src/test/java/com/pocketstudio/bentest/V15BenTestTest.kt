package com.pocketstudio.bentest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * « Correctifs depuis v14 » in « BenStudio Test » (lot BENTEST-V15): every fix since v14 the robot can replay has
 * its check with a plain French title, the home counts them and plays them with one button, tour 10 is unchanged.
 */
class V15BenTestTest {
    @Test
    fun eachListedFixHasItsCheckWithAPlainFrenchTitle() {
        val ids = ScenariosV15.LISTE.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ids.all { it.startsWith("v15_fix_") })
        val old = (Scenarios.LISTE + ScenariosTour10.LISTE).map { it.id }.toSet()
        assertTrue(ids.none { it in old })
        val toutes = Scenarios.TOUTES.map { it.id }
        assertTrue(ids.all { it in toutes })
        assertEquals(toutes.size, toutes.toSet().size)
        val codes = ScenariosV15.DEFAUTS.values.flatten().toSet()
        for (c in listOf("CS-G2", "CS-G1", "P-g12", "P-g15", "CS-9", "C12", "P-g7", "CS-5", "CS-7", "P-G2", "P-g10", "SON-v15")) assertTrue(c, c in codes)
        assertEquals(ScenariosV15.STYLES.size, ScenariosV15.DEFAUTS.count { "SON-v15" in it.value })
        for (s in ScenariosV15.LISTE) {
            assertTrue(s.id, s.label.startsWith("Correctif ") && s.oracle.isNotBlank() && s.estimeS > 0 && s.estimeS * 1000L <= s.maxMs)
            val titre = s.label.substringAfter(" : ")
            assertTrue(s.id, titre.isNotBlank() && '_' !in titre && !Regex("(?i)\\b(check|play|song|part|fix)\\b").containsMatchIn(titre))
            val r = s.geste!!
            assertTrue(s.id, r.startsWith(ScenariosV15.PREFIXE))
            for (op in r.removePrefix(ScenariosV15.PREFIXE).split(';')) assertTrue("${s.id} : $op", op.substringBefore('=') in ScenariosTour10.OPS)
        }
        // The lot's list names every check (and what has none: « sans geste », « écoute de Benjamin »).
        val doc = listOf(File("../docs/lots/BENTEST-V15.md"), File("docs/lots/BENTEST-V15.md")).first { it.exists() }.readText()
        for (id in ids) assertTrue(id, id in doc)
        assertTrue("sans geste" in doc && "écoute de Benjamin" in doc)
    }

    @Test
    fun theHomeCountsAndGroupsTheV15Checks() {
        val f = ScenariosV15.CORRECTIFS
        assertEquals(ScenariosV15.CONTROLES.map { it.id }, f)
        val feux = mapOf(f[0] to Feu.VERT, f[1] to Feu.ROUGE, f[2] to Feu.GRIS, ScenariosTour10.CORRECTIFS[0] to Feu.VERT)
        assertEquals(1 to f.size - 1, Retest.correctifsV15(feux))
        assertEquals("Correctifs v15 : 1 vérifiés, ${f.size - 1} à revoir", Retest.texteCorrectifsV15(feux))
        assertEquals("Correctifs depuis v14", Retest.groupe(f[0]))
        assertTrue("Correctifs depuis v14" in Retest.GROUPES)
    }

    @Test
    fun theV15ChecksAreOfferedAndTour10StaysAsItWas() {
        val tout = listOf(Etape("ouverture", "Ouverture", 1_000) { "ok" })
        val scen = Scenarios.liste(Scenarios.COMPLET).map { s -> Etape(s.id, s.label, s.maxMs) { "ok" } }
        val ids = Retest.proposees(Retest.avecScenarios(tout, scen)).map { it.name }
        assertTrue(ScenariosV15.CORRECTIFS.all { it in ids })
        assertTrue(ScenariosTour10.LISTE.all { it.id in ids })
        assertEquals(ids.size, ids.toSet().size)
        // Tour 10's checks keep their group, their count and their line on the home.
        assertEquals("Correctifs du tour 10", Retest.groupe(ScenariosTour10.CORRECTIFS[0]))
        assertEquals("Tour 10", Retest.groupe(ScenariosTour10.NEUFS[0].id))
        assertEquals(0 to ScenariosTour10.CORRECTIFS.size, Retest.correctifs(ScenariosV15.CORRECTIFS.associateWith { Feu.VERT }))
        assertEquals(ScenariosTour10.CONTROLES.size + ScenariosTour10.NEUFS.size, ScenariosTour10.LISTE.size)
    }
}
