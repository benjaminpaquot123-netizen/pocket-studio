package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.library.MySoundLibrary
import com.pocketstudio.app.library.troubleNotice
import com.pocketstudio.model.MySoundStore
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.io.RandomAccessFile
import kotlin.concurrent.thread

/** Lot C18T-N6: closing the library counts as read only what it showed, and never holds the screen for the disk. */
@RunWith(RobolectricTestRunner::class)
class C18tN6SonsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val dir = File(app.filesDir, MySoundStore.DIR)

    @Before
    @After
    fun emptyLibrary() {
        dir.deleteRecursively()
        runBlocking { MySoundLibrary.refresh(app) }
        MySoundLibrary.troubleRead()
    }

    /** A kept sound its list no longer names, found as the library opens, hours later. */
    private fun lose() {
        runBlocking { MySoundLibrary.keep(app, Pcm(FloatArray(960), 2, 48_000), "Voix", "vocal") }
        assertTrue(File(dir, MySoundStore.INDEX).delete())
        dir.listFiles()!!.forEach { it.setLastModified(System.currentTimeMillis() - 2 * MySoundStore.STALE_MS) }
        find()
    }

    private fun find() { runBlocking { MySoundLibrary.refresh(app) } }

    @Test
    fun closedJustAsTheWordsComeTheyAreStillToBeSaid() {
        lose()
        assertEquals(MySoundLibrary.Trouble.SOUNDS_UNLISTED, MySoundLibrary.trouble.value)
        MySoundLibrary.troubleRead()  // never shown
        find()
        assertNotNull("taken as read", MySoundLibrary.trouble.value)
    }

    /** A change that could not be written, said just as the library closes: nothing on the disk would say it again. */
    @Test
    fun aChangeNotKeptIsStillSaidAtTheNextOpening() {
        val kept = runBlocking { MySoundLibrary.keep(app, Pcm(FloatArray(960), 2, 48_000), "Voix", "vocal") }
        // A folder that is not empty where the list is written: the write fails.
        File(dir, MySoundStore.INDEX + ".tmp/x").mkdirs()
        runBlocking { MySoundLibrary.rename(app, kept.id, "Refrain") }
        assertEquals(MySoundLibrary.Trouble.NOT_WRITTEN, MySoundLibrary.trouble.value)
        MySoundLibrary.troubleRead()  // never shown
        assertEquals("lost", MySoundLibrary.Trouble.NOT_WRITTEN, MySoundLibrary.trouble.value)
        MySoundLibrary.trouble.value!!.let(::troubleNotice)
        MySoundLibrary.troubleRead()
        assertNull("said again", MySoundLibrary.trouble.value)
    }

    @Test
    fun controlTheWordsShownAreSaidOnce() {
        lose()
        MySoundLibrary.trouble.value!!.let(::troubleNotice)
        MySoundLibrary.troubleRead()
        find()
        assertNull("said again", MySoundLibrary.trouble.value)
    }

    /** The file of what was said, made a pipe nobody holds: whoever opens it waits. */
    @Test
    fun closingTheLibraryNeverWaitsForTheDisk() {
        lose()
        MySoundLibrary.trouble.value!!.let(::troubleNotice)
        val pipe = File(dir, "sons-hors-liste.dit")
        assertEquals("control: the pipe", 0, ProcessBuilder("mkfifo", pipe.path).start().waitFor())
        val closing = thread(isDaemon = true) { MySoundLibrary.troubleRead() }
        try {
            closing.join(5_000)
            assertFalse("the screen waits for the disk", closing.isAlive)
        } finally {
            // Held open at both ends, then let go: whoever waited goes on.
            RandomAccessFile(pipe, "rw").use { Thread.sleep(300); pipe.delete() }
            closing.join(5_000)
        }
    }
}
