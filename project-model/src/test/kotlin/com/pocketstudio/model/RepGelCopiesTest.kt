package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** REP-GEL, S-59-1: a crash or a fill that two parts share goes with the chords of both. */
class RepGelCopiesTest {
    private fun trap(): Project {
        val style = StarterWizard.style("trap")!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }).sanitized()
    }

    /** Two parts that differ, both with the same one-bar copy of the drums at their start. */
    private fun shared(label: String): Project {
        val p = trap()
        val (one, two) = p.song.map { it.scene }.distinct().filter { p.allScenes[it].drums.lanes[StudioDrums.LANE_808].hits.isNotEmpty() && p.allScenes[it].label.isNotBlank() }.take(2)
        val copy = p.allScenes.size
        val lane = StudioDrums.LANE_808
        val bar = p.allScenes[one].let { s ->
            s.copy(label = label, chords = emptyList(), drums = s.drums.copy(steps = p.stepsPerBar, lanes = s.drums.lanes.mapIndexed { i, l ->
                l.copy(length = 0, hits = if (i == lane) mapOf(0 to Hit(0.9f), 8 to Hit(0.8f)) else emptyMap()) }))
        }
        fun part(scene: Int) = SongPart(scene, play = mapOf(SongPart.DRUMS to copy))
        return p.copy(scenes = p.allScenes + bar, song = listOf(part(one), part(two))).sanitized()
    }

    private fun Project.heard(part: Int) = allScenes[song[part].play.getValue(SongPart.DRUMS)].drums.lanes[StudioDrums.LANE_808].hits.mapValues { it.value.pitch }

    private fun bothFollow(label: String) {
        val p = shared(label)
        assertEquals("one copy for two parts", 1, p.song.map { it.play[SongPart.DRUMS] }.distinct().size)
        val chords = mapOf(p.song[0].scene to listOf(3), p.song[1].scene to listOf(4))
        val q = ChordTrack.withChordsOf(p, chords)
        // What each part's copy plays when it has it for itself.
        val alone = p.song.indices.map { i -> ChordTrack.withChordsOf(p.copy(song = listOf(p.song[i])), chords.filterKeys { it == p.song[i].scene }).heard(0) }
        assertNotEquals("the two parts go to different chords", alone[0], alone[1])
        assertEquals("the part played first", alone[0], q.heard(0))
        assertEquals("the other part", alone[1], q.heard(1))
        assertEquals(q, ChordTrack.withChordsOf(q, chords))
        assertEquals("its copy keeps its name", label, q.allScenes[q.song[1].play.getValue(SongPart.DRUMS)].label)
    }

    @Test
    fun aCrashSharedByTwoPartsFollowsInBoth() = bothFollow(DrumArrangement.CRASH_LABEL)

    @Test
    fun aFillSharedByTwoPartsFollowsInBoth() = bothFollow(PartIntents.FILL_LABEL)

    /** One part's chords changed alone: the other part, still on its own, keeps the copy as it was. */
    @Test
    fun theOtherPartLeftAloneKeepsItsCrash() {
        val p = shared(DrumArrangement.CRASH_LABEL)
        val q = ChordTrack.withChordsOf(p, mapOf(p.song[0].scene to ChordTrack.chordsOf(p, p.song[0].scene).map { it + 3 }))
        assertNotEquals(p.heard(0), q.heard(0))
        assertEquals(p.heard(1), q.heard(1))
    }

    /** Both parts on the same chord: one copy is enough. */
    @Test
    fun control_theSameMoveKeepsOneCopy() {
        val p = shared(DrumArrangement.CRASH_LABEL).let { p -> ChordTrack.withChordsOf(p.copy(song = p.song.take(1)), mapOf(p.song[0].scene to listOf(0))).copy(song = p.song) }
        val q = p.copy(song = listOf(p.song[0], p.song[0]))
        assertEquals(p.allScenes.size, ChordTrack.withChordsOf(q, mapOf(p.song[0].scene to listOf(4))).allScenes.size)
    }
}
