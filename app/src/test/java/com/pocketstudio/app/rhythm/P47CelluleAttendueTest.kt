package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** P-47: a cell that waits while another part is chosen (S-88-5). */
@RunWith(RobolectricTestRunner::class)
class P47CelluleAttendueTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The engine as far as the bar lines go: [barLine] is the swap armed taking place. */
    private class Engine : CommandSink {
        private var next = 1L
        @Volatile var swaps = 0
        fun barLine() { swaps++ }
        override fun sceneSwaps(): Int = swaps
        /** Pad hits put down while the next part is being staged. */
        val staged = ArrayList<List<Int>>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { if (posting) staged += listOf(type, a, b) }
        @Volatile var posting = false
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private val engine = Engine()
    private var opened: RhythmViewModel? = null

    @After
    fun noEngine() {
        opened?.let { if (it.transport.value.playing) it.togglePlay() }
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    private fun idle(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /** Part A alone, a kick on its first step; the music stopped. */
    private fun open(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = engine
        val vm = RhythmViewModel(app)
        opened = vm
        idle(100)
        vm.toggleHit(0, 0)
        assertEquals("on part A", 0, vm.project.value.scene)
        return vm
    }

    private fun play(vm: RhythmViewModel) {
        vm.togglePlay()
        idle(100)
        assertTrue("the music plays", vm.transport.value.playing)
    }

    /** Parts A, B and C; A plays, the drums of B wait for the bar; then the part C is chosen. */
    @Test
    fun aCellChangedOnceAnotherPartIsChosenLeavesThatPartAsItIs() {
        val vm = open()
        vm.duplicateScene()
        vm.duplicateScene()
        vm.selectScene(0)
        idle(100)
        play(vm)
        vm.launchPad(SongPart.DRUMS, 1)
        vm.selectScene(2)
        idle(100)
        assertEquals("the part C waits", 2, vm.sessionUi.value.pending)
        engine.posting = true
        vm.restageCell(SongPart.DRUMS, 1)
        engine.posting = false
        assertEquals("nothing of B goes over the part C", emptyList<List<Int>>(), engine.staged)
        engine.barLine()
        idle(200)
        assertEquals("the part C plays", 2, vm.project.value.scene)
    }
}
