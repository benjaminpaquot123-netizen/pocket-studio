package com.pocketstudio.app.remix

import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.Cuts
import com.pocketstudio.model.SongCuts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

/** CHERCHE-18, zone remix: « Découper la chanson », what is ticked, looped, found and undone. */
class Cherche18RemixCochesTest {
    private val oneBeat = 24_000L // 120 BPM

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
    fun aTickClearedByANewCutNoLongerCountsForRemove() {
        val m = model()
        val bar = 4 * oneBeat
        val bars = Cuts.bars(0, m.frames, oneBeat.toDouble(), 0)
        m.applyAuto(AutoCut.Bars, 0, m.frames, bars)
        m.toggleChosen(3)
        m.applyAuto(AutoCut.Bars, 0, m.frames, bars)
        assertEquals(emptyList<Int>(), m.chosen)
        for (i in listOf(3, 6)) { m.cursor = i * bar + bar / 2; m.choosePieceAt(m.cursor) }
        m.remove()
        assertTrue("bar 4, no longer ticked, stays", m.has(3 * bar, 4 * bar))
        assertFalse("bar 7, under the head, goes", m.has(6 * bar, 7 * bar))
    }

    @Test
    fun undoingACutGivesBackItsNameInTheMenu() {
        val m = model()
        m.applyAuto(AutoCut.Phrases, 0, m.frames, listOf(0L until 8 * oneBeat, 12 * oneBeat until 20 * oneBeat))
        m.mode = AutoCut.Bars
        m.applyAuto(AutoCut.Bars, 0, m.frames, Cuts.bars(0, m.frames, oneBeat.toDouble(), 0))
        m.undo()
        assertEquals("the phrases are back", 2, m.pieces.size)
        assertEquals(AutoCut.Phrases, m.mode)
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

    /** A song at [bpm], sung from beat [from] to beat [from] + 8 only. */
    private class Sung(bpm: Double, from: Int) : StemSource {
        val a = Math.round(from * 60.0 / bpm * BOARD_RATE)
        val z = Math.round((from + 8) * 60.0 / bpm * BOARD_RATE)
        override val frames = z + 4L * BOARD_RATE
        override val songBpm = bpm
        override val fittedBpm = bpm
        override val firstBeatFrame = 0L
        override fun read(stem: Int, start: Long, count: Long, fitted: Boolean): FloatArray {
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { i ->
                val f = start + i / 2
                if (stem == VOCALS_STEM && f in a until z) (0.5 * sin(2 * PI * 220 * f / BOARD_RATE)).toFloat() else 0f
            }
        }
    }

    /** How late the only phrase starts, in milliseconds (0 or less: the voice is whole). */
    private fun late(bpm: Double, from: Int): Double {
        val src = Sung(bpm, from)
        val r = SongCutFinder.find(src, StemEditor, VOCALS_STEM, AutoCut.Phrases, 0, src.frames).single()
        return (r.first - src.a) * 1000.0 / BOARD_RATE
    }

    @Test
    fun control_aPhraseFoundEarlyIsWhole() = assertTrue(late(128.0, 8) < 5.0)

    @Test
    fun aPhraseFoundAfterThreeMinutesIsStillWhole() {
        val ms = late(128.0, 400)
        assertTrue("the phrase starts $ms ms after the voice", ms < 5.0)
    }
}
