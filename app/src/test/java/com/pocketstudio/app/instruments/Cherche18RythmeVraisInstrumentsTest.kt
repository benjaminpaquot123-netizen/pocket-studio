package com.pocketstudio.app.instruments

import android.app.Application
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Looper
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.PcmPlayer
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.LibraryActions
import com.pocketstudio.app.library.LibraryScreen
import com.pocketstudio.app.library.LibraryUi
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.app.library.PacksUi
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.app.library.SoundRef
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.SoundChooserSheet
import com.pocketstudio.app.ui.realInstrumentsUi
import com.pocketstudio.model.*
import com.pocketstudio.ui.PocketStudioTheme
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.flow.MutableStateFlow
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
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.RandomAccessFile
import java.net.InetSocketAddress
import java.time.Duration

/** CHERCHE-18, « rythme »: the real instruments (packs with zones) and the General MIDI bank. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RythmeVraisInstrumentsTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val piano = MultiInstruments.KNOWN.first()
    private lateinit var server: HttpServer
    private val bankFile get() = InstrumentLibrary.file(app, InstrumentLibrary.bank("generaluser"))

    @Before
    fun start() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { ex -> ex.sendResponseHeaders(404, -1); ex.close() }
        server.start()
        PackStore.releasesBase = "http://127.0.0.1:${server.address.port}/"
        PackStore.dir(app).deleteRecursively()
        bankFile.delete()
    }

    @After
    fun stop() {
        server.stop(0)
        PackStore.releasesBase = "https://github.com/benjaminpaquot123-netizen/pocket-studio/releases/download/"
        bankFile.delete()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long = 100) = repeat((ms / 50).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        Thread.sleep(10)
    }

    private fun <T> flow(of: SoundLibraryViewModel, name: String): MutableStateFlow<T> {
        @Suppress("UNCHECKED_CAST")
        return SoundLibraryViewModel::class.java.getDeclaredField(name).apply { isAccessible = true }.get(of) as MutableStateFlow<T>
    }

    private fun published() = PackIndex(listOf(PackEntry(piano.pack, piano.name, "${piano.pack}.zip", "a".repeat(64), 1000, family = MultiInstruments.FAMILY)))

    private fun manifest() = PackManifest(piano.pack, piano.name, MultiInstruments.FAMILY, instrument = MultiInstrument(piano.category))

    /** « Changer le son » on the first track. */
    private fun chooser(lib: SoundLibraryViewModel): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        compose.setContent { PocketStudioTheme { SoundChooserSheet(vm, 0, {}, real = realInstrumentsUi(vm, lib, 0) {}) } }
        compose.waitForIdle()
        return vm
    }

    // A download that fails.

    @Test
    fun aRealInstrumentThatCannotBeFetchedSaysSo() {
        val lib = SoundLibraryViewModel(app)
        val packs = flow<PacksUi>(lib, "_packs")
        packs.value = packs.value.copy(index = IndexState.Ready(published()))
        val vm = chooser(lib)
        idle(500)
        packs.value = packs.value.copy(index = IndexState.Ready(published()))
        compose.waitForIdle()
        compose.onNodeWithTag("real_${piano.pack}").performScrollTo().performClick()
        val until = System.currentTimeMillis() + 20_000
        while (lib.packs.value.message == null && System.currentTimeMillis() < until) idle()
        compose.waitForIdle()
        val told = lib.packs.value.message
        assertTrue("the failure is known: $told", told.orEmpty().contains("n'a pas pu être téléchargé"))
        assertTrue(
            "it is on the screen or in the notice (${vm.notice.value})",
            vm.notice.value.orEmpty().contains("n'a pas pu") || compose.onAllNodesWithText("n'a pas pu être téléchargé", substring = true).fetchSemanticsNodes().isNotEmpty(),
        )
    }

    // The excerpt.

    private fun listening(): SoundLibraryViewModel {
        val lib = SoundLibraryViewModel(app)
        val packs = flow<PacksUi>(lib, "_packs")
        packs.value = packs.value.copy(index = IndexState.Ready(published()), installed = listOf(manifest()))
        // What ▶ leaves once the excerpt is rendered: the player running, and what it plays known.
        val player = SoundLibraryViewModel::class.java.getDeclaredField("player").apply { isAccessible = true }.get(lib) as PcmPlayer
        // Robolectric refuses the player's float samples: a plain track stands for the one it opens.
        val track = AudioTrack.Builder()
            .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(48_000).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
            .setBufferSizeInBytes(96_000).build()
        PcmPlayer::class.java.getDeclaredField("track").apply { isAccessible = true }.set(player, track)
        assertTrue("the player runs", player.isPlaying)
        flow<SoundRef?>(lib, "_playing").value = SoundRef.Instrument(piano.pack)
        return lib
    }

    @Test
    fun theExcerptStopsOnceTheInstrumentIsTaken() {
        val lib = listening()
        chooser(lib)
        assertNotNull(lib.playing.value)
        compose.onNodeWithTag("real_${piano.pack}").performScrollTo().performClick()
        compose.waitForIdle()
        assertNull("still playing", lib.playing.value)
    }

    @Test
    fun control_theExcerptStopsWithTheLibrary() {
        val lib = listening()
        assertNotNull(lib.playing.value)
        lib.closed()
        assertNull(lib.playing.value)
    }

    // Deleting the pack.

    @Test
    fun deletingAnInstrumentDoesNotPromiseThatProjectsKeepIt() {
        compose.setContent {
            PocketStudioTheme { LibraryScreen(LibraryUi(PacksUi(IndexState.Ready(published()), installed = listOf(manifest())), target = ""), LibraryActions()) }
        }
        compose.onNodeWithTag("library_delete_${piano.pack}").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("asked", 1, compose.onAllNodesWithText("Supprimer le pack ?").fetchSemanticsNodes().size)
        assertEquals("promised", 0, compose.onAllNodesWithText("Tes projets gardent ceux qu'ils utilisent", substring = true).fetchSemanticsNodes().size)
    }

    // The bank's file, damaged.

    private fun openedWithBank(damaged: Boolean): RhythmViewModel {
        if (damaged) {
            bankFile.parentFile!!.mkdirs()
            RandomAccessFile(bankFile, "rw").use { it.setLength(InstrumentLibrary.bank("generaluser").sizeBytes) }
        }
        val id = "c18i-${System.nanoTime()}"
        val p = Project(name = id, tempoBpm = 100.0)
        ProjectStore(File(app.filesDir, "projects")).save(id, p.withTrack(p.track(0).copy(instrument = InstrumentChoice(0, 0, "Piano", "generaluser"))))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 40_000
        while (vm.project.value.name != id) { assertTrue("never opened", System.currentTimeMillis() < until); idle() }
        repeat(60) { idle() }
        assertNotNull(vm.project.value.track(0).instrument)
        return vm
    }

    @Test
    fun aDamagedBankIsSaidWhenTheProjectOpens() {
        val vm = openedWithBank(damaged = true)
        assertTrue("said: ${vm.notice.value}", vm.notice.value.orEmpty().contains("abîmée"))
    }

    // The name a kept sound gives its track.

    private fun namedAfterTheKeptSound(deleted: Boolean): String {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        while (vm.favorites.value.synth.isNotEmpty()) vm.deleteSynthFavorite(0)
        idle(300)
        vm.setSynthParam(SynthPatch.RESONANCE, 0.8f)
        vm.saveSynthFavorite("Zorglub")
        vm.addTrack()
        val track = vm.project.value.instrumentTracks.last().id
        vm.selectTrack(track)
        vm.applySynthFavorite(0)
        assertEquals("Zorglub", vm.project.value.track(track).name)
        if (deleted) vm.deleteSynthFavorite(0)
        vm.useMultiInstrument(piano.pack, piano.name, piano.fallback, track)
        return vm.project.value.track(track).name
    }

    @Test
    fun aTrackNamedByADeletedKeptSoundTakesTheNameOfItsNewSound() = assertEquals(piano.name, namedAfterTheKeptSound(deleted = true))

    @Test
    fun control_aTrackNamedByAKeptSoundTakesTheNameOfItsNewSound() = assertEquals(piano.name, namedAfterTheKeptSound(deleted = false))
}
