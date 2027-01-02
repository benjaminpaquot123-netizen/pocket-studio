package com.pocketstudio.model

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** REV-98 (second half): a stem pad named by an older version (« Batterie Da Funk », no dot) shows like today's. */
class StemPadNamesTest {
    @After fun reset() { I18n.lang = Lang.FR }

    @Test
    fun anOldStemPadNameOfTheProjectsSongGetsItsDot() {
        assertEquals("Batterie · Da Funk", DefaultNames.oldStemPad("Batterie Da Funk", "Da Funk"))
        assertNull(DefaultNames.oldStemPad("Batterie live", "Da Funk"))
        assertNull(DefaultNames.oldStemPad("Batterie · Da Funk", "Da Funk"))
        assertNull(DefaultNames.oldStemPad("Batterie Da Funk", ""))
    }

    @Test
    fun anOldProjectOpensWithCleanStemPadNames() {
        val p = Project()
        val lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = PadSample("a.wav", "Voix Da Funk")) else if (i == 1) l.copy(sample = PadSample("b.wav", "Voix off")) else l }
        val q = p.copy(remix = p.remix.copy(setId = "s", name = "Da Funk"), drums = p.drums.copy(lanes = lanes)).sanitized()
        assertEquals("Voix · Da Funk", q.drums.lanes[0].sample!!.name)
        assertEquals("Voix off", q.drums.lanes[1].sample!!.name)
        I18n.lang = Lang.EN
        assertEquals("Vocals · Da Funk", DefaultNames.shownSample(q.drums.lanes[0].sample!!.name))
    }
}
