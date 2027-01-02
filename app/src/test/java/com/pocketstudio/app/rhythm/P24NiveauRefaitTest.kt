package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.AudioEdits
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration

/** Lot P-24: a song of two bars with one voice, for the tests of the lot. */
internal object P24Voice {
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    fun waitFor(what: () -> String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 25_000
        while (!done()) {
            assertTrue(what(), System.currentTimeMillis() < until)
            pass()
        }
    }

    fun pass(ms: Long = 20) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms)); Thread.sleep(3) }

    /** [clip]'s sound is [pcm]; the song is at 120 BPM. */
    fun open(clip: AudioClip, pcm: Pcm, sink: CommandSink = BenchEngine()): RhythmViewModel {
        NativeEngine.sink = sink
        val id = "p24-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, Project(name = id, tempoBpm = 120.0, drums = DrumPattern(steps = 32), audioTracks = listOf(AudioTrack(0, "Voix", clip = clip))))
        FloatWav.write(File(File(store.folder(id), "samples").apply { mkdirs() }, clip.file), pcm)
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        waitFor({ "never opened" }) { vm.project.value.name == id && vm.padSamples.native(clip.file) != null }
        return vm
    }

    fun clip(vm: RhythmViewModel) = vm.project.value.audioTracks[0].clip!!

    /** [act], waited for until the track plays the sound it makes. */
    fun edited(vm: RhythmViewModel, what: String, act: () -> Unit) {
        val was = clip(vm).file
        act()
        waitFor({ "never: $what (${vm.notice.value})" }) { clip(vm).file != was && vm.sampleTask.value !is SampleTask.Busy && !vm.takeSaving.value }
        pass(300)
    }

    fun close() {
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    /** [seconds] of a voice as loud as the bench's microphone (0.25), with one loud point (0.5) at [loud] seconds. */
    fun sung(seconds: Double, loud: Double): Pcm {
        val data = FloatArray((seconds * 48_000).toInt()) { kotlin.math.sin(it * 0.05).toFloat() * 0.25f }
        // Never on a point [StretchingEngine] keeps from 100 to 120 BPM (five in six).
        data[(loud * 48_000).toInt() / 6 * 6 + 5] = 0.5f
        return Pcm(data, 1, 48_000)
    }
}

/**
 * Lot P-24, C18-rythme-378: « Je normalise ma voix, je la coupe ou la recale, puis je refais une mesure : elle est aussi
 * forte que ses voisines. » The loud point that set « Normaliser »'s gain is gone with the cut (or the stretch).
 */
@RunWith(RobolectricTestRunner::class)
@Config(shadows = [StretchingEngine::class], instrumentedPackages = ["com.pocketstudio.engine.NativeEngine"])
class P24NiveauRefaitTest {
    @get:Rule
    val pristine = BenchPristineRule()

    @After
    fun tearDown() = P24Voice.close()

    /** How loud bar 1, sung again, is beside bar 2, kept. */
    private fun firstBarSungAgain(vm: RhythmViewModel): Float {
        P24Voice.edited(vm, "the bar sung again") { vm.recordPunch(0, 1, 1) }
        val pcm = vm.padSamples.read(P24Voice.clip(vm).file)
        fun peak(from: Double, to: Double): Float =
            (((from * pcm.sampleRate).toInt() * pcm.channels) until ((to * pcm.sampleRate).toInt() * pcm.channels)).maxOf { kotlin.math.abs(pcm.data[it]) }
        val redone = peak(0.3, 1.7)
        val kept = peak(2.3, 3.5)
        assertTrue("both bars sound: $redone $kept", redone > 0.05f && kept > 0.05f)
        return redone / kept
    }

    private fun assertAsLoud(ratio: Float) = assertTrue("the bar sung again beside the other: $ratio", ratio > 0.8f && ratio < 1.25f)

    @Test
    fun aVoiceNormalisedThenCutTakesABarAsLoudAsItsNeighbours() {
        val vm = P24Voice.open(AudioClip("a.wav", "Voix", 4.0, loopSteps = 32, bpm = 120.0, take = 1), P24Voice.sung(4.0, loud = 3.9))
        P24Voice.edited(vm, "« Normaliser »") { vm.normalizeAudio(0) }
        P24Voice.edited(vm, "« Découper »") { vm.trimAudio(0, 0f, 0.95f) }
        assertAsLoud(firstBarSungAgain(vm))
    }

    @Test
    fun aVoiceNormalisedThenRecalledTakesABarAsLoudAsItsNeighbours() {
        val vm = P24Voice.open(AudioClip("a.wav", "Voix", 4.8, loopSteps = 32, bpm = 100.0, take = 1), P24Voice.sung(4.8, loud = 2.0))
        P24Voice.edited(vm, "« Normaliser »") { vm.normalizeAudio(0) }
        P24Voice.edited(vm, "« Recaler »") { vm.realignTake(0) }
        assertAsLoud(firstBarSungAgain(vm))
    }

    /** A first take has its volume set by the app, its loudest point brought near +3 dBFS: that is not « Normaliser ». */
    @Test
    fun aFirstTakeWhoseVolumeTheAppSetIsNotTakenForANormalisedOne() {
        val take = Pcm(FloatArray(48_000) { if (it == 9) 0.7046f else 0.1f * kotlin.math.sin(it * 0.05).toFloat() }, 1, 48_000)
        val gain = AudioEdits.voiceLevelGain(take)
        assertTrue("control: the app raised it: $gain", gain > 1.5f)
        assertFalse("taken for a normalised voice", AudioEdits.looksNormalized(AudioEdits.peak(take), gain))
        for (g in listOf(0.5f, 1f, 2f, 3.7f)) {
            val done = AudioEdits.normalize(take, AudioEdits.normalizedPeak(g))
            assertTrue("control: a normalised one is known at $g", AudioEdits.looksNormalized(AudioEdits.peak(done), g))
        }
    }
}
