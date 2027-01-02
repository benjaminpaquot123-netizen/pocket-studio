package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Lot C18T-61: « Ma mélodie » through the song, the chosen notes' tools and the undo steps. */
class C18t61ModelTest {
    private val t = NoteClip.TICKS_PER_STEP

    // --- C18-rythme-82, C18-rythme-286: « Ma mélodie »

    private fun twoParts(): Pair<Project, Int> {
        val drums = Project().drums.toggle(0, 0)
        val song = Project(scenes = listOf(Scene("A", drums), Scene("B", drums)), song = listOf(SongPart(0), SongPart(1))).syncScenes()
        val p = SimpleMelody.add(song, null, null)!!
        return p to SimpleMelody.trackOf(p)!!
    }

    private fun take(q: Project, id: Int, scene: Int, pitch: Int) = SimpleMelody.spread(
        q.switchScene(scene).let { r -> r.withTrack(r.track(id).let { t -> t.copy(notes = t.notes.copy(notes = listOf(Note(0, 24, pitch)))) }) }.switchScene(0), id, scene)

    private fun heard(p: Project, id: Int) =
        p.song.map { part -> p.sceneView(part.sceneFor(SongPart.inst(id))).track(id).notes.notes.map { it.pitch } }

    /** « Ma mélodie » recorded in A, then another one in B: B plays its own in the song. */
    @Test
    fun aMelodyRecordedInASecondPartIsHeardInIt() {
        val (p, id) = twoParts()
        val one = take(p, id, 0, 60)
        assertEquals("the first take is heard in both parts", listOf(0, 0), one.song.map { it.sceneFor(SongPart.inst(id)) })
        assertEquals("heard in A, then in B", listOf(listOf(60), listOf(72)), heard(take(one, id, 1, 72), id))
    }

    /** A take in A again, once B has its own: B keeps it. */
    @Test
    fun aNewTakeInTheFirstPartLeavesTheSecondOnesAlone() {
        val (p, id) = twoParts()
        val both = take(take(p, id, 0, 60), id, 1, 72)
        assertEquals(listOf(listOf(64), listOf(72)), heard(take(both, id, 0, 64), id))
    }

    /** The song's melody muted: « Ma mélodie » made from it is heard, with the rest of its channel. */
    @Test
    fun myMelodyIsBornUnmutedWithTheMelodysChannel() {
        val p0 = Project().addTrack("Lead")!!
        val lead = p0.tracks.last().id
        val from = InstrumentTrack.mixerChannel(lead)
        val p = p0.copy(mixer = p0.mixer.copy(channels = p0.mixer.channels.mapIndexed { i, c -> if (i == from) c.copy(mute = true, volume = 0.5f, pan = 0.3f) else c }))
        val made = SimpleMelody.add(p, lead, null)!!
        val mine = made.mixer.channels[InstrumentTrack.mixerChannel(SimpleMelody.trackOf(made)!!)]
        assertEquals(p.mixer.channels[from].copy(mute = false), mine)
        assertTrue("the song's melody stays muted", made.mixer.channels[from].mute)
    }

    // --- C18-rythme-208: « Humaniser »

    private val chord = NoteClip(notes = listOf(60, 64, 67, 72).map { Note(4 * t, 4 * t, it) }, performance = Performance(arp = ArpMode.Up))

    /** « Humaniser » nudges the chord, it does not take it apart: the arpeggio goes on. */
    @Test
    fun aHumanisedChordStillPlaysItsArpeggio() {
        for (seed in 1..20) {
            val human = NoteEdits.humanize(chord, chord.notes.toSet(), Random(seed)).clip
            assertTrue("seed $seed: still a chord", NoteEdits.hasChords(human.notes))
            assertEquals("seed $seed: arpeggio notes", chord.performance.expand(chord).size, human.performance.expand(human).size)
        }
    }

    // --- C18-rythme-156, C18-rythme-157: « Copier », « Coller », « Dupliquer »

    @Test
    fun aBarIsCountedOnWhereItsNotesStart() {
        val ringing = setOf(Note(0, 4 * t, 60), Note(12 * t, 6 * t, 64))
        assertEquals(1, NoteEdits.toClipboard(ringing, 16 * t)!!.bars)
        assertEquals(2, NoteEdits.toClipboard(ringing + Note(16 * t, t, 60), 16 * t)!!.bars)
    }

    /** Fresh review, A: a chord held over whole bars takes all of them, only the bit left over is not a bar. */
    @Test
    fun aChordHeldOverSeveralBarsCountsThemAll() {
        val bar = 16 * NoteClip.TICKS_PER_STEP
        assertEquals(4, NoteEdits.toClipboard(setOf(Note(0, 4 * bar, 60)), bar)!!.bars)
        assertEquals(4, NoteEdits.toClipboard(setOf(Note(0, 2 * bar, 60), Note(2 * bar, 2 * bar, 62)), bar)!!.bars)
        assertEquals(2, NoteEdits.toClipboard(setOf(Note(0, 2 * bar + bar / 4, 60)), bar)!!.bars)
    }

    @Test
    fun aCopyMadeOneWithANoteThereIsNotLost() {
        val first = Note(0, 4 * t, 60)
        val clip = NoteClip(steps = 32, notes = listOf(first, Note(4 * t, 8 * t, 60)))
        val twice = NoteEdits.duplicate(clip, setOf(first))
        assertEquals(0, twice.dropped)
        assertEquals("the note there is chosen", setOf(Note(4 * t, 8 * t, 60)), twice.selection)
        assertEquals(0, NoteEdits.paste(clip, listOf(first), 4 * t).dropped)
    }

