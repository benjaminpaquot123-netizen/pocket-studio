package com.pocketstudio.app.record

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.recordPad
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.switchScene
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast
import java.io.File
import java.time.Duration

/** C18T-35: what a take of the keys or the pads says (V1-027, V1-097) and the part it shows (C18-remix-41). */
@RunWith(RobolectricTestRunner::class)
class C18t35PriseDiteTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun end() {
        NativeEngine.sink = null
    }

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        ShadowToast.reset()
        return RhythmViewModel(app).also { it.playingForTest = true }
    }

    private fun RhythmViewModel.chord(at: Double) {
        recordPositionForTest = at
        listOf(60, 64, 67).forEach { synthNoteOn(it, 0.8f) }
        recordPositionForTest = at + 1.0
        listOf(60, 64, 67).forEach { synthNoteOff(it) }
    }

    private fun RhythmViewModel.notes() = project.value.synthNotes.notes.map { it.pitch }.sorted()

    /** V1-027: a chord played in the count-in is not written, and a message says so, once. */
    @Test
    fun aChordPlayedInTheCountInIsSaidNotKept() {
        val vm = vm()
        vm.recordTake(TakeSource.KEYS)
        vm.chord(-8.0)
        vm.chord(-4.0)
        assertEquals(emptyList<Int>(), vm.notes())
        assertEquals(listOf(tr("La prise commence après le décompte.")), listOfNotNull(ShadowToast.getTextOfLatestToast()))
        assertEquals("said once", 1, ShadowToast.shownToastCount())
    }

    /** The same on the pads. */
    @Test
    fun aHitPlayedInTheCountInIsSaidNotKept() {
        val vm = vm()
        vm.recordTake(TakeSource.PADS)
        vm.recordPositionForTest = -6.0
        vm.recordPad(0, 0.9f)
        assertEquals(tr("La prise commence après le décompte."), ShadowToast.getTextOfLatestToast())
    }

    /** Control: a chord on the « 1 » is written, nothing is said. */
    @Test
    fun controlAChordOfTheTakeSaysNothing() {
        val vm = vm()
        vm.recordTake(TakeSource.KEYS)
        vm.chord(0.0)
        assertEquals(listOf(60, 64, 67), vm.notes())
        assertEquals(0, ShadowToast.shownToastCount())
    }

    private fun RhythmViewModel.touchKeep(source: TakeSource) = recordBarActions(this, source).keep()

    /** V1-097: « Garder » says the melody is kept, and on which track. */
    @Test
    fun keepSaysTheTrackOfTheMelody() {
        val vm = vm()
        val name = DefaultNames.shown(vm.project.value.instrumentTracks.first { it.id == vm.selectedTrack.value }.name)
        vm.recordTake(TakeSource.KEYS)
        vm.chord(0.0)
        vm.recordTake(TakeSource.KEYS)
        assertEquals(TakePhase.DONE, vm.noteTake.value!!.phase)
        vm.touchKeep(TakeSource.KEYS)
        assertEquals(null, vm.noteTake.value)
        assertEquals(tr("Ta prise est gardée sur la piste « %s ».", name), ShadowToast.getTextOfLatestToast())
        assertEquals(listOf(60, 64, 67), vm.notes())
    }

    /** Control: a new take keeps the one before by itself: nothing is said, nobody touched « Garder ». */
    @Test
    fun controlANewTakeSaysNothingOfTheOneBefore() {
        val vm = vm()
        vm.recordTake(TakeSource.KEYS)
        vm.chord(0.0)
        vm.recordTake(TakeSource.KEYS)
        vm.recordTake(TakeSource.KEYS)
        assertEquals(0, ShadowToast.shownToastCount())
    }

    private fun idle(ms: Long = 20) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /** The song plays its second part, the first one is shown; each has its kick. */
    private fun secondPartHeardFirstPartShown(): RhythmViewModel {
        NativeEngine.sink = BenchEngine()
        val two = Project().let { it.copy(drums = it.drums.toggle(0, 0)) }.switchScene(1)
            .let { it.copy(drums = it.drums.toggle(0, 4)) }.switchScene(0).copy(song = listOf(SongPart(0), SongPart(1)))
        val id = "c18t35-${System.nanoTime()}"
        File(app.filesDir, "projects").deleteRecursively()
        ProjectStore(File(app.filesDir, "projects")).save(id, two)
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 10_000
        while (vm.project.value.song.size != 2 && System.currentTimeMillis() < until) { idle(); Thread.sleep(5) }
        vm.playSongPart(1)
        while (!vm.transport.value.playing && System.currentTimeMillis() < until) { idle(); Thread.sleep(5) }
        idle(100)
        vm.showSceneToEdit(0)
        idle(100)
        assertEquals("the first part is shown", 0, vm.project.value.scene)
        assertEquals("the second one plays", 1, vm.sessionUi.value.songIndex)
        return vm
    }

    /** The part the take's hit went to is shown, or armed to be at the next bar line. */
    private fun takeOfAHitAt(step: Int): RhythmViewModel {
        val vm = secondPartHeardFirstPartShown()
        vm.recordTake(TakeSource.PADS)
        vm.recordPositionForTest = step.toDouble()
        vm.recordPad(0, 0.3f)
        assertTrue("written in the part heard", step in vm.project.value.sceneView(1).drums.lanes[0].hits)
        vm.recordTake(TakeSource.PADS)
        assertEquals(1, vm.noteTake.value?.hits)
        return vm
    }

    private fun RhythmViewModel.goesTo() = sessionUi.value.queued.takeIf { it >= 0 } ?: project.value.scene

    /** C18-remix-41: a take made only of hits already there, in the part heard: that part is shown with its card. */
    @Test
    fun aTakeOfHitsPlayedAgainShowsItsPart() = assertEquals(1, takeOfAHitAt(4).goesTo())

    /** Control: a new hit shows it already. */
    @Test
    fun controlATakeOfANewHitShowsItsPart() = assertEquals(1, takeOfAHitAt(6).goesTo())
}
