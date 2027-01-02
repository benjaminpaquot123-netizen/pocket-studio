package com.pocketstudio.bentest

import androidx.compose.ui.geometry.Rect
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * ROBOT-V21 (BenStudio Test v20's first « Tout tester » on the Xiaomi, 2026-12-05: 30 played, 6 green, 13 red,
 * 11 inconclusive). The Partager sheet stayed open after P-g15 and eleven tests failed on a touch under it.
 */
class RobotV21Test {
    @get:Rule
    val tmp = TemporaryFolder()

    /** The studio, its tabs and the Partager sheet drawn over it: under the sheet the studio's tags are read, a touch does not reach them. */
    private class Telephone : JourneyDriver, Sonde, Appli {
        var share = false
        var structure = false

        /** The next touch outside the sheet lands under another window this many times (a robot fault, not the app's). */
        var couvert = 0
        val clics = ArrayList<String>()

        fun screen(): Set<String> = buildSet {
            addAll(listOf("space_bar", "tab_Mix", "tab_Live", "tab_Structure", "tab_Sons", "top_projects", "top_mode", "top_share"))
            if (structure) add("structure")
            if (share) addAll(listOf("share_sheet", "share_close", "share_target_OFF"))
        }

        override fun count(tag: String, merged: Boolean) = if (tag in screen()) 1 else 0
        override fun bounds(tag: String) = Rect(0f, 0f, 10f, 10f)
        override fun scrollTo(tag: String) = Unit
        override fun tags(pattern: Regex) = screen().filter { pattern.matches(it) }
        override fun idle(ms: Long) = Thread.sleep(minOf(ms, 2))

        override fun click(tag: String) {
            check(tag in screen()) { "nothing tagged $tag" }
            val surFeuille = tag.startsWith("share_")
            if ((share && !surFeuille) || couvert > 0) {
                if (couvert > 0) couvert--
                throw IllegalStateException("touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : $tag")
            }
            clics += tag
            when (tag) {
                "top_share" -> share = true
                "share_close" -> share = false
                "tab_Structure" -> structure = true
                "tab_Sons", "tab_Mix", "tab_Live" -> structure = false
            }
        }

        override fun lire() = Sonde.Lecture(0, 0.2f, 0f, false, true, false)
        override fun ouvrirStudio() = Unit
        override fun retour() {
            share = false
        }

        override fun studioDevant() = true
        override fun export() = Appli.ExportVu(false, emptyList(), null)
        override fun capture(file: File) = false
        override fun demander(question: String, maxMs: Long): Boolean? = null
    }

    private class Banc(val tel: Telephone, val c: Carnet, val remise: Remise, val t10: ScenariosTour10)

    private fun banc(tel: Telephone = Telephone(), police: Float = 1f): Banc {
        val c = Carnet(tmp.newFile())
        val j = Journey(tel)
        val e = EssaiEclair(j, tel, tel, c, tmp.newFolder(), 100, { tel.tags(Regex(".+")) })
        val t10 = ScenariosTour10(
            j, tel, c, ecran = { tel.screen().toList() }, texte = { null },
            auStudio = { e.auStudioPro() }, auChoix = { e.allerAuChoix() }, jouer = { "joue" }, arreter = {},
            retour = { tel.retour() }, orienter = {}, deleguer = { _, g -> "délégué $g" },
            echellePolice = { police }, largeurDp = { 360 }, langue = { "fr" }, attenteMs = 200,
        )
        return Banc(tel, c, Remise(j, tel, c, e), t10)
    }

    private fun recette(liste: List<Scenarios.Scenario>, id: String, prefixe: String) = liste.first { it.id == id }.geste!!.removePrefix(prefixe)

    private fun etapes(b: Banc, vararg steps: Pair<String, String>) = steps.map { (name, r) -> Etape(name, name, 120_000) { b.t10.jouerRecette(name, r) } }

    private fun passer(b: Banc, etapes: List<Etape>) {
        Passage(b.c, etapes, crashText = { null }, avant = { e, rate -> b.remise.avantEtape(e.name, rate, b.c.lines()) }).run { }
    }

