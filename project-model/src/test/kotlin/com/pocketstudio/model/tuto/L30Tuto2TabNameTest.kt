package com.pocketstudio.model.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L30-TUTO-2, TUTOB-62 (tour 9 seat t9-03/a#56, ja: the tuto said 「アシッド」タブ over a tab shown « Acid 303 ベースライン »):
 * « Quand le tuto nomme un bouton, je vois un bouton de ce nom ». In every language, a course text that sends to the
 * « Acid 303 » tab quotes the tab's own label, never a shorter or older word for it.
 */
class L30Tuto2TabNameTest {
    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    private fun map(lang: String, file: String): Map<String, String> =
        javaClass.classLoader!!.getResource("i18n/$lang/$file.json")?.readText()?.let { Json.decodeFromString<Map<String, String>>(it) }.orEmpty()

    @Test
    fun theAcidTabIsQuotedAsShown() {
        val bad = ArrayList<String>()
        var seen = 0
        for (lang in Lang.entries - Lang.FR) {
            I18n.lang = lang
            val label = tr("Acid 303")
            for (f in listOf("tuto", "tuto_techno", "tuto_house", "tuto_bass", "tuto_hiphop", "tuto_autres", "tuto_moments")) {
                for (k in map(lang.code, f).keys.filter { it.contains("l'onglet « Acid 303 »") }) {
                    seen++
                    if (!tr(k).contains(label)) bad += "${lang.code} $f: ${tr(k).take(80)}"
                }
            }
        }
        assertTrue("only $seen texts read", seen >= 13)
        assertTrue("${bad.size} texts name the tab otherwise:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
