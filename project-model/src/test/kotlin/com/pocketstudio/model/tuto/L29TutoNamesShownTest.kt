package com.pocketstudio.model.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L29-TUTO-3, TUTOB-26 (tour 9/10 seats: « je ne sais plus sur quel pad poser les notes », the step's name not the one on
 * the screen): « Quand la consigne nomme un pad ou une piste, je vois ce même nom à l'écran ». In every language, a name
 * the course quotes (« Caisse », « Chorus », « Fin »…) that the app shows as a pad, a sound, an effect or a part is
 * quoted as the app shows it (zh « Chorus » said “Chorus” over an effect shown 合唱效果, tr « Volume » said “Ses” over a meter
 * shown “Seviye”).
 */
class L29TutoNamesShownTest {
    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    private val files = listOf("tuto", "tuto_techno", "tuto_house", "tuto_bass", "tuto_hiphop", "tuto_autres", "tuto_moments")

    /** Words quoted for another reason than naming what the screen shows (« Annuler » is the system's own button). */
    private val notNames = setOf("Annuler", "tout")

    private val quoted = Regex("« ([^»]{1,30}) »")

    private fun map(lang: String, file: String): Map<String, String> =
        javaClass.classLoader!!.getResource("i18n/$lang/$file.json")?.readText()?.let { Json.decodeFromString<Map<String, String>>(it) }.orEmpty()

    @Test
    fun aNameTheCourseQuotesIsTheNameShown() {
        val shownNames = listOf("model", "rhythm", "instruments").flatMap { map("en", it).keys }.toSet()
        val bad = ArrayList<String>()
        var seen = 0
        for (lang in Lang.entries - Lang.FR) {
            I18n.lang = lang
            for (f in files) for (k in map(lang.code, f).keys) {
                for (name in quoted.findAll(k).map { it.groupValues[1] }.filter { it in shownNames && it !in notNames }) {
                    seen++
                    val shown = tr(name)
                    // A part is shown by its part label (ja « Fin » is エンディング on the part, 終了 is a sound's end).
                    // The share sheet shows its own « Volume : — » line (tr « Ses: — » over a mixer « Seviye »).
                    val sheet = tr("$name : —").split(':', '：').first().trim()
                    if (!tr(k).contains(shown) && !tr(k).contains(com.pocketstudio.model.Scene.shownLabel(name)) && !tr(k).contains(sheet)) bad += "${lang.code} « $name » shown « $shown »: ${tr(k).take(90)}"
                }
            }
        }
        assertTrue("only $seen names read", seen > 1000)
        assertTrue("${bad.size} names not as shown:\n" + bad.take(40).joinToString("\n"), bad.isEmpty())
    }
}
