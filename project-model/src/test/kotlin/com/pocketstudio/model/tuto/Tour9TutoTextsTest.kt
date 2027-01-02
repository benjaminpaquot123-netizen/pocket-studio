package com.pocketstudio.model.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 9, lot « tuto-fix-0.22.1 » (batch C): the words of the house and techno courses say what the screen shows, in
 * French and in every catalog. One test per defect of the reading table (T13, T14, T18, T28, T30, T31a, T32, U21, U22).
 */
class Tour9TutoTextsTest {
    @After
    fun back() {
        I18n.everyday = false
        I18n.lang = Lang.FR
    }

    private val techno = TutoCourse.of("techno")!!
    private val house = TutoCourse.of("house")!!
    private fun step(c: TutoCourse, id: String) = c.chapters.flatMap { it.steps }.first { it.id == id }
    private fun words(s: TutoStep) = listOfNotNull(s.text, s.textPro)

    /** Every French text of [s] and its translations: each must be in every catalog. */
    private fun everywhere(s: TutoStep): List<String> = words(s).flatMap { fr ->
        listOf(fr) + (Lang.entries - Lang.FR).map { I18n.table(it)[fr] ?: "(no ${it.code} translation of « $fr »)" }
    }

    @Test
    fun t13PhrygianIsAScaleWithItsSecondNoteLowered() {
        val pro = step(techno, "key").textPro!!
        assertTrue(pro, "abaissée d'un demi-ton" in pro && "un seul accord mineur" !in pro && "Fa#" in pro)
        everywhere(step(techno, "key")).forEach { assertTrue(it, "♭" !in it && "(no " !in it) }
    }

    @Test
    fun t14TheHatsAreNotSofterUnderTheKick() {
        everywhere(step(techno, "hat_do")).forEach { assertTrue(it, "plus doux sous" !in it && "softer under" !in it && "(no " !in it) }
    }

    @Test
    fun t28TechnoNamesNoSoundTheAppDoesNotShow() {
        for (id in listOf("ride_do", "bass_do", "bass_end", "pad_end")) everywhere(step(techno, id)).forEach {
            assertTrue("$id: $it", "Plaits" !in it && "(la ride)" !in it && "(the ride)" !in it && "Sol♭" !in it && "G♭" !in it && "(no " !in it)
        }
    }

    @Test
    fun t30NoReadyStepSendsBackToMakeMeASong() {
        val left = TutoCourse.STYLES.mapNotNull(TutoCourse::of).flatMap { c -> c.chapters.flatMap { it.steps } }.flatMap(::words).filter { "Fais-moi un morceau" in it && it.startsWith("Déjà") }
        assertTrue(left.joinToString("\n"), left.isEmpty())
        everywhere(step(techno, "ready")).forEach { assertTrue(it, "(no " !in it) }
    }

    @Test
    fun t31aT32TheShareStepsReadTheShareSheetsWords() {
        for (c in listOf(house, techno)) {
            val s = step(c, "share")
            assertTrue(s.text, "« Tout est prêt »" in s.text && "toute seule" in s.text && "Pas de saturation" !in s.text && "« Niveau »" !in s.text && "« Volume »" in s.text)
            everywhere(s).forEach { assertTrue(it, "(no " !in it) }
        }
        assertTrue("« Tout est prêt : aucun solo oublié »" in step(techno, "share").textPro!!)
    }

    @Test
    fun u21TheFourthBassBarStartsOnD() {
        assertTrue("Ré comme la mesure 3" in step(house, "bass_2").text)
        assertTrue("encore Ré" in step(house, "bass_do").textPro!!)
        (everywhere(step(house, "bass_2")) + everywhere(step(house, "bass_do"))).forEach { assertTrue(it, "(no " !in it) }
    }

    @Test
    fun u22TheIntroWithoutLeadIsChecked() {
        assertEquals("part:Intro:less+nobass+nopad+nolead", step(house, "make_intro").check)
    }

    private val es = Regex("(?i)(?<![A-Za-zÀ-ÿ])(kicks?|claps?|stabs?|loops?)(?![A-Za-zÀ-ÿ])")
    private val esNames = Regex("(?i)drum loop|dark techno kick|«kick»")

    @Test
    fun t18SpanishEverydayTutoSaysNoTradeWord() {
        I18n.lang = Lang.ES
        I18n.everyday = true
        val left = TutoCourse.STYLES.mapNotNull(TutoCourse::of).flatMap { c -> c.chapters.flatMap { it.steps } }.flatMap(::words).distinct()
            .map { I18n.t(it) }.filter { es.containsMatchIn(esNames.replace(it, "")) }
        assertTrue("${left.size}:\n" + left.take(20).joinToString("\n"), left.isEmpty())
    }

    @Test
    fun t18GermanTutoSaysRollLikeThePad() {
        val de = I18n.table(Lang.DE)
        val left = TutoCourse.STYLES.mapNotNull(TutoCourse::of).flatMap { c -> c.chapters.flatMap { it.steps } }.flatMap { words(it) + listOfNotNull(it.why) }.distinct()
            .mapNotNull { de[it] }.filter { Regex("Wirbel|Salve").containsMatchIn(it) }
        assertTrue("${left.size}:\n" + left.take(20).joinToString("\n"), left.isEmpty())
    }
}
