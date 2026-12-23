package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.currentSceneContent
import com.pocketstudio.model.withAudioTrack
import java.io.File
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** C18-rythme-470: a voice « Une fois » comes back with its part, once this one is made longer. */
@RunWith(RobolectricTestRunner::class)
class C18t78VoixUneFoisTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Post(val type: Int, val value: Float, val a: Int, val b: Int)

    private class Sink : CommandSink {
        val posts = ArrayList<Post>()
        val clips = ArrayList<Pair<Int, Long>>()
        private var next = 100L
        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { if (target == 0L) posts += Post(type, value, a, b) }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        @Synchronized override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (target == 0L && kind == CommandSink.Install.AudioClip) clips += index to sample
        }
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 48_000)
        override fun exportDestroy(target: Long) = Unit
        @Synchronized override fun stemsLoad(paths: Array<String>): Long = next++
        override fun stemsFrames(handle: Long): Long = 48_000L * 20
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
        @Synchronized fun clear() { posts.clear(); clips.clear() }
        @Synchronized fun of(type: Int, a: Int) = posts.filter { it.type == type && it.a == a }
    }

    private val sink = Sink()
    private var vm: RhythmViewModel? = null

    @After
    fun tearDown() {
        vm?.let { if (it.transport.value.playing) it.togglePlay() }
        pass(50)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project, vararg files: String): RhythmViewModel {
        val id = "c18t78-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, p.copy(name = id))
        files.forEach { f ->
            val folder = File(store.folder(id), "samples").apply { mkdirs() }
            FloatWav.write(File(folder, f), Pcm(FloatArray(48_000) { kotlin.math.sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000))
        }
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val v = RhythmViewModel(app)
        waitUntil("the project never opened") { v.project.value.name == id }
        files.forEach { f -> waitUntil("the sound never loaded") { v.padSamples.native(f) != null } }
        v.engineStarted()
        pass()
        vm = v
        return v
    }

    private fun one() = Project(tempoBpm = 120.0).sanitized()

    /** One part of one bar, no song; a voice « Une fois » in it, the part made four bars long by [longer], then ▶: how often the engine brings the voice back, in steps. */
    private fun comesBackEvery(longer: RhythmViewModel.() -> Unit): Float? {
        val p = one().addAudioTrack("Voix")!!
        val v = open(p.withAudioTrack(p.audioTracks[0].copy(clip = AudioClip("a.wav", "Voix", 1.0, start = 0, loopSteps = 16, bpm = 120.0))), "a.wav")
        v.setAudioOnce(0, true)
        pass()
        v.longer()
        pass(300)
        assertEquals("the part is four bars long", 64, v.project.value.currentSceneContent().stepsFor(16))
        v.togglePlay()
        pass(300)
        return sink.of(AUDIO_CLIP_PARAM, 0).lastOrNull { it.b == 1 }?.value
    }

    @Test
    fun aVoicePlayedOnceComesBackWithItsPartWhenTheDrumsGrow() = assertEquals(64f, comesBackEvery { setDrumBars(4) })

    /** The same, the part made longer while it plays. */
    @Test
    fun aVoicePlayedOnceComesBackWithItsPartMadeLongerWhilePlaying() {
        assertEquals("one bar", 64f, comesBackEvery { togglePlay(); pass(300); setDrumBars(4); pass(300); told = sink.of(AUDIO_CLIP_PARAM, 0).lastOrNull { it.b == 1 }?.value; togglePlay() })
        assertEquals("told while it plays", 64f, told)
    }

    private var told: Float? = null

    /** The voice set to « Une fois » once the part has its four bars. */
    @Test
    fun control_setAfterThePartGrewItComesBackWithIt() = assertEquals(64f, comesBackEvery { setDrumBars(4); setAudioOnce(0, false); setAudioOnce(0, true) })

    private companion object {
        const val AUDIO_CLIP_PARAM = 53
    }
}
