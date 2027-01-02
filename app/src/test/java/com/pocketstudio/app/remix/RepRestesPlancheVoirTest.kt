package com.pocketstudio.app.remix

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** V1-120, from the board of the tracks: « Je pose la voix sur un pad puis je touche « Voir » : ce pad apparaît, choisi. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class RepRestesPlancheVoirTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    /** The songs' stems are read (20 s each); nothing sounds. */
    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        @Synchronized override fun stemsLoad(paths: Array<String>): Long = next++
        override fun stemsFrames(handle: Long): Long = FRAMES
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray =
            FloatArray((minOf(count, FRAMES - start).coerceAtLeast(0) * 2).toInt()) { 0.1f }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        @Synchronized override fun stemsStretched(handle: Long, ratio: Double): Long = next++
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    @Before
    fun appViewModels() {
        NativeEngine.sink = Sink()
        h.appViewModelsOfThisTest()
    }

    @After
    fun end() {
        h.finish()
        NativeEngine.sink = null
        StemStore.dirFor(h.app, SONG).parentFile?.deleteRecursively()
        CutShelfStore.of(h.app).removeSong(SONG)
    }

    private fun settle() = repeat(10) { shell.idle(100) }

    private fun tap(tag: String) {
        assertTrue("« $tag » is not on the screen", shell.reached(10_000) { shell.has(tag) })
        if (shell.has("notice_close")) { shell.tap("notice_close"); settle() }
        runCatching { compose.onNodeWithTag(tag, useUnmergedTree = true).performScrollTo() }
        shell.tap(tag)
        settle()
    }

    private fun start() {
        val dir = StemStore.dirFor(h.app, SONG).apply { mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        val song = StemStore.commit(dir, "Boys", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0))
        h.start(build = { useSong(song) })
        androidx.lifecycle.ViewModelProvider(com.pocketstudio.app.projects.AppViewModels.of(h.app))[RemixViewModel::class.java].refreshSets()
        settle()
    }

    /** The voice, one second, sent as the screens send it; waits for what is said of it. */
    private fun send(dest: StemDestination) {
        val board = h.vm.stemBoard
        board.send(StemSelection(SONG, 3, 48_000L, 96_000L), dest)
        assertTrue("nothing said: ${board.state.value}", shell.reached(15_000) { board.state.value.busy == null && board.state.value.message != null })
        settle()
    }

    private fun board() {
        tap("tab_Sons")
        tap("sons_Remix")
        tap("remix_open_board")
        assertTrue("the board", shell.reached(10_000) { shell.has("board_close") || shell.has("stem_board") })
    }

    @Test
    fun seeAfterTheVoiceOnADrumPadShowsThatPad() {
        start()
        h.vm.selectPad(0)
        board()
        send(StemDestination.Pad(5))
        assertNotNull("mise en place", h.vm.project.value.drums.lanes[5].sample)
        tap("board_message_see")
        assertTrue("the pads are not on the screen", shell.has("open_library"))
        assertEquals("the pad chosen", 5, h.vm.transport.value.selectedPad)
    }

    /** A free live pad stays what « Voir » opens for a piece that went there. */
    @Test
    fun seeAfterTheVoiceOnALivePadOpensTheLive() {
        start()
        board()
        send(StemDestination.Pad())
        tap("board_message_see")
        assertFalse("the drum pads instead of the Live", shell.has("open_library"))
        assertTrue("the Live is not on the screen", shell.has("live_pad_0"))
    }

    private companion object {
        const val SONG = "song-mine"
        const val FRAMES = 48_000L * 20
    }
}
