package com.pocketstudio.model

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-66: the names the app gives follow the interface's language; the ones the user typed never do. */
class C18t66DefaultNamesTest {
    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private fun everyLanguage(check: (Lang) -> Unit) = Lang.entries.forEach { I18n.lang = it; check(it) }

    @Test
    fun theRestIsAStemInEveryLanguage() = everyLanguage { l ->
        assertEquals(l.code, tr("Reste") + " 2", DefaultNames.shownOnPad("Reste 2"))
        assertEquals(l.code, tr("Reste") + " · Ma chanson", DefaultNames.shownOnPad(DefaultNames.stemPad("Reste", "Ma chanson")))
        assertTrue(RemixVoice.isCut("Reste 2"))
    }

    @Test
    fun theKitMadeFromASongIsTranslatedInEveryLanguage() = everyLanguage { l ->
        listOf("Kick", "Caisse", "Charley").forEach {
            assertEquals(l.code, "${tr(it)} · Ma chanson", DefaultNames.shownOnPad(DefaultNames.stemPad(it, "Ma chanson")))
        }
    }

    /** « Autres sons du kit » saves the French name, the kit's own shelf the name in the language of the moment. */
    @Test
    fun aKitSoundWithItsPadsNumberFollowsTheLanguage() {
        listOf("Clap (pad 9)", "Caisse (pad 9)", "Shaker (pad 9)", "Snare (pad 9)", "클랩 (pad 9)").forEach { saved ->
            val fr = when { saved.startsWith("Snare") -> "Caisse"; saved.startsWith("클랩") -> "Clap"; else -> saved.substringBefore(" (") }
            everyLanguage { l -> assertEquals("${l.code}: $saved", "${tr(fr)} (${tr("pad %s", "9")})", DefaultNames.shownOnPad(saved)) }
        }
    }

    @Test
    fun aFrozenTrackFollowsTheLanguage() {
        everyLanguage { l ->
            listOf("❄ Basse", "❄ Bass").forEach { assertEquals("${l.code}: $it", "❄ " + DefaultNames.shown("Basse"), DefaultNames.shown(it)) }
        }
        I18n.lang = Lang.EN
        assertEquals("❄ Bass 2", DefaultNames.shown("❄ Basse 2"))
    }

    /**
     * What the user typed, or a file's name, is never translated. « Reste 1 » left this list for S-66-4: « Les noms donnés
     * par l'appli (« Sélection Reggaeton », « Reste 1 ») s'affichent dans ma langue. »
     */
    @Test
    fun namesTheUserTypedAreNeverTranslated() = everyLanguage { l ->
        listOf("Reste", "Reste calme", "❄ Tu viens ?", "❄ Ma basse", "Basse gelée", "Rim").forEach { assertEquals("${l.code}: track $it", it, DefaultNames.shown(it)) }
        listOf("Reste", "Reste calme", "Mon truc (pad 9)", "Clap de fin (pad 9)", "Clap (pad)", "Clap (pad 9) bis", "Rim", "Ma caisse · prise 2").forEach {
            assertEquals("${l.code}: pad $it", it, DefaultNames.shownOnPad(it))
        }
    }

    @Test
    fun aFileCalledResteIsNoCut() {
        assertNotEquals(true, RemixVoice.isCut("Reste"))
        assertNotEquals(true, RemixVoice.isCut("Reste calme"))
        // An older version never wrote « Reste <song> »: such a name is the user's.
        assertNull(DefaultNames.oldStemPad("Reste Da Funk", "Da Funk"))
    }
}
