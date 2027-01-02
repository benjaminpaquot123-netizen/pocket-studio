package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Lot C18T-06, C18-fichiers-15: a list that cannot be read never erases a kept sound. */
class C18t06MySoundsTest {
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

    /** The day after, once a new list exists beside the damaged one: the old sounds are still there. */
    @Test
    fun theDayAfterADamagedListTheSoundsAreStillThere() {
        val dir = File(tmp.root, MySoundStore.DIR)
        val store = MySoundStore(dir)
        val now = System.currentTimeMillis()
        val old = File(dir, keep(store, "Voix").file)
        File(dir, MySoundStore.INDEX).writeText("{ pas du json")
        val fresh = MySoundStore(dir)
        fresh.list()
        keep(fresh, "Nouveau")
        old.setLastModified(now - 2 * MySoundStore.STALE_MS)
        MySoundStore(dir).cleanUp(now)
        assertTrue(old.exists())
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
}
