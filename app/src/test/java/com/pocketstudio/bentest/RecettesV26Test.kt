package com.pocketstudio.bentest

import androidx.compose.ui.geometry.Rect
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * v26 run (107 recipes, 61 not measured): a sheet left open blocked every recipe after it (V26-01), a recipe
 * without a measure was counted « réussi » (V26-02), and the CPU guard's cut was counted « raté » (V26-03).
 */
class RecettesV26Test {
    @get:Rule
    val tmp = TemporaryFolder()

    /** A screen of [tags]; touching a close button removes it and its sheet. */
    private class Ecran(vararg shown: String, val closes: Map<String, String>) : JourneyDriver {
        val tags = shown.toMutableSet()
        override fun count(tag: String, merged: Boolean) = if (tag in tags) 1 else 0
        override fun bounds(tag: String) = Rect(0f, 0f, 10f, 10f)
        override fun scrollTo(tag: String) = Unit
        override fun click(tag: String) {
            closes[tag]?.let { tags -= it; tags -= tag }
        }
        override fun idle(ms: Long) = Unit
        override fun tags(pattern: Regex) = tags.filter { pattern.matches(it) }
    }

    /** V26-01: the sound library (from DIALOG-16), « Changer le son » (from LP-29) and the share report (SEA-57) are closed. */
    @Test
    fun feuillesLaisseesParV26SontFermees() {
        val cas = mapOf("library" to "library_close", "padlive_pick" to "padlive_pick_close", "share_bilan" to "share_bilan_ok")
        for ((feuille, bouton) in cas) {
            val ecran = Ecran(feuille, bouton, "launch", closes = mapOf(bouton to feuille))
            var retours = 0
            val premiere = Remise.fermerFeuilles(Journey(ecran)) { retours++ }
            assertEquals(feuille, premiere)
            assertFalse("$feuille still open: ${ecran.tags}", feuille in ecran.tags)
            assertEquals("$feuille closed by its own button, not « retour »", 0, retours)
        }
    }

    private fun passage(carnet: Carnet, work: (Carnet) -> String) =
        Passage(carnet, listOf(Etape("SEA-83", "recette", 60_000) { work(carnet) }), compteur = true)

    private fun compteur(carnet: Carnet) = carnet.lines().filter { it.kind == Carnet.NOTE && it.text.startsWith("Test ") }.map { it.text }

    /** V26-02: a recipe that measured nothing (the recipe's grey) is never « réussi ». */
    @Test
    fun recetteSansMesureNestJamaisReussie() {
        val carnet = Carnet(File(tmp.root, "c.tsv"))
        passage(carnet) { c ->
            c.add(Carnet.FEU, "", "${Feu.GRIS.mot};« style:techno » non mesuré : pas de son")
            c.add(Carnet.NOTE, "", "${ToutTester.NON_MESURE};« style:techno » non mesuré : pas de son")
            "${Scenarios.NON_MESURE} : « style:techno » non mesuré : pas de son"
        }.run()
        assertEquals(listOf("Test 1 sur 1 : ${Scenarios.NON_MESURE}"), compteur(carnet))
    }

    /** V26-02: a grey light alone (no « non mesuré » text) is no success either; a measured green stays « réussi ». */
    @Test
    fun feuGrisSeulNestPasReussiEtVertReste() {
        val gris = Carnet(File(tmp.root, "g.tsv"))
        passage(gris) { c -> c.add(Carnet.FEU, "", "${Feu.GRIS.mot};rien lu"); "fait" }.run()
        assertEquals(listOf("Test 1 sur 1 : ${Scenarios.NON_MESURE}"), compteur(gris))
        val vert = Carnet(File(tmp.root, "v.tsv"))
        passage(vert) { c -> c.add(Carnet.FEU, "", "${Feu.VERT.mot};pire bloc vrai 12 %"); "fait" }.run()
        assertEquals(listOf("Test 1 sur 1 : réussi"), compteur(vert))
    }

