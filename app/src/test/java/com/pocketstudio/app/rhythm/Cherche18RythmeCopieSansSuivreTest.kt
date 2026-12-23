package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * CHERCHE-18, zone « rythme »: « + Copie » while the song plays with « Suivre » off is one undo step,
 * and a « Jouer à partir de cette partie » taken back no longer decides where the song starts.
 * Red on the frozen code.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeCopieSansSuivreTest {
    @get:Rule
    val pristine = BenchPristineRule()
    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private var opened: RhythmViewModel? = null

    @After
    fun tearDown() {
        opened?.let { if (it.transport.value.playing) it.togglePlay() }
        NativeEngine.sink = null
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun open(scenes: List<Scene>, song: List<SongPart>, voiceOn: Int = -1): RhythmViewModel {
        NativeEngine.sink = BenchEngine()
        val id = "depart-${System.nanoTime()}"
        val voices = if (voiceOn < 0) emptyList() else
            listOf(AudioTrack(0, "Voix", clip = AudioClip("voix.wav", "Voix", seconds = 2.0, start = 0, scene = voiceOn)))
        ProjectStore(File(app.filesDir, "projects"))
            .save(id, Project(name = id, scenes = scenes, scene = 0, song = song).copy(audioTracks = voices))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        opened = vm
        val until = System.currentTimeMillis() + 10_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            pass(20); Thread.sleep(5)
        }
        return vm
    }

    /** ■, then « ▶ le morceau »: the start it takes. */
    private fun startOfTheSongButton(vm: RhythmViewModel): List<String>? {
        assertTrue("it plays", vm.transport.value.playing)
        vm.togglePlay()
        pass(20)
        assertFalse(vm.transport.value.playing)
        vm.playStartsForTest = mutableListOf()
        vm.toggleWholeSong()
        pass(20)
        return vm.playStartsForTest
    }

    private fun parts(n: Int): RhythmViewModel {
        val scenes = List(n) { i -> Scene("${'A' + i}", drums = DrumPattern().toggle(0, i)) }
        return open(scenes, List(n) { SongPart(it) })
    }

    @Test
    fun aCopyWithTheScreensOnTheirPartIsUndoneAtOnce() {
        val vm = parts(2)
        vm.setFollowSong(false)
        vm.toggleSong(); pass(300)
        assertTrue(vm.transport.value.playing)
        assertEquals("the song plays", 0, vm.sessionUi.value.songIndex)
        vm.newSongPart(copy = true); pass(20)
        assertEquals("the copy is in the song", 3, vm.project.value.song.size)
        vm.undo(); pass(20)
        assertEquals("one ↶ takes the copy away", 2, vm.project.value.song.size)
    }

    /** Way 2: an empty part made while playing turns « Suivre » off by itself. */
    @Test
    fun aCopyAfterAnEmptyPartIsUndoneAtOnce() {
        val vm = parts(2)
        vm.toggleSong(); pass(300)
        vm.newSongPart(copy = false); pass(20)
        assertFalse("« Suivre » went off by itself", vm.followSong.value)
        assertEquals(3, vm.project.value.song.size)
        vm.toggleHit(0, 4)
        vm.newSongPart(copy = true); pass(20)
        assertEquals("the copy is in the song", 4, vm.project.value.song.size)
        vm.undo(); pass(20)
        assertEquals("one ↶ takes the copy away", 3, vm.project.value.song.size)
    }

    /** Controls: stopped, and playing with the screens that follow. */
    @Test
    fun control_aCopyMadeStoppedIsUndoneAtOnce() {
        val vm = parts(2)
        vm.setFollowSong(false)
        vm.newSongPart(copy = true); pass(20)
        assertEquals(3, vm.project.value.song.size)
        vm.undo(); pass(20)
        assertEquals(2, vm.project.value.song.size)
    }

    @Test
    fun control_aCopyWithTheScreensFollowingIsUndoneAtOnce() {
        val vm = parts(2)
        vm.toggleSong(); pass(300)
        vm.newSongPart(copy = true); pass(20)
        assertEquals(3, vm.project.value.song.size)
        vm.undo(); pass(20)
        assertEquals(2, vm.project.value.song.size)
    }

    @Test
    fun aPartTakenBackIsNoLongerTheStart() {
        val vm = parts(3)
        vm.toggleSong(); pass(300)
        assertEquals(0, vm.sessionUi.value.songIndex)
        vm.playSongPart(2); pass(20)
        assertEquals("« ensuite »", 2, vm.sessionUi.value.queued)
        vm.playSongPart(2); pass(20)
        assertEquals("taken back", -1, vm.sessionUi.value.queued)
        assertEquals("« ▶ le morceau »", listOf("song 0"), startOfTheSongButton(vm))
    }

    @Test
    fun control_aPartStillWaitingIsTheStart() {
        val vm = parts(3)
        vm.toggleSong(); pass(300)
        vm.playSongPart(2); pass(20)
        assertEquals(listOf("song 2"), startOfTheSongButton(vm))
    }
}
