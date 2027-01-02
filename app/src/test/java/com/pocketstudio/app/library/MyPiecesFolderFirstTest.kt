package com.pocketstudio.app.library

import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.platform.testTag
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Remix audit 1215, X2: « Dans tous les choix de son (pads, Live, morceau), un dossier « Mes bouts » vient en
 * tête, avant Récents. » The pieces cut in the workshop are one touch from every sound chooser: the live pad's
 * small one and the library that serves the pads, the Live's bricks and the song's track.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class MyPiecesFolderFirstTest {
    @get:Rule
    val compose = createComposeRule()

    /** Where a node starts on the screen (its own place, not cut by a scrolling parent). */
    private fun top(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().positionInRoot.y

    private val pieces = PiecesFolderUi(2) { Text("les bouts ici", Modifier.testTag("pieces_inside")) }

    @Test
    fun theLivePadsChooserOpensWithMyPiecesBeforeRecents() {
        val mine = listOf(SoundOption(SoundRef.Mine("m1"), "Mon kick"))
        compose.setContent {
            PocketStudioTheme {
                ShelfBrowser(
                    ShelfBrowserUi(
                        emptyList(), "kick", recents = listOf(keyOf(SoundRef.Mine("m1"))!!), tag = "padlive_pick", live = true,
                        use = "Poser", mine = mine, pieces = pieces,
                    ),
                    ShelfBrowserActions(),
                )
            }
        }
        compose.onNodeWithTag("padlive_pick_shelf_pieces").assertIsDisplayed()
        compose.onNodeWithTag("padlive_pick_recents").assertIsDisplayed()
        assertTrue("« Mes bouts » before « Récents »", top("padlive_pick_shelf_pieces") < top("padlive_pick_recents"))
        assertTrue("« Récents » before « Ma bibliothèque »", top("padlive_pick_recents") < top("padlive_pick_shelf_mine"))
        assertTrue("it is called « Mes bouts »", compose.onAllNodesWithText("Mes bouts").fetchSemanticsNodes().isNotEmpty())
        // Opened: the pieces, under a header that says where we are, and the way back.
        compose.onNodeWithTag("padlive_pick_shelf_pieces").performClick()
        compose.onNodeWithTag("pieces_inside").assertIsDisplayed()
        compose.onNodeWithTag("padlive_pick_back").performClick()
        compose.onNodeWithTag("padlive_pick_shelf_pieces").assertIsDisplayed()
    }

    @Test
    fun theLibraryOfThePadsTheLiveAndTheSongShowsMyPiecesFirst() {
        compose.setContent {
            PocketStudioTheme { LibraryScreen(LibraryUi(PacksUi(), target = "le pad 1 (Kick)", pieces = pieces), LibraryActions()) }
        }
        compose.onNodeWithTag("library_shelf_pieces").performScrollTo().assertIsDisplayed()
        val folders = compose.onAllNodes(
            SemanticsMatcher("a folder") { n ->
                n.config.getOrNull(SemanticsProperties.TestTag)?.let { it.startsWith("library_folder_") || it == "library_recents" || it == "library_shelf_mine" } == true
            },
        ).fetchSemanticsNodes()
        val first = top("library_shelf_pieces")
        folders.forEach { assertTrue("« Mes bouts » above every other folder", first < it.positionInRoot.y) }
    }

    @Test
    fun noPieceNoFolder() {
        compose.setContent {
            PocketStudioTheme {
                androidx.compose.foundation.layout.Column {
                    ShelfBrowser(ShelfBrowserUi(emptyList(), "kick", tag = "none"), ShelfBrowserActions())
                    ShelfBrowser(ShelfBrowserUi(emptyList(), "kick", tag = "zero", pieces = PiecesFolderUi(0) {}), ShelfBrowserActions())
                }
            }
        }
        compose.onNodeWithTag("none_shelf_pieces").assertDoesNotExist()
        compose.onNodeWithTag("zero_shelf_pieces").assertDoesNotExist()
    }
}
