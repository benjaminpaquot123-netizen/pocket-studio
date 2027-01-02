package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Random
import kotlin.math.abs

/** S-91-3: « J'importe un MIDI swingué : le swing du projet suit, ou l'appli me dit qu'il n'a pas changé. » */
class P38SwingTest {
    private val hats = P38Midi.beat(5 to P38Midi.line(*IntArray(16) { it }))

    @Test
    fun theProjectTakesTheSwingOfAnAppsFile() {
        for (swing in listOf(0.0, 0.17, 0.55, 0.75))
            assertEquals(swing, P38Midi.back(Project(swing = swing, drums = hats), into = Project(swing = 0.4)).swing, 1e-3)
    }

    /** A sixteenth-note shuffle quantised in another program: hats at 0, 32, 48, 80… */
    private fun shuffle(late: Int) = (0 until 16).map { it * 24 + if (it % 2 == 1) late else 0 }

    @Test
    fun theProjectTakesTheSwingOfAnotherProgramsBeat() {
        val p = P38Midi.foreign(*shuffle(8).map { P38Midi.hit(it, 42) }.toTypedArray()).project
        assertEquals(8 / 24.0, p.swing, 1e-3)
        assertEquals((0..15).toList(), P38Midi.run { p.on(5) })
    }

    @Test
    fun aSwungMelodyComesOnTheGridWithItsSwing() {
        val p = P38Midi.foreign(*shuffle(12).mapIndexed { i, t -> P38Midi.note(t, 60 + i % 5, 10) }.toTypedArray()).project
        assertEquals(0.5, p.swing, 1e-3)
        assertEquals((0..15).map { it * 24 }, P38Midi.run { p.synthNotes.places() })
    }

    /** Green controls: straight, in triplets or in 1/32, there is no swing to take. */
    @Test
    fun control_aFileWithoutSwingLeavesTheProjects() {
        val files = mapOf("straight" to (0 until 16).map { it * 24 }, "triplets" to (0 until 12).map { it * 32 }, "1/32" to (0 until 32).map { it * 12 })
        for ((what, ticks) in files) assertEquals(what, 0.2, P38Midi.foreign(*ticks.map { P38Midi.hit(it, 42) }.toTypedArray(), into = Project(swing = 0.2)).project.swing, 1e-9)
    }

    private fun hats(ticks: List<Int>, into: Project = Project()) = P38Midi.foreign(*ticks.map { P38Midi.hit(it, 42) }.toTypedArray(), into = into)

    /** The light swings of a drum machine, 54 to 58 %: two to four ticks. */
    @Test
    fun aLightSwingIsTakenToo() {
        for (late in 2..4) {
            val p = hats(shuffle(late)).project
            assertEquals("late by $late", late / 24.0, p.swing, 1e-3)
            assertEquals("late by $late", (0..15).toList(), P38Midi.run { p.on(5) })
        }
    }

    /** The app swings sixteenths only: swung eighths, in triplets or lighter, change nothing, and it is said. */
    @Test
    fun swungEighthsAreSaid() {
        for (late in listOf(4, 8, 16)) {
            val imported = hats((0 until 8).map { it * 48 + if (it % 2 == 1) late else 0 }, Project(swing = 0.2))
            assertEquals("late by $late", 0.2 to true, imported.project.swing to imported.swingLeft)
        }
    }

    /** One 1/32 a bar is an ornament, not a swing: the other tracks of the project keep theirs. */
    @Test
    fun anOrnamentIsNoSwing() {
        val notes = (0 until 4).flatMap { bar -> (0 until 4).map { P38Midi.hit(bar * 384 + it * 96) } + P38Midi.hit(bar * 384 + 36, 38) }
        val imported = P38Midi.foreign(*notes.toTypedArray())
        assertEquals(0.0 to false, imported.project.swing to imported.swingLeft)
    }

    /** Green control: nor are straight eighths, sixteenths or triplets something to be told. */
    @Test
    fun control_aStraightFileSaysNothing() {
        for (ticks in listOf((0 until 8).map { it * 48 }, (0 until 16).map { it * 24 }, (0 until 12).map { it * 32 })) assertEquals(false, hats(ticks).swingLeft)
    }

    /** Two or three swung notes are too few to take a swing from: it is said. */
    @Test
    fun aSwingOfFewNotesIsSaid() {
        for (ticks in listOf(listOf(0, 78, 96, 222, 270, 288), listOf(0, 80, 96, 192, 224, 272, 320, 384)))
            assertEquals("$ticks", true, P38Midi.foreign(*ticks.map { P38Midi.note(it, length = 8) }.toTypedArray(), into = Project(swing = 0.5)).swingLeft)
    }

