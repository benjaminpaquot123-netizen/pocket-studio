package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: fades on a part of one bar, and the voice of a part made its own. */
class Cherche18RythmeModelMesureTest {
    private fun song(last: Int): Project {
        val p = Project(drums = DrumPattern().toggle(0, 0).toggle(5, 2)).sanitized().renameScene(0, "Intro").copySceneTo(1).renameScene(1, "Drop")
        return p.copy(song = listOf(SongPart(0, 4), SongPart(1, 4), SongPart(0, last))).sanitized()
    }

    /** The mix's level at the start of each bar, as the song plays it (whatever the curve's points: per bar or per beat). */
    private fun Project.levels(): List<Float> {
        val l = automation.first { it.target == AutoTarget.masterVolume() }
        return List(songBars) { l.songValueAtStep(it * stepsPerBar, songBars * l.pointsPerBar(beatsPerBar), stepsPerBar)!! }
    }

    private fun beforeStaysHeard(p: Project, index: Int) {
        val f = p.fadeOut(index)
        val start = p.song.take(index).sumOf { p.partBarsHeard(it) }
        assertEquals("the bars before the part: ${f.levels()}", List(start) { 1f }, f.levels().take(start))
    }

    private fun Project.partBarsHeard(part: SongPart) = copy(song = listOf(part)).songBars

    @Test
    fun control_aFadeOutOnTwoBarsLeavesTheSongBeforeItAlone() = beforeStaysHeard(song(2), 2)

    @Test
    fun aFadeOutOnOneBarLeavesTheSongBeforeItAlone() = beforeStaysHeard(song(1), 2)

    @Test
    fun aFadeOutOnTheBarOfAFillLeavesTheSongBeforeItAlone() = song(4).fillAtEnd(2).let { beforeStaysHeard(it, it.song.lastIndex) }

    @Test
    fun control_aFadeInOnTwoBarsStartsLow() = assertTrue(song(2).fadeIn(2).levels().toString(), song(2).fadeIn(2).levels()[8] < 0.5f)

    @Test
    fun aFadeInOnOneBarStartsLow() = assertTrue(song(1).fadeIn(2).levels().toString(), song(1).fadeIn(2).levels()[8] < 0.5f)

    private fun withVoice(): Pair<Project, Int> {
        val base = song(2).addAudioTrack("Voix")!!
        val track = base.audioTracks.last()
        return base.withAudioTrack(track.copy(clip = AudioClip("v.wav", "Prise 1", seconds = 4.0, once = true, scene = 0))).sanitized() to track.id
    }

    @Test
    fun control_theVoiceOfThePartIsHeard() = withVoice().let { (p, id) -> assertTrue(p.audioPlays(id, p.song[2])) }

    @Test
    fun aPartMadeItsOwnKeepsItsVoice() {
        val (p, id) = withVoice()
        val v = p.variationOfPart(2)
        assertTrue("a scene of its own", v.song[2].scene != p.song[2].scene)
        assertTrue("the voice went silent on the part made its own", v.audioPlays(id, v.song[2]))
    }

    @Test
    fun theBreakAfterAPartKeepsItsVoice() {
        val (p, id) = withVoice()
        val v = p.breakAfter(0)
        assertTrue("one part more", v.song.size == p.song.size + 1)
        assertTrue("the voice went silent in the break", v.audioPlays(id, v.song[1]))
    }
}
