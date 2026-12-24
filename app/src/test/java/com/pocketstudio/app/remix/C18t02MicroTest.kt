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
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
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

/** CHERCHE-18, zone remix (recording): what is touched on the Voix page while the microphone records. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t02MicroTest {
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
        override fun micFinish(handle: Long): FloatArray =
            FloatArray(preroll + frames().toInt()) { i -> if (i < preroll) 0f else (0.25 * sin(2 * PI * 220.0 * i / 48_000)).toFloat() }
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
        NativeEngine.sink = MicEngine()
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
        until("the take is too short") { (vm.audioRecording.value?.seconds ?: 0f) > 5f }
        vm.stopAudioRecording()
        until("the take was never written") { !vm.takeSaving.value }
        pass(500)
    }

    private fun AudioTrack.files() = takesInOrder().size

    @Test
    fun control_aSecondTakeIsOnTheTrackAndTheFirstInTheTakes() {
        val (vm, id) = sung()
        val first = vm.audio(id).clip!!
        take(vm, id)
        assertEquals(first.take + 1, vm.audio(id).clip!!.take)
        assertEquals(2, vm.audio(id).files())
    }

    @Test
    fun aTakeIsKeptWhenNormaliserIsTouchedWhileItRecords() {
        val (vm, id) = sung()
        val first = vm.audio(id).clip!!
        // The edit may be refused (then nothing changes) or done: the voice sung meanwhile is kept either way.
        take(vm, id) { vm.normalizeAudio(id); pass(1_000) }
        assertEquals("the new take on the track (said: ${vm.notice.value})", first.take + 1, vm.audio(id).clip!!.take)
        assertEquals("both takes kept", 2, vm.audio(id).files())
    }

    @Test
    fun aTakeIsKeptWhenInverserIsTouchedWhileItRecords() {
        val (vm, id) = sung()
        val first = vm.audio(id).clip!!
        take(vm, id) { vm.reverseAudio(id); pass(1_000) }
        assertEquals("the new take on the track (said: ${vm.notice.value})", first.take + 1, vm.audio(id).clip!!.take)
    }

    /** C18-morceau-18, « Mes pistes » of the Mode simple: the track goes once the take is on it, and Annuler brings both back. */
    @Test
    fun aTrackRemovedWhileItRecordsComesBackWithItsTake() {
        val (vm, id) = sung()
        vm.recordAudio(id)
        until("the take never recorded") { (vm.audioRecording.value?.seconds ?: 0f) > 5f }
        vm.removeAudioTrack(id)
        until("the track never went") { vm.project.value.audioTracks.none { it.id == id } }
        pass(500)
        vm.undo()
        pass(500)
        assertEquals("the voice and the take running", 2, vm.audio(id).files())
    }

    private fun punched(vm: RhythmViewModel, id: Int, first: AudioClip, during: () -> Unit = {}) {
        assertNotNull("the passage records (said: ${vm.notice.value})", vm.audioRecording.value)
        during()
        until("the passage never placed (${vm.notice.value})") { !vm.takeSaving.value && vm.audio(id).clip?.file != first.file }
    }

    @Test
    fun control_aPassageSungAgainAtRestPlaysThePartOfTheTake() {
        val (vm, id) = sung()
        val first = vm.audio(id).clip!!
        assertEquals("the take belongs to part A", 0, first.scene)
        vm.selectScene(1)
        vm.recordPunch(id, 1, 1)
        assertEquals(0, vm.project.value.scene)
        punched(vm, id, first)
    }

    @Test
    fun aPassageSungAgainWhileAnotherPartPlaysPlaysThePartOfTheTake() {
        val (vm, id) = sung()
        val first = vm.audio(id).clip!!
        vm.selectScene(1)
        vm.togglePlay()
        pass(300)
        vm.recordPunch(id, 1, 1)
        punched(vm, id, first) { pass(300); assertEquals("the part heard while I sing part A's passage", 0, vm.project.value.scene) }
    }

    @Test
    fun aVolumeSetWhileAPassageIsSungAgainStays() {
        val (vm, id) = sung()
        val first = vm.audio(id).clip!!
        assertNotEquals(0.5f, first.gain)
        vm.recordPunch(id, 1, 1)
        punched(vm, id, first) { pass(300); vm.setAudioGain(id, 0.5f); assertEquals(0.5f, vm.audio(id).clip!!.gain) }
        assertEquals("the volume I set", 0.5f, vm.audio(id).clip!!.gain)
    }

    /** How loud [clip]'s sound is after the bar sung again (its first bar, 2 s of about 5), the fades left out. */
    private fun loudness(clip: AudioClip): Float {
        val pcm = com.pocketstudio.app.audio.FloatWav.read(File(File(store.folder(CurrentProject.get(app)), "samples"), clip.file))
        return (pcm.data.size * 6 / 10 until pcm.data.size * 9 / 10).maxOf { i -> kotlin.math.abs(pcm.data[i]) }
    }

    private fun AudioTrack.allTakes() = listOfNotNull(clip) + otherTakes

    /** C18-remix-110, its second road: the voice's own sound changes while the bars are being sung. */
    @Test
    fun aPassageGoesIntoTheVoiceNormalisedMeanwhile() {
        val (vm, id) = sung()
        val first = vm.audio(id).clip!!
        vm.recordPunch(id, 1, 1)
        vm.normalizeAudio(id)
        punched(vm, id, first) { until("never normalised") { vm.audio(id).clip!!.file != first.file } }
        until("the passage never came (${vm.notice.value})") { vm.audio(id).files() == 2 && !vm.takeSaving.value }
        assertTrue("the voice stays normalised: ${loudness(vm.audio(id).clip!!)}", loudness(vm.audio(id).clip!!) > 0.8f)
    }

    /** The same, asked as the bars stop: whichever ends first, the passage plays and the normalised voice is there. */
    @Test
    fun aPassageIsKeptWhenNormaliserIsTouchedAsItStops() {
        val (vm, id) = sung()
        val first = vm.audio(id).clip!!
        vm.recordPunch(id, 1, 1)
        punched(vm, id, first) {
            until("the bars were never sung") { (vm.audioRecording.value?.seconds ?: 0f) > 1.5f }
            vm.normalizeAudio(id)
            vm.stopAudioRecording()
        }
        until("the passage never came (${vm.notice.value})") { vm.audio(id).files() == 2 && !vm.takeSaving.value }
        until("the normalised voice never came") { vm.audio(id).allTakes().any { loudness(it) > 0.8f } }
        assertEquals("the voice with its bars, and the voice before", 2, vm.audio(id).files())
    }
}
