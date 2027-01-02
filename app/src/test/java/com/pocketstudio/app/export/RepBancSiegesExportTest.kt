package com.pocketstudio.app.export

import android.media.MediaFormat
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.oneShare
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.TrackKind
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowMediaCodec
import java.io.File
import java.time.Duration

/**
 * T12-49, T16-02 (tour 16, eight seats: « 100 % » for more than 150 s): who holds the counter of a shared 8-track song at
 * 100 %, the app or the bench. The app alone, with an engine that says how far it really is; then the bench's engine,
 * its real render (ps_render) slow, as on a loaded machine.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = HumanTester.PHONE)
class RepBancSiegesExportTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val temp = ArrayList<File>()

    @Before
    fun codec() {
        val passThrough = ShadowMediaCodec.CodecConfig.Codec { input, output ->
            val n = minOf(input.remaining(), output.remaining())
            output.put(input.duplicate().also { it.limit(it.position() + n) })
            input.position(input.position() + n)
        }
        ShadowMediaCodec.addEncoder(MediaFormat.MIMETYPE_AUDIO_AAC, ShadowMediaCodec.CodecConfig(16 * 1024, 16 * 1024, passThrough))
        androidx.core.content.FileProvider::class.java.declaredFields
            .filter { java.lang.reflect.Modifier.isStatic(it.modifiers) && Map::class.java.isAssignableFrom(it.type) }
            .forEach { f -> f.isAccessible = true; synchronized(f.get(null)) { (f.get(null) as MutableMap<*, *>).clear() } }
    }

    @After
    fun end() {
        NativeEngine.sink = null
        ShadowMediaCodec.clearCodecs()
        h.finish()
        temp.forEach { it.delete() }
        androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory::class.java.getDeclaredField("_instance").apply { isAccessible = true }.set(null, null)
    }

    private fun pass(ms: Long) {
        var left = ms
        while (left > 0) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            runCatching { compose.mainClock.advanceTimeBy(50) }
            Thread.sleep(5)
            left -= 50
        }
        runCatching { compose.waitForIdle() }
    }

    private fun tap(tag: String) {
        val n = compose.onNodeWithTag(tag, useUnmergedTree = true)
        runCatching { n.performScrollTo() }
        n.performClick()
        pass(900)
    }

    /** One moment of the export as the window shows it, and the real time it was seen at. */
    private data class Seen(val at: Long, val stage: String?, val percent: Int)

    /** An 8-track song shared through [engine]: what the counter said until the end. */
    private fun share(engine: CommandSink): List<Seen> {
        h.start(simple = false, build = {
            toggleHit(0, 0)
            for (i in 0 until 7) {
                addTrackOf(if (i % 2 == 0) TrackKind.Bass else TrackKind.Melody)
                addNote(Note(0, 2 * NoteClip.TICKS_PER_STEP, 48 + i))
            }
        })
        pass(1500)
        assertTrue("8 tracks at least", h.vm.project.value.tracks.size >= 7)
        tap(compose.oneShare())
        NativeEngine.sink = engine
        val seen = ArrayList<Seen>()
        val start = System.currentTimeMillis()
        compose.onNodeWithTag("share_go", useUnmergedTree = true).also { n -> runCatching { n.performScrollTo() } }.performClick()
        do {
            pass(50)
            h.vm.export.value.let { if (it.running) seen += Seen(System.currentTimeMillis() - start, it.stage, (it.progress * 100).toInt()) }
            assertTrue("the export never ended: ${h.vm.export.value}", System.currentTimeMillis() - start < 60_000)
        } while (h.vm.export.value.running)
        seen += Seen(System.currentTimeMillis() - start, "end", 0)
        assertNull("no error", h.vm.export.value.error)
        assertEquals("the file is made", 1, h.vm.export.value.files.count { it.length() > 0 })
        return seen
    }

    /** The longest real time the counter stayed on 100 %. */
    private fun atFull(seen: List<Seen>): Long {
        var longest = 0L
        var from: Long? = null
        for (s in seen) {
            if (s.percent >= 100) from = from ?: s.at else { from?.let { longest = maxOf(longest, s.at - it) }; from = null }
        }
        println("MESURE T12-49 : au plus $longest ms sur 100 %, ${seen.last().at} ms en tout ; " +
            seen.zipWithNext().filter { (a, b) -> a.stage != b.stage || a.percent / 10 != b.percent / 10 }.joinToString(" | ") { (_, b) -> "${b.at} ${b.stage} ${b.percent}" })
        return longest
    }

    /** The app alone: an engine whose number is the share of the file really written, as the phone's. */
    @Test
    fun theAppsCounterDoesNotStayAtFullWhenTheEngineSaysTheTruth() {
        val honest = object : CommandSink by BenchEngine(null).also({ it.renderMs = 0 }) {
            private val inner = BenchEngine(null).also { it.renderMs = 0 }
            @Volatile private var done = 0f
            override fun exportProgress(target: Long): Float = done
            override fun exportRender(
                target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean,
                sampleRate: Int, bits: Int,
            ): ExportResult {
                for (k in 0 until 40) { done = k / 40f; Thread.sleep(100) }
                return inner.exportRender(target, path, frames, tailFrames, fadeOutFrames, autoTail, floatWav, sampleRate, bits).also { done = 1f }
            }
        }
        val full = atFull(share(honest))
        assertTrue("$full ms on 100 %", full < 1_500)
    }

    /** The bench: its render really takes 5 s (a slow ps_render); its number is not 100 % before the file is there. */
    @Test
    fun theBenchsEngineSaysFullOnlyOnceTheFileIsWritten() {
        val sound = File.createTempFile("rendu", ".wav").also { temp += it }
        writeWav(sound, 48_000 * 4)
        val slow = File.createTempFile("ps_render_lent", ".sh").also { temp += it }
        slow.writeText("#!/bin/sh\nsleep 5\ncp '${sound.absolutePath}' \"\$3\"\n")
        slow.setExecutable(true)
        val full = atFull(share(BenchEngine(slow)))
        assertTrue("$full ms on 100 % while the render was still going", full < 1_500)
    }

    /** A render that never ends: its moving number hides it from the app's own watch, so the bench stops it and the export fails. */
    @Test(timeout = 120_000)
    fun aStuckRenderOfTheBenchIsStoppedAndSaid() {
        val stuck = File.createTempFile("ps_render_fige", ".sh").also { temp += it }
        stuck.writeText("#!/bin/sh\nexec sleep 40\n")
        stuck.setExecutable(true)
        h.start(simple = false, build = { toggleHit(0, 0) })
        pass(1500)
        tap(compose.oneShare())
        NativeEngine.sink = BenchEngine(stuck).also { it.renderCapMs = 2_000 }
        val start = System.currentTimeMillis()
        compose.onNodeWithTag("share_go", useUnmergedTree = true).also { n -> runCatching { n.performScrollTo() } }.performClick()
        do pass(50) while (h.vm.export.value.running && System.currentTimeMillis() - start < 20_000)
        val state = h.vm.export.value
        if (state.running) h.vm.cancelExport()
        assertTrue("20 s later the stuck render still holds the export: $state", !state.running)
        assertTrue("the export says it failed: $state", state.error != null && state.files.isEmpty())
    }

    private fun writeWav(file: File, frames: Int) {
        val b = java.nio.ByteBuffer.allocate(44 + frames * 8).order(java.nio.ByteOrder.LITTLE_ENDIAN)
        b.put("RIFF".toByteArray()).putInt(36 + frames * 8).put("WAVEfmt ".toByteArray()).putInt(16).putShort(3).putShort(2)
            .putInt(48_000).putInt(48_000 * 8).putShort(8).putShort(32).put("data".toByteArray()).putInt(frames * 8)
        repeat(frames) { k -> val v = 0.3f * kotlin.math.sin(k * 0.05f); b.putFloat(v).putFloat(v) }
        file.writeBytes(b.array())
    }
}
