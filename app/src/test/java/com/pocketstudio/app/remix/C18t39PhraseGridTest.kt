package com.pocketstudio.app.remix

import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.Cuts
import com.pocketstudio.model.SongCuts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

/**
 * C18-remix-108: « Une phrase qui commence sur le temps est entière, au début comme à la fin de la chanson. »
 * C18-remix-67: a cut taken back gives its name back to the menu.
 */
class C18t39PhraseGridTest {
    private val oneBeat = 24_000L // 120 BPM

    private fun model() = CutModel("song", 48_000L * 60, 120.0, 0.0, SongCuts("song", emptyList()), mode = AutoCut.Phrases)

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