    @Test
    fun aCopyPastTheLoopsEndIsStillLost() {
        val last = Note(28 * t, 4 * t, 60)
        assertEquals(1, NoteEdits.duplicate(NoteClip(steps = 32, notes = listOf(last)), setOf(last)).dropped)
        assertEquals(1, NoteEdits.paste(NoteClip(steps = 32), listOf(last), 4 * t).dropped)
    }

    /** A track full of notes: a copy onto a note there takes no place, one beside it finds none. */
    @Test
    fun aFullTrackLosesOnlyTheCopiesThatNeedAPlace() {
        val full = NoteClip(steps = NoteClip.MAX_STEPS, notes = (0 until NoteClip.MAX_NOTES).map { Note(it / 100 * t, t, it % 100) }).sanitized()
        assertEquals(0, full.room)
        val onto = NoteEdits.paste(full, listOf(Note(0, t, 5), Note(0, t, 120)), 0)
        assertEquals(1, onto.dropped)
        assertEquals(full.notes, onto.clip.notes)
        assertEquals(setOf(Note(0, t, 5)), onto.selection)
    }

    // --- C18-rythme-158, C18-rythme-445: undo steps

    /** What each touch on ↶ gives, from [h] back to its start. */
    private fun undone(h: History<String>): List<String> = generateSequence { h.undo() }.toList()

    @Test
    fun twoKnobsTurnedTogetherAreOneGesture() {
        val h = History("")
        for (i in 1..5) { h.push("a$i b${i - 1}", "a", i * 20L); h.push("a$i b$i", "b", i * 20L + 5) }
        assertTrue("${h.undoDepth} steps", h.undoDepth <= 2)
        assertEquals("", undone(h).last())
    }

    /** The first move of a knob makes its curve (a step without a key), then each one moves both. */
    @Test
    fun aKnobThatMakesItsCurveIsOneGesture() {
        val h = History("")
        h.push("1", "pan", 0); h.push("1 curve", null, 1); h.push("1 curve 1", "auto", 2)
        for (i in 2..5) { h.push("$i curve ${i - 1}", "pan", i * 20L); h.push("$i curve $i", "auto", i * 20L + 1) }
        assertTrue("${h.undoDepth} steps", h.undoDepth <= 2)
        assertEquals("", undone(h).last())
    }

    /** Fresh review, C: both knobs make their curve, the second one well after the first; two steps still. */
    @Test
    fun twoKnobsThatMakeTheirCurvesAreOneGesture() {
        val h = History("0")
        val turns = listOf("a", null, "auto-0", "b", null, "auto-1", "a", "auto-0", "b", "auto-1", "a", "auto-0")
        turns.forEachIndexed { i, key -> h.push("v$i", key, 1000L + i * 20) }
        assertEquals(listOf("v0", "0"), undone(h))

        val late = History("0")
        val lateTurns = listOf("a", null, "auto-0", "a", "auto-0", "b", null, "auto-1", "a", "auto-0", "b", "auto-1")
        lateTurns.forEachIndexed { i, key -> late.push("v$i", key, 1000L + i * 20) }
        assertEquals(listOf("v0", "0"), undone(late))
    }

    /** The same with curves already there: no step without a key, and two steps at most. */
    @Test
    fun twoKnobsWithTheirCurvesThereAreOneGesture() {
        val h = History("0")
        val turns = listOf("a", "auto-0", "b", "auto-1", "a", "auto-0", "b", "auto-1")
        turns.forEachIndexed { i, key -> h.push("v$i", key, 1000L + i * 20) }
        assertEquals(listOf("v0", "0"), undone(h))
    }

    /** A button touched in the middle of two knobs' gesture is never folded with what came before it or after it. */
    @Test
    fun control_aTouchDuringTwoKnobsKeepsItsOwnStep() {
        val h = History("0")
        listOf("a", "b", "a", "b", null, "a", "b", "a").forEachIndexed { i, key -> h.push("v$i", key, 1000L + i * 20) }
        val steps = undone(h)
        assertTrue(steps.toString(), "v4" in steps && "v3" in steps)
    }

    /** One knob then the other: two gestures, two steps. */
    @Test
    fun control_oneKnobThenTheOtherAreTwoSteps() {
        val h = History("")
        h.push("a1", "a", 0); h.push("a2", "a", 20); h.push("a2 b1", "b", 40); h.push("a2 b2", "b", 60)
        assertEquals(listOf("a2", ""), undone(h))
    }

    /** A button touched (no key) while a knob is held: its own step. */
    @Test
    fun control_aTouchDuringADragKeepsItsOwnStep() {
        val h = History("")
        h.push("a1", "a", 0); h.push("a1 mute", null, 20); h.push("a2 mute", "a", 40); h.push("a3 mute", "a", 60)
        assertEquals(listOf("a1 mute", "a1", ""), undone(h))
    }

    /** Past the window the same two knobs are another gesture. */
    @Test
    fun control_aLaterGestureIsAnotherStep() {
        val h = History("")
        h.push("a1", "a", 0); h.push("a1 b1", "b", 20); h.push("a2 b1", "a", 2_000)
        assertEquals(listOf("a1 b1", "a1", ""), undone(h))
    }

    /** A step that says what it was (a tag) is never folded into a gesture. */
    @Test
    fun control_aTaggedStepIsKept() {
        val h = History("")
        h.push("1", "a", 0); h.push("1 moved", null, 1, tag = "move"); h.push("1 moved 1", "b", 2); h.push("2 moved 1", "a", 3)
        h.undo(); h.undo(); h.undo()
        assertEquals("move", h.lastTag)
        assertEquals("1", h.current)
    }
}
