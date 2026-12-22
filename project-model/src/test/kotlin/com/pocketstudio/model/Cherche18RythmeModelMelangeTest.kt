package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: the part sheet's gestures on a part whose tracks play other scenes, on a remix passage, on a part without drums. */
class Cherche18RythmeModelMelangeTest {
    private val kick = 0
    private val snare = 1

    // --- « Fill à la fin » on a passage of the song's stems laid in a scene's cell.

    private fun passageAt(key: String): Int {
        val p = Project(
            drums = DrumPattern().toggle(kick, 0),
            remix = Remix(setId = "s", name = "Chanson", songBpm = 120.0, seconds = 60.0, cells = listOf(RemixCell(0, "v.wav", "Voix", bars = 4, bpm = 120.0))),
            song = listOf(SongPart(0, 8)),
        ).sanitized()
        val q = p.fillAtEnd(0).sanitized()
        assertEquals("the part is cut in two", 2, q.song.size)
        return q.song[1].fromBars(key)
    }

    @Test
    fun control_underAFillTheInstrumentGoesOn() = assertEquals(7, passageAt(SongPart.inst(0)))

    @Test
    fun underAFillThePassageOfTheSongGoesOn() = assertEquals("the fill's bar plays the passage from its bar", 7, passageAt(SongPart.REMIX))

    // --- « Énergie » 4 then 3 on a part whose drums were chosen.

    private fun twoDrums(): Project {
        val p = Project(drums = DrumPattern().toggle(kick, 0)).sanitized().copySceneTo(1).editScene(1) { it.copy(drums = DrumPattern().toggle(snare, 4)) }
        return p.copy(song = listOf(SongPart(0, 4))).sanitized()
    }

    private fun energyAndBack(play: Map<String, Int>): Int =
        twoDrums().let { it.copy(song = listOf(it.song[0].copy(play = play))) }.withPartEnergy(0, 4).withPartEnergy(0, 3).song[0].sceneFor(SongPart.DRUMS)

    @Test
    fun control_energyFourThenThreeGivesThePartsOwnDrumsBack() = assertEquals(0, energyAndBack(emptyMap()))

    @Test
    fun energyFourThenThreeGivesTheChosenDrumsBack() = assertEquals(1, energyAndBack(mapOf(SongPart.DRUMS to 1)))

    // --- « Accords du morceau » and the scenes heard only through a Live take.

    private fun chordsMoved(song: List<SongPart>): Boolean {
        val chord = NoteClip(notes = listOf(60, 64, 67).map { Note(0, 96, it) })
        var p = Project(harmony = Harmony(root = 0, scale = Scale.Major)).sanitized().addTrack("Nappe")!!
        p = p.withTrack(p.track(1).copy(notes = chord, followChords = true)).sanitized().copySceneTo(1)
        val before = p.copy(song = song).sanitized()
        val after = ChordTrack.withProgression(before, Progression.Sad)
        assertNotEquals("the part's own scene moves", before.allScenes[0].trackNotes[1], after.allScenes[0].trackNotes[1])
        return before.allScenes[1].trackNotes[1] != after.allScenes[1].trackNotes[1]
    }

    @Test
    fun control_theChordsMoveTheScenesOfEveryPart() = assertTrue(chordsMoved(listOf(SongPart(0), SongPart(1))))

    @Test
    fun theChordsMoveASceneHeardThroughATake() =
        assertTrue("the track heard in the song keeps its old chords", chordsMoved(listOf(SongPart(0, play = mapOf(SongPart.inst(1) to 1)))))

    // --- « Fill à la fin » on a part whose drums are silent.

    private fun fillHeard(muted: Set<String>): Boolean {
        val p = twoDrums().let { it.copy(song = listOf(SongPart(0, 4, muted))) }.sanitized()
        val q = p.fillAtEnd(0)
        return q == p || q.song.last().plays(SongPart.DRUMS)
    }

    @Test
    fun control_aFillIsHeard() = assertTrue(fillHeard(emptySet()))

    @Test
    fun aFillOnAPartWithoutDrumsIsHeardOrRefused() = assertTrue("the part was cut, no fill is heard", fillHeard(setOf(SongPart.DRUMS)))

    // --- « Break » and « Ajouter une fin » after a part mixed by a Live take.

    private fun mixed(play: Map<String, Int>): Project {
        var p = Project().sanitized().addTrack("Nappe")!!
        p = p.withTrack(p.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 96, 72))))).copy(drums = DrumPattern().toggle(snare, 4)).sanitized().copySceneTo(1)
        p = p.editScene(0) { Scene() }
        return p.copy(song = listOf(if (play.isEmpty()) SongPart(1, 4) else SongPart(0, 4, play = play))).sanitized()
    }

    private val take = mapOf(SongPart.DRUMS to 1, SongPart.inst(1) to 1)

    @Test
    fun control_theBreakAndTheEndingOfAPlainPartAreHeard() {
        val p = mixed(emptyMap())
        assertTrue(p.breakAfter(0).let { it.partHeard(it.song[1]) })
        assertTrue(p.withEnding().let { it.partHeard(it.song[1]) })
        assertTrue("the mixed part is heard", mixed(take).let { it.partHeard(it.song[0]) })
    }

    @Test
    fun theBreakAfterATakeIsHeard() = assertTrue("a silent break", mixed(take).breakAfter(0).let { it.partHeard(it.song[1]) })

    @Test
    fun theEndingAfterATakeIsHeard() = assertTrue("a silent ending", mixed(take).withEnding().let { it.partHeard(it.song[1]) })

    // --- « Ajouter un Couplet »: the drums and the basses only.

    private fun coupletMelody(track: Int): List<Note> {
        val melody = NoteClip(notes = listOf(Note(0, 24, 76), Note(48, 24, 79)))
        var p = Project(drums = DrumPattern().toggle(kick, 0)).sanitized().addTrack("Basse")!!.addTrack("Lead")!!
        p = p.withTrack(p.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 24, 36)))))
        p = p.withTrack(p.track(track).copy(notes = melody)).sanitized().renameScene(0, "Drop")
        val q = p.copy(song = listOf(SongPart(0, 4))).sanitized().withCouplet()
        val s = q.allScenes[q.song.last().scene]
        assertEquals(PartIntents.COUPLET_LABEL, s.label)
        return if (track == 0) s.synthNotes.notes else s.trackNotes[track]!!.notes
    }

    @Test
    fun control_theCoupletDropsAnAddedTracksMelody() = assertEquals(emptyList<Note>(), coupletMelody(2))

    @Test
    fun theCoupletDropsTheFirstTracksMelody() = assertEquals(emptyList<Note>(), coupletMelody(0))

    // --- « Break » after a part of kick and bass alone.

    private fun bassOnly(): Project {
        val p = Project(drums = DrumPattern().toggle(kick, 0)).sanitized().addTrack("Basse")!!
        return p.withTrack(p.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 24, 36))))).copy(song = listOf(SongPart(0, 4))).sanitized()
    }

    @Test
    fun control_theEndingOfKickAndBassAloneIsHeard() = assertTrue(bassOnly().withEnding().let { it.partHeard(it.song[1]) })

    @Test
    fun theBreakAfterKickAndBassAloneIsHeard() = assertTrue("four silent bars", bassOnly().breakAfter(0).let { it.partHeard(it.song[1]) })
}
