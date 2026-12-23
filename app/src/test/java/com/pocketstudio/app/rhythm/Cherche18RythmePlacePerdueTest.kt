package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.session.PartIntent
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * CHERCHE-18, zone « rythme »: the song's place is lost when the part playing takes a new scene, or
 * when a part added before it is undone. Red on the frozen code.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmePlacePerdueTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The bar lines and the song's place as Engine.cpp keeps them (onStep, swapScene), 120 BPM in 4/4. */
    private class Engine : CommandSink {
        private var next = 1L
        private var since = -1L
        private var sceneStart = 0
        private var songStart = 0
        private var swapAt = -1
        private var armedAt = 0
        private var swapSong = -1  // the song step the swap armed goes to, -1: not a song swap
        private var ends = false
        private var swaps = 0

        private fun step(): Int = if (since < 0) -1 else ((SystemClock.uptimeMillis() - since) / 125).toInt()

        private fun follow() {
            val t = step()
            if (t < 0 || swapAt < 0) return
            val at = maxOf(if (swapAt == 0) 1 else swapAt, armedAt - sceneStart + 1).let { (it + 15) / 16 * 16 }
            if (sceneStart + at > t) return
            sceneStart += at
            if (swapSong >= 0) songStart = sceneStart - swapSong
            swapAt = -1
            swaps++
            if (ends) since = -1L
        }

        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target != 0L) return
            follow()
            when (type) {
                CMD_SET_TRANSPORT -> {
                    since = if (value > 0f) SystemClock.uptimeMillis() else -1L
                    sceneStart = 0
                    songStart = 0
                    swapAt = -1
                }
                CMD_ARM_SCENE_SWAP -> {
                    swapAt = if (a < 0) -1 else a
                    ends = b == 2
                    swapSong = if (b == 1) value.toInt() else -1
                    armedAt = step().coerceAtLeast(0)
                }
            }
        }
        @Synchronized override fun songStep(): Int { follow(); return step().let { if (it < 0) -1 else it - songStart } }
        @Synchronized override fun playPosition(): Double { follow(); return step().let { if (it < 0) -1.0 else (it - sceneStart).toDouble() } }
        @Synchronized override fun transportStep(): Int { follow(); return step() }
        override fun absoluteStep(): Int = transportStep()
        override fun transportPosition(): Double = transportStep().toDouble()
        @Synchronized override fun sceneSwaps(): Int { follow(); return swaps }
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

    /** The song [parts] (its scenes from 0, [repeats] bars each) from its start on ▶. */
    private fun playing(parts: List<Int>, repeats: Int): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = engine
        val vm = RhythmViewModel(app)
        opened = vm
        idle(100)
        vm.toggleHit(0, 0)
        repeat(parts.max()) { vm.duplicateScene() }
        parts.forEach { vm.addSongPart(it) }
        parts.indices.forEach { vm.setSongRepeats(it, repeats) }
        assertEquals("the song made", parts.map { it to repeats }, vm.project.value.song.map { it.scene to it.repeats })
        vm.toggleSong()
        assertTrue("the song plays", vm.transport.value.playing)
        assertEquals("from its first part", 0, vm.sessionUi.value.songIndex)
        return vm
    }

    /** What [bars] bars play, one by one, as "part on now:bar of the song"; [at] is called in the middle of each. */
    private fun heard(vm: RhythmViewModel, bars: Int, at: (Int) -> Unit): List<String> = List(bars) { bar ->
        idle(1_000)
        val now = "${vm.sessionUi.value.songIndex}:${engine.songStep() / 16}"
        at(bar)
        idle(1_000)
        now
    }

    @Test
    fun aVariationOfThePartPlayingKeepsTheSongsPlace() {
        val vm = playing(listOf(0, 1, 0, 1), 2)
        assertEquals(listOf("0:0", "0:1", "1:2", "1:3", "2:4"), heard(vm, 5) { if (it == 0) vm.partIntent(0, PartIntent.Variation) })
    }

    @Test
    fun aVariationOfAPartPlayedOnceLetsTheSongGoOn() {
        val vm = playing(listOf(0, 1), 2)
        assertEquals(listOf("0:0", "0:1", "1:2", "1:3"), heard(vm, 4) { if (it == 0) vm.partIntent(0, PartIntent.Variation) })
    }

    @Test
    fun control_aVariationOfThePartToComeKeepsTheSongsPlace() {
        val vm = playing(listOf(0, 1, 0, 1), 2)
        assertEquals(listOf("0:0", "0:1", "1:2", "1:3", "2:4"), heard(vm, 5) { if (it == 0) vm.partIntent(1, PartIntent.Variation) })
    }

    /** A B A B, A doubled while it plays; ↶ during B: B is the second part again, A and B follow. */
    @Test
    fun undoingAPartAddedEarlierKeepsThePartPlaying() {
        val vm = playing(listOf(0, 1, 0, 1), 1)
        assertEquals(listOf("0:0", "1:1", "2:2", "2:2", "3:3"), heard(vm, 5) { if (it == 0) vm.duplicateSongPart(0) else if (it == 2) vm.undo() })
    }

    @Test
    fun control_undoingAPartAddedEarlierInASongOfDifferentParts() {
        val vm = playing(listOf(0, 1, 2, 3), 1)
        assertEquals(listOf("0:0", "1:1", "2:2", "2:2", "3:3"), heard(vm, 5) { if (it == 0) vm.duplicateSongPart(0) else if (it == 2) vm.undo() })
    }

    /** The screens not following the song: A, one bar, made two bars long while it plays: both are heard, then B. */
    @Test
    fun aPartMadeLongerWhileItPlaysIsHeardWhole() {
        val vm = playing(listOf(0, 1, 0, 1), 1)
        vm.setFollowSong(false)
        vm.showSceneToEdit(0)
        assertEquals(listOf("0:0", "0:1", "1:2"), heard(vm, 3) { if (it == 0) vm.setDrumBars(2) })
    }

    @Test
    fun aPartMadeLongerByItsNotesWhileItPlaysIsHeardWhole() {
        val vm = playing(listOf(0, 1, 0, 1), 1)
        vm.setFollowSong(false)
        vm.showSceneToEdit(0)
        assertEquals(listOf("0:0", "0:1", "1:2"), heard(vm, 3) { if (it == 0) vm.setNoteClipSteps(32) })
    }

    @Test
    fun aPartMadeLongerByIts303WhileItPlaysIsHeardWhole() {
        val vm = playing(listOf(0, 1, 0, 1), 1)
        vm.setFollowSong(false)
        vm.showSceneToEdit(0)
        assertEquals(listOf("0:0", "0:1", "1:2"), heard(vm, 3) { if (it == 0) vm.setAcidBars(2) })
    }

    /** The same length given by the part's number of times, a gesture that tells the engine at once. */
    @Test
    fun control_aPartRepeatedWhileItPlaysIsHeardWhole() {
        val vm = playing(listOf(0, 1, 0, 1), 1)
        vm.setFollowSong(false)
        vm.showSceneToEdit(0)
        assertEquals(listOf("0:0", "0:1", "1:2"), heard(vm, 3) { if (it == 0) vm.setSongRepeats(0, 2) })
    }

    private companion object {
        const val CMD_SET_TRANSPORT = 5
        const val CMD_ARM_SCENE_SWAP = 40
    }
}
