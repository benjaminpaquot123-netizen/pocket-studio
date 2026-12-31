package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot REP-T17-MOTS (tour 17): wrong or foreign words in the catalogs, one test per defect. */
class RepT17MotsTextsTest {
    @After
    fun tidy() {
        I18n.lang = Lang.FR
        I18n.everyday = false
    }

    private fun every(lang: Lang): List<Pair<String, String>> = I18n.AREAS.flatMap { a -> I18n.area(lang, a).entries.map { it.key to it.value } }
    private fun text(lang: Lang, fr: String): String = every(lang).first { it.first == fr }.second
    private val foreign = Lang.entries.filter { it != Lang.FR }

    /** T17-89: « Le bouton qui jette ma prise pour en refaire une ne porte pas le même mot que "Rétablir". » */
    @Test
    fun takeAgainIsNotRedo() {
        for (l in foreign) assertNotEquals(l.code, text(l, "Rétablir").lowercase(), text(l, "Refaire").lowercase())
    }

    /** T17-90: « "recommencer" (la boucle repart) ne se lit pas comme "Rétablir". » */
    @Test
    fun startingOverIsNotRedo() {
        for (l in foreign) assertNotEquals(l.code, text(l, "Rétablir").lowercase(), text(l, "recommencer").lowercase())
    }

    /** T17-114: « En japonais, le compte des couches se lit "1 son sur 4", pas "1/4 de son". » */
    @Test
    fun japaneseLayersReadOneOutOfFour() {
        I18n.lang = Lang.JA
        assertEquals("レイヤー（4音中1音）", tr("Couches (%1\$d/%2\$d sons)", 1, 4))
    }

    /** T17-120: « En portugais, un seul mot pour le charley », in the sounds' and styles' texts (model.json). */
    @Test
    fun portugueseModelSaysHiHatOnly() {
        val bad = I18n.area(Lang.PT_BR, "model").filterValues { it.contains("chimba", ignoreCase = true) }
        assertTrue(bad.toString(), bad.isEmpty())
    }

    /** T17-140: « En espagnol, "Añádelas" s'accorde avec ce qu'on ajoute » (las partes). */
    @Test
    fun spanishPartsAreFeminine() {
        val bad = I18n.area(Lang.ES, "guide").filterValues { "Añádelos en orden" in it }
        assertTrue(bad.toString(), bad.isEmpty())
        assertTrue(I18n.area(Lang.ES, "guide").values.any { "Añádelas en orden" in it })
    }

    /** T17-142: « En espagnol simple, l'étape s'appelle "Bombo" une seule fois », and no other text in any language says a word twice. */
    @Test
    fun theSimpleModeNeverRepeatsAWordInParentheses() {
        I18n.everyday = true
        I18n.lang = Lang.ES
        assertEquals("Bombo", tr("Kick (grosse caisse)"))
        I18n.lang = Lang.ZH_CN
        assertEquals("底鼓", tr("Kick (grosse caisse)"))
        val twice = Regex("""(?<![\p{L}\p{M}])(\p{L}[\p{L}\p{M} -]*?)\s*[(（]\1[)）]""", RegexOption.IGNORE_CASE)
        val all = StringBuilder()
        for (l in foreign) {
            I18n.lang = l
            // « octave up (Up) » names a button as it is written: only what the everyday words themselves repeat counts.
            val bad = every(l).filterNot { twice.containsMatchIn(it.second) }.map { EverydayWords.apply(l, it.second) }.filter { twice.containsMatchIn(it) }
            if (bad.isNotEmpty()) all.append("${l.code}: $bad\n")
        }
        assertEquals("", all.toString())
    }

    /** T17-142, the other way: a parenthesis that says something else, or one the person wrote, stays. */
    @Test
    fun otherParenthesesStay() {
        assertEquals("Bombo (grave)", EverydayWords.apply(Lang.ES, "Kick (grave)"))
        assertEquals("El bombo es el motor", EverydayWords.apply(Lang.ES, "El kick (el bombo) es el motor"))
        assertEquals("Bombo de Ana (ana)", EverydayWords.apply(Lang.ES, "Kick de Ana (ana)"))
        assertEquals("Ana (ana) y el bombo", EverydayWords.apply(Lang.ES, "Ana (ana) y el kick"))
    }

    /** T17-147: « le dossier des vidéos se lit dans la langue », where the folders beside it are already in the language. */
    @Test
    fun theVideosFolderIsNamedLikeItsNeighbours() {
        for (l in listOf(Lang.AR, Lang.ID, Lang.IT)) {
            val bad = (I18n.area(l, "learn") + I18n.area(l, "partage")).filterValues { "Movies" in it }
            assertTrue("${l.code}: $bad", bad.isEmpty())
        }
    }

    /** T17-149: « En arabe, le style "Techno industrielle" est écrit d'une seule écriture », and its neighbour. */
    @Test
    fun arabicTechnoStylesUseOneScript() {
        val latin = Regex("[A-Za-z]")
        val arabic = Regex("[\\u0600-\\u06FF]")
        for (fr in listOf("Techno industrielle", "Rétro techno")) {
            val v = text(Lang.AR, fr)
            assertFalse("$fr: $v", latin.containsMatchIn(v) && arabic.containsMatchIn(v))
        }
    }

    /**
     * T17-152: « En coréen, le partage en .zip porte un seul nom. » Until lot P-42 that name was the one of « Sauvegarder ».
     * Replaced by N-t17-mots-2: « En coréen, le bouton « Partager le morceau (.zip) » et son aide disent « partager », pas
     * « enregistrer ». » One name still, on the button and in the help.
     */
    @Test
    fun koreanZipHasOneName() {
        val name = text(Lang.KO, "Partager le morceau (.zip)")
        assertEquals("곡 공유 (.zip)", name)
        val help = every(Lang.KO).filter { "« Partager le morceau (.zip) »" in it.first }
        assertTrue("the help names the button", help.isNotEmpty())
        help.forEach { (fr, ko) -> assertTrue("$fr: $ko", name in ko) }
    }
}
