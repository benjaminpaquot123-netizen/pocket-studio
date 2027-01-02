package com.pocketstudio.app.library

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.MySoundStore
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * S-n3-4: « Je ferme la bibliothèque juste quand un message d'erreur arrive, ou l'appli est tuée juste après : je le lis une
 * fois, ni zéro ni deux. »
 */
@RunWith(RobolectricTestRunner::class)
class P44LibraryWordsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val dir = File(app.filesDir, MySoundStore.DIR)
    private val told = File(dir, "sons-hors-liste.dit")
    private val open = mutableStateOf(true)
    private val words = "Des sons que tu as gardés ne s'affichent plus ici"

    @Before
    @After
    fun emptyLibrary() {
        dir.deleteRecursively()
        runBlocking { MySoundLibrary.refresh(app) }
        MySoundLibrary.trouble.value?.let(::troubleNotice)
        MySoundLibrary.troubleRead()
    }

    /** The library on the screen, then a kept sound its list no longer names; its words have just come. */
    private fun theWordsCome() {
        compose.mainClock.autoAdvance = false
        compose.setContent { PocketStudioTheme { if (open.value) LibraryScreen(LibraryUi(PacksUi(), target = "le pad 1 (Kick)"), LibraryActions()) } }
        pass(300)
        runBlocking { MySoundLibrary.keep(app, Pcm(FloatArray(960), 2, 48_000), "Voix", "vocal") }
        assertTrue(File(dir, MySoundStore.INDEX).delete())
        dir.listFiles()!!.forEach { it.setLastModified(System.currentTimeMillis() - 2 * MySoundStore.STALE_MS) }
        find()
        assertEquals("set up", MySoundLibrary.Trouble.SOUNDS_UNLISTED, MySoundLibrary.trouble.value)
        repeat(4) { pass(16) }
        assertTrue("the words are not on the screen", compose.onAllNodesWithText(words, substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
    }

    private fun pass(ms: Long) {
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        compose.mainClock.advanceTimeBy(ms)
    }

    private fun find() { runBlocking { MySoundLibrary.refresh(app) } }

    private fun close() {
        open.value = false
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
        repeat(4) { pass(16) }
    }

    @Test
    fun closedJustAsTheWordsComeTheyAreSaidNextTime() {
        theWordsCome()
        close()
        find()
        assertNotNull("never read, and never said again", MySoundLibrary.trouble.value)
    }

    @Test
    fun readThenTheAppKilledTheyAreNotSaidAgain() {
        theWordsCome()
        repeat(30) { pass(100) }
        // The app is killed here: the library never says it is closed. Written on a worker.
        val end = System.currentTimeMillis() + 5_000
        while (!told.exists() && System.currentTimeMillis() < end) Thread.sleep(20)
        assertTrue("only the closing notes what was read", told.exists())
        assertEquals(dir.listFiles()!!.filter { it.name.endsWith(".wav") }.map { it.name }, told.readLines())
    }

    /** A change not kept, read; the next one is kept; the one after is not, just as the library closes. */
    @Test
    fun aNewChangeNotKeptIsNotTakenForTheOneRead() {
        compose.mainClock.autoAdvance = false
        compose.setContent { PocketStudioTheme { if (open.value) LibraryScreen(LibraryUi(PacksUi(), target = "le pad 1 (Kick)"), LibraryActions()) } }
        pass(300)
        val sound = runBlocking { MySoundLibrary.keep(app, Pcm(FloatArray(960), 2, 48_000), "Voix", "vocal") }
        val full = File(dir, MySoundStore.INDEX + ".tmp")
        fun rename(name: String) = runBlocking { MySoundLibrary.rename(app, sound.id, name) }
        File(full, "x").mkdirs()
        rename("Refrain")
        repeat(30) { pass(100) }
        assertEquals("set up: read", MySoundLibrary.Trouble.NOT_WRITTEN, MySoundLibrary.shown)
        full.deleteRecursively()
        rename("Couplet")
        repeat(4) { pass(16) }
        assertNull("set up: kept", MySoundLibrary.trouble.value)
        File(full, "x").mkdirs()
        rename("Pont")
        repeat(4) { pass(16) }
        close()
        assertEquals("never said", MySoundLibrary.Trouble.NOT_WRITTEN, MySoundLibrary.trouble.value)
    }

    @Test
    fun control_readThenClosedTheyAreSaidOnce() {
        theWordsCome()
        repeat(30) { pass(100) }
        assertNotNull("gone while the library is open", MySoundLibrary.trouble.value)
        close()
        find()
        assertNull("said twice", MySoundLibrary.trouble.value)
    }
}
