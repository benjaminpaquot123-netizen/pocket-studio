package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.sceneLabel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

private const val CMD_SET_TRANSPORT = 5
internal const val CMD_AUTOMATION_POINT = 38
private const val CMD_STAGING = 39
private const val CMD_ARM_SCENE_SWAP = 40

/** The bar lines and the song's place as Engine.cpp keeps them (onStep, swapScene), 120 BPM in 4/4. */
internal class P55Engine : CommandSink {
    /** What each call sent outside the waiting scene: type, a, b, value. */
    val heardNow = java.util.concurrent.CopyOnWriteArrayList<List<Number>>()
    private var staging = false
    val swapsDone: Int get() = sceneSwaps()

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
        if (type == CMD_STAGING) staging = value > 0f else if (!staging) heardNow += listOf(type, a, b, value)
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
    @Synchronized override fun absoluteStep(): Int { follow(); return step().let { if (it < 0) it else it - sceneStart } }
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

/** Lot P-55: a song of one-bar parts on the real view model, over [P55Engine]. */
abstract class P55Song {
    internal val app: Application = ApplicationProvider.getApplicationContext()
    internal val engine = P55Engine()
    private var opened: RhythmViewModel? = null

    @After
    fun noEngine() {
        opened?.let { if (it.transport.value.playing) it.togglePlay() }
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    internal fun idle(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /** Parts of one bar: scenes 0 to [scenes] - 1, a kick in each, the song playing [song]. */
    internal fun open(scenes: Int, song: List<SongPart>): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = engine
        val vm = RhythmViewModel(app)
        opened = vm
        idle(100)
        vm.toggleHit(0, 0)
        vm.session.edit { it.copy(drums = it.drums.copy(steps = 16)) }
        repeat(scenes - 1) { vm.duplicateScene() }
        vm.session.edit { it.copy(song = song) }
        idle(1_000)
        return vm
    }

    internal fun scenes(vm: RhythmViewModel) = vm.project.value.song.map { it.scene }
}

/**
 * Lot P-55: one touch is one undo step.
 * S-45-1: « Je déplace ou je renomme une partie en plusieurs bouts : un seul ↶ défait tout. »
 */
@RunWith(RobolectricTestRunner::class)
class P55GestesTest : P55Song() {
    @Test
    fun aPartInSeveralPiecesMovedIsOneStep() {
        val vm = open(4, listOf(SongPart(0), SongPart(1), SongPart(2), SongPart(3)))
        // « Descendre » on the card of parts 1 and 2: one touch, a move for each piece.
        vm.moveSongPart(1, 3)
        vm.moveSongPart(1, 3)
        idle(100)
        assertEquals(listOf(0, 3, 1, 2), scenes(vm))
        vm.undo()
        assertEquals("one ↶ for the whole part", listOf(0, 1, 2, 3), scenes(vm))
    }

    @Test
    fun aPartInSeveralPiecesRenamedIsOneStep() {
        val vm = open(3, listOf(SongPart(0), SongPart(1), SongPart(2)))
        val before = vm.project.value.allScenes.indices.map { vm.project.value.sceneLabel(it) }
        vm.renameScene(1, "Pont 1")
        vm.renameScene(2, "Pont 2")
        idle(100)
        assertEquals(listOf("Pont 1", "Pont 2"), listOf(1, 2).map { vm.project.value.sceneLabel(it) })
        vm.undo()
        assertEquals("one ↶ for the whole part", before, vm.project.value.allScenes.indices.map { vm.project.value.sceneLabel(it) })
    }

    /** Two touches stay two steps, however quick. */
    @Test
    fun control_twoTouchesAreTwoSteps() {
        val vm = open(3, listOf(SongPart(0), SongPart(1), SongPart(2)))
        vm.moveSongPart(0, 1)
        idle(60)
        vm.moveSongPart(1, 2)
        idle(100)
        assertEquals(listOf(1, 2, 0), scenes(vm))
        vm.undo()
        assertEquals(listOf(1, 0, 2), scenes(vm))
        vm.renameScene(1, "Un")
        idle(60)
        vm.renameScene(1, "Deux")
        idle(100)
        vm.undo()
        assertEquals("Un", vm.project.value.sceneLabel(1))
    }
}
