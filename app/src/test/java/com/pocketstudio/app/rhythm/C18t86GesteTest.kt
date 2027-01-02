package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-86: a volume recorded in the middle of the song leaves the bars before it as heard. */
@RunWith(RobolectricTestRunner::class)
class C18t86GesteTest {
    @get:Rule
    val pristine = BenchPristineRule()
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun recorded(drawn: (Project) -> Project = { it }, moves: List<Pair<Long, Float>> = listOf(0L to 0.3f), undoneFirst: Boolean = false): Pair<Float, List<Float>> {
        NativeEngine.sink = BenchEngine()
        val id = "geste-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, drawn(Project(name = id, song = List(4) { SongPart(0) }, tempoBpm = 100.0)))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 10_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            pass(20); Thread.sleep(5)
        }
        vm.engineStarted()
        val heard = vm.project.value.mixer.channels[0].volume
        vm.toggleSong()
        pass(20)
        vm.toggleAutomationRecord()
        pass(3_000)  // the song's second bar
        if (undoneFirst) {
            vm.setChannelVolume(0, 0.5f)
            while (vm.project.value.mixer.channels[0].volume != heard) vm.undo()  // its curve, then its volume
        }
        moves.forEach { (wait, v) -> pass(wait); vm.setChannelVolume(0, v) }
        return heard to vm.project.value.automation.single().songCurve(4)
    }

    @Test
    fun control_theBarOfTheGestureTakesIt() = assertEquals(0.3f, recorded().second[1], 0.001f)

    @Test
    fun theBarBeforeTheGestureKeepsItsVolume() {
        val (heard, curve) = recorded()
        assertEquals("bar 1, before the gesture: $curve", heard, curve[0], 0.001f)
    }

    /** A curve drawn before: what it said up to the gesture stays, held until the bar of the gesture. */
    @Test
    fun aCurveDrawnBeforeHoldsUntilTheGesture() {
        val volume = com.pocketstudio.model.AutomationLane(com.pocketstudio.model.AutoTarget(com.pocketstudio.model.AutoTarget.VOLUME, 0), mode = com.pocketstudio.model.AutomationLane.SONG, songValues = listOf(0.9f))
        val curve = recorded({ it.copy(automation = listOf(volume)) }, listOf(2_400L to 0.3f)).second  // the third bar
        assertEquals("$curve", listOf(0.9f, 0.9f, 0.3f, 0.3f), curve)
    }

    /** Two gestures: the bar between them keeps the value of the first. */
    @Test
    fun theSecondGestureLeavesTheFirstOnesValueUntilItself() {
        val (heard, curve) = recorded(moves = listOf(0L to 0.3f, 4_800L to 0.7f))  // the second bar, then the fourth
        assertEquals("$curve", listOf(heard, 0.3f, 0.3f, 0.7f), curve)
    }

    /** The first gesture taken back, a new one at once: it is a gesture of its own, not the end of the one undone. */
    @Test
    fun aGestureRightAfterOneUndoneKeepsTheStartToo() {
        val (heard, curve) = recorded(undoneFirst = true)
        assertEquals("$curve", heard, curve[0], 0.001f)
        assertEquals("$curve", 0.3f, curve[1], 0.001f)
    }
}
