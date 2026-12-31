package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.allScenes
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

/** C18T-57B, point 7: a waiting part that ↶ empties. */
@RunWith(RobolectricTestRunner::class)
class C18t57bEmptiedPartTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The engine as far as the bar lines go: [barLine] is the swap armed taking place. */
    private class Engine : CommandSink {
        private var next = 1L
        @Volatile var swaps = 0
        fun barLine() { swaps++ }
        override fun sceneSwaps(): Int = swaps
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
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

    /**
     * Part B empty; A plays, B is filled then waits its turn, ↶ takes back what filled it: nothing is left to play in
     * B, so A plays on and B waits no more.
     */
    @Test
    fun aPartEmptiedByUndoIsNotPlayedEmpty() {
        val vm = open()
        vm.duplicateScene()
        vm.selectScene(1)
        vm.clearScene()
        vm.toggleHit(1, 4)
        vm.selectScene(0)
        idle(100)
        play(vm)
        vm.selectScene(1)
        idle(100)
        assertEquals("B waits", 1, vm.sessionUi.value.pending)
        var steps = 0
        while (filled(vm) && steps++ < 5) vm.undo()
        idle(100)
        assertTrue("↶ emptied B", !filled(vm))
        assertNull("the empty part still waits", vm.sessionUi.value.pending)
        engine.barLine()
        idle(200)
        assertEquals("part A plays on", 0, vm.project.value.scene)
    }

    private fun filled(vm: RhythmViewModel) = vm.project.value.allScenes.getOrNull(1)?.isEmpty == false

    /** The same with a part C after it: B is still there, empty, between two parts. */
    @Test
    fun anEmptiedPartBetweenTwoOthersIsNotPlayedEmpty() {
        val vm = open()
        vm.duplicateScene()
        vm.duplicateScene()
        vm.selectScene(1)
        vm.clearScene()
        vm.toggleHit(1, 4)
        vm.selectScene(0)
        idle(100)
        play(vm)
        vm.selectScene(1)
        idle(100)
        assertEquals("B waits", 1, vm.sessionUi.value.pending)
        var steps = 0
        while (filled(vm) && steps++ < 5) vm.undo()
        idle(100)
        assertTrue("↶ emptied B, C is still there", !filled(vm) && vm.project.value.allScenes.size == 3)
        assertNull("the empty part still waits", vm.sessionUi.value.pending)
        engine.barLine()
        idle(200)
        assertEquals("part A plays on", 0, vm.project.value.scene)
    }
}
