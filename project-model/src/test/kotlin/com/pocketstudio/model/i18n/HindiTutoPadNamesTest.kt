package com.pocketstudio.model.i18n

import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot ECRANS-RESTES, E4 (tour 10, mo9): in Hindi the tutorials' « sur le pad « Caisse » » names the pad as the grid
 * shows it, and in the Mode simple no pad is left in English (« Rim », « Cowbell »…) or half-said.
 */
class HindiTutoPadNamesTest {
    @After
    fun back() {
        I18n.everyday = false
        I18n.lang = Lang.FR
    }

    private val files = listOf("tuto_techno", "tuto_house", "tuto_bass", "tuto_hiphop", "tuto_autres", "tuto_moments")
    private val padFr = Regex("""pads? « ([^»]+?) »""")
    private val padHi = Regex("""“([^”]+)” पैड""")

    private fun keys(): List<String> = files.flatMap { f ->
        val text = javaClass.classLoader!!.getResource("i18n/hi/$f.json")!!.readText()
        Json.decodeFromString<Map<String, String>>(text).keys
    }

    private fun problems(everyday: Boolean): List<String> {
        I18n.lang = Lang.HI
        I18n.everyday = everyday
        val out = ArrayList<String>()
        var seen = 0
        for (k in keys()) {
            val fr = padFr.findAll(k).map { it.groupValues[1].trim() }.filter { !it.contains("%") }.toList()
            if (fr.isEmpty()) continue
            val shown = fr.map { tr(it) }
            val quoted = padHi.findAll(tr(k)).map { it.groupValues[1] }.toList()
            seen += quoted.size
            for (q in quoted) {
                if (shown.none { it == q }) out += "« $q » is not a pad name of $shown: $k"
                if (everyday && q.any { it in 'A'..'Z' || it in 'a'..'z' }) out += "« $q » left in English: $k"
            }
            for (s in shown) if (everyday && s.any { it in 'A'..'Z' || it in 'a'..'z' }) out += "pad « $s » left in English"
        }
        if (seen < 100) out += "only $seen quoted pads read"
        return out.distinct()
    }

    @Test
    fun theSimpleModeSaysEveryPadInHindi() {
        val p = problems(everyday = true)
        assertTrue("${p.size}:\n" + p.take(30).joinToString("\n"), p.isEmpty())
    }

    @Test
    fun theModeProQuotesThePadAsTheGridShowsIt() {
        val p = problems(everyday = false)
        assertTrue("${p.size}:\n" + p.take(30).joinToString("\n"), p.isEmpty())
    }
}
