package com.pocketstudio.app.midi

import com.pocketstudio.app.ui.mixerStrips
import com.pocketstudio.app.ui.learnTargets
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.MidiMapping
import com.pocketstudio.model.PlaitsPatch
import com.pocketstudio.model.Project
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot C18T-76B, point 6 (rest of C18-rythme-344): « Sur un modèle de son qui n'écoute pas « Déclin » ou « Couleur », les gros boutons et les pages MIDI ne me les proposent pas. » */
@RunWith(RobolectricTestRunner::class)
class C18t76bLearnTargetsTest {
    private fun project(model: Int) = Project().let { p -> p.withTrack(p.track(0).copy(engine = 1, plaits = PlaitsPatch(model = model))) }

    private fun plaits(p: Project, track: Int = 0) = learnTargets(p, mixerStrips(p), track).filter { it.kind == MidiMapping.PLAITS }.map { it.param }

    private val all = (1..PlaitsPatch.PARAMS.size).toList()
    private val ownDecay = listOf(2, 3, 4, 7, 19, 20, 21, 22, 23)

    @Test
    fun theKnobsTheModelDoesNotHearAreNotOffered() = ownDecay.forEach { assertEquals("model $it", all - listOf(4, 5), plaits(project(it))) }

    @Test
    fun control_theOtherModelsOfferThemAll() = (0..23).filter { it !in ownDecay }.forEach { assertEquals("model $it", all, plaits(project(it))) }

    /** The track shown decides, not the first one; a track on another synth offers what it did. */
    @Test
    fun theTrackShownDecides() {
        val p = project(21).addTrack("Lead")!!
        assertEquals("the synth's track", all, plaits(p, p.tracks.last().id))
        assertEquals("the drum model's track", all - listOf(4, 5), plaits(p, 0))
    }

    /** Nothing else leaves the list. */
    @Test
    fun control_theRestOfTheListIsTheSame() {
        fun others(m: Int) = project(m).let { p -> learnTargets(p, mixerStrips(p), 0) }.filter { it.kind != AutoTarget.PLAITS }
        assertEquals(others(8), others(21))
    }
}
