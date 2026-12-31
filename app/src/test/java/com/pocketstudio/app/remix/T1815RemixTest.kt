package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.rhythm.StemOverview
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Remix
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlin.coroutines.EmptyCoroutineContext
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

/** Lot T18-15, the Remix page: V2-042 (its song's card), V2-051 and V2-058 (the answer beside the button), V2-060 (large type). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h850dp-xxhdpi")
class T1815RemixTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    private var playing by mutableStateOf(false)
    private var cut by mutableStateOf<RemixCutUi?>(null)
    private var ask by mutableStateOf<PadAsk?>(null)
    private var preview by mutableStateOf<StemPreview?>(null)
    private val done = mutableListOf<String>()

    private fun show(font: Float = 1f, board: StemBoardActions = NoStemBoardActions, height: Int = 850, cutting: Boolean = false) {
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "set", "Ma chanson")
        val plan = SongPlan(listOf("Intro" to 64, "Refrain" to 64), 16, emptyList())
        val overview = StemOverview(List(Remix.STEMS) { FloatArray(200) { i -> (i % 9) / 9f } }, 48_000L * 60)
        val actions = RemixActions(
            togglePlay = { done += "project"; playing = !playing },
            playAll = { done += "listen" }, pause = { done += "pause" },
            stemToLive = { _, _ -> cut = RemixCutUi(-1, "« Voix » est sur le pad live 3.", null, 0.0, FloatArray(0)) },
            stemToPad = { _, _ -> ask = PadAsk(9, "Clap") }, dismissPadAsk = { ask = null },
            confirmPad = { _ -> ask = null; cut = RemixCutUi(9, "« Voix » remplace « Clap » sur le pad 10.", PadSample("x.wav", "Voix"), 2.0, FloatArray(64) { 0.5f }) },
            board = board,
        )
        val frames = 48_000L * 60
        val ready = if (!cutting) null else StemBoardUi(
            "set", "Ma chanson", frames, 120.0, 0.0, { StemPeaks.of(frames, 1) { _, n -> FloatArray(n) { 0.4f } } }, peaksContext = EmptyCoroutineContext,
        )
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, font)) {
                PocketStudioTheme {
                    Box(Modifier.fillMaxWidth().height(height.dp)) {
                    RemixScreen(
                        RemixUi(
                            true, SeparationState.Idle, listOf(set), preview = preview, remix = Remix("set", "Ma chanson", songBpm = 120.0, seconds = 60.0),
                            transportPlaying = playing, overview = overview, plan = plan, songSteps = 480, cut = cut, padAsk = ask, board = ready,
                        ),
                        actions,
                    )
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun boundsOf(tag: String): Rect = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().let { n ->
        Rect(n.positionInRoot, androidx.compose.ui.geometry.Size(n.size.width.toFloat(), n.size.height.toFloat()))
    }

    // --- V2-042 -----------------------------------------------------------------------------------

    /** « Annuler » leaves the project playing its song: the song's own card says so too. */
    @Test
    fun theSongPlayingInTheProjectIsStoppedFromItsCard() {
        playing = true
        show()
        compose.onNodeWithTag("listen_set").performScrollTo().assertTextEquals(" Arrêter").performClick()
        compose.waitForIdle()
        assertEquals(listOf("project"), done)
        compose.onNodeWithTag("listen_set").assertTextEquals(" Écouter").performClick()
        assertEquals(listOf("project", "listen"), done)
    }

    // --- V2-051, V2-058 ---------------------------------------------------------------------------

    private fun saidBeside(button: String, words: String) {
        show()
        compose.onNodeWithTag(button).performScrollTo().performClick()
        compose.waitForIdle()
        if (ask != null) compose.onNodeWithTag("pad_pick_9").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("remix_cut_message", useUnmergedTree = true).assertIsDisplayed().assertTextEquals(words)
        val gap = (boundsOf("remix_cut_message").top - boundsOf(button).bottom) / compose.density.density
        assertTrue("the answer is $gap dp under the button", gap in 0f..80f)
    }

    @Test
    fun aTrackSentToTheLiveIsAnsweredBesideItsButton() = saidBeside("stem_live_${Remix.SHOWN_ORDER.first()}", "« Voix » est sur le pad live 3.")

    /** The answer about one track never moves under another: not while its pad is being asked, nor once « Annuler » is touched. */
    @Test
    fun anAnswerStaysUnderItsOwnTrack() {
        saidBeside("stem_live_${Remix.SHOWN_ORDER.first()}", "« Voix » est sur le pad live 3.")
        val other = "stem_pad_${Remix.SHOWN_ORDER[1]}"
        compose.onNodeWithTag(other).performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue("asked", ask != null)
        assertTrue("under its own track, asked", boundsOf("remix_cut_message").top < boundsOf(other).top)
        compose.runOnIdle { ask = null }
        compose.waitForIdle()
        assertTrue("under its own track, cancelled", boundsOf("remix_cut_message").top < boundsOf(other).top)
    }

    @Test
    fun theSoundReplacedIsSaidBesideTheButton() = saidBeside("stem_pad_${Remix.SHOWN_ORDER.first()}", "« Voix » remplace « Clap » sur le pad 10.")

    @Test
    fun thePadsMyBeatPlaysAreMarkedInTheChoice() {
        val project = WorkshopTestKit.project("set").let { p ->
            val mine = DrumPattern(steps = 16).toggle(0, 0).toggle(4, 4)
            val other = DrumPattern(steps = 16).toggle(6, 4)
            p.copy(drums = mine, scenes = listOf(p.scenes[0].copy(drums = mine), p.scenes[1].copy(drums = other)))
        }
        val router = StemBoardRouter(scope, WorkshopTestKit.RouterHost(project), WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        show(board = router.beforePlay {})
        ask = PadAsk(1, "Son 2", List(16) { "Son ${it + 1}" })
        compose.waitForIdle()
        // The open part's pads, and another part's.
        listOf(0, 4, 6).forEach { lane ->
            compose.onNodeWithTag("pad_pick_$lane").assertContentDescriptionEquals("Pad ${lane + 1} : Son ${lane + 1}, joué par ton rythme")
            compose.onNodeWithTag("pad_pick_played_$lane", useUnmergedTree = true).assertIsDisplayed()
        }
        compose.onNodeWithTag("pad_pick_1").assertContentDescriptionEquals("Pad 2 : Son 2")
        compose.onNodeWithTag("pad_pick_played_1", useUnmergedTree = true).assertDoesNotExist()
    }

    // --- V2-060 -----------------------------------------------------------------------------------

    private fun scroll() = compose.onNodeWithTag("remix_page").fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange]

    /**
     * The finger put down on every part of the page (a fresh start every 30 dp or so, on three columns), slid up 120 dp:
     * the page follows it down to its end. The room is what the app's bars leave the page at 200 %.
     */
    private fun assertScrollsToItsEnd(height: Int) {
        cut = RemixCutUi(9, "« Voix » remplace « Clap » sur le pad 10.", PadSample("x.wav", "Voix"), 2.0, FloatArray(64) { 0.5f })
        show(font = 2f, height = height, cutting = true)
        val px = compose.density.density
        val page = boundsOf("remix_page")
        val stuck = mutableListOf<String>()
        listOf(0.15f, 0.5f, 0.85f).forEach { x ->
            var from = 0f
            while (from < scroll().maxValue()) {
                compose.onNodeWithTag("remix_page").performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, from - scroll().value()) }
                compose.waitForIdle()
                val before = scroll().value()
                compose.onRoot().performTouchInput {
                    down(Offset(page.left + page.width * x, page.bottom - 20 * density))
                    repeat(12) { moveBy(Offset(0f, -10 * density)) }
                    up()
                }
                compose.waitForIdle()
                val moved = scroll().value() - before
                if (moved < 60 * px && scroll().let { it.value() < it.maxValue() - 1 }) stuck += "x=$x, at ${(before / px).toInt()} dp: ${(moved / px).toInt()} dp"
                from += 30 * px
            }
        }
        println("T1815 page ${page.height / px} dp, ${scroll().maxValue() / px} dp to scroll")
        assertTrue("the page did not follow the finger:\n${stuck.joinToString("\n")}", stuck.isEmpty())
        assertTrue("the page keeps only ${page.height / px} dp of $height", page.height / px >= height / 2f)
    }

    @Test
    fun inVeryLargeTypeThePageScrollsToItsLastSettings() = assertScrollsToItsEnd(620)

    @Test
    fun inVeryLargeTypeAShortPageScrollsToItsLastSettingsToo() = assertScrollsToItsEnd(400)
}
