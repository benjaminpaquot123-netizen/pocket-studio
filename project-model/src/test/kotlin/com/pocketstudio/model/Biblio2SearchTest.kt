package com.pocketstudio.model

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot BIBLIO-2: the library's search, with the common words of each language and without the special letters. */
class Biblio2SearchTest {
    private val pack = PackManifest("p", "Pack", sounds = listOf(PackSound("clap_01.flac", "clap", "Clap 1"), PackSound("kick_01.flac", "kick", "Kick 1")))

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    @Test
    fun dialog12TheTurkishWordForAClapFindsTheClap() {
        I18n.lang = Lang.TR
        assertEquals(listOf("Clap 1"), PackSearch.find("alkış", listOf(pack)).map { it.sound.name })
        assertEquals(listOf("Clap 1"), PackSearch.find("alkis", listOf(pack)).map { it.sound.name })
    }

    @Test
    fun dialog13AWordTypedWithoutItsSpecialLettersIsFound() {
        assertTrue(PackSearch.fold("çırpma").contains(PackSearch.fold("cirpma")))
        assertEquals("lodz", PackSearch.fold("Łódź"))
        assertEquals("strasse", PackSearch.fold("Straße"))
        I18n.lang = Lang.TR
        assertEquals(listOf("Clap 1"), PackSearch.find("cirpma", listOf(pack)).map { it.sound.name })
    }

    @Test
    fun foldStillKeepsOtherScriptsWhole() {
        assertEquals("ガ", PackSearch.fold("ガ"))
        assertEquals("스네어", PackSearch.fold("스네어"))
    }
}
