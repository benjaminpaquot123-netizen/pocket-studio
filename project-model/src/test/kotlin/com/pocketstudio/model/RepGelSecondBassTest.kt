package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** REP-GEL, S-59-2: a second bass made a line of its own by hand stays as it was left when it is unticked, then ticked again. */
class RepGelSecondBassTest {
    private fun Project.notesOf(id: Int) = allScenes.map { s -> (if (id == 0) s.synthNotes else s.trackNotes[id])?.notes }

    private fun built(style: StarterWizard.Style): Project =
        StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }).sanitized()

    /** The songs of the assistant that have a track [name], that track's notes moved by [steps] of the scale in the bars [where] says. */
    private fun songs(name: String, steps: Int, where: (Int) -> Boolean): Map<String, Pair<Project, Int>> =
        StarterWizard.STYLES.mapNotNull { style ->
            val song = ChordTrack.withProgression(built(style), Progression.Epic)
            val id = song.instrumentTracks.firstOrNull { it.name == name }?.id ?: return@mapNotNull null
            val bar = song.stepsPerBar * NoteClip.TICKS_PER_STEP
            val scenes = song.allScenes.mapIndexed { i, s ->
                val chords = ChordTrack.chordsOf(song, i)
                val clip = s.trackNotes[id] ?: return@mapIndexed s
                s.copy(trackNotes = s.trackNotes + (id to clip.copy(notes = clip.notes.map { n ->
                    val b = n.start / bar
                    if (where(b)) n.copy(pitch = song.harmony.shiftDiatonic(n.pitch, steps, chords[b % chords.size])) else n
                })))
            }
            style.id to (song.showing(scenes, song.scene).sanitized() to id)
        }.toMap().also { assertTrue("some song has $name", it.isNotEmpty()) }

    /** Unticked, then ticked with nothing else done: no note moves. */
    private fun untouched(name: String, steps: Int, where: (Int) -> Boolean) {
        val songs = songs(name, steps, where)
        val lost = songs.filterValues { (p, id) -> ChordTrack.withFollow(ChordTrack.withFollow(p, id, false), id, true).notesOf(id) != p.notesOf(id) }
        assertEquals("of ${songs.size}", emptySet<String>(), lost.keys)
    }

    /** Unticked, the chords changed, then ticked: it is where it would be had it followed all along. */
    private fun followsAgain(name: String, steps: Int, where: (Int) -> Boolean) {
        val songs = songs(name, steps, where)
        val lost = songs.flatMap { (style, song) ->
            val (p, id) = song
            Progression.entries.filter { pr ->
                val back = ChordTrack.withFollow(ChordTrack.withProgression(ChordTrack.withFollow(p, id, false), pr), id, true)
                back.notesOf(id) != ChordTrack.withProgression(p, pr).notesOf(id)
            }.map { "$style $it" }
        }
        assertEquals("of ${songs.size * Progression.entries.size}", emptyList<String>(), lost)
    }

    @Test
    fun aSecondBassInThirdsStaysInThirds() = untouched(StarterWizard.BASS_SWITCH_TRACK, 2) { true }

    @Test
    fun aSecondBassAnOctaveUpStaysThere() = untouched(StarterWizard.BASS_SWITCH_TRACK, 7) { true }

    @Test
    fun aBarOfTheSecondBassChangedByHandStays() = untouched(StarterWizard.BASS_SWITCH_TRACK, 3) { it == 1 }

    @Test
    fun aBarOfTheSubChangedByHandStays() = untouched(StarterWizard.SUB_TRACK, 2) { it == 0 }

    @Test
    fun inThirdsItFollowsNewChordsInThirds() = followsAgain(StarterWizard.BASS_SWITCH_TRACK, 2) { true }

    @Test
    fun anOctaveUpItFollowsNewChordsThere() = followsAgain(StarterWizard.BASS_SWITCH_TRACK, 7) { true }

    @Test
    fun aBarChangedByHandFollowsNewChordsAsItWas() = followsAgain(StarterWizard.BASS_SWITCH_TRACK, 3) { it == 1 }
}
