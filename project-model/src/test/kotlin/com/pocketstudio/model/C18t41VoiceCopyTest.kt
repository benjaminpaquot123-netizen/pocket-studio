package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18T-41, AIL-13: a brick duplicated with the voice recorded in it. */
class C18t41VoiceCopyTest {
    private fun duplicated(): Project {
        val drums = DrumPattern().toggle(0, 0)
        val voice = AudioTrack(0, "Voix", clip = AudioClip("v.wav", "Prise 1", seconds = 2.0, scene = 0))
        return Project(scenes = listOf(Scene("A", drums)), scene = 0, drums = drums, audioTracks = listOf(voice)).sanitized().copySceneTo(1)
    }

    @Test fun aBrickDuplicatedKeepsTheVoiceRecordedInIt() = assertTrue(duplicated().audioTracks.any { it.clip?.belongsTo(1) == true })

    @Test fun controlABrickDuplicatedKeepsItsBeat() = duplicated().let { p ->
        assertTrue(p.scenes[1].drums.lanes[0].hits.containsKey(0))
        assertEquals("the voice stays in the brick copied", 1, p.audioTracks.count { it.clip?.belongsTo(0) == true })
    }

    /** One part of a brick with a voice, a kick and a bass line, in a song. */
    private fun song(muted: Set<String> = emptySet()): Project {
        val drums = DrumPattern().toggle(0, 0)
        val voice = AudioTrack(0, "Voix", clip = AudioClip("v.wav", "Prise 1", seconds = 2.0, scene = 0))
        val melody = NoteClip(notes = listOf(Note(0, 96, 72)))
        return Project(scenes = listOf(Scene("A", drums, label = "Drop")), scene = 0, drums = drums, synthNotes = melody, song = listOf(SongPart(0, 2, muted)), audioTracks = listOf(voice)).sanitized()
    }

    /** The audio tracks heard in part [part] of the song. */
    private fun Project.heard(part: Int) = audioTracks.filter { it.clip != null && audioPlays(it.id, song[part]) }.map { it.id }

    private val gestures = listOf<Pair<String, (Project) -> Project>>(
        "Variation" to { p -> p.variationOfPart(0) }, "Break" to { p -> p.breakAfter(0) }, "Fin" to { p -> p.withEnding() },
    )

    /** These gestures already play the brick's own take: a copy of it on a track more was the same voice twice at once. */
    @Test fun aPartMadeFromAnotherPlaysItsVoiceOnce() = gestures.forEach { (name, make) ->
        val p = make(song())
        assertTrue("$name made its part", p != song())
        assertEquals("$name: ${p.audioTracks.map { it.name }}", listOf(0), p.heard(p.song.lastIndex))
    }

    @Test fun aVoiceMutedInThePartStaysMutedInTheOneMadeFromIt() = gestures.forEach { (name, make) ->
        val p = make(song(muted = setOf(SongPart.audio(0))))
        assertTrue("$name made its part", p.allScenes.size > 1)
        assertEquals(name, emptyList<Int>(), p.heard(p.song.lastIndex))
    }

    /** The energy's layers, a « Couplet », a song's sections made bricks: nobody asked for a voice more. */
    @Test fun noAudioTrackIsMadeUnasked() {
        val made = listOf(
            "Énergie" to song().withPartEnergy(0, 4), "Couplet" to song().withCouplet(),
            "Parties du morceau" to song().copy(song = emptyList()).withSongSections(listOf(SongSection("Intro", 0, 4), SongSection("Refrain", 4, 4)))!!,
        )
        made.forEach { (name, p) ->
            assertTrue("$name made a brick", p.allScenes.size > 1)
            assertEquals(name, listOf("Voix"), p.audioTracks.map { it.name })
        }
    }
}
