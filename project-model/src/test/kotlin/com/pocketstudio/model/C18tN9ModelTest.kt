package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideStart
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/**
 * C18T-N9. AIL-36: « Une piste nommée « Basson » n'est jamais prise pour la basse par le Guide. »
 * V1-150: a kit sound chosen in the library keeps where it comes from in its name, a file of the user's keeps its own.
 */
class C18tN9ModelTest {
    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private fun one(name: String, pitch: Int): Project = Project().let { p ->
        p.withTrack(p.track(0).copy(name = name, notes = NoteClip(notes = listOf(Note(0, 24, pitch)))))
    }

    @Test
    fun aBassoonIsNeverTheGuidesBass() {
        for (name in listOf("Basson", "Bassoon", "Basson 2", "Contrebasson", "Fagott")) for (pitch in listOf(36, 72)) {
            assertEquals("$name, note $pitch: a bass", false, GuideStart.bassline(one(name, pitch)))
            assertEquals("$name, note $pitch: no tune", true, GuideStart.tune(one(name, pitch)))
        }
    }

    @Test
    fun control_aBassStaysTheGuidesBass() {
        for (name in listOf("Basse", "Bass 2", "808", "Basse et basson")) assertEquals(name, true, GuideStart.bassline(one(name, 72)))
        assertEquals("low notes", true, GuideStart.bassline(one("Piste 2", 36)))
        assertEquals("high notes", false, GuideStart.bassline(one("Piste 2", 72)))
    }

    /** The kit's voices and some packs' sounds: on a pad, on another pad (« (pad 9) »), on a track, on a live pad. */
    @Test
    fun aSoundOfTheLibraryIsShownTranslated() {
        for (lang in Lang.entries) {
            I18n.lang = lang
            for (first in DefaultNames.KIT_VOICES + listOf("Caisse claire", "Cymbale", "Nappe chaude")) {
                val name = DefaultNames.ofLibrary(first)
                assertEquals("$lang", tr(first), DefaultNames.shownOnPad(name))
                assertEquals("$lang", tr(first), DefaultNames.shownSample(name))
                assertEquals("$lang", tr(first), SampledPatch(file = "x.wav", name = name).shownName)
                assertEquals("$lang", "${tr(first)} (${tr("pad %s", "9")})", DefaultNames.shownOnPad("$name (pad 9)"))
            }
        }
    }

    /** What a reader that shows the saved name as it is writes: the French name, nothing more to see. */
    @Test
    fun aSoundOfTheLibraryIsSavedWithItsFrenchName() {
        for (fr in DefaultNames.KIT_VOICES) {
            assertEquals(fr, DefaultNames.ofLibrary(fr).filter { it.isLetterOrDigit() || it == ' ' })
            // Kept whole by what cleans the names of a project (PadSample, LiveClip: 40 characters).
            assertEquals(DefaultNames.ofLibrary(fr), DefaultNames.ofLibrary(fr).trim().take(40))
        }
    }

    @Test
    fun control_aFileOfMineKeepsItsName() {
        I18n.lang = Lang.EN
        assertNotEquals("Tom grave", tr("Tom grave"))
        for (name in listOf("Rim", "Tom grave", "Tom grave (studio)", "Nappe chaude"))
            assertEquals(name, DefaultNames.shownOnPad(name))
    }
}
