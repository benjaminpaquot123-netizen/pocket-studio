package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-80: what is played is kept, on the beat and in full. */
@RunWith(RobolectricTestRunner::class)
class C18t80PrisesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(prepare: (Project) -> Project = { it }): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true; it.session.edit { p -> prepare(p) } }
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun RhythmViewModel.at(step: Double) { recordPositionForTest = step; playedClockForTest = step }

    private fun notesOf(vm: RhythmViewModel, scene: Int, track: Int = 0) = vm.project.value.sceneView(scene).track(track).notes.notes

    /** Music stopped: five minutes in the app, a phrase, the tempo raised, « Garder »: the phrase is there. */
    @Test
    fun keptAfterATempoChangeHoldsWhatWasJustPlayed() {
        val vm = vm()
        pass(300_000)
        vm.synthNoteOn(60, 0.8f); pass(200); vm.synthNoteOff(60)
        assertTrue("« Garder » offered", vm.canKeepPlayed.value)
        vm.setTempo(140.0)
        pass(500)
        vm.keepPlayed()
        assertEquals("said: ${vm.notice.value}", listOf(60), vm.project.value.synthNotes.notes.map { it.pitch })
    }

    /** Two notes, one on each side of a tempo change: both kept, as far apart as they were played. */
    @Test
    fun aPhrasePlayedAcrossATempoChangeIsKeptWhole() {
        val vm = vm { p -> p.copy(tempoBpm = 120.0) }
        pass(300_000)
        vm.synthNoteOn(60, 0.8f); pass(125); vm.synthNoteOff(60)
        pass(375)
        vm.setTempo(150.0)
        pass(400)
        vm.synthNoteOn(64, 0.8f); pass(100); vm.synthNoteOff(64)
        vm.keepPlayed()
        val notes = vm.project.value.synthNotes.notes.sortedBy { it.pitch }
        assertEquals("kept: $notes", listOf(60, 64), notes.map { it.pitch })
        // 500 ms at 120 (4 sixteenths), then 400 ms at 150 (4 sixteenths).
        assertEquals("apart: $notes", 8.0, (notes[1].start - notes[0].start) / NoteClip.TICKS_PER_STEP.toDouble(), 0.1)
    }

    /** A key held while the tempo changes keeps the length it was held. */
    @Test
    fun aNoteHeldAcrossATempoChangeKeepsItsLength() {
        val vm = vm { p -> p.copy(tempoBpm = 120.0) }
        pass(300_000)
        vm.synthNoteOn(60, 0.8f); pass(250)
        vm.setTempo(150.0)
        pass(200); vm.synthNoteOff(60)
        vm.keepPlayed()
        val note = vm.project.value.synthNotes.notes.single()
        // 250 ms at 120 (2 sixteenths), then 200 ms at 150 (2 sixteenths).
        assertEquals("length of $note", 4.0, note.length / NoteClip.TICKS_PER_STEP.toDouble(), 0.1)
    }

    /** The same without the tempo change. */
    @Test
    fun control_keptWithoutATempoChange() {
        val vm = vm()
        pass(300_000)
        vm.synthNoteOn(60, 0.8f); pass(200); vm.synthNoteOff(60)
        pass(500)
        vm.keepPlayed()
        assertEquals(listOf(60), vm.project.value.synthNotes.notes.map { it.pitch })
    }

    /** A take on a pad with its own shorter loop: the hit just played is heard. */
    @Test
    fun aHitRecordedOnAPadWithItsOwnLoopIsHeard() {
        val vm = vm { p -> p.copy(drums = DrumPattern().withLaneLength(0, 6)) }
        vm.recordTake(TakeSource.PADS)
        vm.at(10.0); vm.hitPad(0)
        vm.recordTake(TakeSource.PADS)
        val lane = vm.project.value.drums.lanes[0]
        assertEquals("one hit written", 1, lane.hits.size)
        assertTrue("written at ${lane.hits.keys}", lane.hits.keys.single() < lane.loopSteps(vm.project.value.drums.steps))
    }

    /** A ghost note from a MIDI keyboard goes with the take it belongs to. */
    @Test
    fun redoTakesAGhostNoteBackToo() {
        val vm = vm()
        vm.recordTake(TakeSource.KEYS)
        vm.at(1.0); vm.midiNote(0, 60, 0.03f, true)
        vm.at(2.0); vm.midiNote(0, 60, 0f, false)
        vm.recordTake(TakeSource.KEYS)
        assertEquals("written", 1, vm.project.value.synthNotes.notes.size)
        vm.redoTake()
        assertTrue("still there: ${vm.project.value.synthNotes.notes}", vm.project.value.synthNotes.notes.isEmpty())
    }

    /** Live ● armed: a chord played exactly on the first beat is in the take. */
    @Test
    fun aChordOnTheVeryFirstBeatOfALiveTakeIsWritten() {
        val vm = vm()
        vm.togglePlay()
        vm.takeClockForTest = 5
        vm.togglePerformance()
        vm.takeClockForTest = 16
        vm.midiNote(0, 67, 0.8f, true)
        vm.tickPerformance()
        vm.takeClockForTest = 18
        vm.midiNote(0, 67, 0f, false)
        vm.takeClockForTest = 20
        vm.midiNote(0, 60, 0.8f, true)
        vm.takeClockForTest = 22
        vm.midiNote(0, 60, 0f, false)
        vm.takeClockForTest = 48
        vm.togglePerformance()
        assertTrue("done: ${vm.take.value}", vm.take.value is TakeUi.Done)
        val p = vm.project.value
        val all = p.allScenes.indices.flatMap { notesOf(vm, it) }.map { it.pitch }.toSet()
        assertEquals("notes in the project", setOf(60, 67), all)
    }

    /** Taking an empty part out during a take: what is said speaks of taking out, not of moving. */
    @Test
    fun takingOutAnEmptyPartDuringATakeSaysTheRightThing() {
        val vm = vm { p -> p.copy(scenes = listOf(Scene("A", p.drums.toggle(0, 0)), Scene("B"), Scene("C", p.drums.toggle(2, 8))), scene = 0, drums = p.drums.toggle(0, 0)).sanitized() }
        vm.recordTake(TakeSource.KEYS)
        assertTrue("the menu offers it", vm.canRemoveScene(1))
        vm.removeEmptyScene(1)
        val said = vm.notice.value
        vm.recordTake(TakeSource.KEYS)
        assertNotNull("something is said", said)
        assertTrue("said: $said", "déplacer" !in said!!)
    }
}
