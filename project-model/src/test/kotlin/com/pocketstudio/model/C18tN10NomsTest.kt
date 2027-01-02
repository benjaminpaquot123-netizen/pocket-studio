package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Lot C18T-N10, point 1: « Un nom long coupé ne casse jamais un emoji. » A name cut at its 40 letters, in « Mes projets ». */
class C18tN10NomsTest {
    @get:Rule
    val tmp = TemporaryFolder()

    /** [n] letters, then an emoji of two halves, then more. */
    private fun long(n: Int) = "a".repeat(n) + "\uD83D\uDE00" + "fin du nom"

    private fun assertWhole(what: String, name: String) =
        assertTrue("$what: half an emoji in « $name »", name.indices.none { i ->
            name[i].isHighSurrogate() && name.getOrNull(i + 1)?.isLowSurrogate() != true || name[i].isLowSurrogate() && name.getOrNull(i - 1)?.isHighSurrogate() != true
        })

    private val catalog by lazy { ProjectCatalog(tmp.newFolder("projects"), File(tmp.root, "trash")) }

    private fun nameOf(id: String) = catalog.store.load(id)!!.name

    @Test
    fun aProjectRenamed() {
        val id = catalog.create(Project(name = "Voix"))
        catalog.rename(id, long(ProjectCatalog.MAX_NAME - 1))
        assertWhole("renamed", nameOf(id))
        assertEquals("a".repeat(ProjectCatalog.MAX_NAME - 1), nameOf(id))
    }

    /** Every length around each cut: « (copie) » and the numbers cut earlier than 40. */
    @Test
    fun aFreeNameAndACopy() {
        for (n in 28..ProjectCatalog.MAX_NAME) {
            assertWhole("before the evening, $n", ProjectCatalog.beforeSessionName(long(n)))
            // The name is taken as it is shown: the free one is cut to hold its number.
            val taken = long(n).takeWhole(ProjectCatalog.MAX_NAME)
            val id = catalog.create(Project(name = taken))
            val free = catalog.freeName(taken)
            assertTrue("control: a number was added to « $free »", free != taken && free.endsWith(" 2"))
            assertWhole("free name, $n", free)
            assertWhole("name of a copy, $n", catalog.copyName(taken))
            assertWhole("duplicated, $n", nameOf(catalog.duplicate(id, long(n))))
        }
    }

    /** A .zip whose song has a name longer than the app allows. */
    @Test
    fun aProjectImported() {
        val zip = java.io.ByteArrayOutputStream()
        java.util.zip.ZipOutputStream(zip).use { z ->
            z.putNextEntry(java.util.zip.ZipEntry("project.json"))
            z.write(ProjectJson.encode(Project(name = long(ProjectCatalog.MAX_NAME - 1))).toByteArray())
        }
        val got = nameOf(catalog.importZip(zip.toByteArray().inputStream()).id)
        assertEquals("a".repeat(ProjectCatalog.MAX_NAME - 1), got)
    }

    /** Control: a name that fits keeps its emoji. */
    @Test
    fun control_aShortNameKeepsItsEmoji() {
        val id = catalog.create(Project(name = "Voix"))
        catalog.rename(id, "Voix \uD83D\uDE00")
        assertEquals("Voix \uD83D\uDE00", nameOf(id))
    }
}
