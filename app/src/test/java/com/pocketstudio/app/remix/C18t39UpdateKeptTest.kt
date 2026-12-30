package com.pocketstudio.app.remix

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.remix.WorkshopTestKit.BAR
import com.pocketstudio.app.remix.WorkshopTestKit.FRAMES
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PieceUse
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlin.coroutines.EmptyCoroutineContext

/** C18-remix-62: « Tant que le pad joue l'ancien bout, l'écran me propose de le mettre à jour, même si je suis sorti entre-temps. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t39UpdateKeptTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun theUpdateIsStillOfferedAfterLeavingTheCut() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 3)
        val piece = board.store.pieces("a").first { it.start == 2 * BAR }
        board.store.use("a", piece.stem, piece.start, piece.end, PieceUse(PieceUse.PAD, pad = 4))
        assertTrue(board.store.retouch("a", piece.id))
        val model = CutModel("a", FRAMES, 120.0, 0.0, board.savedCuts("a", FRAMES), {}, mode = AutoCut.Selection, shelf = board.store, title = "Chanson A")
            .also { it.stem = VOCALS_STEM }
        val peaks = StemPeakSource { _ -> StemPeaks.of(FRAMES, 1) { _, count -> FloatArray(count) { 0.3f } } }
        val ui = StemBoardUi("a", "Chanson A", FRAMES, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        val shown = mutableStateOf(true)
        compose.setContent { PocketStudioTheme { if (shown.value) CutScreen(ui, board, onClose = {}, model = model) } }
        compose.runOnIdle { assertTrue(model.setSpanEdge(end = true, at = 5 * BAR)) }
        compose.onNodeWithTag("cut_span_update").assertExists()
        // « Retour », then « Retoucher » again: the pad still plays the old bounds.
        compose.runOnIdle { shown.value = false }
        compose.waitForIdle()
        compose.runOnIdle { shown.value = true }
        compose.waitForIdle()
        compose.onNodeWithTag("cut_span_uses").assertExists()
        assertTrue("nothing was sent to the pad", board.sent.isEmpty())
        compose.onNodeWithTag("cut_span_update").assertExists()
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    /** The app's side, each sound put on a pad in a file of its own, as the app does. */
    private class Host(val real: WorkshopTestKit.RouterHost) : StemBoardHost by real {
        private var made = 0
        var busy = false
        override fun busy() = busy
        /** The next sound waits for it, as on the phone. */
        var gate: kotlinx.coroutines.CompletableDeferred<Unit>? = null
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double) = putOnLivePad(pcm, name, pad, bpm, 0)
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double, color: Int) {
            gate?.await()
            real.putOnLivePad(pcm, name, pad, bpm, color)
            real.p = real.p.copy(live = real.p.live.with(pad, LiveClip("made${made++}.wav", name, color = color)))
        }
    }

    /** The cut screen on a piece pad 5 plays, opened anew by [open] each time, as the app does after another tab. */
    private inner class Visit {
        val store = CutShelfStore(tmp.newFolder("shelf2"))
        val host: Host
        val board: StemBoardRouter
        val ui = StemBoardUi("a", "Chanson A", FRAMES, 120.0, 0.0,
            StemPeakSource { _ -> StemPeaks.of(FRAMES, 1) { _, count -> FloatArray(count) { 0.3f } } }, peaksContext = EmptyCoroutineContext)
        val shown = mutableStateOf<CutModel?>(null)

        init {
            WorkshopTestKit.seed(store, "a", "Chanson A", 3)
            val piece = store.pieces("a").first { it.start == 2 * BAR }
            store.use("a", piece.stem, piece.start, piece.end, PieceUse(PieceUse.PAD, pad = 4).of("first.wav"))
            assertTrue(store.retouch("a", piece.id))
            val p: Project = WorkshopTestKit.project("a").let { it.copy(live = it.live.withAt(4, LiveClip("first.wav", "Voix"))) }
            host = Host(WorkshopTestKit.RouterHost(p, store))
            board = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
            compose.setContent { PocketStudioTheme { shown.value?.let { m -> CutScreen(ui, board, onClose = {}, model = m) } } }
        }

        fun open(): CutModel {
            compose.runOnIdle { shown.value = null }
            compose.waitForIdle()
            compose.runOnIdle { shown.value = openCutModel(ui, board).also { it.stem = VOCALS_STEM; it.mode = AutoCut.Selection } }
            compose.waitForIdle()
            return shown.value!!
        }

        fun offered() = compose.onAllNodesWithTag("cut_span_update").fetchSemanticsNodes().size
        // V2-046 (replaces the scroll to the button): « Je change un bout déjà posé : « Mettre à jour aussi » est visible sans défiler. »
        fun update() { compose.onNodeWithTag("cut_span_update").assertIsDisplayed().performClick(); compose.waitForIdle() }
        fun onPad() = host.real.p.live.at(4)!!.file
    }

    @Test
    fun theUpdateIsStillOfferedByAScreenOpenedAnew() {
        val v = Visit()
        val m = v.open()
        compose.runOnIdle { assertTrue(m.setSpanEdge(end = true, at = 5 * BAR)) }
        compose.waitForIdle()
        assertEquals(1, v.offered())
        v.open()
        assertEquals("the pad still plays the old bounds", 1, v.offered())
    }

    /** « Annuler » of the project gives the pad its old sound back: the update is offered again, and goes through. */
    @Test
    fun theUpdateIsOfferedAgainOnceItIsUndone() {
        val v = Visit()
        val m = v.open()
        compose.runOnIdle { assertTrue(m.setSpanEdge(end = true, at = 5 * BAR)) }
        compose.waitForIdle()
        val before = v.host.real.p
        v.update()
        assertTrue("the pad was not brought up to date", v.onPad() != "first.wav")
        assertEquals(0, v.offered())
        val after = v.host.real.p
        v.host.real.p = before
        v.open()
        assertEquals("the pad plays the old sound again", 1, v.offered())
        // « Rétablir »: up to date again.
        v.host.real.p = after
        v.open()
        assertEquals("the pad plays the new sound again", 0, v.offered())
        v.host.real.p = before
        v.open()
        v.update()
        assertTrue("the update offered was refused: ${v.board.state.value.message}", v.onPad() != "first.wav")
    }

    /** C18-remix-24: asked again after « Annuler » and refused: the first arrival, seen again on coming back, is not this one's. */
    @Test
    fun anUpdateRefusedAfterAnUndoneOneIsStillOfferedOnComingBack() {
        val v = Visit()
        val m = v.open()
        compose.runOnIdle { assertTrue(m.setSpanEdge(end = true, at = 5 * BAR)) }
        compose.waitForIdle()
        val before = v.host.real.p
        v.update()
        v.host.real.p = before
        v.open()
        v.host.busy = true
        v.update()
        assertEquals("another sound was being made: refused", "first.wav", v.onPad())
        v.open()
        assertEquals("the pad still plays the old sound", 1, v.offered())
    }

    /** C18-remix-24: « Mettre à jour aussi » touched while « Sur un pad » is being prepared: what arrives is that send, not the update. */
    @Test
    fun aSendUnderWayIsNotTakenForTheUpdate() {
        val v = Visit()
        val m = v.open()
        compose.runOnIdle { assertTrue(m.setSpanEdge(end = true, at = 5 * BAR)) }
        compose.waitForIdle()
        val sent = m.span!!
        val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        v.host.gate = gate
        compose.onNodeWithTag("cut_to_pads").performClick()
        compose.waitForIdle()
        assertTrue("« Sur un pad » is being prepared", v.board.state.value.busy != null)
        v.update()
        compose.runOnIdle { v.host.gate = null; gate.complete(Unit) }
        compose.waitForIdle()
        assertEquals("the update was not made", "first.wav", v.onPad())
        assertEquals("one other pad has the piece", 1, v.host.real.livePuts.size)
        // The piece sent stays as it is: the bars moved again make another one.
        compose.runOnIdle { assertTrue(m.setSpanEdge(end = true, at = 6 * BAR)) }
        assertTrue("moving the bars moved the piece already sent", v.store.pieces("a", VOCALS_STEM).any { it.id == sent.id && it.end == sent.end })
        // « Retoucher » on it: pad 5 still plays the old bounds.
        assertTrue(v.store.retouch("a", sent.id))
        v.open()
        assertEquals("pad 5 still plays the old sound", 1, v.offered())
    }
}