    /** V26-03: the CPU guard's cut (« pire bloc vrai 92 % » on Structure) has its own line and is never « raté ». */
    @Test
    fun coupureDeLaGardeSurSaPropreLigne() {
        val carnet = Carnet(File(tmp.root, "c.tsv"))
        val why = "« style:techno » : pire bloc vrai 92 %"
        val p = passage(carnet) { c ->
            c.add(Carnet.FEU, "", "${Feu.ORANGE.mot};pire bloc vrai 92 %")
            c.add(Carnet.FEU, "", "${Feu.ROUGE.mot};$why [écran : tab_Structure]")
            throw IllegalStateException(why)
        }
        p.run()
        val lines = carnet.lines()
        assertTrue(lines.toString(), lines.any { it.kind == Carnet.NOTE && it.text == "${Feux.GARDE} : $why" })
        assertEquals(listOf("Test 1 sur 1 : ${Feux.GARDE}"), compteur(carnet))
        assertFalse(lines.toString(), lines.any { it.kind == Carnet.ECHEC })
        assertNotEquals(Feu.ROUGE, Rapport.feux(lines, p.etapes)["SEA-83"])
        assertEquals(0, Rapport.bilan(lines, p.etapes).ratees)
    }

    /** V26-03: a real dropout stays the app's red, guard or not. */
    @Test
    fun unVraiDecrochageResteRate() {
        val carnet = Carnet(File(tmp.root, "c.tsv"))
        val why = "« style:techno » : 3 décrochages, pire bloc vrai 92 %"
        val p = passage(carnet) { c ->
            c.add(Carnet.FEU, "", "${Feu.ROUGE.mot};$why")
            throw IllegalStateException(why)
        }
        p.run()
        assertEquals(listOf("Test 1 sur 1 : raté"), compteur(carnet))
        assertEquals(1, Rapport.bilan(carnet.lines(), p.etapes).ratees)
        assertFalse(Feux.coupeParGarde("« style:techno » : pire bloc vrai 160 %"))
        assertFalse(Feux.coupeParGarde("pire bloc vrai 92 %"))
        assertTrue(Feux.coupeParGarde("« style:house » : pire bloc vrai 77 %, plus long écart 3 blocs [écran : tab_Structure]"))
    }

    /**
     * V26-04, 05, 07, 09: the scenario itself is broken on the phone (police never set, Simple never reached,
     * `part_open_0` and `tuto_do` never found while the app's own tests see them): Benjamin, « supprime-les ».
     * V26-06 (step grid under the Guide bar, T12-18) and V26-08 (pad without a name, T12-84) are the app's: kept.
     */
    @Test
    fun scenariosCassesV26SontSupprimes() {
        val casses = listOf("SEA-16", "SEA-63", "SEA-70", "DIALOG-38", "DIALOG-62", "SEA-34", "SONS-49")
        val controles = RecetteReprise.CONTROLES.map { it.id }
        for (id in casses) {
            assertFalse("$id still played", id in RecetteRobot.RECETTES)
            assertFalse("$id still listed", id in controles)
        }
        for (id in listOf("SONS-19", "SONS-22", "TUTOA-53", "LP-02")) assertTrue("$id kept for the app's lot", id in RecetteRobot.RECETTES)
        assertEquals(100, RecetteRobot.RECETTES.size)
    }

