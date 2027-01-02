package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideActions
import com.pocketstudio.model.guide.GuideChange
import com.pocketstudio.model.guide.GuideTrack
import org.junit.Assert.assertEquals
import org.junit.Test

/** C18T-73 (C18-rythme-333): a new track takes the number of the deleted one, and what was kept under that number with it. */
class C18t73HistoryTest {
    private val air = LayerSound.synth(SoundLibrary.SYNTH.first().sound)

    /** A layer put on the second track then taken off: two lines in its history. */
    private fun layered(): Project {
        val p = Project().addTrack()!!
        val a = GuideActions.withTrackEdit(p, p.addLayer(1, air, LayerRole.AIR)!!, at = 1L)
        return GuideActions.withTrackEdit(a, a.removeLayer(1, 0), at = 2L)
    }

    @Test
    fun aNewTrackHasNoHistoryOfTheDeletedOne() {
        val n = layered().removeTrack(1).sanitized().addTrack()!!.sanitized()
        assertEquals(emptyList<String>(), n.guide.historyOf("inst:1").map { it.track })
    }

    @Test
    fun aLineOfTheDeletedTrackPutsNothingOnTheNewOne() {
        val b = layered()
        val n = b.removeTrack(1).sanitized().addTrack()!!.sanitized()
        val back = GuideActions.tryRevert(n, b.guide.history.last().id, 3L).project
        assertEquals("layers on the new track", 0, back.layersOf(1).size)
    }

    @Test
    fun control_theTrackThatStaysGetsItsLayerBack() {
        val b = layered()
        assertEquals(1, GuideActions.tryRevert(b, b.guide.history.last().id, 3L).project.layersOf(1).size)
    }

    /** Its notes in the Guide and the lines of its curves go with it; those of the other tracks stay. */
    @Test
    fun aNewTrackHasNoneOfTheDeletedOnesNotesNorCurves() {
        fun cut(ch: Int) = AutomationLane(AutoTarget(AutoTarget.PAN, ch), mode = AutomationLane.SONG, songValues = listOf(1f, 0f))
        val mine = InstrumentTrack.mixerChannel(1)
        val both = Project().addTrack()!!.copy(automation = listOf(cut(mine), cut(0)), song = listOf(SongPart(0)))
        val a = GuideActions.withTrackEdit(both, both.copy(automation = listOf(cut(0))), at = 1L)
        val b = GuideActions.withTrackEdit(a, a.copy(automation = emptyList()), at = 2L)
            .let { GuideActions.note(GuideActions.note(it, "à moi", 3L, GuideTrack.inst(1)), "à la première", 4L, GuideTrack.inst(0)) }
        fun lanes(p: Project) = p.guide.history.filter { it.kind == GuideChange.LANE }
        assertEquals("control: two curves taken off", 2, lanes(b).size)
        val n = b.removeTrack(1).addTrack()!!.sanitized()
        assertEquals("the other track's curve", listOf(lanes(b).last()), lanes(n))
        assertEquals(listOf("à la première"), n.guide.notes.map { it.text })
        assertEquals(listOf(AutoTarget(AutoTarget.PAN, 0)), GuideActions.tryRevert(n, lanes(n).single().id, 5L).project.automation.map { it.target })
    }

    /** The first track deleted, a new one in its place: nothing of the old one either. */
    @Test
    fun aTrackInTheFirstOnesPlaceHasNoHistoryOfIt() {
        val p = Project()
        val b = GuideActions.withTrackEdit(p, p.addLayer(0, air, LayerRole.AIR)!!, at = 1L)
        assertEquals("control", false, b.guide.historyOf(GuideTrack.inst(0) + "/layer:0").isEmpty() && b.guide.historyOf(GuideTrack.inst(0)).isEmpty())
        val n = b.removeFirstTrack().addTrack("Lead")!!.let { it.intoFirstTrack(it.tracks.last().id) }
        assertEquals(emptyList<GuideChange>(), n.guide.history)
    }

    /** A part's mutes brought back after the first track was deleted do not silence the track in its place. */
    @Test
    fun thePartsMutesComeBackWithoutTheDeletedTrack() {
        val quiet = Project(song = listOf(SongPart(0, muted = setOf("drums", "inst:0"))))
        val b = GuideActions.withTrackEdit(quiet, quiet.copy(song = listOf(SongPart(0))), at = 1L)
        val line = b.guide.history.single().id
        assertEquals("control: both come back", setOf("drums", "inst:0"), GuideActions.tryRevert(b, line, 2L).project.song[0].muted)
        val n = b.removeFirstTrack().addTrack("Lead")!!.let { it.intoFirstTrack(it.tracks.last().id) }.sanitized()
        assertEquals(setOf("drums"), GuideActions.tryRevert(n, line, 2L).project.song[0].muted)
    }
}
