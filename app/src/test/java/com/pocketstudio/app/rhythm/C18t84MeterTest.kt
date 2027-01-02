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
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-84: a pad shown with its meter in the Mix, an ambience tried on it. */
@RunWith(RobolectricTestRunner::class)
class C18t84MeterTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Post(val type: Int, val value: Float, val a: Int, val b: Int)

    private class Sink : CommandSink {
        val posts = ArrayList<Post>()
        private var next = 1L
        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { if (target == 0L) posts += Post(type, value, a, b) }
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
        /** The room of the first pad (its fourth quick control), as last told. */
        @Synchronized fun space() = posts.lastOrNull { it.type == MACRO && it.a == Mixer.padChannel(0) && it.b == 3 }?.value
        /** Every insert slot of strip [ch] told to hold nothing. */
        @Synchronized fun emptied(ch: Int) =
            (0 until NativeEngine.INSERTS).all { slot -> posts.lastOrNull { it.type == INSERT_TYPE && it.a == ch * NativeEngine.INSERTS + slot }?.b == 0 }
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
        val id = "c18-meter-${System.nanoTime()}"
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

    private val pad = Mixer.padChannel(0)

    /** The Mix shows the pads' meters: each pad on its own strip while it does. */
    @Test
    fun theMeterStillMovesOnceTheAmbienceIsLetGo() {
        val v = open(kick())
        v.togglePlay()
        idle()
        assertTrue("the song plays", v.transport.value.playing)
        v.meterPads(setOf(0))
        idle()
        assertEquals("measured on its own strip", 1f, sink.last(PAD_STRIP, 0))
        v.auditionFx(pad, "cathedral")
        idle()
        assertEquals("the ambience is heard", 1f, sink.last(PAD_STRIP, 0))
        v.auditionFx(pad, null)
        idle()
        assertEquals("sent back to the drums' bus: its meter is dead", 1f, sink.last(PAD_STRIP, 0))
    }

    /** Its strip stays for the meter: the ambience must leave it, not go on ringing. */
    @Test
    fun theAmbienceLeavesThePadWhoseMeterShows() {
        val v = open(kick())
        v.togglePlay()
        idle()
        v.meterPads(setOf(0))
        idle()
        sink.clear()
        v.auditionFx(pad, "cathedral")
        idle()
        assertTrue("the ambience is in the strip", sink.space()!! > 0.9f)
        sink.clear()
        v.auditionFx(pad, null)
        idle()
        assertEquals("the ambience still rings on the pad", 0f, sink.space())
        assertTrue("its equalizer is still in the strip", sink.emptied(pad))
    }

    /** Control: no meter shown, the pad goes back to the drums. */
    @Test
    fun control_withoutAMeterThePadGoesBack() {
        val v = open(kick())
        v.togglePlay()
        idle()
        assertTrue("the song plays", v.transport.value.playing)
        v.auditionFx(pad, "cathedral")
        idle()
        v.auditionFx(pad, null)
        idle()
        assertEquals(0f, sink.last(PAD_STRIP, 0))
    }

    private companion object {
        const val INSERT_TYPE = 33
        const val PAD_STRIP = 66
        const val MACRO = 63
    }
}
