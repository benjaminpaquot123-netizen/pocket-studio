package com.pocketstudio.model.i18n

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot RESTES-3, DIALOG-108: in Polish the sound and part names read the same everywhere. The screens say « Clap »
 * (the pad) and « Build-up » (the part, TEXTES-IT-PL-TR kept them so the tutorial quotes them right): a tutorial or
 * plural line naming the clap or the Montée uses those words, never « klaskanie » or « rozbieg » next to them.
 */
class Restes3PolishSoundNamesTest {
    private val files = listOf("tuto", "tuto_techno", "tuto_house", "tuto_bass", "tuto_hiphop", "tuto_autres", "tuto_moments", "plurals")
    private val clapFr = Regex("""\bclaps?\b""", RegexOption.IGNORE_CASE)
    private val stray = Regex("""rozbieg|klask""", RegexOption.IGNORE_CASE)

    private fun lines(): List<Pair<String, String>> = files.flatMap { f ->
        val text = javaClass.classLoader!!.getResource("i18n/pl/$f.json")!!.readText()
        Json.parseToJsonElement(text).let { it as JsonObject }.map { (k, v) -> k to ((v as? JsonPrimitive)?.content ?: v.toString()) }
    }

    @Test
    fun theClapAndTheBuildUpKeepTheirScreenNames() {
        val all = lines()
        assertTrue("the Polish tutorial files are read", all.size > 300)
        val bad = all.mapNotNull { (fr, pl) ->
            when {
                clapFr.containsMatchIn(fr) && !pl.contains("clap", ignoreCase = true) -> "clap: $fr => $pl"
                "Montée" in fr && !pl.contains("build-up", ignoreCase = true) -> "Montée: $fr => $pl"
                stray.containsMatchIn(pl) -> "other word: $fr => $pl"
                else -> null
            }
        }
        assertTrue("Polish names that drift from the screens:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