    private fun fin(c: Carnet, step: String) = c.lines().last { it.step == step && (it.kind == Carnet.REUSSI || it.kind == Carnet.ECHEC) }
    private fun feu(c: Carnet, step: String) = c.lines().last { it.step == step && it.kind == Carnet.FEU }.text.substringBefore(';')

    /** D1: P-g15 closes the Partager sheet it opened and checks it is gone; the next test touches the studio. */
    @Test
    fun theShareCheckClosesItsSheetAndTheNextTestPasses() {
        val b = banc()
        val pg15 = recette(ScenariosV15.CONTROLES, "v15_fix_p_g15", ScenariosV15.PREFIXE)
        passer(b, etapes(b, "p_g15" to pg15, "suivant" to "studio;tap=tab_Structure;vu=structure"))
        assertEquals(Carnet.REUSSI, fin(b.c, "p_g15").kind)
        assertEquals("vert", feu(b.c, "p_g15"))
        assertEquals("the next test: ${fin(b.c, "suivant").text}", "vert", feu(b.c, "suivant"))
        assertFalse("the sheet is closed at the end", b.tel.share)
    }

    /** D1: a test that leaves a sheet open, whatever it is: the clean-up closes it, the next test is not covered. */
    @Test
    fun aSheetLeftOpenIsClosedBeforeTheNextTest() {
        val b = banc()
        passer(b, etapes(b, "ouvre" to "studio;tap=top_share;vu=share_sheet", "suivant" to "studio;tap=tab_Structure;vu=structure"))
        assertEquals("the next test: ${fin(b.c, "suivant").text}", "vert", feu(b.c, "suivant"))
        assertFalse(b.tel.share)
    }

    /** D1: the way back to the studio (after a failure) closes a sheet too, and says so. */
    @Test
    fun theResetClosesAnOpenSheet() {
        val b = banc()
        b.tel.share = true
        b.remise.avantEtape("x", false, emptyList())
        assertFalse(b.tel.share)
        assertTrue(b.c.lines().any { it.kind == Carnet.NOTE && it.text.contains("share_sheet") && it.text.contains("refermée") })
    }

    /** D2: a failure under another window is played again at once, after the way back: green, never a red of the app. */
    @Test
    fun aRobotFailureIsReplayedOnceRightAway() {
        val b = banc()
        b.tel.couvert = 1
        passer(b, listOf(Etape("t", "t", 60_000) { b.tel.click("tab_Structure"); "fait" }))
        assertEquals(Carnet.REUSSI, fin(b.c, "t").kind)
        assertEquals(1, b.c.lines().count { it.step == "t" && it.kind == Carnet.NOTE && it.text == Reprise.REJOUEE_ROBOT })
        assertEquals(0, Rapport.bilan(b.c.lines(), listOf(Etape("t", "t", 1) { "" })).ratees)
    }

    /** D2: replayed and failed again under a window: grey « raté à cause du robot », out of the app's reds. */
    @Test
    fun aRobotFailureTwiceStaysTheRobots() {
        val b = banc()
        b.tel.couvert = 5
        val t = Etape("t", "t", 60_000) { b.tel.click("tab_Structure"); "fait" }
        passer(b, listOf(t))
        val lines = b.c.lines()
        assertEquals(2, lines.count { it.step == "t" && it.kind == Carnet.DEBUT })
        assertEquals(Feu.GRIS, Rapport.feux(lines, listOf(t))["t"])
        assertEquals(0, Rapport.bilan(lines, listOf(t)).ratees)
        assertTrue(Rapport.bilan(lines, listOf(t)).verdict().contains("1 ratée à cause du robot"))
        assertEquals(0, Rapport.bilanFeux(lines, listOf(t)).rouges)
    }

