package com.pocketstudio.app.remix

import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.CutMagnet
import com.pocketstudio.model.Cuts
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot C18T-09, « Découper la chanson »: what is ticked and removed, looped, and first placed, without a screen. The red tests
 * come from the zone remix of CHERCHE-18 (Cherche18RemixCochesTest, Cherche18RemixCocheTest, Cherche18RemixPoseBoutTest).
 */
class C18t09CutModelTest {
    private val oneBeat = 24_000L // 120 BPM
    private val beat = oneBeat
    private val bar = 4 * oneBeat

    private fun model() = CutModel("song", 48_000L * 60, 120.0, 0.0, SongCuts("song", emptyList()), mode = AutoCut.Phrases)

    private fun CutModel.has(start: Long, end: Long) = pieces.any { it.start == start && it.end == end }

    /** Cuts at 8, 20 and 40 beats, the head in piece 1, piece 3 ticked. */
    private fun ticked() = model().apply {
        for (b in listOf(8, 20, 40)) { cursor = b * oneBeat; cutHere() }
        cursor = 2 * oneBeat
        toggleChosen(2)
    }

    @Test
    fun control_removeTakesTheTickedPiece() {
        val m = ticked()
        m.remove()
        assertTrue(m.has(0, 8 * oneBeat))
        assertFalse(m.has(20 * oneBeat, 40 * oneBeat))
    }

    @Test
    fun removeTakesTheTickedPieceEvenAfterItsEndWasMoved() {
        val m = ticked()
        assertTrue(m.beginMove(40 * oneBeat, 1_000))
        m.moveTo(36 * oneBeat)
        m.endMove()
        assertEquals("still shown ticked", listOf(2), m.chosen)
        m.remove()
        assertTrue("the first piece, never ticked, stays: ${m.pieces}", m.has(0, 8 * oneBeat))
        assertFalse("the ticked one goes: ${m.pieces}", m.has(20 * oneBeat, 36 * oneBeat))
    }

    @Test
    fun removeTakesThePieceTheUndoTickedAgain() {
        val m = CutModel("song", 48_000L * 60, 120.0, 0.0, SongCuts("song", emptyList()), mode = AutoCut.Phrases)
        m.cursor = 8 * beat
        m.cutHere()
        m.toggleChosen(0)
        m.cursor = 20 * beat
        m.cutHere()
        m.toggleChosen(0)
        m.undo()
        assertEquals("the undo shows the first piece ticked again", listOf(0), m.chosen)
        val ticked = m.pieces[0]
        val under = m.pieces[1]
        m.cursor = 12 * beat
        m.remove()
        assertEquals("the ticked piece goes, the other stays", false to true, (ticked in m.pieces) to (under in m.pieces))
    }

    private val whole = listOf(1, 2, 4, 8, 16, 32).map { it * oneBeat }

    @Test
    fun aLoopNextToAnotherPieceLastsAWholeNumberOfBeats() {
        val alone = Cuts.loopPiece(listOf(CutPiece(0, 144_000)), 0, oneBeat.toDouble(), 0, 2_880_000)[0]
        assertTrue("control: $alone", alone.loop && alone.frames in whole)
        val phrase = Cuts.loopPiece(listOf(CutPiece(0, 144_000), CutPiece(168_000, 300_000)), 0, oneBeat.toDouble(), 0, 2_880_000)[0]
        assertTrue("a loop of ${phrase.frames / 24_000.0} beats", !phrase.loop || phrase.frames in whole)
    }

    @Test
    fun aHitLoopedNextToAnotherLastsAWholeNumberOfBeats() {
        val hit = Cuts.loopPiece(listOf(CutPiece(0, 36_000), CutPiece(36_000, 72_000)), 0, oneBeat.toDouble(), 0, 2_880_000)[0]
        assertTrue("a loop of ${hit.frames / 24_000.0} beats", !hit.loop || hit.frames in whole)
    }

    /** « Un bout » of the drums as the screen places it: every bar found, the song's first beat [seconds] late. */
    private fun placed(seconds: Double): CutPiece {
        val model = CutModel("song", 48_000L * 60, 120.0, seconds, SongCuts("song"))
        model.stem = 0
        val mode = model.defaultAuto(0)
        assertEquals(AutoCut.Bars, mode)
        model.firstCuts(mode, 0L, model.frames, Cuts.bars(0L, model.frames, model.beat, model.firstBeat))
        return model.span!!
    }

    @Test
    fun theFirstPieceIsABarWhenTheSongStartsOnItsBeat() = assertEquals(CutPiece(0, bar), placed(0.0))

    @Test
    fun theFirstPieceIsAWholeBarWhenTheFirstBeatComesLate() {
        val p = placed(0.2)
        assertTrue("${p.end - p.start} frames, a bar is $bar", p.end - p.start >= bar)
    }

    @Test
    fun theFirstPieceIsOnTheBeatsWhenTheFirstBeatComesLate() {
        val p = placed(0.3)
        assertEquals("starts at ${p.start}, the first beat at 14400", 0L, Math.floorMod(p.start - 14_400L, 24_000L))
    }

    /** The same on a project of before, its drums cut from the very start: the beat before the file's start is not one. */
    @Test
    fun theFirstPieceOfAnOldProjectStartsOnABeatToo() {
        for (late in listOf(14_400L, 9_000L, 0L)) for (magnet in listOf(CutMagnet.Beat, CutMagnet.Bar, CutMagnet.Free)) {
            val cuts = SongCuts("song", listOf(StemCuts(0, listOf(CutPiece(0, 2 * bar), CutPiece(2 * bar, 4 * bar)))))
            val model = CutModel("song", 48_000L * 60, 120.0, late / 48_000.0, cuts)
            model.stem = 0
            model.magnet = magnet
            model.ensureSpan()
            val p = model.span!!
            assertEquals("$magnet, first beat at $late: starts at ${p.start}", 0L, Math.floorMod(p.start - late, 24_000L))
            assertTrue("$magnet, first beat at $late: ${p.frames} frames, a bar is $bar", p.frames >= bar)
        }
    }

