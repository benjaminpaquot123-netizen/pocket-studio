package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.remix.BoardTestKit.wholeBox
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.separation.Demucs
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.coroutines.CoroutineContext

/** Lot C18T-42: what the tracks board and the workshop write is read whole, on a small phone with big letters. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class C18t42LisibleTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    private val longName = "La très longue chanson du dimanche soir enregistrée au garage"

    /** Never runs anything: the curves stay to be loaded. */
    private object Never : CoroutineDispatcher() {
        override fun dispatch(context: CoroutineContext, block: Runnable) = Unit
    }

    private fun board(ui: StemBoardUi, actions: StemBoardActions = BoardTestKit.Actions(), letters: Float = 1.3f, height: Int = 640, view: StemBoardView = StemBoardView(BoardTestKit.FRAMES)) {
        compose.setContent {
            PocketStudioTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, letters)) {
                    Box(Modifier.height(height.dp)) { StemBoard(ui, actions, {}, view = view) }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun SemanticsNodeInteraction.assertReadWhole(what: String) {
        val out = mutableListOf<TextLayoutResult>()
        fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(out)
        val r = out.single()
// Not hasVisualOverflow: it says « true » of a short name whose paragraph was laid in a wider room.
        val wide = (0 until r.lineCount).any { r.getLineRight(it) > r.size.width + 1f }
        assertFalse("$what is cut", wide || r.didOverflowHeight || (0 until r.lineCount).any(r::isLineEllipsized))
    }

    @Test
    fun theBoardSaysItsTitleTheSongAndTheStretchWhole() {
        val view = StemBoardView(BoardTestKit.FRAMES).also { it.select(VOCALS_STEM, 12 * 48_000L, 50 * 48_000L) }
        board(BoardTestKit.ui(title = longName), view = view)
        compose.onNodeWithText(tr("Tableau des pistes"), useUnmergedTree = true).assertReadWhole("the title")
        compose.onNodeWithTag("board_selection", useUnmergedTree = true).assertReadWhole("the stretch")
        compose.onNodeWithText(longName, substring = true, useUnmergedTree = true).assertReadWhole("the song's name")
    }

    @Test
    fun theLargestLettersKeepTheTitleWhole() {
        board(BoardTestKit.ui(title = longName), letters = 2f)
        compose.onNodeWithText(tr("Tableau des pistes"), useUnmergedTree = true).assertReadWhole("the title")
    }

    @Test
    fun aLongSongNameIsReadWholeInTheHeaderOfTheBoard() {
        board(BoardTestKit.ui(title = longName), letters = 1f)
        compose.onNodeWithText(longName, substring = true, useUnmergedTree = true).assertReadWhole("the song's name")
    }

    @Test
    fun aLongSongNameIsReadWholeInTheWorkshop() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        val root = tmp.newFolder("sets")
        WorkshopTestKit.seed(board.store, "a", longName, 1)
        val sets = listOf(WorkshopTestKit.song(root, "a", longName))
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, sets, onClose = {}, first = "a") } }
        compose.waitForIdle()
        compose.onNodeWithText(" $longName", useUnmergedTree = true).assertReadWhole("the song's name")
    }

    @Test
    fun theTracksKeepTheirNamesClearWhileTheCurvesLoad() {
        // The four tracks at their smallest: the page of Pro with the Guide open.
        val ui = StemBoardUi("song", "Ma chanson", BoardTestKit.FRAMES, 120.0, 0.0, { error("never loaded") }, peaksContext = Never)
        board(ui, height = BoardTestKit.PRO_GUIDE_HEIGHT_DP)
        val loading = compose.onAllNodesWithText(tr("Chargement des courbes…"), useUnmergedTree = true)
        loading.assertCountEquals(Demucs.STEMS.size)
        Demucs.STEMS.forEachIndexed { i, stem ->
            val name = compose.onNodeWithText(StemStore.label(stem), useUnmergedTree = true)
            assertFalse("the loading text covers « ${StemStore.label(stem)} »", name.wholeBox().overlaps(loading[i].wholeBox()))
            name.assertReadWhole("the name of track $i")
            loading[i].assertReadWhole("the loading text of track $i")
        }
    }

    @Test
    fun aTrackCutInTheMixSaysSoOnTheBoard() {
        val p = WorkshopTestKit.project("a").let { p ->
            p.copy(remix = p.remix.copy(stems = p.remix.stems.mapIndexed { i, s -> s.copy(mute = i == VOCALS_STEM) }))
        }
        val router = StemBoardRouter(scope, WorkshopTestKit.RouterHost(p), WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        board(BoardTestKit.ui(setId = "a"), router, letters = 1f)
        compose.onAllNodesWithText(tr("coupée"), substring = true, useUnmergedTree = true).assertCountEquals(1)
    }

    @Test
    fun controlAnotherSongsBoardSaysNothingOfTheMix() {
        val p = WorkshopTestKit.project("a").let { p -> p.copy(remix = p.remix.copy(stems = p.remix.stems.map { it.copy(mute = true) })) }
        val router = StemBoardRouter(scope, WorkshopTestKit.RouterHost(p), WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        board(BoardTestKit.ui(setId = "b"), router, letters = 1f)
        compose.onAllNodesWithText(tr("coupée"), substring = true, useUnmergedTree = true).assertCountEquals(0)
    }
}
