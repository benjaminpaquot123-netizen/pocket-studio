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
            assertTrue("${s.id} ${p.label(p.song.last())}", p.label(p.song.last()).startsWith(PartIntents.ENDING_LABEL))
            // After the first Drop (or Refrain), no part is named Intro any more.
            val first = p.song.indexOfFirst { p.label(it).startsWith("Drop") || p.label(it).startsWith("Refrain") }
            if (first >= 0) assertFalse(s.id, p.song.drop(first).any { p.label(it).startsWith("Intro") })
            // The ending plays what the intro plays (its sounds, no new line).
            val fin = p.allScenes.first { it.label == PartIntents.ENDING_LABEL }
            val lanes = { sc: Scene -> sc.drums.lanes.indices.filter { sc.drums.lanes[it].hits.isNotEmpty() }.toSet() }
            assertTrue(s.id, lanes(p.allScenes[0]).containsAll(lanes(fin)))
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
