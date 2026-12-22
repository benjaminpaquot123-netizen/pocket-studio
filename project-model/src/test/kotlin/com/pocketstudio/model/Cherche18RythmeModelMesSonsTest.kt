package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** CHERCHE-18, seen from the zone « rythme »: a damaged list of kept sounds must not take the sounds with it. Red on the frozen code. */
class Cherche18RythmeModelMesSonsTest {
    @get:Rule val tmp = TemporaryFolder()

    /** A sound kept two hours ago, the list then left as [index] says; what the library's opening (tidy, then list) leaves on disk. */
    private fun soundLeft(index: (File) -> Unit): Boolean {
        val store = MySoundStore(File(tmp.root, MySoundStore.DIR))
        val f = store.newFile().apply { writeBytes(ByteArray(64) { it.toByte() }) }
        store.add(MySound(f.nameWithoutExtension, "Voix", "vocal", f.name, seconds = 2.0, bpm = 98.0, root = 9, minor = true, createdAt = 1L))
        val now = System.currentTimeMillis()
        assertTrue(f.setLastModified(now - 2 * MySoundStore.STALE_MS))
        index(File(store.dir, MySoundStore.INDEX))
        MySoundStore(store.dir).run { cleanUp(now); list() }
        return f.isFile
    }

    @Test
    fun aDamagedListLeavesTheSoundsOnDisk() = assertEquals(true, soundLeft { it.writeText("{ not json") })

    @Test
    fun control_aHealthyListKeepsItsSounds() = assertEquals(true, soundLeft { })
}
