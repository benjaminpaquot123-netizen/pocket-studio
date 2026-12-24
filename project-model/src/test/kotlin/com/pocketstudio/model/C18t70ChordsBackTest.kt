package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot C18T-70: new chords applied several times, then the first ones again, give the first notes back (C18-rythme-411,
 * 418, 419); the 303 of a part not shown follows them from its real root (AIL-10). Each has its witness `control_…`.
 */
class C18t70ChordsBackTest {
    private val bar = 16 * NoteClip.TICKS_PER_STEP

    /** A bass of [bars] bars on Do, one note a bar, following the chords. */
    private fun bass(bars: Int, pitch: Int) = Project(
        harmony = Harmony(0, Scale.Major), synthFollowChords = true,
        synthNotes = NoteClip(steps = 16 * bars, notes = List(bars) { Note(it * bar, bar, pitch) }).sanitized(),
    ).sanitized()

    private fun pitches(p: Project) = p.synthNotes.notes.sortedBy { it.start }.map { it.pitch }

    private fun Project.with(vararg progressions: Progression) = progressions.fold(this) { p, g -> ChordTrack.withProgression(p, g) }

    private fun Project.on(vararg degrees: Int) = degrees.fold(this) { p, d -> ChordTrack.withChords(p, 0, listOf(d)).sanitized() }

    // C18-rythme-411.

    @Test
    fun theFirstChordsAgainGiveTheFirstNotesAgain() {
        val first = bass(4, 36).with(Progression.Pop)
        val again = first.with(Progression.Jazz, Progression.Sad, Progression.Pop)
        assertEquals("the same chords are shown", first.allScenes[0].chords, again.allScenes[0].chords)
        assertEquals("but not the same notes", pitches(first), pitches(again))
    }

    @Test
    fun control_thereAndBackIsRight() {
        val first = bass(4, 36).with(Progression.Pop)
        assertEquals(pitches(first), pitches(first.with(Progression.Sad, Progression.Pop)))
    }

    @Test
    fun goingRoundTheChordsDoesNotSinkTheBass() {
        var p = bass(1, 60)
        repeat(4) { for (degree in listOf(4, 1, 0)) p = ChordTrack.withChords(p, 0, listOf(degree)) }
        assertEquals("Do again, four rounds later", listOf(60), pitches(p))
    }

    private fun song(id: String): Project {
        val style = StarterWizard.style(id)!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }

    /** Every track, the 303 and the 808's pad of the assistant's song, in every part. */
    private fun assistantComesBack(id: String) {
        val p = song(id).with(Progression.Pop)
        val q = p.with(Progression.Jazz, Progression.Sad, Progression.Pop)
        for (i in p.allScenes.indices) {
            val (a, b) = p.allScenes[i] to q.allScenes[i]
            assertEquals("scene $i, first track", a.synthNotes.notes, b.synthNotes.notes)
            for (t in p.tracks) assertEquals("scene $i, ${t.name}", a.trackNotes[t.id]?.notes, b.trackNotes[t.id]?.notes)
            assertEquals("scene $i, 303", a.acid.steps, b.acid.steps)
            assertEquals("scene $i, 808", a.drums.lanes[StudioDrums.LANE_808].hits, b.drums.lanes[StudioDrums.LANE_808].hits)
        }
    }

    @Test
    fun theAssistantsSongComesBackToo() = assistantComesBack("house")

    /** The trap's bass is on the 808's pad. */
    @Test
    fun the808OfThePadComesBackToo() {
        assertTrue("control: its bass is the pad's", ChordTrack.follows808(song("trap")))
        assistantComesBack("trap")
    }

    /** Written over in between, a line is a new start: what was changed by hand is never undone by the chords. */
    @Test
    fun aNoteChangedByHandIsKeptByTheNextChords() {
        val moved = bass(4, 36).with(Progression.Pop, Progression.Jazz)
        val notes = moved.synthNotes.notes
        val byHand = moved.copy(synthNotes = moved.synthNotes.copy(notes = notes.map { it.copy(pitch = it.pitch + 12) })).sanitized()
        assertEquals("an octave up stays an octave up", pitches(moved.with(Progression.Sad)).map { Math.floorMod(it, 12) }, pitches(byHand.with(Progression.Sad)).map { Math.floorMod(it, 12) })
        assertTrue("never back down", pitches(byHand.with(Progression.Sad)).zip(pitches(byHand)).all { (a, b) -> Math.abs(a - b) <= 6 })
    }

    /** The same chords twice are no edit, and the memory goes through the file. */
    @Test
    fun theMemoryIsStableAndSaved() {
        val p = bass(4, 36).with(Progression.Pop, Progression.Jazz)
        assertEquals("applied twice", p, p.with(Progression.Jazz))
        val file = ProjectJson.decode(ProjectJson.encode(p))
        assertEquals("closed and opened again", pitches(bass(4, 36).with(Progression.Pop)), pitches(file.with(Progression.Sad, Progression.Pop)))
    }

