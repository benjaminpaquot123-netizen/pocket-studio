package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Remix
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-74, in the app: « Garder la sélection » on a loop that follows the tempo, a stem piece moved by a bar, a long name (C18-rythme-379, 200, 13). */
@RunWith(RobolectricTestRunner::class)
class C18t74RhythmTest {
    @get:Rule
    val pristine = BenchPristineRule()
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() { NativeEngine.sink = null }

    private fun pass(ms: Long = 20) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms)); Thread.sleep(3) }

    private fun waitUntil(what: () -> String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 25_000
        while (!check()) {
            assertTrue(what(), System.currentTimeMillis() < until)
            pass()
        }
    }

    /** A project of two bars at [tempo] with [clip] on its audio track, whose file is four seconds peaking at 0.25 (as the bench's microphone). */
    private fun open(tempo: Double, clip: AudioClip): RhythmViewModel {
        NativeEngine.sink = BenchEngine()
        val id = "coupe-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, Project(name = id, tempoBpm = tempo, drums = DrumPattern(steps = 32), audioTracks = listOf(AudioTrack(0, "Voix", clip = clip))))
        FloatWav.write(File(File(store.folder(id), "samples").apply { mkdirs() }, "a.wav"),
            Pcm(FloatArray(4 * 48_000) { kotlin.math.sin(it * 0.05).toFloat() * 0.25f }, 1, 48_000))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        waitUntil({ "never opened" }) { vm.project.value.name == id && vm.padSamples.native("a.wav") != null }
        return vm
    }

    private fun clip(vm: RhythmViewModel) = vm.project.value.audioTracks[0].clip!!

    /** Where the second half of a two-bar loop made at 120 BPM starts once kept alone, in steps. */
    private fun secondHalf(tempo: Double): Int {
        val vm = open(tempo, AudioClip("a.wav", "Boucle", 4.0, loopSteps = 32, bpm = 120.0, fit = true, scene = 0))
        vm.trimAudio(0, 0.5f, 1f)
        waitUntil({ "never cut: ${vm.notice.value}" }) { clip(vm).file != "a.wav" }
        return clip(vm).start
    }

    @Test
    fun theHalfKeptOfALoopThatFollowsTheTempoStaysOnItsBar() = assertEquals("the second bar", 16, secondHalf(90.0))

    @Test
    fun control_atTheLoopsOwnTempo() = assertEquals("the second bar", 16, secondHalf(120.0))

    private fun openStems(p: Project): RhythmViewModel {
        val id = "plein-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 10_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(5)
        }
        return vm
    }

    private fun moved(times: Int): Pair<List<Double>, Double> {
        val vm = openStems(
            Project(tempoBpm = 120.0, song = listOf(SongPart(0, 40)), remix = Remix(setId = "s", name = "Chanson", songBpm = 120.0, firstBeat = 0.3, seconds = 64.0, placed = true)),
        )
        vm.cutStemAt(3, 16)
        val ats = mutableListOf(vm.project.value.remix.stems[3].clips.orEmpty().maxOf { it.at })
        for (i in 0 until times) {
            vm.moveStemPieceAt(3, if (i == 0) 16 else 0, -1)
            // The piece moved is the last one: the one heard where it lands.
            ats += vm.project.value.remix.stems[3].clips.orEmpty().last().at
        }
        return ats to 2.0
    }

    @Test
    fun aPieceNeverMovesByAFractionOfABar() = moved(2).let { (at, bar) ->
        val by = at[1] - at[2]
        assertTrue("moved by $by s, a bar lasts $bar s: $at", kotlin.math.abs(by) < 0.001 || kotlin.math.abs(by - bar) < 0.001)
    }

    /** Pushed a bar later, the piece moves by a whole bar. */
    @Test
    fun control_aPieceMovesByABar() {
        val (at, bar) = moved(1)
        assertEquals("$at", bar, at[0] - at[1], 0.001)
    }

    private fun String.hasHalfLetter() = indices.any { i ->
        (this[i].isHighSurrogate() && getOrNull(i + 1)?.isLowSurrogate() != true) || (this[i].isLowSurrogate() && getOrNull(i - 1)?.isHighSurrogate() != true)
    }

    /** A sound whose name ends with an emoji at the cut: no half letter shown. */
    @Test
    fun aLongNameIsNeverCutInTheMiddleOfAnEmoji() {
        assertFalse(PadSamples.nameFrom("a".repeat(59) + "\uD83D\uDD25 fin.wav").hasHalfLetter())
        assertEquals("an imported sound keeps sixty letters too", "a".repeat(60), PadSamples.nameFrom("a".repeat(80) + ".wav"))
    }

    /** The slices' names cut the pad's name the same way. */
    @Test
    fun aSliceNameIsNeverCutInTheMiddleOfAnEmoji() {
        val slices = Slicer.toPads(PadSample("loop.wav", "a".repeat(33) + "\uD83D\uDD25"), Slicer.grid(2), 0)
        assertTrue(slices.none { it.second.name.hasHalfLetter() })
    }

    /** A sound added keeps up to sixty letters, cut on a whole one. */
    @Test
    fun aSoundAddedKeepsSixtyLetters() {
        NativeEngine.sink = BenchEngine()
        val sounds = PadSamples(File(app.filesDir, "c18t74-${System.nanoTime()}"))
        val pcm = Pcm(FloatArray(480) { 0.1f }, 1, 48_000)
        assertEquals("a".repeat(60), sounds.add(pcm, "a".repeat(80)).first.name)
        assertFalse(sounds.add(pcm, "a".repeat(59) + "\uD83D\uDD25 fin").first.name.hasHalfLetter())
    }
}
