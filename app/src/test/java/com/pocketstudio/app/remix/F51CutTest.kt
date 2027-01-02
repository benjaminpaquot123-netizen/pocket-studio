package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.help.ScreenHelp
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.coroutines.EmptyCoroutineContext

/** Lot F51 (the cut screen): DIALOG-141, SONS-08, SONS-09, SONS-10. */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class F51CutTest {
    @get:Rule
    val compose = createComposeRule()

    private val frames = 60L * BOARD_RATE
    private val bar = 4 * 24_000L

    /** A board that keeps the cuts it is given, finds cuts every bar and counts the sends to the pads. */
    private class Board(start: SongCuts) : StemBoardActions by NoStemBoardActions {
        var kept = start
        val toPads = mutableListOf<List<StemSelection>>()
        override val state = MutableStateFlow(StemBoardState())
        override fun savedCuts(setId: String, frames: Long) = kept
        override fun saveCuts(cuts: SongCuts) { kept = cuts }
        override suspend fun autoCuts(setId: String, stem: Int, mode: AutoCut, from: Long, to: Long): List<LongRange> =
            (0 until 6).map { (it * 96_000L) until ((it + 1) * 96_000L) }
        override fun sendPieces(sels: List<StemSelection>, dest: StemDestination) {
            if (dest is StemDestination.Pad) toPads += sels
            state.value = state.value.copy(message = "« Voix 1 » est sur le pad live 1.")
        }
        override fun dismissMessage() { state.value = state.value.copy(message = null) }
    }

    private fun phrases() = SongCuts(
        "song",
        listOf(StemCuts(VOCALS_STEM, (0 until 4).map { CutPiece(it * 2 * bar, (it + 1) * 2 * bar) }, chosen = listOf(1), auto = "Phrases")),
    )

    private val ui = StemBoardUi("song", "Ma chanson", 60L * BOARD_RATE, 120.0, 0.0, StemPeakSource { StemPeaks.of(60L * BOARD_RATE, 1) { _, n -> FloatArray(n) } }, peaksContext = EmptyCoroutineContext)

    private fun show(board: Board, model: CutModel? = null) {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxWidth().height(900.dp)) {
                    if (model != null) CutScreen(ui, board, onClose = {}, model = model) else CutScreen(ui, board, onClose = {})
                }
            }
        }
        compose.waitForIdle()
    }

    private fun text(tag: String): String = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().let { n ->
        val own = n.config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString(" ") { it.text }
        own.ifEmpty { n.children.flatMap { c -> c.config.getOrNull(SemanticsProperties.Text).orEmpty() }.joinToString(" ") { it.text } }
    }

    /**
     * DIALOG-141: « Quand je lis l'aide des outils de coupe, elle cite les boutons affichés. » Garde: the help already
     * names each tool shown outside « Un bout » as written on its button, in French on screen and in every language.
     */
    @Test
    fun theToolsHelpCitesTheButtonsShown() {
        show(Board(phrases()), CutModel("song", frames, 120.0, 0.0, phrases(), mode = AutoCut.Phrases))
        val tags = listOf("cut_here", "cut_start", "cut_end", "cut_remove", "cut_loop")
        val help = ScreenHelp.CUT_TOOLS.text
        for (tag in tags) {
            val label = text(tag).trim()
            assertTrue("no label on $tag", label.isNotEmpty())
            assertTrue("the help does not cite « $label » ($tag):\n$help", label in help)
        }
        try {
            for (lang in Lang.entries) {
                I18n.lang = lang
                val words = ScreenHelp.CUT_TOOLS.text
                for (fr in listOf("Couper ici", "Début", "Fin", "Enlever", "Boucle")) {
                    val label = com.pocketstudio.model.i18n.tr(fr)
                    assertTrue("${lang.code}: the help does not cite « $label »:\n$words", label in words)
                }
            }
        } finally { I18n.lang = Lang.FR }
    }

    /**
     * SONS-08: « Quand j'envoie sur les pads un bout déjà envoyé, l'appli me prévient ou réutilise son pad au lieu de
     * créer une copie. » The second « Sur les pads » of the same piece asks first; « Annuler » sends nothing, « Envoyer
     * encore » sends it.
     */
    @Test
    fun aPieceSentToThePadsTwiceIsAskedFirst() {
        val board = Board(phrases())
        show(board, CutModel("song", frames, 120.0, 0.0, phrases(), mode = AutoCut.Phrases))
        fun pads() {
            compose.onNodeWithTag("cut_to_pads", useUnmergedTree = true).apply { runCatching { performScrollTo() } }.performClick()
            compose.waitForIdle()
        }
        pads()
        assertEquals(1, board.toPads.size)
        pads()
        assertEquals("sent twice without a word", 1, board.toPads.size)
        compose.onNodeWithTag("cut_pads_again").assertExists()
        compose.onNodeWithTag("cut_pads_again_no").performClick()
        compose.waitForIdle()
        assertEquals(1, board.toPads.size)
        assertTrue(compose.onAllNodesWithTag("cut_pads_again").fetchSemanticsNodes().isEmpty())
        pads()
        compose.onNodeWithTag("cut_pads_again_yes").performClick()
        compose.waitForIdle()
        assertEquals(2, board.toPads.size)
    }

    /**
     * SONS-09: « Quand je reviens sur la Découpe, je retrouve mon mode et mes bouts choisis, sans ancien message. »
     * Replaces, for the message, tour 8 R (CutStaleMessageTest's comment: « a message left from before … does not move
     * the column on arrival »): no message from before is shown on arrival at all.
     */
    @Test
    fun backOnTheCutScreenTheModeAndThePiecesAreThereWithoutAnOldMessage() {
        val board = Board(SongCuts("song"))
        var open by mutableStateOf(true)
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxWidth().height(900.dp)) { if (open) CutScreen(ui, board, onClose = {}) }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("cut_stem_0", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("cut_auto", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("cut_auto_${AutoCut.Phrases.ordinal}").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("cut_piece_2", useUnmergedTree = true).apply { runCatching { performScrollTo() } }.performClick()
        compose.waitForIdle()
        open = false
        compose.waitForIdle()
        // Left while away (the four-second timer of an open screen cannot have taken it).
        board.state.value = board.state.value.copy(message = "« Batterie 3 » est sur le pad live 1.")
        compose.mainClock.autoAdvance = false
        open = true
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications() // the clock held: tell compose by hand
        // Half a second: far under the four seconds after which an open screen's message leaves alone.
        repeat(30) { compose.mainClock.advanceTimeByFrame() }
        assertTrue("the mode is lost: ${text("cut_auto")}", text("cut_auto").contains("Phrases"))
        val chip = compose.onNodeWithTag("cut_stem_0", useUnmergedTree = true).fetchSemanticsNode()
        assertEquals("the stem is lost", true, chip.config.getOrNull(SemanticsProperties.Selected))
        val tile = compose.onNodeWithTag("cut_piece_2", useUnmergedTree = true).fetchSemanticsNode()
        assertEquals("the piece chosen is lost", ToggleableState.On, tile.config.getOrNull(SemanticsProperties.ToggleableState))
        assertNull("a message from before is shown", board.state.value.message)
        assertTrue(compose.onAllNodesWithTag("cut_message", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
        compose.mainClock.autoAdvance = true
    }

    /**
     * SONS-10: « Quand j'utilise le lecteur d'écran sur la Découpe, chaque bout numéroté est un bouton nommé avec son
     * état. » Each number over the curve is a node « Bout N », ticked or not, that a double tap ticks.
     */
    @Test
    fun eachNumberOverTheCurveIsANamedButtonWithItsState() {
        val model = CutModel("song", frames, 120.0, 0.0, phrases(), mode = AutoCut.Phrases)
        show(Board(phrases()), model)
        for (i in 0 until 4) {
            val n = compose.onNodeWithTag("cut_wave_piece_$i", useUnmergedTree = true).fetchSemanticsNode()
            assertEquals(listOf("Bout ${i + 1}"), n.config.getOrNull(SemanticsProperties.ContentDescription))
            assertEquals(Role.Checkbox, n.config.getOrNull(SemanticsProperties.Role))
            assertEquals(if (i == 1) ToggleableState.On else ToggleableState.Off, n.config.getOrNull(SemanticsProperties.ToggleableState))
            assertTrue(n.config.getOrNull(SemanticsActions.OnClick) != null)
        }
        compose.onNodeWithTag("cut_wave_piece_2", useUnmergedTree = true).performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        assertTrue(2 in model.chosen)
        val n = compose.onNodeWithTag("cut_wave_piece_2", useUnmergedTree = true).fetchSemanticsNode()
        assertEquals(ToggleableState.On, n.config.getOrNull(SemanticsProperties.ToggleableState))
    }

    @After
    fun french() {
        I18n.lang = Lang.FR
    }
}
