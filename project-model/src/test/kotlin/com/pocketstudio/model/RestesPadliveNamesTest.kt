package com.pocketstudio.model

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot RESTES-PADLIVE: what PADLIVE-1 left (LP-10 the track's name, LP-50 the close label and « Gaguejo »). */
class RestesPadliveNamesTest {
    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    /** LP-10: the audio track a take's live pads become shows in the interface's language (saved in French). */
    @Test
    fun lp10TheLivePadsTrackIsNamedInJapanese() {
        assertTrue(DefaultNames.isDefault(PADS))
        I18n.lang = Lang.JA
        assertEquals("ライブパッド", DefaultNames.shown(PADS))
        assertEquals("ライブパッド 2", DefaultNames.shown("$PADS 2"))
        I18n.lang = Lang.EN
        assertEquals("Live pads", DefaultNames.shown(PADS))
    }

    /** LP-50: TalkBack says « Fechar painel » on what closes a panel, and every language has its own words. */
    @Test
    fun lp50TheCloseLabelIsFecharPainel() {
        I18n.lang = Lang.PT_BR
        assertEquals("Fechar painel", tr(CLOSE))
        Lang.entries.filter { it != Lang.FR }.forEach { l ->
            I18n.lang = l
            assertNotEquals("${l.code}: « $CLOSE » is not translated", CLOSE, tr(CLOSE))
        }
    }

    /** LP-50: the effect is called by one name in Portuguese: the hint says the button's own word, never « Gaguejo ». */
    @Test
    fun lp50TheStutterEffectHasOneName() {
        I18n.lang = Lang.PT_BR
        val hint = tr(HINT)
        assertFalse(hint, hint.contains("Gaguejo"))
        assertTrue("$hint / ${tr("Bégaie")}", hint.contains(tr("Bégaie")))
    }

    private companion object {
        const val PADS = "Pads live"
        const val CLOSE = "Fermer le panneau"
        const val HINT = "Garde le doigt sur un effet : il joue tant que tu appuies, puis tout revient. Filtre : glisse à gauche (grave) ou à droite (aigu). " +
            "Roulement : monte le doigt sur le panneau, puis glisse pour changer la vitesse des coups. Avec « Plus » : Montée (un souffle qui monte), " +
            "Chute (la musique freine), Bégaie (le son se hache). Pour garder un effet allumé : « Plus », puis « Effets »."
    }
}
