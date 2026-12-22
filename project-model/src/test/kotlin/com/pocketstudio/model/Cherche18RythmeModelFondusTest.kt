package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: a fade falls on its part whatever the curve's points, and what is added after an ending is heard. */
class Cherche18RythmeModelFondusTest {
    /** « Intro » 4 bars, « Drop » 4, « Intro » 2. */
    private fun song(): Project {
        val p = Project(drums = DrumPattern().toggle(0, 0).toggle(5, 2)).sanitized().renameScene(0, "Intro").copySceneTo(1).renameScene(1, "Drop")
        return p.copy(song = listOf(SongPart(0, 4), SongPart(1, 4), SongPart(0, 2))).sanitized()
    }

    private fun Project.withMasterCurve(perBeat: Boolean) = copy(
        automation = listOf(AutomationLane(AutoTarget.masterVolume(), mode = AutomationLane.SONG, songOnly = true, songPerBeat = perBeat).withSongPoint(0, 1f)),
    )

    /** The mix's level at the start of [bar], as the song plays it. */
    private fun Project.level(bar: Int): Float {
        val l = automation.first { it.target == AutoTarget.masterVolume() }
        return l.songValueAtStep(bar * stepsPerBar, songBars * l.pointsPerBar(beatsPerBar), stepsPerBar)!!
    }

    private fun fadesOnlyItsPart(perBeat: Boolean) {
        val p = song().withMasterCurve(perBeat).fadeOut(2)
        assertEquals("bar 4, in the Intro", 1f, p.level(3), 0.01f)
        assertEquals("bar 9, the last part begins", 1f, p.level(8), 0.01f)
        assertEquals("bar 10, faded", PartIntents.FADE_FLOOR, p.level(9), 0.01f)
    }

    @Test
    fun control_aFadeOutOnACurveOfOnePointPerBarFallsOnItsPart() = fadesOnlyItsPart(perBeat = false)

    @Test
    fun aFadeOutOnACurveOfOnePointPerBeatFallsOnItsPart() = fadesOnlyItsPart(perBeat = true)

    private fun made(): Project {
        val style = StarterWizard.style("house")!!
        return StarterWizard.build(
            style, style.lines.associate { it.role to null as PadSample? }, StarterWizard.Mood.Dark,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() },
        )
    }

    private fun levels(p: Project) = (0 until p.songBars).map { "%.2f".format(p.level(it)) }

    @Test
    fun theFadeOutOfTheAssistantsSongIsAtItsEnd() {
        val before = made()
        val start = before.songStepOf(before.song.lastIndex) / before.stepsPerBar
        val p = before.fadeOut(before.song.lastIndex)
        println("before ${levels(before)}\nafter ${levels(p)} last part at bar $start")
        assertEquals("the last bar is faded", PartIntents.FADE_FLOOR, p.level(p.songBars - 1), 0.01f)
        assertEquals("nothing moves before the last part", levels(before).take(start - 1), levels(p).take(start - 1))
    }

    @Test
    fun theFinOfTheAssistantsSongFades() {
        val p = made().withEnding()
        assertEquals(PartIntents.ENDING_LABEL, p.sceneLabel(p.song.last().scene))
        assertEquals("the last bar is faded", PartIntents.FADE_FLOOR, p.level(p.songBars - 1), 0.01f)
    }

    // « Allonger le morceau »: the parts added let the Remix song be heard to its end.

    private fun overrun() = song().copy(remix = Remix(setId = "s", name = "Voix", songBpm = 120.0, seconds = 60.0, atStep = 16, placed = true)).sanitized()

    @Test
    fun control_lengtheningWithoutAFadeKeepsTheMixHeard() {
        val p = overrun().withMasterCurve(false).withSongLengthenedForRemix()
        assertTrue("bars were added", p.songBars > 20)
        assertEquals(1f, p.level(p.songBars - 2), 0.01f)
    }

    @Test
    fun lengtheningAfterAFadeOutKeepsTheRemixSongHeard() {
        val p = overrun().fadeOut(2).withSongLengthenedForRemix()
        assertTrue("bars were added", p.songBars > 20)
        assertEquals("a bar added, before the end", 1f, p.level(p.songBars - 5), 0.01f)
    }

    @Test
    fun lengtheningAfterAFinKeepsTheRemixSongHeard() {
        val p = overrun().withEnding().withSongLengthenedForRemix()
        assertTrue("bars were added", p.songBars > 20)
        println("parts ${p.song.map { p.sceneLabel(it.scene) }}")
        assertEquals("the first bar added", 1f, p.level(20), 0.01f)
    }

    // A Live take « Ajouter à la suite ».

    private fun Project.heardBars() = (0 until songBars).count { level(it) > 0.99f }

    /** Wherever the parts of the take go (after the ending or before it), their bars are heard. */
    private fun appendedIsHeard(p: Project) {
        val w = p.writeTake(PerformanceTake(0, LiveState.on(0, 0)), 64, append = true).project
        val added = w.songBars - p.songBars
        assertEquals("bars added", 4, added)
        assertTrue("bars heard: ${p.heardBars()} before, ${w.heardBars()} after $added more", w.heardBars() >= p.heardBars() + added - 1)
    }

    @Test
    fun control_aTakeAddedAfterAPlainSongIsHeard() = appendedIsHeard(song().withMasterCurve(false))

    @Test
    fun aTakeAddedAfterAFinIsHeard() = appendedIsHeard(song().withEnding())

    @Test
    fun aTakeAddedAfterAFadeOutIsHeard() = appendedIsHeard(song().fadeOut(2))
}
