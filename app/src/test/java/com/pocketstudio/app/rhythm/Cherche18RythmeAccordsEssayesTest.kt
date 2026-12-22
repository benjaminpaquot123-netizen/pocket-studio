package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Progression
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scale
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.switchScene
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.sin

/** CHERCHE-18, zone « rythme »: chords only tried, while the song plays on or a sound lands; a sound whose track goes. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeAccordsEssayesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))
    private lateinit var id: String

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
        id = "c18-accords-${System.nanoTime()}"
        store.save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        idle(300)
        opened = vm
        return vm
    }

    /** Four bars of C major, on a track that follows the chords; two parts. */
    private fun song(): Project {
        val chords = NoteClip(64, (0 until 4).flatMap { bar -> listOf(60, 64, 67).map { Note(bar * 384, 96, it) } })
        val base = Project(tempoBpm = 200.0, harmony = Harmony(0, Scale.Major), synthNotes = chords, synthFollowChords = true)
        val a = Scene("A", drums = base.drums.toggle(0, 0), synthNotes = chords)
        val b = Scene("B", drums = base.drums.toggle(0, 8), synthNotes = chords)
        return base.copy(drums = a.drums, scenes = listOf(a, b), song = listOf(SongPart(0), SongPart(1)))
    }

    private fun notes(p: Project) = listOf(0, 1).map { p.switchScene(it).synthNotes.notes }

    /** Chords tried, which start the music by themselves, the song playing on into its part [index], the app put away: the notes on the disk. */
    private fun savedAfterATry(index: Int): Pair<List<List<Note>>, List<List<Note>>> {
        val vm = open(song())
        val before = notes(vm.project.value)
        vm.tryProgression(Progression.entries.first { p -> p.degrees.distinct().size > 1 })
        assertNotEquals("the chords tried are heard", before, notes(vm.project.value))
        waitUntil("the song never plays") { vm.transport.value.playing }
        waitUntil("part $index never comes (${vm.sessionUi.value.songIndex})") { vm.sessionUi.value.songIndex == index }
        idle(100)
        assertNotNull("still only tried", vm.chordTry.value)
        runBlocking { vm.flushNow() }
        return before to notes(store.load(id)!!)
    }

    @Test
    fun control_chordsOnlyTriedAreNotSaved() = savedAfterATry(0).let { (before, saved) -> assertEquals(before, saved) }

    @Test
    fun chordsOnlyTriedAreNotSavedWhenTheSongMovesOn() = savedAfterATry(1).let { (before, saved) -> assertEquals(before, saved) }

    /** The first touch starts the whole song; comparing with a second progression must not keep it on its first part. */
    private fun songMovesOnAfter(tries: Int) {
        val vm = open(song())
        val some = Progression.entries.filter { p -> p.degrees.distinct().size > 1 }
        repeat(tries) { i ->
            vm.tryProgression(some[i])
            waitUntil("the song never plays") { vm.transport.value.playing }
            idle(300)
        }
        assertEquals("« ⟳ Partie » went on by itself", false, vm.loopPart.value)
        waitUntil("the second part never comes") { vm.sessionUi.value.songIndex == 1 }
    }

    @Test
    fun control_theSongMovesOnAfterOneTry() = songMovesOnAfter(1)

    @Test
    fun theSongMovesOnAfterASecondTry() = songMovesOnAfter(2)

    /** The whole song already plays when the first progression is touched. */
    @Test
    fun theSongMovesOnWhenItAlreadyPlayed() {
        val vm = open(song())
        vm.toggleWholeSong()
        waitUntil("the song never plays") { vm.transport.value.playing && vm.sessionUi.value.songIndex == 0 }
        vm.tryProgression(Progression.entries.first { p -> p.degrees.distinct().size > 1 })
        idle(300)
        assertEquals("« ⟳ Partie » went on by itself", false, vm.loopPart.value)
    }

    /** One try, refused while the song plays: nothing is left behind. */
    @Test
    fun theSongMovesOnAfterTheChordsAreRefused() {
        val vm = open(song())
        vm.tryProgression(Progression.entries.first { p -> p.degrees.distinct().size > 1 })
        waitUntil("the song never plays") { vm.transport.value.playing }
        idle(300)
        assertEquals(false, vm.loopPart.value)
        vm.cancelChords()
        idle(300)
        assertEquals("« ⟳ Partie » went on by itself", false, vm.loopPart.value)
    }

    private fun horn() = Pcm(FloatArray(24_000 * 2) { i -> sin(i / 2 * 0.05).toFloat() * 0.4f }, 2, 48_000)

    /** A sound sent to the first pad, lands before or while chords are tried; the sheet is then closed with « Annuler ». */
    private fun soundThenChordsRefused(during: Boolean): Pair<RhythmViewModel, List<List<Note>>> {
        val vm = open(song())
        val before = notes(vm.project.value)
        vm.selectPad(0)
        fun landed() = vm.project.value.drums.lanes[0].sample != null
        assertTrue(vm.placeOnPad(horn(), "Klaxon", oneShot = true))
        if (!during) waitUntil("the sound never lands") { landed() }
        vm.tryProgression(Progression.entries.first { p -> p.degrees.distinct().size > 1 })
        waitUntil("the sound never lands") { landed() }
        vm.cancelChords()
        idle(100)
        assertEquals("the chords are given back", before, notes(vm.project.value))
        return vm to before
    }

    @Test
    fun control_theSoundPlacedBeforeTheTryStays() {
        val (vm, before) = soundThenChordsRefused(during = false)
        assertNotNull(vm.project.value.drums.lanes[0].sample)
        vm.undo()
        assertEquals(before, notes(vm.project.value))
    }

    @Test
    fun theSoundLandedDuringTheTryStays() {
        val (vm, _) = soundThenChordsRefused(during = true)
        assertNotNull("the sound said placed is gone (${vm.done.value})", vm.project.value.drums.lanes[0].sample)
    }

    @Test
    fun undoNeverBringsBackRefusedChords() {
        val (vm, before) = soundThenChordsRefused(during = true)
        vm.undo()
        assertEquals("the chords refused come back", before, notes(vm.project.value))
    }

    /** A sound on its way to an audio track, the track removed meanwhile, another one added. */
    @Test
    fun aSoundWhoseTrackIsGoneIsNotPlacedOnAnotherTrack() {
        val vm = open(Project().addAudioTrack("Voix")!!)
        vm.placeOnAudioTrack(horn(), "Klaxon")
        vm.removeAudioTrack(vm.project.value.audioTracks.single().id)
        vm.addAudioTrack()
        waitUntil("the sound never ends") { vm.sampleTask.value !is SampleTask.Busy }
        idle(100)
        assertEquals("the new track is empty", null, vm.project.value.audioTracks.single().clip)
    }

    @Test
    fun control_aSoundGoesToItsTrack() {
        val vm = open(Project().addAudioTrack("Voix")!!)
        vm.placeOnAudioTrack(horn(), "Klaxon")
        waitUntil("the sound never ends") { vm.sampleTask.value !is SampleTask.Busy }
        assertNotNull(vm.project.value.audioTracks.single().clip)
    }
}