    /** Few notes around the swung ones, a hard swing: taken, or said. */
    @Test
    fun aHardSwingOfASparseBeatIsSaid() {
        for (late in 11..18) {
            val ticks = listOf(0, 24 + late, 48, 72 + late, 96, 192, 216 + late, 264 + late, 288, 360 + late)
            val imported = hats(ticks)
            assertEquals("late by $late", true, imported.swingLeft || abs(imported.project.swing - late / 24.0) < 1e-3)
            assertEquals("late by $late", listOf(0, 1, 2, 3, 4, 8, 9, 11, 12, 15), P38Midi.run { imported.project.on(5) })
        }
    }

    /** Rolls in a swung beat do not hide its swing. */
    @Test
    fun aSwungBeatWithRollsGivesItsSwing() {
        val bar = shuffle(8)
        for (roll in listOf((288..372 step 12).toList(), listOf(288, 296, 304, 320, 328, 336, 344, 352, 368)))
            assertEquals("$roll", 8 / 24.0, hats(bar + (bar.filter { it < 288 } + roll).map { it + 384 }).project.swing, 1e-3)
    }

    /** Straight, but late as a whole, or with a fast roll on an odd sixteenth: nothing swings, nothing is said. */
    @Test
    fun aStraightFileLateOrWithARollSaysNothing() {
        val eighths = (0 until 16).map { it * 48 }
        val files = listOf(eighths.map { it + 4 }, eighths.map { it + 5 }, (0 until 8).map { it * 48 } + listOf(360, 364, 368, 372, 376, 380))
        for (ticks in files) assertEquals("$ticks", 0.0 to false, hats(ticks).let { it.project.swing to it.swingLeft })
        assertEquals(listOf(0, 2, 4, 6, 7), P38Midi.run { hats(listOf(0, 48, 96, 144, 168, 172, 176, 180, 184, 188)).project.on(5) })
    }

    /** A plain beat, eighths on the hats, a kick and a snare on a few sixteenths, played by hand with a swing: it is said. */
    @Test
    fun aSwingPlayedByHandOnAFewNotesIsSaid() {
        val hats = listOf(0, 49, 96, 145, 192, 241, 288, 337).map { P38Midi.hit(it, 42) }
        val snare = listOf(96, 288, 370).map { P38Midi.hit(it, 38) }
        for (kick in listOf(listOf(0, 79, 192, 273), listOf(0, 31, 79, 192, 224, 273), listOf(0, 80, 192))) {
            val imported = P38Midi.foreign(*(hats + snare + kick.map { P38Midi.hit(it) }).toTypedArray(), into = Project(swing = 0.2))
            assertEquals("$kick", 0.2 to true, imported.project.swing to imported.swingLeft)
        }
    }

    /** S-91-1: hard swing by hand, all of it a little early, or late: every sixteenth keeps its step. */
    @Test
    fun aHardSwingPlayedEarlyOrLateKeepsItsSteps() {
        val early = listOf(379, 414, 426, 462, 475, 511, 521, 557, 571, 606, 621, 655, 667, 702, 715, 751)
        val uneven = listOf(0, 1, -1, 0, 1, 0, 0, -1, 0, 1, -1, 0, 0, -1, 1, 0)
        val files = listOf(early) + listOf(8 to 5, 10 to 4, 10 to 5, 14 to -4, 14 to -8, 16 to -5).map { (late, off) ->
            uneven.mapIndexed { s, by -> 384 + s * 24 + off + by + if (s % 2 == 1) late else 0 }
        }
        for (ticks in files) {
            val imported = hats(ticks)
            assertEquals("$ticks", (0..15).toList() to true, P38Midi.run { imported.project.on(5) } to imported.swingLeft)
        }
    }

    /** S-91-1: a plain beat swung hard by hand keeps its steps, few sixteenths or not. */
    @Test
    fun aPlainBeatSwungHardByHandKeepsItsSteps() {
        val hats = listOf(0, 49, 96, 145, 192, 241, 288, 337).map { P38Midi.hit(it, 42) }
        for (late in 8..12) {
            val kick = listOf(0, 72 + late + 1, 192, 264 + late - 1).map { P38Midi.hit(it) }
            val snare = listOf(96, 288, 360 + late).map { P38Midi.hit(it, 38) }
            val imported = P38Midi.foreign(*(hats + snare + kick).toTypedArray())
            assertEquals("late by $late", listOf(0, 3, 8, 11) to listOf(4, 12, 15), P38Midi.run { imported.project.on(0) to imported.project.on(MidiFile.padFor(38)!!) })
        }
    }