    /** A loop written out over its part keeps the part's length when the first chords come back. */
    @Test
    fun aLoopWrittenOutKeepsTheLengthOfItsPart() {
        val p = bass(1, 36).copy(drums = DrumPattern(steps = 64).toggle(0, 0)).sanitized()
        val moved = ChordTrack.withChords(p, 0, listOf(0, 4, 5, 3))
        val back = ChordTrack.withChords(moved, 0, listOf(0))
        assertEquals(64, back.sceneSteps(0))
        // The drums emptied in between: the written-out bass alone makes the part four bars long, and still does after.
        val alone = moved.copy(drums = DrumPattern()).sanitized()
        assertEquals(64, alone.sceneSteps(0))
        val aloneBack = ChordTrack.withChords(alone, 0, listOf(0))
        assertEquals(64, aloneBack.sceneSteps(0))
        assertEquals("Do at each bar, alone too", List(4) { 36 }, pitches(aloneBack))
        assertEquals("Do at each bar", setOf(36), pitches(back).toSet())
    }

    // C18-rythme-418.

    /** A 303 line on its root; the steps in [low] put « Octave plus bas ». */
    private fun acid(low: Boolean) = Project(
        harmony = Harmony(0, Scale.Major), acidFollowChords = true,
        acid = AcidPattern(length = 16, steps = List(AcidPattern.MAX_STEPS) { i ->
            if (i < 16) AcidStep(gate = true, note = 0, octave = if (low && i % 2 == 1) -1 else 0) else AcidStep()
        }).sanitized(),
    ).sanitized().on(0)

    private fun acidThereAndBack(p: Project) {
        val moved = p.on(4)
        assertNotEquals("the 303 follows the chord", p.acid.steps, moved.acid.steps)
        val back = moved.on(0)
        assertEquals("the same chord is shown", p.allScenes[0].chords, back.allScenes[0].chords)
        assertEquals("the same line", p.acid.steps, back.acid.steps)
    }

    @Test
    fun the303sLowStepsComeBackLow() = acidThereAndBack(acid(low = true))

    @Test
    fun control_aFlat303LineComesBack() = acidThereAndBack(acid(low = false))

    // C18-rythme-419.

    private fun noteThereAndBack(scale: Scale, pitch: Int, degree: Int, vararg with: Int) {
        val p = Project(
            harmony = Harmony(0, scale), synthFollowChords = true,
            synthNotes = NoteClip(steps = 16, notes = (listOf(pitch) + with.toList()).sorted().map { Note(0, bar, it) }),
        ).sanitized().on(0)
        val moved = p.on(degree)
        assertNotEquals("the track follows the chord", p.synthNotes.notes, moved.synthNotes.notes)
        val back = moved.on(0)
        assertEquals("the same chord is shown", p.allScenes[0].chords, back.allScenes[0].chords)
        assertEquals("the same notes", p.synthNotes.notes, back.synthNotes.notes)
    }

    /** Fa#, the blue note of Do Blues, a note of the scale the app itself lights on the keys. */
    @Test
    fun theBlueNoteComesBack() = noteThereAndBack(Scale.Blues, 66, 5)

    @Test
    fun aPassingNoteComesBack() = noteThereAndBack(Scale.Major, 61, 2)

    @Test
    fun control_aNoteOfTheKeyComesBack() {
        noteThereAndBack(Scale.Blues, 60, 5)
        noteThereAndBack(Scale.Major, 60, 2)
    }

    // AIL-10.

    private fun acidAfterChords(root: Int, shown: Int): List<AcidStep> {
        val line = AcidPattern(length = 16, steps = List(AcidPattern.MAX_STEPS) { i -> AcidStep(note = listOf(0, 2, 3, 5, 7, 8, 10, 12)[i % 8], gate = i < 16) })
        val a = Scene("A", drums = DrumPattern().toggle(0, 0), acid = line)
        val b = Scene("B", drums = DrumPattern().toggle(1, 4), acid = line, chords = listOf(0))
        val p = Project(scenes = listOf(a, b), scene = 0, drums = a.drums, acid = line).sanitized()
        val moved = p.copy(acid = p.acid.copy(root = root)).sanitized().let { if (shown == 0) it else it.switchScene(shown) }
        return ChordTrack.withChordsOf(moved, mapOf(1 to listOf(3)), setOf(ChordTrack.ACID)).sceneView(1).acid.steps.take(16)
    }

    @Test
    fun theAcidOfAPartNotShownFollowsTheChordsFromItsRealRoot() = assertEquals(acidAfterChords(45, shown = 1), acidAfterChords(45, shown = 0))

    @Test
    fun control_withTheRootOfTheStartBothAreTheSame() = Project().acid.root.let { assertEquals(acidAfterChords(it, shown = 1), acidAfterChords(it, shown = 0)) }
}