    /** C18-remix-07: « ↶ défait ce que je vois »: a cut made in « Phrases » is not undone unseen behind « Un bout ». */
    @Test
    fun undoingACutFromOnePieceShowsThePiecesAgain() {
        val m = ticked()
        val before = m.pieces.size
        m.cursor = 30 * oneBeat
        assertTrue(m.cutHere())
        m.mode = AutoCut.Selection
        m.undo()
        assertEquals("the cut is undone", before, m.pieces.size)
        assertFalse("the pieces it changed are not shown", m.single)
    }

    /** C18-remix-07: the same when the passage of the stem cut is the one followed on another stem: the cut's stem is shown. */
    @Test
    fun undoingACutFromAFollowedPassageShowsTheStemItWasMadeOn() {
        val m = ticked()
        val on = m.stem
        val before = m.pieces.size
        m.cursor = 30 * oneBeat
        assertTrue(m.cutHere())
        m.mode = AutoCut.Selection
        m.ensureSpan()
        m.switchStem(if (on == 0) 1 else 0)
        m.undo()
        assertEquals("the stem of the cut is shown", on, m.stem)
        assertFalse("its pieces are shown", m.single)
        assertEquals("the cut is undone", before, m.pieces.size)
    }

    /** C18-remix-08: a loop shortened by a new auto cut beside it no longer says loop, unless whole beats are left. */
    @Test
    fun aLoopShortenedByANewAutoCutNoLongerSaysLoop() {
        val cuts = SongCuts("song", listOf(StemCuts(3, listOf(CutPiece(0, 8 * oneBeat, loop = true)), auto = "Phrases")))
        val m = CutModel("song", 48_000L * 60, 120.0, 0.0, cuts, mode = AutoCut.Phrases)
        val from = 5 * oneBeat + 7_000
        assertTrue(m.applyAuto(AutoCut.Attacks, from, 10 * oneBeat, listOf(from until 10 * oneBeat)))
        assertEquals(from, m.pieces[0].end)
        assertFalse("${m.pieces[0]}", m.pieces[0].loop)
    }

    @Test
    fun aBarLoopedAmongOtherBarsKeepsItsFourBeatsAtAnyTempo() {
        // At 140 BPM a bar's rounded start plus four beats goes one frame past the next bar: still a loop of four beats.
        for (bpm in listOf(120.0, 123.0, 126.0, 127.0, 132.0, 140.0, 170.0)) {
            val one = 48_000.0 * 60 / bpm
            val bars = (0 until 16).map { CutPiece(Math.round(it * 4 * one), Math.round((it + 1) * 4 * one)) }
            for (i in bars.indices) {
                val now = Cuts.loopPiece(bars, i, one, 0, bars.last().end)
                assertTrue("$bpm BPM, bar ${i + 1}: marked as a loop", now[i].loop)
                assertEquals("$bpm BPM, bar ${i + 1}: four beats", bars[i].frames.toDouble(), now[i].frames.toDouble(), 2.0)
                assertTrue("$bpm BPM, bar ${i + 1}: over its neighbour", now[i].end <= (bars.getOrNull(i + 1)?.start ?: Long.MAX_VALUE))
            }
        }
    }

    @Test
    fun aLoopBetweenTwoNeighboursTakesTheLongestPlaceThatFitsIt() {
        // From 1.6 to 5.6 beats, tight between two pieces: four beats fit from its own start, only two from beat 2.
        val from = beat * 16 / 10
        val to = beat * 56 / 10
        val now = Cuts.loopPiece(listOf(CutPiece(0, from), CutPiece(from, to), CutPiece(to, 8 * beat)), 1, beat.toDouble(), 0, 8 * beat)
        assertEquals(CutPiece(from, to, loop = true), now[1])
    }

    private fun oneBar() = CutModel("song", 48_000L * 60, 120.0, 0.0,
        SongCuts("song", listOf(StemCuts(VOCALS_STEM, listOf(CutPiece(bar, 2 * bar)), auto = "Phrases"))), mode = AutoCut.Phrases)
        .apply { stem = VOCALS_STEM; magnet = CutMagnet.Bar }

    @Test
    fun endOnTheBarMagnetInsideABarGoesToABeat() {
        val m = oneBar().apply { cursor = bar + 28 * oneBeat / 10 }
        assertTrue("« Fin » 1.2 beats before the end was refused", m.setEnd())
        assertEquals(CutPiece(bar, bar + 3 * beat), m.pieces[0])
    }

    @Test
    fun startOnTheBarMagnetInsideABarGoesToABeat() {
        val m = oneBar().apply { cursor = bar + 12 * oneBeat / 10 }
        assertTrue("« Début » 1.2 beats after the start was refused", m.setStart())
        assertEquals(CutPiece(bar + beat, 2 * bar), m.pieces[0])
    }

    @Test
    fun aHitShorterThanHalfABeatCanStillBeCut() {
        val hit = beat * 4 / 10
        val m = CutModel("song", 48_000L * 60, 120.0, 0.0,
            SongCuts("song", listOf(StemCuts(VOCALS_STEM, listOf(CutPiece(0, hit)), auto = "Phrases"))), mode = AutoCut.Phrases)
        m.stem = VOCALS_STEM
        m.cursor = hit / 2
        assertTrue("no place in the hit could be cut", m.cutHere())
        assertEquals(2, m.pieces.size)
    }
}
