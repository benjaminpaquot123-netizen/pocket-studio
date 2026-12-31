package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.withAudioTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration
import kotlin.math.PI
import kotlin.math.sin

/**
 * Lot P-34, microphone takes: a bar sung again as the part changes (S-02-2) or while the voice is reversed (N-02-3), the
 * ninth take made elsewhere (S-t1804-3) (set-up as in [C18t02MicroTest]).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class P34MicroTakesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))
    private val screens = com.pocketstudio.app.TestScreens()

    /** A phone's engine as far as a microphone take reads it. */
    private class MicEngine : CommandSink {
        private var next = 1L
        @Volatile private var since = -1L
        @Volatile private var ended = -1L
        @Volatile private var preroll = 0

        private fun frames(): Long = if (ended >= 0) ended else if (since < 0) 0L else (SystemClock.uptimeMillis() - since) * 48L

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target != 0L || type != CMD_SET_TRANSPORT) return
            if (value > 0f) { since = SystemClock.uptimeMillis(); ended = -1L }
            else {
                if (ended < 0 && since >= 0) ended = frames()
                since = -1L
            }
        }
        override fun micStart(onStart: Boolean, seconds: Int, prerollFrames: Int): Long {
            preroll = prerollFrames
            return 7L
        }
        override fun micStatus(handle: Long): FloatArray = when {
            ended >= 0 -> floatArrayOf(2f, ended.toFloat(), 0.01f)
            since < 0 -> floatArrayOf(0f, 0f, 0f)
            else -> floatArrayOf(1f, frames().toFloat(), 0.2f)
        }
        /** The next take: its pitch, and how loud it is at each second of it. */
        @Volatile var pitch = 220.0
        @Volatile var loud: (Double) -> Double = { 0.25 }
        override fun micFinish(handle: Long): FloatArray =
            FloatArray(preroll + frames().toInt()) { i -> if (i < preroll) 0f else (loud((i - preroll) / 48_000.0) * sin(2 * PI * pitch * i / 48_000)).toFloat() }
        /** The parts the engine changed to by itself. */
        @Volatile var swaps = 0
        override fun sceneSwaps(): Int = swaps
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
    fun closeScreens() {
        screens.closeAll()
        NativeEngine.sink = null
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

    private fun RhythmViewModel.audio(id: Int): AudioTrack = project.value.audioTracks.first { it.id == id }

    /** A project of two parts, its part A sung over once: the track's first take, more than two bars long. */
    private fun sung(): Pair<RhythmViewModel, Int> {
        NativeEngine.sink = mic
        val p = Project(
            name = "Voix",
            scenes = listOf(Scene("A", DrumPattern().toggle(0, 0)), Scene("B", DrumPattern().toggle(0, 4))),
            scene = 0, drums = DrumPattern().toggle(0, 0),
        ).sanitized()
        val id = "mic-" + System.nanoTime()
        store.save(id, p)
        CurrentProject.set(app, id)
        val vm = screens.open { RhythmViewModel(app) }
        until("the project never opened") { vm.project.value.scenes.size == 2 }
        vm.addAudioTrack()
        val track = vm.project.value.audioTracks.last().id
        take(vm, track)
        until("the first take never came: ${vm.notice.value}") { vm.audio(track).clip != null && !vm.takeSaving.value }
        return vm to track
    }

    private fun take(vm: RhythmViewModel, track: Int, during: () -> Unit = {}) {
        vm.recordAudio(track)
        until("the take never recorded") { (vm.audioRecording.value?.seconds ?: 0f) > 1f }
        during()
        until("the take is too short") { (vm.audioRecording.value?.seconds ?: 0f) > 8.5f }
        vm.stopAudioRecording()
        until("the take was never written") { !vm.takeSaving.value }
        pass(500)
    }

    private fun AudioTrack.files() = takesInOrder().size

    /** [kept] takes in the picker behind the one playing. Returns the oldest one's file. */
    private fun fill(vm: RhythmViewModel, id: Int, kept: Int): String {
        val clip = vm.audio(id).clip!!
        val dir = store.folder(CurrentProject.get(app))
        val source = dir.walkTopDown().first { it.name == File(clip.file).name }
        val others = (1..kept).map { k ->
            val name = "old$k-" + File(clip.file).name
            source.copyTo(File(source.parentFile, name))
            clip.copy(file = clip.file.replace(File(clip.file).name, name), name = "Prise vieille $k", take = 0)
        }
        vm.session.edit { p -> p.withAudioTrack(p.audioTracks.first { it.id == id }.copy(previous = others.first(), older = others.drop(1))) }
        pass(50)
        assertEquals(kept + 1, vm.audio(id).files())
        return others.last().file
    }

    private fun passage(vm: RhythmViewModel, id: Int, bar: Int, during: () -> Unit) {
        val first = vm.audio(id).takesInOrder().size
        vm.recordPunch(id, bar, bar)
        assertNotNull("the passage records (said: ${vm.notice.value})", vm.audioRecording.value)
        until("the passage never recorded") { (vm.audioRecording.value?.seconds ?: 0f) > 0.5f }
        during()
        until("the passage never placed (${vm.notice.value})") {
            vm.audioRecording.value == null && !vm.takeSaving.value && vm.audio(id).takesInOrder().size > first
        }
        pass(500)
    }

    private fun sound(vm: RhythmViewModel, id: Int): Pcm = FloatWav.read(File(store.folder(CurrentProject.get(app)), "samples/${vm.audio(id).clip!!.file}"))

    /** The loudest point of each tenth of a second. */
    private fun Pcm.tenths(): List<Float> = List(frames / (sampleRate / 10)) { t ->
        val n = sampleRate / 10
        (t * n until (t + 1) * n).maxOf { kotlin.math.abs(data[it * channels]) }
    }

    /** The seconds the bar sung again (an octave above the voice around it) is heard on. */
    private fun Pcm.barSungAgain(): ClosedFloatingPointRange<Double> {
        val n = sampleRate / 10
        val at = (0 until frames / n).filter { t ->
            (t * n + 1 until (t + 1) * n).count { (data[it * channels] < 0f) != (data[(it - 1) * channels] < 0f) } > 66
        }
        assertTrue("the bar sung again is heard", at.isNotEmpty())
        return at.first() / 10.0..(at.last() + 1) / 10.0
    }

    // --- S-02-2 -------------------------------------------------------------------------------------------------------

    @Test
    fun aBarSungAgainAsThePartChangesGoesWithThePartHeard() {
        val (vm, id) = sung()
        vm.togglePlay()
        pass(300)
        vm.selectScene(1)
        assertEquals("the part B waits", 1, vm.sessionUi.value.pending)
        mic.swaps++  // the engine changes to it: the screens have not seen it yet
        assertEquals("still the part A for the screens", 0, vm.project.value.scene)
        vm.recordPunch(id, 1, 1)
        assertNotNull("the passage records (said: ${vm.notice.value})", vm.audioRecording.value)
        assertEquals("the voice's own part is the one heard", 0, vm.project.value.scene)
        vm.stopAudioRecording()
        until("written") { !vm.takeSaving.value }
    }

    // --- N-02-3 -------------------------------------------------------------------------------------------------------

    /** Witness: the bar 2 sung again in a voice left alone, getting louder: from 2 s to 4 s, its end the loudest. */
    @Test
    fun aBarSungAgainIsOnItsOwnBar() {
        val (vm, id) = sung()
        mic.loud = { 0.1 + 0.1 * it }
        mic.pitch = 440.0
        passage(vm, id, 2) {}
        val sound = sound(vm, id)
        val heard = sound.tenths()
        val bar = sound.barSungAgain()
        assertEquals("from ${bar.start}", 2.0, bar.start, 0.5)
        assertEquals("to ${bar.endInclusive}", 4.0, bar.endInclusive, 0.2)
        assertTrue("getting louder: $heard", heard[38] > heard[25])
    }

    @Test
    fun aBarSungAgainWhileTheVoiceIsReversedIsReversedWithIt() = reversedMeanwhile { vm, id ->
        vm.reverseAudio(id)
    }

    @Test
    fun aBarSungAgainWhileTheVoiceIsNormalisedThenReversedIsReversedWithIt() = reversedMeanwhile { vm, id ->
        val file = vm.audio(id).clip!!.file
        vm.normalizeAudio(id)
        until("normalised") { vm.audio(id).clip!!.file != file }
        pass(100)
        vm.reverseAudio(id)
    }

    private fun reversedMeanwhile(touch: (RhythmViewModel, Int) -> Unit) {
        mic.loud = { 0.02 + 0.002 * it }
        val (vm, id) = sung()
        val length = sound(vm, id).seconds
        mic.loud = { 0.1 + 0.1 * it }
        mic.pitch = 440.0
        passage(vm, id, 2) {
            val file = vm.audio(id).clip!!.file
            touch(vm, id)
            until("reversed") { vm.audio(id).clip!!.file != file }
            pass(200)
        }
        val sound = sound(vm, id)
        assertEquals("the voice keeps its length", length, sound.seconds, 0.05)
        val heard = sound.tenths()
        val bar = sound.barSungAgain()
        assertEquals("from ${bar.start} of $length", length - 4.0, bar.start, 0.2)
        assertEquals("to ${bar.endInclusive} of $length", length - 2.0, bar.endInclusive, 0.5)
        val a = (bar.start * 10).toInt()
        assertTrue("backwards, as the rest: $heard", heard[a + 2] > heard[a + 13])
    }

    /** Reversed, then put back: the bar goes in the right way round. */
    @Test
    fun aVoiceReversedTwiceMeanwhileTakesTheBarTheRightWayRound() {
        mic.loud = { 0.02 + 0.002 * it }
        val (vm, id) = sung()
        mic.loud = { 0.1 + 0.1 * it }
        mic.pitch = 440.0
        passage(vm, id, 2) {
            repeat(2) {
                val file = vm.audio(id).clip!!.file
                vm.reverseAudio(id)
                until("reversed") { vm.audio(id).clip!!.file != file }
                pass(200)
            }
        }
        val bar = sound(vm, id).barSungAgain()
        assertEquals("to ${bar.endInclusive}", 4.0, bar.endInclusive, 0.2)
    }

    // --- S-t1804-3 ----------------------------------------------------------------------------------------------------

    @Test
    fun theNinthTakeMadeElsewhereSaysWhereTheOneBeforeWent() {
        val (vm, id) = sung()
        fill(vm, id, 7)
        vm.selectScene(1)
        pass(100)
        assertEquals(1, vm.project.value.scene)
        take(vm, id)
        val said = vm.done.value.orEmpty()
        assertTrue("where it went: $said", "La prise d'avant, à un autre passage, ne joue plus : elle est gardée dans « Prises » de cette piste." in said)
        assertTrue("which take goes: $said", "Prise vieille 7" in said)
    }
}
