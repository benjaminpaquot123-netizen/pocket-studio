package com.pocketstudio.model.i18n

import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Lot F60 (DIALOG-122, DIALOG-130): when the assistant is in Hindi, its sentences say the trade's words in Hindi
 * letters (« किक », « शेकर »…), never « Kick », « groove », « Verses » or « Choruses »; the
 * snare, the bar and the groove are explained with everyday words. Only names stay as written: a style (« house »,
 * « UK garage »), a person (« MJ Cole »), a machine (« TB-303 »). The pads' own names (« Snare » in the Mode pro)
 * are not sentences and keep their convention (SimpleWordsNonLatinTest.theModeProKeepsTheTradesWords).
 * The snare is the exception since lot P-39 (N-restesa-1), whose sentence replaces « स्नेयर » asked for here before:
 * « En hindi, les textes et le tuto écrivent « Snare » comme sur le pad (le mode Simple garde son mot). »
 */
class F60HindiWizardWordsTest {
    @After
    fun back() {
        I18n.everyday = false
        I18n.lang = Lang.FR
    }

    private val sources = listOf("StarterWizard.kt", "StyleRecipes.kt").map { File("src/main/kotlin/com/pocketstudio/model/$it") }

    /** Names kept as written in a Hindi sentence (styles, people, machines). */
    private val names = listOf(
        // Styles.
        "UK garage", "garage", "deep house", "tech house", "house", "hard techno", "industrial techno", "techno", "Trap", "trap",
        "jungle", "dubstep", "Acid", "acid", "R&B", "drum & bass", "electro", "jazz", "Lofi Girl", "hip-hop", "Drift", "phonk",
        "grime", "disco", "soul", "funk", "neurofunk", "schranz", "hard trance", "trance", "hardcore", "gabber", "minimal",
        "Two-step", "two-step", "2-step", "liquid", "jump-up", "reggae", "dub", "riddim", "dembow", "pop", "reese", "Reese",
        // People, records, machines, brands.
        "MJ Cole", "MC", "TB-303", "Roland", "LinnDrum", "Frankie Knuckles", "Your Love", "Voodoo Ray", "Nile Rodgers", "Chic",
        "Bee Gees", "Mentasm", "Jeff Mills", "The Bells", "Derrick May", "Wiley", "Pendulum", "Skrillex", "Despacito",
        "Blinding Lights", "Stranger Things", "Amen", "TikTok",
        // Units, decades, chord names.
        "BPM", "70s", "80s", "90s", "Bm", "F#",
        // The pad's own name, as on the pad (P-39, N-restesa-1).
        "Snare",
    ).sortedByDescending { it.length }

    /** A chord or note name alone (« G », « D », « A »). */
    private val chord = Regex("^[A-G]$")

    /** The wizard's sentences: every French literal of its sources that ends like a sentence and has a Hindi text. */
    private fun sentences(): List<String> {
        val literal = Regex(""""([^"\\\n]*(?:\\.[^"\\\n]*)*)"""")
        return sources.flatMap { f ->
            val code = f.readText().replace(Regex("""/\*.*?\*/""", RegexOption.DOT_MATCHES_ALL), "").replace(Regex("//[^\n]*"), "")
            literal.findAll(code).map { it.groupValues[1] }.filter { it.endsWith(".") && it.split(' ').size >= 4 }.toList()
        }.distinct()
    }

    private fun latinLeft(text: String): List<String> =
        Regex("[A-Za-z][A-Za-z&\\-]*").findAll(names.fold(text) { acc, n -> acc.replace(n, " ") }).map { it.value }.filterNot { chord.matches(it) }.toList()

    @Test
    fun theWizardsHindiSentencesHaveNoEnglishTradeWords() {
        I18n.lang = Lang.HI
        val wrong = ArrayList<String>()
        var read = 0
        for (fr in sentences()) {
            val hi = tr(fr)
            if (hi == fr) continue
            read++
            latinLeft(hi).takeIf { it.isNotEmpty() }?.let { wrong += "$it in « $hi »" }
        }
        if (read < 50) wrong += "only $read sentences read"
        assertTrue("${wrong.size}:\n" + wrong.joinToString("\n"), wrong.isEmpty())
    }

    @Test
    fun theSnareTheBarAndTheGrooveAreExplainedWithEverydayWords() {
        I18n.lang = Lang.HI
        val wrong = ArrayList<String>()
        // The snare's step: its pad's name (P-39, N-restesa-1), what it sounds like, without the trade's « groove ».
        tr("Elle répond au kick, souvent sur les temps 2 et 4 : c'est elle qui donne l'élan.").let {
            if (!it.contains("Snare") || !it.contains("चटाक") || it.contains("ग्रूव")) wrong += "snare step: « $it »"
        }
        // « Par mesure »: the bar is said as a count of four.
        listOf(
            "Un seul clap par mesure, sur le 3 : c'est ce qui rend le groove lent et lourd.",
            "Un seul gros coup de caisse claire au milieu de la mesure, comme en dubstep : autour, la basse se tait.",
            "Une seule caisse claire au milieu de la mesure (le 3) : c'est ce qui donne l'impression de demi-vitesse.",
        ).forEach { fr -> tr(fr).let { if (!it.contains("1-2-3-4") || it.contains("ग्रूव")) wrong += "bar: « $it »" } }
        assertTrue("${wrong.size}:\n" + wrong.joinToString("\n"), wrong.isEmpty())
    }

    @Test
    fun noHindiTextSaysVersesOrChoruses() {
        val wrong = ArrayList<String>()
        File("src/main/resources/i18n/hi").listFiles()!!.filter { it.name.endsWith(".json") }.forEach { f ->
            Json.decodeFromString<Map<String, String>>(f.readText()).forEach { (k, v) ->
                if (Regex("""\b(Verses?|Choruses)\b""").containsMatchIn(v)) wrong += "${f.name}: « $k » → « $v »"
            }
        }
        assertTrue("${wrong.size}:\n" + wrong.joinToString("\n"), wrong.isEmpty())
    }
}
