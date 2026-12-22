package com.pocketstudio.app

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * REP-BARRES, L-M10: « L'appli dit « morceau » partout où elle parle de mon morceau. »
 * The French words already said so on the screen; the fourteen other languages still said « project ». The screen keeps
 * its name, « Mes projets ».
 */
class RepBarresWordsTest {
    @After fun back() { I18n.lang = Lang.FR }

    private val files = listOf(
        "ui/TopBar.kt", "projects/ProjectsScreen.kt", "projects/ProjectsViewModel.kt", "export/ExportOptions.kt", "rhythm/ProjectOpening.kt",
        "report/BugReportSheet.kt", "settings/GuideDialog.kt", "settings/SettingsScreen.kt", "library/WizardScreen.kt",
    )
    private val text = Regex("""(?<![A-Za-z_])tr\(\s*"((?:[^"\\]|\\.)*)"""")
    private val project = mapOf(
        Lang.FR to "projet", Lang.AR to "مشروع", Lang.DE to "projekt", Lang.EN to "project", Lang.ES to "proyecto", Lang.HI to "प्रोजेक्ट", Lang.ID to "proyek",
        Lang.IT to "progett", Lang.JA to "プロジェクト", Lang.KO to "프로젝트", Lang.NL to "project", Lang.PL to "projekt", Lang.PT_BR to "projeto", Lang.TR to "proje",
        Lang.ZH_CN to "项目",
    )

    @Test
    fun mySongIsNeverCalledAProject() {
        val keys = files.flatMap { f ->
            text.findAll(File("src/main/java/com/pocketstudio/app/$f").readText()).map { f to it.groupValues[1].replace("\\\"", "\"") }.toList()
        }.distinct()
        assertTrue("the texts were read: ${keys.size}", keys.size > 100)
        // The sentences that name the screen « Mes projets » keep its name.
        val mine = keys.filter { (_, k) -> "mes projets" !in k.lowercase() && "projet" in k.lowercase() }
        val wrong = mine.flatMap { (f, k) ->
            Lang.entries.mapNotNull { lang ->
                I18n.lang = lang
                val said = tr(k)
                if (project.getValue(lang) in said.lowercase()) "$f, ${lang.code}: « $said »" else null
            }
        }
        assertTrue("a song called a project (${wrong.size}):\n" + wrong.take(30).joinToString("\n"), wrong.isEmpty())
    }

    /** The sentences that name the screen say « project » for it alone, not for the song too. */
    @Test
    fun theSentencesNamingTheScreenSayItOnce() {
        val keys = files.flatMap { f -> text.findAll(File("src/main/java/com/pocketstudio/app/$f").readText()).map { f to it.groupValues[1] }.toList() }
        val wrong = keys.filter { (_, k) -> "mes projets" in k.lowercase() && "projet" in k.lowercase().replace("mes projets", "") }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }
}
