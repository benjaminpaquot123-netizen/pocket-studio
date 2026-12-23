package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import android.os.SystemClock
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
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.songStepOf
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

/**
 * C18-rythme-250, 368: the engine's own place in the song when a part before the one heard changes (it counts from where
 * that part began), and a part removed while it plays: it ends before the voices that follow move onto its time.
 */
@RunWith(RobolectricTestRunner::class)
class C18t78PositionDuMorceauTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Post(val type: Int, val value: Float, val a: Int, val b: Int)

    private class Sink : CommandSink {
        val posts = ArrayList<Post>()
        val stems = ArrayList<Long>()
        /** The voice put in its place by the engine: its start, and the place in the song of the part heard then. */
        val placed = ArrayList<Pair<Int, Int>>()
        private var voiceStart = 0
        private var resyncAt = -1
        var mic = false
        override fun micStart(onStart: Boolean, seconds: Int, prerollFrames: Int): Long = if (mic) 7L else 0L
        override fun micStatus(handle: Long): FloatArray = floatArrayOf(if (mic) 1f else 2f, 0f, 0f)
        private var next = 100L
        private var since = -1L
        private var sceneStart = 0
        private var songStart = 0
        private var armed: Post? = null
        private var mark: Post? = null
        private var swaps = 0

        /** The transport's step, 120 BPM in 4/4, the marks and swaps due by then made (Engine.cpp, onStep). */
        private fun step(): Int {
            if (since < 0) return -1
            val t = ((SystemClock.uptimeMillis() - since) / 125).toInt()
            // AudioTracks.cpp: a start sent takes effect on the step after it, a song jump on its own step.
            val marked = mark?.takeIf { t >= it.a }
            if (resyncAt >= 0 && t >= resyncAt && (marked == null || resyncAt < marked.a)) { placed += voiceStart to sceneStart - songStart; resyncAt = -1 }
            marked?.let { songStart = it.a - it.value.toInt(); mark = null; resyncAt = -1; placed += voiceStart to sceneStart - songStart }
            armed?.let {
                val at = sceneStart + (maxOf(it.a, 1) + 15) / 16 * 16
                if (t >= at) { sceneStart = at; songStart = at - it.value.toInt(); armed = null; swaps++ }
            }
            return t
        }
        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target != 0L) return
            val p = Post(type, value, a, b)
            posts += p
            val now = step()
            if (type == AUDIO_CLIP_PARAM && a == 0 && b == 0 && value.toInt() != voiceStart) {
                voiceStart = value.toInt()
                resyncAt = if (now < 0) -1 else now + 1
            }
            when (type) {
                TRANSPORT -> { since = if (value > 0f) SystemClock.uptimeMillis() else -1L; sceneStart = 0; songStart = 0; armed = null; mark = null }
                ARM_SWAP -> armed = p.takeIf { a >= 0 }
                MARK_SONG -> mark = p.takeIf { a > 0 }
            }
        }
        @Synchronized override fun transportStep(): Int = step()
        @Synchronized override fun absoluteStep(): Int = step().let { if (it < 0) -1 else it - sceneStart }
        @Synchronized override fun songStep(): Int = step().let { if (it < 0) -1 else it - songStart }
        @Synchronized override fun sceneSwaps(): Int { step(); return swaps }
        @Synchronized fun marking(): Boolean { step(); return mark != null }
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
        @Synchronized fun clear() { posts.clear(); stems.clear(); placed.clear() }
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

    /** The song at its second part, half a bar in. */
    private fun inB(): RhythmViewModel {
        val v = voiceAtB()
        pass(3_000)
        assertEquals("the second part plays", 1, v.sessionUi.value.songIndex)
        assertEquals("the engine is in it", 1, sink.songStep() / 16)
        sink.clear()
        return v
    }

    @Test
    fun aPartBeforeTheOneHeardRepeatedMovesTheEnginesPlaceToo() {
        val v = inB()
        v.setSongRepeats(0, 2)
        pass(300)
        assertEquals("the song is where the timeline shows it", v.project.value.songStepOf(1) + sink.absoluteStep(), sink.songStep())
        v.setSongRepeats(0, 1)
        pass(300)
        assertEquals("and back", v.project.value.songStepOf(1) + sink.absoluteStep(), sink.songStep())
    }

    /** The voice and the engine's place move together: one without the other, the voice jumps to another place of its own. */
    @Test
    fun theVoiceHeardMovesWithTheEnginesPlace() {
        val v = inB()
        v.setSongRepeats(0, 2)
        pass(400)
        v.setSongRepeats(0, 1)
        pass(400)
        assertTrue("the voice was placed again: ${sink.placed}", sink.placed.map { it.first }.containsAll(listOf(32, 16)))
        assertTrue("(start of the voice, place of B in the engine): ${sink.placed}", sink.placed.all { it.first == it.second })
    }

    /** Singing over the song, the engine's place is left alone until the next part: so are the voices heard with it. */
    @Test
    fun aVoiceHeardWhileSingingWaitsForTheNextPart() {
        val base = ab().copy(song = listOf(SongPart(0), SongPart(0), SongPart(0))).addAudioTrack("Voix")!!.addAudioTrack("Prise")!!
        val v = open(base.withAudioTrack(base.audioTracks[0].copy(clip = AudioClip("a.wav", "Voix", 1.0, start = 16, loopSteps = 16, song = true, bpm = 120.0))), "a.wav")
        sink.mic = true
        v.setRecordTarget(RecordTarget(song = true))
        v.recordAudio(base.audioTracks[1].id)
        waitUntil("the take never began") { v.transport.value.playing }
        waitUntil("the second part never came") { v.sessionUi.value.songIndex == 1 }
        pass(400)
        assertTrue("the take goes on", v.audioRecording.value != null)
        sink.clear()
        v.setDrumBars(2)
        pass(600)
        assertEquals("the part heard is longer", 32, v.project.value.partSteps(v.project.value.song[1]))
        assertTrue("the voice stays where it is heard: ${sink.placed}", sink.placed.isEmpty())
        waitUntil("the third part never came") { v.sessionUi.value.songIndex == 2 }
        pass(200)
        assertEquals("then it takes its new place", 32f, engineStart())
        v.stopAudioRecording()
        pass(200)
    }

    @Test
    fun theLengthOfThePartHeardMarksNothing() {
        val v = inB()
        v.setSongRepeats(1, 2)
        pass(300)
        assertTrue("its own place never moved", sink.posts.none { it.type == MARK_SONG && it.a > 0 })
    }

    @Test
    fun aPlaceOnItsWayStopsWithTheSong() {
        val v = inB()
        v.setSongRepeats(0, 2)
        assertTrue("the place is on its way", sink.marking())
        v.togglePlay()
        assertTrue("■ takes it back", !sink.marking() && sink.posts.last { it.type == MARK_SONG }.a == 0)
    }

    /** A removed while it plays: it is heard to its end, B's voice moves onto its time only then. */
    @Test
    fun aPartRemovedWhileItPlaysEndsBeforeTheNextVoiceMoves() {
        val v = voiceAtB()
        pass(300)
        v.removeSongPart(0)
        pass(200)
        assertEquals("the voice moved with B in the project", 0, v.project.value.audioTracks[0].clip!!.start)
        assertEquals("not over the part still heard", null, engineStart())
        pass(2_000)
        assertEquals("B plays", 0, v.sessionUi.value.songIndex)
        assertEquals("the voice with it", 0f, engineStart())
        assertEquals("the song at its first bar", 0, sink.songStep() / 16)
    }

    private companion object {
        const val AUDIO_CLIP_PARAM = 53
        const val TRANSPORT = 5
        const val ARM_SWAP = 40
        const val MARK_SONG = 75
    }
}
