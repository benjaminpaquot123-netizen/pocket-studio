package com.pocketstudio.bentest

import androidx.compose.ui.geometry.Rect
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot H3 (the robot works the first time on Benjamin's phone): each recipe's time budget, a run out of time grey, the
 * slow optional touch, the first touch on a new screen, a grey light taking back the robot's answer, « Tout tester »
 * with the recipes, the project put back, the exact counts, and « Retour au menu » with its files.
 */
@RunWith(RobolectricTestRunner::class)
class RobotH3Test {
    @get:Rule
    val tmp = TemporaryFolder()

    /** A fake screen: [tags] shown, [plusTard] shown from a given time on, [bornes] per tag (default a 10 px box). */
    private class Ecran(val tags: MutableSet<String> = mutableSetOf()) : JourneyDriver, Sonde {
        val clics = ArrayList<String>()
        val plusTard = mutableMapOf<String, Long>()
        val bornes = mutableMapOf<String, Rect>()
        var onClick: (String) -> Unit = {}
        private fun la(tag: String) = tag in tags || plusTard[tag]?.let { System.currentTimeMillis() >= it } == true
        override fun count(tag: String, merged: Boolean) = if (la(tag)) 1 else 0
        override fun bounds(tag: String) = bornes[tag] ?: Rect(0f, 0f, 10f, 10f)
        override fun scrollTo(tag: String) = Unit
        override fun click(tag: String) { clics += tag; onClick(tag) }
        override fun idle(ms: Long) = Thread.sleep(minOf(ms, 5))
        override fun tags(pattern: Regex) = tags.filter { pattern.matches(it) }
        override fun lire() = Sonde.Lecture(xruns = 0, cpu = 0.3f, peak = 0f, nonFinite = false, running = true, playing = false, buffer = 192, rate = 48_000)
    }

    private fun joueur(
        e: Ecran, c: Carnet,
        projet: () -> ProjetVu? = { null }, instantane: () -> Any? = { null }, remettre: (Any) -> Boolean = { false },
        deleguer: (String, String) -> String = { _, g -> "délégué $g" },
    ) = ScenariosTour10(
        Journey(e), e, c, ecran = { e.tags.toList() }, texte = { null },
        auStudio = {}, auChoix = {}, jouer = { "joue" }, arreter = {}, retour = {}, orienter = {}, deleguer = deleguer,
        echellePolice = { 1f }, largeurDp = { 360 }, langue = { "fr" }, attenteMs = 50,
        bornes = { e.bornes[it] ?: Rect(0f, 0f, 10f, 10f) }, projet = projet, instantane = instantane, remettre = remettre,
    )

    private fun carnet() = Carnet(File(tmp.newFolder(), "c.tsv"))

    private fun feux(c: Carnet, step: String) = c.lines().filter { it.kind == Carnet.FEU && it.step == step }.map { Feu.of(it.text.substringBefore(';')) }

    // ---- B2: each recipe's time budget ---------------------------------------------------------------------------

    @Test
    fun aRecipesBudgetIsItsWaitsPlusAMargin() {
        val toucher = ScenariosTour10.ECRAN_NEUF_MS + ScenariosTour10.PAUSE_MS
        assertEquals(RecetteRobot.MARGE_MS + toucher + 500 + 7_000, RecetteRobot.maxMs("tap=a;pause=500;vu=b@7000"))
        assertEquals(RecetteRobot.MARGE_MS + ScenariosTour10.TAPSI_MS + toucher, RecetteRobot.maxMs("tapsi=a"))
        assertEquals(RecetteRobot.MARGE_MS + 60_000 + 3 * toucher, RecetteRobot.maxMs("studio;scen=style:techno"))
        // The Pad Live opening (30 s) and the 10 s first touches all fit: the old flat 90 s did not.
        val padLive = RecetteRobot.RECETTES.getValue("LP-47")
        assertTrue(RecetteRobot.maxMs(padLive) > 90_000)
        for (s in RecetteRobot.LISTE) assertEquals(s.id, RecetteRobot.maxMs(RecetteRobot.RECETTES.getValue(s.code)), s.maxMs)
    }

    @Test
    fun aStepOutOfTimeIsGreyBecauseOfTheRobotNeverRed() {
        val c = carnet()
        val e = Ecran(mutableSetOf("bouton"))
        e.onClick = { throw EtapeTropLongue("temps écoulé") }
        val r = joueur(e, c).jouerRecette("t10_rec_x", "tap=bouton;vu=autre")
        assertTrue(r, r.startsWith("non mesuré"))
        assertEquals(listOf(Feu.GRIS), feux(c, "t10_rec_x"))
        assertTrue(c.lines().any { it.kind == Carnet.FEU && ScenariosTour10.TROP_LONGUE in it.text })
        // A recipe the passage cut for its time: the robot's cause, not the app's.
        val cut = listOf(Carnet.Ligne(0, Carnet.DEBUT, "t10_rec_x", ""), Carnet.Ligne(1, Carnet.ECHEC, "t10_rec_x", "trop longue (120 s)"))
        assertTrue(Reprise.causeRobot(cut, "t10_rec_x"))
    }

    // ---- B3 and G1: waits ----------------------------------------------------------------------------------------

    @Test
    fun anOptionalButtonSlowToComeIsTouchedAMissingOneIsNot() {
        val c = carnet()
        val e = Ecran()
        e.plusTard["choix_micro"] = System.currentTimeMillis() + 300
        val r = joueur(e, c).jouerRecette("o", "tapsi=choix_micro;tapsi=absent")
        assertTrue(r, r.startsWith("vérifié"))
        assertEquals(listOf("choix_micro"), e.clics)
    }

    @Test
    fun theFirstTouchOnANewScreenWaitsLonger() {
        val c = carnet()
        val e = Ecran()
        e.plusTard["lent"] = System.currentTimeMillis() + 400
        val r = joueur(e, c).jouerRecette("n", "studio;tap=lent")
        assertTrue(r, r.startsWith("vérifié"))
        assertEquals(listOf("lent"), e.clics)
        // Without a new screen, the touch waits only the usual time: the late button is grey.
        val e2 = Ecran()
        e2.plusTard["lent"] = System.currentTimeMillis() + 2_000
        assertTrue(joueur(e2, c).jouerRecette("m", "tap=lent").startsWith("non mesuré"))
        assertTrue(e2.clics.isEmpty())
    }

    // ---- G2: a grey light takes back the robot's answer ----------------------------------------------------------

    @Test
    fun aGreyLightTakesBackTheRobotsAnswerNeverAHandOne() {
        val r = Recette.Carnet(File(tmp.newFolder(), "recette.tsv"))
        r.noter("LP-47", Recette.Reponse.OUI, "${RecetteRobot.ROBOT}vérifié")
        r.noter("SEA-28", Recette.Reponse.NON, "à la main")
        val gris = listOf("LP-47", "SEA-28").map { Carnet.Ligne(0, Carnet.FEU, RecetteRobot.scenarioId(it), "${Feu.GRIS.mot};pas de bouton") }
        RecetteRobot.reporter(gris, r)
        val lu = r.lire()
        assertNull(lu["LP-47"])
        assertEquals(Recette.Note(Recette.Reponse.NON, "à la main"), lu["SEA-28"])
        // A green afterwards answers again.
        RecetteRobot.reporter(listOf(Carnet.Ligne(1, Carnet.FEU, RecetteRobot.scenarioId("LP-47"), "${Feu.VERT.mot};")), r)
        assertEquals(Recette.Reponse.OUI, r.lire()["LP-47"]?.reponse)
    }

    // ---- G3: « Tout tester » plays the recipes -------------------------------------------------------------------

    @Test
    fun everythingAddsTheRecipesOnceAfterTheRest() {
        fun e(n: String) = Etape(n, n, 1_000) { "ok" }
        val lp = RecetteRobot.scenarioId("LP-47")
        val sea = RecetteRobot.scenarioId("SEA-28")
        val out = RecetteRobot.avecRecettes(listOf(e("ouverture"), e(lp)), listOf(e(lp), e(sea), e("autre")))
        assertEquals(listOf("ouverture", lp, sea), out.map { it.name })
    }

    // ---- G4: the state a check needs --------------------------------------------------------------------------------

    @Test
    fun grissiIsGreyWhenItsMarkIsShown() {
        val c = carnet()
        assertTrue(joueur(Ecran(mutableSetOf("vide")), c).jouerRecette("g", "grissi=vide~aucun projet;vu=liste").startsWith("non mesuré"))
        assertTrue(joueur(Ecran(mutableSetOf("liste")), c).jouerRecette("h", "grissi=vide~aucun projet;vu=liste").startsWith("vérifié"))
        val d47 = RecetteRobot.RECETTES.getValue("DIALOG-47")
        assertTrue(d47, "grissi=" in d47)
    }

    // ---- G5: a recipe that only looks puts the project back --------------------------------------------------------

    @Test
    fun aChangedProjectIsGreyAndPutBack() {
        val c = carnet()
        val e = Ecran(mutableSetOf("bouton"))
        var p = ProjetVu("p", "Mon morceau", 4, emptyList(), null)
        val avant = p
        var remis: Any? = null
        e.onClick = { p = p.copy(parties = 5) }
        val j = joueur(e, c, projet = { p }, instantane = { "instantané" }, remettre = { remis = it; p = avant; true })
        val r = j.jouerRecette("r", "memoprojet;tap=bouton;egalprojet=remise")
        assertTrue(r, r.startsWith("non mesuré") && "il est remis" in r)
        assertEquals("instantané", remis)
        assertEquals(avant, p)
        // Without « remise », a change stays red (an undo that does not undo).
        e.onClick = { p = p.copy(parties = 6) }
        assertTrue(runCatching { joueur(e, c, projet = { p }).jouerRecette("u", "memoprojet;tap=bouton;egalprojet") }.isFailure)
        assertEquals(listOf(Feu.ROUGE), feux(c, "u"))
        // Unchanged: green, nothing put back.
        e.onClick = {}
        remis = null
        assertTrue(j.jouerRecette("v", "memoprojet;tap=bouton;egalprojet=remise").startsWith("vérifié"))
        assertNull(remis)
    }

    @Test
    fun theRecipesThatOnlyLookCheckTheProjectAtTheEnd() {
        val remise = RecetteRobot.RECETTES.filterValues { "egalprojet=${ScenariosTour10.REMISE}" in it }
        assertEquals(13, remise.size) // 21 before the 11 outdated recipes were dropped, 16 before the 3 broken v26 part scenarios (2026-12-09)
        for ((id, r) in remise) {
            assertTrue(id, r.endsWith(";egalprojet=${ScenariosTour10.REMISE}"))
            assertTrue(id, r.indexOf("memoprojet") in 0 until r.lastIndexOf("egalprojet"))
        }
    }

    // ---- SEA-01: a place out of the list's view ----------------------------------------------------------------------

    @Test
    fun aPlaceOutOfViewIsGreyNotRed() {
        val c = carnet()
        val e = Ecran(mutableSetOf("son_1"))
        e.bornes["son_1"] = Rect(0f, 0f, 0f, 0f)
        val r = joueur(e, c).jouerRecette("p", "pos=son_1")
        assertTrue(r, r.startsWith("non mesuré") && ScenariosTour10.horsEcran("son_1") in r)
        e.bornes["son_1"] = Rect(0f, 0f, 10f, 10f)
        val f = joueur(e, c).also { e.onClick = { e.bornes["son_1"] = Rect(0f, 0f, 0f, 0f) } }
        e.tags += "b"
        assertTrue(f.jouerRecette("q", "pos=son_1;tap=b;fixe=son_1").startsWith("non mesuré"))
    }

    // ---- M1: the exact counts ------------------------------------------------------------------------------------------

    @Test
    fun theRobotPlaysAndLeavesTheExpectedNumbers() {
        assertEquals(100, RecetteRobot.RECETTES.size) // 123, then 112 (11 outdated recipes dropped), then 107 (5 passed in v25), then 100 (7 broken scenarios dropped in v26), 2026-12-09
        assertEquals(22, RecetteRobot.RAISONS.size)
        assertTrue(RecetteRobot.RECETTES.keys.none { it in RecetteRobot.RAISONS })
        // BENTEST-V33: the 23 controls that passed in v32 left the recette, so only 77 recipes are played.
        assertEquals(RecetteRobot.RECETTES.size - 23, RecetteRobot.LISTE.size)
    }

    // ---- M3: « Retour au menu » and its file ---------------------------------------------------------------------------

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @After
    fun clean() {
        Robot.etatEssai(Robot.Etat())
        Robot.dir(context).deleteRecursively()
    }

    @Test
    fun backToTheMenuKeepsTheLogbookAndStaysTheMenu() {
        val c = Robot.carnet(context)
        c.add(Carnet.DEBUT, "a")
        c.add(Carnet.REUSSI, "a")
        Robot.etatEssai(Robot.Etat(verdict = "1 réussie", interrompu = "Étape a", passage = Robot.ECLAIR))
        Robot.retourMenu(context)
        assertEquals("2", File(Robot.dir(context), "menu.txt").readText().trim())
        assertNull(Robot.etat.value.verdict)
        assertNull(Robot.etat.value.interrompu)
        assertEquals(2, c.lines().size)
        // Opened again: still the menu.
        Robot.look(context)
        assertNull(Robot.etat.value.verdict)
        // A new run writes in the logbook: the menu mark no longer holds.
        c.add(Carnet.DEBUT, "b")
        assertFalse(Robot.resteAuMenu(File(Robot.dir(context), "menu.txt").readText().trim().toInt(), c.lines().size))
    }

    @Test
    fun backToTheMenuDoesNothingWhileTheRobotWorks() {
        Robot.etatEssai(Robot.Etat(running = true, step = "Étape a"))
        Robot.retourMenu(context)
        assertFalse(File(Robot.dir(context), "menu.txt").exists())
        assertEquals("Étape a", Robot.etat.value.step)
    }

    @Test
    fun everyRecipeLeftOutOfRobolectricIsARealRecipeWithAReason() {
        val hors = RecetteVraieAppliTest.HORS_ROBOLECTRIC
        assertTrue("not recipes: ${hors.keys - RecetteRobot.RECETTES.keys}", RecetteRobot.RECETTES.keys.containsAll(hors.keys))
        assertTrue(hors.values.all { it.isNotBlank() })
        assertTrue("recipes still play on the real app here", RecetteRobot.RECETTES.keys.count { it !in hors } >= 20) // 25 before CMA-84 and SONS-84 passed in v25, 23 before 3 broken v26 scenarios were dropped (2026-12-09)
    }
}
