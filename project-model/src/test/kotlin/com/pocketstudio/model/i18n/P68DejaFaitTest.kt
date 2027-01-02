package com.pocketstudio.model.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Points found already repaired when the lot opened: green at once, kept as their proof. */
class P68DejaFaitTest {
    /** S-n2-4: « En polonais et en arabe, « Plus de brique libre pour les 3 derniers bouts. » est bien accordé au nombre. » */
    @Test
    fun noFreeBrickAgreesWithTheNumberInPolishAndArabic() {
        val fr = "Plus de brique libre pour les %d derniers bouts."
        val pl = I18n.area(Lang.PL, "plurals")
        assertEquals("Brak wolnych bloków na ostatnie %d kawałki.", pl["$fr|few"])
        assertEquals("Brak wolnych bloków na ostatnich %d kawałków.", pl["$fr|many"])
        val ar = I18n.area(Lang.AR, "plurals")
        val forms = listOf("two", "few", "many").map { ar["$fr|$it"] }
        assertTrue("$forms", forms.all { it != null } && forms.toSet().size == 3)
    }

    /** S-69-8: « Aucun texte inutilisé ne reste dans les traductions (ancien refus des fondus). » */
    @Test
    fun theOldRefusalOfTheFadesIsGone() {
        val dead = "Rien n'a changé : le fondu est déjà là, ou les 16 courbes sont prises."
        assertEquals(emptyList<String>(), Lang.entries.filter { it != Lang.FR && dead in I18n.table(it) }.map { it.code })
    }

    /** N-tuto4-3: « En turc, les tutos ne disent plus « Sürgünün altında » pour ce qui est sous le curseur. » */
    @Test
    fun theTurkishToursSayWhatIsUnderTheSlider() {
        val bare = Regex("(?i)sürgünün altında(?!ki)")
        P68Zones.none("tr", P68Zones.refused(Lang.TR) { zone, _, said -> zone.startsWith("tuto") && bare.containsMatchIn(said) })
    }
}
