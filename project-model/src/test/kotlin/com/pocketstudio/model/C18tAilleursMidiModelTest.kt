package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18T-AILLEURS: what « Importer des notes » makes of a .mid file. A red test states what the user should see; each has its witness `control…`. */
class C18tAilleursMidiModelTest {
    private val step = NoteClip.TICKS_PER_STEP
    private val drums = MidiFile.DRUM_CHANNEL

    private fun hit(tick: Int, pitch: Int = 36) = MidiNote(drums, pitch, tick, 6, 100)
    private fun import(vararg notes: MidiNote, into: Project = Project()) = MidiFile.importInto(into, MidiFile.Content(notes.toList(), 120.0))
    private fun back(p: Project) = MidiFile.importInto(Project(), MidiFile.read(MidiFile.export(p, song = false)))
    private fun Project.kick() = drums.lanes[0].hits.keys.sorted()

    // 58a: a roll of two hits inside one step.
    @Test fun aRollInOneStepDoesNotAddAHitOnTheNextStep() =
        assertEquals(listOf(0), back(Project(drums = DrumPattern().toggle(0, 0).let { d -> d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == 0) l.copy(hits = mapOf(0 to Hit(1f, repeats = 2))) else l }) })).kick())

    @Test fun controlAPlainHitComesBackAlone() = assertEquals(listOf(0), back(Project(drums = DrumPattern().toggle(0, 0))).kick())

    // 58b: a swung beat written then read again.
    private fun swungBack(swing: Double) = back(Project(swing = swing, drums = DrumPattern().toggle(0, 0).toggle(0, 3).toggle(0, 8))).kick()

    @Test fun aSwungBeatComesBackOnItsOwnSteps() = assertEquals(listOf(0, 3, 8), swungBack(0.6))

    @Test fun controlAStraightBeatComesBackOnItsOwnSteps() = assertEquals(listOf(0, 3, 8), swungBack(0.0))

    @Test fun controlALightlySwungBeatComesBackOnItsOwnSteps() = assertEquals(listOf(0, 3, 8), swungBack(0.3))

    // 58c: a 303 slide on the loop's last step.
    private fun acidBack(slide: Boolean): Int {
        val acid = AcidPattern(length = 16, steps = List(AcidPattern.MAX_STEPS) { i -> AcidStep(gate = i == 0 || i == 15, slide = slide && i == 15) })
        return back(Project(acid = acid)).synthNotes.steps
    }

    @Test fun aSlideOnTheLastStepDoesNotDoubleTheLoop() = assertEquals(16, acidBack(slide = true))

    @Test fun controlALineWithoutASlideKeepsItsLength() = assertEquals(16, acidBack(slide = false))

    // 58d: four bars, one of the channels only plays in the first.
    private fun shortChannel(lastAt: Int): Project =
        import(MidiNote(0, 60, 0, step, 100), MidiNote(0, 62, 3 * 16 * step, step, 100), MidiNote(1, 72, 0, step, 100), MidiNote(1, 74, lastAt, step, 100))

    @Test fun aChannelThatPlaysOnlyTheFirstBarDoesNotComeBackEveryBar() =
        shortChannel(4 * step).let { assertEquals("the loops of the two tracks", it.synthNotes.steps, it.tracks.single().notes.steps) }

    @Test fun controlTwoChannelsAsLongAsEachOtherHaveTheSameLoop() =
        shortChannel(3 * 16 * step).let { assertEquals(it.synthNotes.steps, it.tracks.single().notes.steps) }

    // 58e: a drum note no pad plays (GM 27, « High Q »).
    @Test fun aDrumNoteWithoutAPadDoesNotLengthenTheLoop() = assertEquals(16, import(hit(0), hit(2 * 16 * step, 27)).drums.steps)

    @Test fun controlADrumNoteWithAPadLengthensTheLoop() = assertEquals(48, import(hit(0), hit(2 * 16 * step)).drums.steps)

    @Test fun aFileWhoseDrumNotesHaveNoPadLeavesTheBeatThere() =
        assertEquals(listOf(4), import(hit(0, 27), into = Project(drums = DrumPattern().toggle(0, 4))).kick())

    @Test fun controlAFileWithAKickReplacesTheBeat() =
        assertEquals(listOf(0), import(hit(0), into = Project(drums = DrumPattern().toggle(0, 4))).kick())

    // 58f: a file played by hand whose first note is four ticks before the second bar.
    private fun early(first: Int): Project = import(MidiNote(0, 60, first, step, 100), MidiNote(0, 62, 16 * step + 4 * step, step, 100))

    @Test fun aFirstNoteJustBeforeABarDoesNotLeaveAnEmptyBarFirst() {
        val p = early(16 * step - 4)
        assertTrue("the first note starts at step ${p.synthNotes.notes.first().start / step} of ${p.synthNotes.steps}", p.synthNotes.notes.minOf { it.start } < step)
    }

    @Test fun controlAFirstNoteOnTheBarStartsTheLoop() = assertEquals(0, early(16 * step).synthNotes.notes.minOf { it.start })
}
