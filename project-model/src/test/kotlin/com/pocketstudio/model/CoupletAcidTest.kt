package com.pocketstudio.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** LOT-COMPO-MODELE-4: the Couplet copied from the Drop keeps its drums and its basses, not the Drop's 303 line. */
class CoupletAcidTest {
    @Test
    fun theCopiedCoupletHasNo303Line() {
        var checked = 0
        for (style in StarterWizard.STYLES) {
            val lines = style.lines.associate { it.role to null as PadSample? }
            val parts = StarterWizard.defaultParts(style)
            val p = StarterWizard.build(style, lines, StarterWizard.Mood.Dark, parts.associateWith { StarterWizard.soundsFor(it, style).first() })
            val drop = p.allScenes.indexOfFirst { it.label == "Drop" || it.label == "Refrain" }
            if (drop < 0 || p.allScenes[drop].acid.steps.none { it.gate }) continue
            if (p.allScenes.any { it.label == PartIntents.COUPLET_LABEL }) continue
            val once = p.withCouplet()
            val added = once.allScenes.indexOfFirst { it.label == PartIntents.COUPLET_LABEL }
            if (added < 0) continue
            checked++
            assertFalse("${style.id}: the Couplet plays the 303", once.allScenes[added].acid.steps.any { it.gate })
            assertTrue("${style.id}: the Couplet plays something", once.partHeard(once.song.first { it.scene == added }))
        }
        assertTrue(checked > 0)
    }
}
