package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18-remix-103: « Si le bouton que je tourne ne peut pas être gardé, l'appli me dit pourquoi. » M-06-4: « Dans une partie de 12 mesures, la courbe que j'enregistre rejoue au même endroit que mon geste. » */
@RunWith(RobolectricTestRunner::class)
class P25GesteDitTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun open(p: Project): RhythmViewModel {
        val id = "p25-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 40_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
        vm.engineStarted()
        return vm
    }

    /** The engine at [at], its step in the drums' loop of [loop] steps. */
    private class At(private val at: Int, private val loop: Int, private val inSong: Boolean, base: com.pocketstudio.engine.CommandSink = BenchEngine()) :
        com.pocketstudio.engine.CommandSink by base {
        override fun transportStep() = at
        override fun songStep() = if (inSong) at else -1
        override fun absoluteStep() = at
        override fun currentStep() = at % loop
        override fun slotStates(out: IntArray) {
            for (k in 0 until out.size / 3) {
                out[k * 3] = NativeEngine.ROW_TAG
                out[k * 3 + 1] = NativeEngine.NO_LAUNCH
                out[k * 3 + 2] = 0
            }
        }
    }

    /** ● on the curves while [steps] of drums (and a clip of [clip] steps) play, heard at [at]. */
    private fun armed(at: Int, steps: Int, clip: Int = 16, song: Boolean = false, more: (Project) -> Project = { it }): RhythmViewModel {
        NativeEngine.sink = At(at, steps, song)
        val vm = RhythmViewModel(app)
        vm.session.edit { p ->
            more(p.copy(drums = DrumPattern(steps = steps).toggle(0, 0), synthNotes = NoteClip(steps = clip, notes = listOf(Note(0, 24, 60))), song = if (song) listOf(SongPart(0)) else emptyList()))
        }
        vm._transport.value = vm._transport.value.copy(playing = true)
        if (song) vm._sessionUi.value = vm._sessionUi.value.copy(songIndex = 0)
        vm.toggleAutomationRecord()
        vm.dismissNotice()
        return vm
    }

    private fun points(vm: RhythmViewModel) = vm.project.value.automation.flatMap { l -> l.values.indices.filter { l.values[it] != null } }

    /** All the curves are taken: said. */
    @Test
    fun aKnobTurnedWithEveryCurveTakenIsSaid() {
        val full = (0 until AutomationLane.MAX_LANES).map { AutomationLane(AutoTarget(AutoTarget.SEND, it / 2, 0, it % 2)) }
        val vm = armed(4, 16) { it.copy(automation = full) }
        assertEquals("witness", AutomationLane.MAX_LANES, vm.project.value.automation.size)
        vm.setChannelPan(1, 0.4f)
        assertEquals(tr("%d réglages bougent déjà : retires-en un dans Mix pour en automatiser un autre.", AutomationLane.MAX_LANES), vm.notice.value)
    }

    /** Past the 128 steps a curve holds, in a longer drum loop: nothing is kept, and it is said. */
    @Test
    fun aKnobTurnedPastTheCurvesEndIsSaid() {
        val vm = armed(140, 192)
        vm.setChannelPan(1, 0.4f)
        assertEquals("witness: nothing kept", emptyList<Int>(), points(vm))
        assertNotNull("nothing said", vm.notice.value)
    }

    @Test
    fun control_aKnobTurnedInsideTheCurveIsKeptWithoutAWord() {
        val vm = armed(100, 192)
        vm.setChannelPan(1, 0.4f)
        assertEquals(listOf(100), points(vm))
        assertNull(vm.notice.value)
    }

    /** M-06-4: a part of 12 bars looped alone, its drums one bar: never written eight bars too early. */
    @Test
    fun aGestureInBarNineIsNotWrittenInBarOne() {
        val vm = armed(140, 16, clip = 192)
        assertEquals("witness: 12 bars", 192, vm.project.value.sceneSteps(0))
        vm.setChannelPan(1, 0.4f)
        assertEquals("written elsewhere than the gesture", emptyList<Int>(), points(vm))
        assertNotNull("nothing said", vm.notice.value)
    }

    /** M-06-4: the song playing that part: the curve replays at the gesture's own place. */
    @Test
    fun aGestureInBarNineOfASongIsReplayedThere() {
        val vm = armed(140, 16, clip = 192, song = true)
        vm.setChannelPan(1, 0.4f)
        val lane = vm.project.value.automation.single()
        assertEquals(AutomationLane.SONG, lane.mode)
        assertEquals("a pan of 0.4 on a curve of 0 to 1", 0.7f, lane.songValues.getOrNull(140 / (if (lane.songPerBeat) 4 else 16)) ?: -9f, 1e-6f)
    }
}
