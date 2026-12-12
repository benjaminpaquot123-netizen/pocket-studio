package com.pocketstudio.bentest

import androidx.compose.ui.geometry.Rect
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * BenStudio Test v33 (lot BENTEST-V33): what Benjamin's 0.22.32 report saw pass (green or orange) is not played
 * again; only the kept steps remain, « Ouverture » first because every other step needs the studio open.
 */
class V33BenTestTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private object Waits : JourneyDriver {
        override fun count(tag: String, merged: Boolean) = 0
        override fun bounds(tag: String) = Rect.Zero
        override fun scrollTo(tag: String) = Unit
        override fun click(tag: String) = Unit
        override fun idle(ms: Long) = Unit
        override fun tags(pattern: Regex) = emptyList<String>()
    }

    private object Still : Sonde {
        override fun lire() = Sonde.Lecture(0, 0f, 0f, false, true)
    }

    private object NoAppli : Appli {
        override fun ouvrirStudio() = Unit
        override fun export() = Appli.ExportVu(false, emptyList(), null)
        override fun capture(file: File) = false
        override fun demander(question: String, maxMs: Long): Boolean? = null
    }

    /** « Tout tester » as the phone builds it (Robot.run): robot steps, v19 checks first, then the recette's recipes. */
    private fun joue(): List<String> {
        val c = Carnet(File(tmp.root, "c.tsv"))
        val j = Journey(Waits)
        val tout = ToutTester(j, Still, NoAppli, c, tmp.root).etapes()
        val scen = Scenarios(j, Still, NoAppli, c, tmp.root, paquet = Scenarios.TOUS).etapes()
        val all = RecetteRobot.avecRecettes(Retest.v19EnTete(tout, scen), scen)
        return Robot.subset(all, Robot.TOUT, null).map { it.name }
    }

    /** The 23 controls the 0.22.32 report saw ✅. */
    private val okV32 = listOf(
        "SEA-72", "TUTOB-57", "DIALOG-47", "SEA-28", "LP-61", "SEA-65", "DIALOG-34", "DIALOG-71", "SEA-05", "LP-03", "LP-35", "LP-36",
        "LP-46", "LP-62", "SONS-33", "DIALOG-53", "DIALOG-93", "SEA-14", "SEA-64", "SEA-66", "DIALOG-57", "DIALOG-94", "DIALOG-80",
    )

    @Test
    fun v33PlaysOnlyTheKeptRobotSteps() {
        val robot = joue().filter { RecetteRobot.controle(it) == null }
        assertEquals(
            listOf(
                "ouverture", "v19_fix_l22", "v19_fix_t14_n30", "style_dnb_froid", "endurance", "video_son", "images_temoin",
                "style_jump_up_chaud", "export_video", "latence", "images", "ecran_eteint",
            ),
            robot,
        )
    }

    @Test
    fun v33PlaysTheRecipesOfTheControlsLeftAndNoneOfTheV32Passes() {
        val recettes = joue().filter { RecetteRobot.controle(it) != null }
        assertEquals(RecetteRobot.LISTE.map { it.id }, recettes)
        val passes = okV32.map { RecetteRobot.scenarioId(it) }
        assertTrue(recettes.toString(), recettes.none { it in passes })
    }

    @Test
    fun theRecetteHasNoneOfTheV32Passes() {
        val ids = RecetteReprise.CONTROLES.map { it.id }
        assertEquals(okV32.size, okV32.toSet().size)
        assertEquals(emptyList<String>(), ids.filter { it in okV32 })
        assertEquals(122 - 23, ids.size)
        assertTrue(RecetteReprise.EN_ATTENTE.all { it in ids })
    }

    @Test
    fun moteurSeulPlaysTechnoAndPopOnly() {
        assertEquals(listOf("techno", "pop"), MoteurSeul.JOUES)
        assertEquals(MoteurSeul.JOUES.toSet(), MoteurSeul.NOMS_LONG.toSet())
        assertTrue(MoteurSeul.NOMS_LONG.size * MoteurSeul.SECONDES in 23 * 60..25 * 60)
    }

    @Test
    fun theBenTestBuildIsVersion33() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle, gradle.contains("versionCode = 33") && gradle.contains("\"0.\$phase.33\""))
    }
}
