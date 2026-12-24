package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.instrumentTracks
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

/** C18T-23: replays of CHERCHE-18. */
@RunWith(RobolectricTestRunner::class)
class C18t23LiveNoteTest {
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
        fun notes(scene: Int) = v.project.value.sceneView(scene).track(id).notes.notes.map { it.start / NoteClip.TICKS_PER_STEP to it.pitch }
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

    /** Two launches while the key is down, the second past its end: the brick of the press still. */
    @Test
    fun aKeyPressedAfterALaunchGoesInTheBrickLaunched() {
        val v = song()
        val id = v.project.value.instrumentTracks.first().id
        v.record()
        v.takeClockForTest = 64
        v.liveLaunchedForTest(LiveSlots.INST + id, 1, 64)
        v.takeClockForTest = 66
        v.liveNoteOn(id, 60, 0.9f)
        v.takeClockForTest = 80
        v.liveLaunchedForTest(LiveSlots.INST + id, 0, 80)
        v.takeClockForTest = 82
        v.liveNoteOff(id, 60)
        fun notes(scene: Int) = v.project.value.sceneView(scene).track(id).notes.notes.map { it.start / NoteClip.TICKS_PER_STEP }
        assertEquals("in A", emptyList<Int>(), notes(0))
        assertEquals("in B, two sixteenths after its launch", listOf(2), notes(1))
    }
}
