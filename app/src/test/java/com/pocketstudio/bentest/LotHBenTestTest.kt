package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.performScrollTo
import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot H (Benjamin's v24 run, 2026-12-09):
 * - H1 « Pour revenir au menu principal je dois cliquer sur Tout recommencer, pas le choix. »
 * - H2 « le robot ne joue pas les scénarios / la recette »: the controls it can judge alone are played and judged by it.
 * - H3 in « tout tester »'s report, steps with a red light were marked « ✅ réussie ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class LotHBenTestTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun l(kind: String, step: String, text: String = "") = Carnet.Ligne(0, kind, step, text)

    /** H3: a step that ended but whose light is red is never « ✅ réussie », and the verdict counts it as failed. */
    @Test
    fun aRedLightIsNeverASuccess() {
        val steps = listOf(Etape("a", "Étape A", 1_000) { "ok" }, Etape("b", "Étape B", 1_000) { "ok" })
        val lines = listOf(
            l(Carnet.DEBUT, "a"), l(Carnet.FEU, "a", "vert;fait"), l(Carnet.REUSSI, "a", "ok"),
            l(Carnet.DEBUT, "b"), l(Carnet.FEU, "b", "rouge;la lecture ne part pas"), l(Carnet.REUSSI, "b", "fini"),
        )
        for (tout in listOf(false, true)) {
            val md = Rapport.markdown(lines, steps, emptyList(), tout = tout)
            val rowB = md.lines().first { it.startsWith("| Étape B") }
            assertFalse(rowB, "✅" in rowB)
            assertFalse(rowB, "réussie" in rowB)
            assertTrue(md.lines().first { it.startsWith("| Étape A") }, "✅ réussie" in md.lines().first { it.startsWith("| Étape A") })
        }
        assertEquals("1 réussie, 1 ratée, 0 plantage", Rapport.bilan(lines, steps).verdict())
    }

    /** H1, Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. »): from a pack begun, « Retour aux paquets » brings the home back in one touch, nothing erased. */
    @Test
    fun theMenuIsOneTouchAwayAfterARun() {
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, EssaiPaquets.ROBOT.take(3))), EssaiPaquets.tout(EssaiPaquets.ROBOT.take(1)))
        compose.setContent { e.Ecran() }
        compose.onNodeWithTag("bentest_paquet_1").performScrollTo().performClick()
        compose.onNodeWithTag("bentest_retour").performScrollTo().performClick()
        compose.seulementLesPaquets(e.paquets)
        assertEquals(1, e.reponses.notes.size)
        assertTrue(e.refaits.isEmpty())
    }

    /** H1, Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. »): a pack stopped by its robot keeps a way back too, and « Continuer ». */
    @Test
    fun theMenuIsThereOnAPartOverAndAStoppedRun() {
        val ids = EssaiPaquets.ROBOT.take(3)
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, ids)))
        e.etat = Robot.Etat(running = true, paquet = 1, step = "Étape B", numero = 2, total = 3)
        compose.setContent { e.Ecran() }
        compose.waitForIdle()
        e.reponses = Robot.Reponses(mapOf(ids[0] to Recette.Note(Recette.Reponse.OUI)))
        e.etat = Robot.Etat()
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_lancer").performScrollTo().performClick()
        assertEquals(listOf(1 to ids.drop(1)), e.joues)
        compose.onNodeWithTag("bentest_retour").performScrollTo().performClick()
        compose.seulementLesPaquets(e.paquets)
    }

    /** H1: the robot's home after « Retour au menu »: no verdict, no part over, nothing stopped; what was played stays. */
    @Test
    fun backToTheMenuKeepsWhatWasPlayed() {
        val fin = Robot.Etat(verdict = "v", partieFinie = "Partie 2", interrompu = "x", joues = 7, aRejouer = 1, passage = "tout")
        val menu = Robot.auMenu(fin)
        assertNull(menu.verdict)
        assertNull(menu.partieFinie)
        assertNull(menu.interrompu)
        assertEquals(7, menu.joues)
        assertEquals(1, menu.aRejouer)
        assertEquals("tout", menu.passage)
        // The logbook unchanged since the touch: the home stays the menu when the screen opens again.
        assertTrue(Robot.resteAuMenu(marque = 12, lignes = 12))
        assertFalse(Robot.resteAuMenu(marque = 12, lignes = 13))
        assertFalse(Robot.resteAuMenu(marque = null, lignes = 12))
    }

    /** H2: every control is either played by the robot or says why Benjamin keeps it; at least ten are automatic. */
    @Test
    fun everyControlIsTheRobotsOrSaysWhy() {
        val all = RecetteReprise.CONTROLES
        for (c in all) {
            if (RecetteRobot.automatique(c)) assertNull(c.id, RecetteRobot.raison(c))
            else assertFalse(c.id, RecetteRobot.raison(c).isNullOrBlank())
        }
        assertTrue(RecetteRobot.combien() >= 10)
        assertEquals(RecetteRobot.combien(), RecetteRobot.LISTE.size)
        assertTrue(RecetteRobot.resume(), RecetteRobot.resume().startsWith("${RecetteRobot.combien()} contrôles sur ${all.size}"))
        // Every robot recipe names a real control.
        assertTrue(RecetteRobot.RECETTES.keys.all { id -> all.any { it.id == id } })
    }

    /**
     * H2b: every control read from the screen, the project or the rendered sound is the robot's; Benjamin keeps at
     * most 25 of the 145 (the ear or a matter of taste), each with its reason.
     */
    @Test
    fun benjaminKeepsAtMostTwentyFiveControls() {
        val humains = RecetteReprise.CONTROLES.filterNot { RecetteRobot.automatique(it) }
        for (c in humains) assertFalse(c.id, RecetteRobot.raison(c).isNullOrBlank())
        assertTrue("${humains.size} contrôles à Benjamin : ${humains.map { it.id }}", humains.size <= 25)
        assertEquals(RecetteReprise.CONTROLES.size - humains.size, RecetteRobot.combien())
    }

    /** H2: the recette's scenarios run in their own pack, through tour 10's recipe player (« Tout tester » too: RobotH3Test). */
    @Test
    fun theRecetteScenariosAreInTheRobotsPacks() {
        val ids = RecetteRobot.LISTE.map { it.id }
        assertTrue(RecetteRobot.PAQUET in Scenarios.PAQUETS)
        assertEquals(ids, Scenarios.liste(RecetteRobot.PAQUET).map { it.id })
        assertTrue(Scenarios.TOUTES.map { it.id }.containsAll(ids))
        assertEquals(ids.size, ids.toSet().size)
        for (s in RecetteRobot.LISTE) {
            assertTrue(s.id, s.id.startsWith("t10_") && s.geste.orEmpty().startsWith(ScenariosTour10.PREFIXE))
            assertEquals(s.code, RecetteRobot.controle(s.id))
            for (op in s.geste.orEmpty().removePrefix(ScenariosTour10.PREFIXE).split(';').filter { it.isNotBlank() }) {
                assertTrue("${s.id}: $op", op.substringBefore('=') in ScenariosTour10.OPS)
            }
        }
    }

    /** H2: the robot's lights land in the recette: green = OK, red = not OK with the reason, grey = nothing; the last wins. */
    @Test
    fun theRobotsLightsLandInTheRecette() {
        val dir = Files.createTempDirectory("recette").toFile()
        val carnet = Recette.Carnet(File(dir, "recette.txt"))
        val a = RecetteRobot.scenarioId("SEA-28")
        val b = RecetteRobot.scenarioId("LP-47")
        val c = RecetteRobot.scenarioId("LP-61")
        RecetteRobot.reporter(
            listOf(
                l(Carnet.FEU, a, "rouge;d'abord raté"), l(Carnet.FEU, a, "vert;launch_continue là"),
                l(Carnet.FEU, b, "rouge;« padlive_pack » n'apparaît pas"),
                l(Carnet.FEU, c, "gris;pas le bon écran"),
                l(Carnet.FEU, "autre_etape", "vert;rien à voir"),
            ),
            carnet,
        )
        val n = carnet.lire()
        assertEquals(Recette.Reponse.OUI, n["SEA-28"]?.reponse)
        assertEquals(Recette.Reponse.NON, n["LP-47"]?.reponse)
        assertTrue(n["LP-47"]!!.texte, "padlive_pack" in n["LP-47"]!!.texte)
        assertNull(n["LP-61"])
        assertEquals(2, n.size)
    }

    /** Review fix: a hand answer stays; a robot's earlier answer is replaced by its new light. */
    @Test
    fun theRobotNeverOverwritesAHandAnswer() {
        val dir = Files.createTempDirectory("recette").toFile()
        val carnet = Recette.Carnet(File(dir, "recette.txt"))
        carnet.noter("SEA-28", Recette.Reponse.NON)
        carnet.noter("LP-47", Recette.Reponse.NON, "robot : raté")
        RecetteRobot.reporter(
            listOf(l(Carnet.FEU, RecetteRobot.scenarioId("SEA-28"), "vert;ok"), l(Carnet.FEU, RecetteRobot.scenarioId("LP-47"), "vert;ok")),
            carnet,
        )
        val n = carnet.lire()
        assertEquals(Recette.Reponse.NON, n["SEA-28"]?.reponse)
        assertEquals(Recette.Reponse.OUI, n["LP-47"]?.reponse)
    }

    /** Review fix: only this run's lights are reported (the robot's logbook keeps every run since « Effacer »). */
    @Test
    fun onlyThisRunsLightsAreReported() {
        val robot = File("src/benTest/java/com/pocketstudio/bentest/Robot.kt").readText()
        assertTrue(Regex("""val debut = c\.lines\(\)\.size[\s\S]*passage\.run""").containsMatchIn(robot))
        assertTrue("RecetteRobot.reporter(c.lines().drop(debut)" in robot)
    }

    /** H2, Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. »): a touch on a pack starts all the robot can play in it, without another menu. */
    @Test
    fun theMenuSaysHowManyAreAutomaticAndStartsThem() {
        val robot = EssaiPaquets.ROBOT.filter { it.startsWith(RecetteRobot.PREFIXE_ID) }.take(4)
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, robot + EssaiPaquets.MAIN.take(2))))
        compose.setContent { e.Ecran() }
        compose.onNodeWithTag("bentest_paquet_1").performScrollTo().performClick()
        assertEquals(listOf(1 to robot), e.joues)
    }

    /** H2, Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. »): only what the robot cannot judge is asked, and the question says why. */
    @Test
    fun aPartSkipsTheRobotsControlsAndSaysWhy() {
        val robot = EssaiPaquets.ROBOT.take(1)
        val main = EssaiPaquets.MAIN.take(2)
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, listOf(main[0]) + robot + main[1])), EssaiPaquets.tout(robot + main[0]))
        compose.setContent { e.Ecran() }
        compose.onNodeWithTag("bentest_paquet_1").performScrollTo().performClick()
        compose.onNodeWithTag("bentest_geste").assertTextContains(Paquets.controle(main[1])!!.geste, substring = true)
        compose.onNodeWithTag("bentest_question_compteur").assertTextContains("Question 2 sur 2", substring = true)
        compose.onNodeWithTag("bentest_raison").assertTextContains("robot ne peut pas juger", substring = true)
    }

    /** H2, Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. »): Benjamin's answers all given, the pack is not green while the robot has some left; what it could not judge is asked by hand. */
    @Test
    fun aPartDoneByHandWaitsForTheRobot() {
        val robot = EssaiPaquets.ROBOT.first { Paquets.controle(it) != null }
        val main = EssaiPaquets.MAIN.take(2)
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, main + robot)), EssaiPaquets.tout(main))
        compose.setContent { e.Ecran() }
        compose.onNodeWithTag("bentest_paquet_1_fait").assertDoesNotExist()
        compose.onNodeWithTag("bentest_paquet_1").performScrollTo().performClick()
        compose.onNodeWithTag("bentest_geste").assertDoesNotExist()
        e.reponses = e.reponses.copy(aLaMain = mapOf(robot to "pas le bon écran"))
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_geste").assertTextContains(Paquets.controle(robot)!!.geste, substring = true)
        compose.onNodeWithTag("bentest_raison").assertTextContains("pas le bon écran", substring = true)
        compose.onNodeWithTag("bentest_oui").performScrollTo().performClick()
        compose.onNodeWithTag("bentest_paquet_1_fait").assertExists()
    }
}
