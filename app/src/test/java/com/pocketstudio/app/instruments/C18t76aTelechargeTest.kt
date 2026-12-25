package com.pocketstudio.app.instruments

import android.app.Application
import android.os.Looper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.app.library.PacksUi
import com.pocketstudio.app.library.QueueUi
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
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-76A (C18-rythme-180, 181, 182, 167): a real instrument asked for while it downloads, during a queue, or offline. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t76aTelechargeTest {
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

    private fun packs(lib: SoundLibraryViewModel): MutableStateFlow<PacksUi> {
        @Suppress("UNCHECKED_CAST")
        return SoundLibraryViewModel::class.java.getDeclaredField("_packs").apply { isAccessible = true }.get(lib) as MutableStateFlow<PacksUi>
    }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) { assertTrue("never: $what", System.currentTimeMillis() < until); idle() }
        compose.waitForIdle()
    }

    /**
     * The panel fed by the app's own [realInstrumentsUi], plus what lot 76B adds to that call (AppRoot.kt):
     * `list = packs.index`, `message = packs.message`, `retry = { libraryVm.refreshPacks() }`.
     */
    private fun panel(lib: SoundLibraryViewModel) {
        val vm = RhythmViewModel(app)
        compose.setContent {
            PocketStudioTheme {
                val packs by lib.packs.collectAsState()
                val ui = realInstrumentsUi(vm, lib, 0) {}
                val published = (packs.index as? IndexState.Ready)?.index?.packs?.associateBy { it.id }.orEmpty()
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    RealInstruments(
                        RealInstrumentsUi(
                            realItems(published, packs.installed, packs.downloading, emptySet(), null, null, list = packs.index),
                            pick = ui.pick, preview = ui.preview, cancel = ui.cancel, use808 = ui.use808, is808 = ui.is808,
                            message = packs.message, retry = { lib.refreshPacks() },
                        ),
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    /** « Changer le son » on the first track. */
    private fun chooser(lib: SoundLibraryViewModel): RhythmViewModel {
        val vm = RhythmViewModel(app)
        compose.setContent { PocketStudioTheme { SoundChooserSheet(vm, 0, {}, real = realInstrumentsUi(vm, lib, 0) {}) } }
        compose.waitForIdle()
        return vm
    }

    private fun touch() {
        compose.onNodeWithTag("real_${piano.pack}").performScrollTo().performClick()
        compose.waitForIdle()
    }

    private lateinit var shown: SoundLibraryViewModel
    private lateinit var sounds: RhythmViewModel

    /** Is the piano still on its way after [touches] touches? */
    private fun onItsWay(touches: Int): Boolean {
        val lib = SoundLibraryViewModel(app)
        shown = lib
        val vm = chooser(lib)
        sounds = vm
        waitFor("the list") { lib.packs.value.index is IndexState.Ready }
        touch()
        waitFor("the download") { piano.pack in lib.packs.value.downloading }
        repeat(touches - 1) { touch() }
        idle(1500)
        assertEquals("control: the track is the piano's", piano.pack, vm.project.value.track(0).multi.pack)
        return piano.pack in lib.packs.value.downloading
    }

    @Test
    fun touchingAnInstrumentTwiceDoesNotThrowItsDownloadAway() = assertTrue("the download is gone", onItsWay(2))

    /** The download is stopped by its own button, which says so. */
    @Test
    fun theDownloadHasItsOwnNamedStop() {
        assertTrue(onItsWay(1))
        val stop = compose.onNodeWithTag("real_stop_${piano.pack}").performScrollTo()
        assertEquals("Arrêter le téléchargement : ${piano.name}", stop.fetchSemanticsNode().config[SemanticsProperties.ContentDescription].joinToString(" "))
        stop.performClick()
        idle(1500)
        assertTrue("still coming", piano.pack !in shown.packs.value.downloading)
    }

    @Test
    fun control_oneTouchDownloadsTheInstrument() = assertTrue(onItsWay(1))

    /** « Tout compléter » at work on another pack, which the server holds back: the piano asked for meanwhile comes after it. */
    @Test
    fun anInstrumentAskedForDuringTheQueueIsNotForgotten() {
        val other = CountDownLatch(1)
        held = other
        val house = PackEntry("house-test", "House", "house-test.zip", "b".repeat(64), SIZE)
        PackStore.catalogueForTest = { PackIndex(published().packs + house) }
        try {
            val lib = SoundLibraryViewModel(app)
            val vm = chooser(lib)
            waitFor("the list") { lib.packs.value.index is IndexState.Ready }
            packs(lib).let { it.value = it.value.copy(seen = setOf(piano.pack)) }
            lib.downloadAll(complete = true)
            assertEquals("control: the queue holds the other pack only", 1, lib.packs.value.queue?.count)
            touch()
            idle(500)
            assertEquals("control: the track is the piano's", piano.pack, vm.project.value.track(0).multi.pack)
            assertTrue("control: the queue still works", lib.packs.value.queue != null && piano.pack !in lib.packs.value.downloading)
            other.countDown()
            waitFor("the end of the queue") { lib.packs.value.queue == null }
            waitFor("the piano, its turn come") { piano.pack in lib.packs.value.downloading }
        } finally {
            other.countDown()
        }
    }

    /** The piano is coming, the track plays another sound since: touching the piano gives it back to the track. */
    @Test
    fun anInstrumentOnItsWayCanStillBeChosen() {
        assertTrue(onItsWay(1))
        sounds.use808(0)
        idle(300)
        assertTrue("control: another sound", sounds.project.value.track(0).engine != InstrumentTrack.ENGINE_MULTI)
        touch()
        idle(300)
        assertEquals("the touch did nothing", InstrumentTrack.ENGINE_MULTI, sounds.project.value.track(0).engine)
        assertEquals(piano.pack, sounds.project.value.track(0).multi.pack)
        assertTrue("the download is gone", piano.pack in shown.packs.value.downloading)
    }

    /** The download fails: said where it was asked for, with the reason. */
    @Test
    fun aRealInstrumentThatCannotBeFetchedSaysSo() {
        PackStore.releasesBase = "http://127.0.0.1:${server.address.port}/missing/"
        server.createContext("/missing/") { ex -> ex.sendResponseHeaders(404, -1); ex.close() }
        val lib = SoundLibraryViewModel(app)
        panel(lib)
        waitFor("the list") { lib.packs.value.index is IndexState.Ready }
        touch()
        waitFor("the failure") { lib.packs.value.message != null }
        val told = lib.packs.value.message.orEmpty()
        assertTrue("control: known, with the reason: $told", "n'a pas pu être téléchargé : " in told)
        assertEquals("on the screen", 1, compose.onAllNodesWithText(told, substring = true, useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    private fun soon(offline: Boolean): Int {
        PackStore.catalogueForTest = { if (offline) throw java.io.IOException("offline") else PackIndex(emptyList()) }
        val lib = SoundLibraryViewModel(app)
        panel(lib)
        waitFor("the list's answer") { if (offline) lib.packs.value.index is IndexState.Failed else lib.packs.value.index is IndexState.Ready }
        return compose.onAllNodesWithText("Bientôt disponible", substring = true, useUnmergedTree = true).fetchSemanticsNodes().size
    }

    @Test
    fun offlineTheRealInstrumentsAreNotSaidToComeSoon() {
        assertEquals(0, soon(offline = true))
        PackStore.catalogueForTest = { published() }
        compose.onNodeWithText("Réessayer").performScrollTo().performClick()
        waitFor("the list, tried again") { compose.onAllNodesWithText("À télécharger", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun control_anInstrumentNotPublishedIsSaidToComeSoon() = assertTrue(soon(offline = false) > 0)

    private companion object {
        const val SIZE = 1000L
    }
}
