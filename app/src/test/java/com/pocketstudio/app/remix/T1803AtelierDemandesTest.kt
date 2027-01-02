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

/** V1-035: « J'ouvre l'atelier : je n'y vois que les bouts que j'ai demandés. » */
@RunWith(RobolectricTestRunner::class)
class T1803AtelierDemandesTest {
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
        val id = "t1803-${System.nanoTime()}"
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

    private val bars = (0L until 8L).map { it * 96_000L until (it + 1) * 96_000L }

    private fun bounds(pieces: List<com.pocketstudio.model.CutPiece>) = pieces.map { it.start to it.end }

    /** The pieces the workshop has of the drums, and every piece it has of the song. */
    private fun drums() = shelf().pieces("songA", 0).map { it.start to it.end }.sortedBy { it.first }

    private fun all() = shelf().pieces("songA").size

    /** « Batterie » shown: the screen makes its bars by itself. */
    private fun drumsShown(vm: RhythmViewModel, a: StemSet): CutModel {
        vm.useSong(a)
        return cutScreen(vm, a).apply {
            mode = AutoCut.Bars
            stem = 0
            firstCuts(AutoCut.Bars, 0L, frames, bars)
        }
    }

    private fun CutModel.cutAt(at: Long) {
        cursor = at
        assertTrue(cutHere())
    }

    private val halves = listOf(0L to 48_000L, 48_000L to 96_000L)

    @Test
    fun onlyThePiecesIMadeAreInTheWorkshop() {
        val m = drumsShown(open(), song("songA", "Chanson A"))
        m.cutAt(48_000L)
        assertEquals("the two halves cut by hand, none of the seven bars the screen made", halves, drums())
        assertEquals(2, all())
        assertEquals("the screen still shows them all", 9, m.pieces.size)
    }

    @Test
    fun theDrumsOnlyLookedAtPutNothing() {
        val m = drumsShown(open(), song("songA", "Chanson A"))
        m.cursor = 48_000L
        m.stem = VOCALS_STEM
        m.firstCuts(AutoCut.Phrases, 0L, frames, listOf(0L until 480_000L, 480_000L until frames))
        m.cutAt(200_000L)
        assertEquals(emptyList<Pair<Long, Long>>(), drums())
        assertEquals("the two halves of the phrase cut", 2, all())
    }

    @Test
    fun comingBackShowsEveryPieceAndPutsNoMoreInTheWorkshop() {
        val vm = open()
        val a = song("songA", "Chanson A")
        val m = drumsShown(vm, a)
        m.cutAt(48_000L)
        val shown = bounds(m.pieces)
        idle()
        val again = cutScreen(vm, a).apply { mode = AutoCut.Bars; stem = 0 }
        assertEquals("the pieces are where I left them", shown, bounds(again.pieces))
        assertEquals("opening puts nothing more in the workshop", halves, drums())
        assertTrue("↶ still takes back the cut", again.canUndo)
        again.cutAt(4 * 96_000L + 48_000L)
        assertEquals(halves + listOf(384_000L to 432_000L, 432_000L to 480_000L), drums())
        again.undo()
        again.undo()
        assertEquals("both cuts taken back: nothing asked for is left", emptyList<Pair<Long, Long>>(), drums())
        assertEquals(bars.map { it.first to it.last + 1 }, bounds(again.pieces))
    }

    @Test
    fun thePiecesOfTheMenuAreAskedFor() {
        val m = drumsShown(open(), song("songA", "Chanson A"))
        assertTrue(m.applyAuto(AutoCut.Bars, 0L, frames, bars.take(3)))
        assertEquals(bars.take(3).map { it.first to it.last + 1 }, drums())
    }

    @Test
    fun aPieceSentIsAskedForAloneAndStaysAfterAnUndo() {
        val m = drumsShown(open(), song("songA", "Chanson A"))
        m.cutAt(48_000L)
        m.toggleChosen(4)
        assertEquals("a tick asks for nothing", halves, drums())
        val sel = m.selection(4)!!
        m.sent(listOf(sel))
        assertEquals(halves + (sel.startFrame to sel.endFrame), drums())
        m.undo()
        assertEquals("the cut is taken back, the piece sent stays", listOf(sel.startFrame to sel.endFrame), drums())
    }

    /** « Un bout », placed by the screen: in the workshop once moved, not before. */
    @Test
    fun thePassageThatTheScreenPlacedIsNotInTheWorkshop() {
        val m = drumsShown(open(), song("songA", "Chanson A"))
        assertTrue("the screen placed a passage", m.span != null)
        m.cutAt(3 * 96_000L + 48_000L)
        assertEquals("the halves alone, not the passage", listOf(288_000L to 336_000L, 336_000L to 384_000L), drums())
        m.mode = AutoCut.Selection
        assertTrue(m.setSpanEdge(end = true, at = 192_000L))
        val s = m.span!!
        assertTrue("moved, it is mine", (s.start to s.end) in drums())
        assertEquals(3, all())
    }

    /** 64 pieces at most on a track: those asked for in another project come before the ones the screen only placed. */
    @Test
    fun thePiecesAskedForInAnotherProjectComeBeforeThePlacedOnes() {
        val a = song("songA", "Chanson A")
        val vm = open()
        vm.useSong(a)
        val dense = (0L until 64L).map { it * 12_000L until (it + 1) * 12_000L }
        fun shown(v: RhythmViewModel) = cutScreen(v, a).apply { mode = AutoCut.Attacks; stem = 0 }
        shown(vm).apply { firstCuts(AutoCut.Attacks, 0L, frames, dense); toggleChosen(0) }
        idle()
        waitUntil("the project keeps what the screen showed") { vm.project.value.songCuts.of(0)?.pieces?.size == 64 }
        val late = (0L until 15L).map { 1_000_000L + it * 12_000L to 1_000_000L + (it + 1) * 12_000L }
        shelf().sync(com.pocketstudio.model.SongCuts("songA", listOf(com.pocketstudio.model.StemCuts(0, late.map { com.pocketstudio.model.CutPiece(it.first, it.second) }))), "Chanson A", frames)
        val again = shown(vm)
        assertEquals("every piece asked for is on the screen", late, bounds(again.pieces).filter { it.first >= 1_000_000L })
        assertTrue(again.pieces.size <= 64)
        again.toggleChosen(0)
        assertEquals("and still in the workshop", late, drums())
    }
}
