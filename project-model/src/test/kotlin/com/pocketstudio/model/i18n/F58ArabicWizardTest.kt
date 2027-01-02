package com.pocketstudio.model.i18n

import com.pocketstudio.model.StarterWizard
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot F58, LP-07: « Quand j'utilise l'assistant en arabe, tout est en arabe et un même son porte un seul nom. »
 * Every text the starter wizard shows (families, styles' descriptions and tips, lines, parts, moods, the sounds it
 * offers, the song's sections), in Arabic, in the Mode simple and the Mode pro: no word left in Latin letters but the
 * app's own names (« Pad Live », « Acid 303 »), a style's name, proper names (artists, tracks, genres) and short capitals
 * (BPM, FM, DJ). And one sound keeps
 * one Arabic name: two catalog files never give the same French name two different words.
 */
class F58ArabicWizardTest {
    @After
    fun back() {
        I18n.everyday = false
        I18n.lang = Lang.FR
    }

    /** Proper names a translation keeps as written: artists, tracks, videos, genres, a synth module, chord names. */
    private val properNames = listOf(
        "Frankie Knuckles", "Your Love", "Voodoo Ray", "Stranger Things", "Blinding Lights", "Lofi Girl", "Nile Rodgers",
        "Bee Gees", "Jeff Mills", "The Bells", "MJ Cole", "Skrillex", "Pendulum", "Mentasm", "Despacito", "TikTok",
        "Roland", "Chic", "Plaits", "Hard trance", "Hip-hop", "Jump-up", "2-step", "Hardcore", "hardcore", "Garage",
        "garage", "Neurofunk", "Liquid", "Dembow", "Drift", "Funk", "Soul", "Rave", "Dub", "DnB",
    )
    private val kept = Regex(
        (properNames.map { Regex.escape(it) } + listOf("Pad Live", "Acid 303", "Pocket Studio", "\\b[A-Z0-9]{1,4}\\b",
            "\\b[A-G][#b]?m?\\b", "%[0-9$.]*[sdf]")).joinToString("|"),
    )

    private fun wizardTexts(): Set<String> {
        val texts = LinkedHashSet<String>()
        texts += StarterWizard.FAMILIES
        texts += StarterWizard.ScenePlan.ACID_TITLE
        StarterWizard.Role.entries.forEach { texts += it.title; texts += it.explanation }
        StarterWizard.Part.entries.forEach { texts += it.title; texts += it.explanation }
        StarterWizard.Mood.entries.forEach { texts += it.label; texts += it.description }
        for (style in StarterWizard.STYLES) {
            texts += style.description
            texts += style.melody.tips.values.filter { it.isNotBlank() }
            for (part in StarterWizard.Part.entries) {
                StarterWizard.soundsFor(part, style).forEach { texts += it.name; texts += it.name.substringBefore(" · ") }
            }
        }
        return texts
    }

    private fun styleNames(): List<String> = StarterWizard.STYLES.map { it.name }.sortedByDescending { it.length }

    @Test
    fun theWizardInArabicSpeaksArabicOnly() {
        val left = ArrayList<String>()
        val names = styleNames()
        for (everyday in listOf(true, false)) {
            I18n.everyday = everyday
            I18n.lang = Lang.AR
            for (fr in wizardTexts()) {
                var shown = I18n.t(fr)
                names.forEach { shown = shown.replace(it, "") }
                shown = kept.replace(shown, "")
                Regex("[A-Za-z][A-Za-z'-]+").findAll(shown).forEach { left += "${if (everyday) "simple" else "pro"}: « ${it.value} » in « ${fr.take(40)} » → « ${I18n.t(fr).take(60)} »" }
            }
        }
        assertTrue("${left.size} texts:\n" + left.distinct().take(400).joinToString("\n"), left.isEmpty())
    }

    @Test
    fun aSoundHasOneArabicName() {
        val seen = HashMap<String, Pair<String, String>>()
        val clash = ArrayList<String>()
        val wizard = wizardTexts()
        for (area in I18n.AREAS) {
            for ((fr, ar) in I18n.area(Lang.AR, area)) {
                if (fr !in wizard || ar.isEmpty()) continue
                val before = seen[fr]
                if (before != null && before.second != ar) clash += "« $fr »: ${before.first} « ${before.second} » / $area « $ar »"
                else seen[fr] = area to ar
            }
        }
        assertTrue("${clash.size} names:\n" + clash.joinToString("\n"), clash.isEmpty())
    }
}
