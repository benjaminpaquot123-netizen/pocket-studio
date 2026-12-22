package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.*
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: takes, « Garder », Live cells and the notes tools. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmePrisesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(prepare: (Project) -> Project = { it }): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true; it.session.edit { p -> prepare(p) } }
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun RhythmViewModel.at(step: Double) { recordPositionForTest = step; playedClockForTest = step }

    private fun RhythmViewModel.key(pitch: Int, from: Double, to: Double) {
        at(from); synthNoteOn(pitch, 0.8f)
        at(to); synthNoteOff(pitch)
    }

    private fun twoTracks(p: Project) = p.addTrack("Deux", 0)!!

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

    /** During a take, a key still down while another track is shown: its note is in the take. */
    @Test
    fun aNoteHeldWhileTheTrackChangesIsInTheTake() {
        val vm = vm(::twoTracks)
        val second = vm.project.value.instrumentTracks.last().id
        vm.recordTake(TakeSource.KEYS)
        vm.at(1.0); vm.synthNoteOn(60, 0.8f)
        vm.selectTrack(second)
        vm.at(3.0); vm.synthNoteOff(60)
        vm.recordTake(TakeSource.KEYS)
        assertEquals("notes on the first track", listOf(60), notesOf(vm, vm.project.value.scene).map { it.pitch })
    }

    /** « Garder » then « Enlever »: the loop shortened before gets its old notes back when it is lengthened again. */
    @Test
    fun takingBackWhatWasKeptLeavesMyOldNotes() {
        val vm = vm { p -> p.copy(synthNotes = NoteClip(32, listOf(Note(0, 24, 48), Note(20 * 24, 24, 55))).withSteps(16)) }
        assertEquals("the old note waits past the end", listOf(55), vm.project.value.synthNotes.hidden.map { it.pitch })
        vm.key(60, 0.0, 1.0); vm.key(62, 20.0, 21.0)
        vm.at(30.0)
        vm.keepPlayed()
        assertNotNull("the card is shown", vm.noteTake.value)
        vm.redoTake()
        val clip = vm.project.value.synthNotes
        assertEquals("my notes, shown or waiting", listOf(48, 55), (clip.notes + clip.hidden).map { it.pitch }.sorted())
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

    /** A key held a little longer than the loop: a long note, not a blip. */
    @Test
    fun aNoteHeldLongerThanTheLoopIsLong() {
        val vm = vm()
        vm.recordTake(TakeSource.KEYS)
        vm.key(60, 1.0, 66.0)
        vm.recordTake(TakeSource.KEYS)
        val n = vm.project.value.synthNotes.notes.single()
        assertEquals("a loop of four bars", 64, vm.project.value.synthNotes.steps)
        assertTrue("held ${n.length / 24.0} steps", n.length >= 60 * 24)
    }

    /** The take's card open, the parts put in another order, « Refaire »: only the take's hits go. */
    @Test
    fun redoAfterThePartsMovedOnlyTakesTheTakeBack() {
        val vm = vm { p ->
            val b = Scene("B", drums = DrumPattern().toggle(1, 4).toggle(2, 0))
            p.copy(scenes = listOf(Scene("A"), b), scene = 0, drums = DrumPattern()).sanitized()
        }
        vm.recordTake(TakeSource.PADS)
        vm.at(4.0); vm.hitPad(1)
        vm.recordTake(TakeSource.PADS)
        assertNotNull(vm.noteTake.value)
        vm.moveScene(0, 1)
        assertEquals("the parts moved", setOf(0), vm.project.value.sceneView(0).drums.lanes[2].hits.keys)
        vm.redoTake()
        val p = vm.project.value
        assertEquals("B's own hit", setOf(4), p.sceneView(0).drums.lanes[1].hits.keys)
        assertTrue("the take's hit went", p.sceneView(1).drums.lanes[1].hits.isEmpty())
    }

    /** « Remettre en rythme » then « Comme joué »: every note played is back. */
    @Test
    fun asPlayedGivesEveryNoteBack() {
        val vm = vm()
        vm.recordTake(TakeSource.KEYS)
        vm.key(60, 3.55, 3.8); vm.key(60, 4.4, 4.7)
        vm.recordTake(TakeSource.KEYS)
        assertEquals("played", 2, vm.project.value.synthNotes.notes.size)
        vm.takeInTime(1f)
        vm.takeAsPlayed()
        assertEquals("as played", 2, vm.project.value.synthNotes.notes.size)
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

    private fun twoScenes(p: Project) = p.copy(scenes = listOf(Scene("A"), Scene("B")), scene = 0).sanitized()

    /** Live: ■ while a cell records: what was played is in the cell. */
    @Test
    fun stopWhileACellRecordsKeepsWhatWasPlayed() {
        val vm = vm(::twoScenes)
        vm.togglePlay()
        vm.playedClockForTest = 16.0
        vm.recordCell(SongPart.inst(0), 1)
        vm.liveNoteOn(0, 60, 0.8f)
        vm.playedClockForTest = 18.0; vm.liveNoteOff(0, 60)
        vm.playedClockForTest = 32.0; vm.togglePlay()
        // Stopped, the clock is the phone's own, counted since the app opened.
        vm.playedClockForTest = 2400.0
        vm.stopCellRecording()
        assertEquals("said: ${vm.notice.value}", listOf(60), notesOf(vm, 1).map { it.pitch })
    }

    /** Live: ■ ends the cell's recording like every other one. */
    @Test
    fun stopEndsTheCellsRecording() {
        val vm = vm(::twoScenes)
        vm.togglePlay()
        vm.playedClockForTest = 16.0
        vm.recordCell(SongPart.inst(0), 1)
        assertNotNull(vm.cellRecording.value)
        vm.togglePlay()
        assertNull(vm.cellRecording.value)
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

    /** A curve written along the whole song, cleared: it still follows the song. */
    @Test
    fun aClearedCurveStaysAlongTheSong() {
        val target = AutoTarget(AutoTarget.VOLUME, 0)
        val vm = vm { p -> p.copy(automation = listOf(AutomationLane(target, mode = AutomationLane.SONG))) }
        vm.clearAutomation(0)
        assertEquals(AutomationLane.SONG, vm.project.value.automation.single().mode)
    }

    /** « Filtre (balayage) » is one touch: one « Annuler » takes it back. */
    @Test
    fun theFilterSweepIsUndoneInOneStep() {
        val vm = vm()
        val before = vm.project.value.mixer
        vm.addFilterAutomation(0)
        assertEquals(1, vm.project.value.automation.size)
        vm.undo()
        assertTrue(vm.project.value.automation.isEmpty())
        assertEquals("the filter went with its curve", before, vm.project.value.mixer)
    }

    /** « Accords » in 3/4: one chord per bar of three beats. */
    @Test
    fun chordsInAWaltzFallOnItsBars() {
        val vm = vm { it.copy(beatsPerBar = 3) }
        vm.applyProgression(Progression.Pop)
        assertEquals(listOf(0, 12, 24, 36), vm.project.value.synthNotes.notes.map { it.start / 24 }.distinct())
    }

    /** The same for the bass line. */
    @Test
    fun theBassLineOfAWaltzLastsWholeBars() {
        val vm = vm { it.copy(beatsPerBar = 3) }
        vm.applyBassLine(Progression.Pop)
        assertEquals("four bars of three beats", 48, vm.project.value.synthNotes.steps)
    }

    /** A clip as full as it can be: a note added leaves the others, or says why it cannot. */
    @Test
    fun aNoteAddedToAFullClipDropsNoOther() {
        val full = (0 until 256).flatMap { s -> listOf(Note(s * 24, 12, 60), Note(s * 24, 12, 64)) }
        val vm = vm { it.copy(synthNotes = NoteClip(256, full)) }
        val last = vm.project.value.synthNotes.notes.last()
        assertEquals(512, vm.project.value.synthNotes.notes.size)
        vm.addNote(Note(0, 12, 72))
        assertTrue("the last note went without a word (${vm.notice.value})", last in vm.project.value.synthNotes.notes || vm.notice.value != null)
    }

    /** « Enregistrer ici » on an audio cell while a sound is being prepared: something is said. */
    @Test
    fun recordingAnAudioCellWhileASoundIsPreparedSaysWhy() {
        val vm = vm { p -> twoScenes(p).addAudioTrack("Voix")!! }
        val task = RhythmViewModel::class.java.getDeclaredField("_sampleTask").apply { isAccessible = true }.get(vm)
        @Suppress("UNCHECKED_CAST")
        (task as kotlinx.coroutines.flow.MutableStateFlow<SampleTask?>).value = SampleTask.Busy(tr("Lecture du fichier…"))
        vm.recordCell(SongPart.audio(vm.project.value.audioTracks.last().id), 1)
        assertNull("no recording", vm.cellRecording.value)
        assertTrue("nothing said, music started: ${vm.transport.value.playing}", vm.notice.value != null)
    }

    /** « Écrire une mélodie pour moi »: as many bars as the message says. */
    @Test
    fun theMelodyWrittenForMeHasTheBarsItSays() {
        val vm = vm()
        vm.addTrackOf(TrackKind.Melody, write = true)
        val said = Regex("(\\d+) mesures").find(vm.notice.value.orEmpty())?.groupValues?.get(1)?.toInt()
        assertNotNull("said: ${vm.notice.value}", said)
        val p = vm.project.value
        assertEquals("bars written against bars said", said, p.instrumentTracks.last().notes.steps / p.stepsPerBar)
    }

    /** The same in 3/4: the clip holds whole bars. */
    @Test
    fun theMelodyWrittenForMeInThreeFourHoldsWholeBars() {
        val vm = vm { it.copy(beatsPerBar = 3) }
        vm.addTrackOf(TrackKind.Melody, write = true)
        val p = vm.project.value
        assertEquals("steps past the last whole bar", 0, p.instrumentTracks.last().notes.steps % p.stepsPerBar)
    }

    /** Three parts, « Jouer depuis » the third, stopped. */
    private fun songFromItsThirdPart(): RhythmViewModel {
        val vm = vm()
        vm.playingForTest = false
        vm.toggleHit(0, 0); vm.duplicateScene()
        vm.toggleHit(0, 4); vm.duplicateScene()
        vm.toggleHit(0, 8); vm.selectScene(0)
        listOf(0, 1, 2).forEach(vm::addSongPart)
        vm.playSongPart(2)
        assertEquals(2, vm.playFrom.value)
        return vm
    }

    private fun threeScenes(p: Project) = p.copy(scenes = listOf(
        Scene("A", p.drums.toggle(0, 0)), Scene("B", p.drums.toggle(1, 4)), Scene("C", p.drums.toggle(2, 8))), scene = 0, drums = p.drums.toggle(0, 0)).sanitized()

    /** A part put in before the start point: ▶ still starts from the same part. */
    @Test
    fun thePlayPointFollowsItsPartWhenOneIsPutInBefore() {
        val vm = songFromItsThirdPart()
        vm.insertSongPart(0, 0)
        assertEquals(listOf(0, 0, 1, 2), vm.project.value.song.map { it.scene })
        assertEquals("▶ starts from the part of scene", 2, vm.project.value.song[vm.playFrom.value].scene)
    }

    /** A part removed before the start point: ▶ still starts from the same part. */
    @Test
    fun thePlayPointFollowsItsPartWhenOneIsRemovedBefore() {
        val vm = songFromItsThirdPart()
        vm.removeSongPart(0)
        val starts = mutableListOf<String>()
        vm.playStartsForTest = starts
        vm.togglePlay()
        assertEquals(listOf("song 1"), starts)
    }

    /** The mod wheel learnt on a setting: listed, it moves the setting. */
    @Test
    fun aLearntModWheelMovesItsSetting() {
        val vm = vm()
        vm.learn(AutoTarget(AutoTarget.VOLUME, 0))
        vm.midiControl(0, 1, 64)
        assertTrue("not learnt", vm.project.value.midiMap.any { it.controller == 1 })
        vm.midiControl(0, 1, 0)
        assertEquals(0f, vm.project.value.mixer.channels[0].volume, 0.01f)
    }

    /** The same with an ordinary knob. */
    @Test
    fun control_aLearntKnobMovesItsSetting() {
        val vm = vm()
        vm.learn(AutoTarget(AutoTarget.VOLUME, 0))
        vm.midiControl(0, 20, 64)
        vm.midiControl(0, 20, 0)
        assertEquals(0f, vm.project.value.mixer.channels[0].volume, 0.01f)
    }

    /** The first track deleted, then the track shown: the screen shows a track that exists. */
    @Test
    fun deletingTheTrackShownNeverShowsTheDeletedFirstTrack() {
        val vm = vm { p -> p.addTrack("Deux", 0)!!.addTrack("Trois", 0)!! }
        val (second, third) = vm.project.value.instrumentTracks.map { it.id }.filter { it != 0 }
        vm.deleteTrack(0)
        assertTrue("the first track is gone from the lists", vm.project.value.firstTrackDeleted)
        assertEquals("another track is shown", second, vm.selectedTrack.value)
        vm.selectTrack(third)
        vm.deleteTrack(third)
        assertEquals("the track shown", second, vm.selectedTrack.value)
    }

    /** « À partir de la partie … » then this part moved: the take starts from the part chosen. */
    @Test
    fun recordingFromAPartFollowsThisPartOnceMoved() {
        val vm = vm(::threeScenes)
        vm.session.edit { it.copy(song = listOf(SongPart(0), SongPart(1), SongPart(2))) }
        vm.setRecordTarget(RecordTarget(true, 2)); pass(100)
        vm.moveSongPart(2, 0)
        assertEquals("the order of the scenes", listOf(2, 0, 1), vm.project.value.song.map { it.scene })
        pass(100)
        assertEquals("the part the take starts from", 2, vm.project.value.song[runBlocking { vm.recordTarget.first() }.fromPart].scene)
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

    /** The same key at the same place on two turns of the loop: the card counts the note there is. */
    @Test
    fun theTakeCardCountsTheNotesThereAre() {
        val vm = vm()
        val turn = 64.0  // a whole number of turns, whatever the loop's length up to four bars
        vm.recordTake(TakeSource.KEYS)
        vm.key(60, 0.0, 1.0)
        vm.key(60, turn, turn + 1)
        vm.recordTake(TakeSource.KEYS)
        assertEquals("one note there (loop of $turn): ${vm.project.value.synthNotes.notes}", 1, vm.project.value.synthNotes.notes.size)
        assertEquals("notes said", 1, vm.noteTake.value!!.notes)
    }

    /** A pads take that only plays hits already there, stronger: it changed them, so it is not « Rien n'a été joué ». */
    @Test
    fun aPadsTakeOverHitsAlreadyThereIsNotSaidEmpty() {
        val vm = vm()
        vm.setHitVelocityForTest(9, 4)
        vm.recordTake(TakeSource.PADS)
        vm.at(4.0); vm.hitPad(9)
        vm.recordTake(TakeSource.PADS)
        assertTrue("the hit is stronger", vm.project.value.drums.lanes[9].hits[4]!!.velocity > 0.5f)
        assertFalse("« Rien n'a été joué » said", vm.takeEmpty.value)
        assertNotNull("no card: nothing to take it back", vm.noteTake.value)
    }

    private fun RhythmViewModel.setHitVelocityForTest(lane: Int, step: Int) = session.edit { p ->
        p.copy(drums = p.drums.copy(lanes = p.drums.lanes.toMutableList().also { it[lane] = it[lane].copy(hits = mapOf(step to com.pocketstudio.model.Hit(0.3f))) }))
    }
}
