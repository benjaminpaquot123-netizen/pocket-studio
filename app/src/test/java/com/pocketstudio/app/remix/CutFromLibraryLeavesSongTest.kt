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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * A8 (CODE-REMIX-1215): « Depuis Ma bibliothèque, « Découper « X » » ouvre la découpe sans changer la chanson du
 * projet et sans feuille d'import. » The song is cut apart ([RhythmViewModel.cutApart]): its pieces go to the
 * workshop only; the project's song and its cuts stay as they were. Replaces the import behind the scenes that
 * `AppRoot`'s `cutSong` made (audit ultra round 1, n° 1: `useSong(asSource = true)`, or the import sheet).
 */
@RunWith(RobolectricTestRunner::class)
class CutFromLibraryLeavesSongTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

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
        val id = "cut-apart-${System.nanoTime()}"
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

    private fun shelf() = CutShelfStore.of(app)

    /** « Découper » on [set] from the library, then one cut in its cut screen, as the app opens it. */
    private fun cutApart(vm: RhythmViewModel, set: StemSet): CutModel {
        vm.cutApart(set)
        idle()
        val board = vm.apartBoard.value
        assertNotNull("the cut screen opens on « ${set.name} »", board)
        assertEquals(set.id, board!!.setId)
        assertEquals("the song's length", 30L * BOARD_RATE, board.frames)
        val m = openCutModel(board, vm.stemBoard).apply { mode = AutoCut.Phrases }
        m.cursor = 300_000
        assertTrue(m.cutHere())
        return m
    }

    @Test
    fun noSongInTheProjectStaysSo() {
        val vm = open()
        val b = song("libB", "Chanson B")
        cutApart(vm, b)
        assertNull("no song came into the project", vm.project.value.remix.setId)
        assertTrue("the project keeps no cuts of a song it does not have", vm.project.value.songCuts.stems.isEmpty())
        assertEquals("the pieces are in the workshop", 2, shelf().pieces("libB").size)
        vm.closeApart()
        assertNull("closed, the song apart is gone", vm.apartBoard.value)
    }

    @Test
    fun anotherSongInTheProjectStaysThere() {
        val vm = open()
        val a = song("libA", "Chanson A")
        vm.useSong(a)
        val mine = openCutModel(StemBoardUi(a.id, a.name, 30L * BOARD_RATE, 120.0, 0.0, vm.boardPeaks), vm.stemBoard)
            .apply { mode = AutoCut.Phrases }
        mine.cursor = 500_000
        assertTrue(mine.cutHere())
        val cutsA = vm.project.value.songCuts
        assertEquals("libA", cutsA.setId)

        val b = song("libB", "Chanson B")
        cutApart(vm, b)
        assertEquals("the project's song stays", "libA", vm.project.value.remix.setId)
        assertEquals("its cuts stay as they were", cutsA, vm.project.value.songCuts)
        assertEquals("B's pieces are in the workshop", 2, shelf().pieces("libB").size)
        assertEquals("A's pieces too", 2, shelf().pieces("libA").size)
    }

    @Test
    fun theProjectsOwnSongOpensItsBoard() {
        val vm = open()
        val a = song("libA", "Chanson A")
        vm.useSong(a)
        vm.cutApart(a)
        assertNull("the project's song is no song apart (its own board opens)", vm.apartBoard.value)
        assertEquals("libA", vm.project.value.remix.setId)
    }
}
