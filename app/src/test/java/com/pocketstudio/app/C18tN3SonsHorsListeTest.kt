package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.library.MySoundLibrary
import com.pocketstudio.app.library.keptNotice
import com.pocketstudio.app.library.troubleNotice
import com.pocketstudio.model.MySound
import com.pocketstudio.model.MySoundStore
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot C18T-N3: kept sounds the list no longer names are told, once, and stay on the phone; V1-181 in what is said of a kept sound. */
@RunWith(RobolectricTestRunner::class)
class C18tN3SonsHorsListeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val dir = File(app.filesDir, MySoundStore.DIR)
    private val index = File(dir, MySoundStore.INDEX)

    @Before
    @After
    fun emptyLibrary() {
        I18n.lang = Lang.FR
        dir.deleteRecursively()
        runBlocking { MySoundLibrary.refresh(app) }
        MySoundLibrary.troubleRead()
    }

    private fun keep(name: String): File = runBlocking {
        File(dir, MySoundLibrary.keep(app, Pcm(FloatArray(960), 2, 48_000), name, "vocal").file)
    }

    /** What the library says as it opens, hours later. */
    private fun open(): String? {
        dir.listFiles()!!.forEach { it.setLastModified(System.currentTimeMillis() - 2 * MySoundStore.STALE_MS) }
        runBlocking { MySoundLibrary.refresh(app) }
        return MySoundLibrary.trouble.value?.let(::troubleNotice)
    }

    @Test
    fun soundsWithoutTheirListAreToldOnceAndKept() {
        val old = keep("Voix")
        assertTrue(index.delete())
        val said = open()
        assertNotNull("nothing said", said)
        assertTrue("said: $said", "restent sur le téléphone" in said!!)
        MySoundLibrary.troubleRead()
        assertNull("said again at the next opening", open())
        keep("Nouveau")
        assertNull("said again after a new sound", open())
        assertTrue(old.exists())
        assertEquals(listOf("Nouveau"), MySoundLibrary.sounds.value.map { it.name })
    }

    @Test
    fun aSoundItsListRefusesIsToldToo() {
        val old = keep("Voix")
        keep("Boucle")
        index.writeText(index.readText().replace("\"id\":\"${old.nameWithoutExtension}\"", "\"id\":\"../x\""))
        assertNotNull("nothing said", open())
        // Not read yet (the app stopped before the library was left): still to be told.
        assertNotNull(open())
        MySoundLibrary.troubleRead()
        assertNull(open())
        // Another one lost since: that is news.
        val second = keep("Chœur")
        index.writeText(index.readText().replace("\"id\":\"${second.nameWithoutExtension}\"", "\"id\":\"../y\""))
        assertNotNull("the second one is not told", open())
        assertTrue(old.exists() && second.exists())
    }

    /** The list that cannot be read has its own words, which say it all: no second notice behind them. */
    @Test
    fun controlADamagedListIsToldInItsOwnWordsOnly() {
        val old = keep("Voix")
        index.writeText("{")
        assertEquals(troubleNotice(MySoundLibrary.Trouble.LIST_DAMAGED), open())
        runBlocking { MySoundLibrary.damageTold(app) }
        MySoundLibrary.troubleRead()
        assertNull(open())
        assertTrue(old.exists())
    }

    /** Deleted by the user beside a list read in part, its file stays: they know, nothing is « lost ». */
    @Test
    fun controlASoundIDeletedIsNotToldAsLost() {
        val old = keep("Voix")
        keep("Boucle")
        index.writeText(index.readText().replace("\"id\":\"${old.nameWithoutExtension}\"", "\"id\":\"../x\""))
        assertNotNull(open())
        MySoundLibrary.troubleRead()
        val mine = MySoundLibrary.sounds.value.single()
        runBlocking { MySoundLibrary.delete(app, mine.id) }
        assertTrue("control: its file stays", File(dir, mine.file).exists())
        assertNull(open())
    }

    @Test
    fun controlAWholeListSaysNothing() {
        keep("Voix")
        File(dir, "reste.wav").writeBytes(ByteArray(8))
        assertNull(open())
        assertEquals(1, dir.listFiles()!!.count { it.extension == "wav" })
    }

    /** V1-181: « « Go! » » once kept, in every language. */
    @Test
    fun aKeptSoundHasOnePairOfQuotes() {
        val kept = MySound(id = "a", name = "« Go! »", kind = "vocal", file = "a.wav")
        val plain = kept.copy(name = "Go!")
        for (lang in Lang.entries) {
            I18n.lang = lang
            assertEquals("$lang", keptNotice(plain), keptNotice(kept))
        }
    }
}
