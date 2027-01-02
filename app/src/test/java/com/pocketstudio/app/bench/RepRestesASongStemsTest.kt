package com.pocketstudio.app.bench

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.NativeStems
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.Duration
import kotlin.math.PI
import kotlin.math.log10
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * L-R2-SUITE: a Remix project recorded for the bench keeps its separated song. The sink used to write a
 * bare « STEMS » after looking the song up among the plain sounds, so that no such project could be
 * recorded, nor the live listening play its song.
 *
 * - Always: the lines written for the live engine and for an export (the song's four files, its copy at
 *   the project's tempo), each file there.
 * - With `-Pbench.render=<ps_render>` (ps_live beside it, both built from engine/bench): the two
 *   recordings are played by the engine core, and the song is heard as long as its copy lasts.
 */
@RunWith(RobolectricTestRunner::class)
class RepRestesASongStemsTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val out = File(System.getProperty("java.io.tmpdir"), "song-stems-${System.nanoTime()}").apply { mkdirs() }
    private val screens = TestScreens()

    @After
    fun tearDown() {
        try {
            screens.closeAll()
        } finally {
            NativeEngine.sink = null
        }
        out.deleteRecursively()
    }

    private fun waitFor(what: String, condition: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!condition()) {
            check(System.currentTimeMillis() < until) { "waited too long for $what" }
            // The clock moves on: the copy waits 600 ms for the tempo to settle.
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    /** A tone of [seconds], 16-bit stereo at 48 kHz, as the separation writes its tracks. */
    private fun tone(file: File, hz: Double, seconds: Int) {
        val frames = 48_000 * seconds
        val b = ByteBuffer.allocate(44 + frames * 4).order(ByteOrder.LITTLE_ENDIAN)
        b.put("RIFF".toByteArray()).putInt(36 + frames * 4).put("WAVEfmt ".toByteArray()).putInt(16).putShort(1).putShort(2)
            .putInt(48_000).putInt(48_000 * 4).putShort(4).putShort(16).put("data".toByteArray()).putInt(frames * 4)
        for (n in 0 until frames) {
            val v = (3277 * sin(2 * PI * hz * n / 48_000)).toInt().toShort()
            b.putShort(v).putShort(v)
        }
        file.writeBytes(b.array())
    }

    private fun tones(dir: File): List<File> {
        dir.mkdirs()
        return listOf("drums", "bass", "other", "vocals").mapIndexed { i, n -> File(dir, "$n.wav").also { tone(it, 110.0 * (i + 1), SONG_SECONDS) } }
    }

    /** The lines naming songs, and that each file they name is there (from the folder of the recording). */
    private fun songLines(text: String): List<String> {
        val lines = text.lines().filter { it.startsWith("SONGSTEMS") || it.startsWith("SONGSTRETCH") || it.startsWith("STEMS") }
        lines.filter { it.startsWith("SONGSTEMS") }.forEach { l ->
            val files = l.split(' ').drop(2)
            assertEquals(l, 4, files.size)
            files.forEach { assertTrue("$it is missing", File(out, it).isFile) }
        }
        return lines.map { if (it.startsWith("SONGSTEMS")) it.split(' ').take(2).joinToString(" ") else it }
    }

    @Test
    fun aRemixProjectIsRecordedWithItsSongAndItsCopyAtTheProjectsTempo() {
        val renderer = System.getProperty("ps.bench.render")?.takeIf { it.isNotBlank() }?.let(::File)
        val sink = RecordingSink(File(out, "samples"), renderer)
        NativeEngine.sink = sink
        // A project without a sound of its own (what is heard is the song), 16 bars at 90 BPM.
        val id = "rep-restes-a-${System.nanoTime()}"
        val silent = DrumPattern(steps = 16)
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(
            name = id, tempoBpm = 90.0, drums = silent, scenes = listOf(Scene("A", silent, label = "Intro")), scene = 0,
            song = listOf(SongPart(0, repeats = 16)),
        ).sanitized())
        CurrentProject.set(app, id)
        val live = StringBuilder("PSCMD 1\nRATE 48000\n")
        sink.live = live
        val vm = screens.open { RhythmViewModel(app) }
        waitFor("the project") { vm.project.value.name == id }
        val dir = StemStore.dirFor(app, "song-restes-a")
        tones(dir)
        vm.useSong(StemStore.commit(dir, "Ma chanson", SONG_SECONDS.toDouble(), SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true)))
        if (vm.project.value.tempoBpm != 90.0) vm.setTempo(90.0)
        waitFor("the copy at 90 BPM") { live.lines().any { it.startsWith("SONGSTRETCH") } }
        shadowOf(Looper.getMainLooper()).idle()
        sink.mark("WAIT ms 500")
        vm.playSongPart(0)
        sink.live = null

        // Live: the song first (heard meanwhile), then its copy, 120 / 90 times as long.
        val said = songLines(live.toString())
        assertEquals(said.toString(), 1, said.count { it == "SONGSTEMS 1" })
        assertEquals("STEMS 1", said[said.indexOf("SONGSTEMS 1") + 1])
        val copy = said.single { it.startsWith("SONGSTRETCH") }
        assertTrue(copy, copy.startsWith("SONGSTRETCH 2 1 "))
        assertEquals(120.0 / 90.0, copy.substringAfterLast(' ').toDouble(), 1e-9)
        assertEquals("STEMS 2", said.last())

        // The export: its own numbers, the song declared before its copy.
        val job = OfflineExport()
        var result: ExportResult? = null
        val cmd = File(out, "song.pscmd")
        CoroutineScope(Dispatchers.Main).launch { result = vm.renderSongForBench(job, cmd) }
        waitFor("the export") { result != null }
        job.close()
        assertEquals(ExportResult.Ok, result)
        val exported = songLines(cmd.readText()).distinct()
        assertEquals(listOf("SONGSTEMS 1", copy, "STEMS 2"), exported)

        if (renderer == null) return
        val rendered = File(out, "song.wav")
        run(renderer, "--no-limiter", cmd.path, rendered.path)
        heardAsLongAsItsCopy("export", rendered, 0.0)
        val pslive = File(out, "song.pslive").apply { writeText(live.toString()) }
        val played = File(out, "live.wav")
        run(File(renderer.parentFile, "ps_live"), "--quiet", "--seconds", "16", "--wav", played.path, pslive.path, ok = setOf(0, 4))
        heardAsLongAsItsCopy("live", played, 0.5)
    }

    /** The sink on its own: a song read again after its release, a file that cannot be read, a cell of the Remix column. */
    @Test
    fun theSinkHoldsASongAsTheEngineDoes() {
        val renderer = System.getProperty("ps.bench.render")?.takeIf { it.isNotBlank() }?.let(::File)
        val sink = RecordingSink(File(out, "samples"), renderer)
        NativeEngine.sink = sink
        val files = tones(File(out, "a song with spaces"))
        val song = checkNotNull(NativeStems.load(files[0].path, files[1].path, files[2].path, files[3].path))
        assertEquals(48_000L * SONG_SECONDS, song.frames)
        val voice = song.extract(3, 1000, 4800)
        assertEquals(9600, voice.size)
        assertEquals(0.1f * sin(2 * PI * 440 * 1010 / 48_000).toFloat(), voice[20], 0.001f)
        assertEquals(0.1f, song.peaks(0, 4).min(), 0.001f)
        val copy = checkNotNull(song.stretched(0.5))
        assertEquals(24_000L * SONG_SECONDS, copy.frames)
        // One that cannot be read: refused, as the engine refuses it.
        assertNull(NativeStems.load(files[0].path, files[1].path, files[2].path, File(out, "none.wav").path))

        val live = StringBuilder("PSCMD 1\n")
        sink.live = live
        val cell = sink.sampleCreate(FloatArray(9600) { 0.1f }, 2, 48_000)
        sink.install(0L, CommandSink.Install.RemixCell, 0, cell)
        // The app lets go of the song as soon as its copy is there: the recording still names it.
        song.close()
        NativeEngine.setStems(copy)
        NativeEngine.setStems(null)
        val text = live.toString()
        assertEquals(listOf("SONGSTEMS 1", "SONGSTRETCH 2 1 0.5", "STEMS 2", "STEMS 0"), songLines(text))
        assertEquals("the cell is a plain sound", 1, text.lines().count { it.startsWith("SAMPLE ") })
        if (renderer == null) return
        val pslive = File(out, "sink.pslive").apply { writeText(text) }
        run(File(renderer.parentFile, "ps_live"), "--quiet", "--seconds", "1", pslive.path, ok = setOf(0, 4))  // 4: played, and nothing heard (no ▶)
    }

    private fun run(vararg command: Any, ok: Set<Int> = setOf(0)) {
        val process = ProcessBuilder(command.map { (it as? File)?.absolutePath ?: it.toString() }).redirectErrorStream(true).start()
        val log = process.inputStream.bufferedReader().readText()
        assertTrue(log, process.waitFor() in ok)
    }

    /** The song (8 s at 120 BPM) lasts 10.67 s at 90: heard up to there, then nothing. */
    private fun heardAsLongAsItsCopy(what: String, wav: File, startsAt: Double) {
        val bytes = ByteBuffer.wrap(wav.readBytes()).order(ByteOrder.LITTLE_ENDIAN)
        var at = 12
        while (String(ByteArray(4) { bytes.get(at + it) }) != "data") at += 8 + bytes.getInt(at + 4)
        val from = at + 8
        fun level(a: Double, b: Double): Double {
            val first = ((startsAt + a) * 48_000).toInt()
            val last = ((startsAt + b) * 48_000).toInt()
            var sum = 0.0
            for (n in first until last) bytes.getFloat(from + 8 * n).let { sum += it * it }
            return 20 * log10(sqrt(sum / (last - first)) + 1e-9)
        }
        val heard = level(0.5, 10.4)
        val end = level(9.0, 10.4)
        val after = level(11.0, 13.0)
        println("$what: song $heard dB, its last bar $end dB, after it $after dB")
        assertTrue("$what: the song is not heard ($heard dB, its end $end dB)", heard > -40 && end > -40)
        assertTrue("$what: something plays after the song ($after dB)", after < -60)
    }

    private companion object {
        const val SONG_SECONDS = 8
    }
}
