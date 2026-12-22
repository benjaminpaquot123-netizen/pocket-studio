package com.pocketstudio.app.rhythm

import com.pocketstudio.model.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, rhythm: « Piste par piste » and a take that belongs to another scene. */
class Cherche18RythmeFichiersTest {
    /** Drums in scene A (shown), a voice taken in scene [scene]. */
    private fun voiceIn(scene: Int): Project {
        val p = Project(scenes = listOf(Scene("A"), Scene("B")), drums = DrumPattern().toggle(0, 0)).sanitized().addAudioTrack("Voix")!!
        val id = p.audioTracks.last().id
        return p.copy(audioTracks = p.audioTracks.map { if (it.id == id) it.copy(clip = AudioClip("v.wav", "Voix", seconds = 2.0, scene = scene)) else it })
    }

    private fun names(p: Project) = mapOf(AudioTrack.mixerChannel(p.audioTracks.last().id) to "Voix")

    /** Control: a voice of the scene shown has its file. */
    @Test
    fun control_aVoiceOfTheSceneShownHasItsFile() {
        val p = voiceIn(0)
        assertTrue(p.audioPlays(p.audioTracks.last().id, null))
        assertEquals(listOf("batterie", "voix"), stemExports(p, song = false).map { it.first })
        assertEquals(emptyList<String>(), stemSkips(p, false, names(p)))
    }

    /** The voice of scene B is not heard in scene A: no silent file, and it is said « (vide) ». */
    @Test
    fun aVoiceOfAnotherSceneMakesNoSilentFile() {
        val p = voiceIn(1)
        assertTrue("not heard", !p.audioPlays(p.audioTracks.last().id, null))
        assertEquals(listOf("batterie"), stemExports(p, song = false).map { it.first })
        assertEquals(listOf("Voix (vide)"), stemSkips(p, false, names(p)))
    }

    /** The same with a song that only plays scene A. */
    @Test
    fun aVoiceOfASceneTheSongNeverPlaysMakesNoSilentFile() {
        val p = voiceIn(1).copy(song = listOf(SongPart(0)))
        assertTrue("not heard", !p.audioPlays(p.audioTracks.last().id, p.song[0]))
        assertEquals(listOf("batterie"), stemExports(p, song = true).map { it.first })
    }

    private fun riserIn(scene: Int) = Project(scenes = listOf(Scene("A"), Scene("B")), drums = DrumPattern().toggle(0, 0),
        automation = listOf(AutomationLane(AutoTarget.live(AutoTarget.LIVE_RISER), mode = AutomationLane.PER_SCENE,
            sceneValues = mapOf(scene to List(AutomationLane.STEPS) { 0.8f })))).sanitized()

    @Test
    fun control_aRiserOfTheSceneShownHasItsFile() =
        assertEquals(listOf("batterie", LIVE_FX_STEM_LABEL), stemExports(riserIn(0), song = false).map { it.first })

    /** A riser drawn in scene B only: no silent « effets-live » for scene A. */
    @Test
    fun aRiserOfAnotherSceneMakesNoSilentFile() =
        assertEquals(listOf("batterie"), stemExports(riserIn(1), song = false).map { it.first })
}
