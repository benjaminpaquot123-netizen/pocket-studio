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
 * C18-rythme-321: a MIDI file has no loudness, but it refreshes what the last export was made from and leaves its
 * target as it was: « Annuler » then takes the MIDI file for an audio export aimed at the older target.
 * Acceptance: after « Créer le fichier MIDI », Annuler undoes my last gesture, and only that one.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeMidiAnnulerTest {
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

    private fun target(vm: RhythmViewModel) = com.pocketstudio.model.LoudnessTargets.choiceOf(vm.project.value.mixer)

    private fun waitFiles(vm: RhythmViewModel, ending: String) {
        val end = System.currentTimeMillis() + 20_000
        while (System.currentTimeMillis() < end) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            val e = vm.export.value
            if (!e.running && (e.files.any { it.name.endsWith(ending) } || e.error != null)) break
            Thread.sleep(20)
        }
        val e = vm.export.value
        assertTrue("the file is made: error=${e.error} files=${e.files}", !e.running && e.files.any { it.name.endsWith(ending) })
    }

    private fun song(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Renders()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.addSongPart(0)
        return vm
    }

    private fun hits(vm: RhythmViewModel) = vm.project.value.drums.lanes[1].hits.size

    /** A target, a hit, then the target taken off: the last gesture is « no target ». */
    private fun hitThenNoTarget(vm: RhythmViewModel) {
        vm.chooseLoudnessTarget(TargetChoice.STREAMING)
        vm.toggleHit(1, 4)
        vm.chooseLoudnessTarget(TargetChoice.OFF)
        assertEquals(1, hits(vm))
        assertEquals(TargetChoice.OFF, target(vm))
    }

    @Test
    fun undoAfterAMidiFileUndoesTheLastGestureOnly() {
        val vm = song()
        hitThenNoTarget(vm)
        vm.exportMidi()
        waitFiles(vm, ".mid")
        vm.undo()
        assertEquals("the hit placed before is still there; target=${target(vm)}", 1, hits(vm))
        assertEquals(TargetChoice.STREAMING, target(vm))
    }

    @Test
    fun control_undoWithoutTheMidiFileUndoesTheLastGestureOnly() {
        val vm = song()
        hitThenNoTarget(vm)
        vm.undo()
        assertEquals(1, hits(vm))
        assertEquals(TargetChoice.STREAMING, target(vm))
    }

    /** WAV made for « Club », then Streaming, a hit, Apple. */
    private fun wavThenTwoTargets(vm: RhythmViewModel) {
        vm.chooseLoudnessTarget(TargetChoice.CLUB)
        vm.exportWav()
        waitFiles(vm, ".wav")
        vm.toggleHit(1, 4)
        vm.chooseLoudnessTarget(TargetChoice.STREAMING)
        vm.toggleHit(1, 8)
        vm.chooseLoudnessTarget(TargetChoice.APPLE)
    }

    @Test
    fun undoAfterAMidiFileGivesBackTheTargetBefore() {
        val vm = song()
        wavThenTwoTargets(vm)
        vm.exportMidi()
        waitFiles(vm, ".mid")
        vm.undo()
        assertEquals("the target just before « Apple »; hits=${hits(vm)}", TargetChoice.STREAMING, target(vm))
    }

    @Test
    fun control_undoWithoutTheMidiFileGivesBackTheTargetBefore() {
        val vm = song()
        wavThenTwoTargets(vm)
        vm.undo()
        assertEquals("hits=${hits(vm)}", TargetChoice.STREAMING, target(vm))
    }
}
