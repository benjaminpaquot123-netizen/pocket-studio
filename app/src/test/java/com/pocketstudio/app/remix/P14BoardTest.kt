package com.pocketstudio.app.remix

import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.PieceUse
import com.pocketstudio.model.Project
import com.pocketstudio.model.PadSample
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot P-14: « Annuler » after a send, and what is said when the pads are full. */
@RunWith(RobolectricTestRunner::class)
class P14BoardTest {
    @get:Rule val tmp = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    /** A host that keeps the project before each put, as the app does; [undos]: how many steps it still gives back. */
    private class StepHost(val inner: WorkshopTestKit.RouterHost) : StemBoardHost by inner {
        val steps = mutableListOf<Project>()
        var undos = Int.MAX_VALUE
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double) = putOnLivePad(pcm, name, pad, bpm, 0)
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double, color: Int) {
            steps += inner.p
            inner.putOnLivePad(pcm, name, pad, bpm, color)
        }
        override fun takeBack(step: Any?): Boolean {
            if (undos <= 0 || steps.isEmpty() || steps.last() !== step) return false
            undos--
            inner.p = steps.removeAt(steps.lastIndex)
            return true
        }
        override fun lastStep(): Any? = steps.lastOrNull()
    }

    private val store by lazy { CutShelfStore(tmp.newFolder("shelf")).also { WorkshopTestKit.seed(it, "a", "Chanson A", 3) } }
    private val host by lazy { StepHost(WorkshopTestKit.RouterHost(WorkshopTestKit.project(), store)) }
    private val router by lazy { StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player()) }
    private fun sels() = store.pieces("a").map { StemSelection("a", it.stem, it.start, it.end, piece = it.id) }

    /** The bounds of the piece [id] moved on the cut screen by [by] frames at its end. */
    private fun shorten(id: String, by: Long) {
        val cuts = store.cutsOf("a")!!
        val moved = cuts.copy(stems = cuts.stems.map { s -> s.copy(pieces = s.pieces.map { if (it.id == id) it.copy(end = it.end - by) else it }) })
        store.sync(moved, "Chanson A", WorkshopTestKit.FRAMES)
    }

    /** S-42-3: the bounds moved between the send and « Annuler »: the mark goes all the same. */
    @Test
    fun aPieceMovedSinceItWasSentLosesItsMark() {
        val sel = sels().first()
        router.send(sel, StemDestination.LivePad(0))
        assertEquals(listOf(PieceUse.PAD), store.shelf.value.piece("a", sel.piece)!!.uses.map { it.kind })
        shorten(sel.piece, 4_800)
        val moved = store.shelf.value.piece("a", sel.piece)!!
        assertEquals("the piece moved", sel.endFrame - 4_800, moved.end)
        assertEquals("its mark went with it", 1, moved.uses.size)
        router.undoLast()
        assertEquals("on the pads", 0, router.livePads().count { it != null })
        assertEquals("the places the piece says", emptyList<PieceUse>(), store.shelf.value.piece("a", sel.piece)!!.uses)
    }

    /** S-42-3: « Annuler » stopped on its way says how many pieces are taken back, and how many are left. */
    @Test
    fun anUndoStoppedOnItsWaySaysWhatIsLeft() {
        router.sendPieces(sels(), StemDestination.Pad())
        assertEquals("sent", 3, router.livePads().count { it != null })
        host.undos = 1
        router.undoLast()
        assertEquals("on the pads", 2, router.livePads().count { it != null })
        // Lot P-48, S-42-9 « Les phrases qui comptent des bouts ou des briques s'accordent au singulier et au pluriel dans toutes les langues. »
        assertEquals("Annulé : 1 bout en moins. Encore en place : 2 bouts.", router.state.value.message)
    }

    /** S-42-4: the pads are full: the phrases left are the shortest ones, not « les dernières ». */
    @Test
    fun aVoiceOnFullPadsSpeaksOfThePhrasesReallyLeft() {
        val phrases = object : StemEdits {
            override fun cut(stem: Pcm, sel: StemSelection): Pcm = WorkshopTestKit.Edits().cut(stem, sel)
            // The first is the shortest: the two others take the two free pads.
            override fun phrases(stem: Pcm, beatFrames: Long?, max: Int) = listOf(0L until 1_000L, 2_000L until 9_000L, 10_000L until 14_000L)
        }
        val p = WorkshopTestKit.project()
        val taken = (0 until 16).filter { it !in listOf(11, 13) }.fold(p.drums) { d, i -> d.withSample(i, PadSample("s$i.wav", "Son $i")) }
        val r = StemBoardRouter(scope, WorkshopTestKit.RouterHost(p.copy(drums = taken), store), phrases, WorkshopTestKit.Player())
        r.chop("a", VOCALS_STEM, 3)
        // Lot P-48, S-t17remix-2 « J'envoie des bouts sur les pads : l'appli nomme les sons qu'ils remplacent. »
        assertEquals("2 phrases sur les pads 12 et 14. À la place de : Cowbell, Shaker. À jouer dans Sons › Batterie. 1 phrase plus courte est restée de côté.", r.state.value.message)
    }
}
