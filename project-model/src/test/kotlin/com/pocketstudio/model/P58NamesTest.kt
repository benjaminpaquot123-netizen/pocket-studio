package com.pocketstudio.model

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot P-58: the names the app gives are said in the interface's language, the user's own as they wrote them. */
class P58NamesTest {
    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private fun <T> speaking(lang: Lang, read: () -> T): T {
        I18n.lang = lang
        return read().also { I18n.lang = Lang.FR }
    }

    private fun said(lang: Lang, fr: String) = I18n.table(lang).getValue(fr)

    private val others = Lang.entries - Lang.FR

    /** S-66-4: « Reste 1 », the track made of what is left of a separated song. */
    @Test
    fun theRestOfASongIsSaidInTheLanguage() {
        for (l in others) assertEquals(l.code, "${said(l, "Reste")} 1", speaking(l) { DefaultNames.shown("Reste 1") })
    }

    /** S-66-4: « Sélection Reggaeton… », a pack's kit whose name was cut when it was saved. */
    @Test
    fun aPacksCutNameIsSaidInTheLanguage() {
        val packs = I18n.table(Lang.EN).keys.filter { it.startsWith("Sélection ") }
        assertTrue("the packs", packs.size > 10)
        for (l in others) for (pack in packs) {
            val saved = listOf(DefaultNames.wholeWords(pack, 24), pack.take(18)).distinct().filter { it == pack || it.length >= 18 || it.endsWith("…") }
            for (cut in saved) assertEquals("${l.code} $cut", said(l, pack), speaking(l) { DefaultNames.shownSample("$cut · Caisse") }.substringBefore(" · "))
        }
    }

    /** S-66-5: a sound the user called « Snare », on pad 9. */
    @Test
    fun aSoundTheUserNamedKeepsItsNameInEveryLanguage() {
        for (l in Lang.entries) for (name in listOf("Snare (pad 9)", "Rimshot (pad 9)", "클랩 (pad 9)")) {
            assertEquals(l.code, name.substringBefore(" ("), speaking(l) { DefaultNames.shownSample(name) }.substringBefore(" ("))
            assertEquals(l.code, name.substringBefore(" ("), speaking(l) { DefaultNames.shownOnPad(name) }.substringBefore(" ("))
        }
    }

    /** S-66-7: Hindi's last vowel sign stays on its letter when a name is cut. */
    @Test
    fun aHindiNameKeepsItsLastVowel() {
        for (word in listOf("मेरी", "गाना", "धुनों")) for (max in 3..12) {
            val cut = DefaultNames.wholeWords("$word $word $word", max).removeSuffix("…").substringAfterLast(' ')
            val next = word.getOrNull(cut.length)
            assertTrue("$word $max: $cut", word.startsWith(cut) && (next == null || Character.getType(next) !in MARKS))
        }
    }

    /** S-76-5: a library sound on a track, the language changed since. */
    @Test
    fun aSoundOnATrackFollowsTheLanguage() {
        for (l in others) for (fr in listOf("Tom grave", "Caisse claire")) {
            val patch = SampledPatch(file = "a.wav", name = DefaultNames.ofLibrary(fr)).sanitized()
            assertEquals(l.code, said(l, fr), speaking(l) { patch.shownName })
            val track = InstrumentTrack(1, DefaultNames.ofLibrary(fr), 0).sanitized()
            assertEquals(l.code, said(l, fr), speaking(l) { DefaultNames.shown(track.name) })
        }
    }

    /** S-76-5: the same for a pack's sound, which says its pack too. */
    @Test
    fun aPacksSoundOnATrackFollowsTheLanguage() {
        val pack = "Sélection House"
        for (l in others) {
            val patch = SampledPatch(file = "a.wav", name = DefaultNames.ofLibrary("Tom grave") + " · $pack").sanitized()
            assertEquals(l.code, "${said(l, "Tom grave")} · ${said(l, pack)}", speaking(l) { patch.shownName })
        }
    }

    /** S-90-4: a track an older version saved under its translated name. */
    @Test
    fun aTrackNamedByTheAppInAnotherLanguageIsSaidInMine() {
        for (from in others) for (fr in listOf("Mélodie", "Accords", "Ma mélodie", "Souffle montant")) {
            val old = said(from, fr)
            for (l in Lang.entries) {
                val mine = if (l == Lang.FR) fr else said(l, fr)
                assertEquals("${from.code} → ${l.code}", mine, speaking(l) { DefaultNames.shown(old) })
            }
        }
    }

    /** S-assistant-1: « Loop » and « Double », typed by the user. */
    @Test
    fun aTrackTheUserCallsLoopStaysLoop() {
        for (l in Lang.entries) for (name in listOf("Loop", "Double", "Loop 2")) assertEquals(l.code, name, speaking(l) { DefaultNames.shown(name) })
    }

    /** The assistant's own tracks are still said in every language. */
    @Test
    fun control_theAssistantsTracksFollowTheLanguage() {
        for (l in others) for (fr in listOf(StarterWizard.LOOP_TRACK, StarterWizard.DOUBLE_TRACK)) assertEquals(said(l, fr), speaking(l) { DefaultNames.shown(fr) })
    }

    /** S-t17sons-3: the pad of a layer, in a song made before its name followed the language. */
    @Test
    fun anOldSongsLayerIsSaidInTheLanguage() {
        for (l in others) for (role in StarterWizard.Role.entries) {
            assertEquals(l.code, "${said(l, role.title)} +", speaking(l) { DefaultNames.shownOnPad("${role.title} +") })
        }
        // Saved in English, opened in French.
        assertEquals("Caisse claire (snare) +", DefaultNames.shownOnPad("${said(Lang.EN, "Caisse claire (snare)")} +"))
    }

    /** S-n9-2: the kit's name is whole on its chip and on its pads. */
    @Test
    fun aKitsNameIsWholeOnEveryPad() {
        val kit = "Un kit au nom vraiment très très long !!"
        assertEquals(40, kit.length)
        for (pad in 0..15) {
            val name = DefaultNames.kitPad(kit, pad)
            assertEquals("$kit · ${DefaultNames.KIT_PADS[pad]}", name)
            assertTrue(name.length <= PadSample.MAX_NAME)
        }
    }

    /** That long name on a track, which keeps 40 characters: the pad's own word stays whole. */
    @Test
    fun aKitsSoundOnATrackKeepsItsPad() {
        val name = DefaultNames.kitPad("Un kit au nom vraiment très très long !!", 6)
        val kept = SampledPatch(file = "a.wav", name = name).sanitized().name
        assertTrue(kept, kept.length <= 40 && kept.endsWith("… · Charley ouvert"))
    }

    private companion object {
        val MARKS = setOf(Character.NON_SPACING_MARK.toInt(), Character.COMBINING_SPACING_MARK.toInt())
    }
}
