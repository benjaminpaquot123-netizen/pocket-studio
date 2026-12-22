package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** CHERCHE-18, files zone, « Ma bibliothèque »: red tests of the defects found (docs/audits/ultra/cherche-18/fichiers.md). */
class Cherche18FichiersMesSonsTest {
    @get:Rule val tmp = TemporaryFolder()

    private fun keep(store: MySoundStore, name: String): MySound {
        val f = store.newFile()
        f.writeBytes(ByteArray(64))
        return store.add(MySound(f.nameWithoutExtension, name, "vocal", f.name, seconds = 2.0, createdAt = 1L))
    }

    /** What opening the library does (MySoundLibrary.refresh): clean up, then list. */
    @Test
    fun aDamagedListNeverErasesTheKeptSounds() {
        val dir = File(tmp.root, MySoundStore.DIR)
        val store = MySoundStore(dir)
        val now = System.currentTimeMillis()
        val files = listOf("Voix", "Boucle").map { File(dir, keep(store, it).file) }
        files.forEach { it.setLastModified(now - 2 * MySoundStore.STALE_MS) }
        File(dir, MySoundStore.INDEX).writeText("{ pas du json")
        val fresh = MySoundStore(dir)
        fresh.cleanUp(now)
        fresh.list()
        assertEquals("sounds still on the phone", 2, files.count { it.exists() })
    }

    /** Control: the same list, whole: everything stays. */
    @Test
    fun controlAWholeListKeepsTheSounds() {
        val dir = File(tmp.root, MySoundStore.DIR)
        val store = MySoundStore(dir)
        val now = System.currentTimeMillis()
        val file = File(dir, keep(store, "Voix").file).apply { setLastModified(now - 2 * MySoundStore.STALE_MS) }
        MySoundStore(dir).cleanUp(now)
        assertTrue(file.exists())
    }

    @Test
    fun aNameTooLongIsNeverCutThroughAnEmoji() {
        val store = MySoundStore(File(tmp.root, MySoundStore.DIR))
        val kept = keep(store, "Voix")
        store.rename(kept.id, "a".repeat(MySounds.MAX_NAME - 1) + "\uD83C\uDFB9")
        val name = store.list().single().name
        assertTrue("last character: %04x".format(name.last().code), !name.last().isHighSurrogate() && name.last() != '?' && name.last() != '\uFFFD')
    }
}
