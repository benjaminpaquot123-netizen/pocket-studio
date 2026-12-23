package com.pocketstudio.app.rhythm

import com.pocketstudio.app.ui.mixerStrips
import com.pocketstudio.model.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-72: the files of « Piste par piste », the tracks it says have none, and the files' names. */
class C18t72StemFilesTest {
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

    private fun song(notes: Boolean): Project {
        val p = Project(name = "x", song = listOf(SongPart(0)), scenes = listOf(Scene("A"))).sanitized().addTrack("Basse", 0)!!
        val t = p.tracks.last()
        return if (notes) p.withTrack(t.copy(notes = NoteClip(16, listOf(Note(0, 24, 60))))) else p
    }

    private fun skips(p: Project) = stemSkips(p, true, mixerStrips(p).associate { it.ch to DefaultNames.shown(it.name) })

    @Test
    fun control_anEmptyTrackIsSaidEmpty() = skips(song(false)).let { assertTrue("$it", "Basse (vide)" in it) }

    @Test
    fun control_aTrackWithNotesIsNotListed() = skips(song(true)).let { s -> assertFalse("$s", s.any { "Basse" in it }) }

    @Test
    fun aFrozenTrackFullOfNotesIsNotSaidEmpty() {
        val p = song(true)
        val f = Freeze.frozen(p, p.tracks.last().id, "a.wav", 4.0, "❄ Basse")!!
        assertTrue("its sound has a file: ${stemExports(f, true).map { it.first }}", stemExports(f, true).any { "basse" in it.first })
        val s = skips(f)
        assertFalse("$s", "Basse (vide)" in s)
    }

    /** The same for the first track, whose strip is not in the tracks' list. */
    @Test
    fun theFirstTrackFrozenIsNotSaidEmpty() {
        val p = Project(name = "x", song = listOf(SongPart(0)), scenes = listOf(Scene("A")), synthNotes = NoteClip(16, listOf(Note(0, 24, 60)))).sanitized()
        val f = Freeze.frozen(p, 0, "a.wav", 4.0, "Basse")!!
        val s = stemSkips(f, true, mapOf(InstrumentTrack.mixerChannel(0) to "Synthé"))
        assertEquals("$s", emptyList<String>(), s)
    }

    /** A frozen track's file has its name, without a number. */
    @Test
    fun aFrozenTracksStemHasItsPlainName() {
        val p = Project(name = "x", song = listOf(SongPart(0)), scenes = listOf(Scene("A"))).sanitized().addTrack("Mélodie", 0)!!
        val t = p.tracks.last()
        val full = Freeze.frozen(p.withTrack(t.copy(notes = NoteClip(16, listOf(Note(0, 24, 60))))), t.id, "a.wav", 4.0, "Mélodie")!!
        val exports = stemExports(full, true)
        assertTrue("files ${exports.map { it.first }}", exports.any { it.first == "mélodie" })
    }

    /** Another track that has the frozen one's name still gets a file of its own. */
    @Test
    fun aFrozenTrackAndAnotherOfItsNameHaveTwoFiles() {
        val p = Project(name = "x", song = listOf(SongPart(0)), scenes = listOf(Scene("A"))).sanitized().addTrack("Mélodie", 0)!!
        val t = p.tracks.last()
        val full = Freeze.frozen(p.withTrack(t.copy(notes = NoteClip(16, listOf(Note(0, 24, 60))))), t.id, "a.wav", 4.0, "Mélodie")!!.addTrack("Mélodie", 0)!!
        val again = full.withTrack(full.tracks.last().copy(notes = NoteClip(16, listOf(Note(0, 24, 60)))))
        val files = stemExports(again, true).map { it.first }
        assertEquals("$files", setOf("mélodie", "mélodie-2"), files.toSet())
    }

    @Test
    fun control_theFileSaysTheTracksName() = assertEquals("mélodie-2", trackFileWord("Mélodie 2"))

    @Test
    fun theFileSaysTheTracksNameInHindi() = assertEquals("हिंदी", trackFileWord("हिंदी"))

    /** Entire: a long name is never cut inside a letter and its sign. */
    @Test
    fun aLongHindiNameIsNotCutInsideALetter() = assertEquals("a" + "हि".repeat(11), trackFileWord("a" + "हि".repeat(24)))

