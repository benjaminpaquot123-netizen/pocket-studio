package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** F62: Polish sound names said one way everywhere, and the Live / pad sentences read in correct, whole Polish. */
class F62PolishWordsTest {
    @After
    fun french() { I18n.lang = Lang.FR }

    private val pl get() = I18n.table(Lang.PL)

    /** DIALOG-108: no English « Clap », « Build-up » or « Impact » left in a Polish text. */
    @Test
    fun soundNamesAreTranslatedEverywhere() {
        val english = Regex("""(?i)(?<![\p{L}-])(clap\p{L}*|build-?up\p{L}*|impact)(?!\p{L})""")
        // The tutorial and plural files belong to other lanes (FILE-COULOIRS.md rule 4): checked there.
        val areas = I18n.AREAS.filterNot { it.startsWith("tuto") || it.startsWith("padlive") || it == "plurals" }
        val faults = areas.flatMap { area ->
            I18n.area(Lang.PL, area).mapNotNull { (k, v) ->
                english.find(v)?.let { "« ${it.value} » in « $v » ($area, key « $k »)" }
            }
        }
        assertTrue(faults.size.toString() + " left:\n" + faults.take(40).joinToString("\n"), faults.isEmpty())
        assertEquals("Klask", pl["Clap"])
        assertEquals("Rozbieg", pl["Montée"])
    }

    /** CMA-95: the « Lancer à » help reads in correct Polish and says the button's own words. */
    @Test
    fun liveLaunchHelpUsesTheButtonWords() {
        val button = pl.getValue("Lancer à").trimEnd(':', ' ')
        val title = pl.getValue("Lancer à et Cases")
        assertTrue("title « $title » names the button « $button »", title.contains(button))
        val body = pl.getValue(
            "Ce que tu lances part au prochain départ choisi (la mesure, 2 ou 4 mesures, un temps, une demi-mesure) : " +
                "tout reste en rythme. « Cases − + » montre plus ou moins de briques dans la grille.",
        )
        val beat = pl.getValue("1 temps").removePrefix("1 ")
        assertTrue("help « $body » says the button's « $beat »", body.contains(beat.dropLast(1)))
        assertFalse("help « $body » says « uderzenie »", body.contains("uderzenie"))
        assertFalse("help « $body » says « odpal »", body.lowercase().contains("odpal"))
        assertTrue("help « $body » names « ${pl["Cases"]} »", body.contains("„${pl["Cases"]} − +”"))
    }

    /** LP-19: the Live recording hint in whole words, no lone « M ». */
    @Test
    fun recordingHintHasNoAbbreviation() {
        val v = pl.getValue("Pads enregistrés, pas M : pour un break, utilise ■.")
        assertFalse("« $v » keeps a lone M", Regex("""(?<!\p{L})M(?!\p{L})""").containsMatchIn(v))
        assertTrue("« $v » says what is not recorded", v.contains("wycisz"))
    }

    /** SONS-25: « Dla pada 1 (…) », and the pad loop said in one sentence whatever the count. */
    @Test
    fun padSentencesReadRight() {
        I18n.lang = Lang.PL
        assertEquals("Dla pada 1 (Stopa)", tr("Pour %s", tr("le pad %1\$d (%2\$s)", 1, "Stopa")))
        assertEquals("Dla pada live 3", tr("Pour %s", tr("le pad live %d", 3)))
        assertEquals("Dla pada B1", tr("Pour %s", tr("le pad %s", "B1")))
        assertEquals("Dla klocka A", tr("Pour %s", tr("la brique %s", "A")))
        assertEquals("Dla ścieżki „Bas”", tr("Pour %s", tr("la piste « %s »", "Bas")))
        val put = tr("Touche un son pour l'écouter, « Poser » pour le mettre sur %s.", tr("le pad %1\$d (%2\$s)", 1, "Stopa"))
        assertTrue("« $put »", put.endsWith("dźwiękiem pada 1 (Stopa)."))
        val loop = { n: Int -> tr("Ce pad boucle sur") + " " + trCount(n, "1 pas", "%d pas") }
        // The label-then-count form Round3LanguagesTest.aCountSaysOneInEveryLanguage pins: one sentence, any count.
        assertEquals("Długość pętli tego pada: 16 kroków", loop(16))
        assertEquals("Długość pętli tego pada: 3 kroki", loop(3))
        assertEquals("Długość pętli tego pada: 1 krok", loop(1))
    }
}
