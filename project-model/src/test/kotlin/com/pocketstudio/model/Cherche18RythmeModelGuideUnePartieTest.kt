package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideSignatures
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** CHERCHE-18, zone « rythme »: the notes of a song made of one part rewritten, the Guide's measures still « up to date ». Red on the frozen code. */
class Cherche18RythmeModelGuideUnePartieTest {
    private val line = NoteClip(steps = 16, notes = listOf(Note(0, 24, 36)))

    /** One part, twice in the song: a kick, a second track and the 303. */
    private fun one(): Project = Project(name = "G", drums = DrumPattern().toggle(0, 0), tracks = listOf(InstrumentTrack(id = 1, name = "Lead")), song = listOf(SongPart(0, 2))).sanitized()

    private fun two(): Project = one().let { it.copy(scenes = listOf(Scene("A", it.drums), Scene("B", it.drums)), scene = 0) }.sanitized()

    private fun heardAgain(p: Project, edit: (Project) -> Project) {
        val q = edit(p).sanitized()
        assertNotEquals("the song has other notes", p, q)
        assertNotEquals("the Guide must listen again", GuideSignatures.sound(p), GuideSignatures.sound(q))
    }

    private val beat = { p: Project -> p.copy(drums = p.drums.toggle(2, 4).toggle(2, 12)) }

    @Test
    fun anotherBeatIsListenedToAgain() = heardAgain(one(), beat)

    @Test
    fun anotherMelodyIsListenedToAgain() = heardAgain(one()) { it.withTrack(it.track(0).copy(notes = line)) }

    @Test
    fun anAddedTracksNotesAreListenedToAgain() = heardAgain(one()) { it.withTrack(it.track(1).copy(notes = line)) }

    @Test
    fun another303LineIsListenedToAgain() =
        heardAgain(one()) { it.copy(acid = it.acid.copy(steps = it.acid.steps.mapIndexed { i, s -> if (i == 0) s.copy(gate = true) else s })) }

    @Test
    fun control_withTwoPartsTheBeatIsListenedToAgain() = heardAgain(two(), beat)
}
