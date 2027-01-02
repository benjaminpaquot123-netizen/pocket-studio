package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot C18T-70: a track added changes no part's length (C18-rythme-139); a repeated part cut in two sounds the same
 * (C18-rythme-164); a 303 slide into an empty step stops at half its step (C18-rythme-347). Witnesses: `control_…`.
 */
class C18t70LengthsTest {
    private fun drums(steps: Int) = DrumPattern(steps = steps).toggle(0, 0)

    // C18-rythme-139.

    /** A: 8 bars, with a melody. B: 1 bar of drums. */
    private fun longThenShort(): Project {
        val a = Scene("A", drums = drums(16), synthNotes = NoteClip(steps = 128, notes = listOf(Note(0, 96, 60))))
        val b = Scene("B", drums = drums(16))
        return Project(drums = a.drums, synthNotes = a.synthNotes, scenes = listOf(a, b), song = listOf(SongPart(0), SongPart(1))).sanitized()
    }

    @Test
    fun control_aShortPartStaysShortWhenLookedAt() {
        val p = longThenShort()
        assertEquals(16, p.sceneSteps(1))
        assertEquals(16, p.switchScene(1).sceneSteps(1))
    }

    @Test
    fun aShortPartStaysShortOnceATrackWasAddedOnALongOne() {
        val p = longThenShort().addTrack("Lead")!!.sanitized()
        assertEquals("added: B is still one bar", 16, p.sceneSteps(1))
        assertEquals("looked at: B is still one bar", 16, p.switchScene(1).sceneSteps(1))
        assertEquals("A is still eight bars", 128, p.switchScene(1).switchScene(0).sceneSteps(0))
    }

    @Test
    fun myMelodyAddedOnALongPartLeavesTheShortOneShort() {
        val p = SimpleMelody.add(longThenShort(), null, null)!!.sanitized()
        assertEquals(listOf(128, 16), listOf(p.sceneSteps(0), p.sceneSteps(1)))
        assertEquals(16, p.switchScene(1).sceneSteps(1))
    }

    /** Two parts of one bar in 3/4, a track of one bar on the first, then « Ma mélodie » with its sound: the second part has no notes of that track. */
    @Test
    fun myMelodyLikeATrackAddedInThreeFourLeavesTheOtherPartAsLong() {
        val a = Scene("A", drums = drums(12), synthNotes = NoteClip(steps = 12, notes = listOf(Note(0, 24, 60))), acid = AcidPattern(length = 12))
        val b = Scene("B", drums = drums(12), synthNotes = NoteClip(steps = 12), acid = AcidPattern(length = 12))
        val start = Project(beatsPerBar = 3, drums = a.drums, synthNotes = a.synthNotes, acid = a.acid, scenes = listOf(a, b), song = listOf(SongPart(0), SongPart(1))).sanitized()
        // Tracks.kt gives the first track added 16 steps, in 3/4 too (outside this lot): written here at one bar.
        val p = start.addTrack("Lead")!!.let { it.withTrack(it.tracks.last().copy(notes = NoteClip(steps = 12))) }.sanitized()
        assertEquals("control: the track is there", listOf(12, 12), listOf(p.sceneSteps(0), p.sceneSteps(1)))
        val mine = SimpleMelody.add(p, p.tracks.last().id, null)!!.sanitized()
        assertEquals("« Ma mélodie »", listOf(12, 12), listOf(mine.sceneSteps(0), mine.sceneSteps(1)))
        assertEquals("looked at", 12, mine.switchScene(1).sceneSteps(1))
    }

    /** The same as the first track added, in 3/4 and 2/4, with one part or two: the part shown stays one bar too. */
    @Test
    fun myMelodyAsTheFirstTrackLeavesABarOfThreeFourAsLong() {
        for (beats in listOf(3, 2)) for (parts in 1..2) {
            val bar = beats * 4
            val a = Scene("A", drums = drums(bar), synthNotes = NoteClip(steps = bar, notes = listOf(Note(0, 24, 60))), acid = AcidPattern(length = bar))
            val p = Project(beatsPerBar = beats, drums = a.drums, synthNotes = a.synthNotes, acid = a.acid, scenes = if (parts == 1) emptyList() else List(parts) { a }).sanitized()
            val was = p.allScenes.indices.map { p.sceneSteps(it) }
            val mine = SimpleMelody.add(p, null, null)!!.sanitized()
            assertEquals("$beats/4, $parts part(s)", was, mine.allScenes.indices.map { mine.sceneSteps(it) })
        }
    }

    @Test
    fun aTrackPlayingAShortPartWithoutNotesThereIsAsShort() {
        val p = longThenShort().addTrack("Lead")!!.sanitized()
        val id = p.tracks.last().id
        assertEquals(16, p.partView(SongPart(0, play = mapOf(SongPart.inst(id) to 1))).track(id).notes.steps)
    }

