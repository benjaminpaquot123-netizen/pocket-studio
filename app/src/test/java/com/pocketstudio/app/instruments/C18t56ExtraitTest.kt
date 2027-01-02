package com.pocketstudio.app.instruments

import android.app.Application
import android.os.Looper
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.SoundChooserSheet
import com.pocketstudio.app.ui.realInstrumentsUi
import com.pocketstudio.model.*
import com.pocketstudio.ui.PocketStudioTheme
import com.sun.net.httpserver.HttpServer
import java.io.File
import java.net.InetSocketAddress
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18T-56, V1-055: ▶ on a real instrument still to download plays its excerpt, or says why not where one looks. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t56ExtraitTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val piano = MultiInstruments.KNOWN.first()
    private lateinit var server: HttpServer
    private val threads = Executors.newCachedThreadPool()
    @Volatile private var over = false
    @Volatile private var held: CountDownLatch? = null

    @Before
    fun start() {
        File(app.filesDir, "projects").deleteRecursively()
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.executor = threads
        // A slow line: the pack's bytes come one by one.
        server.createContext("/") { ex ->
            runCatching {
                // The pack the queue brings: held back, then refused.
                if ("house-test" in ex.requestURI.path) {
                    held?.await(30, TimeUnit.SECONDS)
                    ex.sendResponseHeaders(404, -1)
                    return@runCatching
                }
                ex.sendResponseHeaders(200, SIZE)
                var sent = 0L
                while (sent < SIZE && !over) { ex.responseBody.write(1); ex.responseBody.flush(); sent++; Thread.sleep(20) }
            }
            ex.close()
        }
        server.start()
        PackStore.releasesBase = "http://127.0.0.1:${server.address.port}/"
        PackStore.dir(app).deleteRecursively()
        PackStore.catalogueForTest = { published() }
    }

    @After
    fun stop() {
        over = true
        server.stop(0)
        threads.shutdownNow()
        PackStore.catalogueForTest = null
        PackStore.releasesBase = "https://github.com/benjaminpaquot123-netizen/pocket-studio/releases/download/"
    }

    private fun idle(ms: Long = 100) = repeat((ms / 50).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        Thread.sleep(10)
    }

    private fun published() = PackIndex(listOf(PackEntry(piano.pack, piano.name, "${piano.pack}.zip", "a".repeat(64), SIZE, family = MultiInstruments.FAMILY)))

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) { assertTrue("never: $what", System.currentTimeMillis() < until); idle() }
        compose.waitForIdle()
    }

    /** « Changer le son » on the first track. */
    private fun chooser(lib: SoundLibraryViewModel): RhythmViewModel {
        val vm = RhythmViewModel(app)
        compose.setContent { PocketStudioTheme { SoundChooserSheet(vm, 0, {}, real = realInstrumentsUi(vm, lib, 0) {}) } }
        compose.waitForIdle()
        return vm
    }

    /** ▶ on an instrument not on the phone, its excerpt out of reach: a word says it, in sight. */
    @Test
    fun ecouterUnInstrumentATelechargerDitPourquoiRienNeJoue() {
        val lib = SoundLibraryViewModel(app)
        lib.playForTest = { _, _ -> false }  // the phone refuses the excerpt: the shortest way to « impossible »
        chooser(lib)
        waitFor("the list") { lib.packs.value.index is IndexState.Ready }
        compose.onNodeWithTag("real_play_${piano.pack}").performScrollTo().performClick()
        waitFor("the reason") { lib.packs.value.message != null }
        idle(500)
        compose.onNodeWithTag("real_message").assertIsDisplayed()
        compose.onNodeWithText(lib.packs.value.message!!, substring = true, useUnmergedTree = true).assertIsDisplayed()
    }

    /** The same ▶: under the reason, a button offers to download that instrument, and does. */
    @Test
    fun ecouterUnInstrumentATelechargerProposeDeLeTelecharger() {
        val lib = SoundLibraryViewModel(app)
        lib.playForTest = { _, _ -> false }
        chooser(lib)
        waitFor("the list") { lib.packs.value.index is IndexState.Ready }
        compose.onNodeWithTag("real_play_${piano.pack}").performScrollTo().performClick()
        waitFor("the reason") { lib.packs.value.message != null }
        idle(500)
        assertTrue("nothing comes without a touch", piano.pack !in lib.packs.value.downloading)
        compose.onNodeWithTag("real_message_get").performScrollTo().assertIsDisplayed().performClick()
        waitFor("the download") { piano.pack in lib.packs.value.downloading }
        compose.onNodeWithTag("real_message_get").assertDoesNotExist()
    }

    private companion object {
        const val SIZE = 1000L
    }
}
