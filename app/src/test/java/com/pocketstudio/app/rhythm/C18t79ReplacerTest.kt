package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.ArpMode
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Progression
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scale
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.SongVersion
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.withVersionKept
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

/** C18T-79: what plays, loops or starts keeps its part through each edit of the song, ↶ and ↷ included; the chords tried leave nothing behind. */
@RunWith(RobolectricTestRunner::class)
class C18t79ReplacerTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private var opened: RhythmViewModel? = null

    @After
    fun end() {
        opened?.let { vm -> if (vm.transport.value.playing) vm.togglePlay() }
        idle(300)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long = 20) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "c18t79-place-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        idle(200)
        opened = vm
        return vm
    }

    /** Scenes A, B, C… with a hit of their own ([empty]: without), in the song's order [song] ([repeats] times each). */
    private fun song(scenes: Int, song: List<Int>, empty: Int = -1, repeats: Int = 2): Project {
        val base = Project(tempoBpm = 120.0)
        val list = List(scenes) { i -> if (i == empty) Scene("") else Scene("${'A' + i}", drums = base.drums.toggle(0, i)) }
        return base.copy(drums = list[0].drums, scenes = list, scene = 0, song = song.map { SongPart(it, repeats) }).sanitized()
    }

    // --- C18-rythme-145 ---

    /** A, an empty part, C: the empty one removed, C (now the second) plays; ↶ then ↷. */
    @Test
    fun undoingARemovedEmptyPartKeepsThePartPlaying() {
        val vm = open(song(3, emptyList(), empty = 1))
        vm.selectScene(2)
        vm.removeEmptyScene(1)
        assertEquals(2, vm.project.value.allScenes.size)
        assertEquals("C is the second now", 1, vm.project.value.scene)
        val c = vm.project.value.drums
        vm.togglePlay(); idle(200)
        vm.undo(); idle(200)
        assertEquals("C is the third again, still shown", 2, vm.project.value.scene)
        assertEquals(c, vm.project.value.drums)
        vm.redo(); idle(200)
        assertEquals("C is the second again, still shown", 1, vm.project.value.scene)
        assertEquals(c, vm.project.value.drums)
    }

    @Test
    fun undoingARemovedEmptyPartKeepsTheSongGoing() {
        val vm = open(song(3, listOf(0, 2), empty = 1))
        vm.removeEmptyScene(1)
        assertEquals(listOf(0, 1), vm.project.value.song.map { it.scene })
        vm.playSongPart(1); idle(200)
        assertEquals(1, vm.sessionUi.value.songIndex)
        vm.undo(); idle(200)
        assertEquals("the song still plays its second part", 1, vm.sessionUi.value.songIndex)
        assertEquals(2, vm.project.value.scene)
    }

    @Test
    fun undoingARemovedEmptyPartKeepsThePartChosenNext() {
        val vm = open(song(4, listOf(0, 2, 3), empty = 1, repeats = 8))
        vm.removeEmptyScene(1)
        vm.playSongPart(0); idle(200)
        vm.playSongPart(2); idle(50)
        assertEquals("the third part chosen next", 2, vm.sessionUi.value.queued)
        vm.undo(); idle(50)
        assertEquals("still next", 2, vm.sessionUi.value.queued)
    }

    /** The part playing is removed, then something else done and undone: it still finishes, and the song goes on after it. */
    @Test
    fun undoingSomethingElseLetsTheRemovedPartFinish() {
        val vm = open(song(3, listOf(0, 1, 0, 2), repeats = 8))
        vm.playSongPart(0); idle(200)
        vm.removeSongPart(0); idle(50)
        val was = vm.sessionUi.value
        assertEquals("the part removed finishes", 0, was.removed?.scene)
        vm.renameProject("Autre nom"); idle(50)
        assertEquals(was, vm.sessionUi.value)
        vm.undo(); idle(50)
        assertEquals(was, vm.sessionUi.value)
    }

    // --- C18-rythme-63, 73, 74 ---

    @Test
    fun thePlayPointFollowsItsPartThroughAMoveUndoneAndRedone() {
        val vm = open(song(3, listOf(0, 1, 2)))
        vm.playSongPart(2); idle(100)
        vm.togglePlay(); idle(100)
        fun starts() = vm.project.value.song[vm.playFrom.value].scene
        assertEquals(2, starts())
        vm.moveSongPart(2, 0)
        assertEquals("moved", 2, starts())
        vm.undo()
        assertEquals("move undone", 2, starts())
        vm.redo()
        assertEquals("move redone", 2, starts())
        vm.splitSongPart(1, 1)
        vm.duplicateSongPart(1)
        assertEquals("cut and doubled elsewhere", 2, starts())
    }

    @Test
    fun recordingFromAPartFollowsItsPartWhenOneIsPutInBeforeAndUndone() {
        val vm = open(song(3, listOf(0, 1, 2)))
        vm.setRecordTarget(RecordTarget(true, 1))
        fun from() = vm.project.value.song[vm.recordTarget.value.fromPart].scene
        vm.insertSongPart(0, 2); idle(50)
        assertEquals(1, from())
        vm.undo(); idle(50)
        assertEquals(1, from())
    }

    // --- C18-rythme-237 ---

    @Test
    fun theLoopShrinksToWhatIsLeft() {
        val vm = open(song(4, listOf(0, 1, 2, 3)))
        vm.setSongLoop(1..2)
        vm.removeSongPart(2)
        assertEquals(1..1, vm.songLoop.value)
        vm.removeSongPart(0)
        assertEquals("it follows its part", 0..0, vm.songLoop.value)
        vm.removeSongPart(0)
        assertNull(vm.songLoop.value)
    }

    @Test
    fun theLoopKeepsItsPartsWhenTheSongMoves() {
        val vm = open(song(4, listOf(0, 1, 2, 3)))
        vm.setSongLoop(1..2)
        vm.insertSongPart(0, 3)
        assertEquals("a part before", 2..3, vm.songLoop.value)
        vm.undo()
        assertEquals("↶", 1..2, vm.songLoop.value)
        vm.splitSongPart(2, 1)
        assertEquals("cut in two inside", 1..3, vm.songLoop.value)
        vm.undo()
        assertEquals("the cut undone", 1..2, vm.songLoop.value)
        vm.setSongLoop(2..2)
        vm.moveSongPart(2, 0)
        assertEquals("one part looped, moved", 0..0, vm.songLoop.value)
    }

    @Test
    fun theLoopGoesWhenAVersionTakesItsPartAway() {
        val two = song(2, listOf(0, 1))
        val vm = open(two.withVersionKept(SongVersion.BEFORE_TAKE, 1L).copy(song = List(4) { SongPart(it % 2) }))
        assertEquals(1, vm.project.value.songVersions.size)
        vm.setSongLoop(3..3)
        vm.restoreSongVersion(0)
        assertEquals(2, vm.project.value.song.size)
        assertNull("« Boucle » stays lit on a part that is gone", vm.songLoop.value)
    }

    /** ▶, the take and « Boucle » on parts taken away: ↶ gives them back, unless they were chosen anew since. */
    @Test
    fun undoingARemovalGivesBackWhatWasOnThePart() {
        val vm = open(song(4, listOf(0, 1, 2, 3)))
        vm.playSongPart(2); idle(100)
        vm.togglePlay(); idle(100)
        vm.setRecordTarget(RecordTarget(true, 2))
        vm.setSongLoop(1..2)
        vm.removeSongPart(2)
        assertEquals(1..1, vm.songLoop.value)
        vm.undo()
        assertEquals(1..2, vm.songLoop.value)
        assertEquals(2, vm.playFrom.value)
        assertEquals(2, vm.recordTarget.value.fromPart)
        vm.redo()
        assertEquals(1..1, vm.songLoop.value)
        vm.setSongLoop(0..0)
        vm.undo()
        assertEquals("chosen since", 0..0, vm.songLoop.value)
    }

    /** Several parts changed at once, as many as before: the loop stays on its own. */
    @Test
    fun theLoopDoesNotGrowWhenSeveralPartsChange() {
        val change = SongChange(listOf(0, 1, 2, 3).map { SongPart(it) }, listOf(4, 1, 5, 3).map { SongPart(it) })
        assertEquals(1..1, change.loop(1..1))
        assertEquals(2..3, change.loop(2..3))
    }

    @Test
    fun aVersionPutBackSendsTheTakeToAPartItHas() {
        val two = song(2, listOf(0, 1))
        val vm = open(two.withVersionKept(SongVersion.BEFORE_TAKE, 1L).copy(song = List(4) { SongPart(it % 2) }))
        vm.setRecordTarget(RecordTarget(true, 1))
        idle()
        assertEquals(1, vm.recordTarget.value.fromPart)
        vm.restoreSongVersion(0); idle()
        assertEquals("from the start, as ▶", 0, vm.recordTarget.value.fromPart)
    }

    /** Nothing chosen: ▶ starts at the top, whatever part comes first now; the take, from the part its chip named. */
    @Test
    fun theTopOfTheSongStaysTheStart() {
        val vm = open(song(3, listOf(0, 1, 2)))
        vm.setRecordTarget(RecordTarget(true, 0)); idle()
        vm.moveSongPart(2, 0); idle()
        assertEquals("▶", 0, vm.playFrom.value)
        assertEquals("the take", 1, vm.recordTarget.value.fromPart)
        vm.moveSongPart(0, 2); idle()
        assertEquals("▶, the first part gone last", 0, vm.playFrom.value)
        assertEquals("the take, the first part gone last", 0, vm.recordTarget.value.fromPart)
        vm.playSongPart(0); idle(100)
        vm.togglePlay(); idle(100)
        vm.moveSongPart(2, 0); idle()
        assertEquals("the first part, chosen, is followed", 1, vm.playFrom.value)
    }

    /** « + partie » shows the new part, so ▶ starts there; undone, ▶ starts where it did, not from the last part. */
    @Test
    fun undoingAPartAddedPutsTheStartBack() {
        val vm = open(song(5, listOf(0, 1, 2, 3)))
        vm.newSongPart(false); idle()
        assertEquals(4, vm.playFrom.value)
        vm.undo(); idle()
        assertEquals("back to the top", 0, vm.playFrom.value)
        vm.redo(); idle()
        assertEquals("the new part again", 4, vm.playFrom.value)
        vm.undo(); idle()
        assertEquals("back to the top again", 0, vm.playFrom.value)
        vm.playSongPart(2); idle(100)
        vm.togglePlay(); idle(100)
        vm.newSongPart(false); idle()
        vm.undo(); idle()
        assertEquals("back to the part chosen", 2, vm.playFrom.value)
    }

    /** « Boucle » put out between two edits: neither ↶ lights it again. */
    @Test
    fun anOlderChoiceNeverComesBackOverANewerOne() {
        val vm = open(song(4, listOf(0, 1, 2, 3)))
        vm.setSongLoop(1..2)
        vm.duplicateSongPart(3)
        vm.setSongLoop(null)
        vm.duplicateSongPart(3)
        vm.undo()
        vm.undo()
        assertNull(vm.songLoop.value)
    }

    /** The part playing is removed, then the song is changed elsewhere: each ↶ gives back exactly what it was. */
    @Test
    fun undoingAnotherSongEditLetsTheRemovedPartFinish() {
        val vm = open(song(3, listOf(0, 1, 0, 2), repeats = 8))
        vm.playSongPart(0); idle(200)
        vm.removeSongPart(0); idle(50)
        val was = vm.sessionUi.value
        vm.duplicateSongPart(2); idle(50)
        vm.undo(); idle(50)
        assertEquals("a copy undone", was, vm.sessionUi.value)
        vm.removeSongPart(1); idle(50)
        vm.undo(); idle(50)
        assertEquals("a removal undone", was, vm.sessionUi.value)
        vm.undo(); idle(50)
        assertEquals(0, vm.sessionUi.value.songIndex)
        assertNull(vm.sessionUi.value.removed)
    }

    @Test
    fun aVersionPutBackThenUndoneGivesTheLoopBack() {
        val two = song(2, listOf(0, 1))
        val vm = open(two.withVersionKept(SongVersion.BEFORE_TAKE, 1L).copy(song = List(4) { SongPart(it % 2) }))
        vm.setSongLoop(3..3)
        vm.setRecordTarget(RecordTarget(true, 2)); idle()
        vm.restoreSongVersion(0); idle()
        assertNull(vm.songLoop.value)
        vm.undo(); idle()
        assertEquals(3..3, vm.songLoop.value)
        assertEquals(2, vm.recordTarget.value.fromPart)
    }

    // --- C18-rythme-91 ---

    @Test
    fun aBassMadeAfterAnArpeggioIsPlayedAsWritten() {
        val vm = open(Project())
        vm.applyArpeggio(Progression.Pop)
        vm.applyBassLine(Progression.Pop)
        assertEquals(ArpMode.Off, vm.project.value.synthNotes.performance.arp)
    }

    // --- C18-rythme-225 ---

    private fun chordSong(): Project {
        val chords = NoteClip(64, (0 until 4).flatMap { bar -> listOf(60, 64, 67).map { Note(bar * 384, 96, it) } })
        val base = Project(tempoBpm = 200.0, harmony = Harmony(0, Scale.Major), synthNotes = chords, synthFollowChords = true)
        val a = Scene("A", drums = base.drums.toggle(0, 0), synthNotes = chords)
        val b = Scene("B", drums = base.drums.toggle(0, 8), synthNotes = chords)
        return base.copy(drums = a.drums, scenes = listOf(a, b), song = listOf(SongPart(0), SongPart(1)))
    }

    private fun notes(p: Project) = listOf(0, 1).map { p.switchScene(it).synthNotes.notes }

    /** A knob turned (by MIDI) between two tries: it stays, whatever becomes of the chords; the tries never pile up. */
    @Test
    fun anEditMadeDuringTheTryStaysWhateverBecomesOfTheChords() {
        val some = Progression.entries.filter { it.degrees.distinct().size > 1 }
        val vm = open(chordSong())
        val before = notes(vm.project.value)
        vm.tryProgression(some[1])
        val second = notes(vm.project.value)
        vm.cancelChords()
        vm.tryProgression(some[0])
        vm.session.edit { it.copy(tempoBpm = 133.0) }
        vm.tryProgression(some[1])
        assertEquals("the next try keeps it", 133.0, vm.project.value.tempoBpm, 0.0)
        assertEquals("the tries do not pile up", second, notes(vm.project.value))
        vm.cancelChords()
        assertEquals("the refusal keeps it", 133.0, vm.project.value.tempoBpm, 0.0)
        assertEquals(before, notes(vm.project.value))
        vm.undo()
        assertEquals("its ↶", 200.0, vm.project.value.tempoBpm, 0.0)
        assertEquals("the chords refused never come back", before, notes(vm.project.value))
        vm.redo()
        assertEquals(133.0, vm.project.value.tempoBpm, 0.0)
        assertEquals(before, notes(vm.project.value))
    }

    /** An older ↶ step that happens to hold the chords tried since is not a try: it stays. */
    @Test
    fun anOlderStepWithTheSameChordsIsLeftAlone() {
        val some = Progression.entries.first { it.degrees.distinct().size > 1 }
        val vm = open(chordSong())
        val before = notes(vm.project.value)
        vm.tryProgression(some); vm.applyChords()
        val applied = notes(vm.project.value)
        assertNotEquals(before, applied)
        vm.session.edit { chordSong().copy(name = it.name) }
        vm.tryProgression(some)
        vm.session.edit { it.copy(tempoBpm = 133.0) }
        vm.cancelChords()
        vm.undo()
        assertEquals("the try", before, notes(vm.project.value))
        vm.undo()
        assertEquals("the chords applied before it", applied, notes(vm.project.value))
    }
}
