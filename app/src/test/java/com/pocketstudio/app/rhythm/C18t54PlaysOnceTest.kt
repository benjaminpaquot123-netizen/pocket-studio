package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.ui.playPosition
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * V1-069: no song and « À la fin : s'arrêter »: « ▶ le morceau » plays the part once; the top says « en boucle »
 * only of what does loop.
 */
@RunWith(RobolectricTestRunner::class)
class C18t54PlaysOnceTest {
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

    private fun topSaysLoop(vm: RhythmViewModel): Boolean =
        playPosition(vm.project.value, playing = true, songIndex = -1, bar = 0, playFrom = 0, loopPart = false)!!.loop

    @Test
    fun theTopNeverSaysLoopWhenThePartPlaysOnce() {
        val engine = Engine()
        val vm = emptySong(loops = false, engine)
        vm.toggleWholeSong()
        idle(100)
        assertTrue("it plays", vm.transport.value.playing)
        assertFalse("the top says « en boucle » while it stops after one pass", topSaysLoop(vm))
        engine.endHere()
        idle(200)
        assertFalse("stopped at its end", vm.transport.value.playing)
        vm.togglePlay()
        idle(100)
        assertTrue("▶ on the part loops again, and says so", topSaysLoop(vm))
    }

    @Test
    fun aSongSetToStartAgainPlaysInALoopAndSaysSo() {
        val engine = Engine()
        val vm = emptySong(loops = true, engine)
        vm.toggleWholeSong()
        idle(100)
        assertTrue(topSaysLoop(vm))
        engine.endHere()
        idle(200)
        assertTrue("it plays on", vm.transport.value.playing)
    }
}
