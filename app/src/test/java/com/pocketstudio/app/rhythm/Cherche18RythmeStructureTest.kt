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
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.withAudioTrack
import java.io.File
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** CHERCHE-18, zone « rythme »: the song changed while it plays, what it carries along with its parts. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeStructureTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Post(val type: Int, val value: Float, val a: Int, val b: Int)

    private class Sink : CommandSink {
        val posts = ArrayList<Post>()
        val stems = ArrayList<Long>()
        private var next = 100L
        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { if (target == 0L) posts += Post(type, value, a, b) }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        @Synchronized override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (target == 0L && kind == CommandSink.Install.Stems) stems += sample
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
        @Synchronized fun clear() { posts.clear(); stems.clear() }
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
        val id = "c18s-${System.nanoTime()}"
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

    private fun ab() = Project(tempoBpm = 120.0, scenes = listOf(Scene("A"), Scene("B")), scene = 0, song = listOf(SongPart(0), SongPart(1))).sanitized()

    /** A, then B with a voice laid on the song at its first bar: the song playing A. */
    private fun voiceAtB(): RhythmViewModel {
        val p = ab().addAudioTrack("Voix")!!
        val at = p.songSteps() / 2
        val v = open(p.withAudioTrack(p.audioTracks[0].copy(clip = AudioClip("a.wav", "Voix", 1.0, start = at, loopSteps = 16, song = true, bpm = 120.0))), "a.wav")
        v.toggleSong()
        pass()
        assertEquals("the first part plays", 0, v.sessionUi.value.songIndex)
        assertEquals("the engine starts the voice at B", at.toFloat(), engineStart())
        sink.clear()
        return v
    }

    private fun Project.songSteps() = song.sumOf { partSteps(it) }

    /** Where the engine was last told to start the voice. */
    private fun engineStart(): Float? = sink.of(AUDIO_CLIP_PARAM, 0).lastOrNull { it.b == 0 }?.value

    private fun voiceFollows(edit: RhythmViewModel.() -> Unit) {
        val v = voiceAtB()
        val was = v.project.value.audioTracks[0].clip!!.start
        v.edit()
        pass()
        val now = v.project.value.audioTracks[0].clip!!.start
        assertNotEquals("the voice moved with B in the project", was, now)
        assertEquals("the engine starts it where the timeline shows it", now.toFloat(), engineStart())
    }

    @Test
    fun aVoiceFollowsItsPartWhenAnEarlierOneIsRepeated() = voiceFollows { setSongRepeats(0, 2) }

    @Test
    fun aVoiceFollowsItsPartWhenAnEarlierOneIsDuplicated() = voiceFollows { duplicateSongPart(0) }

    /** Control: undone while it plays, the engine is told. */
    @Test
    fun control_anUndoTellsTheEngineWhereTheVoiceStarts() {
        val v = voiceAtB()
        v.setSongRepeats(0, 2)
        pass()
        sink.clear()
        v.undo()
        pass()
        assertEquals(v.project.value.audioTracks[0].clip!!.start.toFloat(), engineStart())
    }

    /** A volume curve along the song, low from B's first bar. */
    @Test
    fun aCurveFollowsItsPartWhenAnEarlierOneIsRepeated() {
        val v = open(ab())
        v.addAutomation(AutoTarget(AutoTarget.VOLUME, 0))
        val bars = v.project.value.songSteps() / 2 / 16
        v.setAutomationSongPoint(0, 0, 0.8f)
        v.setAutomationSongPoint(0, bars, 0.2f)
        v.toggleSong()
        pass()
        val was = v.project.value.automation[0].songValues
        sink.clear()
        v.setSongRepeats(0, 2)
        pass()
        assertNotEquals("the curve moved with B in the project", was, v.project.value.automation[0].songValues)
        val told = sink.posts.filter { it.type in SONG_CURVE }
        assertTrue("the engine never heard of the moved curve", told.isNotEmpty())
    }

    private companion object {
        const val AUDIO_CLIP_PARAM = 53
        /** The mode, a point, a run, a ramp, a flat stretch of a curve along the song. */
        val SONG_CURVE = setOf(58, 59, 76, 78, 79)
    }
}
