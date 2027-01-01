package com.pocketstudio.app.library

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.MySoundStore
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * N-06-1: « Un changement de ma bibliothèque ne s'enregistre pas alors que j'ai déjà quitté l'écran : l'appli me le dit tout de
 * suite. », in the whole app.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class P44NotKeptTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val dir = File(app.filesDir, MySoundStore.DIR)
    private val words = "Ce changement n'a pas pu être gardé"

    @Before
    fun engine() {
        emptyLibrary()
        NativeEngine.sink = BenchEngine()
    }

    @After
    fun end() {
        h.finish()
        NativeEngine.sink = null
        emptyLibrary()
    }

    private fun emptyLibrary() {
        dir.deleteRecursively()
        runBlocking { MySoundLibrary.refresh(app) }
        MySoundLibrary.trouble.value?.let(::troubleNotice)
        MySoundLibrary.troubleRead()
    }

    /** A new name the phone has no room for, its write ending once the library is left. */
    private fun aNameNotKept() {
        val kept = runBlocking { MySoundLibrary.keep(app, Pcm(FloatArray(960), 2, 48_000), "Voix", "vocal") }
        File(dir, MySoundStore.INDEX + ".tmp/x").mkdirs()
        runBlocking { MySoundLibrary.rename(app, kept.id, "Refrain") }
        assertEquals("set up", MySoundLibrary.Trouble.NOT_WRITTEN, MySoundLibrary.trouble.value)
    }

    private fun onScreen() = shell.nodes().any { n -> Tour6Shell.textsOf(n).any { words in it } }

    @Test
    fun aChangeNotKeptIsSaidOutOfTheLibrary() {
        h.start()
        aNameNotKept()
        assertTrue("nothing is said", shell.reached(5_000) { onScreen() })
        assertNull("it would be said again in the library", MySoundLibrary.trouble.value)
    }

    @Test
    fun theWordsAlreadyOnTheScreenStay() {
        h.start()
        h.vm._notice.value = "Autre message"
        shell.idle(100)
        aNameNotKept()
        shell.reached(5_000) { words in h.vm.notice.value.orEmpty() }
        val said = h.vm.notice.value.orEmpty()
        assertTrue("« $said »", "Autre message" in said && words in said)
    }

    @Test
    fun aSecondChangeNotKeptIsNotWrittenTwice() {
        h.start()
        h.vm._notice.value = "Autre message"
        shell.idle(100)
        repeat(2) {
            aNameNotKept()
            assertTrue("never taken over", shell.reached(5_000) { MySoundLibrary.trouble.value == null })
            File(dir, MySoundStore.INDEX + ".tmp").deleteRecursively()
        }
        val said = h.vm.notice.value.orEmpty()
        assertEquals("« $said »", 1, said.split(words).size - 1)
    }
}
