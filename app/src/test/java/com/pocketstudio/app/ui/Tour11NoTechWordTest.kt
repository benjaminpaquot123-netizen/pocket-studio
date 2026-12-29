package com.pocketstudio.app.ui

import com.pocketstudio.model.guide.GuideStages
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Tour 11, mo4-reste: « Je ne lis jamais "projet" pour mon morceau (sauf "Mes projets"). » and, with mo5, « Partager »
 * everywhere, never « export ». The texts these screens show (each tr("…") of their files) and the guide's short
 * stage names say neither.
 */
@com.pocketstudio.app.GardeTransverse
class Tour11NoTechWordTest {
    private val app = "src/main/java/com/pocketstudio/app/"
    private val files = listOf(
        "ui/ModeChoice.kt", "ui/RenameProjectBar.kt", "projects/NewProjectPage.kt", "export/ShareSheet.kt",
        "onboarding/LaunchChoice.kt", "onboarding/Welcome.kt", "remix/RemixFromHome.kt", "padlive/PlayedTakeSheet.kt",
        "rhythm/RhythmViewModel.kt", "library/WizardScreen.kt",
    ) + viewModelParts()

    /** RhythmViewModel's functions live by zone in rhythm/Rvm*.kt (C18T-RVM): read as the class itself is. */
    private fun viewModelParts(): List<String> =
        File(app + "rhythm").listFiles().orEmpty().map { it.name }.filter { it.startsWith("Rvm") && it.endsWith(".kt") }.sorted().map { "rhythm/$it" }
            .also { check(it.size > 100) { "RhythmViewModel's parts not found: $it" } }

    private val call = Regex("""(?<![A-Za-z0-9_])tr\(\s*"((?:[^"\\]|\\.)*)"""")
    private val bad = Regex("""(?i)projet|export|renvoy""")

    @Test
    fun theseScreensSayMorceauAndPartager() {
        val found = files.flatMap { f ->
            File(app + f).readLines().withIndex().flatMap { (i, line) ->
                call.findAll(line).map { it.groupValues[1] }.filter { bad.containsMatchIn(it.replace("Mes projets", "")) }
                    .map { "$f:${i + 1}: $it" }.toList()
            }
        }
        assertTrue("technical words shown:\n" + found.joinToString("\n"), found.isEmpty())
    }

    @Test
    fun theGuideNamesItsLastStageLePartage() {
        assertTrue(GuideStages.SHORT.toString(), GuideStages.SHORT.none { bad.containsMatchIn(it) })
    }
}
