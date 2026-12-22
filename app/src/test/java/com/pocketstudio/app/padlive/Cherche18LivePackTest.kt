package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.withBeatsPerBar
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLiveSet
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone live: a style's pack in a three-beat song, and « Annuler » offered after a pack that failed. */
@RunWith(RobolectricTestRunner::class)
class Cherche18LivePackTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private var last: RhythmViewModel? = null

    /** In the engine's place: renders as many frames as asked, keeps each sound's real length. */
    private class Sink : CommandSink {
        private val lengths = ArrayList<Long>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long {
            lengths += (data.size / channels).toLong()
            return lengths.size.toLong()
        }
        @Synchronized override fun sampleFrames(handle: Long): Long = lengths[handle.toInt() - 1]
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = 1L
        override fun exportCreatePreview(): Long = 1L
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray =
            FloatArray(((frames + tailFrames) * 2).toInt()) { 0.1f * kotlin.math.sin(it * 0.05f) }
        override fun exportDestroy(target: Long) = Unit
    }

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Sink()
    }

    @After
    fun quiet() {
        last?.stop()
        ClosingSaves.awaitIdleBlocking(15_000)
        shadowOf(Looper.getMainLooper()).idle()
        NativeEngine.sink = null
    }

    private fun vm() = RhythmViewModel(app).also { it.livePadsSoundingForTest = emptySet(); last = it }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    /** The loops « Techno » puts on the page in a song of [beats] beats a bar, in beats. */
    private fun loops(beats: Int): List<Int> {
        val vm = vm()
        vm.session.edit { it.copy(live = LivePads(), padLive = PadLiveSet(home = true)).withBeatsPerBar(beats) }
        assertEquals(beats, vm.project.value.beatsPerBar)
        vm.padLive.loadPack("techno") { emptyMap() }
        waitFor("the pack") { vm.padLive.busy.value == null && (0..15).any { vm.project.value.live.at(it) != null } }
        return (0..7).mapNotNull { vm.project.value.live.at(it) }.filter { !it.oneShot }.map { it.beats }
    }

    /** A song in three beats: a pack's loops last whole bars of it, else each turn starts on another beat. */
    @Test
    fun aPacksLoopsLastWholeBarsInThreeBeats() {
        val made = loops(3)
        assertTrue("loops: $made", made.isNotEmpty() && made.all { it % 3 == 0 })
    }

    /** Witness: the same in four beats. */
    @Test
    fun aPacksLoopsLastWholeBarsInFourBeats() {
        val made = loops(4)
        assertTrue("loops: $made", made.isNotEmpty() && made.all { it % 4 == 0 })
    }

    /** A pack that fails while a pad is set by hand: nothing says « Pads du pack ». */
    @Test
    fun aFailedPackIsNotOfferedBack() {
        val before = LivePads().withAt(0, LiveClip("a.wav", "A", 4))
        val undo = PackUndo()
        undo.chose("techno", before)
        undo.follow(busy = true, pads = before, canUndo = true, tempoBpm = 120.0)
        val byHand = before.withAt(1, LiveClip("b.wav", "B", 4))
        undo.follow(busy = true, pads = byHand, canUndo = true, tempoBpm = 120.0)
        undo.follow(busy = false, pads = byHand, canUndo = true, tempoBpm = 120.0)
        assertEquals("the pack brought nothing", null, undo.offered?.first)
    }
}
