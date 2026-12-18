package com.pocketstudio.model.tuto

import kotlinx.serialization.json.Json
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L30-TUTO-3, SONS-63 (tour 4 seat lotB/d, de): « En allemand, le tuto se lit naturellement ».
 * The chord track is an « Akkordspur », a close chord is « in enger Lage », a panel is never a « Blatt » nor a
 * « Tabelle », an excerpt is « aus » a track, and a quoted button always comes with its verb (« tippe auf … »).
 */
class L30Tuto3GermanWordsTest {
    private val files = listOf("tuto", "tuto_techno", "tuto_house", "tuto_bass", "tuto_hiphop", "tuto_autres", "tuto_moments")

    private fun values(): List<Pair<String, String>> = files.flatMap { f ->
        javaClass.classLoader!!.getResource("i18n/de/$f.json")!!.readText()
            .let { Json.decodeFromString<Map<String, String>>(it) }.values.map { f to it }
    }

    @Test
    fun germanTutoReadsNaturally() {
        val bad = ArrayList<String>()
        val vs = values()
        assertTrue("only ${vs.size} texts read", vs.size > 500)
        val button = Regex("„(Auf die nächsten Takte kopieren|Kopieren)“")
        for ((f, v) in vs) {
            val why = buildList {
                if ("Akkorde-Spur" in v) add("Akkorde-Spur")
                if (Regex("\\beng\\b").containsMatchIn(v)) add("eng")
                if (Regex("\\bBlatt\\b|-Blatt\\b|Tabelle").containsMatchIn(v)) add("Blatt/Tabelle")
                if (Regex("Ausschnitt (?!aus|eines|einer)").containsMatchIn(v)) add("Ausschnitt")
                for (m in button.findAll(v)) {
                    if (!v.substring(0, m.range.first).trimEnd().endsWith("auf", ignoreCase = true)) add("no verb before ${m.value}")
                }
            }
            if (why.isNotEmpty()) bad += "$f $why: ${v.take(90)}"
        }
        assertTrue("${bad.size} German tuto texts read oddly:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
