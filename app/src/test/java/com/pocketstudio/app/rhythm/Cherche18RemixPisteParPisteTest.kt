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
class Cherche18RemixPisteParPisteTest {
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
}
