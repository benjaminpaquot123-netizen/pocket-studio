package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** BenStudio Test v17 (Benjamin's v16 run, 2026-12-04, test 83 of 240). */
class V17BenTestTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private fun etape(name: String) = Etape(name, "Étape $name", 1_000) { "ok" }
    private fun l(kind: String, step: String, text: String = "") = Carnet.Ligne(0, kind, step, text)

    /**
     * V4: « Guide sur House » begun, left without its end (the run picked up past it), then fifteen tests played:
     * the step in progress is not « Guide sur House » any more.
     */
    @Test
    fun aStepLeftWithoutItsEndIsNotShownAsTheCurrentOneLater() {
        val steps = listOf(etape("guide_house")) + (1..15).map { etape("t$it") }
        val lines = listOf(l(Carnet.DEBUT, "guide_house")) + (1..15).flatMap { listOf(l(Carnet.DEBUT, "t$it"), l(Carnet.REUSSI, "t$it")) }
        val p = Progression.de(lines, steps)
        assertNull(p.enCours)
        assertEquals(15, p.joues)
        // The next test begun is the one shown, with its place.
        val p2 = Progression.de(lines + l(Carnet.DEBUT, "guide_house"), steps)
        assertEquals("Étape guide_house", p2.label)
        assertEquals(1, p2.numero)
    }

    @Test
    fun theLastTestBegunIsTheCurrentOne() {
        val steps = listOf(etape("a"), etape("b"), etape("c"))
        val p = Progression.de(listOf(l(Carnet.DEBUT, "a"), l(Carnet.REUSSI, "a"), l(Carnet.DEBUT, "b")), steps)
        assertEquals("b", p.enCours)
        assertEquals("Étape b", p.label)
        assertEquals(2 to 3, p.numero to p.total)
        assertEquals(1, p.joues)
    }

}

/** V3: « Contrôler puis découvrir » and « Tout tester » in parts of 30 tests at most. */
class V17PartiesTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private fun l(kind: String, step: String, text: String = "") = Carnet.Ligne(0, kind, step, text)
    private val played = ArrayList<String>()
    private fun etapes(n: Int) = (1..n).map { i -> Etape("t$i", "Test $i", 1_000) { played += "t$i"; "ok" } }

    @Test
    fun aLongRunIsPlayedInPartsOfThirtyAndNoTestTwice() {
        val carnet = Carnet(File(tmp.root, "c.tsv"))
        val steps = etapes(70)
        fun passage() = Passage(carnet, steps, compteur = true, partie = 30)
        passage().run()
        assertEquals(30, played.size)
        assertFalse(passage().finished())
        assertEquals("Partie 1 sur 3 finie", Progression.de(carnet.lines(), steps).partieFinie)
        passage().run()
        assertEquals(60, played.size)
        assertEquals("Partie 2 sur 3 finie", Progression.de(carnet.lines(), steps).partieFinie)
        passage().run()
        assertEquals(steps.map { it.name }, played)
        assertTrue(passage().finished())
        assertNull(Progression.de(carnet.lines(), steps).partieFinie)
        assertEquals(70, Progression.de(carnet.lines(), steps).joues)
    }

    /** v16's logbook (83 played, the 84th begun when the update killed the app): the next part goes on with 30 fresh tests; the cut one is played
     * again after them (v20: never the same test twice in a row). */
    @Test
    fun aTestCutByAnUpdateResumesInTheNextPart() {
        val carnet = Carnet(File(tmp.root, "c.tsv"))
        val steps = etapes(240)
        (1..83).forEach { carnet.add(Carnet.DEBUT, "t$it"); carnet.add(Carnet.REUSSI, "t$it") }
        carnet.add(Carnet.DEBUT, "t84")
        Passage(carnet, steps, partie = 30).run()
        assertEquals((85..114).map { "t$it" }, played)
        assertEquals("t84", Passage(carnet, steps, partie = 30).remaining().last().name)
        val lines = carnet.lines()
        assertTrue(lines.none { it.kind == Carnet.PLANTAGE })
        assertEquals(113, Progression.de(lines, steps).joues)
        assertEquals("Partie 1 sur 6 finie", Progression.de(lines, steps).partieFinie)
    }

    /** A test that kills the app every time is played twice at most, then noted as a crash: the run always ends. */
    @Test
    fun aTestCutTwiceIsACrash() {
        val carnet = Carnet(File(tmp.root, "c.tsv"))
        val steps = etapes(3)
        carnet.add(Carnet.DEBUT, "t1")
        Passage(carnet, steps, partie = 30).recover()
        carnet.add(Carnet.DEBUT, "t1")
        Passage(carnet, steps, partie = 30).run()
        val lines = carnet.lines()
        assertEquals(1, lines.count { it.kind == Carnet.PLANTAGE && it.step == "t1" })
        assertEquals(listOf("t2", "t3"), played)
        assertTrue(lines.any { it.kind == Carnet.FINI })
    }
}

