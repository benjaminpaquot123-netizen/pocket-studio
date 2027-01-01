package com.pocketstudio.app.remix

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.remix.WorkshopTestKit.BAR
import com.pocketstudio.app.remix.WorkshopTestKit.FRAMES
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PieceUse
import com.pocketstudio.model.SongCuts
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.coroutines.EmptyCoroutineContext

/** Lot P-48, what the pads play and what the app still knows of it once it was closed: S-39-3, S-39-4, S-49-3, S-t1803-2, S-39-8. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class P48UpdateTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    /** The app's side: each sound in a file of its own, the cuts kept in the project, as the app does. */
    private class Host(val real: WorkshopTestKit.RouterHost) : StemBoardHost by real {
        private var made = 0
        /** The next sound waits for it, as on the phone. */
        var gate: CompletableDeferred<Unit>? = null
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double) = putOnLivePad(pcm, name, pad, bpm, 0)
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double, color: Int) {
            gate?.await()
            real.putOnLivePad(pcm, name, pad, bpm, color)
            real.p = real.p.copy(live = real.p.live.with(pad, LiveClip("made${made++}.wav", name, color = color)))
        }
        override suspend fun updateLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double, color: Int) = putOnLivePad(pcm, name, pad, bpm, color)
        override fun saveCuts(cuts: SongCuts) { real.p = real.p.copy(songCuts = cuts) }
    }

    /** The board, and its cut screen on a piece that [use] says where it serves; [reopen]: the app closed by Android, then opened again. */
    private inner class Visit(use: PieceUse = PieceUse(PieceUse.PAD, pad = 4).of("first.wav")) {
        val store = CutShelfStore(tmp.newFolder())
        val host: Host
        private val boards = mutableStateOf<StemBoardRouter?>(null)
        val board get() = boards.value!!
        private val ui = StemBoardUi("a", "Chanson A", FRAMES, 120.0, 0.0,
            StemPeakSource { _ -> StemPeaks.of(FRAMES, 1) { _, count -> FloatArray(count) { 0.3f } } }, peaksContext = EmptyCoroutineContext)
        private val shown = mutableStateOf<CutModel?>(null)

        init {
            WorkshopTestKit.seed(store, "a", "Chanson A", 3)
            val piece = store.pieces("a").first { it.start == 2 * BAR }
            store.use("a", piece.stem, piece.start, piece.end, use)
            assertTrue(store.retouch("a", piece.id))
            host = Host(WorkshopTestKit.RouterHost(WorkshopTestKit.project("a").let { it.copy(live = it.live.withAt(4, LiveClip("first.wav", "Voix"))) }, store))
            compose.setContent {
                PocketStudioTheme {
                    boards.value?.let { b ->
                        key(b) {
                            val state by b.state.collectAsState()
                            PadPickHost(state, b)
                            shown.value?.let { m -> CutScreen(ui, b, onClose = {}, model = m) }
                        }
                    }
                }
            }
            reopen()
        }

        fun reopen(song: String = "p1") {
            leave()
            compose.runOnIdle {
                boards.value = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player()).also { it.songId = song }
            }
            compose.waitForIdle()
        }

        fun leave() {
            compose.runOnIdle { shown.value = null }
            compose.waitForIdle()
        }

        fun open(): CutModel {
            leave()
            compose.runOnIdle { shown.value = openCutModel(ui, board).also { it.stem = VOCALS_STEM; it.mode = AutoCut.Selection } }
            compose.waitForIdle()
            return shown.value!!
        }

        /** The cut screen open, « Fin » dragged to bar [bar]. */
        fun moved(bar: Int = 5): CutModel = open().also { m ->
            compose.runOnIdle { assertTrue(m.setSpanEdge(end = true, at = bar * BAR)) }
            compose.waitForIdle()
        }

        fun offered() = compose.onAllNodesWithTag("cut_span_update").fetchSemanticsNodes().size
        fun keepsOld() = compose.onAllNodesWithText("garde l'ancien", substring = true, useUnmergedTree = true).fetchSemanticsNodes().size
        fun update() { compose.onNodeWithTag("cut_span_update").assertIsDisplayed().performClick(); compose.waitForIdle() }
        fun file(pad: Int) = host.real.p.live.at(pad)?.file
        fun send(sel: StemSelection, to: StemDestination) { compose.runOnIdle { board.send(sel, to) }; compose.waitForIdle() }
        fun message() = board.state.value.message
    }

    private fun piece(from: Int, to: Int, out: Int = 12) = StemSelection("a", VOCALS_STEM, from * BAR, to * BAR, fadeOutMs = out)

    /** S-39-3: « Je mets un pad à jour puis je quitte l'écran : au retour, l'appli ne me propose pas de le refaire. » */
    @Test
    fun anUpdateThatArrivesWhileAwayIsNotOfferedAgain() {
        val v = Visit()
        v.moved()
        val gate = CompletableDeferred<Unit>().also { v.host.gate = it }
        v.update()
        v.leave()
        compose.runOnIdle { v.host.gate = null; gate.complete(Unit) }
        compose.waitForIdle()
        assertNotEquals("the pad was brought up to date", "first.wav", v.file(4))
        // Another piece goes on a pad from elsewhere before coming back: it is the last one arrived.
        v.send(piece(0, 2), StemDestination.Pad())
        v.open()
        assertEquals("the pad plays the new bounds already", 0, v.offered())
    }

    /** S-39-4: « Je pose un bout retouché sur un autre pad : l'offre de mettre à jour l'ancien pad reste. » */
    @Test
    fun aRetouchedPiecePutOnAnotherPadLeavesTheOldOneToUpdate() {
        val v = Visit()
        v.moved()
        compose.onNodeWithTag("cut_to_pads").performClick()
        compose.waitForIdle()
        assertEquals("one other pad has the piece", 1, v.host.real.livePuts.size)
        val other = v.host.real.livePuts.single().first
        val its = v.file(other)
        assertEquals("first.wav", v.file(4))
        assertEquals("pad 5 still plays the old bounds", 1, v.offered())
        v.open()
        assertEquals("and so it does on coming back", 1, v.offered())
        v.update()
        assertNotEquals("pad 5 was not brought up to date: ${v.message()}", "first.wav", v.file(4))
        assertEquals("the other pad had the new bounds already", its, v.file(other))
        assertEquals(0, v.offered())
    }

    /** S-49-3: « L'appli se ferme pendant une pose : à la réouverture, elle me dit que le son n'est pas posé. » */
    @Test
    fun aSendCutShortByTheAppClosingIsSaidOnOpeningAgain() {
        val v = Visit()
        v.host.gate = CompletableDeferred()
        v.send(piece(0, 2), StemDestination.Pad())
        assertTrue("the sound is being prepared", v.board.state.value.busy != null)
        v.reopen()
        assertEquals("L'appli s'est fermée pendant l'envoi : le son n'est pas posé. Envoie-le à nouveau.", v.message())
        // Said once; a send that ended is not one cut short.
        v.reopen()
        assertNull(v.message())
        v.host.gate = null
        v.send(piece(0, 2), StemDestination.Pad())
        assertEquals(1, v.host.real.livePuts.size)
        v.reopen()
        assertNull(v.message())
    }

    /** S-49-3, several pieces at once: some may be there already. */
    @Test
    fun severalPiecesCutShortAreSaidTogether() {
        val v = Visit()
        v.host.gate = CompletableDeferred()
        compose.runOnIdle { v.board.sendPieces(listOf(piece(0, 2), piece(2, 4)), StemDestination.Pad()) }
        compose.waitForIdle()
        v.reopen()
        assertEquals("L'appli s'est fermée pendant l'envoi : tes bouts ne sont pas tous posés. Envoie à nouveau ceux qui manquent.", v.message())
    }

    /** S-t1803-2, first half: « Garde l'ancien » s'en va dès que j'ai remis le bout dans le Live. */
    @Test
    fun theOldSoundIsNoLongerSaidOnceThePieceIsInTheLiveAgain() {
        val v = Visit(PieceUse(PieceUse.LIVE))
        val m = v.moved()
        assertEquals(1, v.keepsOld())
        v.send(m.spanSelection()!!, StemDestination.Live)
        assertEquals("the Live plays the piece as it is now: ${v.message()}", 0, v.keepsOld())
        v.open()
        assertEquals(0, v.keepsOld())
    }

    /** S-t1803-2, second half: « … et se dit encore après un redémarrage. » */
    @Test
    fun theOldSoundIsStillSaidOnceTheAppWasClosed() {
        val v = Visit(PieceUse(PieceUse.LIVE))
        v.moved()
        assertEquals(1, v.keepsOld())
        v.reopen()
        v.open()
        assertEquals("the Live still plays the old bounds", 1, v.keepsOld())
    }

    /** S-39-8: « Android ferme l'appli : à mon retour, les pads savent encore leurs bornes et ↶ marche. » */
    @Test
    fun thePadsStillKnowTheirBoundsOnceTheAppWasClosed() {
        val v = Visit()
        v.moved()
        assertEquals(1, v.offered())
        v.reopen()
        v.open()
        assertEquals("the pad still plays the old bounds", 1, v.offered())
    }

    @Test
    fun undoStillWorksOnceTheAppWasClosed() {
        val v = Visit()
        v.moved()
        v.moved(6)
        // Written off the screen's thread: as long as it takes, a few seconds at most.
        var m = v.open()
        var turns = 0
        do {
            Thread.sleep(100)
            v.reopen()
            m = v.open()
        } while (!m.canUndo && ++turns < 20)
        assertTrue("↶ has nothing to take back", m.canUndo)
        assertEquals(6 * BAR, m.span!!.end)
        compose.runOnIdle { m.undo() }
        assertEquals(5 * BAR, m.span!!.end)
        compose.runOnIdle { m.undo() }
        assertEquals(4 * BAR, m.span!!.end)
        // Another project on the same song: its own ↶, nothing of this one's.
        v.reopen("p2")
        assertFalse(v.open().canUndo)
    }

    /** S-39-8 (c18t-42-rapport.md:116): only the fades changed: another sound, even once the app was closed. */
    @Test
    fun otherFadesAreAnotherSoundOnceTheAppWasClosed() {
        val v = Visit()
        v.send(piece(0, 2), StemDestination.Pad())
        assertEquals("first put: ${v.message()}", 1, v.host.real.livePuts.size)
        v.reopen()
        v.send(piece(0, 2), StemDestination.Pad())
        assertEquals("the piece is on a pad already", 1, v.host.real.livePuts.size)
        assertTrue(v.message().orEmpty(), v.message().orEmpty().contains("déjà"))
        v.send(piece(0, 2, out = 200), StemDestination.Pad())
        assertEquals("other fades, another sound: ${v.message()}", 2, v.host.real.livePuts.size)
    }
}
