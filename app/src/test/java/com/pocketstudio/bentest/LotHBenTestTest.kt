package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

    /** H1: after a run (verdict shown), « Retour au menu » brings the home back in one touch, nothing erased. */
    @Test
    fun theMenuIsOneTouchAwayAfterARun() {
        var menu = 0
        var reset = 0
        val actions = BenTestActions(menu = { menu++ }, reset = { reset++ })
        compose.setContent { BenTestScreen(Robot.Etat(verdict = "1 réussie, 0 ratée, 0 plantage", joues = 3), emptyList(), actions) }
        compose.onNodeWithTag("bentest_retour_menu").performScrollTo().performClick()
        assertEquals(1, menu)
        assertEquals(0, reset)
    }

    /** H1: the same in a part over and in a run stopped in a test. */
    @Test
    fun theMenuIsThereOnAPartOverAndAStoppedRun() {
        var e by mutableStateOf(Robot.Etat(partieFinie = "Partie 1", joues = 50))
        var menu = 0
        compose.setContent { BenTestScreen(e, emptyList(), BenTestActions(menu = { menu++ })) }
        compose.onNodeWithTag("bentest_retour_menu").performScrollTo().performClick()
        e = Robot.Etat(interrompu = "Étape B", joues = 2)
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_retour_menu").performScrollTo().performClick()
        assertEquals(2, menu)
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

    /** H2: the recette's scenarios run in « Tout tester » and in their own pack, through tour 10's recipe player. */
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

    /** H2: every tag a recipe waits for or touches exists in the app (a renamed tag would fail every run). */
    @Test
    fun theRecipesTagsExistInTheApp() {
        // The app and the shared ui module (HelpDot's « help_<term> » is built there).
        val text = listOf(File("src/main/java"), File("../ui-components/src/main/java")).flatMap { it.walkTopDown().toList() }.filter { it.extension == "kt" }.joinToString("\n") { String(Files.readAllBytes(it.toPath())) }
        // Review fix: the built tags are checked too: plus_<key> only for an entry without a page (AppSpaces: a page's
        // entry is tool_<page>), tool_<page> for an entry opening that page, tab_<key> for a key the app names.
        val plus = Regex("PlusEntry\\(\"([A-Za-z]+)\"[^\\n]*").findAll(text).filter { "page =" !in it.value }.map { it.groupValues[1] }.toSet()
        val pages = Regex("page = ToolPage\\.([A-Za-z]+)").findAll(text).map { it.groupValues[1] }.toSet()
        // Tags built at runtime (« "padlive_pad_$i" », « "step_${s.index}" »): each template literal becomes a pattern.
        // A template with under 3 letters of its own (« "${tag}_$i" ») would match anything: left out.
        val gabarits = Regex("\"([A-Za-z0-9_.]*\\$[^\"\\s]*)\"").findAll(text).map { m ->
            m.groupValues[1].split(Regex("\\$\\{[^}]*\\}|\\$[A-Za-z_][A-Za-z0-9_]*"))
        }.filter { bouts -> bouts.sumOf { it.count(Char::isLetter) } >= 3 }.map { bouts ->
            // A leading variable is a handed-in prefix (« synth_sounds »); any other is one word, or a lower-case id (« acid_techno »).
            Regex(bouts.mapIndexed { k, it -> (if (k == 0) "" else if (k == 1 && bouts[0].isEmpty()) ".+" else "[^_]+(?:_[a-z][a-z0-9]*)*") + Regex.escape(it) }.joinToString(""))
        }.toList()
        val manquants = mutableListOf<String>()
        for ((id, recette) in RecetteRobot.RECETTES) {
            for (op in recette.split(';')) {
                val nom = op.substringBefore('=')
                if (nom !in setOf("vu", "pasvu", "tap", "tapsi", "unde", "long", "texte", "saisir", "pos", "fixe", "coche", "pascoche", "memo", "change", "egal")) continue
                for (tag in op.substringAfter('=').substringBefore('@').substringBefore('~').split(',')) {
                    val ok = when {
                        tag.startsWith("plus_") -> tag.removePrefix("plus_") in plus
                        tag.startsWith("tool_") -> tag.removePrefix("tool_") in pages
                        tag.startsWith(InAppDriver.TEXTE) -> tag.removePrefix(InAppDriver.TEXTE) in text
                        tag.startsWith("tab_simple_") -> "NavEntry(\"simple_${'$'}{st.name}\"" in text && "    ${tag.removePrefix("tab_simple_")}(Icons." in text
                        tag.startsWith("tab_") -> "\"${tag.removePrefix("tab_")}\"" in text
                        // A row built from a tag handed in (« "${'$'}{keyTag}_${'$'}note" » with keyTag = "key", a menu's "${'$'}{tag}_${'$'}i", a shelf's "${'$'}{ui.tag}_sound" then its "${'$'}{tag}_${'$'}i").
                        Regex("(.+)_\\d+").matches(tag) && tag.substringBeforeLast('_').let { pre -> listOf("tag = \"", "Tag: String = \"").any { "$it$pre\"" in text } || gabarits.any { g -> g.matches(pre) } } -> true
                        else -> "\"$tag\"" in text || gabarits.any { it.matches(tag) }
                    }
                    if (!ok) manquants += "$id: « $tag »"
                }
            }
        }
        assertEquals(emptyList<String>(), manquants)
        assertTrue("plus_Midi is built as tool_Midi", "Midi" !in plus && "Midi" in pages)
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

    /** H2 on the menu: the recette card says how many the robot plays and starts it in one touch. */
    @Test
    fun theMenuSaysHowManyAreAutomaticAndStartsThem() {
        var started = 0
        compose.setContent { RecetteCarte(Recette.parties(), emptyMap(), ouvrir = {}, robot = { started++ }) }
        compose.onNodeWithTag("bentest_recette_auto").assertTextContains("${RecetteRobot.combien()} contrôles sur", substring = true)
        compose.onNodeWithTag("bentest_recette_robot").performClick()
        assertEquals(1, started)
    }

    /** H2 in a part: the robot's controls are skipped, a manual one says why the robot can't, the end says what's left to it. */
    @Test
    fun aPartSkipsTheRobotsControlsAndSaysWhy() {
        val parties = Recette.parties()
        // H2: most controls are the robot's now; a part with two of Benjamin's and a robot's one between them.
        val k = parties.indexOfFirst { p ->
            val main = p.filterNot { RecetteRobot.automatique(it) }
            main.size >= 2 && p.subList(p.indexOf(main[0]), p.indexOf(main[1])).any { RecetteRobot.automatique(it) }
        }
        assertTrue(k >= 0)
        val main = parties[k].filterNot { RecetteRobot.automatique(it) }
        val notes = mapOf(main[0].id to Recette.Note(Recette.Reponse.OUI))
        compose.setContent { RecetteEcran(k, parties, notes, noter = { _, _ -> }, ouvrir = {}, retour = {}) }
        compose.onNodeWithTag("bentest_recette_geste").assertTextContains(main[1].geste, substring = true)
        compose.onNodeWithTag("bentest_recette_raison").assertTextContains("le robot ne peut pas juger", substring = true)
    }

    @Test
    fun aPartDoneByHandWaitsForTheRobot() {
        val parties = Recette.parties()
        val p1 = parties[0]
        val notes = p1.filterNot { RecetteRobot.automatique(it) }.associate { it.id to Recette.Note(Recette.Reponse.OUI) }
        // In a column as on the menu: bare, the buttons would lie on each other and the touch land on the top one.
        compose.setContent { Column { RecetteEcran(0, parties, notes, noter = { _, _ -> }, ouvrir = {}, retour = {}) } }
        compose.onNodeWithTag("bentest_recette_attend_robot").assertTextContains("Le robot doit encore jouer", substring = true)
        compose.onNodeWithTag("bentest_recette_partie_finie").assertDoesNotExist()
        // Review fix: a control the robot could not judge can be answered by hand.
        compose.onNodeWithTag("bentest_recette_a_la_main").performClick()
        val premier = p1.first { RecetteRobot.automatique(it) }
        compose.onNodeWithTag("bentest_recette_geste").assertTextContains(premier.geste, substring = true)
    }
}
