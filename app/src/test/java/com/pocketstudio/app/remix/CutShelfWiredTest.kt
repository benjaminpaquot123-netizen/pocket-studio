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

/**
 * Lot 3b (CODE-REMIX-1215): the workshop's shelf, wired to the cut screen as the app opens it ([openCutModel] on the
 * drum machine's own board actions).
 * - A2: « Je coupe une deuxième chanson dans le même projet, je reviens à la première : ses bouts sont là. »
 * - « Ouvrir la découpe sans rien toucher ne range rien dans l'atelier ; envoyer « Un bout » l'y range. »
 * - « Après l'envoi d'« Un bout », bouger une barre fait un nouveau bout : le premier reste dans l'atelier. »
 */
@RunWith(RobolectricTestRunner::class)
class CutShelfWiredTest {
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
        val id = "cut-shelf-${System.nanoTime()}"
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

    @Test
    fun secondSongKeepsFirstSongsCuts() {
        val vm = open()
        val a = song("songA", "Chanson A")
        vm.useSong(a)
        val first = cutScreen(vm, a).apply { mode = AutoCut.Phrases }
        listOf(200_000L, 500_000L).forEach { first.cursor = it; assertTrue(first.cutHere()) }
        val cutA = first.pieces.map { it.start to it.end }
        assertEquals(3, cutA.size)

        val b = song("songB", "Chanson B")
        vm.useSong(b)
        val second = cutScreen(vm, b).apply { mode = AutoCut.Phrases }
        second.cursor = 700_000
        assertTrue(second.cutHere())
        assertEquals("songB", vm.project.value.songCuts.setId)

        vm.useSong(a)
        assertEquals("song A's pieces are back", cutA, cutScreen(vm, a).pieces.map { it.start to it.end })
        assertEquals("Chanson A", shelf().shelf.value.song("songA")?.title)
    }

    @Test
    fun openingKeepsNothingUntilSent() {
        val vm = open()
        val a = song("songA", "Chanson A")
        vm.useSong(a)
        val m = cutScreen(vm, a).apply { mode = AutoCut.Selection }
        m.ensureSpan()
        assertTrue("opening alone keeps nothing in the workshop", shelf().pieces("songA").isEmpty())
        m.sent(m.toSend())
        assertEquals("« Un bout » sent is in the workshop", 1, shelf().pieces("songA").size)
    }

    @Test
    fun oneBoutSentThenMovedMakesAnother() {
        val vm = open()
        val a = song("songA", "Chanson A")
        vm.useSong(a)
        val m = cutScreen(vm, a).apply { mode = AutoCut.Selection }
        m.ensureSpan()
        // Remix code 1215, R1: let go once it arrived (the router's StemBoardState.arrived), not on the send alone.
        val sel = m.toSend().single()
        m.sent(listOf(sel))
        m.arrived(sel)
        val sent = shelf().pieces("songA").single()
        m.cursor = 960_000
        assertTrue(m.setStart())
        val all = shelf().pieces("songA")
        assertEquals("the bars moved make another piece", 2, all.size)
        assertEquals("the piece sent stays as it was", sent.copy(free = true), shelf().shelf.value.piece("songA", sent.id))
    }

    /** A2: the workshop stamps each piece with its identity; that alone is no setting of the user's (no « Annuler » step). */
    @Test
    fun identityStampsAreNoUndoStep() {
        val bare = com.pocketstudio.model.SongCuts("song", listOf(
            com.pocketstudio.model.StemCuts(3, listOf(com.pocketstudio.model.CutPiece(0, 1000), com.pocketstudio.model.CutPiece(1000, 4000)), span = com.pocketstudio.model.CutPiece(0, 1000)),
        ))
        val stamped = bare.copy(stems = bare.stems.map { s ->
            s.copy(pieces = s.pieces.mapIndexed { i, p -> p.copy(id = "p$i", name = "Bout ${i + 1}", color = 2) }, span = s.span?.copy(id = "sp", name = "Bout", color = 4))
        })
        assertTrue("stamps are no setting", !com.pocketstudio.app.rhythm.userCutSetting(bare, stamped))
        assertTrue("forgetting a sent piece is no setting", !com.pocketstudio.app.rhythm.userCutSetting(stamped, bare))
        val moved = stamped.copy(stems = stamped.stems.map { it.copy(span = it.span?.copy(end = 2000)) })
        assertTrue("« Un bout » moved still is one", com.pocketstudio.app.rhythm.userCutSetting(stamped, moved))
    }
}
