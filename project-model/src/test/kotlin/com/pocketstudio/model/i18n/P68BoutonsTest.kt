package com.pocketstudio.model.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The catalogues as they are written, zone by zone (the app's table drops the file names). */
internal object P68Zones {
    fun of(lang: Lang): Map<String, Map<String, String>> =
        File("src/main/resources/i18n/${lang.code}").listFiles()!!.filter { it.extension == "json" }.sorted()
            .associate { it.nameWithoutExtension to I18n.area(lang, it.nameWithoutExtension) }

    /** « zone: text » for every text of [lang] that [bad] refuses, the [except] zones (another lot's) aside. */
    fun refused(lang: Lang, except: Set<String> = emptySet(), bad: (zone: String, fr: String, said: String) -> Boolean): List<String> =
        of(lang).filterKeys { it !in except }.flatMap { (zone, texts) ->
            texts.filter { (fr, said) -> bad(zone, fr, said) }.map { "${lang.code}/$zone: « ${it.key.take(70)} » → « ${it.value.take(150)} »" }
        }

    fun none(what: String, wrong: List<String>) = assertEquals(what, "", wrong.joinToString("\n"))
}

/** S-01-1: « une phrase qui cite un bouton emploie le mot écrit sur ce bouton. » */
class P68BoutonsTest {
    private fun check(button: String, sentence: String) {
        assertTrue("the French sentence itself names the button", "« $button »" in sentence)
        P68Zones.none("« $button »", Lang.entries.filter { it != Lang.FR }.mapNotNull { l ->
            val table = I18n.table(l)
            val shown = table[button] ?: return@mapNotNull null
            val said = table[sentence] ?: return@mapNotNull "${l.code}: the sentence has no translation"
            if (said.contains(shown, ignoreCase = true)) null else "${l.code}: the button says « $shown », the sentence « $said »"
        })
    }

    private fun sentence(start: String) = I18n.table(Lang.DE).keys.single { it.startsWith(start) }

    @Test
    fun theSentencesNameTheButtonTheyQuote() {
        check("Arrêt", sentence("Le son ralentit jusqu'à s'arrêter, comme une cassette"))
        check("coup", "Il faut des pads « coup » sur cette page : choisis un pack ou une autre page.")
        check("Écouter le bout", sentence("Glisse les barres Début et Fin, ou touche la courbe"))
        check("Effets", "Mettre la chaîne pro (réglages dans « Effets »)")
    }

    /** The Arabic tool « Force » reads « قوة الضربة »: « Velocity » only stays where the French itself says « vélocité » (the lexicon's title, the MIDI pair). */
    @Test
    fun theArabicForceIsNotCalledVelocity() {
        assertEquals("قوة الضربة", I18n.table(Lang.AR)["Force"])
        P68Zones.none("« Velocity » for « Force »", P68Zones.refused(Lang.AR) { _, fr, said ->
            "velocity" in said.lowercase() && fr !in setOf("Force (vélocité)", "Vélocité et modulation")
        })
        assertTrue(I18n.table(Lang.AR).getValue("Force (vélocité)").startsWith("قوة الضربة"))
    }
}
