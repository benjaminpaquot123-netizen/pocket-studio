package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.library.MySoundLibrary
import com.pocketstudio.model.MySoundStore
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot C18T-93: opening the library ([MySoundLibrary.refresh], the only caller of the clean-up) never takes a kept sound. */
@RunWith(RobolectricTestRunner::class)
class C18t93LibraryCleanUpTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val dir = File(app.filesDir, MySoundStore.DIR)
    private val index = File(dir, MySoundStore.INDEX)

    @Before
    @After
    fun emptyLibrary() {
        dir.deleteRecursively()
        runBlocking { MySoundLibrary.refresh(app) }
    }

    private fun keep(name: String): File = runBlocking {
        File(dir, MySoundLibrary.keep(app, Pcm(FloatArray(960), 2, 48_000), name, "vocal").file)
    }

    private fun openHoursLater() {
        dir.listFiles()!!.forEach { it.setLastModified(System.currentTimeMillis() - 2 * MySoundStore.STALE_MS) }
        runBlocking { MySoundLibrary.refresh(app) }
    }

    @Test
    fun openingTheLibraryWithoutItsListKeepsTheSounds() {
        val old = keep("Voix")
        assertTrue(index.delete())
        openHoursLater()
        assertTrue("opened", old.exists())
        keep("Nouveau")
        openHoursLater()
        assertTrue("opened after a new sound", old.exists())
        assertEquals(listOf("Nouveau"), MySoundLibrary.sounds.value.map { it.name })
    }

    @Test
    fun openingTheLibraryWithARefusedEntryKeepsItsSound() {
        val old = keep("Voix")
        keep("Boucle")
        index.writeText(index.readText().replace("\"id\":\"${old.nameWithoutExtension}\"", "\"id\":\"../x\""))
        openHoursLater()
        assertTrue("opened", old.exists())
        runBlocking { MySoundLibrary.rename(app, MySoundLibrary.sounds.value.single().id, "Refrain") }
        openHoursLater()
        assertTrue("opened after a change", old.exists())
        assertEquals(listOf("Refrain"), MySoundLibrary.sounds.value.map { it.name })
    }

    @Test
    fun controlOpeningTheLibraryStillRemovesALeftover() {
        val kept = keep("Voix")
        val leftover = File(dir, "reste.wav").apply { writeBytes(ByteArray(8)) }
        openHoursLater()
        assertFalse(leftover.exists())
        assertTrue(kept.exists())
    }
}
