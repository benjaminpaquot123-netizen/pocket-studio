package com.pocketstudio.app.library

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.hasOwnFx
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * REV-107 (L35): in the assistant's « Avec le rythme », the style's effects on a pad (its inserts, its sends) were
 * set on the pad's strip but the pad was never routed to it: the line was heard dry. Each pad with effects of its
 * own now plays through its strip, as in the song.
 */
@RunWith(RobolectricTestRunner::class)
class L35LineDemoPadFxTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    /** The export engine's commands recorded (the preview renders on one), nothing rendered. */
    private class Sink : CommandSink {
        private var next = 1L
        val posts = ArrayList<List<Number>>()
        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target != 0L) posts += listOf(type, value, a, b)
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        // A short quiet render: the kit voices it stands for are read (an empty one would end the preview early).
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 4_800) { 0.1f }
        override fun exportDestroy(target: Long) = Unit
    }

    @After
    fun clear() {
        NativeEngine.sink = null
    }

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
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(2)
        }
        return result!!.getOrThrow()
    }

    @Test
    fun aPadWithItsOwnEffectsPlaysThroughItsStrip() {
        val sink = Sink()
        NativeEngine.sink = sink
        val library = SoundLibraryViewModel(app)
        var checked = 0
        for (style in StarterWizard.STYLES) {
            library.chooseStyle(style.id)
            shadowOf(Looper.getMainLooper()).idle()
            val rows = library.wizard.value.rows
            // The last line with a sound: the beat before it is heard too.
            val last = style.lines.lastOrNull { rows[it.role]?.sound != null } ?: continue
            val fx = StarterWizard.effectsMixer(style, style.lines.map { it.role }.toSet(), acid = false)
            val withFx = style.lines.take(style.lines.indexOf(last) + 1)
                .filter { rows[it.role]?.enabled == true || it == last }
                .map { it.role.lane }
                .filter { fx.channels[Mixer.padChannel(it)].hasOwnFx() }
            if (withFx.isEmpty()) continue
            synchronized(sink) { sink.posts.clear() }
            await { library.previewForTest(SoundRef.LineDemo(last.role, rows[last.role]!!.sound!!)) }
            val routed = synchronized(sink) { sink.posts.filter { it[0] == CMD_PAD_STRIP && it[1] == 1f }.map { it[2].toInt() }.toSet() }
            assertEquals("${style.id}: pads routed to their strip", withFx.toSet(), withFx.toSet().intersect(routed))
            checked++
        }
        assertTrue("a style whose pads have effects of their own", checked > 0)
    }

    private companion object {
        /** NativeEngine.CMD_PAD_STRIP. */
        const val CMD_PAD_STRIP = 66
    }
}
