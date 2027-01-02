package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18T-89 (C18-rythme-128): the library's names stay easy, a kept sound's is only given to itself. */
class C18t89SoundNameTest {
    private val lead = SoundLibrary.SYNTH[4]
    private val darker = lead.sound.with(SynthPatch.CUTOFF, if (lead.sound.values[SynthPatch.CUTOFF] > 0.5f) 0.2f else 0.8f)

    @Test
    fun aLibrarySoundWithAnotherCutOffKeepsItsName() = assertEquals(lead.name, SoundLibrary.synthShown(darker, emptyList()))

    @Test
    fun aKeptSoundIsNamedOnlyWhenNothingWasChanged() {
        val mine = NamedSound("Doux", "Mes sons", darker)
        assertEquals("Doux", SoundLibrary.synthShown(darker, listOf(mine)))
        assertEquals(lead.name, SoundLibrary.synthShown(lead.sound.with(SynthPatch.CUTOFF, 0.5f), listOf(mine)))
    }

    /** A file of kept sounds written before the mark still opens, its sounds « not known ». */
    @Test
    fun aSoundKeptBeforeTheMarkIsNotKnownToBeDry() = assertTrue(!NamedSound("Vieux", "Mes sons", lead.sound).dry)
}
