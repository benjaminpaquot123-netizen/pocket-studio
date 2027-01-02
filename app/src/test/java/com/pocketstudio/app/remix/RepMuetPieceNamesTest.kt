package com.pocketstudio.app.remix

import androidx.activity.ComponentActivity
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.ShelfPiece
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * REP-MUET-FAVORIS, NOM-BOUT: « Un bout s'appelle pareil dans la bibliothèque, dans le choix d'un son du Pad Live et dans
 * l'atelier, dans ma langue. » What is handed over to be kept stays the French name, said again in any language.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class RepMuetPieceNamesTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    @get:Rule val tmp = TemporaryFolder()

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    @Test
    fun aPieceHasOneNameInTheLibraryThePadLiveAndTheWorkshop() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        val piece = board.store.pieces("a").first()
        // Cut in French, the phone then in another language.
        I18n.lang = Lang.AR
        val put = mutableListOf<ShelfPiece>()
        compose.setContent {
            PocketStudioTheme {
                MyPiecesHost(board, listOf(set), onGo = {}) {
                    Column(androidx.compose.ui.Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())) {
                        listOf("library", "padlive_pick").forEach { tag -> Box { rememberPiecesFolder(board, tag) { _, p -> put += p }?.content?.invoke() } }
                    }
                }
            }
        }
        val shell = Tour6Shell(compose)
        val name = DefaultNames.shownPiece(piece.name)
        assertNotEquals("control: a name of the app's, translated", piece.name, name)
        listOf("library", "padlive_pick").forEach { assertTrue("$it: ${shell.textOf("${it}_piece_${piece.id}")}", name in shell.textOf("${it}_piece_${piece.id}")) }
        compose.onNodeWithTag("padlive_pick_piece_put_${piece.id}").performScrollTo().performClick()
        assertEquals("handed over in French, to be said again in any language", piece.name, put.single().name)
        I18n.lang = Lang.DE
        assertNotEquals(name, DefaultNames.shownPiece(put.single().name))
        assertNotEquals(piece.name, DefaultNames.shownPiece(put.single().name))
        I18n.lang = Lang.AR
        compose.onNodeWithTag("my_pieces").performClick()
        compose.waitForIdle()
        val workshop = shell.nodes().flatMap { n -> n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.Text) { null }.orEmpty().map { it.text } }
        assertTrue("the workshop: $workshop", workshop.count { it == name } >= 3)
    }
}
