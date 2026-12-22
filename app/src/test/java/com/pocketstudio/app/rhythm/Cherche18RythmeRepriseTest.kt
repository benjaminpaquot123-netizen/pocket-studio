package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, « rythme »: the take's card (« Remettre en rythme », « Refaire »), frozen tracks, curves drawn live. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeRepriseTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun vm(prepare: (Project) -> Project = { it }): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true; it.session.edit { p -> prepare(p) } }
    }

    private fun RhythmViewModel.at(step: Double) { recordPositionForTest = step; playedClockForTest = step }

    /** A take of one note on the track shown. */
    private fun RhythmViewModel.take(pitch: Int, from: Double) {
        recordTake(TakeSource.KEYS)
        at(from); synthNoteOn(pitch, 0.8f)
        at(from + 1.0); synthNoteOff(pitch)
        recordTake(TakeSource.KEYS)
    }

    private fun notes(vm: RhythmViewModel, track: Int) = vm.project.value.track(track).notes.notes

    // The bass and its Sub.

    private fun withSub(): RhythmViewModel = vm { p ->
        val bass = NoteClip(64, listOf(Note(0, 24, 36)))
        val q = p.copy(synthNotes = bass).addTrack(StarterWizard.SUB_TRACK)!!
        val sub = q.instrumentTracks.last()
        q.withTrack(sub.copy(notes = bass.copy(notes = StarterWizard.subNotes(bass.notes)))).sanitized()
    }

    private fun assertSubFollows(vm: RhythmViewModel) {
        val sub = vm.project.value.instrumentTracks.first { it.name == StarterWizard.SUB_TRACK }.id
        assertEquals("the Sub plays the bass", StarterWizard.subNotes(notes(vm, 0)).map { it.start to it.pitch }, notes(vm, sub).map { it.start to it.pitch })
    }

    @Test
    fun control_theSubFollowsATakeOnTheBass() {
        val vm = withSub()
        vm.take(40, 5.3)
        assertEquals(2, notes(vm, 0).size)
        assertSubFollows(vm)
    }

    @Test
    fun theSubFollowsATakePutInTime() {
        val vm = withSub()
        vm.take(40, 5.3)
        val before = notes(vm, 0)
        vm.takeInTime(1f)
        assertTrue("put in time", notes(vm, 0) != before)
        assertSubFollows(vm)
    }

    @Test
    fun theSubFollowsATakeDoneAgain() {
        val vm = withSub()
        vm.take(40, 5.3)
        vm.redoTake()
        assertEquals("the take is gone", listOf(36), notes(vm, 0).map { it.pitch })
        assertSubFollows(vm)
    }

    // « Refaire » from another track.

    private fun redone(away: Boolean): Pair<List<Int>, List<Int>> {
        val vm = vm { p -> p.addTrack("Deux", 0)!! }
        val second = vm.project.value.instrumentTracks.last().id
        vm.selectTrack(0)
        vm.take(60, 2.0)
        if (away) vm.selectTrack(second)
        assertNotNull("the card is still shown", vm.noteTake.value)
        vm.redoTake()
        vm.at(4.0); vm.synthNoteOn(67, 0.8f)
        vm.at(5.0); vm.synthNoteOff(67)
        vm.recordTake(TakeSource.KEYS)
        return notes(vm, 0).map { it.pitch } to notes(vm, second).map { it.pitch }
    }

    @Test
    fun control_aTakeDoneAgainIsOnItsTrack() = assertEquals(listOf(67) to emptyList<Int>(), redone(away = false))

    @Test
    fun aTakeDoneAgainFromAnotherTrackIsOnItsOwnTrack() = assertEquals(listOf(67) to emptyList<Int>(), redone(away = true))

    // A frozen track.

    private fun takenOn(ice: Boolean): RhythmViewModel = vm { p ->
        val clip = NoteClip(64, listOf(Note(0, 24, 60)))
        val q = p.copy(synthNotes = clip, scenes = listOf(Scene("A", synthNotes = clip)), scene = 0, song = listOf(SongPart(0))).sanitized()
        if (ice) Freeze.frozen(q, 0, "a.wav", 2.0, "Synthé")!! else q
    }.also { it.selectTrack(0); it.take(72, 5.0) }

    @Test
    fun control_aTakeIsWrittenOnAnOrdinaryTrack() = assertEquals(listOf(60, 72), notes(takenOn(ice = false), 0).map { it.pitch })

    @Test
    fun aTakeOnAFrozenTrackIsRefusedOutLoud() {
        val vm = takenOn(ice = true)
        assertEquals("still frozen", setOf(0), Freeze.frozenIds(vm.project.value))
        assertEquals("refused, said: ${vm.notice.value}", listOf(60), notes(vm, 0).map { it.pitch })
    }

    // A curve drawn live with a slider.

    private fun dragged(curve: Boolean): Pair<Float, Float> {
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
        for (pan in listOf(0.1f, 0.2f, 0.3f, 0.4f, 0.5f)) vm.setChannelPan(2, pan)
        assertEquals("a curve is made", curve, vm.project.value.automation.isNotEmpty())
        val top = vm.project.value.mixer.channels[2].pan
        vm.undo()
        // Making the curve may be a step of its own.
        if (curve) vm.undo()
        val back = vm.project.value.mixer.channels[2].pan
        vm.stop()
        pass(500)
        return top to back
    }

    @Test
    fun control_aDragIsUndoneInOneTouch() = assertEquals(0.5f to 0f, dragged(curve = false))

    @Test
    fun aDragThatDrawsACurveIsUndoneInTwoTouchesAtMost() = assertEquals(0.5f to 0f, dragged(curve = true))
}
