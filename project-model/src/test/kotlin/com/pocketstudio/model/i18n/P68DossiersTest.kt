package com.pocketstudio.model.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The phone's folders, and the two « Refaire ». */
class P68DossiersTest {
    /** S-t17mots-2: « Arabe, indonésien, italien : les dossiers « Musique › » et « Documents › » portent un seul nom dans toute l'appli. » */
    @Test
    fun theFoldersHaveOneNameInArabicIndonesianAndItalian() {
        val english = Regex("(Music|Documents) ›")
        P68Zones.none("the folder in English", listOf(Lang.AR, Lang.ID, Lang.IT).flatMap { l ->
            P68Zones.refused(l) { _, fr, said -> ("Musique ›" in fr || "Documents ›" in fr) && english.containsMatchIn(said) }
        })
    }

    /** S-t17mots-3: « Refaire un passage et rétablir une action portent deux mots différents en arabe, anglais, espagnol, indonésien, néerlandais et portugais. » */
    @Test
    fun recordingAPassageAgainIsNotRedoingAnAction() {
        val passage = listOf("Refaire un passage", "Refaire la mes. %d", "Refaire mes. %1\$d-%2\$d", "Recale d'abord la prise sur le tempo pour refaire un passage.")
        for ((lang, redo) in listOf(Lang.AR to "إعادة", Lang.EN to "redo", Lang.ES to "rehacer", Lang.ID to "ulang", Lang.NL to "opnieuw", Lang.PT_BR to "refazer")) {
            val table = I18n.table(lang)
            // The word of « Rétablir », and the verb of a retake: the one the button « Refaire » of the takes shows.
            assertTrue("${lang.code}: « Rétablir » → « ${table["Rétablir"]} »", redo.take(4) in table.getValue("Rétablir").lowercase())
            for (fr in passage) {
                val said = table.getValue(fr)
                val record = mapOf(Lang.AR to "إعادة تسجيل", Lang.EN to "retake", Lang.ES to "regrabar", Lang.ID to "rekam ulang", Lang.NL to "over", Lang.PT_BR to "regravar").getValue(lang)
                assertTrue("${lang.code}: « $fr » → « $said », not « $record »", record in said.lowercase())
                assertFalse("${lang.code}: « $said »", said == table["Rétablir"])
            }
        }
        assertEquals("Regrabar", I18n.table(Lang.ES)["Refaire"])
    }
}
