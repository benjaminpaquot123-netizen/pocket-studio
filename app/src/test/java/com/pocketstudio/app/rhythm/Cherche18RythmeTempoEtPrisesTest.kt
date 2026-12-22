package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.allScenes
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.PI
import kotlin.math.sin

/** CHERCHE-18, zone « rythme »: the tempo and the loops of Pad Live, and ● takes across the parts of a song. Red on the frozen code, the controls green. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeTempoEtPrisesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The bench engine, which counts what each live pad is sent. */
    private class Sink(private val bench: BenchEngine = BenchEngine()) : CommandSink by bench {
        val clips = ArrayList<Int>()
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (target == 0L && kind == CommandSink.Install.LiveClip) synchronized(clips) { clips += index and 0xFF }
            bench.install(target, kind, index, sample)
        }
    }

    @After
    fun tearDown() {
        idle(300)
        NativeEngine.sink = null
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long = 20) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) { check(System.currentTimeMillis() < end) { what }; idle(); Thread.sleep(5) }
    }

    /** A loop of 8 beats at 113 BPM on live pad [pad], then the tempo at 140: is that pad sent again? */
    private fun loopSentAgain(pad: Int): Boolean {
        val sink = Sink().also { NativeEngine.sink = it }
        val id = "c18-tempo-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(name = "Essai", tempoBpm = 120.0).sanitized())
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val seconds = 8 * 60.0 / 113
        val pcm = Pcm(FloatArray((seconds * 48_000).toInt() * 2) { i -> (0.3 * sin(2 * PI * 220 * (i / 2) / 48_000.0)).toFloat() }, 2, 48_000)
        assertTrue(vm.placeOnLivePad(pad, pcm, "Boucle", known = 113.0))
        until("the loop never reached its pad") { vm.project.value.live.at(pad) != null && vm.sampleTask.value == SampleTask.Idle }
        repeat(40) { idle(); Thread.sleep(10) }  // its copies at the tempo are made
        assertTrue(vm.project.value.live.at(pad)!!.follows)
        synchronized(sink.clips) { sink.clips.clear() }
        vm.setTempo(140.0)
        repeat(60) { idle(); Thread.sleep(10) }
        assertEquals(140.0, vm.project.value.tempoBpm, 0.0)
        return synchronized(sink.clips) { pad in sink.clips }
    }

    @Test
    fun aNewTempoReachesTheLoopsOfPageB() = assertTrue("the loop of B1 keeps the old tempo", loopSentAgain(16))

    @Test
    fun control_aNewTempoReachesTheLoopsOfPageA() = assertTrue(loopSentAgain(0))

    /** Scenes A and B of one bar, the song A B, playing. */
    private fun song(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0); vm.duplicateScene(); vm.toggleHit(0, 4)
        vm.selectScene(0)
        listOf(0, 1).forEach(vm::addSongPart)
        vm.playingForTest = true
        return vm
    }

    private fun onRow(step: Int = 0) = IntArray(LiveSlots.COUNT * 3) { i -> when (i % 3) { 0 -> LiveSlots.ROW_TAG; 1 -> LiveSlots.NO_LAUNCH; else -> step } }

    /** The steps of the melody's loop in A and in B, after ● Clavier while part [heard] plays and A is shown. */
    private fun loopsAfterTake(heard: Int): List<Int> {
        val vm = song()
        vm.setFollowSong(false)
        vm.songPartSwappedForTest(heard, onRow(16 * heard)); idle()
        assertEquals(0, vm.project.value.scene)
        vm.recordTake(TakeSource.KEYS)
        return vm.project.value.allScenes.map { it.synthNotes.steps }
    }

    @Test
    fun aKeysTakeMakesRoomInThePartHeard() = assertEquals(listOf(16, 64), loopsAfterTake(1))

    @Test
    fun control_aKeysTakeMakesRoomInThePartShownWhenItIsHeard() = assertEquals(listOf(64, 16), loopsAfterTake(0))

    /** A hit a third of a step before the end of A, B coming next. */
    @Test
    fun aHitJustAheadOfTheNextPartGoesToItsFirstStep() {
        val vm = song()
        vm.toggleRecord()
        vm.songPartSwappedForTest(0, onRow())
        val lane = (0 until 16).first { l -> vm.project.value.allScenes.all { it.drums.lanes[l].hits.isEmpty() } }
        vm.recordPositionForTest = 15.7
        vm.hitPad(lane)
        assertEquals("A then B", listOf(emptySet<Int>(), setOf(0)), vm.project.value.allScenes.map { it.drums.lanes[lane].hits.keys.toSet() })
    }
}
