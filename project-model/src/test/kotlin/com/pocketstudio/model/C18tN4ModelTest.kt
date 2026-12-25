package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-N4: sounds taken out of a project and its versions, long names cut whole, a built-in sound's name. */
class C18tN4ModelTest {
    private fun cell(file: String, scene: Int = 0) = RemixCell(scene, file, file.removeSuffix(".wav"), bars = 1, bpm = 120.0)

    private fun pad(file: String) = PadSample(file, file.removeSuffix(".wav"))

    /** A song whose version kept two passages and two pads' sounds, one of each on a file that is gone. */
    private fun kept(): Project {
        val drums = DrumPattern().toggle(0, 0).toggle(1, 0).let { d ->
            d.copy(lanes = d.lanes.mapIndexed { i, l -> when (i) { 0 -> l.copy(sample = pad("gone.wav")); 1 -> l.copy(sample = pad("here.wav")); else -> l } })
        }
        return Project(
            scenes = listOf(Scene("A", drums), Scene("B", DrumPattern().toggle(2, 0))), drums = drums, song = listOf(SongPart(0), SongPart(1)),
            remix = Project().remix.copy(setId = "s1", cells = listOf(cell("gone.wav"), cell("here.wav", 1))),
        ).sanitized().withVersionKept(SongVersion.BEFORE_TAKE, 1L)
    }

    /** « Quand des sons sont retirés d'un projet, les passages gardés dans les versions de la chanson ne les réclament plus. » */
    @Test
    fun theVersionsAskNoMoreForASoundTakenOut() {
        val before = kept()
        assertTrue("the version names both sounds", before.versionSampleFiles.containsAll(listOf("gone.wav", "here.wav")))
        val p = before.withoutSounds(setOf("gone.wav"))
        assertFalse("a version still asks for the sound taken out: ${p.versionSampleFiles}", "gone.wav" in p.versionSampleFiles)
    }

    /** Control: a passage and a pad whose sound is still there stay in the version, and come back with it. */
    @Test
    fun controlWhatStillPlaysStaysInTheVersion() {
        val p = kept().withoutSounds(setOf("gone.wav"))
        assertEquals(1, p.songVersions.size)
        assertTrue("here.wav" in p.versionSampleFiles)
        assertTrue("here.wav" in p.songVersions[0].passages.orEmpty().map { it.file })
        val back = p.copy(remix = p.remix.copy(cells = emptyList())).restoreVersion(0, 2L)
        assertEquals(listOf("here.wav"), back.remix.cells.map { it.file })
        assertEquals(kept().songVersions, kept().withoutSounds(setOf("other.wav")).songVersions)
    }

    /** « Un nom long ne se coupe plus au milieu d'un caractère ou d'un emoji. » */
    @Test
    fun aStemsPadNameIsNeverCutInAnEmoji() {
        val head = "Batterie" + " · "
        val song = "x".repeat(39 - head.length) + "🎸🎸"
        val name = DefaultNames.stemPad("Batterie", song)
        assertFalse("half an emoji at the end of $name", name.last().isHighSurrogate())
        assertTrue(name.length <= 40)
        assertEquals("a short name is left whole", "Batterie · Boys 🎸", DefaultNames.stemPad("Batterie", "Boys 🎸"))
    }

    /** V1-181: the built-in sounds' saved names carry no quotes; the screens put those of the app's language. */
    @Test
    fun aBuiltInSoundsNameCarriesNoQuotes() {
        for (hit in listOf(PadLive.Hit("« Go! »", "voice_go"), PadLive.Hit("«\u00A0Level up!\u00A0»", "x"), PadLive.Hit("Laser", "laser")))
            assertTrue(PadLive.soundName(hit), PadLive.soundName(hit).none { it in "«»“”„\"\u00A0" } && PadLive.hitClip(hit, "f.wav").name == PadLive.soundName(hit))
    }
}
