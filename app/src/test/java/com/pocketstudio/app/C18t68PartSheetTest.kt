package com.pocketstudio.app

import com.pocketstudio.app.session.PartIntent
import com.pocketstudio.app.session.applyTo
import com.pocketstudio.app.session.partChoices
import com.pocketstudio.app.session.partSheetUi
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.audioPlays
import com.pocketstudio.model.partHeard
import com.pocketstudio.model.partView
import com.pocketstudio.model.withAudioTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-68: the part sheet's buttons keep what the part sounds like. */
class C18t68PartSheetTest {
    /** Kick on 1, a hat on step 3. */
    private val drums = DrumPattern(steps = 16).toggle(0, 0).toggle(5, 2)

    private fun song(vararg names: String, beat: DrumPattern = drums): Project = Project(
        drums = beat, scenes = names.mapIndexed { i, n -> Scene(Scene.NAMES[i], beat, label = n) },
        song = names.indices.map { SongPart(it, 4) },
    ).sanitized()

    private fun Project.touch(intent: PartIntent, index: Int) = intent.applyTo(this, index).sanitized()
    private fun Project.muted(index: Int, vararg keys: String) =
        copy(song = song.mapIndexed { i, part -> if (i == index) part.copy(muted = keys.toSet()) else part }).sanitized()

    @Test
    fun theVoiceStaysOnThePartMadeItsOwnAndOnTheBreak() {
        val base = song("Intro", "Drop").addAudioTrack("Voix")!!
        val track = base.audioTracks.last()
        val p = base.withAudioTrack(track.copy(clip = AudioClip("v.wav", "Prise 1", seconds = 4.0, scene = 0))).let { it.copy(song = it.song + SongPart(0, 2)) }.sanitized()
        assertTrue("control", p.audioPlays(track.id, p.song[2]))
        val variation = p.touch(PartIntent.Variation, 2)
        assertTrue("silent after « Variation »", variation.audioPlays(track.id, variation.song[2]))
        val pause = p.touch(PartIntent.Break(4), 0)
        assertTrue("silent in the break", pause.audioPlays(track.id, pause.song[1]))
    }

    @Test
    fun fillIsHeardOnAPartWithoutDrums() {
        val q = song("Intro").muted(0, SongPart.DRUMS).touch(PartIntent.Fill, 0)
        assertTrue("no fill is heard", q.partView(q.song.last()).drums.lanes.any { it.hits.isNotEmpty() })
        assertFalse("the part keeps its silence", q.song[0].plays(SongPart.DRUMS))
    }

    @Test
    fun fillIsOfferedBeforeAnotherPartsFill() {
        val p = song("Drop 1", "Drop 2").let { it.copy(song = listOf(it.song[0], it.song[1].copy(repeats = 1))) }.touch(PartIntent.Fill, 1)
        assertTrue("greyed out", partChoices(partSheetUi(p, 0)!!).first { it.intent == PartIntent.Fill }.enabled)
    }

    @Test
    fun theBreakAfterAKickAloneIsHeard() {
        val q = song("Intro", beat = DrumPattern(steps = 16).toggle(0, 0)).touch(PartIntent.Break(4), 0)
        assertEquals(2, q.song.size)
        assertTrue("silent bars", q.partHeard(q.song[1]))
    }

    @Test
    fun aFillsBarMadeItsOwnHasItsOwnDrums() {
        val p = song("Intro").touch(PartIntent.Fill, 0)
        val brick = p.song.lastIndex
        val q = p.touch(PartIntent.Variation, brick)
        assertNotEquals(p.song[brick].scene, q.song[brick].scene)
        assertEquals("its drums are its scene's", q.song[brick].scene, q.song[brick].sceneFor(SongPart.DRUMS))
        assertEquals("it sounds as before", p.partView(p.song[brick]).drums.lanes.map { it.hits }, q.partView(q.song[brick]).drums.lanes.map { it.hits })
    }

    /** The bars a build-up adds after a part without drums that ends on its fill: still without drums. */
    @Test
    fun aBuildUpAfterAFillWithoutDrumsBringsNoKickBack() {
        val p = song("Intro", "Drop").muted(0, SongPart.DRUMS).touch(PartIntent.Fill, 0)
        val q = p.touch(PartIntent.BuildUp(4), 2)
        assertEquals("bars were added", p.song.size + 1, q.song.size)
        assertTrue("the kick is back", q.partView(q.song[2]).drums.lanes.all { it.hits.isEmpty() })
    }
}
