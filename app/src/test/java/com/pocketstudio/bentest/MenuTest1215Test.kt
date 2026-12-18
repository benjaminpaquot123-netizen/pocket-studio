package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Lot MENU-TEST-1215 (v35): the test menu without a sub-menu (M1), the tests already green before v35 no longer offered
 * (M2), the old reports and results wiped once at v35's first start (M3), the title « BenStudio Test v37 » (M4).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class MenuTest1215Test {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val tmp = TemporaryFolder()

    /**
     * M1: every test has its own button on the first screen, nothing to unfold. Replaces the « folded by default » part of
     * MenusV19Test.theHomeSaysWhyWhatIsLeftAndHasOneMainButton and the « Autres tests » click of MenuUniqueTest.oneMenuAtTheEntry.
     */
    /**
     * Lot BOUTONS-V37 (Benjamin 2026-12-17) replaces « every test has its button on the first screen, « Autres tests »
     * folds nothing » (everyTestHasItsButtonOnTheFirstScreen): the two big buttons and Benjamin's own tools are on the
     * first screen; the tests that replay green steps come back with one touch on « Autres tests ».
     */
    @Test
    fun theTwoButtonsFirstTheOthersFolded() {
        compose.setContent { BenTestScreen(Robot.Etat(), emptyList(), BenTestActions()) }
        listOf("bentest_jamais", "bentest_controler", "bentest_oreille", "bentest_micro", "bentest_remix").forEach { compose.onNodeWithTag(it).assertExists() }
        val plies = listOf("bentest_tout", "bentest_scenarios", "bentest_guides", "bentest_moteur_seul", "bentest_moteur_seul_long", "bentest_lancer", "bentest_retest")
        plies.forEach { compose.onNodeWithTag(it).assertDoesNotExist() }
        val autres = compose.onNodeWithTag("bentest_autres").fetchSemanticsNode()
        assertTrue("« Autres tests » folds", autres.config.contains(SemanticsActions.OnClick))
        compose.onNodeWithTag("bentest_autres").performScrollTo().performClick()
        plies.forEach { compose.onNodeWithTag(it).assertExists() }
        compose.onNodeWithTag("bentest_titre").assertTextContains("BenStudio Test v37.6")
    }

    private fun etape(name: String) = Etape(name, name, 1_000) { "" }

    /** M2: a test green in v34 or before is not offered; a red one, a new one and the opening are. */
    @Test
    fun greenBeforeIsNotOfferedAgain() {
        val all = listOf("ouverture", "vert_v34", "rouge_v34", "neuf_v35").map(::etape)
        val verts = setOf("ouverture", "vert_v34")
        for (p in listOf(Robot.TOUT, Robot.ECLAIR, Robot.SCENARIOS)) {
            assertEquals(p, listOf("ouverture", "rouge_v34", "neuf_v35"), Robot.subset(all, p, null, verts).map { it.name })
        }
        // The opening stays first (Retest.choisir keeps its prerequisites); the green-before step is dropped.
        assertEquals(listOf("ouverture", "rouge_v34"), Robot.subset(all, Robot.TOUT, setOf("vert_v34", "rouge_v34"), verts).map { it.name })
    }

    private fun ligne(at: Long, kind: String, step: String, text: String = "") = listOf(at.toString(), kind, step, text).joinToString("\t") + "\n"

    /** M3 (and M2's list): the first v35 start keeps the old greens' ids, then wipes the old results and reports, once. */
    @Test
    fun theFirstV35StartWipesTheOldResultsOnce() {
        val dir = tmp.newFolder("bentest")
        val exports = tmp.newFolder("exports")
        File(dir, "carnet.tsv").writeText(
            ligne(1, Carnet.PASSAGE, "", "0.9.34") + ligne(2, Carnet.DEBUT, "a") + ligne(3, Carnet.REUSSI, "a") +
                ligne(4, Carnet.DEBUT, "b") + ligne(5, Carnet.ECHEC, "b", "raté"),
        )
        // An older run where « b » was green: the last result counts, « b » is red now.
        File(dir, Carnet.AVANT).writeText(ligne(0, Carnet.PASSAGE, "", "0.9.33") + ligne(0, Carnet.DEBUT, "b") + ligne(0, Carnet.REUSSI, "b") + ligne(0, Carnet.REUSSI, "c") +
            ligne(0, Carnet.REUSSI, "h"))
        // « h », green in the old versions' logbook, red in the last « Tout tester » (newer): red, offered again.
        File(dir, "derniere.tsv").writeText("d\t${Feu.VERT.mot}\ne\t${Feu.ROUGE.mot}\nh\t${Feu.ROUGE.mot}\n")
        File(dir, "captures").mkdirs(); File(dir, "captures/x.png").writeText("x")
        File(dir, "sons").mkdirs(); File(dir, "sons/y.wav").writeText("y")
        listOf("passage.txt", "menu.txt", "paquet.txt", "retest.txt", "recette.tsv", Carnet.VERSION).forEach { File(dir, it).writeText("old") }
        File(dir, "volume.txt").writeText("7")
        // The feedback bubble's setting to give back after an interrupted run, kept like the volume.
        File(dir, "bulle.txt").writeText("true")
        // « Moteur seul »'s old lines, outside the robot's folder: they would head the next report.
        val moteurSeul = File(tmp.newFolder("moteur-seul"), "rapport.tsv").apply { writeText("old") }
        val zip = File(exports, "rapport-benstudio-test-20261214-120000.zip")
        ZipOutputStream(zip.outputStream()).use { z ->
            z.putNextEntry(ZipEntry("carnet.tsv")); z.write((ligne(0, Carnet.DEBUT, "f") + ligne(0, Carnet.REUSSI, "f")).toByteArray()); z.closeEntry()
        }
        val autre = File(exports, "projet.zip").apply { writeText("keep") }

        assertTrue("the first v35 start cleans", Robot.nettoyerUneFois(dir, exports, 35, listOf(moteurSeul)))
        assertEquals(setOf("a", "c", "d", "f"), Robot.vertsAvant(dir))
        assertFalse("old report gone", zip.exists())
        assertTrue("another export kept", autre.exists())
        assertTrue("the music volume to give back kept", File(dir, "volume.txt").isFile)
        assertEquals("the bubble's setting to give back kept", "true", File(dir, "bulle.txt").readText())
        assertFalse("« Moteur seul »'s old report gone", moteurSeul.exists())
        val restes = dir.listFiles()!!.map { it.name }.toSet() - setOf("volume.txt", "bulle.txt", Robot.VERTS_AVANT, "nettoye-35.txt")
        assertEquals("old results gone", emptySet<String>(), restes)

        // A result of v35 itself, then a second start: nothing is wiped any more.
        File(dir, "carnet.tsv").writeText(ligne(9, Carnet.DEBUT, "g"))
        assertFalse("the second start does not clean", Robot.nettoyerUneFois(dir, exports, 35, listOf(moteurSeul)))
        assertTrue(File(dir, "carnet.tsv").isFile)
        assertEquals(setOf("a", "c", "d", "f"), Robot.vertsAvant(dir))
    }

    /** M4: the title says v35. Replaces VersionUniqueTest.titleAndReportReadTheBuildVersion's « TITRE == versionName ». */
    @Test
    fun titleIsV35() {
        assertEquals(37, BenTestVersion.NUMERO)
        assertEquals("BenStudio Test v37.6", BenTestVersion.TITRE)
    }
}
