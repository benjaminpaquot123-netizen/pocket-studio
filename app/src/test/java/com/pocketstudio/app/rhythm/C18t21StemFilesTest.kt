package com.pocketstudio.app.rhythm

import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * CHERCHE-18, zone remix (red test, nothing repaired): the four stems switched off (a song entered « muette, pour la
 * découper »), a passage of it in brick B's Remix cell: the song's export plays it, « Piste par piste » gives it no file.
 */
class C18t21StemFilesTest {
    private fun project(muted: Boolean): Project {
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        val remix = Remix(setId = "s").let { r -> r.copy(stems = r.stems.map { it.copy(mute = muted) }) }
            .withCell(1, RemixCell(1, "voix.wav", "Voix", 2, 120.0, 3, 0.0))
        return Project(tempoBpm = 120.0, drums = drums, scenes = listOf(Scene("A", drums), Scene("B", drums)), scene = 0,
            song = listOf(SongPart(0, 4), SongPart(1, 4)), remix = remix)
    }

    private fun remixFiles(p: Project) = stemExports(p, song = true).map { it.first }.filter { it.startsWith("remix") }

    @Test
    fun thePassageHasAFileWhenTheStemsAreOff() {
        assertTrue("the passage is in no file: ${stemExports(project(muted = true), song = true)}", remixFiles(project(muted = true)).isNotEmpty())
    }

    @Test
    fun control_theStemsOnGiveFourFiles() {
        assertEquals(4, remixFiles(project(muted = false)).size)
    }

    /** The files that hold the passage's sound, each file described as the export describes it. */
    private fun carriers(p: Project): List<String> = stemExports(p, song = true).filter { (_, channel) ->
        val alone = remixAlone(p, channel) ?: return@filter false
        alone.remix.cell(1)!!.file == "voix.wav"
    }.map { it.first }

    /** « J'exporte piste par piste un morceau avec un passage dans une case Remix : le passage est dans un seul fichier. » */
    @Test
    fun thePassageIsInItsOwnStemsFileOnly() {
        val p = project(muted = false)
        assertEquals("the voice's passage", listOf(stemExports(p, song = true).first { it.second == REMIX_STEM_BASE - 3 }.first), carriers(p))
        assertEquals("the passage with every stem off", listOf(REMIX_CELLS_LABEL), carriers(project(muted = true)))
        val noVoice = p.copy(remix = p.remix.copy(stems = p.remix.stems.mapIndexed { i, s -> s.copy(mute = i == 3) }))
        assertEquals("the voice off: another file takes its passage, one only", 1, carriers(noVoice).size)
    }

    /** In the other files the cell stays chosen: the song stops for the passage there too, as in the mix. */
    @Test
    fun theCellStaysChosenInTheOtherFiles() {
        val p = project(muted = false)
        stemExports(p, song = true).mapNotNull { remixAlone(p, it.second) }.also { assertEquals(4, it.size) }
            .forEach { alone ->
                assertTrue("the cell went away", alone.remix.cell(1) != null)
                assertEquals("one stem alone in each file", 1, alone.remix.stems.count { !it.mute })
            }
    }
}
