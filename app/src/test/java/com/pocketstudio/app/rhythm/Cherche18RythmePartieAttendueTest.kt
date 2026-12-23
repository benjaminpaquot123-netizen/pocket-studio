package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: a gesture made while a part waits for its bar line. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmePartieAttendueTest {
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

    private fun stop(vm: RhythmViewModel) {
        vm.togglePlay()
        idle(100)
        assertFalse("the music stopped", vm.transport.value.playing)
    }

    // ---- ■ before the bar line ----

    @Test
    fun control_aCopyMadeWhilePlayingIsShownAtTheBarLine() {
        val vm = open()
        play(vm)
        vm.duplicateScene()
        idle(100)
        engine.barLine()
        idle(200)
        stop(vm)
        assertEquals("the copy", 1, vm.project.value.scene)
    }

    @Test
    fun control_aCopyMadeWithTheMusicStoppedIsShown() {
        val vm = open()
        vm.duplicateScene()
        assertEquals("the copy", 1, vm.project.value.scene)
    }

    @Test
    fun aCopyMadeWhilePlayingIsShownAfterAStopBeforeTheBarLine() {
        val vm = open()
        play(vm)
        vm.duplicateScene()
        idle(100)
        assertEquals("the copy waits", 1, vm.sessionUi.value.pending)
        stop(vm)
        assertEquals("the copy", 1, vm.project.value.scene)
    }

    @Test
    fun thePartChosenWhilePlayingIsShownAfterAStopBeforeTheBarLine() {
        val vm = open()
        vm.duplicateScene()
        vm.selectScene(0)
        play(vm)
        vm.selectScene(1)
        idle(100)
        assertEquals("part B waits", 1, vm.sessionUi.value.pending)
        stop(vm)
        assertEquals("part B", 1, vm.project.value.scene)
    }

    // ---- ● during the one pass of « ▶ le morceau » without a song ----

    private fun onePass(vm: RhythmViewModel) {
        vm.setSongLoops(false)
        assertTrue("no song", vm.project.value.song.isEmpty())
        vm.toggleWholeSong()
        idle(100)
        assertTrue("the music plays", vm.transport.value.playing)
    }

    @Test
    fun control_aTakeOverThePartPlayingGoesOnUntilItsStop() {
        val vm = open()
        vm.setSongLoops(false)
        play(vm)
        vm.toggleRecord()
        idle(500)
        assertTrue("the take goes on", vm.recording.value)
        vm.toggleRecord()
    }

    @Test
    fun aTakeStartedDuringTheOnePassGoesOnUntilItsStop() {
        val vm = open()
        onePass(vm)
        vm.toggleRecord()
        idle(100)
        assertTrue("the take is on", vm.recording.value)
        engine.barLine() // the end armed by « ▶ le morceau »
        idle(200)
        assertTrue("the take goes on", vm.recording.value)
    }

    // ---- ↶ of a copy that waits ----

    /** Parts A, B (empty) and C, or A and C only; A plays, its copy waits, ↶. */
    private fun undoneCopy(emptyBetween: Boolean): RhythmViewModel {
        val vm = open()
        vm.duplicateScene()
        if (emptyBetween) {
            vm.duplicateScene()
            vm.selectScene(1)
            vm.clearScene()
        }
        vm.selectScene(0)
        idle(100)
        play(vm)
        vm.duplicateScene()
        idle(100)
        assertEquals("where the copy goes", if (emptyBetween) 1 else 2, vm.sessionUi.value.pending)
        vm.undo()
        idle(100)
        return vm
    }

    @Test
    fun control_aCopyAtTheEndUndoneNoLongerWaits() = assertNull(undoneCopy(emptyBetween = false).sessionUi.value.pending)

    @Test
    fun aCopyInAnEmptyPartUndoneNoLongerWaits() {
        val vm = undoneCopy(emptyBetween = true)
        engine.barLine()
        idle(200)
        assertEquals("part A plays on", 0, vm.project.value.scene)
    }
}
