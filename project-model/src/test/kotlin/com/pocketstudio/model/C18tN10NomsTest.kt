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

    @Test
    fun aProjectDuplicatedAnImportAndAFreeName() {
        // Every length around each cut: the suffix « (copie) » and the numbers cut earlier than 40.
        for (n in 10..ProjectCatalog.MAX_NAME) {
            assertWhole("free name, $n", catalog.freeName(long(n)))
            assertWhole("before the evening, $n", ProjectCatalog.beforeSessionName(long(n)))
        }
        for (n in 20..ProjectCatalog.MAX_NAME step 1) {
            val id = catalog.create(Project(name = long(n)))
            assertWhole("duplicated, $n", nameOf(catalog.duplicate(id, long(n))))
        }
    }

    /** Control: a name that fits keeps its emoji. */
    @Test
    fun control_aShortNameKeepsItsEmoji() {
        val id = catalog.create(Project(name = "Voix"))
        catalog.rename(id, "Voix \uD83D\uDE00")
        assertEquals("Voix \uD83D\uDE00", nameOf(id))
    }
}
