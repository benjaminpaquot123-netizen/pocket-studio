package com.pocketstudio.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot A (LP-60): « Quand j'ai enregistré une prise de pads, son clip dans Structure montre la forme
 * d'onde et sa case du Live n'est pas vide. » The take's pads are one song clip (« Pads live »):
 * the Live cells of the parts it plays across show it.
 */
class LotALp60Test {
    /** Two scenes, the song: scene 0 for 2 bars then scene 1 for 2 bars; a pads take over the first part only. */
    private fun withPadsTake(start: Int, bars: Int): Project {
        val base = Project().syncScenes()
        val p = base.copy(scenes = base.allScenes + Scene(), song = listOf(SongPart(scene = 0, bars = 2), SongPart(scene = 1, bars = 2)))
        val grown = p.addAudioTrack("Pads live")!!
        val track = grown.audioTracks.last()
        val seconds = bars * p.stepsPerBar * 15.0 / p.tempoBpm
        return grown.withAudioTrack(track.copy(clip = AudioClip("pads.wav", "Pads live", seconds, start = start, song = true, bpm = p.tempoBpm)))
    }

    @Test
    fun theCellOfThePartTheTakeCoversIsNotEmpty() {
        val p = withPadsTake(start = 0, bars = 2)
        val key = SongPart.audio(p.audioTracks.last().id)
        assertTrue("the take's cell in the part it was played in shows it", p.cellHasContent(key, 0))
        assertFalse("a part the take never reaches stays empty", p.cellHasContent(key, 1))
    }

    @Test
    fun aTakeAcrossTwoPartsFillsBothCells() {
        val p = withPadsTake(start = p0Bar(), bars = 2)
        val key = SongPart.audio(p.audioTracks.last().id)
        assertTrue(p.cellHasContent(key, 0))
        assertTrue(p.cellHasContent(key, 1))
    }

    private fun p0Bar() = Project().stepsPerBar
}
