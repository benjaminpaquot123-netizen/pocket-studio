package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Lot C18T-22, « Versions du morceau »: what a version put back finds on its bricks, its effects and its « Pads live ». */
class C18t22VersionModelTest {
    private fun drums(pad: Int) = DrumPattern().toggle(pad, 0)

    /** Bricks « Couplet » and « Refrain », played one after the other. */
    private fun song() = Project(
        scenes = listOf(Scene("A", drums(0), label = "Couplet"), Scene("B", drums(1), label = "Refrain")),
        drums = drums(0), scene = 0, song = listOf(SongPart(0), SongPart(1)),
    ).sanitized()

    private fun Project.kept() = withVersionKept(SongVersion.BEFORE_TAKE, 1L)

    private fun Project.brickOf(scene: Int?) = scene?.let { allScenes[it].label }

    private fun pads(file: String) = AudioClip(file, DefaultNames.PADS_LIVE, 2.0, song = true)

    private fun Project.playing() = audioTracks.mapNotNull { it.clip?.file }

    /** A voice recorded after the version was kept, on a brick moved since: it stays on that brick. */
    @Test
    fun aVoiceRecordedSinceStaysOnItsBrick() {
        val moved = song().kept().moveScene(1, 0)
        val p = moved.copy(audioTracks = listOf(AudioTrack(0, "Voix", clip = AudioClip("v.wav", "Voix", 1.0, scene = 0)))).sanitized()
        assertEquals("Refrain", p.brickOf(p.audioTracks[0].clip?.scene))
        val back = p.restoreVersion(0, 2L)
        assertEquals("Refrain", back.brickOf(back.audioTracks[0].clip?.scene))
    }

    /** The song put aside comes back in its turn: everything is on its brick again. */
    @Test
    fun puttingTheOtherSongBackLeavesTheVoiceOnItsBrick() {
        val p = song().copy(audioTracks = listOf(AudioTrack(0, "Voix", clip = AudioClip("v.wav", "Voix", 1.0, scene = 1)))).kept().moveScene(1, 0)
        val twice = p.restoreVersion(0, 2L).restoreVersion(0, 3L)
        assertEquals(listOf("Refrain", "Couplet"), twice.allScenes.take(2).map { it.label })
        assertEquals("Refrain", twice.brickOf(twice.audioTracks[0].clip?.scene))
    }

    /** A take's pads leave with its song, and come back with it; the track is never deleted. */
    @Test
    fun thePadsOfATakeComeBackWithTheirSong() {
        val taken = song().kept().copy(audioTracks = listOf(AudioTrack(0, DefaultNames.PADS_LIVE, clip = pads("p.wav")))).sanitized()
        val before = taken.restoreVersion(0, 2L)
        assertEquals("the song before the take has no pads", emptyList<String>(), before.playing())
        assertEquals("they wait in « Prises »", listOf("p.wav"), before.audioTracks.flatMap { it.otherTakes }.map { it.file })
        assertEquals("the take's song plays them again", listOf("p.wav"), before.restoreVersion(0, 3L).playing())
    }

    /** A voice placed in the song is no pad of a take: it stays, whatever the version. */
    @Test
    fun aVoiceInTheSongIsNotSetAsideWithThePads() {
        val p = song().kept().copy(audioTracks = listOf(AudioTrack(0, "Voix", clip = AudioClip("v.wav", "Voix", 1.0, song = true)))).sanitized()
        assertEquals(listOf("v.wav"), p.restoreVersion(0, 2L).playing())
    }

    /** « Vider la case » of a sound that plays in two bricks: it stays in the other, and a brick emptied twice changes nothing. */
    @Test
    fun aSoundEmptiedFromOneBrickThenTheOtherIsGone() {
        val p = song().copy(audioTracks = listOf(AudioTrack(0, "Voix", clip = AudioClip("v.wav", "Voix", 1.0)))).sanitized()
        val key = SongPart.audio(0)
        val one = p.withClearedCell(key, 1)!!
        assertEquals(listOf(true, false), listOf(one.cellHasContent(key, 0), one.cellHasContent(key, 1)))
        assertNull("nothing left to empty there", one.withClearedCell(key, 1))
        assertEquals(emptyList<String>(), one.withClearedCell(key, 0)!!.playing())
    }

    private fun passage(scene: Int, file: String) = RemixCell(scene, file, file)

    private fun remixed(vararg cells: RemixCell) = song().let { it.copy(remix = it.remix.copy(setId = "set1", cells = cells.toList())) }.sanitized()

    private fun Project.passages() = remix.cells.associate { brickOf(it.scene) to it.file }

    /** The passages of a version of the same song are its own, whatever was laid or emptied since. */
    @Test
    fun thePassagesOfAVersionComeBackWithIt() {
        val kept = remixed(passage(0, "a.wav")).kept()
        val since = kept.copy(remix = kept.remix.copy(cells = listOf(passage(0, "b.wav"), passage(1, "c.wav")))).sanitized()
        val back = since.restoreVersion(0, 2L)
        assertEquals(mapOf("Couplet" to "a.wav"), back.passages())
        assertEquals(mapOf("Couplet" to "b.wav", "Refrain" to "c.wav"), back.restoreVersion(0, 3L).passages())
    }

    /** A passage only a version still names: its sound stays on the phone and goes into the .zip. */
    @Test
    fun theSoundOfAPassageOnlyAVersionNamesIsKept() {
        val kept = remixed(passage(0, "a.wav")).kept()
        val emptied = kept.copy(remix = kept.remix.copy(cells = emptyList())).sanitized()
        assertEquals(true, "a.wav" in emptied.everySoundFile())
    }

    /** Written then read again, a version still puts its passages and its voice back. */
    @Test
    fun aVersionReadAgainStillKnowsItsBricks() {
        val p = remixed(passage(0, "a.wav")).kept()
        val since = p.copy(remix = p.remix.copy(cells = emptyList())).sanitized()
        assertEquals(mapOf("Couplet" to "a.wav"), ProjectJson.decode(ProjectJson.encode(since)).restoreVersion(0, 2L).passages())
    }

    private fun SongVersion.asBefore() = copy(passages = null, passagesOf = null, clipBricks = null, pads = null, effects = null)

    /** A version saved before it knew them: today's passages follow their brick, and its file is read. */
    @Test
    fun anOldVersionLeavesTodaysPassagesOnTheirBricks() {
        val kept = remixed(passage(0, "a.wav")).kept()
        val old = kept.copy(songVersions = kept.songVersions.map { it.asBefore() })
        val text = ProjectJson.encode(old)
        assertEquals(false, "clipBricks" in text || "passagesOf" in text)
        val back = ProjectJson.decode(text).restoreVersion(0, 2L)
        assertEquals(mapOf("Couplet" to "a.wav"), back.passages())
    }

    /** The same music put aside before and after the update is one version, the one that knows its bricks. */
    @Test
    fun anOldVersionOfTheSameMusicIsNotKeptTwice() {
        val kept = remixed(passage(0, "a.wav")).kept()
        val again = kept.copy(songVersions = kept.songVersions.map { it.asBefore() }).withVersionKept(SongVersion.BEFORE_TAKE, 2L)
        assertEquals(1, again.songVersions.size)
        assertEquals(1, again.songVersions[0].passages?.size)
    }
}
