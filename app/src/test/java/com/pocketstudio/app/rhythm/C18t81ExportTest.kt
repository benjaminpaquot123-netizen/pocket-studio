package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.PendingTake
import com.pocketstudio.model.PendingTakes
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.TakeJournal
import com.pocketstudio.model.TakeJournalStore
import org.junit.After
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

/** C18T-81 (84): the name of the MIDI file. */
@RunWith(RobolectricTestRunner::class)
class C18t81ExportTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Renders short silent files; each report says the drive [drive]. */
    private class Engine : CommandSink {
        @Volatile var drive = 3.5f
        @Volatile var renders = 0
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(
            target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean,
            sampleRate: Int, bits: Int,
        ): ExportResult {
            val data = 4_800 * 4
            val h = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
            h.put("RIFF".toByteArray()).putInt(36 + data).put("WAVE".toByteArray()).put("fmt ".toByteArray()).putInt(16)
                .putShort(1).putShort(2).putInt(48_000).putInt(48_000 * 4).putShort(4).putShort(16).put("data".toByteArray()).putInt(data)
            RandomAccessFile(File(path), "rw").use { it.setLength(0); it.write(h.array()); it.write(ByteArray(data)) }
            renders++
            return ExportResult.Ok
        }
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(9_600)
        override fun exportRenderReportOnly(target: Long, frames: Long, tailFrames: Long): Boolean = true
        override fun exportReport(target: Long): FloatArray = floatArrayOf(-9f, -1.2f, 8f, 48000f, drive, 0.5f, -8f, 1f)
        override fun exportDestroy(target: Long) = Unit
    }

    private val engine = Engine()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 30_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "c18-export-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        CurrentProject.set(app, id)
        NativeEngine.sink = engine
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == p.name && vm.project.value.song.size == p.song.size }
        return vm
    }

    private fun song() = Project(
        name = "Mon morceau",
        style = "techno",
        mixVersion = Project.MIX_V4,
        synthNotes = NoteClip(notes = listOf(Note(0, 4, 60))),
        song = listOf(SongPart(0), SongPart(0, 2)),
    )

    /** The MIDI file says « morceau » once, as the WAV does. */
    @Test
    fun theMidiFileOfASongNamedMorceauSaysItOnce() {
        val vm = open(song())
        vm.exportMidi()
        waitUntil("no MIDI file: ${vm.export.value.error}") { vm.export.value.files.isNotEmpty() }
        val name = vm.export.value.files.single().name
        assertFalse(name, "morceau-morceau" in name.lowercase())
    }

    /** A project closed with an audio take and a Live take not yet written: [audio], [live] say which ones wait. */
    private fun opened(audio: Boolean, live: Boolean): OpenedProject {
        val store = ProjectStore(File(app.filesDir, "projects"))
        val id = "c18-open-${System.nanoTime()}"
        store.save(id, Project(name = "Deux prises", synthNotes = NoteClip(notes = listOf(Note(0, 4, 60)))))
        val folder = store.folder(id)
        if (audio) {
            File(folder, "samples").mkdirs()
            File(folder, "samples/voix.wav").writeBytes(ByteArray(64))
            PendingTakes.write(folder, PendingTake(0, "voix.wav", "Prise 21:14", 3.0, 120.0))
        }
        val journals = TakeJournalStore(app.filesDir)
        if (live) {
            journals.write(TakeJournal(id, "t1", start = 0, row = 0, playing = List(LiveSlots.ALL) { 0 }, starts = List(LiveSlots.ALL) { 0 }, end = 64))
            assertTrue(journals.awaitIdle(5000))
        }
        return ProjectOpener(id, store, journals).open()
    }
}
