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
}
