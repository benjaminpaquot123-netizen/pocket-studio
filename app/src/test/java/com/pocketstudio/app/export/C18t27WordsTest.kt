package com.pocketstudio.app.export

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectCatalog
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot C18T-27: what the export's words say (V1-059, C18-langues-30, C18-fichiers-38, C18-parcours-09). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class C18t27WordsTest {
    @get:Rule
    val tmp = TemporaryFolder()

    @get:Rule
    val compose = createComposeRule()

    /** A phone whose shared music folder takes no file more. */
    class FullMedia : ContentProvider() {
        override fun onCreate() = true
        override fun query(u: Uri, p: Array<String>?, s: String?, a: Array<String>?, o: String?): Cursor = MatrixCursor(p ?: arrayOf())
        override fun getType(u: Uri): String? = null
        override fun insert(u: Uri, v: ContentValues?): Uri? = null
        override fun delete(u: Uri, s: String?, a: Array<String>?) = 0
        override fun update(u: Uri, v: ContentValues?, s: String?, a: Array<String>?) = 0
    }

    private val app get() = ApplicationProvider.getApplicationContext<android.app.Application>()

    @After
    fun back() { I18n.lang = Lang.FR }

    private fun summary(rate: Int, format: String = "WAV", bits: Int = 24) =
        ExportSummary(seconds = 60.0, lufs = -14.0, truePeakDb = -1.5, sampleRate = rate, bits = bits, format = format)

    // V1-059: « Je choisis 96 kHz et j'exporte : le bilan annonce 96 kHz, ou un avertissement dit pourquoi non. »
    @Test
    fun theReportSaysTheRateChosen() {
        for ((rate, said) in listOf(96_000 to "96 kHz", 88_200 to "88,2 kHz", 192_000 to "192 kHz", 48_000 to "48 kHz", 44_100 to "44,1 kHz")) {
            val line = summary(rate).formatLine()
            assertTrue("$rate Hz: $line", said in line)
        }
    }

    // C18-langues-30: « Le bilan écrit la fréquence avec le séparateur de ma langue. »
    @Test
    fun theRateIsWrittenAsTheLanguageDoes() {
        for (lang in listOf(Lang.EN, Lang.JA, Lang.KO, Lang.ZH_CN, Lang.HI)) for (format in listOf("WAV", "M4A")) {
            I18n.lang = lang
            val line = summary(44_100, format, 16).formatLine()
            assertFalse("$lang $format: $line", "44,1" in line)
        }
    }

    @Test
    fun controlTheCommaStaysWhereTheLanguageWritesIt() {
        for (lang in listOf(Lang.FR, Lang.DE, Lang.IT)) {
            I18n.lang = lang
            assertTrue(summary(44_100, bits = 16).formatLine(), "44,1" in summary(44_100, bits = 16).formatLine())
        }
    }

    // C18-fichiers-38: « si la copie a échoué, l'appli ne dit jamais « Mes fichiers » ; elle dit de garder le fichier par
    // le menu de partage, et ne propose pas « Voir mes fichiers ». »
    @Test
    fun aFileNotCopiedIsNeverSaidInMyFiles() {
        Robolectric.setupContentProvider(FullMedia::class.java, MediaStore.AUTHORITY)
        val file = WavExporter.newFile(app, "Ma chanson.wav").apply { writeBytes(ByteArray(4_096)) }
        val copied = WavExporter.copyToMusic(app, file)
        assertFalse("the phone is full", copied)
        val said = exportDoneText(listOf(file.name), copied)
        assertFalse(said, "Mes fichiers" in said)
        assertTrue(said, file.name in said && "partage" in said)
        val back = shareBack(listOf(shareReadyText(listOf(file), copied)), listOf(file.name), returned = true, picked = false, savedInMusic = copied)
        assertEquals(tr("Pas envoyé"), back.first)
        val lines = back.second.joinToString(" ")
        assertFalse(lines, "Mes fichiers" in lines)
        assertTrue(lines, file.name in lines && "partage" in lines)
    }

    // Review of C18-fichiers-38: « garder le fichier par le menu de partage » has its button in that same window.
    @Test
    fun theWindowOfAFileNotCopiedOpensTheShareMenuAgain() {
        var again = 0
        compose.setContent { PocketStudioTheme { ShareBilanDialog(listOf("a.wav"), dismiss = {}, shareAgain = { again++ }) } }
        compose.onNodeWithText(tr("Partager")).performClick()
        assertEquals(1, again)
        compose.onNodeWithText(tr("Voir mes fichiers")).assertDoesNotExist()
    }

    @Test
    fun controlAFileCopiedIsStillSaidInMyFiles() =
        assertTrue("Mes fichiers" in shareBack(emptyList(), listOf("a.wav"), returned = true, picked = false).second.single())

    // C18-parcours-09: « au partage, un nom donné par l'appli, numéroté ou non, me propose d'en choisir un vrai. »
    @Test
    fun theSecondSongOfAStyleIsAskedForARealName() {
        val catalog = ProjectCatalog(tmp.newFolder(), tmp.newFolder())
        for (style in StarterWizard.STYLES.map { it.name }) {
            assertTrue(style, ShareSong.isDefaultName(style))
            catalog.create(Project(name = catalog.freeName(style)))
            val second = catalog.freeName(style)
            assertTrue(second, second != style && ShareSong.isDefaultName(second))
            // Review: under the bare style name, two songs were two versions of one in « Mes fichiers ».
            assertEquals("its own name, not the first song's", second, ShareSong.suggestedName(second))
        }
    }

    @Test
    fun controlANameOfTheirOwnIsKept() {
        for (name in listOf("Mon tube 2", "House de Paul", "House 2 minuit", "Trap2")) {
            assertFalse(name, ShareSong.isDefaultName(name))
            assertEquals(name, ShareSong.suggestedName(name))
        }
    }

    // V1-123: « L'aide cite le bouton du .zip : le même nom, mot pour mot, est écrit sur le bouton. »
    @Test
    fun theHelpNamesTheZipButtonWordForWord() {
        for (lang in Lang.entries) {
            I18n.lang = lang
            val help = com.pocketstudio.app.settings.otherDeviceHelp()
            assertTrue("$lang: $help", tr("Partager le morceau (.zip)") in help)
        }
    }
}
