package com.pocketstudio.app.remix

import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.PieceUse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Remix code 1215, R2: « Le « Annuler » du bandeau ne reprend que le bout qu'il vient de poser : si autre chose a
 * changé depuis dans le morceau, il ne le défait pas et le dit. »
 * The banner's undo took back the project's last step, whatever it was: a note drawn after the put went instead,
 * and the piece's badge still said « retiré ».
 */
@RunWith(RobolectricTestRunner::class)
class UndoOnlyThePieceTest {
    @get:Rule val tmp = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    /** A host whose project keeps its undo steps: each live pad put is one, [undo] takes the last back unless [locked]. */
    private class StepHost(val inner: WorkshopTestKit.RouterHost) : StemBoardHost by inner {
        val steps = mutableListOf<Any>()
        var locked = false
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double) = putOnLivePad(pcm, name, pad, bpm, 0)
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double, color: Int) {
            inner.putOnLivePad(pcm, name, pad, bpm, color)
            steps += Any()
        }
        override fun takeBack(step: Any?): Boolean {
            if (locked || steps.lastOrNull() !== step) return false
            steps.removeLastOrNull()
            return true
        }
        override fun lastStep(): Any? = steps.lastOrNull()
    }

    private fun setUp(): Triple<CutShelfStore, StepHost, StemBoardRouter> {
        val store = CutShelfStore(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(store, "a", "Chanson A", 2)
        val host = StepHost(WorkshopTestKit.RouterHost(WorkshopTestKit.project(), store))
        return Triple(store, host, StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player()))
    }

    private fun sel(store: CutShelfStore) = store.pieces("a").first().let { StemSelection("a", it.stem, it.start, it.end) }

    @Test
    fun somethingElseDoneSinceIsNotUndone() {
        val (store, host, r) = setUp()
        r.send(sel(store), StemDestination.LivePad(4))
        val other = Any()
        host.steps += other
        r.undoLast()
        assertEquals("the step done after the put stays", other, host.steps.last())
        assertEquals(2, host.steps.size)
        assertEquals(listOf(PieceUse(PieceUse.PAD, pad = 4)), store.pieces("a").first().uses)
        assertNull(r.state.value.landed)
        assertTrue(r.state.value.message.orEmpty().startsWith("Autre chose a changé depuis"))
    }

    @Test
    fun anUndoRefusedKeepsThePieceWhereItIs() {
        val (store, host, r) = setUp()
        r.send(sel(store), StemDestination.LivePad(4))
        host.locked = true
        r.undoLast()
        assertEquals(1, host.steps.size)
        assertEquals(listOf(PieceUse(PieceUse.PAD, pad = 4)), store.pieces("a").first().uses)
        assertNotNull("the banner keeps its undo for later", r.state.value.landed)
        host.locked = false
        r.undoLast()
        assertEquals(0, host.steps.size)
        assertEquals(emptyList<PieceUse>(), store.pieces("a").first().uses)
        assertEquals("Annulé : le bout est retiré.", r.state.value.message)
    }
}
