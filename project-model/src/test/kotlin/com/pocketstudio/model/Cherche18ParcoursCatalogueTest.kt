package com.pocketstudio.model

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files

/**
 * CHERCHE-18, zone « parcours »: the life of a song in « Mes projets » (copied, sent, brought back). Red on the
 * frozen code: each test states what the user should see; see docs/audits/ultra/cherche-18/parcours.md.
 */
class Cherche18ParcoursCatalogueTest {
    private val dir = Files.createTempDirectory("c18-catalogue").toFile()
    private val catalog = ProjectCatalog(File(dir, "projects"), File(dir, "trash"))

    @After fun clean() { dir.deleteRecursively() }

    private fun zipOf(id: String): ByteArray = ByteArrayOutputStream().also { catalog.exportZip(id, it) }.toByteArray()
    private fun names() = catalog.list().map { it.name }

    // The home's Pad Live card opens « the » home project: a copy must not be a second one.
    @Test fun aCopyOfPadLivesProjectIsNotASecondPadLiveHome() {
        val live = catalog.create(PadLive.newProject())
        catalog.duplicate(live, catalog.copyName(catalog.info(live)!!.name))
        assertEquals("projects the home's Pad Live card may open", 1, catalog.list().count { it.padLive })
    }

    @Test fun anImportedPadLiveProjectIsNotASecondPadLiveHome() {
        val live = catalog.create(PadLive.newProject())
        catalog.importZip(ByteArrayInputStream(zipOf(live)))
        assertEquals("projects the home's Pad Live card may open", 1, catalog.list().count { it.padLive })
    }

    // A song sent back by a friend: two lines of the list with the same name.
    @Test fun anImportedSongHasANameOfItsOwn() {
        val a = catalog.create(Project(name = "Nuit"))
        catalog.importZip(ByteArrayInputStream(zipOf(a)))
        assertEquals("two songs, two names: ${names()}", 2, names().toSet().size)
    }

    // « Copie d'avant la dernière séance » asked twice.
    @Test fun twoCopiesFromBeforeTheSessionHaveTwoNames() {
        val a = catalog.create(Project(name = "Nuit"))
        catalog.store.keepOpening(a)
        repeat(2) { catalog.restoreOpening(a, ProjectCatalog.beforeSessionName("Nuit")) }
        assertEquals("three songs, three names: ${names()}", 3, names().toSet().size)
    }

    // Names with a number at the limit of 40 letters.
    @Test fun aLongNameKeepsItsNumberWhenCopied() {
        val long = "La très longue chanson de la fin de l'été"
        val a = catalog.create(Project(name = long.take(ProjectCatalog.MAX_NAME)))
        repeat(3) { catalog.duplicate(a, catalog.copyName(catalog.info(a)!!.name)) }
        assertEquals("four songs, four names: ${names()}", 4, names().toSet().size)
        assertTrue("within the field's limit: ${names()}", names().all { it.length <= ProjectCatalog.MAX_NAME })
    }

    @Test fun oddNamesAreKept() {
        for (n in listOf("🎉🎉", "a/b\\c", "Été 1 (copie)", ".", "%s %d", "\"quoted\"")) {
            val a = catalog.create(Project(name = catalog.freeName(n)))
            val c = catalog.duplicate(a, catalog.copyName(n))
            val z = catalog.importZip(ByteArrayInputStream(zipOf(a)))
            assertEquals(n, catalog.info(a)!!.name)
            assertNotNull(catalog.info(c)); assertNotNull(catalog.info(z.id))
        }
        assertNull(catalog.info("rien"))
    }
}
