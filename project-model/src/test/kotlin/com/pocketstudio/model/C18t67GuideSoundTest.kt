package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideAnalyzer
import com.pocketstudio.model.guide.GuideStart
import com.pocketstudio.model.guide.GuideStatus
import org.junit.Assert.assertEquals
import org.junit.Test

/** C18T-67 (C18-rythme-414): « Change un son » is ticked by the first track's sound too, and only by a change. */
class C18t67GuideSoundTest {
    private fun begun(id: String): Project {
        val style = StarterWizard.style(id)!!
        val made = StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
        return GuideStart.begin(made, GuideStart.FIRST)
    }

    private fun SynthPatch.moved() = with(0, (get(0) + 0.3f) % 1f)
    private fun Project.firstMoved() = withTrack(track(0).copy(synth = track(0).synth.moved()))
    private fun soundCard(p: Project) = GuideAnalyzer.analyze(p).status("start.sound")!!.status

    /** [p] as a song begun before the first track had its own mark. */
    private fun older(p: Project) = p.copy(guide = p.guide.copy(startMarks = p.guide.startMarks.filterKeys { it in setOf(GuideStart.SOUND, GuideStart.NOTES, GuideStart.ARRANGE) }))

    @Test
    fun changingTheFirstTracksSoundTicksTheCard() {
        val p = begun("house")
        assertEquals(GuideStatus.TODO, soundCard(p))
        assertEquals(GuideStatus.DONE_ELSEWHERE, soundCard(p.firstMoved()))
    }

    /** The assistant puts the melody itself on the first track in jersey club. */
    @Test
    fun changingTheMelodyOfAJerseyClubSongTicksTheCard() {
        val p = begun("jersey_club")
        assertEquals("Lead", p.track(0).name)
        assertEquals(GuideStatus.DONE_ELSEWHERE, soundCard(p.firstMoved()))
    }

    @Test
    fun control_changingAnAddedTracksSoundTicksIt() {
        val p = begun("house")
        val t = p.tracks.last()
        assertEquals(GuideStatus.DONE_ELSEWHERE, soundCard(p.withTrack(t.copy(synth = t.synth.moved()))))
        assertEquals(GuideStatus.DONE_ELSEWHERE, soundCard(older(p).withTrack(t.copy(synth = t.synth.moved()))))
    }

    @Test
    fun control_aSongAlreadyBegunIsNotTickedByItself() {
        for (id in listOf("house", "jersey_club")) {
            assertEquals(id, GuideStatus.TODO, soundCard(older(begun(id)).sanitized()))
            assertEquals(id, GuideStatus.TODO, soundCard(older(begun(id).firstMoved()).sanitized()))
        }
    }

    /** Notes, a name or a colour are not a sound; deleting the track is not choosing one. */
    @Test
    fun control_whatIsNotASoundDoesNotTick() {
        val p = begun("jersey_club")
        val t = p.track(0)
        assertEquals(GuideStatus.TODO, soundCard(p.withTrack(t.copy(name = "Autre", color = 3, notes = NoteClip(16, listOf(Note(0, 24, 60)))))))
        assertEquals(GuideStatus.TODO, soundCard(p.removeFirstTrack().sanitized()))
    }

    @Test
    fun control_theMarksSurviveSaving() {
        val p = begun("house")
        assertEquals(p.guide.startMarks, p.sanitized().guide.startMarks)
    }
}
