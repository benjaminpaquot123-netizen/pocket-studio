package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.TargetChoice
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.Duration

/** CHERCHE-18, zone « rythme »: a listening choice made after an export. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeExportEcouteTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** An engine as far as an export reads it: each render writes a short silent WAV. */
    private class Renders : CommandSink {
        private var next = 1L
        override fun sceneSwaps(): Int = 0
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult {
            val data = 4_800 * 4
            val h = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
            h.put("RIFF".toByteArray()).putInt(36 + data).put("WAVE".toByteArray()).put("fmt ".toByteArray()).putInt(16)
                .putShort(1).putShort(2).putInt(48_000).putInt(48_000 * 4).putShort(4).putShort(16).put("data".toByteArray()).putInt(data)
            RandomAccessFile(File(path), "rw").use { it.setLength(0); it.write(h.array()); it.write(ByteArray(data)) }
            return ExportResult.Ok
        }
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    @After
    fun noEngine() {
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    /** A song of one part, « Streaming » chosen, then exported (the export has ended). */
    private fun exportedWithATarget(last: TargetChoice = TargetChoice.STREAMING): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Renders()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.addSongPart(0)
        vm.chooseLoudnessTarget(TargetChoice.CLUB)
        vm.chooseLoudnessTarget(last)
        assertEquals(last, com.pocketstudio.model.LoudnessTargets.choiceOf(vm.project.value.mixer))
        vm.exportWav()
        val end = System.currentTimeMillis() + 20_000
        while (System.currentTimeMillis() < end) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            val e = vm.export.value
            if (!e.running && (e.files.isNotEmpty() || e.error != null)) break
            Thread.sleep(20)
        }
        val e = vm.export.value
        assertTrue("the export ended with its file: error=${e.error} files=${e.files}", e.files.isNotEmpty() && !e.running)
        return vm
    }

    private fun staleAfter(what: String, edit: RhythmViewModel.() -> Unit): Boolean {
        val vm = exportedWithATarget()
        assertFalse("fresh before $what", vm.export.value.staleFor(vm.project.value))
        val before = vm.project.value
        vm.edit()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200))
        assertTrue("$what changed nothing", vm.project.value != before)
        return vm.export.value.staleFor(vm.project.value)
    }

    @Test
    fun control_aHitAddedChangesTheSong() = assertTrue(staleAfter("a hit") { toggleHit(1, 4) })

    @Test
    fun loopingThePartIsNoChangeOfTheSong() = assertFalse(staleAfter("« Partie »") { setLoopPart(!project.value.loopPart) })

    @Test
    fun startingAgainAtTheEndIsNoChangeOfTheSong() = assertFalse(staleAfter("« À la fin »") { setSongLoops(!project.value.songLoops) })

    @Test
    fun theLiveLaunchGridIsNoChangeOfTheSong() = assertFalse(staleAfter("« Lancer à »") { setLiveQuantum(4) })

    @Test
    fun theRowsOfLiveCellsAreNoChangeOfTheSong() = assertFalse(staleAfter("« Cases »") { setLiveRows(12) })
}
