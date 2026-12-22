package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.cellHasContent
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone live: a key held while the brick changes, a cell emptied while its brick waits, the clock of ●. */
@RunWith(RobolectricTestRunner::class)
class Cherche18LiveNoteTenueTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private var vm: RhythmViewModel? = null

    @Before
    fun fresh() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    @After
    fun stop() {
        vm?.stop()
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    private fun song(): RhythmViewModel = RhythmViewModel(app).also { v ->
        vm = v
        v.toggleHit(0, 0)
        v.duplicateScene()
        v.selectScene(0)
    }

    private fun RhythmViewModel.record(from: Int = 16) {
        togglePlay()
        takeClockForTest = 5
        togglePerformance()
        takeClockForTest = from
        tickPerformance()
        assertTrue("recording: ${take.value}", take.value is TakeUi.Recording)
    }

    /** What track [id] holds in each of the two bricks after a key held from step 60 to 66, brick B launched at 64 or not. */
    private fun held(launch: Boolean): Pair<List<Pair<Int, Int>>, List<Pair<Int, Int>>> {
        val v = song()
        val id = v.project.value.instrumentTracks.first().id
        v.record()
        v.takeClockForTest = 60
        v.liveNoteOn(id, 60, 0.9f)
        if (launch) {
            v.takeClockForTest = 64
            v.liveLaunchedForTest(LiveSlots.INST + id, 1, 64)
        }
        v.takeClockForTest = 66
        v.liveNoteOff(id, 60)
        fun notes(scene: Int) = v.project.value.sceneView(scene).track(id).notes.notes.map { it.start / 6 to it.pitch }
        return notes(0) to notes(1)
    }

    /** Witness: the brick unchanged, the note goes where it was played. */
    @Test
    fun aKeyHeldGoesInItsBrick() = held(launch = false).let { (a, b) ->
        assertEquals("in A", 1, a.size)
        assertEquals("in B", 0, b.size)
    }

    /** The key pressed in brick A and let go in brick B: the note stays in A. */
    @Test
    fun aKeyHeldOverALaunchStaysInItsBrick() {
        val (a, b) = held(launch = true)
        assertEquals("notes in A $a, in B $b", 1 to 0, a.size to b.size)
    }

    private class Heard : CommandSink by com.pocketstudio.app.human.BenchEngine() {
        val posts = ArrayList<List<Any>>()
        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { posts += listOf(type, value, a, b) }
        override fun transportStep(): Int = 5
        override fun transportPosition(): Double = 5.0
        /** The velocity of the kick on the second beat in what plays once the waiting part went live. */
        @Synchronized fun kickAfterLaunch(): Float {
            var staging = false
            var waiting = -1f
            var live = -1f
            for ((type, value, a, b) in posts) when (type) {
                39 -> staging = value as Float > 0.5f
                10 -> if (a == 0 && (b as Int) and 0xFFFF == 4) if (staging) waiting = value as Float else live = value as Float
                -1 -> live = waiting
            }
            return live
        }
        @Synchronized fun line() { posts += listOf(-1, 0f, 0, 0) }
    }

    /**
     * Brick B launched and waiting for its line, the whole row or its drums' pad alone ([row]); its drums
     * emptied meanwhile ([late] true), before (false) or never (null): the kick heard after the line.
     */
    private fun kick(late: Boolean?, row: Boolean): Float {
        val ears = Heard()
        NativeEngine.sink = ears
        val v = song()
        v.togglePlay()
        v.takeClockForTest = 5
        ears.posts.clear()
        if (late == false) v.clearCell(SongPart.DRUMS, 1)
        if (row) v.launchRow(1) else v.launchPad(SongPart.DRUMS, 1)
        assertTrue("the drums wait", v.liveGrid.value?.slot(LiveSlots.DRUMS)?.pending == 1)
        if (late == true) v.clearCell(SongPart.DRUMS, 1)
        assertEquals("B has drums", late == null, v.project.value.cellHasContent(SongPart.DRUMS, 1))
        ears.line()
        for (slot in 0 until LiveSlots.COUNT) if (row || slot == LiveSlots.DRUMS) v.liveLaunchedForTest(slot, 1, 16)
        assertEquals("the drums play B", 1, v.liveGrid.value?.slot(LiveSlots.DRUMS)?.playing)
        return ears.kickAfterLaunch()
    }

    /** Witness: B with its drums is heard. */
    @Test
    fun aCellLaunchedIsHeard() {
        assertTrue(kick(late = null, row = false) > 0f)
    }

    /** Witness: emptied before the launch, B plays no kick. */
    @Test
    fun aCellEmptiedBeforeTheLaunchIsSilent() = assertEquals(0f, kick(late = false, row = false), 0f)

    /** Witness: a whole row launched gets the change. */
    @Test
    fun aCellEmptiedWhileItsRowWaitsIsSilent() = assertEquals("the kick of an emptied cell", 0f, kick(late = true, row = true), 0f)

    @Test
    fun aCellEmptiedWhileItWaitsIsSilent() = assertEquals("the kick of an emptied cell", 0f, kick(late = true, row = false), 0f)

    /** The kick heard after the line, brick B's drums (no kick) replaced by A's (with it) once waiting ([late]) or before. */
    private fun kickCopied(late: Boolean): Float {
        val ears = Heard()
        NativeEngine.sink = ears
        val v = song()
        v.clearCell(SongPart.DRUMS, 1)
        v.selectScene(1)
        v.toggleHit(1, 6)
        v.selectScene(0)
        v.togglePlay()
        v.takeClockForTest = 5
        ears.posts.clear()
        fun copy() = assertTrue("copied", v.copyCell(SongPart.DRUMS, 0, SongPart.DRUMS, 1))
        if (!late) copy()
        v.launchPad(SongPart.DRUMS, 1)
        assertEquals("the drums wait", 1, v.liveGrid.value?.slot(LiveSlots.DRUMS)?.pending)
        if (late) copy()
        assertTrue("B shows the kick", v.project.value.sceneView(1).drums.lanes[0].hits[4] != null)
        ears.line()
        v.liveLaunchedForTest(LiveSlots.DRUMS, 1, 16)
        return ears.kickAfterLaunch()
    }

    /** Witness: filled before the launch, it is heard. */
    @Test
    fun aCellFilledBeforeTheLaunchIsHeard() = assertTrue(kickCopied(late = false) > 0f)

    /** Filled while it waits: what the cell shows is what starts. */
    @Test
    fun aCellFilledWhileItWaitsPlaysWhatItShows() = assertTrue("the kick copied into B is not heard", kickCopied(late = true) > 0f)

    /** One minute recorded at 120 BPM, then the tempo goes up: the clock does not go back. */
    @Test
    fun theClockOfTheTakeDoesNotGoBackWithTheTempo() {
        val v = song()
        v.session.edit { it.copy(tempoBpm = 120.0) }
        v.record()
        v.takeClockForTest = 16 + 480
        v.tickPerformance()
        val before = (v.take.value as TakeUi.Recording).seconds
        assertEquals("a minute recorded", 60, before)
        v.nudgeTempo(60)
        v.tickPerformance()
        val after = (v.take.value as TakeUi.Recording).seconds
        assertTrue("the clock went from $before s to $after s", after >= before)
    }
}
