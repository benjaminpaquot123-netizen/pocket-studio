package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** CHERCHE-18 (zone « rythme », seen next door): the names of the pieces a song leaves in « Ma bibliothèque ». Red on the frozen code. */
class Cherche18RythmeNomDansLaBibliothequeTest {
    @get:Rule val tmp = TemporaryFolder()

    private val store by lazy { MySoundStore(File(tmp.root, MySoundStore.DIR)) }

    private fun keep(song: String, start: Long): MySound {
        val f = store.newFile().apply { writeBytes(ByteArray(64)) }
        return store.add(MySound(f.nameWithoutExtension, "Voix · $song", "vocal", f.name, 2.0, origin = song, setId = "set1", start = start, end = start + 48_000))
    }

    @Test
    fun control_theFirstPieceIsShownWithoutItsSong() = assertEquals("Voix", keep("Chanson", 0).shortName)

    @Test
    fun theSecondPieceIsShownWithoutItsSongToo() {
        keep("Chanson", 0)
        assertEquals("Voix 2", keep("Chanson", 96_000).shortName)
    }

    @Test
    fun aPieceOfASongWithALongNameIsShownWithoutIt() =
        assertEquals("Voix", keep("Une chanson dont le titre est vraiment tres long", 0).shortName)
}
