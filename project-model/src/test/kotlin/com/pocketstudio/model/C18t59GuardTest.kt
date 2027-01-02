package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-59, guards on every song the assistant writes: what must not move does not, and the 808 stays one line. */
class C18t59GuardTest {
    private fun songs(): List<Pair<String, Project>> = StarterWizard.STYLES.map { style ->
        style.id to StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }).sanitized()
    }

    private fun Project.notesOf(id: Int) = allScenes.map { s -> (if (id == 0) s.synthNotes else s.trackNotes[id])?.notes }

    private fun Project.hits(scene: Int) = allScenes[scene].drums.lanes[StudioDrums.LANE_808].hits

    /** « Suit les accords » taken off then put back: a track already on the chords keeps its notes. */
    @Test
    fun aTrackAlreadyOnTheChordsDoesNotMoveWhenAskedAgain() {
        val moved = songs().flatMap { (name, song) ->
            Progression.entries.flatMap { pr ->
                val p = ChordTrack.withProgression(song, pr)
                ChordTrack.followers(p).filter { it != ChordTrack.ACID }.filter { id ->
                    ChordTrack.withFollow(ChordTrack.withFollow(p, id, false), id, true).notesOf(id) != p.notesOf(id)
                }.map { "$name $pr ${p.track(it).name}" }
            }
        }
        assertEquals(emptyList<String>(), moved)
    }

    /** The assistant's bass left out of a change of chords, then asked to follow: it plays the notes it would have played. */
    @Test
    fun theAssistantsBassAskedLaterJoinsTheChords() {
        var asked = 0
        var joined = 0
        for ((_, song) in songs()) for (pr in listOf(Progression.Pop, Progression.Sad, Progression.Epic)) {
            val id = song.instrumentTracks.firstOrNull { it.name == "Basse" }?.id ?: continue
            val with = ChordTrack.withProgression(song, pr)
            val left = ChordTrack.withProgression(ChordTrack.withFollow(song, id, false), pr)
            if (left.notesOf(id) == with.notesOf(id)) continue
            val later = ChordTrack.withFollow(left, id, true)
            fun roots(p: Project) = p.allScenes.indices.sumOf { s ->
                val chords = ChordTrack.chordsOf(p, s)
                p.notesOf(id)[s].orEmpty().count { Math.floorMod(it.pitch - p.harmony.degreeRoot(chords[it.start / (p.stepsPerBar * NoteClip.TICKS_PER_STEP) % chords.size], 24), 12) == 0 }
            }
            asked++
            if (roots(later) >= roots(with) * 0.9 && roots(later) > roots(left)) joined++
        }
        assertTrue("$joined of $asked", asked > 0 && joined >= asked * 0.9)
    }

    /** The same change of chords twice gives the same song: nothing drifts. */
    @Test
    fun theSameChordsAppliedTwiceChangeNothingMore() {
        val drift = songs().flatMap { (name, song) ->
            Progression.entries.filter { pr -> ChordTrack.withProgression(song, pr).let { ChordTrack.withProgression(it, pr) != it } }.map { "$name $it" }
        }
        assertEquals(emptyList<String>(), drift)
    }

    /** The crashes and the fills are one bar of their part's beat: their 808 plays the same notes as before, on the new chords. */
    @Test
    fun the808OfACrashOrAFillFollowsItsPart() {
        var seen = 0
        val off = songs().filter { ChordTrack.follows808(it.second) }.flatMap { (name, p) ->
            Progression.entries.flatMap { pr ->
                val q = ChordTrack.withProgression(p, pr)
                p.song.withIndex().flatMap { (i, part) ->
                    val copy = part.play[SongPart.DRUMS] ?: return@flatMap emptyList()
                    val loop = p.allScenes[part.scene].drums.steps
                    val bar = part.from.filterKeys { it != SongPart.DRUMS }.values.maxOrNull() ?: 0
                    p.hits(copy).keys.filter { p.hits(copy)[it]?.pitch == p.hits(part.scene)[(bar * p.stepsPerBar + it) % loop]?.pitch }.mapNotNull { st ->
                        seen++
                        val own = q.hits(copy)[st]!!.pitch
                        val host = q.hits(part.scene)[(bar * p.stepsPerBar + st) % loop]!!.pitch
                        "$name $pr part $i step $st: $own for $host".takeIf { own != host }
                    }
                }
            }
        }
        assertTrue("some crash or fill has an 808", seen > 0)
        assertEquals(emptyList<String>(), off.distinct())
    }

    /** Strength, slide, chance and place of every 808 hit stay; its pitch stays playable; the other pads do not change. */
    @Test
    fun onlyThePitchOfThe808Moves() {
        for ((name, p) in songs().filter { ChordTrack.follows808(it.second) }) for (pr in Progression.entries) {
            val q = ChordTrack.withProgression(p, pr)
            for (s in p.allScenes.indices) {
                assertEquals("$name $pr scene $s", p.hits(s).mapValues { it.value.copy(pitch = 0) }, q.hits(s).mapValues { it.value.copy(pitch = 0) })
                assertTrue("$name $pr scene $s", q.hits(s).values.all { it.pitch in -Hit.MAX_PITCH..Hit.MAX_PITCH })
                assertEquals("$name $pr scene $s, the other pads", p.allScenes[s].drums.lanes.filterIndexed { i, _ -> i != StudioDrums.LANE_808 },
                    q.allScenes[s].drums.lanes.filterIndexed { i, _ -> i != StudioDrums.LANE_808 })
            }
        }
    }

    /** A song made by hand: its 808 pad keeps its notes, as its tracks do (DECISIONS, 2026-10: the user's notes stay unless asked). */
    @Test
    fun the808OfASongMadeByHandStays() {
        val p = songs().first { it.first == "trap" }.second.copy(style = null)
        val q = ChordTrack.withProgression(p, Progression.Epic)
        assertEquals(p.allScenes.indices.map { p.hits(it) }, q.allScenes.indices.map { q.hits(it) })
    }

    /** An 808 loop of one bar under four chords is written out over the four bars, the other pads as they were. */
    @Test
    fun aShort808LoopIsWrittenOutUnderTheChords() {
        val trap = songs().first { it.first == "trap" }.second
        val lanes = DrumPattern(steps = 64).lanes.toMutableList().also {
            it[StudioDrums.LANE_808] = it[StudioDrums.LANE_808].copy(hits = mapOf(0 to Hit(0.9f)), length = 16)
            it[0] = it[0].copy(hits = mapOf(0 to Hit(0.8f)))
        }
        val p = Project(harmony = Harmony(0, Scale.Major), style = trap.style, padVoices = trap.padVoices.mapValues { (lane, v) -> if (lane == StudioDrums.LANE_808) v.with(PadVoice.TUNE, 36f) else v }, drums = DrumPattern(steps = 64, lanes = lanes)).sanitized()
        val q = ChordTrack.withChordsOf(p, mapOf(0 to listOf(0, 4, 5, 3)), emptySet())
        val hits = q.drums.lanes[StudioDrums.LANE_808].hits.toSortedMap()
        assertEquals(listOf(0, 16, 32, 48), hits.keys.toList())
        assertEquals(listOf(0, 7, 9, 5), hits.values.map { Math.floorMod(it.pitch - hits.values.first().pitch, 12) })
        assertEquals(p.drums.lanes[0], q.drums.lanes[0])
        assertEquals(64, q.drums.steps)
    }
}
