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

/** C18T-07: one « Live » for the Pad Live card; a copy, a shared song or one brought back is a song like the others. */
class C18t07CatalogueTest {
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

    // « Live » deleted, Pad Live opened again from the home (it makes its project), « Live » brought back.
    @Test fun padLiveBackFromTheTrashIsNotASecondPadLiveHome() {
        val entry = catalog.delete(catalog.create(PadLive.newProject()))
        catalog.create(PadLive.newProject())
        catalog.restore(entry)
        assertEquals("projects the home's Pad Live card may open", 1, catalog.list().count { it.padLive })
    }

}
