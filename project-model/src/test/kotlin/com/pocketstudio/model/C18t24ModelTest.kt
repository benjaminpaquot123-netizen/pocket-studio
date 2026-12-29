package com.pocketstudio.model

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files

/** Lot C18T-24, on the model: copies of before the session told apart, pieces of a song shown without it, who plays a song. */
class C18t24ModelTest {
    private val dir = Files.createTempDirectory("c18t24").toFile()
    private val stems = File(dir, "stems")

    @After fun clean() { dir.deleteRecursively() }

    private fun catalog() = ProjectCatalog(File(dir, "projects"), File(dir, "trash"))

    /** AIL-33: « Copie d'avant la dernière séance » asked [n] times on a song called [name]. */
    private fun namesAfterCopies(n: Int, name: String = "Nuit"): List<String> {
        val catalog = catalog()
        val a = catalog.create(Project(name = name))
        catalog.store.keepOpening(a)
        repeat(n) { catalog.restoreOpening(a, ProjectCatalog.beforeSessionName(name)) }
        return catalog.list().map { it.name }
    }

    @Test fun twoCopiesFromBeforeTheSessionHaveTwoNames() = namesAfterCopies(3).let {
        assertEquals("$it", setOf("Nuit", "Nuit (avant la séance)", "Nuit (avant la séance) 2", "Nuit (avant la séance) 3"), it.toSet())
        assertTrue("$it", it.filter { n -> n != "Nuit" }.all(ProjectCatalog::isBeforeSession))
    }

    @Test fun controlOneCopyFromBeforeTheSessionHasItsOwnName() = namesAfterCopies(1).let { assertEquals("$it", 2, it.toSet().size) }

    /** A long name gives its own letters up, never the words that say what the copy is. */
    @Test fun copiesOfALongNameKeepTheirWords() = namesAfterCopies(2, "Un morceau au nom vraiment très long ici").let {
        assertEquals("$it", 3, it.toSet().size)
        assertEquals("$it", 2, it.count(ProjectCatalog::isBeforeSession))
        assertTrue("$it", it.all { n -> n.length <= 40 })
    }

    private val store by lazy { MySoundStore(File(dir, MySoundStore.DIR)) }

    /** AIL-35: the short name of a piece of [song] kept in « Ma bibliothèque ». */
    private fun keep(song: String, start: Long, name: String = "Voix · $song"): String {
        val f = store.newFile().apply { writeBytes(ByteArray(64)) }
        return store.add(MySound(f.nameWithoutExtension, name, "vocal", f.name, 2.0, origin = song, setId = "set1", start = start, end = start + 48_000)).shortName
    }

    @Test fun controlTheFirstPieceIsShownWithoutItsSong() = assertEquals("Voix", keep("Chanson", 0))

    @Test fun theSecondPieceIsShownWithoutItsSongToo() { keep("Chanson", 0); assertEquals("Voix 2", keep("Chanson", 96_000)) }

    private val long = "Une chanson dont le titre est vraiment tres long"

    @Test fun aPieceOfASongWithALongNameIsShownWithoutIt() = assertEquals("Voix", keep(long, 0))

    @Test fun theSecondPieceOfASongWithALongNameToo() { keep(long, 0); assertEquals("Voix 2", keep(long, 96_000)) }

    @Test fun controlANameOfTheUsersOwnStaysWhole() {
        assertEquals("Refrain · Ch", keep("Chanson", 0, "Refrain · Ch"))
        assertEquals("Refrain 2", keep("Chanson", 96_000, "Refrain 2"))
        assertEquals("Voix · Autre 3", keep("Chanson", 192_000, "Voix · Autre 3"))
    }

    @Test fun aSongWhoseNameEndsWithANumberKeepsThePiecesCount() {
        assertEquals("Voix", keep("Chanson 2", 0))
        assertEquals("Voix 2", keep("Chanson 2", 96_000))
    }

    /** C18-parcours-04: a song only the version of before the session plays is played, the bin's projects too. */
    @Test fun theVersionOfBeforeCountsAmongThoseWhoPlayASong() {
        val catalog = catalog()
        val id = catalog.create(Project(name = "Nuit", remix = Remix(setId = "avant")))
        catalog.store.keepOpening(id)
        catalog.store.save(id, Project(name = "Nuit", remix = Remix(setId = "apres")))
        catalog.store.save(id, Project(name = "Nuit", remix = Remix(setId = "apres")))
        assertEquals(listOf("Nuit"), catalog.stemSetUsers()["apres"])
        // The song as it is no longer plays it: sent to it, one would find nothing to take out.
        assertEquals(listOf("Nuit (Copie d'avant la dernière séance)"), catalog.stemSetUsers()["avant"])
        catalog.delete(id)
        assertEquals(listOf("Nuit (Copie d'avant la dernière séance) (corbeille)"), catalog.stemSetUsers()["avant"])
    }

    @Test fun controlTheSameSongInBothVersionsNamesItsProjectOnce() {
        val catalog = catalog()
        val id = catalog.create(Project(name = "Nuit", remix = Remix(setId = "un")))
        catalog.store.keepOpening(id)
        assertEquals(mapOf("un" to listOf("Nuit")), catalog.stemSetUsers())
    }


    /** C18-fichiers-05, 06: the same answer when leaving and when arriving. */
    @Test fun aRemixWithoutItsSongIsKnownWhenLeavingAndWhenArriving() {
        val here = ProjectCatalog(File(dir, "projects"), File(dir, "trash"), stems = stems)
        val without = here.create(Project(name = "Remix", remix = Remix(setId = "abc123", name = "Chanson")))
        assertTrue(here.songMissing(without))
        assertFalse(here.songMissing(here.create(Project(name = "Sans remix"))))
        val zip = ByteArrayOutputStream().also { here.exportZip(without, it) }.toByteArray()
        assertTrue(here.importZip(ByteArrayInputStream(zip)).songMissing)
        File(stems, "abc123").mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(stems, "abc123/$it.wav").writeBytes(ByteArray(44)) }
        assertFalse(here.songMissing(without))
        val whole = ByteArrayOutputStream().also { here.exportZip(without, it) }.toByteArray()
        assertFalse(here.importZip(ByteArrayInputStream(whole)).songMissing)
    }
}
