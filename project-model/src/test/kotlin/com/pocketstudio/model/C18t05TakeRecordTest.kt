package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-05: a performance's record follows its track and its pads' sounds (C18-live-81, 84). */
class C18t05TakeRecordTest {
    private val base = Project().addAudioTrack("Pads live")!!.addAudioTrack("Voix")!!
    private val pads = base.audioTracks.first().id
    private val voice = base.audioTracks.last().id
    private val project = base.copy(
        padLive = PadLive.newProject().padLive.copy(
            take = PadTakeRecord(pads, 0, 16, 120.0, listOf(PadSpanRecord(0, 0.0, 16.0, 1f), PadSpanRecord(8, 4.0, -1.0, 1f)),
                mapOf(0 to LiveClip("basse.wav", "Basse", 4), 8 to LiveClip("klaxon.wav", "Klaxon", 1, oneShot = true))),
        ),
    )

    @Test
    fun theTrackDeletedTakesItsRecordAway() = assertNull(project.removeAudioTrack(pads).padLive.take)

    @Test
    fun controlAnotherTrackDeletedKeepsIt() = assertNotNull(project.removeAudioTrack(voice).padLive.take)

    @Test
    fun theSoundsOfTheTakeAreTheProjectsSounds() =
        assertTrue("${project.sampleFiles}", project.sampleFiles.containsAll(setOf("basse.wav", "klaxon.wav")))

    /** A lost sound is counted missing once; its pad stays among the pads played, so the share can name it. */
    @Test
    fun aLostSoundLeavesItsPadInTheTake() {
        val left = project.withoutSounds(setOf("klaxon.wav"))
        assertTrue("${left.sampleFiles}", "klaxon.wav" !in left.sampleFiles)
        assertEquals(listOf(0, 8), left.padLive.take!!.pads)
        assertTrue("basse.wav" in left.sampleFiles)
    }
}
