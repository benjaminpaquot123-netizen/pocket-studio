package com.pocketstudio.model

import com.pocketstudio.model.video.VideoPlanner
import org.junit.Test
import org.junit.Assert.assertEquals

/** Lot C18T-27, V1-219: « J'ouvre le partage sans voix enregistrée : aucune partie ne porte « ta voix ». » */
class C18t27VideoTest {
    /** Intro then Drop, four bars each; [clip] on an audio track, in the Intro. */
    private fun song(clip: AudioClip?) = Project(
        drums = DrumPattern().toggle(0, 0), song = listOf(SongPart(scene = 0, repeats = 1), SongPart(scene = 1, repeats = 1)),
        audioTracks = listOf(AudioTrack(0, "Audio 1", clip = clip)),
    )

    @Test
    fun anImportedSoundIsNotTheVoice() =
        assertEquals(-1, VideoPlanner.voicePart(song(AudioClip("a.wav", "Boucle disco", seconds = 8.0, scene = 0))))

    @Test
    fun aSeparatedVoiceIsNotTheUsersOwn() =
        assertEquals(-1, VideoPlanner.voicePart(song(AudioClip("a.wav", "Voix", seconds = 8.0, scene = 0))))

    @Test
    fun aSoundNamedAfterAPieceIsNotATake() =
        assertEquals(-1, VideoPlanner.voicePart(song(AudioClip("a.wav", "Prise de son", seconds = 8.0, scene = 0))))

    @Test
    fun controlATakeIsTheVoice() {
        assertEquals(0, VideoPlanner.voicePart(song(AudioClip("a.wav", "Prise 14:32", seconds = 8.0, scene = 0, take = 3))))
        assertEquals("renamed", 0, VideoPlanner.voicePart(song(AudioClip("a.wav", "Mon couplet", seconds = 8.0, scene = 0, take = 3))))
        assertEquals("before the takes had numbers", 0, VideoPlanner.voicePart(song(AudioClip("a.wav", "Prise 9:05", seconds = 8.0, scene = 0))))
    }

    @Test
    fun controlWithoutAClipThereIsNone() = assertEquals(-1, VideoPlanner.voicePart(song(null)))
}