    /** Straight, played by an uneven hand, early or late: the steps are right, and no swing is made up. */
    @Test
    fun aStraightBeatPlayedByHandIsNotSwung() {
        val hand = Random(38)
        var said = 0
        repeat(150) { n ->
            val steps = (0..15).filter { hand.nextInt(100) < 25 }.toSet() + 0
            fun played(step: Int) = 384 + step * 24 + listOf(0, -4, 4)[n % 3] + Math.round(hand.nextGaussian() * 2).toInt().coerceIn(-5, 5)
            val hits = (0..15 step 2).map { P38Midi.hit(played(it), 42) } + steps.map { P38Midi.hit(played(it)) }
            val imported = P38Midi.foreign(*hits.toTypedArray())
            assertEquals("${hits.map { it.start }}", steps.sorted(), P38Midi.run { imported.project.on(0) })
            if (imported.swingLeft || imported.project.swing > 0) said++
        }
        assertEquals("said for $said of 150", true, said <= 3)
    }

    /** The steps of the kick, of the snare and of the hats once a file of these ticks is imported, and whether a swing is said. */
    private fun beat(kick: List<Int>, snare: List<Int>, hats: List<Int> = emptyList()): Pair<List<List<Int>>, Boolean> {
        val hits = kick.map { P38Midi.hit(it) } + snare.map { P38Midi.hit(it, 38) } + hats.map { P38Midi.hit(it, 42) }
        val imported = P38Midi.foreign(*hits.toTypedArray())
        return P38Midi.run { listOf(36, 38, 42).map { imported.project.on(MidiFile.padFor(it)!!) } } to imported.swingLeft
    }

    /** S-91-1: a straight beat, all of it well ahead: every hit keeps its step, the first ones cut by the file's start or not. */
    @Test
    fun aStraightBeatWellAheadKeepsItsSteps() {
        val eighths = (0..15 step 2).toList()
        for (ahead in 6..10) for (start in listOf(0, 384)) {
            fun played(steps: List<Int>) = steps.map { (start + it * 24 - ahead).coerceAtLeast(0) }
            val said = beat(played(listOf(0, 7, 8)), played(listOf(4, 12)), played(eighths))
            assertEquals("$ahead ahead from $start", listOf(listOf(0, 7, 8), listOf(4, 12), eighths) to false, said)
        }
    }

    /** S-91-1: five straight notes by an uneven hand, late or ahead as a whole: too few to move their steps. */
    @Test
    fun aFewStraightNotesByHandKeepTheirSteps() {
        assertEquals(listOf(listOf(0, 6, 8), listOf(4, 12)), beat(listOf(389, 535, 578), listOf(482, 680)).first.take(2))
        val hand = Random(38)
        for (off in listOf(-6, -4, 4)) {
            val wrong = (1..200).count {
                fun played(vararg steps: Int) = steps.map { 384 + it * 24 + off + Math.round(hand.nextGaussian() * 2).toInt() }
                beat(played(0, 6, 8), played(4, 12)).first.take(2) != listOf(listOf(0, 6, 8), listOf(4, 12))
            }
            assertEquals("$wrong of 200 wrong at $off", true, wrong <= 6)
        }
    }

    /** S-91-3: straight eighths by hand, all of them late: no swing is made up, a few files aside. */
    @Test
    fun straightEighthsWellBehindAreNotSaidSwung() {
        val hand = Random(38)
        for (off in 6..8) {
            val said = (1..200).count {
                fun played(steps: Iterable<Int>) = steps.map { 384 + it * 24 + off + Math.round(hand.nextGaussian() * 2).toInt() }
                beat(played(listOf(0, 8)), played(listOf(4, 12)), played(0..15 step 2)).second
            }
            assertEquals("$said of 200 said at $off", true, said <= 24)
        }
    }

    /** S-91-3: one part swung on the grid, the others straight: no setting does that, and it is said. */
    @Test
    fun aSwungPartOverStraightOnesIsSaid() {
        val kicks = listOf(0, 3, 7, 8, 11).map { P38Midi.hit(it * 24) }
        val straight = (0 until 16).map { P38Midi.hit(it * 24, 42) }
        for (late in 4..8) {
            fun at(s: Int) = s * 24 + if (s % 2 == 1) late else 0
            val hats = (0 until 16).map { P38Midi.hit(at(it), 42) }
            val melody = (0 until 16).map { P38Midi.note(at(it), 60 + it % 5, 12) }
            for (file in listOf(hats + kicks, straight + melody)) {
                val imported = P38Midi.foreign(*file.toTypedArray())
                assertEquals("$late", true to 0.0, imported.swingLeft to imported.project.swing)
            }
        }
        assertEquals("straight", false, P38Midi.foreign(*(straight + kicks).toTypedArray()).swingLeft)
    }
}
