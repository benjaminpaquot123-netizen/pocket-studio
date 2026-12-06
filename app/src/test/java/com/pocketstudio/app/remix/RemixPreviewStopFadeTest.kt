package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * REV-21 (L23): « Arrêter l'écoute du Remix ne fait pas de clic. » Stopping posted « preview off » (the engine fades
 * over 5 ms) and took the song's stems out of the engine in the same instant: the fade had nothing left to play.
 * The stems now leave once the fade is over.
 */
@RunWith(RobolectricTestRunner::class)
class RemixPreviewStopFadeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        val events = ArrayList<String>()
        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (type == 47) events += "play:${value.toInt()}"  // CMD_PLAY_PREVIEW
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        @Synchronized override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (kind == CommandSink.Install.PreviewStems) events += "stems:$sample"
        }
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = 1L
        override fun sampleFrames(handle: Long): Long = 0L
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = 1L
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        override fun stemsLoad(paths: Array<String>): Long = 7L
        override fun stemsFrames(handle: Long): Long = 48_000L * 20
        @Synchronized override fun stemsRelease(handle: Long): Boolean { events += "release:$handle"; return true }
        override fun stemPosition(): Long = -1L
    }

    private val sink = Sink()

    @After
    fun tearDown() { NativeEngine.sink = null }

    private fun idle(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun playing(vm: RemixViewModel, set: StemSet) {
        vm.playAll(set)
        val until = System.currentTimeMillis() + 30_000
        while (vm.preview.value?.playing != true) {
            assertTrue("the song never played", System.currentTimeMillis() < until)
            idle(10)
            Thread.sleep(5)
        }
    }

    @Test
    fun stoppingLetsTheFadeEndBeforeTheStemsLeave() {
        NativeEngine.sink = sink
        val vm = RemixViewModel(app)
        val set = StemSet(File(app.filesDir, "stems/song"), "Ma chanson", 20.0, 1L)
        playing(vm, set)
        synchronized(sink) { sink.events.clear() }
        vm.stop()
        synchronized(sink) {
            assertEquals("stopping did not fade the song out", "play:0", sink.events.firstOrNull())
            assertFalse("the stems left with the fade still playing (a click)", "stems:0" in sink.events)
        }
        assertEquals("the screen still shows the song playing", null, vm.preview.value)
        idle(100)
        synchronized(sink) {
            assertTrue("the stems never left the engine after the fade", "stems:0" in sink.events)
            assertTrue("the stems were let go before the engine dropped them", sink.events.indexOf("release:7") > sink.events.indexOf("stems:0"))
        }
    }

    @Test
    fun anotherSongStartedRightAwayIsNotTakenOut() {
        NativeEngine.sink = sink
        val vm = RemixViewModel(app)
        val a = StemSet(File(app.filesDir, "stems/a"), "A", 20.0, 1L)
        val b = StemSet(File(app.filesDir, "stems/b"), "B", 20.0, 2L)
        playing(vm, a)
        playing(vm, b)
        synchronized(sink) { sink.events.clear() }
        idle(100)
        synchronized(sink) { assertFalse("the late clean-up took the new song out", "stems:0" in sink.events) }
        assertTrue("the new song stopped", vm.preview.value?.playing == true)
    }
}
