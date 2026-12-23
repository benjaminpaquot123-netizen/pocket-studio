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
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.togglePartTrack
import java.io.File
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** CHERCHE-18, zone « rythme »: a track muted, or turned on again, in the part being heard, then edited. Red on the frozen code; the `control_` tests are green. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeCouperPuisEditerTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Post(val type: Int, val value: Float, val a: Int, val b: Int)

    private class Sink : CommandSink {
        val posts = ArrayList<Post>()
        private var staging = false  // what is prepared for the next part is not heard now
        val clips = ArrayList<Pair<Int, Long>>()
        private var next = 100L
        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target != 0L) return
            if (type == STAGING) staging = value > 0f
            if (!staging) posts += Post(type, value, a, b)
        }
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

    private fun ab() = Project(tempoBpm = 120.0, scenes = listOf(Scene("A"), Scene("B")), scene = 0, song = listOf(SongPart(0, repeats = 4), SongPart(1))).sanitized()

    /** The song plays A, its drums muted there or not; what the engine last held for the hit added (pad 6, step 8): 0 when never sent. */
    private fun hitAfter(muted: Boolean, turn: Boolean, follow: Boolean = false): Float {
        val v = open(ab().let { if (muted) it.togglePartTrack(0, SongPart.DRUMS).sanitized() else it })
        v.setFollowSong(follow)
        v.togglePlay()
        pass(300)
        assertEquals("the song plays its first part", 0, v.sessionUi.value.songIndex)
        if (turn) v.togglePartTrack(0, SongPart.DRUMS)
        pass(300)
        v.toggleHit(5, 7)
        pass(300)
        assertEquals("the case played: the first part is still heard", 0, v.sessionUi.value.songIndex)
        assertEquals("the timeline shows the drums on", muted == turn, v.project.value.song[0].plays(SongPart.DRUMS))
        assertTrue("the hit is on screen", v.project.value.drums.lanes[5].hits.containsKey(7))
        return synchronized(sink) { sink.posts.lastOrNull { it.type == HIT && it.a == 5 && (it.b and 0xFFFF) == 7 }?.value ?: 0f }
    }

    @Test
    fun drumsMutedInThePartHeardStaySilentWhenAHitIsAdded() = assertEquals(0f, hitAfter(muted = false, turn = true))

    @Test
    fun drumsTurnedOnInThePartHeardPlayTheHitAdded() = assertEquals(1f, hitAfter(muted = true, turn = true))

    @Test
    fun drumsTurnedOnInThePartHeardPlayTheHitAddedAtOnceWhenTheScreensFollow() = assertEquals(1f, hitAfter(muted = true, turn = true, follow = true))

    @Test
    fun control_drumsOnPlayTheHitAddedAtOnceWhenTheScreensFollow() = assertEquals(1f, hitAfter(muted = false, turn = false, follow = true))

    @Test
    fun control_drumsMutedBeforeThePlayStaySilentWhenAHitIsAdded() = assertEquals(0f, hitAfter(muted = true, turn = false))

    @Test
    fun control_drumsOnPlayTheHitAdded() = assertEquals(1f, hitAfter(muted = false, turn = false))

    private companion object {
        const val HIT = 10
        const val STAGING = 39
    }
}
