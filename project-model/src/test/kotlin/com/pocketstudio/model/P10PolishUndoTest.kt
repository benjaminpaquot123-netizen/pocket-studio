package com.pocketstudio.model

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Test
import org.junit.Assert.assertEquals

/** Lot P-10, V1-137: « En polonais, le même geste d'annulation porte le même mot partout, au bandeau comme ailleurs. » */
class P10PolishUndoTest {
    @After
    fun french() { I18n.lang = Lang.FR }

    /** « Anuluj » is the button that closes a box; taking a change back is « Cofnij », in the help too. */
    @Test
    fun theHelpNamesTheUndoAsTheButtonDoes() {
        I18n.lang = Lang.PL
        val undo = tr("Annuler (défaire)")
        val help = listOf(
            "Pad Live a 4 pages de 16 pads, A à D : touche une lettre pour changer de page. Le bouton au nom du style (▾) remplit la page affichée avec les sons d'un autre style. Juste après, « Annuler » apparaît sous les pads quelques secondes et remet la page comme avant. L'étoile « Défi » lance un défi.",
            "Dans le Live, REC enregistre tout ce que tu joues (cases, pads, effets, notes). À l'arrêt, ta prise devient ton morceau : une nouvelle version, ou ajoutée à la suite. « Annuler » la retire d'un coup ; l'ancien morceau reste dans « Versions ».",
            "Le kit est sur ton téléphone. Ses sons remplaceront ceux de tes pads (« Annuler » les remet).",
        )
        assertEquals(emptyList<String>(), help.map { tr(it) }.filter { "„$undo”" !in it || "Anuluj" in it })
    }
}
