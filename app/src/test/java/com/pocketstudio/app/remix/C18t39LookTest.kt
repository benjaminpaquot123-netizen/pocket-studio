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

/** C18-remix-179: « Regarder une piste ne range rien dans l'atelier : ses bouts y entrent quand j'y touche. » */
@RunWith(RobolectricTestRunner::class)
class C18t39LookTest {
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
    private fun voiceCutThenDrumsShown(vm: RhythmViewModel = open(), a: StemSet = song("songA", "Chanson A")): CutModel {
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

    /** The bounds of what the workshop has of [stem], and those of the cut screen. */
    private fun onShelf(stem: Int) = shelf().pieces("songA", stem).map { it.start to it.end }.toSet()

    @Test
    fun aPartOnlyLookedAtPutsNothingInTheWorkshopOnComingBack() {
        val vm = open()
        val a = song("songA", "Chanson A")
        voiceCutThenDrumsShown(vm, a)
        idle()
        val again = cutScreen(vm, a)
        assertEquals("« Batterie » was only looked at, the cut screen opened again", emptySet<Pair<Long, Long>>(), onShelf(0))
        // Then a cut on the drums. V1-035 replaces « the pieces shown are the pieces kept »: « J'ouvre l'atelier : je n'y
        // vois que les bouts que j'ai demandés. »
        again.mode = AutoCut.Bars
        again.stem = 0
        if (!again.cutYet) again.firstCuts(AutoCut.Bars, 0L, frames, (0L until 8L).map { it * 96_000L until (it + 1) * 96_000L })
        again.cursor = 48_000L
        assertTrue(again.cutHere())
        assertEquals(setOf(0L to 48_000L, 48_000L to 96_000L), onShelf(0))
    }

    @Test
    fun aSongOnlyLookedAtPutsNothingInTheWorkshopOnComingBack() {
        val vm = open()
        val a = song("songA", "Chanson A")
        vm.useSong(a)
        cutScreen(vm, a).firstCuts(AutoCut.Phrases, 0L, frames, listOf(0L until 480_000L, 480_000L until frames))
        idle()
        cutScreen(vm, a)
        assertEquals("no gesture was made", 0, shelf().pieces("songA").size)
    }

    /** V1-031, with the workshop: another part looked at since the last gesture does not empty ↶. */
    @Test
    fun undoStillTakesBackTheLastCutWhenAnotherPartWasLookedAt() {
        val vm = open()
        val a = song("songA", "Chanson A")
        val voice = voiceCutThenDrumsShown(vm, a).run { cuts.stems.first { it.stem != 0 } }
        idle()
        val again = cutScreen(vm, a)
        assertTrue("↶ is dark", again.canUndo)
        again.undo()
        val back = again.cuts.of(voice.stem)!!.pieces.map { it.start to it.end }
        assertEquals(listOf(0L to 480_000L, 480_000L to frames), back)
        // V1-035: « J'ouvre l'atelier : je n'y vois que les bouts que j'ai demandés. » The phrases found by the screen are the
        // project's alone: the undo is kept there, and takes the pieces cut by hand out of the workshop.
        assertEquals("nothing asked for is left", emptySet<Pair<Long, Long>>(), onShelf(voice.stem))
        idle()
        assertEquals("the undo is kept", back, cutScreen(vm, a).cuts.of(voice.stem)!!.pieces.map { it.start to it.end })
    }

    /** « Un bout » of the voice, its « Fin » moved: the voice is the user's work. Gives the end it had. */
    private fun endMoved(m: CutModel): Long {
        m.mode = AutoCut.Phrases
        m.firstCuts(AutoCut.Phrases, 0L, frames, listOf(0L until 480_000L, 480_000L until frames))
        m.mode = AutoCut.Selection
        m.ensureSpan()
        val was = m.span!!.end
        assertTrue(m.setSpanEdge(end = true, at = 960_000L))
        assertTrue("the end moved", m.span!!.end != was)
        return was
    }

    /** V1-031: ↶ after another tab goes back on the part it was made on, « Un bout » followed to another one meanwhile. */
    @Test
    fun undoGoesBackOnItsOwnPartWhileThePassageFollowsOnAnother() {
        val vm = open()
        val a = song("songA", "Chanson A")
        vm.useSong(a)
        val m = cutScreen(vm, a)
        val voice = m.stem
        val was = endMoved(m)
        idle()
        val again = cutScreen(vm, a).apply { mode = AutoCut.Selection; stem = voice }
        again.switchStem(0)
        assertTrue("↶ is dark", again.canUndo)
        again.undo()
        assertEquals("the screen", was, again.cuts.of(voice)!!.span!!.end)
        // V1-035: « J'ouvre l'atelier : je n'y vois que les bouts que j'ai demandés. » Back where the screen had placed it, the
        // passage is no longer one of them.
        assertEquals("the workshop", emptySet<Pair<Long, Long>>(), onShelf(voice))
        idle()
        assertEquals("the screen opened again", was, cutScreen(vm, a).cuts.of(voice)!!.span!!.end)
    }

    /** C18-remix-179: ↶ of the voice while the drums are looked at puts none of the drums' pieces in the workshop. */
    @Test
    fun undoingAnotherPartPutsNothingOfTheOneLookedAtInTheWorkshop() {
        val vm = open()
        val a = song("songA", "Chanson A")
        vm.useSong(a)
        val m = cutScreen(vm, a)
        endMoved(m)
        m.switchStem(0)
        m.firstCuts(AutoCut.Bars, 0L, frames, (0L until 8L).map { it * 96_000L until (it + 1) * 96_000L })
        m.undo()
        assertEquals("« Batterie » was only looked at", emptySet<Pair<Long, Long>>(), onShelf(0))
    }
}
