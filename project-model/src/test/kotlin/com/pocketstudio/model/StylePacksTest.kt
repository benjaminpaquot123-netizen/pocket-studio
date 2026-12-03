package com.pocketstudio.model

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot SONS-D-OFFICE, D3: the card « Les vrais sons du style » fetches the style's instrument too,
 * so after the download the chords play the real piano or strings.
 */
class StylePacksTest {
    private val parts = listOf(StarterWizard.Part.Lead, StarterWizard.Part.Pad, StarterWizard.Part.Bass)

    @Test
    fun styleCardFetchesTheStyleInstrument() {
        for (id in listOf("lofi", "pop", "amapiano", "liquid_dnb", "boom_bap")) {
            val style = StarterWizard.STYLES.first { it.id == id }
            val instruments = parts.mapNotNull { MultiInstruments.forStyle(id, it) }
            assertTrue("$id has an instrument", instruments.isNotEmpty())
            for (i in instruments) assertTrue("$id fetches $i (packs: ${style.packs})", i in style.packs)
        }
    }

    @Test
    fun everyStyleInstrumentIsFetched() {
        for (style in StarterWizard.STYLES) {
            val missing = parts.mapNotNull { MultiInstruments.forStyle(style.id, it) }.filter { it !in style.packs }
            assertTrue("${style.id} misses $missing", missing.isEmpty())
        }
    }
}
