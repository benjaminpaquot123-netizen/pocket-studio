package com.pocketstudio.app.remix

import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.PieceUse
import com.pocketstudio.model.Project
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

/** Lot C18T-42: « Annuler » takes only the last put back: the piece says of its places what it said before it. */
// S-55-3 (REP-GEL): a Live pad is said by its page and number (« pad A1 »), no more « pad live 1 ».
@RunWith(RobolectricTestRunner::class)
class C18t42AnnulerTest {
    @get:Rule val tmp = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    /** A host that keeps the project before each put, and gives it back on an undo, as the app does. */
    private class StepHost(val inner: WorkshopTestKit.RouterHost) : StemBoardHost by inner {
        val steps = mutableListOf<Project>()
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double) = putOnLivePad(pcm, name, pad, bpm, 0)
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double, color: Int) {
            steps += inner.p
            inner.putOnLivePad(pcm, name, pad, bpm, color)
        }
        override suspend fun putOnNewAudioTrack(pcm: Pcm, name: String, atStep: Int, bpm: Double) = putOnNewAudioTrack(pcm, name, atStep, bpm, 0)
        override suspend fun putOnNewAudioTrack(pcm: Pcm, name: String, atStep: Int, bpm: Double, color: Int): Int? {
            steps += inner.p.copy(name = inner.p.name + ".")
            return inner.putOnNewAudioTrack(pcm, name, atStep, bpm, color)
        }
        override fun takeBack(step: Any?): Boolean {
            if (steps.isEmpty() || steps.last() !== step) return false
            inner.p = steps.removeAt(steps.lastIndex)
            return true
        }
        override fun lastStep(): Any? = steps.lastOrNull()
    }

    private val store by lazy { CutShelfStore(tmp.newFolder("shelf")).also { WorkshopTestKit.seed(it, "a", "Chanson A", 2) } }
    private val host by lazy { StepHost(WorkshopTestKit.RouterHost(WorkshopTestKit.project(), store)) }
    private val router by lazy { StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player()) }
    private val sel by lazy { store.pieces("a").first().let { StemSelection("a", it.stem, it.start, it.end) } }

    private fun uses() = store.pieces("a").first().uses

    private fun undone() {
        router.undoLast()
        assertEquals("Annulé : le bout est retiré.", router.state.value.message)
    }

    @Test
    fun undoingTheSecondPutInTheSamePartKeepsTheBadgeOfTheFirst() {
        router.send(sel, StemDestination.Track(64))
        val first = uses()
        assertEquals(listOf(PieceUse.TRACK), first.map { it.kind })
        router.send(sel, StemDestination.Track(64))
        assertEquals("put twice in the song", 2, host.inner.steps.size)
        undone()
        assertEquals("one put is left in the song, the piece's badge", first, uses())
    }

    @Test
    fun undoingAFourthPutGivesTheThreePlacesBack() {
        (0..2).forEach { router.send(sel, StemDestination.LivePad(it)) }
        val three = uses()
        assertEquals(listOf(0, 1, 2), three.map { it.pad })
        router.send(sel, StemDestination.LivePad(3))
        undone()
        assertEquals("on the pads", 3, router.livePads().count { it != null })
        assertEquals("the places the piece says", three, uses())
    }

    @Test
    fun undoingAPutElsewhereLeavesTheOtherBadge() {
        router.send(sel, StemDestination.LivePad(0))
        val one = uses()
        router.send(sel, StemDestination.Track(64))
        undone()
        assertEquals(one, uses())
    }

    @Test
    fun undoingASecondPadDoesNotMakeTheFirstOneForgotten() {
        router.send(sel, StemDestination.Pad())
        assertEquals(1, router.livePads().count { it != null })
        router.send(sel, StemDestination.LivePad(4))
        undone()
        assertEquals(1, router.livePads().count { it != null })
        router.send(sel, StemDestination.Pad())
        assertEquals("« déjà sur le pad live 1 : pas de copie » ; pads taken", 1, router.livePads().count { it != null })
    }

    @Test
    fun aSecondTouchOnFirstFreePadMakesNoCopy() {
        router.send(sel, StemDestination.Pad())
        router.send(sel, StemDestination.Pad())
        assertEquals(1, router.livePads().count { it != null })
    }

    @Test
    fun theProjectsOwnUndoDoesNotMakeTheFirstPadForgotten() {
        router.send(sel, StemDestination.Pad())
        router.send(sel, StemDestination.LivePad(4))
        // ↶ of the project, not the banner's « Annuler ».
        host.takeBack(host.lastStep())
        assertEquals(1, router.livePads().count { it != null })
        router.send(sel, StemDestination.Pad())
        assertEquals("pads taken", 1, router.livePads().count { it != null })
        assertEquals(" est déjà sur le pad A1 : pas de copie.", router.state.value.message.orEmpty().substringAfter("»"))
    }

    @Test
    fun aPieceOnAPadIsKnownAgainWhenTheAppRestarts() {
        router.send(sel, StemDestination.Pad())
        val again = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        again.send(sel, StemDestination.Pad())
        assertEquals("pads taken", 1, again.livePads().count { it != null })
    }

    @Test
    fun aPadOfBeforeTheRestartSurvivesTheProjectsOwnUndo() {
        router.send(sel, StemDestination.Pad())
        val again = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        again.send(sel, StemDestination.LivePad(4))
        host.takeBack(host.lastStep())
        again.send(sel, StemDestination.Pad())
        assertEquals("pads taken", 1, again.livePads().count { it != null })
    }
}
