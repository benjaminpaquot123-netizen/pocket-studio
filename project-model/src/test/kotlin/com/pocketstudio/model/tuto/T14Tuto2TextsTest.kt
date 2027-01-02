package com.pocketstudio.model.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tour 14, lot T14-TUTO-2: what the cards say matches what the screen shows, in every language. */
class T14Tuto2TextsTest {
    private val areas = I18n.AREAS.filter { it.startsWith("tuto") }
    private val others = Lang.entries - Lang.FR

    private fun tuto(lang: Lang): Map<String, String> = areas.flatMap { I18n.area(lang, it).entries }.associate { it.key to it.value }
    private fun model(lang: Lang, fr: String): String = I18n.table(lang)[fr] ?: fr

    private fun texts(style: String, step: String): List<String> = TutoCourse.of(style)!!.chapters.flatMap { it.steps }
        .filter { it.id == step }.flatMap { listOfNotNull(it.text, it.textPro) }

    /** Every shown version (French and the 14 languages) of the texts of [style]/[step]. */
    private fun shown(style: String, step: String): List<Pair<String, String>> = texts(style, step).flatMap { fr ->
        listOf("fr" to fr) + others.map { l -> l.code to (tuto(l)[fr] ?: "MISSING $fr") }
    }

    /** N2: deep house, the hats on the beats are cells 1, 5, 9 and 13 of the 16-cell grid. */
    @Test
    fun houseHatVelocityNamesTheBeatCells() {
        val bad = shown("deep_house", "hat_vel").filter { (_, t) -> !t.contains("13") || Regex("1[،,、] ?2[،,、] ?3").containsMatchIn(t) }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** N10: the hat step checks where the hits are, so it asks only that (the forces come at hat_vel). */
    @Test
    fun houseHatStepAsksOnlyWhatItChecks() {
        val bad = texts("deep_house", "hat_do").filter { Regex("\\b(fort|doux)\\b").containsMatchIn(it) && !it.contains("juste après") }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** N13: boom bap's lead is the recipe's « Cordes », so no card announces an electric piano. */
    @Test
    fun boomBapNamesTheLeadItCreates() {
        val course = TutoCourse.of("boom_bap")!!.chapters.flatMap { it.steps }.flatMap { listOfNotNull(it.text, it.textPro) } +
            TutoCourse.of("boom_bap")!!.chapters.mapNotNull { it.why }
        val bad = course.filter { it.contains("piano électrique") }.toMutableList()
        for (fr in course) bad += listOfNotNull(tuto(Lang.EN)[fr]).filter { it.contains("electric piano", ignoreCase = true) }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** N34: the phonk clipper step quotes the effect as the effects list names it. */
    @Test
    fun phonkClipperQuotesTheEffectName() {
        val bad = texts("phonk", "clipper").flatMap { fr ->
            listOf(Lang.FR to fr) + others.map { it to (tuto(it)[fr] ?: "") }
        }.filter { (l, t) -> !t.contains(if (l == Lang.FR) "Écrêteur doux" else model(l, "Écrêteur doux")) }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /**
     * N35: the phonk ♭II is placed on the 3rd chord, not in a « bar 3 » the clip may not have (the notes keep the key's
     * flats: once the course's key is set, the piano roll spells them so, [com.pocketstudio.model.Harmony.noteName]).
     */
    @Test
    fun phonkNotesReadAsTheGridWritesThem() {
        val bad = listOf("bass_do", "lead_do", "pad_do").flatMap { shown("phonk", it) }
            .filter { (_, t) -> listOf("mesure 3", "bar 3", "Takt 3", "maat 3", "compás 3", "battuta 3", "compasso 3").any { t.contains(it) } }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** N15: in Arabic the bass is « باص » on the track, so the cards say « باص » too (« درام أند بيس » is the genre). */
    @Test
    fun arabicBassHasTheTrackName() {
        val bad = tuto(Lang.AR).values.filter { Regex("(?<!أند )بيس").containsMatchIn(it) }
        assertTrue(bad.take(5).joinToString("\n"), bad.isEmpty())
    }

    /** N18 (P055): every course opens with « Avant de commencer » (lo-fi, boom bap, trap… had none), in both levels. */
    @Test
    fun everyCourseSaysBeforeYouStart() {
        val bad = TutoCourse.STYLES.filter { style ->
            listOf(TutoLevel.Facile, TutoLevel.Pro).any { level ->
                TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.none { it.id == "ready" }
            }
        }
        assertTrue(bad.joinToString(), bad.isEmpty())
    }
}
