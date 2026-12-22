package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.songStepOf
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.PI
import kotlin.math.sin

/**
 * CHERCHE-18, zone « remix » (record): the Refrain sung with a pick-up, a fifth of a second before its « 1 ». The
 * app keeps the pick-up (its clip starts a little before the part); then the next gestures. Each red test has its
 * control: the same gestures with a Refrain sung on time.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixVoixEnAvanceTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A phone's engine as far as a microphone take reads it; the voice may start [ahead] seconds before the « 1 ». */
    private class MicEngine : CommandSink {
        private var next = 1L
        @Volatile var ahead = 0.0
        @Volatile private var since = -1L
        @Volatile private var ended = -1L
        @Volatile private var preroll = 0

        private fun frames(): Long = if (ended >= 0) ended else if (since < 0) 0L else (SystemClock.uptimeMillis() - since) * 48L

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target != 0L || type != CMD_SET_TRANSPORT) return
            if (value > 0f) since = SystemClock.uptimeMillis()
            else {
                if (ended < 0 && since >= 0) ended = frames()
                since = -1L
            }
        }
        override fun micStart(onStart: Boolean, seconds: Int, prerollFrames: Int): Long {
            preroll = prerollFrames
            since = -1L
            ended = -1L
            return next++
        }
        override fun micStatus(handle: Long): FloatArray = when {
            ended >= 0 -> floatArrayOf(2f, ended.toFloat(), 0.01f)
            since < 0 -> floatArrayOf(0f, 0f, 0f)
            else -> floatArrayOf(1f, frames().toFloat(), 0.2f)
        }
        override fun micFinish(handle: Long): FloatArray {
            val from = preroll - (ahead * 48_000).toInt()
            return FloatArray(preroll + frames().toInt()) { i -> if (i < from) 0f else (0.25 * sin(2 * PI * 220.0 * i / 48_000)).toFloat() }
        }
        override fun sceneSwaps(): Int = 0
        override fun playPosition(): Double = if (since < 0) -1.0 else (SystemClock.uptimeMillis() - since) * 8.0 / 1000
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit

        private companion object {
            const val CMD_SET_TRANSPORT = 5
        }
    }

    private val mic = MicEngine()

    @After
    fun end() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { what }
            pass(20)
            Thread.sleep(5)
        }
    }

    /** Intro (4 bars: steps 0 to 63), Refrain (4 bars: from step 64), at 120. */
    private fun open(): RhythmViewModel {
        NativeEngine.sink = mic
        val id = "c18-ahead-${System.nanoTime()}"
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(
            name = id, tempoBpm = 120.0, drums = drums,
            scenes = listOf(Scene("A", drums, label = "Intro"), Scene("B", drums, label = "Refrain")), scene = 0,
            song = listOf(SongPart(0, repeats = 4), SongPart(1, repeats = 4)),
        ).sanitized())
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        until("the project never opened") { vm.project.value.name == id }
        assertEquals("the Refrain starts at step 64", 64, vm.project.value.songStepOf(1))
        return vm
    }

    private fun clips(vm: RhythmViewModel): List<AudioClip> = vm.project.value.audioTracks.mapNotNull { it.clip }

    /** The part shown, the top ● with the microphone, [seconds] sung, ■. The take put on its track (null: refused). */
    private fun sing(vm: RhythmViewModel, scene: Int, ahead: Double, seconds: Double): AudioClip? {
        vm.showSceneToEdit(scene)
        pass(50)
        mic.ahead = ahead
        val before = vm.project.value.audioTracks.flatMap { listOfNotNull(it.clip) + it.otherTakes }.map { it.file }.toSet()
        vm.recordAudio(vm.micTakeTrack()!!)
        until("the take never recorded") { vm.audioRecording.value?.waiting == false }
        pass((seconds * 1000).toLong())
        vm.stopAudioRecording()
        until("the take never ended (notice: ${vm.notice.value})") { vm.audioRecording.value == null && !vm.takeSaving.value }
        pass(200)
        return clips(vm).firstOrNull { it.file !in before }
    }

    /** The Refrain sung [ahead] seconds early, then the Intro for 8 s: what became of the Refrain's voice and of the Intro's take. */
    private fun refrainThenIntro(ahead: Double): Pair<Boolean, Double> {
        val vm = open()
        val refrain = sing(vm, 1, ahead, 7.0)!!
        val intro = sing(vm, 0, 0.0, 8.0)
        return clips(vm).any { it.file == refrain.file } to (intro?.seconds ?: 0.0)
    }

    private fun introIsWhole(ahead: Double) {
        val kept = refrainThenIntro(ahead).second
        assertTrue("the Intro sung for 8 s, kept: $kept s", kept > 7.5)
    }

    @Test
    fun singingTheIntroNeverTakesTheRefrainAway() = assertTrue("the Refrain's voice left the song", refrainThenIntro(0.2).first)

    @Test
    fun control_onTimeTheRefrainStaysWhenTheIntroIsSung() = assertTrue("the Refrain's voice left the song", refrainThenIntro(0.0).first)

    @Test
    fun theIntroSungAfterTheRefrainIsKeptWhole() = introIsWhole(0.2)

    @Test
    fun control_onTimeTheIntroIsKeptWhole() = introIsWhole(0.0)

    private fun refrainTwice(ahead: Double) {
        val vm = open()
        sing(vm, 1, ahead, 7.0)!!
        val again = sing(vm, 1, ahead, 7.0)!!
        assertEquals("one voice plays in the Refrain: the last one sung", listOf(again.file), clips(vm).map { it.file })
    }

    @Test
    fun singingTheRefrainAgainReplacesIt() = refrainTwice(0.2)

    @Test
    fun control_onTimeTheRefrainIsReplaced() = refrainTwice(0.0)

    /** How far before (or after) the Refrain its voice starts, in steps, before and after [change]. */
    private fun follows(ahead: Double, change: RhythmViewModel.() -> Unit) {
        val vm = open()
        sing(vm, 1, ahead, 7.0)!!
        fun gap() = clips(vm).single().start - vm.project.value.let { p -> p.songStepOf(p.song.indexOfFirst { it.scene == 1 }) }
        val before = gap()
        vm.change()
        pass(50)
        assertEquals("steps between the Refrain and its voice", before, gap())
    }

    @Test
    fun aLongerIntroMovesTheRefrainWithItsVoice() = follows(0.2) { setSongRepeats(0, 8) }

    @Test
    fun control_onTimeALongerIntroMovesTheVoiceToo() = follows(0.0) { setSongRepeats(0, 8) }
}
