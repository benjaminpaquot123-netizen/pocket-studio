package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.MidiFile
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.PadVoice
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.Duration

/** Lot P-38 through the app: a MIDI file exported by the app or made elsewhere, imported from the screen's own command. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp-xhdpi")
class P38MidiJourneyTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 30_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "p38-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    /** One track of a file, 96 ticks a beat: ticks, then length, on [channel]. */
    private fun track(channel: Int, pitch: Int, length: Int, ticks: List<Int>): ByteArray {
        val body = ByteArrayOutputStream()
        var last = 0
        ticks.flatMap { listOf(Triple(it, 0x90 or channel, 100), Triple(it + length, 0x80 or channel, 0)) }
            .sortedWith(compareBy({ it.first }, { it.second })).forEach { (tick, status, velocity) ->
                val delta = tick - last
                last = tick
                if (delta > 127) body.write(0x80 or (delta shr 7))
                body.write(delta and 0x7F)
                body.write(status); body.write(pitch); body.write(velocity)
            }
        body.write(byteArrayOf(0, 0xFF.toByte(), 0x2F, 0))
        val bytes = body.toByteArray()
        return "MTrk".toByteArray() + byteArrayOf(0, 0, (bytes.size shr 8).toByte(), bytes.size.toByte()) + bytes
    }

    private fun foreign(vararg tracks: ByteArray) =
        tracks.fold("MThd".toByteArray() + byteArrayOf(0, 0, 0, 6, 0, 1, 0, tracks.size.toByte(), 0, 96)) { all, one -> all + one }

    private fun hits(vararg ticks: Int, pitch: Int = 36) = track(9, pitch, 6, ticks.toList())
    private fun notes(vararg ticks: Int, pitch: Int = 60, length: Int = 24) = track(0, pitch, length, ticks.toList())

    private fun imported(file: ByteArray, into: Project = Project()): Project {
        val vm = open(into)
        val before = vm.project.value
        vm.importMidi(Uri.fromFile(File(app.cacheDir, "p38.mid").apply { writeBytes(file) }))
        waitUntil("nothing was imported") { vm.project.value != before }
        return vm.project.value
    }

    private fun exported(p: Project) = MidiFile.export(p.sanitized(), p.song.isNotEmpty())
    private fun back(p: Project) = imported(exported(p))
    private fun with808(vararg hits: Pair<Int, Hit>, bars: Int = 0, tempo: Double = 120.0) = Project(
        tempoBpm = tempo, padVoices = mapOf(1 to PadVoice(PadVoice.BASS_808)), song = if (bars > 0) listOf(SongPart(0, bars)) else emptyList(),
        drums = DrumPattern(steps = 16).let { d -> d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == 1) l.copy(hits = hits.toMap()) else l }) },
    )

    private fun Project.on(lane: Int) = drums.lanes[lane].hits.keys.sorted()
    private fun Project.places() = synthNotes.notes.map { it.start }.sorted()

    /** S-58-3 */
    @Test
    fun an808OfThreeBarsComesBackOnThreeBars() {
        val p = back(with808(0 to Hit(0.8f), 8 to Hit(0.8f), bars = 3))
        assertEquals(48, p.synthNotes.steps)
        assertEquals((0 until 3).flatMap { listOf(it * 384, it * 384 + 192) }, p.places())
    }

    /** S-58-4 */
    @Test
    fun aLate808AtTheEndRingsInTheFile() {
        val last = MidiFile.read(exported(with808(15 to Hit(0.8f, offset = 50f), tempo = 300.0))).notes.maxBy { it.start }
        assertTrue("its length: ${last.length}", last.length >= 48)
    }

    /** S-58-7 */
    @Test
    fun anotherProgramsRollStaysOnItsStep() = assertEquals(listOf(0, 7, 8), imported(foreign(hits(0, 168, 176, 184, 192))).on(0))

    /** S-79-3 */
    @Test
    fun aPartThatEntersOnTheSecondBarComesBackThere() {
        val p = back(Project(synthNotes = NoteClip(32, listOf(Note(384, 24, 60), Note(480, 24, 62)))))
        assertEquals(32, p.synthNotes.steps)
        assertEquals(listOf(384, 480), p.places())
    }

    /** S-91-1 */
    @Test
    fun aBeatPlayedEarlyKeepsItsSteps() {
        val hats = intArrayOf(379, 427, 475, 522, 571, 618, 667, 714, 763, 811, 859, 906, 955, 1003, 1052, 1100)
        val p = imported(foreign(hits(*hats, pitch = 42), hits(379, 571, 764, 955)))
        assertEquals(32, p.drums.steps)
        assertEquals((0 until 32 step 2).toList(), p.on(5))
        assertEquals(listOf(0, 8, 16, 24), p.on(0))
    }

    /** S-91-2: two notes added elsewhere, on a track of their own, in the app's file of a swung melody. */
    @Test
    fun aMelodyRetouchedElsewhereKeepsItsNotes() {
        val file = exported(Project(swing = 0.5, synthNotes = NoteClip(16, listOf(Note(0, 24, 60), Note(24, 24, 62), Note(96, 24, 64)))))
        file[11] = (file[11] + 1).toByte()
        val p = imported(file + notes(28, 32, pitch = 67, length = 4))
        assertEquals(listOf(0, 24, 96), p.synthNotes.notes.filter { it.pitch != 67 }.map { it.start }.sorted())
        assertEquals(2, p.synthNotes.notes.filter { it.pitch == 67 }.map { it.start }.distinct().size)
    }

    /** S-91-3 */
    @Test
    fun theProjectTakesTheSwingOfTheFile() {
        val p = imported(foreign(hits(*IntArray(16) { it * 24 + if (it % 2 == 1) 8 else 0 }, pitch = 42)))
        assertEquals(8 / 24.0, p.swing, 1e-3)
        assertEquals((0..15).toList(), p.on(5))
    }

    /** S-58-1 */
    @Test
    fun aFileThatStartsAHairBeforeTheBarHasNoNearlyEmptyBar() {
        val p = imported(foreign(notes(380, 480, 576), hits(381, 576)))
        assertEquals(listOf(16, 16), listOf(p.synthNotes.steps, p.drums.steps))
    }

    /** S-58-2 */
    @Test
    fun a303LineThatEndsOnASlideKeepsItsLength() {
        val acid = AcidPattern(length = 16, steps = List(AcidPattern.MAX_STEPS) { i -> AcidStep(note = i % 5, gate = i % 4 == 0 || i == 15, slide = i == 15) })
        assertEquals(16, back(Project(acid = acid)).synthNotes.steps)
    }

    /** S-58-5 */
    @Test
    fun drumNotesWithoutAPadDoNotLengthenTheLoop() {
        val p = imported(foreign(hits(0), hits(5 * 384, pitch = 27), notes(0, 192)))
        assertEquals(listOf(16, 16), listOf(p.drums.steps, p.synthNotes.steps))
    }
}
