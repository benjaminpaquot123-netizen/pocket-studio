package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot F60-B: texts read naturally in English, Hindi and Japanese; words that mean two things get a key each. */
class F60bTextsTest {
    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    private fun inLang(lang: Lang, fr: String): String {
        I18n.lang = lang
        return tr(fr)
    }

    /** CMA-20: the Remix's line on the pads reads as plain English. */
    @Test
    fun theRemixPadsLineReadsNaturallyInEnglish() {
        assertEquals(
            "The pads just play sounds; the grid squares are what keep the hits.",
            inLang(Lang.EN, "Les pads sonnent, les cases gardent les coups."),
        )
    }

    /** SONS-41: once the pattern is placed, the line says so and never ends on « : ». */
    @Test
    fun thePatternPlacedLineNeverEndsOnAColon() {
        for (lang in listOf(Lang.EN, Lang.HI, Lang.JA)) {
            // P-65, S-48-1 « Je copie une mesure au tuto ou au piano roll : le bouton porte le même nom. »: the line beside the
            // button no longer names it « Copier » (the button bears the whole name).
            val said = inLang(lang, "Motif posé !").trim()
            assertFalse("$lang: $said", said.endsWith(":") || said.endsWith("："))
        }
    }

    /** DIALOG-122: the snare step's title of the starter assistant has its own key, translated in every language. */
    @Test
    fun theSnareStepTitleHasItsOwnKeyInEveryLanguage() {
        val title = com.pocketstudio.model.StarterWizard.Role.Snare.title
        assertNotEquals("the pad's name « Caisse claire » is not the step's title", "Caisse claire", title)
        for (lang in Lang.entries.filter { it != Lang.FR }) {
            assertTrue("$lang has no « $title »", I18n.table(lang).containsKey(title))
        }
        val hindi = inLang(Lang.HI, title)
        // P-39 (N-restesa-1) replaces « no Latin letter » for the pad's name only:
        // « En hindi, les textes et le tuto écrivent « Snare » comme sur le pad (le mode Simple garde son mot). »
        assertTrue(hindi, hindi.replace("Snare", "").none { it in 'A'..'Z' || it in 'a'..'z' })
    }

    /** Japanese « Fréquence »: the export's and the Studio's sample rate each have their own key, well translated. */
    @Test
    fun theExportAndStudioRatesHaveTheirOwnJapaneseKeys() {
        val app = java.io.File("../app/src/main/java/com/pocketstudio/app")
        assertFalse(java.io.File(app, "export/ExportOptions.kt").readText().contains("tr(\"Fréquence\")"))
        // P-40, S-t17mots-5: the test sound's slider is a real frequency (周波数) and says so; the stream's rate is not.
        val page = java.io.File(app, "studio/StudioScreen.kt").readText()
        assertFalse(page.contains("StatRow(tr(\"Fréquence\")"))
        assertTrue(page.contains("StatRow(tr(\"Fréquence du flux\")"))
        val export = inLang(Lang.JA, "Fréquence du fichier")
        val studio = inLang(Lang.JA, "Fréquence du flux")
        for (said in listOf(export, studio)) {
            assertTrue(said, "サンプリングレート" in said)
        }
        assertNotEquals(export, studio)
    }
}