    /** A far slot only tapped, in 3/4 too, still goes when it is left. */
    @Test
    fun aSlotOnlyTappedStillGoes() {
        for (beats in listOf(4, 3)) {
            val p = longThenShort().withBeatsPerBar(beats).addTrack("Lead")!!.sanitized()
            assertEquals("$beats/4", 2, p.switchScene(5).switchScene(0).allScenes.size)
        }
    }

    // C18-rythme-164.

    private val voice = SongPart.audio(0)

    private fun song(repeats: Int) = Project(tempoBpm = 120.0, song = listOf(SongPart(0, repeats = repeats))).sanitized()

    private fun Project.withVoice(clip: AudioClip): Project =
        addAudioTrack()!!.let { p -> p.copy(audioTracks = p.audioTracks.map { it.copy(clip = clip) }) }

    private val take = AudioClip("v.wav", "Prise", seconds = 4.0, scene = 0, once = true)

    @Test
    fun control_aPartWithItsOwnLengthCarriesOnWhenCut() {
        val p = song(8).withVoice(take).let { it.copy(song = listOf(SongPart(0, bars = 4))) }.splitSongPart(0, 2)
        assertEquals(2, p.song[1].fromBars(voice))
    }

    @Test
    fun aRepeatedPartCutInTwoDoesNotSingAgain() {
        val p = song(4).withVoice(take).splitSongPart(0, 2)
        assertTrue("control: heard after the cut", p.audioPlays(0, p.song[1]))
        assertEquals(listOf(2, 2), p.song.map { it.repeats })
        assertEquals("the voice's place at the cut", 2, p.song[1].fromBars(voice))
        assertEquals("cut again", 3, p.splitSongPart(1, 1).song[2].fromBars(voice))
    }

    /** A sound that loops over four bars above a part of one. */
    @Test
    fun aLongLoopCarriesOnOnlyWhereItIsNotAtItsStart() {
        val loop = AudioClip("v.wav", "Boucle", seconds = 8.0, loopSteps = 64, scene = 0)
        fun cutAt(bar: Int) = song(8).withVoice(loop).splitSongPart(0, bar).song[1]
        assertEquals(2, cutAt(2).fromBars(voice))
        assertEquals("back at its start: nothing to carry", emptyMap<String, Int>(), cutAt(4).from)
    }

    /** Three bars of melody in a part of four bars: every other track starts over at the cut. */
    @Test
    fun aMelodyThatIsNotAtItsStartCarriesOn() {
        val p = Project(
            drums = drums(64), synthNotes = NoteClip(steps = 48, notes = listOf(Note(0, 24, 60))), song = listOf(SongPart(0, repeats = 4)),
        ).sanitized().splitSongPart(0, 4)
        assertEquals(mapOf(SongPart.inst(0) to 4), p.song[1].from)
    }

    // C18-rythme-347.

    private fun acid(gates: Set<Int>, slides: Set<Int>) =
        AcidPattern(length = 16, steps = List(AcidPattern.MAX_STEPS) { i -> AcidStep(gate = i in gates, slide = i in slides, note = if (i == 1) 5 else 0) })

    /** The lengths of the 303's notes in the exported MIDI file, in ticks (24 a step). */
    private fun lengths(a: AcidPattern) =
        MidiFile.read(MidiFile.export(Project(acid = a).sanitized())).notes.filter { it.channel == 1 }.sortedBy { it.start }.map { it.length }

    @Test
    fun aSlideIntoAnEmptyStepStopsInTheFileWhereItIsHeardToStop() =
        assertEquals("a note without slide", listOf(12), lengths(acid(setOf(0), setOf(0))))

    @Test
    fun theGhostOfASlideIntoAnEmptyStepIsHalfAStep() =
        assertEquals(listOf(12), NoteClip.ghostsOf(acid(setOf(0), setOf(0)), 16).map { it.length })

    @Test
    fun theClipDrawsNoSlideIntoAnEmptyStep() =
        assertEquals(listOf(1), acidPreview(acid(setOf(0), setOf(0))).marks.map { it.length })

    /** The last step slides into the first one of the next turn, as heard. */
    @Test
    fun control_theLastStepSlidesIntoTheFirst() =
        assertEquals(listOf(12, 24), NoteClip.ghostsOf(acid(setOf(0, 15), setOf(15)), 16).map { it.length })

    @Test
    fun control_aNoteWithoutSlideLastsHalfAStep() =
        assertEquals(listOf(12), lengths(acid(setOf(0), emptySet())))

    @Test
    fun control_aSlideIntoANoteOverlapsIt() {
        assertEquals(30, lengths(acid(setOf(0, 1), setOf(0))).first())
        assertEquals(listOf(2, 1), acidPreview(acid(setOf(0, 1), setOf(0))).marks.map { it.length })
    }
}
