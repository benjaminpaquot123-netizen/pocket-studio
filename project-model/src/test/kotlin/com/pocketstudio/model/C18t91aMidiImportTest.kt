package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-91A: what « Importer des notes » makes of a .mid file (tests of the C18T-AILLEURS audit, each with its witness `control…`). */
class C18t91aMidiImportTest {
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

    // Around the cited cases.

    /** Swung harder, up to the most: the hits come back on their steps, a roll on a swung step too. */
    @Test fun everySwingComesBackOnItsOwnSteps() {
        for (swing in listOf(0.1, 0.25, 0.5, 0.6, 0.7, Project.MAX_SWING)) for (roll in 1..4) {
            val hats = setOf(0, 1, 3, 6, 7, 11, 14, 15)
            val lanes = DrumPattern().lanes.mapIndexed { i, l -> if (i == 4) l.copy(hits = hats.associateWith { Hit(1f, repeats = roll) }) else l }
            val p = back(Project(swing = swing, drums = DrumPattern().copy(lanes = lanes)))
            assertEquals("swing $swing, rolls of $roll", hats, p.drums.lanes[4].hits.keys)
            assertEquals("swing $swing, rolls of $roll: steps", 16, p.drums.steps)
        }
    }

    /** A straight beat played by hand, one hit well ahead of its step: it stays on the step meant. */
    @Test fun aHitPlayedEarlyInAStraightBeatStaysOnItsStep() =
        assertEquals(listOf(0, 1, 3, 4, 5, 8), import(hit(0), hit(step), hit(3 * step), hit(4 * step - 10), hit(5 * step), hit(8 * step)).kick())

    /** The drums play the first bar of a file of four, the melody all of it: the drums do not come back every bar. */
    @Test fun drumsThatPlayOnlyTheFirstBarDoNotComeBackEveryBar() {
        val p = import(hit(0), hit(4 * step), MidiNote(0, 60, 0, step, 100), MidiNote(0, 62, 3 * 16 * step, step, 100))
        assertEquals(64, p.synthNotes.steps)
        assertEquals(64, p.drums.steps)
    }

    /** The other way round: a melody of one bar under four bars of drums. */
    @Test fun aMelodyOfOneBarUnderLongerDrumsDoesNotComeBackEveryBar() {
        val p = import(hit(0), hit(3 * 16 * step), MidiNote(0, 60, 0, step, 100))
        assertEquals(64, p.synthNotes.steps)
        assertEquals(64, p.drums.steps)
    }

    /** The first hit a hair before the bar: it is the loop's first step, and the notes keep their end. */
    @Test fun aFirstHitJustBeforeABarStartsTheLoop() {
        val p = import(hit(16 * step - 4), hit(20 * step), MidiNote(0, 60, 16 * step - 3, step, 100))
        assertEquals(listOf(0, 4), p.kick())
        assertEquals(listOf(0 to step - 3), p.synthNotes.notes.map { it.start to it.length })
    }

    /** A first note further ahead than a hair is a real upbeat: its bar stays. */
    @Test fun controlAnUpbeatKeepsItsBar() = assertEquals(15 * step, early(15 * step).synthNotes.notes.minOf { it.start })

    /** A drum note without a pad before the music does not hold an empty bar in front. */
    @Test fun aCountInWithoutAPadDoesNotLeaveAnEmptyBarFirst() =
        assertEquals(listOf(0), import(hit(0, 33), hit(16 * step)).kick())

    // Files of other programs, played by hand or with ornaments (fresh review of the lot).

    private val eighths = (0 until 8).map { hit(it * 2 * step, 42) }.toTypedArray()
    private fun Project.snare() = drums.lanes[2].hits.keys.sorted()

    /** A grace note just before each snare of a beat in eighths is no swing: it adds no hit a sixteenth before. */
    @Test fun aFlamInABeatInEighthsAddsNoHitBefore() =
        assertEquals(listOf(4, 12), import(*eighths, hit(88, 38), hit(96, 38), hit(280, 38), hit(288, 38)).snare())

    /** A snare played seven ticks early in a beat in eighths stays on its beat. */
    @Test fun aSnarePlayedEarlyInABeatInEighthsStaysOnItsBeat() =
        assertEquals(listOf(4, 12), import(*eighths, hit(89, 38), hit(281, 38)).snare())

    /** A small roll into a beat, its last and main hit a hair early: that hit stays, on the beat. */
    @Test fun theMainHitAfterARollPlayedByHandStays() =
        assertEquals(listOf(3, 4, 12), import(*eighths, hit(72, 38), hit(83, 38), hit(95, 38), hit(288, 38)).snare())

    /** The last chord held a little past the bars does not double the loop, nor silence the drums half the time. */
    @Test fun theTailOfTheLastNoteDoesNotDoubleTheLoop() {
        for (tail in listOf(8, 4 * step, 8 * step)) {
            val p = import(hit(0), hit(60 * step), MidiNote(0, 60, 0, step, 100), MidiNote(0, 62, 48 * step, 16 * step + tail, 100))
            assertEquals("tail of $tail", listOf(64, 64), listOf(p.synthNotes.steps, p.drums.steps))
        }
    }

    /** A last note held for bars more keeps them. */
    @Test fun controlALongLastNoteKeepsItsBars() =
        assertEquals(32, import(MidiNote(0, 60, 0, 32 * step, 100)).synthNotes.steps)

