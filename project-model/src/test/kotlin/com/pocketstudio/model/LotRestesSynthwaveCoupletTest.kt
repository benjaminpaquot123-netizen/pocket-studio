package com.pocketstudio.model

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot RESTES: the synthwave tutorial's Couplet is « sans toms ni charley ouvert ». The example the tutorial
 * shows must match: no tom in its Couplet, the roll kept in the Refrain, the Pont as it was (no tom).
 */
class LotRestesSynthwaveCoupletTest {
    private val style = StarterWizard.style("synthwave")!!

    private fun example(): Project {
        val sounds = style.lines.associate { it.role to null as PadSample? }
        val parts = StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }
        return StarterWizard.build(style, sounds, style.melody.mood, parts)
    }

    private fun Project.tomHits(label: String): List<Int> {
        val scenes = allScenes.filter { it.label == label || it.label.startsWith("$label ") }
        assertTrue("no « $label » in ${allScenes.map { it.label }}", scenes.isNotEmpty())
        return scenes.map { s -> s.drums.lanes[StarterWizard.Role.Tom.lane].hits.size }
    }

    @Test fun theCoupletPlaysNoTomTheRefrainKeepsItsRollThePontNone() {
        val p = example()
        assertTrue("Couplet toms: ${p.tomHits("Couplet")}", p.tomHits("Couplet").all { it == 0 })
        assertTrue("Refrain toms: ${p.tomHits("Refrain")}", p.tomHits("Refrain").all { it > 0 })
        assertTrue("Pont toms: ${p.tomHits("Pont")}", p.tomHits("Pont").all { it == 0 })
    }
}
