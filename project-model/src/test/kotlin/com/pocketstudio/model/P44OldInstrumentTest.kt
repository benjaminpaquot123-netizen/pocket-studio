package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** S-82-5: « Dans un vieux projet, l'instrument que je vois est celui qui sonne et prend de la place. » */
class P44OldInstrumentTest {
    private val violin = InstrumentChoice(0, 40, "Violon")
    private val hidden = MultiPatch("grand-piano", "Grand piano")

    /** Saved before the choice of an instrument let go of the sampled one under it: on the synth's track, another one, and in their layers. */
    private fun old(): Project {
        val layer = TrackLayer(LayerSound(InstrumentTrack.ENGINE_MULTI, instrument = violin, multi = hidden))
        return Project(
            instrument = violin, synthEngine = InstrumentTrack.ENGINE_MULTI, multi = hidden, synthLayers = listOf(layer),
            tracks = listOf(InstrumentTrack(1, "Mélodie", engine = InstrumentTrack.ENGINE_MULTI, instrument = violin, multi = hidden, layers = listOf(layer))),
        )
    }

    @Test
    fun theInstrumentSeenIsTheOnlyOneThatTakesRoom() {
        val p = old().sanitized()
        assertEquals("a hidden instrument is still loaded", emptySet<String>(), p.multiPacks.toSet())
        assertEquals(listOf(violin, violin), listOf(p.instrument, p.tracks.single().instrument))
        assertEquals(listOf(violin, violin), listOf(p.synthLayers.single().sound.instrument, p.tracks.single().layers.single().sound.instrument))
    }

    /** What is heard does not change: a track frozen then is still up to date. */
    @Test
    fun aTrackFrozenThenIsStillUpToDate() {
        val p = old()
        val frozen = p.copy(audioTracks = listOf(AudioTrack(0, "Mélodie", frozenFrom = 1, frozenSignature = Freeze.signature(p, 1))))
        val opened = frozen.sanitized()
        assertEquals(Freeze.signature(opened, 1), opened.audioTracks.single().frozenSignature)
        val stale = p.copy(audioTracks = listOf(AudioTrack(0, "Mélodie", frozenFrom = 1, frozenSignature = 12))).sanitized()
        assertEquals("one that was out of date stays so", 12, stale.audioTracks.single().frozenSignature)
    }

    @Test
    fun control_aSampledInstrumentOnItsOwnIsKept() {
        val p = Project(synthEngine = InstrumentTrack.ENGINE_MULTI, multi = hidden).sanitized()
        assertEquals(InstrumentTrack.ENGINE_MULTI, p.synthEngine)
        assertTrue(p.multiPacks.isNotEmpty())
    }
}