    /**
     * Exit check: the v26 carnet replayed on Linux through the real Passage. The 50 recipes behind the two sheets
     * are measured now (sheets closed, test above); the 4 left with the app's lots stay « non mesuré »; the guard's
     * 15 cuts (CMA-99 with its 2 real audio holes) keep their own line.
     */
    @Test
    fun rejeuDuCarnetV26() {
        val nonMesures = setOf("SONS-19", "SONS-22", "TUTOA-53", "LP-02")
        val garde = mapOf(
            "SEA-83" to "techno » : pire bloc vrai 92 %", "DIALOG-07" to "techno » : pire bloc vrai 92 %",
            "TUTOA-47" to "acid_techno » : pire bloc vrai 80 %", "CMA-65" to "techno » : pire bloc vrai 87 %",
            "CMA-91" to "techno » : pire bloc vrai 87 %", "DIALOG-65" to "techno » : pire bloc vrai 95 %",
            "SEA-61" to "techno » : pire bloc vrai 84 %", "DIALOG-73" to "pop » : pire bloc vrai 87 %",
            "SEA-31" to "techno » : pire bloc vrai 98 %", "DIALOG-26" to "techno » : pire bloc vrai 80 %",
            "DIALOG-66" to "techno » : pire bloc vrai 84 %", "SEA-58" to "techno » : pire bloc vrai 87 %",
            "DIALOG-104" to "techno » : pire bloc vrai 81 %", "SEA-67" to "techno » : pire bloc vrai 83 %",
            "CMA-99" to "techno » : 2 décrochages, pire bloc vrai 77 %",
        )
        val carnet = Carnet(File(tmp.root, "v26.tsv"))
        val etapes = RecetteRobot.RECETTES.keys.map { id ->
            Etape(id, "recette", 60_000) {
                val why = garde[id]?.let { "« style:$it" }
                when {
                    id in nonMesures -> {
                        carnet.add(Carnet.FEU, "", "${Feu.GRIS.mot};« $id » non mesuré")
                        carnet.add(Carnet.NOTE, "", "${ToutTester.NON_MESURE};« $id » non mesuré")
                        "${Scenarios.NON_MESURE} : « $id »"
                    }
                    why != null -> {
                        carnet.add(Carnet.FEU, "", "${Feu.ROUGE.mot};$why [écran : tab_Structure]")
                        throw IllegalStateException(why)
                    }
                    else -> { carnet.add(Carnet.FEU, "", "${Feu.VERT.mot};pire bloc vrai 30 %"); "fait" }
                }
            }
        }
        Passage(carnet, etapes, compteur = true).run()
        val issues = compteur(carnet).map { it.substringAfter(" : ") }
        assertEquals(100, issues.size)
        val nm = issues.count { it == Scenarios.NON_MESURE }
        assertTrue("non mesurés $nm %", nm * 100 <= 10 * issues.size)
        val reussis = compteur(carnet).filter { it.endsWith(": réussi") }.size
        assertEquals(100 - nm - 15, reussis)
        assertEquals(14, issues.count { it == Feux.GARDE })
        assertEquals(1, issues.count { it == "raté" })
        assertEquals(14, carnet.lines().count { it.kind == Carnet.NOTE && it.text.startsWith("${Feux.GARDE} : ") })
    }

    /** Review: the engine writes the gap with a decimal comma (Ecoute), still the guard's cut. */
    @Test
    fun ecartAvecVirguleResteLaGarde() {
        assertTrue(Feux.coupeParGarde("« style:techno » : pire bloc vrai 92 %, plus long écart 3,2 blocs (≈ 17,1 ms ; tampon 2 blocs de 5,3 ms) [écran : tab_Structure]"))
    }

    /** Review: a real dropout light beside the CPU one is never hidden by the guard's message. */
    @Test
    fun decrochageACoteDeLaGardeResteRate() {
        val carnet = Carnet(File(tmp.root, "c.tsv"))
        val why = "« style:techno » : pire bloc vrai 92 %"
        passage(carnet) { c ->
            c.add(Carnet.FEU, "", "${Feu.ORANGE.mot};pire bloc vrai 92 %")
            c.add(Carnet.FEU, "", "${Feu.ROUGE.mot};3 décrochages")
            c.add(Carnet.FEU, "", "${Feu.ROUGE.mot};$why [écran : tab_Structure]")
            throw IllegalStateException(why)
        }.run()
        assertEquals(listOf("Test 1 sur 1 : raté"), compteur(carnet))
    }
}
