package com.pocketstudio.app.remix

import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

/** C18T-N6, V1-147: several pieces put at a chosen place say how many, and the bar where they start. */
class C18tN6PiecesSaidTest {
    private val before = I18n.lang

    @After fun putBack() { I18n.lang = before }

    private fun said(lang: Lang, count: Int): String {
        I18n.lang = lang
        val p = Project()
        return StemRouting.piecesSaid(p, count, "Voix", 4 * p.stepsPerBar, own = false)
    }

    @Test
    fun theCountAndTheBarAreSaid() {
        assertEquals("3 bouts sur la nouvelle piste audio « Voix », à partir de la mesure 5.", said(Lang.FR, 3))
        assertEquals("3 pieces on the new audio track \"Voix\", from bar 5.", said(Lang.EN, 3))
    }

    @Test
    fun aCountTakesItsOwnFormInPolish() {
        assertEquals("2 kawałki na nowej ścieżce audio \"Voix\", od taktu 5.", said(Lang.PL, 2))
        assertEquals("5 kawałków na nowej ścieżce audio \"Voix\", od taktu 5.", said(Lang.PL, 5))
    }
}
