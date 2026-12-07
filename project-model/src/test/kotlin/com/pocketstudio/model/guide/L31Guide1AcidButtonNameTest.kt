package com.pocketstudio.model.guide

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L31-GUIDE-1, CMA-40 (tour 4 seat C d #45, tr: « Sıra sende: “Bir Acid 303 çizgisi üret” düğmesine dokun », and the
 * Acid 303 card only shows « Bana bir çizgi yaz »): « Le Guide nomme le bouton de la 303 comme il est écrit à l'écran ».
 * The Guide's choice that leads to the 303's button quotes that button's own words.
 */
class L31Guide1AcidButtonNameTest {
    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    @Test
    fun theGuideNamesThe303ButtonAsShownInTurkish() {
        I18n.lang = Lang.TR
        val button = tr("Écris-moi une ligne")
        val choice = tr("Générer une ligne Acid 303")
        assertTrue("the Guide says « $choice », the screen « $button »", choice.contains(button))
        val why = tr("Une ligne grave : génère une ligne Acid 303, ou joue des notes graves au clavier d'une piste.")
        assertTrue("the card's line says « $why », the screen « $button »", why.contains(button))
    }
}
