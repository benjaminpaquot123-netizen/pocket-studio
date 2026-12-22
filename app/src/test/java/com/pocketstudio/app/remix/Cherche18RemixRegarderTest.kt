package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone remix (red test, nothing repaired): the workshop, and the parts only looked at in the cut screen. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixRegarderTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))
    private val frames = 30L * BOARD_RATE

    @Before
    fun fresh() {
        CutShelfStore.forget()
        File(app.filesDir, "atelier").deleteRecursively()
    }

    @After
    fun tearDown() {
        CutShelfStore.forget()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
    }

    private fun open(): RhythmViewModel {
        val id = "c18-look-${System.nanoTime()}"
        store.save(id, Project(tempoBpm = 120.0).sanitized().copy(name = id))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    private fun song(id: String, name: String): StemSet {
        val dir = StemStore.dirFor(app, id)
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, name, 30.0, SongInfo(bpm = 120.0, firstBeat = 0.0))
    }

    /** The cut screen of [set], opened as the app opens it. */
    private fun cutScreen(vm: RhythmViewModel, set: StemSet): CutModel =
        openCutModel(StemBoardUi(set.id, set.name, frames, 120.0, 0.0, vm.boardPeaks), vm.stemBoard)

    private fun shelf() = CutShelfStore.of(app)

    /** One cut made on the voice, then « Batterie » shown: its first auto cuts come, as the screen asks them. */
    private fun voiceCutThenDrumsShown(): CutModel {
        val vm = open()
        val a = song("songA", "Chanson A")
        vm.useSong(a)
        val m = cutScreen(vm, a).apply { mode = AutoCut.Phrases }
        val voice = m.stem
        assertTrue("the screen opens on another part than the drums", voice != 0)
        m.firstCuts(AutoCut.Phrases, 0L, frames, listOf(0L until 480_000L, 480_000L until frames))
        assertEquals("the first cuts alone keep nothing", 0, shelf().pieces("songA").size)
        m.cursor = 200_000L
        assertTrue(m.cutHere())
        assertTrue(shelf().pieces("songA", voice).isNotEmpty())
        m.stem = 0
        m.firstCuts(AutoCut.Bars, 0L, frames, (0L until 8L).map { it * 96_000L until (it + 1) * 96_000L })
        return m
    }

    @Test
    fun aPartOnlyLookedAtPutsNothingInTheWorkshop() {
        voiceCutThenDrumsShown()
        assertEquals("« Batterie » was only looked at: its auto cuts are in the workshop", 0, shelf().pieces("songA", 0).size)
    }

    @Test
    fun controlAPartCutByHandIsInTheWorkshop() {
        val m = voiceCutThenDrumsShown()
        m.cursor = 48_000L
        assertTrue(m.cutHere())
        assertTrue(shelf().pieces("songA", 0).isNotEmpty())
    }
}
