package com.pocketstudio.bentest

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot BOUTONS-V37 (Benjamin, 2026-12-17: « Avec les boutons clairs sur uniquement les tests jamais effectués ou
 * recontrôlés uniquement »): two big buttons with their count, « Jamais testés (N) » and « À recontrôler (N) »; the
 * tests that replayed green steps fold under « Autres tests »; N is what the run really plays.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@com.pocketstudio.app.GardeTransverse
class BoutonsV37Test {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val app: Application get() = ApplicationProvider.getApplicationContext()

    private val controle = Retest.CONTROLES.first()
    private val recette = RecetteRobot.LISTE.first().id
    private val candidats = listOf(
        Robot.Candidat("ouverture", "Ouverture", Feu.VERT, false),
        Robot.Candidat(controle, "Contrôle", null, false),
        Robot.Candidat(recette, "Recette", Feu.VERT, false),
        Robot.Candidat("style_neuf_a", "Neuf A", null, false, "Styles"),
        Robot.Candidat("style_neuf_b", "Neuf B", null, false, "Styles"),
        Robot.Candidat("latence", "Latence", Feu.ROUGE, true, "Autres"),
        Robot.Candidat("images", "Images", Feu.GRIS, true, "Autres"),
        Robot.Candidat("vert_v37", "Vert", Feu.VERT, false, "Autres"),
        Robot.Candidat("orange_v37", "Orange", Feu.ORANGE, false, "Autres"),
    )
    private val ids = candidats.map { it.id }
    private val feux = candidats.associate { it.id to it.feu }

    @Before
    fun clean() {
        listOf("carnet.tsv", "passage.txt", "paquet.txt", "retest.txt", "derniere.tsv", Robot.VERTS_AVANT).forEach { File(Robot.dir(app), it).delete() }
    }

    /** Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. ») replaces « two big buttons with their count » (twoClearButtonsWithTheirCount): the home holds only the packs and the report. */
    @Test
    fun theTwoButtonsLeftTheHome() {
        compose.setContent { BenTestScreen(Robot.Etat(), emptyList(), BenTestActions()) }
        compose.seulementLesPaquets()
    }

    /** 2: « Jamais testés » holds only the steps never played on this phone: no control, no green, no red, no opening. */
    @Test
    fun neverTestedHoldsOnlyTheNeverPlayed() {
        assertEquals(setOf("style_neuf_a", "style_neuf_b"), Retest.jamaisTestes(ids, feux))
    }

    /** 3: « À recontrôler » holds the fix checks and recette controls not green, and the red or grey steps. */
    @Test
    fun toRecheckHoldsTheChecksAndTheRedOrGrey() {
        assertEquals(setOf(controle, "latence", "images"), Retest.aRecontroler(ids, feux))
        val rec = RecetteRobot.LISTE.first { it.id.startsWith(RecetteRobot.PREFIXE_ID) }.id
        assertEquals(setOf(rec), Retest.aRecontroler(listOf(rec), mapOf(rec to null)))
        assertEquals(emptySet<String>(), Retest.jamaisTestes(listOf(rec), mapOf(rec to null)))
    }

    /** 2: v37's new scenarios (Remix MP3, recette) are offered; a step green before this version is not. */
    @Test
    fun theNewScenariosAreOfferedAndTheGreenBeforeAreNot() {
        val remix = ScenariosRemixMp3.LISTE.first().id
        val vert = Retest.CONTROLES.last()
        Robot.dir(app).mkdirs()
        File(Robot.dir(app), Robot.VERTS_AVANT).writeText(vert)
        val c = Robot.candidats(app)
        val cIds = c.map { it.id }
        val cFeux = c.associate { it.id to it.feu }
        assertTrue("Remix MP3 offered", remix in Retest.jamaisTestes(cIds, cFeux))
        assertTrue("recette offered", Retest.aRecontroler(cIds, cFeux).any { it.startsWith(RecetteRobot.PREFIXE_ID) })
        assertFalse("green before not offered", vert in cIds)
    }

    /** 4: N is what the run plays: the chosen steps, the opening apart. */
    @Test
    fun theCountIsWhatIsPlayed() {
        val c = Robot.candidats(app)
        val cIds = c.map { it.id }
        val cFeux = c.associate { it.id to it.feu }
        for (choix in listOf(Retest.jamaisTestes(cIds, cFeux), Retest.aRecontroler(cIds, cFeux))) {
            assertTrue(choix.isNotEmpty())
            File(Robot.dir(app), "passage.txt").writeText(Robot.TOUT)
            Retest.ecrireChoix(File(Robot.dir(app), "retest.txt"), choix)
            val joues = Robot.etapes(app, Robot.TOUT).map { it.name }
            assertEquals(choix, joues.filter { it !in Retest.PREALABLES }.toSet())
            assertEquals(choix.size, Retest.choisies(Robot.etapes(app, Robot.TOUT)))
        }
    }
}
