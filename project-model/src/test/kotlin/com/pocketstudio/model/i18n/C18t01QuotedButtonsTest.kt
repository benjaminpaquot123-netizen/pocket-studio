package com.pocketstudio.model.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot C18T-01, C18-langues-24: « Dans chaque langue, une aide nomme le bouton par le mot écrit dessus. »
 */
class C18t01QuotedButtonsTest {
    /** The languages whose [sentence] says another word than the one shown by [button]; [sameWord]: read and judged the same word (plural, politeness). */
    private fun check(button: String, sentence: String, vararg sameWord: Lang) {
        assertTrue("the French sentence itself names the button", "« $button »" in sentence)
        val wrong = Lang.entries.filter { it != Lang.FR && it !in sameWord }.mapNotNull { l ->
            val table = I18n.table(l)
            val shown = table[button] ?: return@mapNotNull null
            val said = table[sentence] ?: return@mapNotNull null
            if (said.contains(shown, ignoreCase = true)) null else "${l.code}: the button says « $shown », the sentence « $said »"
        }
        assertTrue("no language has the sentence: the test reads a key that is gone", Lang.entries.any { it != Lang.FR && I18n.table(it)[sentence] != null })
        assertEquals("", wrong.joinToString("\n"))
    }

    @Test
    fun theTapeStopHelpNamesItsKnob() = check(
        "Arrêt",
        "Le son ralentit jusqu'à s'arrêter, comme une cassette qu'on coupe. Pousse « Arrêt » au-delà du milieu (ou dessine-le en automation) pour le déclencher.",
        Lang.KO, // still « Stop »: its text is in a catalogue out of this lot's list (docs/audits/ultra/c18t-01-rapport.md)
    )

    // Hindi, here and below: still another word than the button's, its text is in a catalogue out of this lot's list too.
    @Test
    fun theProChainButtonNamesTheEffects() = check("Effets", "Mettre la chaîne pro (réglages dans « Effets »)", Lang.HI)

    @Test
    fun theRenameLineNamesTheShareButton() = check("Partager", "« Partager » renomme « %s » en « %s ».", Lang.HI)

    @Test
    fun theCopiedPartNamesTheEmptyButton() =
        check("Vider", "Partie %1\$s : copie de la partie %2\$s. Change-la pour en faire une variante, ou « Vider ».")
}
