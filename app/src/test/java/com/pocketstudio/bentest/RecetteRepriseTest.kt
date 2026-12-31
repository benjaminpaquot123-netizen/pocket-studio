package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Lot C « BenStudio Test final » (promise 2026-12-08, docs/PROMESSES.md): one menu at the entry, the reprise totale's
 * checklist by parts of 50 kept across stops, one « Générer le rapport » at the bottom, v23 and its changelog.
 */
@com.pocketstudio.app.GardeTransverse
class RecetteRepriseTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val app = File(".").canonicalFile.let { if (File(it, "src/benTest").isDirectory) it else File(it, "app") }
    private val root = app.parentFile

    private val attente = listOf("CMA-85", "CMA-92", "CMA-89", "SONS-77", "CMA-10", "SONS-29", "DIALOG-94", "DIALOG-80", "LP-60", "CMA-39", "SONS-21")

    /** D2: one control per correction entered, each with a gesture and what should happen; the 11 waiting gênes marked (SONS-84 passed in v25). */
    @Test
    fun oneControlPerEnteredCorrectionAndTheTwelveWaiting() {
        val all = RecetteReprise.CONTROLES
        assertEquals("one control per id", all.size, all.map { it.id }.toSet().size)
        val entres = all.filter { !it.enAttente }
        assertTrue("the corrections entered since 2026-12-01 (111 found after the 11 outdated recipes, the 4 passed in v25 and the 7 broken v26 scenarios were dropped on 2026-12-09), got ${entres.size}", entres.size >= 111)
        all.forEach {
            assertTrue("${it.id}: a gesture", it.geste.isNotBlank())
            assertTrue("${it.id}: what should happen", it.attendu.isNotBlank())
            assertFalse("${it.id}: no note left in the sentence", it.attendu.contains("_("))
        }
        assertEquals(attente.toSet(), all.filter { it.enAttente }.map { it.id }.toSet())
        assertEquals(attente, RecetteReprise.EN_ATTENTE)
        // Each id is a real one from the reprise's list (never invented).
        val couloirs = File(root, "docs/audits/ultra/FILE-COULOIRS.md").readText()
        val lots = File(root, "docs/lots").listFiles()!!.filter { it.isFile }.joinToString("\n") { it.readText() }
        all.forEach { assertTrue("${it.id} named in the reprise's files", couloirs.contains(it.id) || lots.contains(it.id)) }
    }

    /** D3: parts of 50 at most; an answer survives a restart (a new reader of the same file); the next part goes on where it was. */
    @Test
    fun partsOfFiftyAndTheProgressIsKept() {
        val parties = Recette.parties()
        assertTrue(parties.size >= 3)
        parties.forEach { assertTrue(it.size <= Recette.PARTIE) }
        assertEquals(50, Recette.PARTIE)
        assertEquals(RecetteReprise.CONTROLES, parties.flatten())
        val file = File(tmp.root, "bentest/recette.tsv")
        val p1 = parties[0]
        Recette.Carnet(file).apply {
            noter(p1[0].id, Recette.Reponse.OUI)
            noter(p1[1].id, Recette.Reponse.NON, "le bouton\tbouge")
            noter(p1[2].id, Recette.Reponse.PASSE)
        }
        // The app stopped: read again from the disk.
        val notes = Recette.Carnet(file).lire()
        assertEquals(3, Recette.faits(p1, notes))
        assertEquals(p1[3], Recette.prochain(p1, notes))
        assertEquals("Partie 1 sur ${parties.size} : 3 sur 50 faits", Recette.ligne(0, parties, notes))
        assertEquals(Recette.Reponse.NON, notes[p1[1].id]!!.reponse)
        // Changing an answer: the last one wins.
        Recette.Carnet(file).noter(p1[1].id, Recette.Reponse.OUI)
        assertEquals(Recette.Reponse.OUI, Recette.Carnet(file).lire()[p1[1].id]!!.reponse)
    }

    /** D4: the report holds every part begun, even unfinished; nothing answered, no recette part. */
    @Test
    fun theReportGathersEveryPartBegun() {
        val parties = Recette.parties()
        assertNull(Recette.rapport(emptyMap()))
        val notes = mapOf(
            parties[0][0].id to Recette.Note(Recette.Reponse.OUI),
            parties[1][4].id to Recette.Note(Recette.Reponse.NON, "rien ne se passe"),
        )
        val r = Recette.rapport(notes)!!
        assertTrue(r.contains("Partie 1 sur ${parties.size} : 1 sur 50 faits"))
        assertTrue(r.contains("Partie 2 sur ${parties.size} : 1 sur 50 faits"))
        assertTrue(r.contains(parties[1][4].id) && r.contains("rien ne se passe"))
        assertTrue(r.contains("Parties pas commencées : 3"))
        assertTrue(r.contains("1 ✅, 1 ❌"))
        // Lot BENTEST-NEUF (Benjamin, 2026-12-29: « quand on clique en bas sur générer rapport il prend uniquement les vert »)
        // replaces « the robot's report carries recette.md »: a part begun never leaves by itself any more.
        val robot = File(app, "src/benTest/java/com/pocketstudio/bentest/Robot.kt").readText()
        assertTrue(robot.contains("Paquets.rapport(verts") && !robot.contains("recette.md"))
    }

    /**
     * D5 (v26 since 2026-12-09): v26 installs over v25; the changelog is five lines at most, French, with a real Kaamelott line not used before.
     * Replaces V19BenTestTest.versionAndChangelog (« BenStudio Test v22 »); the title is v35 since lot MENU-TEST-1215.
     */
    @Test
    fun versionAndChangelog() {
        // Lot MENU-TEST-1215 (M4) replaces « the title reads the build's versionName » (VersionUniqueTest): v35.
        assertEquals("BenStudio Test v37.7", BenTestVersion.TITRE)
        val gradle = File(app, "build.gradle.kts").readText()
        val code = Regex("if \\(benTest && envVersionCode == null\\) versionCode = (\\d+)").find(gradle)!!.groupValues[1].toInt()
        assertTrue("the benTest version code goes up from v22", code >= 22)
        val log = File(app, "src/main/assets/changelog.txt").readText()
        val lines = log.lines().filter { it.isNotBlank() }
        assertTrue(lines.size <= 5)
        assertTrue(lines.first().startsWith("BenStudio Test"))
        val used = listOf("Je suis le Roi Arthur", "Fort heureusement", "C'est pas faux", "La patience est un plat", "Salut, Sire", "J'arrive quand j'arrive", "ils reviendraient crevés", "Du passé faisons table en marbre", "trop jouasse", "Bonne proposition fait force de respect")
        assertTrue(used.none { log.contains(it) })
        val quote = Regex("«([^»]+)»").find(lines.first())!!.groupValues[1].trim()
        assertTrue("the line is a real one from docs/KAAMELOTT.md", File(root, "docs/KAAMELOTT.md").readText().contains(quote))
    }
}

