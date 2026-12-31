package com.pocketstudio.bentest

import android.Manifest
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand
 * c'est fait. Et quand on clique en bas sur générer rapport il prend uniquement les vert. »): the packs on the screen,
 * on a narrow phone (360 dp).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class PaquetsEcranTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun toucher(tag: String) {
        compose.onNodeWithTag(tag).performScrollTo().performClick()
        compose.waitForIdle()
    }

    private fun photo(nom: String) = captureScreenRoboImage("build/outputs/roborazzi/bentest-neuf-$nom.png") // the entire window, dialogs included

    private val tous = PaquetsListe.TOUS

    /** The home: the packs, their subject, one report button; nothing else to touch. */
    @Test
    fun theHomeHoldsThePacksAndOneReportButton() {
        compose.setContent { EssaiPaquets(tous).Ecran() }
        compose.seulementLesPaquets()
        tous.forEach { compose.onNodeWithTag("bentest_paquet_${it.numero}").performScrollTo().assertIsDisplayed().assertHeightIsAtLeast(56.dp) }
        compose.onNodeWithTag("bentest_generer_rapport").assertIsDisplayed().assertHeightIsAtLeast(56.dp)
        compose.onNodeWithTag("bentest_paquet_1").performScrollTo()
        photo("accueil-neuf")
    }

    /** Green with the word « Fait » and the number of ❌; stopped on the way: « 23 sur 50 », not green. */
    @Test
    fun aFinishedPackSaysDoneAndACutOneSaysHowFar() {
        val rates = tous[1].ids.take(2)
        val notes = EssaiPaquets.tout(tous[0].ids + tous[1].ids) + EssaiPaquets.tout(rates, Recette.Reponse.NON) + EssaiPaquets.tout(tous[2].ids.take(23))
        compose.setContent { EssaiPaquets(tous, notes).Ecran() }
        compose.onNodeWithTag("bentest_paquet_1_fait").assertTextContains("Fait", substring = true)
        compose.onNodeWithTag("bentest_paquet_2_fait").assertTextContains("Fait", substring = true)
        compose.onNodeWithTag("bentest_paquet_2_avancement").assertTextContains("2 ❌", substring = true)
        compose.onNodeWithTag("bentest_paquet_3_fait").assertDoesNotExist()
        compose.onNodeWithTag("bentest_paquet_3_avancement").assertTextEquals("23 sur 50")
        compose.onNodeWithTag("bentest_paquet_4_avancement").assertTextEquals("0 sur 50")
        photo("accueil-vert-rates-en-cours")
    }

    /** One touch and the robot plays; then one question at a time; the last answer turns the pack green, on the home. */
    @Test
    fun aPackIsPlayedByTheRobotThenAskedOneQuestionAtATime() {
        val robot = EssaiPaquets.ROBOT.take(2)
        val main = EssaiPaquets.MAIN.take(3)
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, robot + main), EssaiPaquets.paquet(2, EssaiPaquets.ROBOT.drop(2).take(4))))
        compose.setContent { e.Ecran() }
        toucher("bentest_paquet_1")
        assertEquals(listOf(1 to robot), e.joues)
        e.etat = Robot.Etat(running = true, paquet = 1, step = "Le morceau joue", numero = 1, total = 2)
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_compteur").assertTextContains("Test 1 sur 2", substring = true)
        photo("en-cours")
        e.reponses = Robot.Reponses(robot.associateWith { Recette.Note(Recette.Reponse.OUI) })
        e.etat = Robot.Etat()
        compose.waitForIdle()
        main.forEachIndexed { i, id ->
            compose.onNodeWithTag("bentest_question_compteur").assertTextContains("Question ${i + 1} sur 3", substring = true)
            compose.onNodeWithTag("bentest_geste").assertTextContains(Paquets.controle(id)!!.geste, substring = true)
            listOf("bentest_oui", "bentest_non", "bentest_passer").forEach { compose.onNodeWithTag(it).assertIsDisplayed().assertHeightIsAtLeast(56.dp) }
            if (i == 0) photo("controle")
            toucher(listOf("bentest_oui", "bentest_non", "bentest_passer")[i])
        }
        assertEquals(listOf(Recette.Reponse.OUI, Recette.Reponse.NON, Recette.Reponse.PASSE), main.map { e.note(it)?.reponse })
        compose.onNodeWithTag("bentest_paquet_1_fait").assertTextContains("Fait", substring = true)
        compose.onNodeWithTag("bentest_paquet_1_avancement").assertTextContains("1 ❌", substring = true)
        compose.seulementLesPaquets(e.paquets)
    }

    /** A pack cut on the way opens where it was, its answers read again. */
    @Test
    fun aPackGoesOnWhereItWas() {
        val main = EssaiPaquets.MAIN.take(5)
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, main)), EssaiPaquets.tout(main.take(3)))
        compose.setContent { e.Ecran() }
        toucher("bentest_paquet_1")
        compose.onNodeWithTag("bentest_question_compteur").assertTextContains("Question 4 sur 5", substring = true)
        compose.onNodeWithTag("bentest_geste").assertTextContains(Paquets.controle(main[3])!!.geste, substring = true)
        assertTrue(e.joues.isEmpty())
    }

    /** What is not prepared never blocks a pack: « Passer » closes those checks, with the reason in the report. */
    @Test
    fun whatIsNotPreparedCanBePassed() {
        val ids = ScenariosRemix.LISTE.take(3).map { it.id }
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, ids)))
        compose.setContent { e.Ecran() }
        toucher("bentest_paquet_1")
        photo("preparation-remix")
        toucher("bentest_preparation_passer")
        assertEquals(List(3) { Recette.Reponse.PASSE to Paquets.raisonPasse(Paquets.Besoin.REMIX) }, ids.map { e.note(it)!!.let { n -> n.reponse to n.texte } })
        compose.onNodeWithTag("bentest_paquet_1_fait").assertExists()
    }

    /** The robot's timed questions: Benjamin is told to stay before they start, and while they run (relecture M2). */
    @Test
    fun theTimedQuestionsAreAnnouncedBeforeTheyStart() {
        val ids = listOf("sortie_change", "economie_energie", "oreille_2_house")
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, ids)))
        compose.setContent { e.Ecran() }
        toucher("bentest_paquet_1")
        assertEquals("nothing starts by itself", emptyList<Pair<Int, List<String>>>(), e.joues)
        compose.onNodeWithTag("bentest_presence_phrase").assertTextContains("Reste près du téléphone", substring = true)
        photo("reste-pres")
        toucher("bentest_lancer")
        assertEquals(listOf(1 to ids), e.joues)
        e.etat = Robot.Etat(running = true, paquet = 1, step = "Changer de sortie", numero = 1, total = 3, presence = true)
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_consigne").assertTextContains("Reste près du téléphone", substring = true)
        photo("en-cours-reste-pres")
        e.etat = e.etat.copy(presence = false)
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_consigne").assertTextContains("Pose le téléphone", substring = true)
    }

    /** A report that cannot be read says so: never « Aucun paquet vert » over green packs (relecture m4). */
    @Test
    fun aBrokenReportIsNotSaidToBeEmpty() {
        val e = EssaiPaquets(tous, EssaiPaquets.tout(tous[0].ids)).apply { panne = true }
        compose.setContent { e.Ecran() }
        compose.onNodeWithTag("bentest_generer_rapport").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_rapport_vide").assertDoesNotExist()
        compose.onNodeWithTag("bentest_rapport_erreur").assertExists()
        compose.onNodeWithTag("bentest_rapport_ok").performClick()
        assertEquals(0, e.envois)
    }

    /** The report says what leaves before it leaves; « Annuler » sends nothing. */
    @Test
    fun theReportSaysWhatLeavesBeforeSending() {
        val e = EssaiPaquets(tous, EssaiPaquets.tout(tous.take(3).flatMap { it.ids }))
        compose.setContent { e.Ecran() }
        compose.onNodeWithTag("bentest_generer_rapport").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_rapport_annonce").assertTextEquals("3 paquets verts, 150 contrôles")
        photo("annonce-rapport")
        compose.onNodeWithTag("bentest_rapport_annuler").performClick()
        compose.waitForIdle()
        assertEquals(0, e.envois)
        compose.onNodeWithTag("bentest_generer_rapport").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_rapport_envoyer").performClick()
        compose.waitForIdle()
        assertEquals(1, e.envois)
    }

    /** Nothing green: said, nothing sent. */
    @Test
    fun nothingGreenIsSaidAndNothingIsSent() {
        val e = EssaiPaquets(tous, EssaiPaquets.tout(tous[0].ids.dropLast(1)))
        compose.setContent { e.Ecran() }
        compose.onNodeWithTag("bentest_generer_rapport").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_rapport_vide").assertExists()
        compose.onNodeWithTag("bentest_rapport_envoyer").assertDoesNotExist()
        photo("rapport-vide")
        compose.onNodeWithTag("bentest_rapport_ok").performClick()
        assertEquals(0, e.envois)
    }

    /** Big text on a small screen: everything stays within reach. */
    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun bigTextOnASmallScreenKeepsEverythingWithinReach() {
        RuntimeEnvironment.setFontScale(1.5f)
        val main = EssaiPaquets.MAIN.filter { it !in tous[1].ids && it !in tous[2].ids }.take(3)
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, main)) + tous.drop(1), EssaiPaquets.tout(tous[1].ids) + EssaiPaquets.tout(tous[2].ids.take(23)))
        compose.setContent { e.Ecran() }
        compose.onNodeWithTag("bentest_generer_rapport").assertIsDisplayed()
        photo("accueil-grand-texte")
        toucher("bentest_paquet_1")
        photo("controle-grand-texte")
        // The answers stay under the words that scroll: in sight before, and after the last button is reached.
        val reponses = listOf("bentest_oui", "bentest_non", "bentest_passer")
        reponses.forEach { compose.onNodeWithTag(it).assertIsDisplayed() }
        listOf("bentest_studio", "bentest_retour").forEach { compose.onNodeWithTag(it).performScrollTo().assertIsDisplayed() }
        reponses.forEach { compose.onNodeWithTag(it).assertIsDisplayed() }
        photo("controle-grand-texte-bas")
    }

    /** The biggest text on the smallest screen: the answers whole, and room left to read the check. */
    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun theBiggestTextLeavesRoomForTheWords() {
        RuntimeEnvironment.setFontScale(2f)
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, listOf("CMA-47"))))
        compose.setContent { e.Ecran() }
        toucher("bentest_paquet_1")
        photo("controle-police-200")
        val haut = compose.onNodeWithTag("bentest_oui").fetchSemanticsNode().boundsInRoot.top
        assertTrue("les réponses mangent l'écran : elles commencent à $haut", haut > compose.onRoot().fetchSemanticsNode().size.height / 2)
        val geste = compose.onNodeWithTag("bentest_geste").performScrollTo().fetchSemanticsNode().boundsInRoot
        assertTrue("la consigne se lit au-dessus", geste.height > 0 && geste.bottom <= haut)
    }

    /** Retour de la simulation, D1 (grave): two quick touches on an answer went on to the next check, answered without being read. */
    @Test
    fun aDoubleTouchAnswersTheCheckOnScreenOnly() = doubleToucher("bentest_oui")

    @Test
    fun aDoubleTouchOnNoAnswersTheCheckOnScreenOnly() = doubleToucher("bentest_non")

    @Test
    fun aDoubleTouchOnSkipAnswersTheCheckOnScreenOnly() = doubleToucher("bentest_passer")

    private fun doubleToucher(bouton: String) {
        val main = EssaiPaquets.MAIN.take(3)
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, main)))
        compose.setContent { e.Ecran() }
        toucher("bentest_paquet_1")
        deuxTouchers(bouton, bouton)
        assertEquals("$bouton touched twice", setOf(main[0]), e.reponses.notes.keys)
        compose.onNodeWithTag("bentest_geste").assertTextContains(Paquets.controle(main[1])!!.geste)
        // Read, then touched as usual.
        compose.onNodeWithTag(bouton).performScrollTo().performTouchInput { click() }
        compose.waitForIdle()
        assertEquals("$bouton touched once the next check is read", main.take(2).toSet(), e.reponses.notes.keys)
    }

    /** The same on the last check: the home that comes up does not take the second touch (a pack opened, a report asked for). */
    @Test
    fun aDoubleTouchOnTheLastCheckOpensNothingAtHome() {
        val main = EssaiPaquets.MAIN.take(4)
        val e = EssaiPaquets((0..3).map { EssaiPaquets.paquet(it + 1, listOf(main[it])) })
        compose.setContent { e.Ecran() }
        toucher("bentest_paquet_1")
        compose.onNodeWithTag("bentest_passer").performScrollTo().performTouchInput { doubleClick() }
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_paquet_1_fait").assertExists()
        compose.onNodeWithTag("bentest_geste").assertDoesNotExist()
        compose.onNodeWithTag("bentest_rapport_envoyer").assertDoesNotExist()
        compose.onNodeWithTag("bentest_paquet_2").performScrollTo().performTouchInput { click() }
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_geste").assertTextContains(Paquets.controle(main[1])!!.geste)
    }

    /** A finger down since before the next check came up, lifted long after: it answers nothing. */
    @Test
    fun aFingerDownSinceTheCheckBeforeAnswersNothing() {
        val main = EssaiPaquets.MAIN.take(3)
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, main)))
        compose.setContent { e.Ecran() }
        toucher("bentest_paquet_1")
        compose.onNodeWithTag("bentest_passer").performScrollTo().performTouchInput { down(center) }
        compose.runOnIdle { e.actions.repondre(main[0], Recette.Reponse.OUI, "") }
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithTag("bentest_passer").performTouchInput { up() }
        compose.waitForIdle()
        assertEquals(setOf(main[0]), e.reponses.notes.keys)
    }

    /** Two touches [ecart] ms apart, the clock held between them. */
    private fun deuxTouchers(premier: String, second: String, ecart: Long = 200) {
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag(premier).performTouchInput { click() }
        repeat((ecart / 16).toInt()) { compose.mainClock.advanceTimeByFrame(); compose.runOnIdle { } }
        compose.onNodeWithTag(second).performTouchInput { click() }
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
    }

    /** A window that opens under the finger takes no second touch: « Le refaire » erases fifty answers. */
    @Test
    fun aWindowTakesNoTouchAsItOpens() {
        val main = EssaiPaquets.MAIN.take(1)
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, main)), EssaiPaquets.tout(main))
        compose.setContent { e.Ecran() }
        for ((ouvre, bouton) in listOf("bentest_paquet_1" to "bentest_refaire", "bentest_generer_rapport" to "bentest_rapport_envoyer")) {
            deuxTouchers(ouvre, bouton)
            assertEquals("$bouton touched as it opens", 0, e.refaits.size + e.envois)
            compose.onNodeWithTag(bouton).performTouchInput { click() }
            compose.waitForIdle()
            assertEquals("$bouton once read", 1, e.refaits.size + e.envois)
            e.refaits.clear()
        }
    }

    /** A second touch beside a window does not shut it before it is read; its own buttons do. */
    @Test
    fun aTouchBesideAWindowLeavesItOpen() {
        val main = EssaiPaquets.MAIN.take(1)
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, main)), EssaiPaquets.tout(main))
        compose.setContent { e.Ecran() }
        for ((ouvre, ferme) in listOf("bentest_paquet_1" to "bentest_garder", "bentest_generer_rapport" to "bentest_rapport_annuler")) {
            compose.onNodeWithTag(ouvre).performTouchInput { click() }
            compose.waitForIdle()
            compose.runOnUiThread {
                val fenetre = org.robolectric.shadows.ShadowDialog.getLatestDialog()
                for (geste in listOf(android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_UP)) {
                    val m = android.view.MotionEvent.obtain(0, 10, geste, -200f, -200f, 0)
                    fenetre.dispatchTouchEvent(m)
                    m.recycle()
                }
            }
            compose.waitForIdle()
            compose.onNodeWithTag(ferme).performTouchInput { click() }
            compose.waitForIdle()
            compose.onNodeWithTag(ferme).assertDoesNotExist()
        }
    }

    /** A window just closed leaves no touch to what is under it. */
    @Test
    fun aWindowClosedLeavesNoTouchToTheHome() {
        val main = EssaiPaquets.MAIN.take(2)
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, main.take(1)), EssaiPaquets.paquet(2, main.drop(1))), EssaiPaquets.tout(main.take(1)))
        compose.setContent { e.Ecran() }
        for ((ouvre, ferme) in listOf("bentest_paquet_1" to "bentest_garder", "bentest_generer_rapport" to "bentest_rapport_annuler")) {
            compose.onNodeWithTag(ouvre).performTouchInput { click() }
            deuxTouchers(ferme, "bentest_paquet_2")
            compose.onNodeWithTag(ferme).assertDoesNotExist()
            compose.onNodeWithTag("bentest_geste").assertDoesNotExist()
        }
        toucher("bentest_paquet_2")
        compose.onNodeWithTag("bentest_geste").assertExists()
    }


    /** Retour de la simulation, point 3: the microphone and the notifications asked for by one button, gone once given. */
    @Test
    fun oneButtonAsksForWhatIsMissing() {
        var demandes = 0
        fun droits(micro: Boolean, notif: Boolean) = BenTestActivity.PERMISSIONS.map { (p, mots) -> Triple(p, mots, if (p == Manifest.permission.RECORD_AUDIO) micro else notif) }
        var droits by androidx.compose.runtime.mutableStateOf(droits(micro = false, notif = false))
        compose.setContent { com.pocketstudio.ui.PocketStudioTheme { BenTestScreen(Robot.Etat(), droits, BenTestActions(allow = { demandes++ }), paquets = tous) } }
        val tag = "bentest_allow_micro_notifications"
        compose.onNodeWithTag(tag).assertTextEquals("Autoriser le micro et les notifications").assertHeightIsAtLeast(56.dp)
        compose.onNodeWithTag("bentest_allow_${Manifest.permission.RECORD_AUDIO}").assertDoesNotExist()
        compose.onNodeWithTag("bentest_allow_${Manifest.permission.POST_NOTIFICATIONS}").assertDoesNotExist()
        photo("accueil-autorisations")
        toucher(tag)
        assertEquals(1, demandes)
        droits = droits(micro = true, notif = false)
        compose.onNodeWithTag(tag).assertTextEquals("Autoriser les notifications")
        droits = droits(micro = false, notif = true)
        compose.onNodeWithTag(tag).assertTextEquals("Autoriser le micro")
        droits = droits(micro = true, notif = true)
        compose.onNodeWithTag(tag).assertDoesNotExist()
        compose.seulementLesPaquets()
    }

    /** Retour de la simulation, point 4: « Passer ces 1 contrôle ». */
    @Test
    fun oneCheckIsNotSaidAsMany() {
        val ids = ScenariosRemix.LISTE.map { it.id }
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, ids.take(1)), EssaiPaquets.paquet(2, ids.drop(1).take(2))))
        compose.setContent { e.Ecran() }
        toucher("bentest_paquet_1")
        compose.onNodeWithTag("bentest_preparation_passer").assertTextEquals("Passer ce contrôle")
        photo("preparation-un-seul")
        toucher("bentest_preparation_passer")
        toucher("bentest_paquet_2")
        compose.onNodeWithTag("bentest_preparation_passer").assertTextEquals("Passer ces 2 contrôles")
    }
}
