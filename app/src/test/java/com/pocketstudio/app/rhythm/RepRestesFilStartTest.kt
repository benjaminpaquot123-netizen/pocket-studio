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

/** C18-rythme-405: « une partie reprise n'est plus le départ. » */
@RunWith(RobolectricTestRunner::class)
class RepRestesFilStartTest {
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

    private fun open(scenes: List<Scene>, song: List<SongPart>): RhythmViewModel {
        NativeEngine.sink = BenchEngine()
        val id = "depart-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects"))
            .save(id, Project(name = id, scenes = scenes, scene = 0, song = song))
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

    /** The start chosen before the part taken back is the one kept. */
    @Test
    fun theStartChosenBeforeComesBack() {
        val vm = parts(4)
        vm.playSongPart(1); pass(300)
        assertEquals(1, vm.sessionUi.value.songIndex)
        vm.playSongPart(3); pass(20)
        vm.playSongPart(3); pass(20)
        assertEquals("taken back", -1, vm.sessionUi.value.queued)
        assertEquals(listOf("song 1"), startOfTheSongButton(vm))
    }

    /** Two parts asked in turn, the second taken back: the first is no longer waited for either. */
    @Test
    fun theLastOfTwoTakenBackLeavesNeither() {
        val vm = parts(4)
        vm.toggleSong(); pass(300)
        vm.playSongPart(2); pass(20)
        vm.playSongPart(3); pass(20)
        vm.playSongPart(3); pass(20)
        assertEquals("taken back", -1, vm.sessionUi.value.queued)
        assertEquals(listOf("song 0"), startOfTheSongButton(vm))
    }
}
