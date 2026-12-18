package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot KICK-CORRIGE (K1, K3): a new blank project's Kick 1 plays a recorded kick that hits (the kit v1's
 * synthetic kick rang 3.6 dB over its own tail), and the tracks make room for it (the bass and the acid
 * duck under Kick 1). A demo, a saved project and a project that chose its own kick keep theirs.
 */
class KickNewProjectTest {
    private val blank = Project(name = "").asNewProject()

    @Test
    fun aBlankProjectsKickOneIsARecordedKick() {
        val v = blank.padVoices[0]
        assertNotNull(v)
        v!!
        assertEquals(PadVoice.KICK_SAMPLE, v.kind)
        assertEquals(PadVoice.FREE_SDBKIT.toFloat(), v.param(PadVoice.SAMPLE))
        // The kit itself stays the v1 kit (hats, clap and the other pads as before).
        assertEquals(Project.KIT_V1, blank.kitVersion)
        // It survives a save and a load, and the pad keeps its name « Kick ».
        val loaded = ProjectJson.decode(ProjectJson.encode(blank))
        assertEquals(PadVoice.KICK_SAMPLE, loaded.padVoices[0]?.kind)
        assertEquals("", v.name)
    }

    @Test
    fun theBassAndTheAcidDuckUnderKickOne() {
        assertEquals(Mixer.padChannel(0), blank.mixer.sidechainKey)
        val bus = blank.mixer.musicBus
        assertNotNull(bus)
        bus!!
        // The acid, the synth and every added instrument track's strip (a Basse added later included).
        val tracks = (listOf(0) + (1 until InstrumentTrack.MAX)).map(InstrumentTrack::mixerChannel)
        assertTrue(1 in bus.members)
        assertTrue(bus.members.containsAll(tracks))
        assertTrue(bus.members.none { Mixer.isPad(it) || it == Mixer.MASTER || it == 0 })
        // Tuned on the reference song in « Club » (kick_punch.sh): the lows give way fully under each
        // kick and come back over about 435 ms (the kick's lift 2.72 dB → 4.67 dB, same loudness).
        assertEquals(1f, bus.lowDepth)
        assertEquals(0.3f, bus.depth)
        assertEquals(0.7f, bus.release)
        assertEquals(bus, bus.sanitized())
        val loaded = ProjectJson.decode(ProjectJson.encode(blank))
        assertEquals(blank.mixer.musicBus, loaded.mixer.musicBus)
        assertEquals(blank.mixer.sidechainKey, loaded.mixer.sidechainKey)
    }

    @Test
    fun othersKeepTheirs() {
        // A demo has its own drums: no change but its master.
        Demos.ALL.forEach { (_, _, make) ->
            val demo = make()
            val fresh = demo.asNewProject()
            assertEquals(demo.padVoices, fresh.padVoices)
            assertEquals(demo.mixer.musicBus, fresh.mixer.musicBus)
            assertEquals(demo.mixer.sidechainKey, fresh.mixer.sidechainKey)
        }
        // A project that chose its kick or its sidechain keeps them.
        val own = Project(padVoices = mapOf(0 to PadVoice(PadVoice.KICK_HARD)), mixer = Mixer(sidechainKey = 3)).asNewProject()
        assertEquals(PadVoice.KICK_HARD, own.padVoices[0]?.kind)
        assertEquals(3, own.mixer.sidechainKey)
        assertNull(own.mixer.musicBus)
        // A saved project is never touched (asNewProject only runs at creation).
        val old = ProjectJson.decode("""{"name":"Ancien","tempoBpm":128.0}""")
        assertTrue(old.padVoices.isEmpty())
        assertNull(old.mixer.musicBus)
    }
}
