package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakePhase
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Freeze
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone remix (red tests, nothing repaired): how a take ends, and what its card then changes. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixPriseArretTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val t = NoteClip.TICKS_PER_STEP

    /** The engine's place, for the 303's knobs: only its pattern step matters. */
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

    @After
    fun end() {
        NativeEngine.sink = null
    }

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true }
    }

    private fun RhythmViewModel.at(step: Double) {
        recordPositionForTest = step
        playedClockForTest = step
    }

    private fun RhythmViewModel.play(pitch: Int, from: Double, to: Double) {
        at(from)
        synthNoteOn(pitch, 0.8f)
        at(to)
        synthNoteOff(pitch)
    }

    /** The assistant's song with its « Basse », « Sub » and « Basse 2 »; the bass shown. Its ids: bass, sub. */
    private fun withSub(vm: RhythmViewModel): Pair<Int, Int> {
        val style = StarterWizard.style("jump_up")!!
        val built = StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
        vm.session.edit { built }
        val p = vm.project.value
        val bass = p.instrumentTracks.first { it.name == "Basse" }.id
        vm.selectScene(2)
        vm.selectTrack(bass)
        return bass to p.instrumentTracks.first { it.name == StarterWizard.SUB_TRACK }.id
    }

    private fun assertSubFollows(what: String, vm: RhythmViewModel, bass: Int, sub: Int) {
        val p = vm.project.value
        fun sorted(n: List<Note>) = n.sortedWith(compareBy({ it.start }, { it.pitch }))
        p.allScenes.indices.forEach { s ->
            val v = p.sceneView(s)
            assertEquals("$what, part ${s + 1}", StarterWizard.subNotes(sorted(v.track(bass).notes.notes)), sorted(v.track(sub).notes.notes))
        }
    }

    @Test
    fun control_theSubFollowsTheTakeItself() {
        val vm = vm()
        val (bass, sub) = withSub(vm)
        vm.recordTake(TakeSource.KEYS)
        vm.play(43, 5.3, 6.4)
        vm.recordTake(TakeSource.KEYS)
        assertEquals(1, vm.noteTake.value!!.notes)
        assertSubFollows("the take", vm, bass, sub)
    }

    @Test
    fun theSubFollowsTheTakePutInTime() {
        val vm = vm()
        val (bass, sub) = withSub(vm)
        vm.recordTake(TakeSource.KEYS)
        vm.play(43, 5.3, 6.4)
        vm.recordTake(TakeSource.KEYS)
        vm.takeInTime(1f)
        assertSubFollows("« Remettre en rythme »", vm, bass, sub)
    }

    @Test
    fun theSubLetsGoOfTheTakeRedone() {
        val vm = vm()
        val (bass, sub) = withSub(vm)
        vm.recordTake(TakeSource.KEYS)
        vm.play(43, 5.3, 6.4)
        vm.recordTake(TakeSource.KEYS)
        vm.redoTake()
        assertSubFollows("« Refaire »", vm, bass, sub)
    }

    @Test
    fun theSubFollowsWhatIsKeptAfterwards() {
        val vm = vm()
        val (bass, sub) = withSub(vm)
        val before = vm.project.value
        vm.togglePlay()
        vm.play(43, 5.3, 6.4)
        vm.keepPlayed(TakeSource.KEYS)
        assertTrue("the bass got the note", vm.project.value.track(bass).notes != before.track(bass).notes)
        assertSubFollows("« Garder ce que je viens de jouer »", vm, bass, sub)
    }

    private fun lengthOfAKeyHeldWhen(stop: (RhythmViewModel) -> Unit): Int {
        val vm = vm()
        vm.recordTake(TakeSource.KEYS)
        vm.at(0.0)
        vm.synthNoteOn(60, 0.8f)
        vm.at(16.0)
        stop(vm)
        return vm.project.value.synthNotes.notes.single().length
    }

    @Test
    fun control_aKeyHeldWhenTheTakeEndsKeepsItsLength() = assertEquals(16 * t, lengthOfAKeyHeldWhen { it.recordTake(TakeSource.KEYS) })

    @Test
    fun aKeyHeldWhenTheMusicStopsKeepsItsLength() = assertEquals(16 * t, lengthOfAKeyHeldWhen { it.togglePlay() })

    @Test
    fun aTakeOnAFrozenTrackIsRefusedAndSaysWhy() {
        val vm = vm()
        vm.session.edit { p ->
            p.copy(
                song = listOf(SongPart(scene = 0, bars = 4)),
                audioTracks = listOf(AudioTrack(id = 0, name = "Synthé gelé", clip = AudioClip("frozen.wav", "Synthé gelé", seconds = 8.0, song = true), frozenFrom = 0)),
            )
        }
        assertTrue("the track is frozen", Freeze.isFrozen(vm.project.value, 0))
        val notes = vm.project.value.synthNotes.notes
        // The witness: the piano roll of the same screen refuses and says why.
        vm.addNote(Note(0, t, 60))
        assertEquals(notes, vm.project.value.synthNotes.notes)
        assertNotNull(vm.notice.value)
        vm.dismissNotice()
        vm.recordTake(TakeSource.KEYS)
        vm.play(62, 1.0, 2.0)
        if (vm.recording.value) vm.recordTake(TakeSource.KEYS)
        assertEquals("a take wrote in a frozen track", notes, vm.project.value.synthNotes.notes)
        assertNotNull("nothing said", vm.notice.value)
    }

    @Test
    fun redoingAnAcidTakePutsTheKnobBackToo() {
        val vm = vm()
        val sink = StepSink().also { NativeEngine.sink = it }
        val before = vm.project.value.acid.sound.values()[0]
        vm.recordTake(TakeSource.ACID)
        sink.step = 4
        vm.setAcidSound(0, 0.9f)
        vm.recordTake(TakeSource.ACID)
        assertEquals("the take wrote moves", true, vm.noteTake.value?.moves)
        vm.redoTake()
        assertTrue("its curve went", vm.project.value.automation.none { it.target == AutoTarget.acid(0) })
        assertEquals("the knob stays where the take thrown away had put it", before, vm.project.value.acid.sound.values()[0], 1e-4f)
    }

    @Test
    fun anAcidTakeWithNoCurveLeftSaysWhy() {
        val vm = vm()
        val sink = StepSink().also { NativeEngine.sink = it }
        (0 until 64).map { AutoTarget(AutoTarget.VOLUME, it) }.filter { it.isValid }.forEach { vm.addAutomation(it) }
        (0 until 64).map { AutoTarget(AutoTarget.PAN, it) }.filter { it.isValid }.forEach { vm.addAutomation(it) }
        assertEquals("every curve taken", AutomationLane.MAX_LANES, vm.project.value.automation.size)
        vm.dismissNotice()
        vm.recordTake(TakeSource.ACID)
        sink.step = 4
        vm.setAcidSound(0, 0.9f)
        vm.recordTake(TakeSource.ACID)
        assertNotNull("a knob turned during the take is said « Rien n'a été joué » (${vm.takeEmpty.value})", vm.notice.value)
    }

    @Test
    fun whatIsKeptAfterwardsDoesNotDoubleTheTakeAlreadyKept() {
        val vm = vm()
        vm.togglePlay()
        vm.recordTake(TakeSource.KEYS)
        vm.play(60, 1.3, 2.9)
        vm.recordTake(TakeSource.KEYS)
        assertEquals(TakePhase.DONE, vm.noteTake.value!!.phase)
        assertTrue("the music goes on", vm.transport.value.playing)
        vm.takeInTime(1f)
        vm.keepNoteTake()
        vm.play(64, 9.0, 10.0)
        vm.keepPlayed(TakeSource.KEYS)
        val notes = vm.project.value.synthNotes.notes
        assertEquals("$notes", 1, notes.count { it.pitch == 64 })
        assertEquals("the take's note came back beside itself: $notes", 1, notes.count { it.pitch == 60 })
    }
}
