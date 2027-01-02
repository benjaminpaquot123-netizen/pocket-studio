package com.pocketstudio.app.library

import com.pocketstudio.model.MySound
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot BIBLIO-2: the kit's and the kept sounds' search, in Turkish, with and without the special letters. */
class Biblio2SearchTest {
    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    @Test
    fun dialog12TheEverydayTurkishWordFindsTheKitClap() {
        I18n.lang = Lang.TR
        assertTrue(nameFound("alkış", "Clap"))
        assertTrue(nameFound("alkis", "Clap"))
    }

    @Test
    fun dialog13TheClapIsFoundWithoutTheTurkishLetters() {
        I18n.lang = Lang.TR
        assertTrue(nameFound("çırpma", "Clap"))
        assertTrue(nameFound("cirpma", "Clap"))
    }

    @Test
    fun dialog13AKeptSoundIsFoundWithoutItsSpecialLetters() {
        I18n.lang = Lang.TR
        val kept = MySound(id = "m1", name = "Çırpma sesi", kind = "clap", file = "m1.wav")
        assertTrue(librarySearch("cirpma", LibraryUi(PacksUi(), target = "", mine = listOf(kept))).any { it.name == "Çırpma sesi" })
        assertTrue(librarySearch("alkış", LibraryUi(PacksUi(), target = "", mine = listOf(kept))).any { it.name == "Çırpma sesi" })
    }
}
