package com.pocketstudio.app.remix

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.LayoutDirection
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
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

/** P-23: the workshop (« L'atelier » and « Mes bouts »), on a real shelf. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class P23WorkshopTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private lateinit var board: WorkshopTestKit.ShelfBoard

    @After fun french() { I18n.lang = Lang.FR }

    private fun shelf(): WorkshopTestKit.ShelfBoard = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf")).also { board = it }

    private fun show(sets: List<StemSet>, half: Boolean = false, onDeleteSong: (String) -> Unit = {}) {
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides if (I18n.lang.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                PocketStudioTheme { WorkshopScreen(board, sets, onClose = {}, half = half, onDeleteSong = onDeleteSong) }
            }
        }
        compose.waitForIdle()
    }

    private fun texts(n: SemanticsNode): List<String> =
        n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + listOfNotNull(n.config.getOrNull(SemanticsProperties.EditableText)?.text) + n.children.flatMap(::texts)

    private fun words(tag: String): String = texts(compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()).joinToString(" ")

    private fun there(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    /** C18-remix-120: « Je supprime la chanson ouverte dans l'atelier : la suivante s'ouvre et je vois ses bouts, même s'il y a beaucoup de chansons. » */
    @Test
    fun theSongThatOpensAfterADeletionIsInSight() {
        shelf()
        val sets = mutableStateListOf<StemSet>()
        (1..14).forEach { i ->
            WorkshopTestKit.seed(board.store, "s$i", "Chanson $i", 4)
            sets += WorkshopTestKit.song(tmp.root, "s$i", "Chanson $i")
        }
        show(sets) { id -> board.store.removeSong(id); sets.removeAll { it.id == id } }
        compose.onNodeWithTag("workshop_song_s1").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("workshop_song_delete_s1").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("workshop_delete_confirm").performClick()
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(2_000)
        compose.waitForIdle()
        val open = (2..14).map { "s$it" }.single { id -> board.store.pieces(id).any { there("workshop_tile_${it.id}") } }
        compose.onNodeWithTag("workshop_song_$open").assertIsDisplayed()
        compose.onNodeWithTag("workshop_tile_${board.store.pieces(open).first().id}").assertIsDisplayed()
    }

    /** V2-162: « Dans « Mes bouts », je retrouve un bout par son nom. » */
    @Test
    fun aPieceIsFoundByItsNameInTheHalfSheet() {
        shelf()
        WorkshopTestKit.seed(board.store, "a", "Une chanson", 3)
        val piece = board.store.pieces("a")[1]
        board.store.rename("a", piece.id, "Refrain fort")
        show(listOf(WorkshopTestKit.song(tmp.root, "a", "Une chanson")), half = true)
        assertTrue("no search in « Mes bouts »", there("workshop_seek"))
        compose.onNodeWithTag("workshop_seek").performClick()
        compose.onNodeWithTag("workshop_search").performTextInput("refrain")
        compose.waitForIdle()
        assertEquals("the pieces found", listOf(piece.id), board.store.pieces("a").map { it.id }.filter { there("workshop_tile_$it") })
    }

    private fun arabic(): String {
        shelf()
        WorkshopTestKit.seed(board.store, "a", "Une chanson", 3)
        I18n.lang = Lang.AR
        return board.store.pieces("a").first().id
    }

    /** V2-233: « En arabe, le nom de mes bouts est en arabe, « Voix » compris. » */
    @Test
    fun theNameThatTheAppGaveIsSaidInArabic() {
        val id = arabic()
        val mine = board.store.pieces("a")[1].id
        board.store.rename("a", mine, "Voix de Léa")
        show(listOf(WorkshopTestKit.song(tmp.root, "a", "Une chanson")))
        assertTrue("« ${words("workshop_tile_$id")} »", "الغناء · الجملة 1" in words("workshop_tile_$id"))
        assertTrue("a name of one's own is left as it is", "Voix de Léa" in words("workshop_tile_$mine"))
    }

    /** V2-233: the piece's sheet and the search say the same name; opened and closed, it renames nothing. */
    @Test
    fun theSheetAndTheSearchSayTheArabicName() {
        val id = arabic()
        val stored = board.store.pieces("a").first().name
        show(listOf(WorkshopTestKit.song(tmp.root, "a", "Une chanson")))
        compose.onNodeWithTag("workshop_more_$id").performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue("« ${words("piece_sheet_name")} »", "الغناء · الجملة 1" in words("piece_sheet_name"))
        compose.onNodeWithTag("piece_sheet_close").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("opened and closed, the sheet renamed the piece", stored, board.store.pieces("a").first().name)
        compose.onNodeWithTag("workshop_search").performTextReplacement("الجملة 1")
        compose.waitForIdle()
        assertTrue("not found by the name it shows", there("workshop_tile_$id"))
    }

    /** V2-233: the card lifted under the finger says the same name as the one on the shelf. */
    @Test
    fun theCardUnderTheFingerSaysTheArabicName() {
        val id = arabic()
        show(listOf(WorkshopTestKit.song(tmp.root, "a", "Une chanson")))
        compose.onNodeWithTag("workshop_tile_$id").performScrollTo()
            .performTouchInput { down(center); advanceEventTime(800); moveBy(Offset(2f, 0f)) }
        compose.waitForIdle()
        assertTrue("« ${words("workshop_lifted")} »", "الغناء · الجملة 1" in words("workshop_lifted"))
        compose.onNodeWithTag("workshop_tile_$id").performTouchInput { cancel() }
    }

    /** The card is green while its piece plays (beside its colour, clear of the outline and of the words). */
    private fun lit(tag: String): Boolean {
        val map = compose.onNodeWithTag(tag).captureToImage().toPixelMap()
        val at = map[(10 * compose.density.density).toInt(), map.height / 2]
        return at.green > at.blue
    }

    /** V2-236: « J'écoute un bout : seule sa carte s'allume. » (and the copy's own touch plays the copy) */
    @Test
    fun onlyTheCardHeardLightsUp() {
        shelf()
        WorkshopTestKit.seed(board.store, "a", "Une chanson", 2)
        val first = board.store.pieces("a").first()
        val twin = board.store.duplicate("a", first.id)!!
        show(listOf(WorkshopTestKit.song(tmp.root, "a", "Une chanson")))
        compose.onNodeWithTag("workshop_tile_${first.id}").performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue("the card heard", lit("workshop_tile_${first.id}"))
        assertTrue("its copy lights up too", !lit("workshop_tile_$twin"))
        compose.onNodeWithTag("workshop_tile_$twin").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("the copy is heard at the first touch", listOf(first.id, twin), board.played.map { it.piece })
        assertTrue("the first one stopped before its copy started", board.stops >= 1)
        assertTrue("the copy heard", lit("workshop_tile_$twin"))
        compose.onNodeWithTag("workshop_tile_${first.id}").performScrollTo()
        assertTrue("the first one is still lit", !lit("workshop_tile_${first.id}"))
    }
}
