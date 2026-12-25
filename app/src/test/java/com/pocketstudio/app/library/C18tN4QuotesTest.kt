package com.pocketstudio.app.library

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.MySound
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V1-181: « Le nom du son s'affiche avec les guillemets de la langue de l'appli. » (one pair, the sentence's own) */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class C18tN4QuotesTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    private fun texts(): List<String> = compose.onAllNodes(SemanticsMatcher("any") { true }, useUnmergedTree = true).fetchSemanticsNodes()
        .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.map { it.text }

    private fun onePair(text: String) = assertEquals("the quotes of « $text »", 2, text.count { it in "«»“”„\"" })

    private fun song(lang: Lang) {
        I18n.lang = lang
        compose.setContent { PocketStudioTheme { LibraryScreen(LibraryUi(PacksUi(), target = "A1", startMine = true, songs = listOf("s1" to "« Go! »")), LibraryActions()) } }
        compose.onNodeWithTag("library_cut_s1").performScrollTo()
        onePair(texts().single { "Go!" in it })
    }

    @Test
    fun aSeparatedSongsNameHasOnePairOfQuotes() = song(Lang.FR)

    @Test
    fun inEnglishItHasTheEnglishQuotes() {
        song(Lang.EN)
        assertTrue(texts().single { "Go!" in it }.none { it in "«»" })
    }

    @Test
    fun aSoundThatLeavesTheLibraryHasOnePairOfQuotes() {
        val mine = MySound("a1", "« Go! »", "vocal", "a1.wav", seconds = 2.4, bpm = 98.0, root = 9, minor = true)
        compose.setContent { PocketStudioTheme { LibraryScreen(LibraryUi(PacksUi(), target = "A1", startKind = "vocal", mine = listOf(mine)), LibraryActions()) } }
        compose.onNodeWithTag("library_mine_edit_0").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("library_mine_delete").performClick()
        compose.waitForIdle()
        assertEquals(1, compose.onAllNodesWithTag("library_mine_delete_confirm").fetchSemanticsNodes().size)
        onePair(texts().single { "Go!" in it && "quitte" in it })
    }
}
