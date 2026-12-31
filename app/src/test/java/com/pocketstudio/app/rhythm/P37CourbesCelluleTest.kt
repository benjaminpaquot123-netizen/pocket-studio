package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot P-37, S-88-6: « J'annule pendant qu'une cellule d'une autre partie attend : elle garde ses courbes. » */
@RunWith(RobolectricTestRunner::class)
class P37CourbesCelluleTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The bench engine, and each curve's first point as Engine.cpp keeps it: a curve's target sent (again) wipes both its playing and its waiting points. */
    private class Curves(private val bench: BenchEngine = BenchEngine()) : CommandSink by bench {
        private var staging = false
        val playing = HashMap<Int, Float>()
        val waiting = HashMap<Int, Float>()

        @Synchronized
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            when (type) {
                STAGING -> staging = value > 0f
                CURVE_TARGET -> { playing.remove(a); waiting.remove(a) }
                CURVE_POINT -> if (b == 0) (if (staging) waiting else playing)[a] = value
            }
            bench.post(target, type, value, a, b)
        }
    }

    private val engine = Curves()
    private var vm: RhythmViewModel? = null

    @After
    fun end() {
        vm?.let { if (it.transport.value.playing) it.togglePlay() }
        idle(300)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun flat(x: Float) = List<Float?>(AutomationLane.STEPS) { if (it == 0) x else null }

    /** Parts A and B; the panning of the drums (0.2, then 0.9) and of the first track (0.3, then 0.8), « Par partie ». */
    private fun twoParts(): Project {
        val base = Project()
        val drums = base.drums.toggle(0, 0)
        fun lane(ch: Int, a: Float, b: Float) =
            AutomationLane(AutoTarget(AutoTarget.PAN, ch), mode = AutomationLane.PER_SCENE, sceneValues = mapOf(0 to flat(a), 1 to flat(b)))
        return base.copy(
            drums = drums, scenes = listOf(Scene("A", drums = drums), Scene("B", drums = drums)), song = listOf(SongPart(0), SongPart(1)),
            automation = listOf(lane(0, 0.2f, 0.9f), lane(2, 0.3f, 0.8f), lane(Mixer.MASTER, 0.4f, 0.7f)),
        )
    }

    /** Part A plays and an edit is made in it. */
    private fun playing(): RhythmViewModel {
        NativeEngine.sink = engine
        val id = "p37-cellule-${System.nanoTime()}"
        File(app.filesDir, "projects").deleteRecursively()
        ProjectStore(File(app.filesDir, "projects")).save(id, twoParts())
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app).also { this.vm = it }
        val until = System.currentTimeMillis() + 10_000
        while (vm.project.value.song.size != 2) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            idle(); Thread.sleep(5)
        }
        vm.togglePlay()
        idle(100)
        assertTrue("the music plays", vm.transport.value.playing)
        vm.toggleHit(1, 2)
        return vm
    }

    /** … then the drums' cell of part B waits for its launch line. */
    private fun cellWaiting(): RhythmViewModel {
        val vm = playing()
        vm.launchPad(SongPart.DRUMS, 1)
        assertEquals("the cell waits", 1, vm.liveGrid.value?.slot(LiveSlots.DRUMS)?.pending)
        assertEquals("its curve waits with it", 0.9f, engine.waiting[0])
        return vm
    }

    private fun stillWaits(vm: RhythmViewModel) {
        assertEquals("the cell still waits", 1, vm.liveGrid.value?.slot(LiveSlots.DRUMS)?.pending)
        assertEquals("the waiting cell lost its curve", 0.9f, engine.waiting[0])
        assertEquals("the drums playing keep theirs", 0.2f, engine.playing[0])
        assertEquals("the first track, that nobody launched, keeps its own", 0.3f, engine.playing[1])
        assertEquals("nothing waits for the first track", null, engine.waiting[1])
        assertEquals("nor for the master", null, engine.waiting[2])
    }

    @Test
    fun undoingWhileACellWaitsLeavesItsCurves() {
        val vm = cellWaiting()
        vm.undo()
        stillWaits(vm)
    }

    /** Any edit that sends the curves again: a curve added on another track. */
    @Test
    fun aCurveAddedWhileACellWaitsLeavesItsCurves() {
        val vm = cellWaiting()
        vm.addAutomation(AutoTarget(AutoTarget.PAN, 1))
        stillWaits(vm)
    }

    /** The whole row of part B waits: the master's curve comes with it, as well as every track's. */
    @Test
    fun undoingWhileARowWaitsLeavesTheMastersCurveToo() {
        val vm = playing()
        vm.launchRow(1)
        assertEquals("the row waits", 1, vm.liveGrid.value?.pendingRow)
        assertEquals("the curves wait with it", mapOf(0 to 0.9f, 1 to 0.8f, 2 to 0.7f), engine.waiting.toMap())
        vm.undo()
        assertEquals("the row still waits", 1, vm.liveGrid.value?.pendingRow)
        assertEquals("the waiting row lost curves", mapOf(0 to 0.9f, 1 to 0.8f, 2 to 0.7f), engine.waiting.toMap())
        assertEquals("the master playing keeps its own", 0.4f, engine.playing[2])
    }

    private companion object {
        const val STAGING = 39
        const val CURVE_TARGET = 37
        const val CURVE_POINT = 38
    }
}