    /** A channel no track is left for does not lengthen the loop of those taken. */
    @Test fun aChannelLeftOutDoesNotLengthenTheLoop() {
        val full = generateSequence(Project()) { it.addTrack("x") }.last()
        val p = import(MidiNote(0, 60, 0, step, 100), MidiNote(1, 62, 3 * 16 * step, step, 100), into = full)
        assertEquals(16, p.synthNotes.steps)
    }

    /** The swing written in the file leaves the notes heard as they were. */
    @Test fun theSwingIsReadFromTheFileItself() {
        assertEquals(listOf(0, 90, 192), MidiFile.read(MidiFile.export(Project(swing = 0.75, drums = DrumPattern().toggle(0, 0).toggle(0, 3).toggle(0, 8)), song = false)).notes.map { it.start })
    }

    private fun one(at: Int, hit: Hit) = Project(drums = DrumPattern().let { d -> d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == 0) l.copy(hits = mapOf(at to hit)) else l }) })

    /** Every roll the app offers, on any step but the last, a little late too: one hit comes back, on its step. */
    @Test fun everyRollComesBackAsOneHit() {
        for (at in listOf(0, 4, 7)) for (roll in 1..DrumPattern.MAX_REPEATS) assertEquals("roll of $roll on $at", listOf(at), back(one(at, Hit(1f, repeats = roll))).kick())
        assertEquals(listOf(4), back(one(4, Hit(1f, repeats = 4, offset = 6f))).kick())
    }

    /** Swung, the bass comes back with the kick it was played with, and as long as it was. */
    @Test fun aSwungMelodyComesBackWithItsDrums() {
        for (swing in listOf(0.0, 0.3, 0.6, Project.MAX_SWING)) {
            val bass = listOf(Note(0, step, 48, 0.8f), Note(3 * step, step, 50, 0.8f), Note(5 * step, 3 * step, 52, 0.8f))
            val p = back(one(3, Hit(1f)).copy(swing = swing, synthNotes = NoteClip(steps = 16, notes = bass)))
            assertEquals("swing $swing", listOf(3), p.kick())
            assertEquals("swing $swing", bass.map { it.start to it.length }, p.synthNotes.notes.map { it.start to it.length })
        }
    }

    /** Swung to the most, a hit moved a little early on a beat stays on it. */
    @Test fun aHitMovedEarlyInASwungBeatStaysOnItsStep() {
        val file = MidiFile.read(MidiFile.export(one(4, Hit(1f)).copy(swing = Project.MAX_SWING), song = false))
        assertEquals(listOf(4), MidiFile.importInto(Project(), file.copy(notes = file.notes.map { it.copy(start = 93) })).kick())
    }

    /** A flam played well ahead of its beat keeps its main hit on the beat. */
    @Test fun aFlamPlayedEarlyKeepsItsMainHitOnTheBeat() =
        assertEquals(listOf(3, 4), import(*eighths, hit(80, 38), hit(89, 38)).snare())

    /** A hit played a little early right after a roll is a hit of its own, on its step. */
    @Test fun aHitEarlyAfterARollIsKept() {
        for (swing in listOf(0.0, 0.42)) for (roll in 1..4) for (early in listOf(-5f, -10f, -15f)) {
            val p = one(3, Hit(1f, repeats = roll)).let { it.copy(swing = swing, drums = it.drums.copy(lanes = it.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(hits = l.hits + (4 to Hit(1f, offset = early))) else l })) }
            assertEquals("roll of $roll, $early ms, swing $swing", listOf(3, 4), back(p).kick())
        }
    }

    /** A roll played late, its end over the next step, is still one hit, and adds no bar. */
    @Test fun aRollPlayedLateOverTheNextStepIsOneHit() {
        for (at in listOf(4, 15)) for (roll in 2..DrumPattern.MAX_REPEATS) {
            val p = back(one(at, Hit(1f, repeats = roll, offset = 25f)))
            assertEquals("roll of $roll on $at", listOf(at), p.kick())
            assertEquals("roll of $roll on $at", 16, p.drums.steps)
        }
    }

    /** Played early on the very first step, a roll the start of the file cuts is still one hit. */
    @Test fun aRollCutByTheStartOfTheFileIsOneHit() {
        for (roll in 2..DrumPattern.MAX_REPEATS) assertEquals("roll of $roll", listOf(0), back(one(0, Hit(1f, repeats = roll, offset = -15f))).kick())
    }

    /** A triplet or a swung hit played late at the end of the bar adds no bar. */
    @Test fun aLateHitAtTheEndOfTheBarAddsNoBar() {
        assertEquals(16, back(one(14, Hit(1f, repeats = 3, span = 2, offset = 20f))).drums.steps)
        assertEquals(16, back(one(12, Hit(1f, repeats = 6, span = 4, offset = 20f))).drums.steps)
        assertEquals(16, back(one(15, Hit(1f, offset = 35f)).copy(swing = 0.42)).drums.steps)
    }

    /** A roll on the last step, played late, came in whole: nothing is said left out. */
    @Test fun aLateRollOnTheLastStepIsNotLeftOut() {
        for (roll in 2..DrumPattern.MAX_REPEATS) for (swing in listOf(0.0, 0.5)) {
            val file = MidiFile.read(MidiFile.export(one(15, Hit(1f, repeats = roll, offset = 25f)).copy(swing = swing), song = false))
            assertEquals("roll of $roll, swing $swing", MidiFile.LeftOut(), MidiFile.importCounted(Project(), file).leftOut)
        }
    }
}
