package com.pocketstudio.app.remix

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.remix.WorkshopTestKit.FRAMES
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.Remix
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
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
import kotlin.coroutines.EmptyCoroutineContext

/** Lot P-49: a cut or a model asked for outlives the phone being turned, and never lands on another song (S-33-4, N-77-1). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xhdpi")
class P49CutAskTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    @After
    fun reset() {
        SeparationJob.set(SeparationState.Idle)
        CutLeft.take()
    }

    private val peaks = StemPeakSource { _ -> StemPeaks.of(FRAMES, 1) { _, count -> FloatArray(count) { 0.3f } } }
    /** Three pieces of eight bars: wide enough on the curve for a finger between their bars. */
    private val wide = (0 until 3).map { CutPiece(it * 8 * WorkshopTestKit.BAR, (it + 1) * 8 * WorkshopTestKit.BAR) }
    private val names = mapOf("a" to "Chanson A", "b" to "Chanson B")

    /** Songs a (the project's) and b, cut alike; AppRoot's part: the board shows the song asked for, or the project's. */
    private inner class Page {
        val shelf = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf")).also { s -> names.forEach { (id, n) -> s.store.sync(SongCuts(id, listOf(StemCuts(VOCALS_STEM, wide, auto = "Phrases"))), n, FRAMES) } }
        val board = object : StemBoardActions by shelf {
            val kept = names.keys.associateWith { shelf.store.cutsOf(it)!! }.toMutableMap()
            override fun savedCuts(setId: String, frames: Long): SongCuts = kept.getValue(setId)
            override fun saveCuts(cuts: SongCuts) {
                val id = cuts.setId ?: return
                kept[id] = cuts
                shelf.store.sync(cuts, names.getValue(id), FRAMES)
            }
        }
        var sets by mutableStateOf(names.map { (id, n) -> WorkshopTestKit.song(tmp.newFolder("stems-$id"), id, n) })
        var apart by mutableStateOf<String?>(null)
        var asked by mutableStateOf<String?>(null)
        var round by mutableStateOf(0)
        /** Songs asked for that have not come yet (null: they come at once). */
        var late: String? = null

        @Composable
        fun Show() = PocketStudioTheme {
            val id = apart ?: "a"
            key(round) {
                RemixScreen(
                    RemixUi(
                        true, SeparationState.Idle, sets, remix = Remix("a", "Chanson A", 120.0, 0.0),
                        board = StemBoardUi(id, names.getValue(id), FRAMES, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext),
                    ),
                    RemixActions(board = board, cutSong = { if (it.id == late) Unit else if (it.id != "a") apart = it.id }, cutClosed = { apart = null }),
                    cutAsked = asked, cutAskHandled = { asked = null },
                )
            }
        }
    }

    private fun there(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun ticks(): List<Boolean> = (0 until 12).mapNotNull { i ->
        compose.onAllNodesWithTag("cut_piece_$i").fetchSemanticsNodes().firstOrNull()
            ?.config?.getOrNull(SemanticsProperties.ToggleableState)?.let { it == ToggleableState.On }
    }

    private fun ask(page: Page, id: String) {
        compose.runOnIdle { page.asked = id }
        compose.waitForIdle()
        assertTrue("the cut of $id is open", there("cut_screen"))
    }

    private fun inPhrases(page: Page) = names.keys.forEach { CutVisits.keep(page.board, it, AutoCut.Phrases, VOCALS_STEM) }

    /**
     * The cut of b, a piece ticked by its number, left for the workshop; the ticks as they were. [halved]: the piece is then cut
     * in two at the play head; both halves are ticked and the project does not keep them: the page alone knows.
     */
    private fun leftForTheWorkshop(page: Page, halved: Boolean): List<Boolean> {
        inPhrases(page)
        ask(page, "b")
        // A touch on the curve itself ticks nothing any more (P10CutTouchTest): the number does, the curve places the play head.
        compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(width * 0.4f, 20.dp.toPx())) }
        compose.mainClock.advanceTimeBy(1_000)
        if (halved) {
            compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(width * 0.4f, height * 0.6f)) }
            compose.mainClock.advanceTimeBy(1_000)
            compose.onNodeWithTag("cut_here").performClick()
        }
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        val left = ticks()
        assertTrue("some ticked, some not: $left", true in left && false in left)
        val saved = page.board.savedCuts("b", FRAMES).of(VOCALS_STEM)!!.chosen.size
        assertEquals("ticks the project keeps", if (halved) 0 else 1, saved)
        compose.onNodeWithTag("cut_shelved_see").performClick()
        compose.waitForIdle()
        assertTrue("the workshop is open", there("workshop"))
        return left
    }

    @Test
    fun turnedInTheWorkshopTheCutComesBackWithItsTicks() {
        val page = Page()
        val turn = StateRestorationTester(compose)
        turn.setContent { page.Show() }
        val left = leftForTheWorkshop(page, halved = true)
        turn.emulateSavedInstanceStateRestore()
        compose.waitForIdle()
        compose.onNodeWithTag("workshop_back").performClick()
        compose.waitForIdle()
        assertTrue("the cut is back", there("cut_screen"))
        assertEquals("song b", "b", page.apart)
        assertEquals("the ticks as they were left", left, ticks())
    }

    /** Song b is gone while the workshop is open: its ticks do not land on song a, cut on the same bars. */
    @Test
    fun theTicksOfASongGoneAreNotPutOnAnother() {
        val page = Page()
        inPhrases(page)
        compose.setContent { page.Show() }
        ask(page, "a")
        val own = ticks()
        compose.onNodeWithTag("cut_close").performClick()
        compose.waitForIdle()
        leftForTheWorkshop(page, halved = false)
        compose.runOnIdle { page.sets = page.sets.filter { it.id == "a" } }
        compose.waitForIdle()
        compose.onNodeWithTag("workshop_back").performClick()
        compose.waitForIdle()
        assertTrue("no cut to come back to", !there("cut_screen"))
        compose.onNodeWithTag("remix_cut_thumb").performClick()
        compose.waitForIdle()
        assertEquals("song a keeps its own ticks", own, ticks())
    }

    /** Song b is asked for and not there yet; the project's own song is asked for instead; b comes in. */
    @Test
    fun aSongAskedForThenLeftDoesNotTakeTheCutOfTheNextOne() {
        val page = Page()
        page.late = "b"
        compose.setContent { page.Show() }
        compose.runOnIdle { page.asked = "b" }
        compose.waitForIdle()
        assertTrue("b is not there yet", !there("cut_screen"))
        ask(page, "a")
        compose.onNodeWithTag("cut_close").performClick()
        compose.waitForIdle()
        compose.runOnIdle { page.apart = "b" }
        compose.waitForIdle()
        assertTrue("the cut of b opened by itself, nobody waits for it any more", !there("cut_screen"))
    }

    // --- The model asked for ---------------------------------------------------------------------

    private var picks = 0
    private var installed by mutableStateOf(false)
    private var state by mutableStateOf<SeparationState>(SeparationState.Idle)

    @Composable
    private fun Home() = PocketStudioTheme {
        RemixScreen(RemixUi(installed, state, emptyList(), home = true), RemixActions(pickSong = { picks++ }))
    }

    private fun askForTheModel() {
        compose.onNodeWithTag("remix_download_thumb").performClick()
        compose.onNodeWithTag("remix_model_ask_ok").performClick()
        compose.waitForIdle()
    }

    private fun download() {
        state = SeparationState.DownloadingModel(0.5f)
        compose.waitForIdle()
        installed = true
        state = SeparationState.Idle
        compose.waitForIdle()
    }

    /** The last try's failure is still on the page: turned, the phone does not take it for the new try's. */
    @Test
    fun turnedAfterAskingForTheModelTheSongsChoiceStillOpens() {
        state = SeparationState.Failed("Pas de réseau.")
        val turn = StateRestorationTester(compose)
        turn.setContent { Home() }
        askForTheModel()
        turn.emulateSavedInstanceStateRestore()
        compose.waitForIdle()
        download()
        assertEquals("the song's choice opened once", 1, picks)
    }

    /** The new try fails at once, in the very words of the last one: nothing changes on the page, and nothing stays armed. */
    @Test
    fun aSecondFailureLikeTheFirstLeavesNothingArmed() {
        state = SeparationState.Failed("Pas de réseau.")
        compose.setContent { Home() }
        askForTheModel()
        compose.mainClock.advanceTimeBy(20_000)
        compose.waitForIdle()
        download()
        assertEquals("a download asked from elsewhere opened the song's choice", 0, picks)
    }

    @Test
    fun controlAFailureOfTheNewTryOpensNoChoice() {
        compose.setContent { Home() }
        askForTheModel()
        state = SeparationState.Failed("Pas de réseau.")
        compose.waitForIdle()
        download()
        assertEquals(0, picks)
    }

    // --- N-77-1 ----------------------------------------------------------------------------------

    /** Song b's cut is open, « Accueil », then « Découper » b again from the library: b's cut, not the project's song. */
    @Test
    fun theSameSongCutAgainAfterHomeIsTheOneThatOpens() {
        val page = Page()
        compose.setContent { page.Show() }
        ask(page, "b")
        assertEquals("b", page.apart)
        compose.runOnIdle {
            CutLeft.say()
            page.asked = "b"
            page.round++
        }
        compose.waitForIdle()
        assertTrue("a cut is open", there("cut_screen"))
        assertEquals("it is the song asked for", "b", page.apart)
    }

    /** « Accueil », then the page itself: the project's own song is back on the board. */
    @Test
    fun controlAfterHomeThePageShowsTheProjectsSong() {
        val page = Page()
        compose.setContent { page.Show() }
        ask(page, "b")
        compose.runOnIdle {
            CutLeft.say()
            page.round++
        }
        compose.waitForIdle()
        assertEquals("the project's song", null, page.apart)
        assertTrue(!there("cut_screen"))
    }
}
