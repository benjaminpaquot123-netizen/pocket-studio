package com.pocketstudio.app.remix

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.remix.WorkshopTestKit.BAR
import com.pocketstudio.app.remix.WorkshopTestKit.FRAMES
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.PieceUse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * V2-045, what T18-03 left: « garde l'ancien » stayed when the piece was put again in the same part and its message
 * gone (6 s) before the cut opened again, or when it was put again in the Live. The real board sends here.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xhdpi")
class RepRestesPlancheGardeAncienTest {
    @get:Rule
    val compose = createComposeRule()

    @get:Rule
    val tmp = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private var shown by mutableStateOf(true)
    private lateinit var store: CutShelfStore
    private lateinit var router: StemBoardRouter
    private lateinit var model: CutModel

    @After
    fun end() = scope.cancel()

    /** A piece in [use], its « Fin » pulled from bar 4 to 5: the place keeps the old one. The screen is then left. */
    private fun pulled(use: PieceUse) {
        store = CutShelfStore(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(store, "a", "Chanson A", 3)
        val piece = store.pieces("a").first { it.start == 2 * BAR }
        listOf(PieceUse(PieceUse.PAD, pad = 4), use).forEach { store.use("a", piece.stem, piece.start, piece.end, it) }
        assertTrue(store.retouch("a", piece.id))
        router = StemBoardRouter(scope, WorkshopTestKit.RouterHost(WorkshopTestKit.project("a"), store), WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        model = CutModel("a", FRAMES, 120.0, 0.0, checkNotNull(store.cutsOf("a")), {}, mode = AutoCut.Selection, shelf = store, title = "Chanson A")
            .also { it.stem = VOCALS_STEM }
        compose.setContent { if (shown) T1803Kit.Screen(router, model, 800, 1f, 411) }
        compose.runOnIdle { assertTrue(model.setSpanEdge(end = true, at = 5 * BAR)) }
        compose.onNodeWithTag("cut_span_uses").assertTextContains("garde l'ancien", substring = true)
        compose.runOnIdle { shown = false }
        compose.waitForIdle()
    }

    /** The piece as it is now, sent from elsewhere (the workshop); its message is gone when the cut opens again. */
    private fun sentThenBack(vararg dest: StemDestination, undo: Boolean = false): String {
        val sp = model.span!!
        dest.forEach { d ->
            compose.runOnIdle { router.send(StemSelection("a", VOCALS_STEM, sp.start, sp.end), d) }
            compose.waitForIdle()
            assertEquals("mise en place: not put, ${router.state.value}", d is StemDestination.Track, router.state.value.landed?.kind == Landing.Kind.TRACK)
        }
        compose.runOnIdle { if (undo) router.undoLast() else router.dismissMessage() }
        compose.waitForIdle()
        compose.runOnIdle { assertEquals(null, router.state.value.landed); shown = true }
        compose.waitForIdle()
        return compose.onNodeWithTag("cut_span_uses").fetchSemanticsNode().config.toString()
    }

    private val chorus = PieceUse(PieceUse.TRACK, part = "Refrain")

    @Test
    fun putAgainInThePartItIsNoLongerOldOnceTheMessageIsGone() {
        pulled(chorus)
        val texts = sentThenBack(StemDestination.Track(64))
        assertTrue(texts, "garde l'ancien" !in texts)
    }

    @Test
    fun putAgainInTheLiveItIsNoLongerOld() {
        pulled(PieceUse(PieceUse.LIVE))
        val texts = sentThenBack(StemDestination.Live)
        assertTrue(texts, "garde l'ancien" !in texts)
    }

    /** Put in another part, the first one still plays the old piece. */
    @Test
    fun putInAnotherPartTheFirstStillKeepsTheOld() {
        pulled(chorus)
        val texts = sentThenBack(StemDestination.Track(0))
        assertTrue(texts, "Refrain garde l'ancien" in texts)
    }

    /** « Annuler » takes the new one off the part: the old one is there again, and said. */
    @Test
    fun undoneThePartKeepsTheOldAgain() {
        pulled(chorus)
        val texts = sentThenBack(StemDestination.Track(64), undo = true)
        assertTrue(texts, "Refrain garde l'ancien" in texts)
    }

    /** Pulled again after that, the part is old again: it plays the piece as it was put last. */
    @Test
    fun pulledAgainThePartIsOldAgain() {
        pulled(chorus)
        sentThenBack(StemDestination.Track(64))
        compose.runOnIdle { assertTrue(model.setSpanEdge(end = true, at = 6 * BAR)) }
        compose.onNodeWithTag("cut_span_uses").assertTextContains("Refrain garde l'ancien", substring = true)
    }

    /** Several pieces laid one after the other in the song: each one's part is up to date too. */
    @Test
    fun putAgainWithAnotherPieceItIsNoLongerOldEither() {
        pulled(chorus)
        val sp = model.span!!
        compose.runOnIdle {
            router.sendPieces(listOf(StemSelection("a", VOCALS_STEM, sp.start, sp.end), StemSelection("a", VOCALS_STEM, 0L, 2 * BAR)), StemDestination.Track(64))
        }
        compose.waitForIdle()
        compose.runOnIdle { router.dismissMessage(); shown = true }
        compose.waitForIdle()
        val texts = compose.onNodeWithTag("cut_span_uses").fetchSemanticsNode().config.toString()
        assertTrue(texts, "garde l'ancien" !in texts)
    }
}
