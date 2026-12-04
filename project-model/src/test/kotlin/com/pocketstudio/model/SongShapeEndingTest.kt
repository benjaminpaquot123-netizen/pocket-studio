package com.pocketstudio.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** LOT-COMPO-MODELE-1 and 2: the song ends on « Fin », and the Groove's first piece is more than drums. */
class SongShapeEndingTest {
    private fun song(s: StarterWizard.Style): Project {
        val lines = s.lines.filter { !it.off }.associate { it.role to null as PadSample? }
        return StarterWizard.build(s, lines, s.melody.mood, StarterWizard.defaultParts(s).associateWith { StarterWizard.soundsFor(it, s).first() })
    }

    private fun Project.label(part: SongPart) = allScenes[part.scene].label

    private fun Scene.drumsOnly() = synthNotes.notes.isEmpty() && trackNotes.values.all { it.notes.isEmpty() } &&
        acid.steps.take(acid.length).none { it.gate }

    @Test
    fun theLastIntroIsNamedFin() {
        for (s in StarterWizard.STYLES) {
            val p = song(s)
            assertTrue(s.id, p.allScenes.size <= Scene.MAX)
            // Without room for its own scene (the fills first: detroit, retro techno), the song ends as before.
            if (p.allScenes.none { it.label == PartIntents.ENDING_LABEL }) {
                assertTrue(s.id, p.allScenes.size == Scene.MAX - DrumArrangement.FREE_SLOTS)
                continue
            }
            assertTrue("${s.id} ${p.label(p.song.last())}", p.label(p.song.last()) == PartIntents.ENDING_LABEL)
            // The ending plays the Intro's section again (its curves close as the outro's).
            assertTrue(s.id, StarterWizard.songSections(p).last().scene == StarterWizard.songSections(p).first().scene)
        }
    }

    @Test
    fun theGroovesFirstPieceIsNotDrumsOnly() {
        for (s in StarterWizard.STYLES) {
            val p = song(s)
            val first = p.song.firstOrNull { p.label(it).startsWith("Groove") } ?: continue
            val full = p.allScenes.firstOrNull { it.label == "Groove" } ?: continue
            if (full.drumsOnly()) continue
            assertFalse("${s.id} ${p.label(first)}", p.allScenes[first.scene].drumsOnly())
        }
    }
}
