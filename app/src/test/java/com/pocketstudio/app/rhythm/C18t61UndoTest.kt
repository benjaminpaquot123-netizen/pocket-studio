package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot C18T-61: « Ma mélodie » heard at once (C18-rythme-286), knobs undone in a touch or two (C18-rythme-158, C18-rythme-445). */
@RunWith(RobolectricTestRunner::class)
class C18t61UndoTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /** A song whose second track is called [name] and holds two notes; its id. */
    private fun open(name: String): Pair<RhythmViewModel, Int> {
        val p0 = Project().addTrack(name)!!
        val id = p0.tracks.last().id
        val t = p0.track(id)
        val p = p0.withTrack(t.copy(notes = t.notes.copy(notes = listOf(Note(0, 40, 2), Note(8, 43, 2)))))
        val file = "c18-ne-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(file, p.copy(name = file))
        CurrentProject.set(app, file)
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 60_000
        while (vm.project.value.name != file) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
        assertEquals(2, vm.project.value.track(id).notes.notes.size)
        return vm to id
    }

    private fun myMelodyIsMuted(mute: Boolean): Boolean {
        val (vm, id) = open("Lead")
        if (mute) vm.toggleMute(InstrumentTrack.mixerChannel(id))
        assertEquals(mute, vm.project.value.mixer.channels[InstrumentTrack.mixerChannel(id)].mute)
        val mine = vm.simpleMelodyTrack()!!
        assertTrue(mine != id)
        return vm.project.value.mixer.channels[InstrumentTrack.mixerChannel(mine)].mute
    }

    /** The song's melody muted to play one's own: « Ma mélodie » is heard. */
    @Test
    fun myMelodyIsHeardWhenTheSongsMelodyIsMuted() = assertFalse("« Ma mélodie » is born muted", myMelodyIsMuted(true))

    @Test
    fun control_myMelodyIsHeardWhenNothingIsMuted() = assertFalse(myMelodyIsMuted(false))

    // --- A knob whose curve is recorded

    private fun dragged(curve: Boolean): Pair<Float, Float> = turned(curve, listOf(2)).let { (top, back) -> top[0] to back[0] }

    /** The pans of [channels] turned together: where they stand, then after one ↶ (two with their curves). */
    private fun turned(curve: Boolean, channels: List<Int>): Pair<List<Float>, List<Float>> {
        val id = "c18r-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(name = id, tempoBpm = 100.0, drums = DrumPattern().toggle(0, 0)))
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
        vm.togglePlay()
        pass(20)
        if (curve) vm.toggleAutomationRecord()
        pass(800)
        for (pan in listOf(0.1f, 0.2f, 0.3f, 0.4f, 0.5f)) channels.forEach { vm.setChannelPan(it, pan) }
        assertEquals("a curve is made", curve, vm.project.value.automation.isNotEmpty())
        val top = channels.map { vm.project.value.mixer.channels[it].pan }
        vm.undo()
        // Making the curve may be a step of its own.
        if (curve) vm.undo()
        val back = channels.map { vm.project.value.mixer.channels[it].pan }
        vm.stop()
        pass(500)
        return top to back
    }

    @Test
    fun control_aDragIsUndoneInOneTouch() = assertEquals(0.5f to 0f, dragged(curve = false))

    @Test
    fun aDragThatDrawsACurveIsUndoneInTwoTouchesAtMost() = assertEquals(0.5f to 0f, dragged(curve = true))

    @Test
    fun twoKnobsThatDrawTheirCurvesAreUndoneInTwoTouchesAtMost() =
        assertEquals(listOf(0.5f, 0.5f) to listOf(0f, 0f), turned(curve = true, channels = listOf(2, 3)))

    // --- Two knobs turned together

    private fun fresh(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = BenchEngine()
        return RhythmViewModel(app)
    }

    private fun stepsLeft(turn: RhythmViewModel.(Float) -> Unit): Int {
        val vm = fresh()
        val before = vm.session.undoDepth
        repeat(10) { vm.turn(0.1f + it * 0.05f) }
        return vm.session.undoDepth - before
    }

    @Test
    fun twoKnobsOfTheAcidTurnedTogetherAreUndoneInTwoTouchesAtMost() {
        val steps = stepsLeft { setAcidSound(0, it); setAcidSound(1, it) }
        assertTrue("$steps steps to undo", steps <= 2)
    }

    @Test
    fun control_oneKnobIsUndoneInOneTouch() = assertEquals(1, stepsLeft { setAcidSound(0, it) })
}
