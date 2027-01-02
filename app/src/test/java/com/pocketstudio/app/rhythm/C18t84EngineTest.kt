package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * C18T-84: what the engine was last told against what the project (and the screen) says, while it
 * plays.
 */
@RunWith(RobolectricTestRunner::class)
class C18t84EngineTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Post(val type: Int, val value: Float, val a: Int)

    private class Sink : CommandSink {
        val posts = ArrayList<Post>()
        private var next = 1L
        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { if (target == 0L) posts += Post(type, value, a) }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 0L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = 1000L + next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 48_000)
        override fun exportDestroy(target: Long) = Unit
        @Synchronized fun last(type: Int, a: Int) = posts.lastOrNull { it.type == type && it.a == a }?.value
        @Synchronized fun clear() = posts.clear()
    }

    private val sink = Sink()
    private var vm: RhythmViewModel? = null

    @After
    fun tearDown() {
        vm?.let { if (it.transport.value.playing) it.togglePlay() }
        idle()
        NativeEngine.sink = null
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun open(p: Project): RhythmViewModel {
        val id = "c18-engine-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val v = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 60_000
        while (v.project.value.tracks.size != p.tracks.size || v.project.value.drums != p.drums) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
        v.engineStarted()
        idle()
        vm = v
        return v
    }

    private fun kick() = Project().let { it.copy(drums = it.drums.setHit(0, 0, true).setHit(0, 8, true)) }

    // A pad heard alone, an ambience held on it then let go.

    private val pad = Mixer.padChannel(0)

    @Test
    fun aPadHeardAloneIsStillHeardOnceTheAmbienceIsLetGo() {
        val v = open(kick())
        v.toggleAlone(AloneTarget.ofKey("pad:0")!!)
        idle()
        assertEquals("heard alone: soloed", 1f, sink.last(CHANNEL_SOLO, pad))
        assertEquals("on its own strip", 1f, sink.last(PAD_STRIP, 0))
        v.auditionFx(pad, "cathedral")
        idle()
        assertEquals("the ambience is heard", 1f, sink.last(PAD_STRIP, 0))
        v.auditionFx(pad, null)
        idle()
        assertNotNull("the screen still says « seul »", v.alone.value)
        assertEquals("still soloed", 1f, sink.last(CHANNEL_SOLO, pad))
        assertEquals("but sent back to the drums' bus, which a pad's solo mutes", 1f, sink.last(PAD_STRIP, 0))
    }

    /** Control: not heard alone, the pad goes back to the drums' bus and nothing is soloed. */
    @Test
    fun control_withoutTheListeningThePadGoesBackToTheDrums() {
        val v = open(kick())
        v.auditionFx(pad, "cathedral")
        idle()
        v.auditionFx(pad, null)
        idle()
        assertEquals(0f, sink.last(PAD_STRIP, 0))
        assertTrue(sink.last(CHANNEL_SOLO, pad) != 1f)
    }

    private companion object {
        const val CHANNEL_SOLO = 23
        const val PAD_STRIP = 66
    }
}
