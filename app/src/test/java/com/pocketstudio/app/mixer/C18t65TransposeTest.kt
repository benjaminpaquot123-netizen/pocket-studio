package com.pocketstudio.app.mixer

import com.pocketstudio.app.ui.mixerStrips
import com.pocketstudio.model.Project
import com.pocketstudio.model.TrackLayer
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-65, C18-rythme-103 on « Ce qui joue »: a layer one semitone away says « demi-ton », two say « demi-tons ». */
class C18t65TransposeTest {
    @After
    fun end() { I18n.lang = Lang.FR }

    private fun said(semitones: Int): String {
        val p = Project().let { it.withTrack(it.track(0).copy(layers = listOf(TrackLayer(transpose = semitones)))) }
        return whatPlaysGroups(p, null, mixerStrips(p)).flatMap { it.rows }.single { it.tag == "act_layer_0_0" }.detail
    }

    @Test
    fun oneSemitoneIsSingularEitherWay() {
        assertTrue(said(1), "Transposée de +1 demi-ton." in said(1))
        assertTrue(said(-1), "Transposée de −1 demi-ton." in said(-1))
        I18n.lang = Lang.EN
        assertTrue(said(1), "Transposed by +1 semitone." in said(1))
    }

    @Test
    fun control_moreSemitonesArePlural() {
        assertTrue(said(-12), "Transposée de −12 demi-tons." in said(-12))
        assertEquals("nothing said at its own height", false, "Transposée" in said(0))
    }
}
