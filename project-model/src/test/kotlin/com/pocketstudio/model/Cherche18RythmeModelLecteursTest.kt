package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18-rythme: a length or a flag that one reader takes into account and another one forgets. */
class Cherche18RythmeModelLecteursTest {
    private fun hits(vararg at: Int) = at.associateWith { Hit() }
    private fun pattern(steps: Int, lane: Int, h: Map<Int, Hit>, length: Int = 0): DrumPattern {
        val d = DrumPattern(steps = steps)
        return d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == lane) l.copy(hits = h, length = length) else l })
    }

    // --- A frozen track, and a part whose length changed

    private fun frozenSong(): Project {
        val p = Project(drums = pattern(16, 0, hits(0))).syncScenes()
        val two = p.copy(scenes = listOf(p.allScenes[0], p.allScenes[0].copy(label = "Deux")), song = listOf(SongPart(0), SongPart(1))).sanitized()
        return Freeze.frozen(two, 0, "gel.wav", 4.0, "Gel")!!
    }

    @Test
    fun aFrozenTrackIsSaidStaleWhenAPartGotLonger() {
        val f = frozenSong()
        val longer = f.copy(drums = f.drums.withSteps(32)).syncScenes().sanitized()
        assertEquals("the first part got longer", 2 * f.partSteps(f.song[0]), longer.partSteps(longer.song[0]))
        assertTrue("the song changed since the freeze", Freeze.isStale(longer, 0))
    }

    @Test
    fun control_aFrozenTrackIsSaidStaleWhenTheTempoChanged() {
        val f = frozenSong()
        assertFalse("nothing changed", Freeze.isStale(f, 0))
        assertTrue("another tempo", Freeze.isStale(f.copy(tempoBpm = f.tempoBpm + 10), 0))
    }

    // --- « Fill à la fin » and a pad with its own loop

    private fun fillHits(d: DrumPattern): Set<Int> {
        val p = Project(drums = d).syncScenes().copy(song = listOf(SongPart(0, repeats = 2))).sanitized()
        val out = p.fillAtEnd(0, "Techno")
        return out.allScenes.first { it.label == PartIntents.FILL_LABEL }.drums.lanes[6].hits.keys
    }

    @Test
    fun aFillKeepsThePadThatLoopsOnItsOwn() {
        assertEquals(setOf(2, 6, 10, 14), fillHits(pattern(32, 6, hits(2), length = 4)))
    }

    @Test
    fun control_aFillKeepsTheSameHitsWrittenOut() {
        assertEquals(setOf(2, 6, 10, 14), fillHits(pattern(32, 6, hits(2, 6, 10, 14, 18, 22, 26, 30))))
    }

    // --- The part held under the finger

    @Test
    fun aPadsOwnLoopIsAnEditOfTheSceneShown() {
        val p = Project(drums = pattern(16, 2, hits(0, 4)))
        assertTrue(editedShownScene(p, p.copy(drums = p.drums.withLaneLength(2, 12))))
    }

    @Test
    fun control_aHitAndThePatternsLengthAreEditsOfTheSceneShown() {
        val p = Project(drums = pattern(16, 2, hits(0, 4)))
        assertTrue(editedShownScene(p, p.copy(drums = p.drums.toggle(0, 4))))
        assertTrue(editedShownScene(p, p.copy(drums = p.drums.withSteps(32))))
        assertFalse(editedShownScene(p, p.copy(tempoBpm = p.tempoBpm + 10)))
    }

    // --- A voice recorded over a loop that follows the tempo

    private fun retaken(fit: Boolean): AudioClip {
        val loop = AudioClip("boucle.wav", "Boucle", seconds = 4.8, loopSteps = 32, bpm = 100.0, fit = fit, scene = 0)
        val p = Project(audioTracks = listOf(AudioTrack(0, "Voix", clip = loop)))
        val q = p.withTake(PendingTake(0, "prise.wav", "Prise", seconds = 4.0, bpm = 120.0, replaces = "boucle.wav", scene = 0))
        return q.audioTracks.first { it.id == 0 }.clip!!.also { assertEquals("prise.wav", it.file) }
    }

    @Test
    fun aVoiceRecordedOverALoopKeepsItsSpeed() {
        assertFalse("a take is not stretched when the tempo changes", retaken(fit = true).follows)
    }

    @Test
    fun control_aVoiceRecordedOverAnotherSoundKeepsItsSpeed() {
        assertFalse(retaken(fit = false).follows)
    }

    // --- C18-rythme-22, heard: a loop that follows the tempo, « une fois par partie »

    private fun once(fit: Boolean) = AudioClip("boucle.wav", "Boucle", seconds = 4.8, loopSteps = 32, once = true, bpm = 100.0, fit = fit)

    @Test
    fun aLoopThatFollowsTheTempoComesBackWithEachPassOfItsScene() {
        assertEquals(32, once(true).engineLoopSteps(32, 140.0))
    }

    @Test
    fun control_atItsOwnTempoItComesBackWithEachPass() {
        assertEquals(32, once(true).engineLoopSteps(32, 100.0))
        assertEquals("not stretched: it needs two passes", 64, once(false).engineLoopSteps(32, 140.0))
    }
}
