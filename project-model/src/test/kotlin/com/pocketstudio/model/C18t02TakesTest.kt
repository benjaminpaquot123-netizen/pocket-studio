package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** C18T-02: where a take goes, which one it replaces, and what a waiting passage becomes at the next opening. */
class C18t02TakesTest {
    @get:Rule val tmp = TemporaryFolder()

    /** 120 BPM: a sixteenth lasts 0.125 s. Two scenes of 2 bars, the song A B A (parts on steps 0, 32, 64). */
    private fun song(vararg tracks: AudioTrack) = Project(
        tempoBpm = 120.0, drums = Project().drums.copy(steps = 32), scenes = List(2) { Scene(drums = Project().drums.copy(steps = 32)) },
        song = listOf(SongPart(0), SongPart(1), SongPart(0)), audioTracks = tracks.toList(),
    )
    private fun voice(start: Int, seconds: Double = 4.0, file: String = "a.wav") =
        AudioClip(file, "Prise", seconds = seconds, start = start, song = true, once = true, bpm = 120.0, take = 1)

    @Test
    fun theSongIsTheOneTheTestsCountOn() = assertEquals(listOf(0, 32, 64), (0..2).map { song().songStepOf(it) })

    @Test
    fun aTakeSungAheadOfItsPartIsThatPartsVoice() {
        val p = song()
        // Four sixteenths before part B, sung through it.
        assertTrue(p.samePassage(voice(28), TakeAnchor(true, 32), 0))
        assertTrue(!p.samePassage(voice(28), TakeAnchor(true, 0), 0))
        // A short word at the end of part A stays part A's.
        assertTrue(p.samePassage(voice(28, seconds = 0.4), TakeAnchor(true, 0), 0))
        // Too early to be an anacrusis.
        assertTrue(p.samePassage(voice(20), TakeAnchor(true, 0), 0))
    }

    @Test
    fun onlyTheSamePassageKeepsItsLaterStart() {
        val p = song()
        assertEquals("the same part: the start chosen", 36, p.takeStart(voice(36), TakeAnchor(true, 32), 0))
        assertEquals("from an earlier part: nothing cut", 0, p.takeStart(voice(36), TakeAnchor(true, 0), 0))
        val scene = AudioClip("a.wav", "a", 4.0, start = 16, scene = 1)
        assertEquals("another scene: nothing cut", 0, p.takeStart(scene, TakeAnchor(), 0))
        assertEquals("its own scene", 16, p.takeStart(scene, TakeAnchor(), 1))
        assertEquals("every scene", 16, p.takeStart(scene.copy(scene = null), TakeAnchor(), 0))
    }

    private fun punched(clip: AudioClip) = PendingTake(1, "new.wav", "Prise", 4.0, 120.0, song = true, replaces = clip.file, punch = PunchIn(clip, 0, 16))

    @Test
    fun theVoiceStaysWhereItWasHeardWhenAnEarlierBarIsSung() {
        // C18-moteur-32: the voice starts on step 7 (+20 ms by hand), its bar sung again from step 0.
        val old = voice(7).copy(offsetMs = 20f)
        val lead = 7 * 0.125 + 0.020
        val p = song(AudioTrack(1, "V", clip = old))
        val c = p.withPassage(punched(old), old, "whole.wav", 4.0 + lead, lead).audioTracks.single().clip!!
        assertEquals("the sound begins on the bar line", 0.0, c.start * 0.125 + c.offsetMs / 1000.0, 1e-4)
        assertEquals("« Décaler la prise » stays as it was set", 20f, c.manualOffsetMs)
        assertEquals("the voice as it was is a take", "a.wav", p.withPassage(punched(old), old, "whole.wav", 5.0, lead).audioTracks.single().previous?.file)
        // The clip was moved a bar later while singing: the voice in it stays there.
        val moved = p.withPassage(punched(old), old.copy(start = 23), "whole.wav", 5.0, lead).audioTracks.single().clip!!
        assertEquals(2.0, moved.start * 0.125 + moved.offsetMs / 1000.0, 1e-4)
    }

    @Test
    fun aLoopHoldsTheBarAddedBeforeIt() {
        // P-33, N-02-1 (« Je refais la première mesure d'une boucle qui commence au milieu d'une mesure : elle garde sa longueur,
        // et ses tours restent au même écart »): only a whole bar put before the loop makes it longer, no longer the start of its own bar.
        val old = AudioClip("a.wav", "a", 2.0, start = 16, loopSteps = 16, bpm = 120.0)
        val c = song(AudioTrack(1, "V", clip = old)).withPassage(punched(old), old, "w.wav", 4.0, 2.0).audioTracks.single().clip!!
        assertEquals(0, c.start)
        assertEquals(32, c.loopSteps)
    }

    @Test
    fun aLoopNudgedByHandKeepsItsLengthWhenItsFirstBarIsSungAgain() {
        // The loop starts on its bar, 20 ms late by hand: the 20 ms put before it are no new bar (a silent one each turn).
        val old = AudioClip("a.wav", "a", 2.0, start = 0, loopSteps = 16, bpm = 120.0, offsetMs = 20f)
        val c = song(AudioTrack(1, "V", clip = old)).withPassage(punched(old), old, "w.wav", 2.02, 0.02).audioTracks.single().clip!!
        assertEquals(0, c.start)
        assertEquals(0f, c.offsetMs, 1e-3f)
        assertEquals(16, c.loopSteps)
    }

    @Test
    fun aPassageGoesIntoTheVoiceItWasSungFor() {
        val old = voice(0)
        fun base(clip: AudioClip?) = song(AudioTrack(1, "V", clip = clip)).passageBase(punched(old))?.file
        assertEquals("a.wav", base(old.copy(gain = 0.5f)))
        assertEquals("normalised meanwhile", "loud.wav", base(old.copy(file = "loud.wav")))
        assertEquals("another take chosen", "a.wav", base(old.copy(file = "b.wav", take = 2)))
        assertEquals("emptied", "a.wav", base(null))
        assertNull("no track any more", song().passageBase(punched(old)))
    }

    @Test
    fun aWaitingTakeIsNeverDroppedByANewerOne() {
        val p = song(AudioTrack(1, "V", clip = voice(0, file = "newer.wav").copy(take = 3)))
        val late = PendingTake(1, "late.wav", "Prise", 4.0, 120.0, song = true, replaces = "gone.wav")
        // P-33, S-02-7: « `withTakes`, qui ne sert qu'aux tests, disparaît, et les tests passent par le chemin de l'ouverture. »
        val t = p.withWaitingTake(late).audioTracks.single()
        assertEquals("newer.wav", t.clip?.file)
        assertEquals(listOf("late.wav"), t.otherTakes.map { it.file })
        assertEquals("a number no other take has", 4, t.otherTakes.single().take)
        assertEquals("read twice, once in the takes", t, p.withWaitingTake(late).withWaitingTake(late).audioTracks.single())
    }

    @Test
    fun aPassageNoteKeepsItsSoundsFromTheCleanUp() {
        val folder = tmp.newFolder("p")
        val note = punched(voice(0)).copy(spliced = "whole.wav")
        PendingTakes.write(folder, note)
        assertEquals(setOf("new.wav", "whole.wav", "a.wav"), PendingTakes.files(folder))
    }
}
