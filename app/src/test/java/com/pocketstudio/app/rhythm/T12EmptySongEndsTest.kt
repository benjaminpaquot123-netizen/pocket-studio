package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.sceneSteps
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
 * T12-71: no song (empty timeline) and « À la fin : s'arrêter »: « ▶ le morceau » plays the part open once, then stops
 * (it looped without end). « recommencer »: it loops, as before.
 */
@RunWith(RobolectricTestRunner::class)
class T12EmptySongEndsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A phone's engine as far as the song's end goes: the ends armed, and [endHere] its bar line (a swap counted). */
    private class Engine : CommandSink {
        private var next = 1L
        @Volatile var swaps = 0
        val endsArmed = ArrayList<Int>()
        fun endHere() { swaps++ }
        override fun sceneSwaps(): Int = swaps
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L && type == CMD_ARM_SCENE_SWAP && a >= 0 && b == 2) synchronized(endsArmed) { endsArmed += a }
        }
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

        companion object { const val CMD_ARM_SCENE_SWAP = 40 }
    }

    private var vmUnderTest: RhythmViewModel? = null

    @After
    fun noEngine() {
        vmUnderTest?.let { if (it.transport.value.playing) it.togglePlay() }
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    private fun idle(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun emptySong(loops: Boolean, engine: Engine): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = engine
        val vm = RhythmViewModel(app)
        vmUnderTest = vm
        vm.toggleHit(0, 0)
        vm.setSongLoops(loops)
        assertTrue("no song", vm.project.value.song.isEmpty())
        return vm
    }

    @Test
    fun anEmptySongSetToStopPlaysThePartOnceThenStops() {
        val engine = Engine()
        val vm = emptySong(loops = false, engine)
        vm.toggleWholeSong()
        assertTrue(vm.transport.value.playing)
        idle(100)
        val steps = vm.project.value.sceneSteps(vm.project.value.scene)
        assertEquals("the end is armed after one pass of the part (« À la fin : s'arrêter »)", listOf(steps), synchronized(engine.endsArmed) { engine.endsArmed.toList() })
        assertTrue("still playing before its end", vm.transport.value.playing)
        engine.endHere()
        idle(200)
        assertFalse("the part played once: the app stops with the engine", vm.transport.value.playing)
    }

    @Test
    fun aPartPickedDuringThePassPlaysOnItsBarLineWithoutStopping() {
        val engine = Engine()
        val vm = emptySong(loops = false, engine)
        vm.newScene()
        val other = vm.project.value.scene
        vm.selectScene(0)
        idle(50)
        vm.toggleWholeSong()
        idle(100)
        assertTrue("an end armed", synchronized(engine.endsArmed) { engine.endsArmed.isNotEmpty() })
        vm.selectScene(other)
        idle(50)
        engine.endHere() // the engine swaps to the part picked on that bar line (the end was replaced by the swap)
        idle(200)
        assertTrue("the part picked plays: the pass's end was dropped", vm.transport.value.playing)
    }

    @Test
    fun anEmptySongSetToStartOverLoops() {
        val engine = Engine()
        val vm = emptySong(loops = true, engine)
        vm.toggleWholeSong()
        idle(200)
        assertTrue("« À la fin : recommencer »: no end armed", synchronized(engine.endsArmed) { engine.endsArmed.isEmpty() })
        assertTrue(vm.transport.value.playing)
    }
}
