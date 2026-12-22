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

/** CHERCHE-18, zone « rythme »: « Depuis ma prise » and « Tout le morceau » look for a part where the take is heard. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeDepuisPriseTest {
    @get:Rule
    val pristine = BenchPristineRule()
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /** Scenes A and B, a voice of one bar kept on [scene], and [song]. */
    private fun open(scene: Int, song: List<SongPart>): RhythmViewModel {
        NativeEngine.sink = BenchEngine()
        val id = "prise-${System.nanoTime()}"
        val voice = AudioTrack(0, "Voix", clip = AudioClip("voix.wav", "Voix", seconds = 2.0, start = 0, scene = scene))
        ProjectStore(File(app.filesDir, "projects"))
            .save(id, Project(name = id, scenes = listOf(Scene("A"), Scene("B")), scene = 0, song = song).copy(audioTracks = listOf(voice)))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 10_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            pass(20); Thread.sleep(5)
        }
        assertEquals(scene, vm.project.value.audioTracks.single().clip?.scene)
        return vm
    }

    private fun played(vm: RhythmViewModel): Int {
        vm.playFromTake(0)
        pass(20)
        assertTrue("nothing plays", vm.transport.value.playing)
        return vm.sessionUi.value.songIndex
    }

    private fun placed(vm: RhythmViewModel): Int {
        vm.setAudioSong(0, true)
        pass(20)
        val clip = vm.project.value.audioTracks.single().clip!!
        assertTrue(clip.song)
        return clip.start
    }

    /** The voice cut in the first part with the app's own gesture. */
    private fun cutInPartOne(): RhythmViewModel {
        val vm = open(0, listOf(SongPart(0), SongPart(0)))
        vm.togglePartTrack(0, SongPart.audio(0))
        pass(20)
        val p = vm.project.value
        assertFalse("cut in part 1", p.audioPlays(0, p.song[0]))
        assertTrue("heard in part 2", p.audioPlays(0, p.song[1]))
        return vm
    }

    /** The first row launches the voice of B over A, as a Live take writes it. */
    private fun launchedOverA(): RhythmViewModel {
        val vm = open(1, listOf(SongPart(0), SongPart(0, play = mapOf(SongPart.audio(0) to 1))))
        val p = vm.project.value
        assertFalse("not in part 1", p.audioPlays(0, p.song[0]))
        assertTrue("heard in part 2", p.audioPlays(0, p.song[1]))
        return vm
    }

    @Test
    fun control_aTakeHeardInItsFirstPart() {
        assertEquals(0, played(open(0, listOf(SongPart(0), SongPart(0)))))
        assertEquals(0, placed(open(0, listOf(SongPart(0), SongPart(0)))))
    }

    @Test
    fun control_aTakeOfTheSecondScene() {
        assertEquals(1, played(open(1, listOf(SongPart(0), SongPart(1)))))
        assertEquals(16, placed(open(1, listOf(SongPart(0), SongPart(1)))))
    }

    @Test
    fun fromMyTakeStartsWhereTheTakeIsHeard() = assertEquals("part played", 1, played(cutInPartOne()))

    @Test
    fun theWholeSongKeepsTheTakeHeard() {
        val vm = cutInPartOne()
        val at = placed(vm)
        val p = vm.project.value
        assertTrue("the take now starts in a part where its track is cut (step $at)", p.audioPlays(0, p.song[p.partAt(at)]))
    }

    @Test
    fun fromMyTakeFindsTheVoiceLaunchedOverAnotherScene() = assertEquals("part played", 1, played(launchedOverA()))

    @Test
    fun theWholeSongFindsTheVoiceLaunchedOverAnotherScene() = assertEquals("step", 16, placed(launchedOverA()))
}