    @Test
    fun aNameWithADotAndNoExtensionIsKeptWhole() = assertEquals("v1.2 kick", PadSamples.nameFrom("v1.2 kick"))

    @Test
    fun control_theExtensionLeaves() {
        assertEquals("v1.2 kick", PadSamples.nameFrom("v1.2 kick.wav"))
        assertEquals("Kick lourd", PadSamples.nameFrom("Kick lourd.WAV"))
    }

    /** A song's own sound (not a scene's) is silent when the scene is exported alone. */
    @Test
    fun aVoiceOfTheSongMakesNoSilentFileInASceneExport() {
        val p = voiceIn(0).let { p -> p.copy(audioTracks = p.audioTracks.map { t -> t.copy(clip = t.clip?.copy(song = true)) }, song = listOf(SongPart(0))) }
        assertEquals(listOf("batterie"), stemExports(p, song = false).map { it.first })
        assertEquals(listOf("batterie", "voix"), stemExports(p, song = true).map { it.first })
    }

    /** The song that never plays the riser's scene has no such file; the one that plays it does. */
    @Test
    fun aRiserOfASceneTheSongNeverPlaysMakesNoSilentFile() {
        assertEquals(listOf("batterie"), stemExports(riserIn(1).copy(song = listOf(SongPart(0))), song = true).map { it.first })
        assertTrue(hasLiveNoises(riserIn(1).copy(song = listOf(SongPart(0), SongPart(1))), true))
    }

    /** A riser drawn after the end of the scene's loop is never reached. */
    @Test
    fun aRiserAfterTheLoopsEndMakesNoSilentFile() {
        val late = Project(scenes = listOf(Scene("A")), drums = DrumPattern().toggle(0, 0),
            automation = listOf(AutomationLane(AutoTarget.live(AutoTarget.LIVE_RISER)).withPoint(20, 0.8f))).sanitized()
        assertEquals(16, late.drums.steps)
        assertEquals(listOf("batterie"), stemExports(late, song = false).map { it.first })
        assertTrue("the lane's own length reaches it", hasLiveNoises(late.copy(automation = late.automation.map { it.copy(loopSteps = 32) }), false))
    }

    /** Without a song, a « Morceau » curve follows the bars from the start: its riser is heard, and has its file. */
    @Test
    fun aSongCurveRiserIsHeardWithoutASong() {
        val lane = AutomationLane(AutoTarget.live(AutoTarget.LIVE_RISER), mode = AutomationLane.SONG).withSongPoint(0, 0f).withSongPoint(1, 0.8f)
        val p = Project(scenes = listOf(Scene("A")), drums = DrumPattern().toggle(0, 0), automation = listOf(lane)).sanitized()
        assertTrue("no song", p.song.isEmpty())
        assertEquals(listOf("batterie", LIVE_FX_STEM_LABEL), stemExports(p, song = false).map { it.first })
        assertTrue(hasLiveNoises(p, true))
    }

    /** A part that carries on with the drum loop's second bar plays the riser drawn there, not the one of the first. */
    @Test
    fun aPartThatCarriesOnHearsTheRiserOfItsOwnBars() {
        fun riserAt(step: Int) = Project(scenes = listOf(Scene("A")), drums = DrumPattern(steps = 32).toggle(0, 0),
            song = listOf(SongPart(0, bars = 1, from = mapOf(SongPart.DRUMS to 1))),
            automation = listOf(AutomationLane(AutoTarget.live(AutoTarget.LIVE_RISER)).withPoint(step, 0.8f))).sanitized()
        assertEquals(32, riserAt(20).drums.steps)
        assertEquals(1, riserAt(20).song[0].fromBars(SongPart.DRUMS))
        assertTrue("its second bar is heard", hasLiveNoises(riserAt(20), true))
        assertFalse("its first bar is not", hasLiveNoises(riserAt(4), true))
    }

    /** An emoji's invisible sign is no name: the track's number then. */
    @Test
    fun anEmojiLeavesNoInvisibleSignInTheFilesName() {
        assertEquals("", trackFileWord("\u2764\uFE0F"))
        assertEquals("lead", trackFileWord("\uD83C\uDF9B\uFE0F lead"))
    }
}
