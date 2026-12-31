package com.pocketstudio.app.library

import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PackSound
import com.pocketstudio.ui.LocalFoldStore
import com.pocketstudio.ui.MemoryFoldStore
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot REP-DEMO: the library's « Sons » card folded. « Un seul Retour me fait sortir ; aucun Retour ne reste sans effet visible. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class RepDemoRepliTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var closed = 0
    private val store = MemoryFoldStore()

    private fun library() {
        val pack = PackManifest(
            "repdemo", "Essai", "Batterie",
            sounds = listOf(PackSound("k1.flac", "kick", "Zinc grave"), PackSound("k2.flac", "kick", "Zinc sec")),
        )
        val ui = LibraryUi(PacksUi(IndexState.Ready(PackIndex(emptyList())), installed = listOf(pack)), target = "le pad 1 (Kick)", startKind = "kick")
        compose.setContent {
            CompositionLocalProvider(LocalFoldStore provides store) {
                PocketStudioTheme {
                    BackHandler { closed++ }
                    LibraryScreen(ui, LibraryActions())
                }
            }
        }
    }

    private fun back() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    private fun there(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun toggleCard() {
        compose.onNodeWithTag("fold_$CARD").performScrollTo().performClick()
        compose.waitForIdle()
    }

    /** A search filled, the card folded: one back leaves, and the words wait for the card's opening. */
    @Test
    fun oneBackLeavesWithASearchUnderTheFold() {
        library()
        if (there("library_back")) compose.onNodeWithTag("library_back").performScrollTo().performClick()
        compose.onNodeWithTag("library_search").performScrollTo().performTextInput("Zinc")
        toggleCard()
        assertTrue("setup: folded", store.isFolded(CARD))
        back()
        assertEquals("one back leaves", 1, closed)
    }

    /** The same with a folder open under the fold. */
    @Test
    fun oneBackLeavesWithAFolderUnderTheFold() {
        library()
        if (!there("library_back")) {
            val folders = androidx.compose.ui.test.SemanticsMatcher("a folder") { n ->
                androidx.compose.ui.semantics.SemanticsProperties.TestTag.let { if (it in n.config) n.config[it] else "" }.startsWith("library_folder_")
            }
            compose.onAllNodes(folders)[0].performScrollTo().performClick()
            compose.waitForIdle()
        }
        assertTrue("setup: a folder is open", there("library_back"))
        toggleCard()
        back()
        assertEquals("one back leaves", 1, closed)
    }

    /** Witness: the card open again, back empties the search first, then leaves. */
    @Test
    fun openAgainBackEmptiesTheSearchFirst() {
        library()
        if (there("library_back")) compose.onNodeWithTag("library_back").performScrollTo().performClick()
        compose.onNodeWithTag("library_search").performScrollTo().performTextInput("Zinc")
        toggleCard()
        toggleCard()
        back()
        assertEquals("the search first", 0, closed)
        back()
        assertEquals("then it leaves", 1, closed)
    }

    private companion object {
        const val CARD = "Sons de la bibliothèque"
    }
}
