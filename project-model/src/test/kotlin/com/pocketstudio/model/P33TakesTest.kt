package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** P-33: a bar of a voice sung again, where it goes and what the voice keeps. 120 BPM: a sixteenth lasts 0.125 s. */
class P33TakesTest {
    private fun project(clip: AudioClip?) = Project(tempoBpm = 120.0, audioTracks = listOf(AudioTrack(1, "Voix", clip = clip)))
    private fun voice(start: Int) = AudioClip("a.wav", "Prise 21:14", 4.0, start = start, once = true, bpm = 120.0, take = 1)
    private fun again(clip: AudioClip, from: Int = 0, until: Int = 16) =
        PendingTake(1, "new.wav", "Prise 21:20", 4.0, 120.0, replaces = clip.file, punch = PunchIn(clip, from, until))

    /** The clip once [take] is put into the voice as it is now, [lead] seconds before it. */
    private fun Project.redone(take: PendingTake, seconds: Double, lead: Double): AudioClip =
        withPassage(take, passageBase(take)!!, "whole.wav", seconds, lead).audioTracks.single().clip!!

    /** The second its sound begins, from the scene's start. */
    private val AudioClip.heardAt get() = start * 0.125 + offsetMs / 1000.0

    @Test
    fun aVoiceMovedToTheFirstBarWhileItsBarIsSungAgainIsNotLate() {
        // S-02-1: the voice begins on step 8, « Commence à la mesure 1 » is touched while its first bar is sung again.
        val old = voice(8)
        val now = old.copy(start = 0, gain = 0.5f)
        val c = project(now).redone(again(old), 5.0, 1.0)
        assertEquals("the sound sung from the bar line begins on it", 0.0, c.heardAt, 1e-4)
        assertEquals("what was set meanwhile stays", 0.5f, c.gain)
        assertEquals("the voice as it was moved is a take", now, project(now).withPassage(again(old), old, "w.wav", 5.0, 1.0).audioTracks.single().previous)
    }

    @Test
    fun aVoiceMovedAwayKeepsItsNewPlace() {
        val old = voice(8)
        assertEquals("a bar later", 2.0, project(old.copy(start = 24)).redone(again(old), 5.0, 1.0).heardAt, 1e-4)
        assertEquals("not before the scene", 0.0, project(old).redone(again(old), 5.0, 1.0).heardAt, 1e-4)
        // Its second bar sung again: nothing is put before it, wherever it was moved.
        val first = voice(16)
        assertEquals(0.0, project(first.copy(start = 0)).redone(again(first, 16, 32), 4.0, 0.0).heardAt, 1e-4)
    }

    private fun loop(start: Int) = AudioClip("a.wav", "Boucle", 2.0, start = start, loopSteps = 16, bpm = 120.0)

    @Test
    fun aLoopThatBeginsInsideABarKeepsItsLength() {
        // N-02-1: it plays from step 8 every bar; its first bar sung again, it still comes back every bar.
        val old = loop(8)
        val c = project(old).redone(again(old), 3.0, 1.0)
        assertEquals(0, c.start)
        assertEquals(16, c.loopSteps)
    }

    @Test
    fun aBarSungWhollyBeforeALoopStillMakesRoomForIt() {
        // As before: kept a bar long, the loop itself would never be heard.
        val old = loop(16)
        val c = project(old).redone(again(old), 4.0, 2.0)
        assertEquals(0, c.start)
        assertEquals(32, c.loopSteps)
    }

    @Test
    fun aVoiceSungIntoALoopNoLongerFollowsTheTempo() {
        // S-74-9: at the project's tempo the bar goes into the loop; at another one afterwards, the voice in it is not stretched.
        val old = loop(0).copy(fit = true)
        assertTrue("before", old.stretchedTo(140.0))
        val p = project(old)
        val c = p.redone(again(old), 2.0, 0.0)
        assertFalse(c.stretchedTo(140.0))
        assertEquals("the loop as it was still follows", old, p.withPassage(again(old), old, "w.wav", 2.0, 0.0).audioTracks.single().previous)
    }

    /** S-55-2 (already so): a passage sung again is named as it was sung, hour included, and the voice before keeps its own. */
    @Test
    fun aPassageSungAgainKeepsItsNameAndItsHour() {
        val old = voice(0)
        val t = project(old).let { it.withPassage(again(old), old, "w.wav", 4.0, 0.0) }.audioTracks.single()
        assertEquals("Prise 21:20", t.clip!!.name)
        assertEquals("Prise 21:14", t.previous!!.name)
    }
}
