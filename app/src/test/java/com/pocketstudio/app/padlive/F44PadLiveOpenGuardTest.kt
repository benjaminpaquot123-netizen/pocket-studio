package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * Lot F44, LP-12 (guard): « Quand j'ouvre Pad Live, aucun pad ne joue tout seul. »
 * The home « Live » project fills an empty page on its own when it is shown; that filling never
 * starts a pad nor the playback.
 */
@RunWith(RobolectricTestRunner::class)
class F44PadLiveOpenGuardTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private fun tone() = Pcm(FloatArray(48_000) { 0.2f * kotlin.math.sin(it * 0.01f) }, 2, 48_000)

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Sink()
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    @Test
    fun aPageFilledOnItsOwnStartsNothing() {
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        val toggled = mutableListOf<Int>()
        vm.padLive.toggleForTest = { toggled += it }
        vm.padLive.makerForTest = PackMaker { _, _, _ ->
            listOf(
                PackSound(0, tone(), "Boucle") { file -> LiveClip(file, "Boucle", 4) },
                PackSound(1, tone(), "Basse") { file -> LiveClip(file, "Basse", 4) },
            )
        }
        // The home « Live » project, page B shown and still empty.
        vm.session.edit { p -> p.copy(tempoBpm = 100.0, padLive = PadLiveSet(home = true, page = 1), live = PadLive.newProject().live) }
        vm.padLive.fillShownPage { emptyMap() }
        waitFor("page B filled") { vm.padLive.busy.value == null && vm.project.value.live.at(PadLive.pad(1, 0)) != null }
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue("no pad started on its own: $toggled", toggled.isEmpty())
        assertFalse("the playback did not start on its own", vm.transport.value.playing)
    }
}
