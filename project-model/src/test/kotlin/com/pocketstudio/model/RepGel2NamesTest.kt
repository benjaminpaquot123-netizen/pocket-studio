package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** REP-GEL-2, rest of S-n9-2: « Le nom de mon kit se lit en entier », in a remix cell and on a frozen track too. */
class RepGel2NamesTest {
    private val name = DefaultNames.kitPad("Ma très grosse batterie du dimanche", 0)
    private val pad = name.substringAfterLast(" · ")
    private val tooLong = "Un kit au nom vraiment beaucoup trop long pour tenir sur une seule puce · $pad"

    private fun inACell(name: String) = RemixCell(0, "a.wav", name).sanitized()!!.name
    private fun frozen(name: String) = Freeze.audioOf(Freeze.frozen(Project(song = listOf(SongPart())), 0, "f.wav", 2.0, name)!!, 0)!!.clip!!.name

    @Test
    fun control_thePadOfTheGridKeepsIt() {
        assertTrue(name.length > 40)
        assertEquals(name, PadSample("a.wav", name).sanitized().name)
    }

    @Test
    fun aKitsNameIsWholeInARemixCell() = assertEquals(name, inACell(name))

    @Test
    fun aNameIsWholeOnAFrozenTrack() = assertEquals(name, frozen(name))

    /** Still too long (a file made by hand): the kit's name is cut, never the pad's, so it goes on being translated. */
    @Test
    fun aNameTooLongKeepsItsPad() {
        for (got in listOf(inACell(tooLong), frozen(tooLong))) {
            assertTrue(got, got.endsWith("… · $pad") && got.length <= PadSample.MAX_NAME)
        }
    }
}