    /** D2 (fresh review): a robot miss played again that then misses a mark the app lacks is the app's red, not a cascade. */
    @Test
    fun aRealMissAfterTheReplayStaysRed() {
        val b = banc()
        var essai = 0
        val t = Etape("t", "t", 60_000) {
            if (essai++ == 0) {
                b.tel.couvert = 1
                b.tel.click("tab_Structure")
            } else {
                b.tel.click("absent")
            }
            "fait"
        }
        passer(b, listOf(t))
        val lines = b.c.lines()
        assertEquals(2, lines.count { it.step == "t" && it.kind == Carnet.DEBUT })
        assertEquals(Feu.ROUGE, Rapport.feux(lines, listOf(t))["t"])
        assertEquals(1, Rapport.bilan(lines, listOf(t)).ratees)
    }

    /** D3, D4, D5: the out-of-date recipes now follow the app's screens. */
    @Test
    fun theOutOfDateRecipesFollowTheApp() {
        val v19 = ScenariosV19.CONTROLES.associate { it.id to it.geste!! }
        val v15 = ScenariosV15.CONTROLES.associate { it.id to it.geste!! }
        // N29: the ♪ Son button shows once a track is lit.
        assertTrue(v19.getValue("v19_fix_n29").contains("unde=track_0,track_1,track_2,track_3;vuexp=^track_sound_"))
        // P-g12: the name is asked on « Nouveau morceau » itself, « Partir de zéro » leaves it.
        assertTrue(v15.getValue("v15_fix_p_g12").endsWith("tap=project_new;vu=new_project_name"))
        // REV-73: the scene button is in Sons.
        assertTrue(v19.getValue("v19_fix_rev_73").contains("studio;tap=tab_Sons;tap=top_scene"))
        // CS-G1: the family first, then the style.
        assertTrue(v15.getValue("v15_fix_cs_g1").contains("tap=wizard_family_Techno;tap=wizard_style_techno"))
        // P-g15: closes its sheet and checks it.
        assertTrue(v15.getValue("v15_fix_p_g15").endsWith("tap=share_close;pasvu=share_sheet"))
    }

    /** D6: without the big font, L22 and T14-N30 are grey and say the gesture to do. */
    @Test
    fun theBigFontChecksSayTheGesture() {
        for (code in listOf("v19_fix_l22", "v19_fix_t14_n30")) {
            val b = banc(police = 1f)
            val r = recette(ScenariosV19.CONTROLES, code, ScenariosV19.PREFIXE)
            passer(b, etapes(b, code to r))
            val gris = b.c.lines().last { it.step == code && it.kind == Carnet.FEU }.text
            assertTrue(gris, gris.startsWith("non concluant;à faire avec la grande police"))
            assertTrue(gris, gris.contains("Taille de la police au maximum"))
        }
    }

    /** D7: v20's own logbook: the header counts the 30 tests played, and the summary, verdict and lights agree. */
    @Test
    fun theHeaderAndTheSummaryAgreeOnV20sLogbook() {
        val src = listOf(File("../docs/rapports/v20-1/carnet.tsv"), File("docs/rapports/v20-1/carnet.tsv")).first { it.isFile }
        val c = Carnet(File(tmp.root, "carnet.tsv").also { src.copyTo(it) })
        val lines = c.lines()
        val noms = lines.filter { it.kind == Carnet.DEBUT }.map { it.step }.distinct()
        val steps = (noms + (1..246 - noms.size).map { "reste$it" }).map { Etape(it, it, 1_000) { "" } }
        assertEquals(246, steps.size)
        assertEquals("partiel : 30 joués sur 246", Progression.de(lines, steps).partiel())
        val bilan = Rapport.bilan(lines, steps)
        val feux = Rapport.bilanFeux(lines, steps)
        assertTrue(bilan.verdict(), bilan.verdict().contains("11 ratées à cause du robot"))
        assertEquals("the lights' reds are the verdict's", bilan.ratees + bilan.plantages, feux.rouges)
        val bref = Rapport.enBref(lines, steps)
        // N29 and P-g12 failed once each: reds to confirm, not « vrais bugs ».
        assertTrue(bref.toString(), bref.any { it.startsWith("0 vrai bug de l'appli") })
        assertTrue(bref.toString(), bref.any { it.startsWith("2 rouges à confirmer") })
        assertEquals(2, feux.rouges)
    }
}
