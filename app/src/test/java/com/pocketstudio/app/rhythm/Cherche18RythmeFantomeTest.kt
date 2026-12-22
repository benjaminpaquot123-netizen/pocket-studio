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
import com.pocketstudio.model.Freeze
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.addTrack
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

/** CHERCHE-18, zone « rythme »: the song changed while it plays, a frozen instrument deleted, a part made longer. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeFantomeTest {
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
        v.setLoopPart(false)
        pass()
        val now = v.project.value.audioTracks[0].clip!!.start
        assertNotEquals("the voice moved with B in the project", was, now)
        assertEquals("the engine starts it where the timeline shows it", now.toFloat(), engineStart())
    }

    @Test
    fun aVoiceFollowsItsPartWhenTheDrumsBeforeItGrow() = voiceFollows { setDrumBars(2) }

    @Test
    fun aVoiceFollowsItsPartWhenTheNotesBeforeItGrow() = voiceFollows { setNoteClipSteps(32) }

    /** Control: the song stopped then played again, the engine is told. */
    @Test
    fun control_stoppedThenPlayedAgainTheVoiceIsAtItsPart() = voiceFollows { setDrumBars(2); togglePlay(); pass(); togglePlay() }

    /** A, B, A with notes; the instrument [frozen] is in audio track 0, the song plays, then [act]: the last sound put in that audio track (null: nothing sent). */
    private fun afterDeleting(frozen: Int, act: RhythmViewModel.() -> Unit): Long? {
        val notes = NoteClip(16, listOf(Note(0, 24, 60), Note(96, 24, 64)))
        val scenes = listOf(Scene("A", synthNotes = notes), Scene("B", synthNotes = notes))
        val p = Project(tempoBpm = 120.0, synthNotes = notes, scenes = scenes, scene = 0, song = listOf(SongPart(0), SongPart(1), SongPart(0))).sanitized().addTrack("Lead")!!
        val v = open(Freeze.frozen(p, frozen, "a.wav", 1.0, "Gel")!!, "a.wav")
        v.setFollowSong(false)
        v.playSongPart(0)
        pass(1_000)
        assertTrue("the frozen sound is in the engine: ${sink.clips}", sink.clips.last { it.first == 0 }.second != 0L)
        sink.clear()
        v.act()
        pass(1_000)
        assertTrue("its audio track left the project", v.project.value.audioTracks.isEmpty())
        return sink.clips.lastOrNull { it.first == 0 }?.second
    }

    @Test
    fun aDeletedFrozenInstrumentIsNoLongerHeard() = assertEquals("the sound left in the engine", 0L, afterDeleting(1) { deleteTrack(1) })

    @Test
    fun theFirstInstrumentDeletedWhileFrozenIsNoLongerHeard() = assertEquals("the sound left in the engine", 0L, afterDeleting(0) { deleteTrack(0) })

    @Test
    fun control_aDeletedFrozenAudioTrackIsNoLongerHeard() = assertEquals(0L, afterDeleting(1) { removeAudioTrack(0) })

    private companion object {
        const val AUDIO_CLIP_PARAM = 53
    }
}
