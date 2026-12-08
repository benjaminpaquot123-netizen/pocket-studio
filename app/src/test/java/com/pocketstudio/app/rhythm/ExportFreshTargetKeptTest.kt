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

/**
 * Lot C03, SEA-60: right after an export made without changing anything, the Mix page called the song « changed since
 * this export », and « Annuler » took back the loudness target chosen before the export (the file just made aims at it).
 * Acceptance: when I have just exported without changing anything, I see « Prêt à partager » and Annuler does not undo
 * the target chosen before the export.
 */
@RunWith(RobolectricTestRunner::class)
class ExportFreshTargetKeptTest {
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

    @Test
    fun anExportJustMadeIsReadyToShare() {
        val vm = exportedWithATarget()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
        assertFalse("nothing changed since the export: « Prêt à partager »", vm.export.value.staleFor(vm.project.value))
    }

    @Test
    fun undoAfterTheExportKeepsTheTargetChosenBefore() {
        val vm = exportedWithATarget()
        vm.undo()
        assertEquals("the file just made aims at « Streaming »: Annuler keeps it", TargetChoice.STREAMING, com.pocketstudio.model.LoudnessTargets.choiceOf(vm.project.value.mixer))
    }

    @Test
    fun anotherTargetChosenAfterTheExportIsNoChangeOfTheSong() {
        val vm = exportedWithATarget(TargetChoice.APPLE)
        vm.chooseLoudnessTarget(TargetChoice.STREAMING)
        assertFalse("the target aims the NEXT file: no « changé depuis cet export »", vm.export.value.staleFor(vm.project.value))
    }

    @Test
    fun undoAfterTheExportStillUndoesTheEditBeforeIt() {
        val vm = exportedWithATarget()
        vm.undo()
        assertEquals("Annuler went past the target, onto the song's own last edit", 0, vm.project.value.song.size)
        assertEquals(TargetChoice.STREAMING, com.pocketstudio.model.LoudnessTargets.choiceOf(vm.project.value.mixer))
    }

    @Test
    fun aTargetChosenAfterTheExportIsUndoneByAnnuler() {
        val vm = exportedWithATarget()
        vm.chooseLoudnessTarget(TargetChoice.CLUB)
        vm.undo()
        assertEquals("Club came after the file: Annuler takes it back to the export's « Streaming »", TargetChoice.STREAMING, com.pocketstudio.model.LoudnessTargets.choiceOf(vm.project.value.mixer))
        assertEquals("the song's own edit is still there", 1, vm.project.value.song.size)
    }
}
