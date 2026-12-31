package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scale
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.sceneTitle
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** T18-09: what the song's buttons do and say, the app's own engine of the bench playing. */
@RunWith(RobolectricTestRunner::class)
class T1809MorceauVideTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))
    private var opened: RhythmViewModel? = null

    @After
    fun end() {
        opened?.let { vm -> if (vm.transport.value.playing) vm.togglePlay() }
        idle(500)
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
        val id = "t1809-${System.nanoTime()}"
        store.save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        idle(300)
        opened = vm
        return vm
    }

    /** Parts A and B (and C), four bars of chords each, [song] their order. */
    private fun parts(count: Int, song: List<Int>): Project {
        val chords = NoteClip(64, (0 until 4).flatMap { bar -> listOf(60, 64, 67).map { Note(bar * 384, 96, it) } })
        val base = Project(tempoBpm = 200.0, harmony = Harmony(0, Scale.Major), synthNotes = chords, synthFollowChords = true)
        val scenes = List(count) { i -> Scene("${'A' + i}", drums = base.drums.toggle(0, i * 4), synthNotes = chords) }
        return base.copy(drums = scenes[0].drums, scenes = scenes, song = song.map { SongPart(it) })
    }

    private fun titles(p: Project) = p.song.map { p.sceneTitle(it.scene) }

    /** V2-014: « Le morceau est vide, je copie B : le morceau joue A, B et C. » */
    @Test
    fun copyingAPartOfAnEmptySongKeepsEveryPartWritten() {
        val vm = open(parts(2, emptyList()))
        vm.selectScene(1)
        idle(100)
        vm.newSongPart(copy = true)
        idle(100)
        val p = vm.project.value
        assertEquals("A, B, then the copy: ${titles(p)}", listOf(0, 1, 2), p.song.map { it.scene })
        vm.undo()
        idle(100)
        assertEquals("one step takes it all back", emptyList<Int>(), vm.project.value.song.map { it.scene })
    }

    /** V2-014: a part holding only a voice (nothing on its grids) is a part written too. */
    @Test
    fun aPartWithOnlyAVoiceComesIntoTheSongToo() {
        val p = parts(3, emptyList())
        val voice = AudioTrack(0, "Voix", clip = AudioClip("voix.wav", "Voix", seconds = 2.0, scene = 2))
        val vm = open(p.copy(scenes = p.scenes.take(2) + Scene("C"), audioTracks = listOf(voice)))
        vm.newSongPart(copy = true)
        idle(100)
        assertEquals("A, B, the voice's part, then the copy", listOf(0, 1, 2, 3), vm.project.value.song.map { it.scene })
    }

    /** V2-086: « Le morceau est vide, je touche ▶ « Morceau » : un message dit que c'est la partie ouverte qui joue. » */
    @Test
    fun theSongButtonOnAnEmptySongSaysThePartPlays() {
        val vm = open(parts(2, emptyList()))
        vm.selectScene(1)
        idle(100)
        vm.toggleWholeSong()
        waitUntil("nothing plays") { vm.transport.value.playing }
        val said = vm.notice.value.orEmpty()
        assertTrue("the open part is named: « $said »", "vide" in said && "« B »" in said)
    }

    /** V2-105: « Une partie tourne et le morceau est vide : je touche « le morceau », la boucle continue et un message me dit d'y poser une partie. » */
    @Test
    fun theSongButtonLeavesThePartLoopingOnAnEmptySong() {
        val vm = open(parts(2, emptyList()))
        vm.togglePart()
        waitUntil("the part never plays") { vm.transport.value.playing }
        idle(300)
        vm.toggleWholeSong()
        idle(300)
        assertTrue("the loop goes on", vm.transport.value.playing)
        val said = vm.notice.value.orEmpty()
        assertTrue("told to add a part: « $said »", "vide" in said && "ajoute des parties" in said)
        // Still turning, well past one pass of its four bars (4.8 s at 200).
        idle(7_000)
        assertTrue("it is still the loop", vm.transport.value.playing)
        vm.togglePart()
        idle(300)
        assertFalse("« cette partie » stops it", vm.transport.value.playing)
    }

    /** What « le morceau » started itself, a second touch stops, as before. */
    @Test
    fun control_theSongButtonStopsWhatItStarted() {
        val vm = open(parts(1, emptyList()))
        repeat(2) {
            vm.toggleWholeSong()
            waitUntil("nothing plays") { vm.transport.value.playing }
            idle(200)
            vm.toggleWholeSong()
            idle(200)
            assertFalse("stopped by a second touch", vm.transport.value.playing)
        }
    }

    /** V2-032: « J'ouvre une partie pendant la lecture : elle reste ouverte jusqu'à ce que j'en choisisse une autre. » */
    @Test
    fun aPartOpenedWhileTheSongPlaysStaysOpen() {
        val vm = open(parts(3, listOf(0, 1, 2)))
        vm.toggleWholeSong()
        waitUntil("the song never plays") { vm.transport.value.playing && vm.sessionUi.value.songIndex == 0 }
        idle(200)
        vm.showSceneToEdit(2)
        idle(100)
        assertEquals("C is open", 2, vm.project.value.scene)
        waitUntil("the second part never comes") { vm.sessionUi.value.songIndex == 1 }
        idle(300)
        assertEquals("C stays open while B plays", 2, vm.project.value.scene)
        vm.showSceneToEdit(0)
        idle(100)
        assertEquals("another one chosen", 0, vm.project.value.scene)
        vm.toggleWholeSong()
        idle(300)
        assertTrue("the screen follows the song again next time", vm.followSong.value)
    }

    /** V2-032: the part opened, a hit touched in it: it loops under the fingers at once, as when the screens follow. */
    @Test
    fun aHitInThePartOpenedLoopsIt() {
        val vm = open(parts(3, listOf(0, 1, 2)))
        vm.toggleWholeSong()
        waitUntil("the song never plays") { vm.transport.value.playing && vm.sessionUi.value.songIndex == 0 }
        idle(200)
        vm.showSceneToEdit(2)
        idle(100)
        assertFalse("opening it loops nothing", vm.loopPart.value)
        vm.toggleHit(1, 6)
        idle(100)
        assertTrue("« ⟳ Partie » is on", vm.loopPart.value)
        waitUntil("C is never heard") { vm.sceneHeard() == 2 }
    }

    /** V2-032: the same after an empty part was added (« Suivre » already off): the part opened then loops when touched. */
    @Test
    fun aPartOpenedAfterANewOneLoopsWhenTouched() {
        val vm = open(parts(3, listOf(0, 1, 2)))
        vm.toggleWholeSong()
        waitUntil("the song never plays") { vm.transport.value.playing && vm.sessionUi.value.songIndex == 0 }
        vm.newSongPart(copy = false)
        idle(100)
        vm.toggleHit(1, 2)
        idle(100)
        assertFalse("the new part is not looped (DIALOG-35)", vm.loopPart.value)
        vm.showSceneToEdit(2)
        idle(100)
        vm.toggleHit(1, 6)
        idle(100)
        assertTrue("« ⟳ Partie » is on", vm.loopPart.value)
    }

    /** V2-032: a part opened, then an empty one put before the part playing: the song still knows where it is. */
    @Test
    fun aPartPutBeforeTheOnePlayingKeepsItsPlace() {
        val vm = open(parts(3, listOf(0, 1, 2)))
        vm.toggleWholeSong()
        waitUntil("the song never plays") { vm.transport.value.playing && vm.sessionUi.value.songIndex == 0 }
        vm.showSceneToEdit(2)
        vm.newSongPart(copy = false, at = 0)
        assertEquals("A is the second part now", 1, vm.sessionUi.value.songIndex)
        waitUntil("A never ends") { vm.sessionUi.value.songIndex != 1 }
        assertEquals("B follows A", 2, vm.sessionUi.value.songIndex)
    }

    /** V2-106: « Je touche « Nouvelle partie vide » : un message me dit comment l'ajouter au morceau. » */
    @Test
    fun aNewEmptyPartSaysHowToAddItToTheSong() {
        val vm = open(parts(2, listOf(0, 1)))
        vm.newScene()
        idle(100)
        assertEquals("the new part is open", 2, vm.project.value.scene)
        val said = vm.notice.value.orEmpty()
        assertTrue("how to add it: « $said »", "ajouter au morceau" in said && "Structure" in said)
    }

    /** V2-078: « J'entends bien la partie dont je change les accords. » The song playing part A, a chord of B is changed. */
    @Test
    fun theSongPlaysThePartWhoseChordsChange() {
        val vm = open(parts(3, listOf(0, 1, 2)))
        vm.toggleWholeSong()
        waitUntil("the song never plays") { vm.transport.value.playing && vm.sessionUi.value.songIndex == 0 }
        idle(100)
        vm.tryChord(2, 0, 3)
        waitUntil("C is never heard, B is") { vm.sessionUi.value.songIndex != 0 }
        assertEquals("C comes next", 2, vm.sessionUi.value.songIndex)
        // A second chord of the same part: it goes on.
        vm.tryChord(2, 1, 4)
        idle(300)
        assertEquals("still C", 2, vm.sessionUi.value.songIndex)
        assertTrue(vm.transport.value.playing)
    }

    /** V2-078, stopped: the song starts on the part whose chords change. */
    @Test
    fun stoppedTheSongStartsOnThePartWhoseChordsChange() {
        val vm = open(parts(3, listOf(0, 1, 2)))
        vm.tryChord(1, 0, 3)
        waitUntil("nothing plays") { vm.transport.value.playing }
        idle(200)
        assertEquals("B is heard", 1, vm.sceneHeard())
    }

    /** V2-078, two chords touched before the bar line: the second one does not call the part off. */
    @Test
    fun twoChordsInARowStillBringTheirPart() {
        val vm = open(parts(3, listOf(0, 1, 2)))
        vm.toggleWholeSong()
        waitUntil("the song never plays") { vm.transport.value.playing && vm.sessionUi.value.songIndex == 0 }
        vm.tryChord(2, 0, 3)
        idle(40)
        vm.tryChord(2, 1, 4)
        waitUntil("A never ends") { vm.sessionUi.value.songIndex != 0 }
        assertEquals("C comes next", 2, vm.sessionUi.value.songIndex)
    }

    /** V2-078: a chord of B, then one of A (heard now) before the bar line: A goes on, B is not brought in. */
    @Test
    fun backToThePartHeardBeforeTheBarLineKeepsIt() {
        val vm = open(parts(2, listOf(0, 1)))
        vm.togglePart()
        waitUntil("the part never plays") { vm.transport.value.playing }
        idle(200)
        vm.tryChord(1, 0, 3)
        idle(20)
        assertEquals("A is still heard", 0, vm.sceneHeard())
        vm.tryChord(0, 1, 4)
        repeat(60) { idle(100); assertEquals("A is the part heard", 0, vm.sceneHeard()) }
    }

    /** V2-078: the part called has had its turn, the song is on A again: a chord of A does not play A twice. */
    @Test
    fun aChordOfThePartHeardLeavesTheSongGoOn() {
        val vm = open(parts(2, listOf(0, 1)))
        vm.toggleWholeSong()
        waitUntil("the song never plays") { vm.transport.value.playing && vm.sessionUi.value.songIndex == 0 }
        idle(100)
        vm.tryChord(1, 0, 3)
        waitUntil("B is never heard") { vm.sessionUi.value.songIndex == 1 }
        vm.playSongPart(0)
        waitUntil("A never comes back") { vm.sessionUi.value.songIndex == 0 && vm.sessionUi.value.pending == 1 }
        vm.tryChord(0, 0, 4)
        idle(20)
        assertEquals("nothing is queued", -1, vm.sessionUi.value.queued)
        assertEquals("B still comes next", 1, vm.sessionUi.value.pending)
    }

    /** V2-078, « ⟳ Partie » on A: the part whose chords change takes over. */
    @Test
    fun aLoopingPartGivesWayToThePartWhoseChordsChange() {
        val vm = open(parts(2, listOf(0, 1)))
        vm.togglePart()
        waitUntil("the part never plays") { vm.transport.value.playing }
        idle(200)
        vm.tryChord(1, 0, 3)
        waitUntil("B is never heard") { vm.sceneHeard() == 1 }
        assertTrue(vm.transport.value.playing)
        vm.cancelChords()
        idle(100)
        assertNull(vm.chordTry.value)
    }
}
