package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot P-08: what a take wrote, counted, put in time, put back and thrown away. */
@RunWith(RobolectricTestRunner::class)
class P08PriseTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun end() {
        NativeEngine.sink = null
    }

    private fun vm(prepare: (Project) -> Project = { it }): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true; it.session.edit { p -> prepare(p) } }
    }

    private fun RhythmViewModel.at(step: Double) { recordPositionForTest = step; playedClockForTest = step }

    private fun RhythmViewModel.key(from: Double, to: Double, pitch: Int = 60) {
        at(from); synthNoteOn(pitch, 0.8f)
        at(to); synthNoteOff(pitch)
    }

    private fun RhythmViewModel.take(play: () -> Unit) {
        recordTake(TakeSource.KEYS)
        play()
        recordTake(TakeSource.KEYS)
    }

    /** « Refaire » starts the take again: it is stopped, and its count-in let go of. */
    private fun RhythmViewModel.rest() {
        if (recording.value) toggleRecord()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
    }

    private val RhythmViewModel.melody get() = project.value.synthNotes.notes

    /** C18-remix-42. */
    @Test
    fun aNotePlayedAgainOnEachPassIsCountedOnce() {
        val vm = vm()
        vm.take { repeat(4) { vm.key(1.0, 2.0) } }
        assertEquals(1, vm.melody.size)
        assertEquals(1, vm.noteTake.value?.notes)
    }

    /** C18-remix-42: « ↶ » on the last pass gives the count back the note it had taken the place of. */
    @Test
    fun theLastPassTakenBackLeavesTheOneBeforeCounted() {
        val vm = vm()
        vm.recordTake(TakeSource.KEYS)
        vm.key(1.0, 2.0)
        vm.key(1.0, 3.0)
        vm.undoLastTakeGesture()
        vm.recordTake(TakeSource.KEYS)
        assertEquals(1, vm.melody.size)
        assertEquals(1, vm.noteTake.value?.notes)
        vm.redoTake()
        assertTrue("the take is gone: ${vm.melody}", vm.melody.isEmpty())
        vm.rest()
    }

    /** C18-remix-45. */
    @Test
    fun asPlayedBringsBackEveryNoteOfTheTake() {
        val vm = vm()
        vm.take { vm.key(3.6, 4.0); vm.key(4.4, 5.0) }
        val played = vm.melody.map { it.start to it.length }
        assertEquals("two notes", 2, played.size)
        vm.takeInTime(1f)
        assertEquals("both on the same sixteenth", 1, vm.melody.size)
        assertEquals("the card counts what is on the track", 1, vm.noteTake.value?.notes)
        vm.takeAsPlayed()
        assertEquals(played, vm.melody.map { it.start to it.length })
        assertEquals(2, vm.noteTake.value?.notes)
    }

    /** C18-remix-45: half way after all the way starts from the take's own notes too. */
    @Test
    fun anotherStrengthStartsFromEveryNoteOfTheTake() {
        val vm = vm()
        vm.take { vm.key(3.6, 4.0); vm.key(4.4, 5.0) }
        vm.takeInTime(1f)
        vm.takeInTime(0.5f)
        assertEquals(2, vm.melody.size)
    }

    /** C18-remix-45: thrown away once in time, nothing of the take stays. */
    @Test
    fun aTakePutInTimeIsThrownAwayWhole() {
        val vm = vm { it.copy(synthNotes = it.synthNotes.copy(notes = listOf(Note(240, 24, 48)))) }
        vm.take { vm.key(3.6, 4.0); vm.key(4.4, 5.0) }
        vm.takeInTime(1f)
        vm.redoTake()
        assertTrue("nothing of the take: ${vm.melody}", vm.melody.none { it.pitch == 60 })
        assertTrue("what was there stays", vm.melody.any { it.pitch == 48 })
        vm.rest()
    }

    /** C18-remix-46. */
    @Test
    fun aKeyHeldLongerThanTheLoopIsNotWrittenShort() {
        val vm = vm()
        vm.recordTake(TakeSource.KEYS)
        val steps = vm.project.value.synthNotes.steps
        vm.key(0.0, steps + 4.0)
        vm.recordTake(TakeSource.KEYS)
        assertEquals(steps * NoteClip.TICKS_PER_STEP, vm.melody.single().length)
    }

    /** C18-remix-46: a short note over the loop's end stays short. */
    @Test
    fun control_aKeyHeldOverTheLoopsEndKeepsItsLength() {
        val vm = vm()
        val steps = vm.project.value.synthNotes.steps
        vm.take { vm.key(steps - 2.0, steps + 2.0) }
        assertEquals(4 * NoteClip.TICKS_PER_STEP, vm.melody.single().length)
    }

    private class StepSink : CommandSink {
        private var next = 1L
        @Volatile var step = 0
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult = ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        override fun currentStep(): Int = step
        override fun playPosition(): Double = step.toDouble()
    }

    /** C18-remix-104. */
    @Test
    fun redoingAnAcidTakePutsTheKnobBackToo() {
        val vm = vm()
        val sink = StepSink().also { NativeEngine.sink = it }
        val before = vm.project.value.acid.sound.values()
        vm.recordTake(TakeSource.ACID)
        sink.step = 4
        vm.setAcidSound(0, 0.9f)
        vm.recordTake(TakeSource.ACID)
        assertEquals("the take wrote moves", true, vm.noteTake.value?.moves)
        vm.redoTake()
        assertTrue("its curve went", vm.project.value.automation.none { it.target == AutoTarget.acid(0) })
        assertEquals("the knob", before[0], vm.project.value.acid.sound.values()[0], 1e-4f)
        vm.rest()
    }

    /** C18-remix-104: a knob turned after the take is the user's: it stays. */
    @Test
    fun control_aKnobTurnedAfterTheTakeStays() {
        val vm = vm()
        val sink = StepSink().also { NativeEngine.sink = it }
        vm.recordTake(TakeSource.ACID)
        sink.step = 4
        vm.setAcidSound(0, 0.9f)
        vm.recordTake(TakeSource.ACID)
        vm.setAcidSound(0, 0.4f)
        vm.redoTake()
        assertEquals(0.4f, vm.project.value.acid.sound.values()[0], 1e-4f)
        vm.rest()
    }

    /** C18-remix-41: a hit played again, the take thrown away: the grid is as before, on the part it was made in. */
    @Test
    fun redoingATakeThatReplacedHitsGivesThemBack() {
        val vm = vm()
        val pad = (0 until DrumPattern.PAD_COUNT).first { vm.project.value.drums.lanes[it].hits.isEmpty() }
        vm.session.edit { p -> p.copy(drums = p.drums.copy(lanes = p.drums.lanes.toMutableList().also { it[pad] = it[pad].copy(hits = mapOf(0 to Hit(0.3f), 8 to Hit(0.4f))) })) }
        val before = vm.project.value.drums
        vm.recordTake(TakeSource.PADS)
        vm.at(0.0); vm.hitPad(pad)
        vm.at(4.0); vm.hitPad(pad)
        vm.recordTake(TakeSource.PADS)
        assertEquals("the take", setOf(0, 4, 8), vm.project.value.drums.lanes[pad].hits.keys)
        assertNotEquals("louder", 0.3f, vm.project.value.drums.lanes[pad].hits.getValue(0).velocity)
        val scene = vm.project.value.scene
        vm.redoTake()
        assertEquals(before, vm.project.value.drums)
        assertEquals("the part shown", scene, vm.project.value.scene)
        vm.rest()
    }

    /** S-80-7. */
    @Test
    fun aHitPlayedAgainLouderIsSaid() {
        val vm = vm()
        vm.session.edit { p -> p.copy(drums = p.drums.copy(lanes = p.drums.lanes.toMutableList().also { it[2] = it[2].copy(hits = mapOf(0 to Hit(0.3f))) })) }
        vm.recordTake(TakeSource.PADS)
        vm.at(0.0); vm.hitPad(2)
        vm.recordTake(TakeSource.PADS)
        assertEquals(1, vm.noteTake.value?.hits)
        assertEquals(tr("Ta prise a changé la force de ce qui était déjà dans la grille."), vm.notice.value)
    }

    /** S-80-7: a take of new hits alone has nothing to say of the ones there. */
    @Test
    fun control_newHitsSayNothingOfTheOnesThere() {
        val vm = vm()
        vm.session.edit { p -> p.copy(drums = p.drums.copy(lanes = p.drums.lanes.toMutableList().also { it[2] = it[2].copy(hits = mapOf(0 to Hit(0.3f))) })) }
        vm.recordTake(TakeSource.PADS)
        vm.at(4.0); vm.hitPad(2)
        vm.recordTake(TakeSource.PADS)
        assertNull(vm.notice.value)
    }

    /** N-23-1. */
    @Test
    fun aTakeOnATrackFrozenSinceSaysToUnfreezeIt() {
        val vm = vm { it.copy(tracks = listOf(InstrumentTrack(1, "Basse")), song = listOf(SongPart(0))) }
        vm.selectTrack(1)
        vm.take { vm.key(1.3, 2.0); vm.key(5.4, 6.0) }
        val notes = vm.project.value.track(1).notes
        vm.session.edit { p -> Freeze.frozen(p, 1, "p08.wav", 2.0, "Basse gelée")!! }
        assertTrue(Freeze.isFrozen(vm.project.value, 1))
        val said = tr("Piste gelée : « Dégeler » pour modifier ses notes.")
        vm.takeInTime(1f)
        assertEquals("in time", said, vm.notice.value)
        assertEquals(notes, vm.project.value.track(1).notes)
        assertTrue("still frozen", Freeze.isFrozen(vm.project.value, 1))
        assertNull("the card shows no strength", vm.noteTake.value?.strength)
        vm.dismissNotice()
        vm.takeAsPlayed()
        assertEquals("as played", said, vm.notice.value)
        assertEquals(notes, vm.project.value.track(1).notes)
    }

    /** C18-remix-46: ■ with the key still down (a call taking the sound does the same). */
    @Test
    fun aKeyStillHeldAtStopKeepsTheLengthHeard() {
        val vm = vm()
        vm.recordTake(TakeSource.KEYS)
        val steps = vm.project.value.synthNotes.steps
        vm.at(0.0); vm.synthNoteOn(60, 0.8f)
        vm.at(steps + 4.0)
        vm.togglePlay()
        assertEquals(steps * NoteClip.TICKS_PER_STEP, vm.melody.single().length)
    }

    /** C18-remix-46: held less than a turn at ■, its length is the one heard. */
    @Test
    fun aKeyHeldThreeStepsAtStopLastsThreeSteps() {
        val vm = vm()
        vm.recordTake(TakeSource.KEYS)
        vm.at(1.0); vm.synthNoteOn(60, 0.8f)
        vm.at(4.0)
        vm.togglePlay()
        assertEquals(3 * NoteClip.TICKS_PER_STEP, vm.melody.single().length)
    }

    /** C18-remix-46: struck again by another chord while held: each of the two has its own length. */
    @Test
    fun aHeldKeyStruckAgainIsNotWrittenShort() {
        val vm = vm()
        vm.recordTake(TakeSource.KEYS)
        val steps = vm.project.value.synthNotes.steps
        vm.at(0.0); vm.synthNoteOn(60, 0.8f)
        vm.at(steps + 4.0); vm.synthNoteOn(60, 0.8f)
        assertEquals(steps * NoteClip.TICKS_PER_STEP, vm.melody.single().length)
        vm.at(2.0 * steps + 8.0); vm.synthNoteOff(60); vm.synthNoteOff(60)
        vm.recordTake(TakeSource.KEYS)
        assertEquals(listOf(0, 4 * NoteClip.TICKS_PER_STEP), vm.melody.map { it.start }.sorted())
        assertTrue("both a whole turn: ${vm.melody}", vm.melody.all { it.length == steps * NoteClip.TICKS_PER_STEP })
    }

    /** C18-remix-45: the note the two made, changed since: « Comme joué » still brings the other one back. */
    @Test
    fun asPlayedAfterItsStrengthChangedBringsBackTheOtherNote() {
        val vm = vm()
        vm.take { vm.key(3.6, 4.0); vm.key(4.4, 5.0) }
        val played = vm.melody.map { it.start }
        vm.takeInTime(1f)
        val one = vm.melody.single()
        vm.changeNote(one, one.copy(velocity = 0.3f))
        vm.takeAsPlayed()
        assertEquals(played, vm.melody.map { it.start })
        assertEquals("the strength chosen stays", 1, vm.melody.count { it.velocity == 0.3f })
    }

    /** C18-remix-45: so does the note there before the take. */
    @Test
    fun asPlayedAfterItsStrengthChangedBringsBackTheNoteCovered() {
        val old = Note(4 * NoteClip.TICKS_PER_STEP, 24, 60)
        val vm = vm { it.copy(synthNotes = it.synthNotes.copy(notes = listOf(old))) }
        vm.take { vm.key(3.5, 3.9) }
        val before = vm.melody.size
        vm.takeInTime(1f)
        assertEquals("covered", before - 1, vm.melody.size)
        val one = vm.melody.first { it.played != null }
        vm.changeNote(one, one.copy(velocity = 0.3f))
        vm.takeAsPlayed()
        assertTrue("${vm.melody}", old in vm.melody)
        assertEquals(before, vm.melody.size)
    }

    /** N-23-1: « Enlever », for what « Garder » put on a track frozen since. */
    @Test
    fun whatWasKeptOnATrackFrozenSinceIsNotTakenAway() {
        val vm = vm { it.copy(tracks = listOf(InstrumentTrack(1, "Basse")), song = listOf(SongPart(0))) }
        vm.selectTrack(1)
        vm.key(1.0, 2.0)
        vm.keepPlayed()
        val notes = vm.project.value.track(1).notes
        assertEquals("kept", 1, notes.notes.size)
        vm.session.edit { p -> Freeze.frozen(p, 1, "p08.wav", 2.0, "Basse gelée")!! }
        vm.redoTake()
        assertEquals(tr("Piste gelée : « Dégeler » pour modifier ses notes."), vm.notice.value)
        assertEquals(notes, vm.project.value.track(1).notes)
        assertTrue("the card stays", vm.noteTake.value != null)
    }
}