/** V1, V2, V3, V5 on the home screen. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class V17EcranTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val tmp = TemporaryFolder()

    /** V1: v16's logbook read by v17 (nothing empties it). Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. »): the pack says how far it went and goes on from there. */
    @Test
    fun theHomeCountsTheTestsAlreadyPlayed() {
        val carnet = Carnet(File(tmp.root, "carnet.tsv"))
        val steps = (1..240).map { Etape("t$it", "Test $it", 1_000) { "ok" } }
        (1..83).forEach { carnet.add(Carnet.DEBUT, "t$it"); carnet.add(Carnet.REUSSI, "t$it") }
        carnet.add(Carnet.DEBUT, "t84")
        val point = Progression.de(Carnet(File(tmp.root, "carnet.tsv")).lines(), steps)
        assertEquals("partiel : 83 joués sur 240", point.partiel())
        val ids = EssaiPaquets.ROBOT.take(50)
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, ids)), EssaiPaquets.tout(ids.take(23)))
        compose.setContent { e.Ecran() }
        compose.onNodeWithTag("bentest_paquet_1_avancement").assertTextEquals("23 sur 50")
        compose.onNodeWithTag("bentest_paquet_1_fait").assertDoesNotExist()
        compose.onNodeWithTag("bentest_paquet_1").performScrollTo().performClick()
        assertEquals(listOf(1 to ids.drop(23)), e.joues)
    }

    /** V2, Lot BENTEST-NEUF (Benjamin, 2026-12-29: « quand on clique en bas sur générer rapport il prend uniquement les vert »): a run can be stopped after its check, the report is then one touch away. */
    @Test
    fun aRunCanBeStoppedToSendTheReport() {
        var stop = 0
        compose.setContent { BenTestScreen(Robot.Etat(running = true, step = "Test 5", numero = 5, total = 30, paquet = 1), emptyList(), BenTestActions(arreter = { stop++ })) }
        compose.onNodeWithTag("bentest_arreter").performScrollTo().performClick()
        assertEquals(1, stop)
        compose.onNodeWithTag("bentest_arret_demande").assertExists()
    }

    /** V3, Lot BENTEST-NEUF (Benjamin, 2026-12-29: « quand on clique en bas sur générer rapport il prend uniquement les vert »): a pack over, the home offers its report and the next pack; the pack not over does not go. */
    @Test
    fun aPartOverOffersItsReportAndTheNextPart() {
        val (un, deux) = EssaiPaquets.ROBOT.take(100).chunked(50)
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, un), EssaiPaquets.paquet(2, deux)), EssaiPaquets.tout(un + deux.take(3)))
        compose.setContent { e.Ecran() }
        compose.onNodeWithTag("bentest_generer_rapport").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_rapport_annonce").assertTextEquals("1 paquet vert, 50 contrôles")
        assertEquals("nothing sent before « Envoyer »", 0, e.envois)
        compose.onNodeWithTag("bentest_rapport_envoyer").performClick()
        assertEquals(1, e.envois)
        compose.onNodeWithTag("bentest_paquet_2").performScrollTo().performClick()
        assertEquals(listOf(2 to deux.drop(3)), e.joues)
    }

    /** V5, Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. »): doing a green pack again asks first; « Le garder » keeps everything. */
    @Test
    fun startingOverAsksFirst() {
        val ids = EssaiPaquets.ROBOT.take(3)
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, ids)), EssaiPaquets.tout(ids))
        compose.setContent { e.Ecran() }
        compose.onNodeWithTag("bentest_paquet_1").performScrollTo().performClick()
        compose.onNodeWithTag("bentest_garder").performClick()
        assertTrue(e.refaits.isEmpty() && e.joues.isEmpty())
        compose.onNodeWithTag("bentest_refaire").assertDoesNotExist()
        compose.onNodeWithTag("bentest_paquet_1_fait").assertExists()
        compose.onNodeWithTag("bentest_paquet_1").performScrollTo().performClick()
        compose.onNodeWithTag("bentest_refaire").performClick()
        assertEquals(listOf(1), e.refaits)
    }
}
