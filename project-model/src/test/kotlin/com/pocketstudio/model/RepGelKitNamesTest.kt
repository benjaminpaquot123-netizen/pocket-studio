package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** REP-GEL, S-n9-2: « Le nom de mon kit se lit en entier sur sa puce et sur ses pads. », live pads, audio takes and layers too. */
class RepGelKitNamesTest {
    private val kit = "Ma très grosse batterie du dimanche"
    private val name = DefaultNames.kitPad(kit, 0)

    @Test
    fun control_thePadOfTheGridKeepsIt() {
        assertTrue(name.length > 40 && kit in name)
        assertEquals(name, PadSample("a.wav", name).sanitized().name)
    }

    @Test
    fun aKitsNameIsWholeOnALivePad() = assertEquals(name, LiveClip("a.wav", name).sanitized().name)

    @Test
    fun aKitsNameIsWholeOnAnAudioTake() = assertEquals(name, AudioClip("a.wav", name).sanitized().name)

    @Test
    fun aKitsNameIsWholeOnALayer() = assertEquals(name, PadLayer.cleaned(listOf(PadLayer("a.wav", name, 100))).single().name)

    /** Still too long (a file made by hand): the kit's name is cut, never the pad's, so it goes on being translated. */
    @Test
    fun aNameTooLongKeepsItsPad() {
        val pad = name.substringAfterLast(" · ")
        val long = "Un kit au nom vraiment beaucoup trop long pour tenir sur une seule puce · $pad"
        for (got in listOf(LiveClip("a.wav", long).sanitized().name, AudioClip("a.wav", long).sanitized().name)) {
            assertTrue(got, got.endsWith("… · $pad") && got.length <= PadSample.MAX_NAME)
        }
        assertFalse(DefaultNames.shownSample(long).isBlank())
    }
}
