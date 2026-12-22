package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: what an action forgets on its way (kept takes, kept versions). Red on the frozen code. */
class Cherche18RythmeModelOublisTest {
    private fun twoTakes(): Project {
        val p = Project(drums = DrumPattern().toggle(0, 0), scenes = listOf(Scene("A", DrumPattern().toggle(0, 0)), Scene("B", DrumPattern().toggle(1, 4))), song = listOf(SongPart(0), SongPart(1)))
        val now = AudioClip("b.wav", "Prise 2", song = true, start = 16)
        return p.copy(audioTracks = listOf(AudioTrack(0, "Voix", clip = now, previous = AudioClip("a.wav", "Prise 1", song = true, start = 16)))).sanitized()
    }

    private fun Project.start() = audioTracks.single().clip!!.start

    /** Control: the take that plays follows a part put before it; without that, the other take is at the same place. */
    @Test
    fun control_theTakePlayingFollowsThePartPutBeforeIt() {
        assertEquals(16, twoTakes().chooseTake(0, 0).start())
        assertEquals(32, twoTakes().insertSongPart(0, 0).start())
    }

    @Test
    fun theOtherTakeFollowsThePartPutBeforeIt() {
        assertEquals("the other take, chosen after", 32, twoTakes().insertSongPart(0, 0).chooseTake(0, 0).start())
    }

    private fun voiceOnA(): Project {
        val a = Scene("A", DrumPattern().toggle(0, 0))
        return Project(drums = a.drums, scenes = listOf(a, Scene("B", DrumPattern().toggle(1, 4))), song = listOf(SongPart(0), SongPart(1)),
            audioTracks = listOf(AudioTrack(0, "Voix", clip = AudioClip("v.wav", "Voix", scene = 0)))).sanitized()
    }

    /** « A » is the part with the kick, « B » the one with the snare, wherever they are. */
    private fun Project.partOfTheVoice(): String {
        val d = allScenes[audioTracks.single().clip!!.scene!!].drums
        return if (d == d.toggle(0, 0).toggle(0, 0) && d.toggle(0, 0) == DrumPattern()) "A" else "B"
    }

    /** Control: A and B swapped, the voice stays with A; a version put back without a swap too. */
    @Test
    fun control_theVoiceStaysWithItsPart() {
        assertEquals("A", voiceOnA().moveScene(0, 1).partOfTheVoice())
        assertEquals("A", voiceOnA().withVersionKept(SongVersion.BEFORE_TAKE, 1L).restoreVersion(0, 2L).partOfTheVoice())
    }

    @Test
    fun aVersionPutBackAfterASwapKeepsTheVoiceOnItsPart() {
        val p = voiceOnA().withVersionKept(SongVersion.BEFORE_TAKE, 1L)
        assertTrue("a version is kept", p.songVersions.isNotEmpty())
        assertEquals("A", p.moveScene(0, 1).restoreVersion(0, 2L).partOfTheVoice())
    }
}
