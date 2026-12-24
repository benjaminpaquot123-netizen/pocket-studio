package com.pocketstudio.app.padlive

import com.pocketstudio.app.help.ScreenHelp
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot C18T-50, the help of Pad Live's effects: where an effect stays on (V1-056: « Plus », then « Effets »), and the filter
 * said the way it is played (V1-178: across the button, « grave ↔ aigu », not up).
 */
class C18t50EffectsHelpTest {
    @After
    fun back() { I18n.lang = Lang.FR }

    @Test
    fun theHelpSaysWhereAnEffectStaysOn() {
        val said = ScreenHelp.PADLIVE_EFFECTS.text
        assertTrue(said, "garder un effet allumé" in said && "« Effets »" in said)
    }

    @Test
    fun theHelpSaysTheWayTheFilterGlides() {
        val said = ScreenHelp.PADLIVE_EFFECTS.text
        val filter = said.split(". ", ".\n").first { it.contains("Filtre") }
        assertTrue(filter, "gauche" in filter && "droite" in filter && "grave" in filter && "aigu" in filter)
        assertTrue(filter, "monte le doigt" !in filter)
    }

    /** In every language the help is translated and names the buttons as the screen does. */
    @Test
    fun theHelpNamesTheButtonsInEveryLanguage() {
        val french = ScreenHelp.PADLIVE_EFFECTS.text
        val bad = Lang.entries.filter { it != Lang.FR }.flatMap { lang ->
            I18n.lang = lang
            val said = ScreenHelp.PADLIVE_EFFECTS.text
            listOf("Filtre", "Roulement", "Plus", "Montée", "Chute", "Bégaie", "Effets").filter { tr(it) !in said }.map { "${lang.code}: ${tr(it)}" } +
                if (said == french) listOf("${lang.code}: not translated") else emptyList()
        }
        assertEquals(emptyList<String>(), bad)
    }
}
