package com.pocketstudio.app

import com.pocketstudio.app.instruments.*
import android.app.Application
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.PcmPlayer
import com.pocketstudio.app.library.IndexState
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
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.net.InetSocketAddress

/** C18T-77 (from the search's own tests): the excerpt of a real instrument, once the choice is made or the sheet closed. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t77ExcerptTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val piano = MultiInstruments.KNOWN.first()
    private lateinit var server: HttpServer

    @Before
    fun start() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { ex -> ex.sendResponseHeaders(404, -1); ex.close() }
        server.start()
        PackStore.releasesBase = "http://127.0.0.1:${server.address.port}/"
        PackStore.dir(app).deleteRecursively()
    }

    @After
    fun stop() {
        server.stop(0)
        PackStore.releasesBase = "https://github.com/benjaminpaquot123-netizen/pocket-studio/releases/download/"
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun <T> flow(of: SoundLibraryViewModel, name: String): MutableStateFlow<T> {
        @Suppress("UNCHECKED_CAST")
        return SoundLibraryViewModel::class.java.getDeclaredField(name).apply { isAccessible = true }.get(of) as MutableStateFlow<T>
    }

    private fun published() = PackIndex(listOf(PackEntry(piano.pack, piano.name, "${piano.pack}.zip", "a".repeat(64), 1000, family = MultiInstruments.FAMILY)))

    private fun manifest() = PackManifest(piano.pack, piano.name, MultiInstruments.FAMILY, instrument = MultiInstrument(piano.category))

    private val open = mutableStateOf(true)

    /** « Changer le son » on the first track. */
    private fun chooser(lib: SoundLibraryViewModel): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        compose.setContent { PocketStudioTheme { if (open.value) SoundChooserSheet(vm, 0, {}, real = realInstrumentsUi(vm, lib, 0) {}) } }
        compose.waitForIdle()
        return vm
    }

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
    fun theExcerptStopsOnceTheSheetIsClosed() {
        val lib = listening()
        chooser(lib)
        assertNotNull(lib.playing.value)
        open.value = false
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
}
