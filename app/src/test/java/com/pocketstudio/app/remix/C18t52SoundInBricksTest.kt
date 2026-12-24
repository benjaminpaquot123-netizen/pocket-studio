package com.pocketstudio.app.remix

import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.audioPlays
import org.junit.Assert.assertEquals
import org.junit.Test

/** C18-live-16: a sound that plays in every brick can be kept out of one of them, however many there are. */
class C18t52SoundInBricksTest {
    private val everywhere = AudioClip("v.wav", "Voix", seconds = 2.0)

    private fun bricks(clip: AudioClip) = Project(
        scenes = listOf(Scene("A"), Scene("B"), Scene("C")),
        song = listOf(SongPart(0), SongPart(1), SongPart(2)),
        audioTracks = listOf(AudioTrack(0, "Voix", clip = clip)),
    )

    @Test
    fun aSoundKeptOutOfOneOfThreeBricksPlaysInTheOthers() {
        val clip = everywhere.copy(notIn = setOf(1)).sanitized()
        assertEquals(listOf(true, false, true), (0..2).map { clip.belongsTo(it) })
    }

    @Test
    fun aSoundOfOneBrickOrOfTheSongIsKeptOutOfNone() {
        assertEquals(emptySet<Int>(), everywhere.copy(scene = 1, notIn = setOf(1)).sanitized().notIn)
        assertEquals(emptySet<Int>(), everywhere.copy(song = true, notIn = setOf(1)).sanitized().notIn)
    }

    @Test
    fun controlASoundWithoutABrickPlaysInAll() {
        assertEquals(listOf(true, true, true), (0..2).map { bricks(everywhere).audioTracks[0].clip!!.belongsTo(it) })
    }
}
