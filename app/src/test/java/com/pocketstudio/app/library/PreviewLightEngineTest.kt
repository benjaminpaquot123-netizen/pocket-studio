package com.pocketstudio.app.library

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.learn.LearnViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.learn.SoundGlossary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.concurrent.atomic.AtomicInteger

/**
 * REV-128: a sound, a demo, a style or a glossary example heard before use renders on a light
 * private engine (few long effects, much less memory), never on an export's full one.
 */
@RunWith(RobolectricTestRunner::class)
class PreviewLightEngineTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The engine's stand-in: counts the full and the light private engines asked for. */
    private class Sink : CommandSink {
        private var next = 1L
        val full = AtomicInteger()
        val light = AtomicInteger()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++.also { full.incrementAndGet() }
        @Synchronized override fun exportCreatePreview(): Long = next++.also { light.incrementAndGet() }
        override fun exportRender(
            target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean,
            sampleRate: Int, bits: Int,
        ): ExportResult = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray =
            FloatArray(2 * 4800) { 0.1f * kotlin.math.sin(it * 0.05f) }
        override fun exportDestroy(target: Long) = Unit
    }

    private val sink = Sink()

    /** Runs [block] on the main thread (the loads switch to it) while this thread turns its looper. */
    private fun <T> await(block: suspend () -> T): T {
        var done = false
        var result: Result<T>? = null
        CoroutineScope(Dispatchers.Main).launch {
            result = runCatching { block() }
            done = true
        }
        val until = System.currentTimeMillis() + 60_000
        while (!done) {
            check(System.currentTimeMillis() < until) { "waited too long" }
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
            Thread.sleep(2)
        }
        return result!!.getOrThrow()
    }

    @Before
    fun setUp() {
        NativeEngine.sink = sink
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    @Test
    fun theEngineClassAsksForALightEngineOnlyForAPreview() {
        OfflineExport(preview = true).use { assertTrue(it.preview) }
        OfflineExport().use { assertTrue(!it.preview) }
        assertEquals(1, sink.light.get())
        assertEquals(1, sink.full.get())
    }

    @Test
    fun libraryPreviewsAskForALightEngine() {
        val library = SoundLibraryViewModel(app)
        library.demoSync = {}
        assertNotNull("kit voice", await { library.loadForTest(SoundRef.Kit(0)) })
        assertNotNull("demo", await { library.loadForTest(SoundRef.Demo(0)) })
        assertNotNull("style", await { library.loadForTest(SoundRef.StyleDemo(StarterWizard.STYLES.first().id)) })
        assertTrue("light engines: ${sink.light.get()}", sink.light.get() >= 3)
        assertEquals("a full engine for a preview", 0, sink.full.get())
    }

    @Test
    fun aGlossaryExampleAsksForALightEngine() {
        val learn = LearnViewModel(app)
        learn.sync = {}
        learn.play(SoundGlossary.ALL.first { it.key == "kick" })
        val until = System.currentTimeMillis() + 30_000
        while (sink.light.get() == 0 && System.currentTimeMillis() < until) {
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(50))
            Thread.sleep(5)
        }
        assertTrue("the example was never rendered", sink.light.get() > 0)
        assertEquals("a full engine for a preview", 0, sink.full.get())
        learn.stop()
    }
}
