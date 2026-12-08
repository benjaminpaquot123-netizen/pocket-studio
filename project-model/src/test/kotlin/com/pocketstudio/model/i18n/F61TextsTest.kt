package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot F61: SONS-26 and SONS-65 (Italian), SEA-55 (Japanese export screen and its spoken slider values), LP-65
 * (Korean MIDI learn named one way).
 */
class F61TextsTest {
    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    /** SONS-26: the library's sentence reads « sul pad 3 », never « su il pad »; the label above it too. */
    @Test
    fun italianLibraryTargetIsContracted() {
        I18n.lang = Lang.IT
        val target = tr("le pad %1\$d (%2\$s)", 3, tr("Caisse claire"))
        val sentence = tr("Touche un son pour l'écouter, « Poser » pour le mettre sur %s.", target)
        assertTrue(sentence, sentence.contains("sul pad 3"))
        val bad = Regex("""(?i)\b(su|di|a|da|in|per) (il|lo|la|i|gli|le)\b""")
        val shown = listOf(
            target, tr("le pad live %d", 3), tr("le pad %s", "B1"), tr("la piste « %s »", "Basse"), tr("la brique %s", "A"),
        ).flatMap { listOf(tr("Touche un son pour l'écouter, « Poser » pour le mettre sur %s.", it), tr("Pour %s", it)) }
        shown.forEach { assertFalse(it, bad.containsMatchIn(it)) }
        assertEquals("Sposta sull'effetto", tr("Monter l'effet"))
    }

    /** SONS-65: the tutorial's entry speaks to « tu », like the rest of the Italian app. */
    @Test
    fun italianTutorialEntryUsesTu() {
        I18n.lang = Lang.IT
        val sub = tr("Ses premières cartes, du style au partage")
        assertTrue(sub, Regex("""(?i)\btue\b""").containsMatchIn(sub))
        assertFalse(sub, Regex("""(?i)\b(sue|suoi|sua|della Guida)\b""").containsMatchIn(sub))
    }

    /** SEA-55: the export sheet says sample rate and bit depth, and the range's ends are bar numbers (TalkBack reads them). */
    @Test
    fun japaneseExportTermsAreRight() {
        I18n.lang = Lang.JA
        assertEquals("サンプリング周波数", tr("Fréquence"))
        assertEquals("ビット深度", tr("Bits"))
        assertEquals("開始：3 小節目", tr("Début : mesure %d", 3))
        assertEquals("終了：5 小節目", tr("Fin : mesure %d", 5))
        assertEquals("開始と終了", tr("Début et fin"))
        assertTrue(tr("Silence de fin %s s", "1").startsWith("終了"))
    }

    /** LP-65: MIDI learn has one Korean name: the section, the glossary and the knob's button. */
    @Test
    fun koreanMidiLearnHasOneName() {
        I18n.lang = Lang.KO
        assertEquals("MIDI 학습", tr("MIDI learn"))
        assertTrue(tr("Boutons du contrôleur (MIDI learn)").contains("MIDI 학습"))
        assertEquals("학습", tr("Apprendre"))
        val all = I18n.AREAS.flatMap { I18n.area(Lang.KO, it).values }
        assertTrue(all.filter { it.contains("MIDI 런") }.toString(), all.none { it.contains("MIDI 런") })
    }
}
