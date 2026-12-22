package com.pocketstudio.app.remix

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone remix (red test, nothing repaired): « Dans quelle partie ? » when a part comes back in the song. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixPartiesJumellesTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    /** The workshop with one piece chosen and its parts opened: Intro, Refrain, Couplet, Refrain. */
    private fun openParts(): WorkshopTestKit.ShelfBoard {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 1)
        board.parts = listOf("Intro" to 0, "Refrain" to 64, "Couplet" to 128, "Refrain" to 192)
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, listOf(set), onClose = {}) } }
        compose.onNodeWithTag("workshop_tile_${board.store.pieces("a").first().id}").performScrollTo().performClick()
        compose.onNodeWithTag("workshop_to_track").performClick()
        return board
    }

    /** All a button shows or says. */
    private fun said(node: SemanticsNodeInteraction): String {
        val c = node.fetchSemanticsNode().config
        return (c.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + c.getOrNull(SemanticsProperties.ContentDescription).orEmpty()).joinToString(" ")
    }

    @Test
    fun aPartThatComesBackIsToldFromItsTwin() {
        openParts()
        val first = said(compose.onNodeWithTag("workshop_part_1"))
        val second = said(compose.onNodeWithTag("workshop_part_3"))
        assertNotEquals("two buttons say the same and lead to two places", first, second)
    }

    /** Control: the two buttons do lead to two places. */
    @Test
    fun controlTheSecondRefrainIsItsOwnPlace() {
        val board = openParts()
        compose.onNodeWithTag("workshop_part_3").performScrollTo().performClick()
        assertEquals(StemDestination.Track(atStep = 192), board.sent.single().second)
    }
}
