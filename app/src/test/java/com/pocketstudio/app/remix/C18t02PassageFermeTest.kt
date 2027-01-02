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

/** CHERCHE-18, zone remix (recording): the app closed while a few bars of a take are sung again. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t02PassageFermeTest {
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

    /** A part sung over once (more than two bars), then left while [again] records on the same track; the project opened anew. */
    private fun leftWhile(again: (RhythmViewModel, Int) -> Unit): Triple<AudioClip, AudioTrack, Int> {
        NativeEngine.sink = MicEngine()
        val id = "mic-" + System.nanoTime()
        store.save(id, Project(name = "Voix", scenes = listOf(Scene("A", DrumPattern().toggle(0, 0))), scene = 0, drums = DrumPattern().toggle(0, 0)).sanitized())
        CurrentProject.set(app, id)
        val vm = screens.open { RhythmViewModel(app) }
        until("the project never opened") { vm.project.value.name == "Voix" }
        vm.addAudioTrack()
        val track = vm.project.value.audioTracks.last().id
        vm.recordAudio(track)
        until("the take never got long enough") { (vm.audioRecording.value?.seconds ?: 0f) > 6f }
        vm.stopAudioRecording()
        until("the first take never came: ${vm.notice.value}") { vm.audio(track).clip != null && !vm.takeSaving.value }
        val whole = vm.audio(track).clip!!
        again(vm, track)
        until("the second recording never ran") { (vm.audioRecording.value?.seconds ?: 0f) > 1f }
        assertTrue("still recording when the app goes", vm.audioRecording.value != null)
        screens.closeAll()
        until("the take was never written") { com.pocketstudio.app.rhythm.TakeVault.app.busy.value == 0 }
        NativeEngine.sink = MicEngine()
        CurrentProject.set(app, id)
        val back = screens.open { RhythmViewModel(app) }
        until("the project never opened again") { back.project.value.audioTracks.any { it.id == track && it.clip != null } }
        pass(500)
        return Triple(whole, back.audio(track), track)
    }

    /** One bar of three sung again, the app swiped away meanwhile: the voice must still be the whole take. */
    @Test
    fun theWholeTakeStillPlaysWhenTheAppGoesWhileOneBarIsSungAgain() {
        val (whole, track) = leftWhile { vm, id -> vm.recordPunch(id, 1, 1) }
        assertEquals("seconds of voice on the track", whole.seconds, track.clip!!.seconds, 0.3)
    }

    /** What was sung in that bar is in the voice, and the voice as it was is one touch away. */
    @Test
    fun whatWasJustSungIsInTheVoiceWhenTheProjectOpensAgain() {
        val (whole, track) = leftWhile { vm, id -> vm.recordPunch(id, 1, 1) }
        assertTrue("the voice with the bar sung again", track.clip!!.file != whole.file)
        assertEquals("the voice before it", whole.file, track.previous?.file)
        // The app went inside the bar: the old voice from there on, never a silent hole.
        val pcm = com.pocketstudio.app.audio.FloatWav.read(java.io.File(java.io.File(store.folder(CurrentProject.get(app)!!), "samples"), track.clip!!.file))
        val quiet = pcm.data.toList().chunked(4_800 * pcm.channels).drop(1).dropLast(2).count { w -> w.all { kotlin.math.abs(it) < 0.01f } }
        assertEquals("tenths of a second of silence in the voice", 0, quiet)
    }

    /** Control: a plain new take cut short by the same closing is on its track, the one before in the takes. */
    @Test
    fun controlAPlainTakeLeftTheSameWayIsOnItsTrack() {
        val (whole, track) = leftWhile { vm, id -> vm.recordAudio(id) }
        assertTrue("a new take", track.clip!!.file != whole.file)
        assertEquals(whole.file, track.previous?.file)
    }
}
