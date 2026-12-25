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
 * C18-rythme-372 and 373: where « ▶ le morceau » starts after a listen the app began by itself,
 * and a part loop never survives a listen of the song from a take.
 */
@RunWith(RobolectricTestRunner::class)
class C18t83DepartMorceauTest {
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

    /** Twelve calm parts, a build-up, a Drop: made with the buttons, like a song of the assistant. */
    private fun lateDrop(): RhythmViewModel {
        val vm = open(listOf(Scene("A")), emptyList())
        vm.toggleHit(0, 0); vm.duplicateScene(); vm.toggleHit(0, 4); vm.duplicateScene(); vm.toggleHit(0, 8)
        vm.renameScene(1, "Montée"); vm.renameScene(2, "Drop"); vm.selectScene(0)
        repeat(12) { vm.addSongPart(0) }
        vm.addSongPart(1); vm.addSongPart(2)
        pass(20)
        return vm
    }

    private fun twoParts() = open(listOf(Scene("A"), Scene("B")), listOf(SongPart(0), SongPart(1)))

    @Test
    fun afterTheFirstListenTheSongButtonStartsAtBarOne() {
        val vm = lateDrop()
        vm.listenFromDrop()
        pass(20)
        assertTrue("the listen starts late in the song", vm.playFrom.value > 0)
        assertEquals("« ▶ le morceau »", listOf("song 0"), startOfTheSongButton(vm))
    }

    @Test
    fun afterTheLoopTakenOffTheSongButtonStartsAtBarOne() {
        val vm = twoParts()
        vm.selectScene(1)
        vm.togglePart()
        vm.setLoopPart(false)
        pass(20)
        assertEquals("« ▶ le morceau »", listOf("song 0"), startOfTheSongButton(vm))
    }

    /** Control: a part touched while the loop plays is chosen by hand, and stays the start. */
    @Test
    fun control_aPartTouchedDuringTheLoopIsKept() {
        val vm = twoParts()
        vm.togglePart()
        pass(20)
        vm.playSongPart(1)
        pass(20)
        assertEquals(listOf("song 1"), startOfTheSongButton(vm))
    }

    /** Controls: a loop only, then a real « Jouer depuis… », which stays. */
    @Test
    fun control_afterAPartLoopTheSongButtonStartsAtBarOne() {
        val vm = twoParts()
        vm.selectScene(1)
        vm.togglePart()
        pass(20)
        assertEquals(listOf("song 0"), startOfTheSongButton(vm))
    }

    @Test
    fun control_aPartChosenByHandIsKept() {
        val vm = twoParts()
        vm.playSongPart(1)
        pass(20)
        assertEquals(listOf("song 1"), startOfTheSongButton(vm))
    }

    /** The loop taken off with the music stopped says nothing about a part touched later. */
    @Test
    fun aPartTouchedAfterTheLoopWasTakenOffInSilenceIsKept() {
        val vm = twoParts()
        vm.setLoopPart(true)
        vm.setLoopPart(false)
        vm.toggleAlone(AloneTarget.ofKey("pad:0"))
        pass(20)
        vm.playSongPart(1)
        pass(20)
        assertEquals(listOf("song 1"), startOfTheSongButton(vm))
    }

    private fun fromMyTake(loop: Boolean): RhythmViewModel {
        val vm = open(listOf(Scene("A"), Scene("B")), listOf(SongPart(0), SongPart(1)), voiceOn = 1)
        if (loop) { vm.selectScene(1); vm.togglePart(); pass(20); vm.togglePart(); pass(20) }
        assertFalse(vm.transport.value.playing)
        vm.playFromTake(0)
        pass(20)
        assertTrue(vm.transport.value.playing)
        assertEquals("the song plays from the take's part", 1, vm.sessionUi.value.songIndex)
        return vm
    }

    @Test
    fun theSongButtonStopsTheSongStartedFromMyTake() {
        val vm = fromMyTake(loop = true)
        vm.toggleWholeSong()
        pass(20)
        assertFalse("the song plays, its button stops it", vm.transport.value.playing)
    }

    @Test
    fun control_withoutALoopBeforeItsButtonStopsIt() {
        val vm = fromMyTake(loop = false)
        vm.toggleWholeSong()
        pass(20)
        assertFalse(vm.transport.value.playing)
    }

    /** Part B lasts twice its scene; what comes after it once the song starts from the take. */
    private fun nextAfterMyTake(loop: Boolean): Int? {
        val probe = Project(scenes = listOf(Scene("A"), Scene("B"), Scene("C")))
        val vm = open(probe.scenes, listOf(SongPart(0), SongPart(1, bars = 2 * probe.sceneSteps(1) / 16), SongPart(2)), voiceOn = 1)
        if (loop) { vm.selectScene(1); vm.togglePart(); pass(20); vm.togglePart(); pass(20) }
        vm.playFromTake(0)
        repeat(20) { pass(20) }
        assertEquals(1, vm.sessionUi.value.songIndex)
        return vm.sessionUi.value.pending
    }

    @Test
    fun theSongStartedFromMyTakeGoesOnToTheNextPart() = assertEquals("next part", 2, nextAfterMyTake(loop = true))

    @Test
    fun control_withoutALoopBeforeTheSongGoesOn() = assertEquals("next part", 2, nextAfterMyTake(loop = false))

    /** A Live take written over the song, then « ⟳ Partie » lit again before « Écouter ». */
    @Test
    fun theSongListenedToFromMyLiveTakeLeavesThePartLoop() {
        val vm = twoParts()
        // The take is written without an engine (its clock is the test's), then listened to with it.
        val engine = NativeEngine.sink
        NativeEngine.sink = null
        vm.toggleWholeSong(); pass(20)
        vm.takeClockForTest = 5; vm.togglePerformance()
        vm.takeClockForTest = 16; vm.tickPerformance()
        vm.launchPad(SongPart.DRUMS, 1); vm.liveLaunchedForTest(LiveSlots.DRUMS, 1, 32)
        vm.takeClockForTest = 40; vm.togglePerformance()
        assertTrue("the take is written", vm.take.value is com.pocketstudio.app.live.TakeUi.Done)
        if (vm.transport.value.playing) { vm.togglePlay(); pass(20) }
        NativeEngine.sink = engine
        vm.togglePart(); pass(20); vm.togglePart(); pass(20)
        assertTrue("the loop stays lit", vm.loopPart.value)
        vm.listenPerformance()
        pass(20)
        assertTrue(vm.transport.value.playing)
        assertFalse("the song plays, the part loop is off", vm.loopPart.value)
        vm.toggleWholeSong()
        pass(20)
        assertFalse("the song plays, its button stops it", vm.transport.value.playing)
    }
}
