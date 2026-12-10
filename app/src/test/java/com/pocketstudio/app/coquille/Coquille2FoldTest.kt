package com.pocketstudio.app.coquille

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isDisplayed
import com.pocketstudio.ui.FoldOverride
import com.pocketstudio.ui.FoldSection
import com.pocketstudio.ui.LocalFoldStore
import com.pocketstudio.ui.MemoryFoldStore
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.SectionLabel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * T12-33: while a tuto or the Guide opens every card (FoldOverride.openAll), touching a card's arrow
 * never writes « folded » in the user's folds; the card opens and closes as it is seen.
 */
@RunWith(RobolectricTestRunner::class)
class Coquille2FoldTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** Every write the app's store would keep in the preferences. */
    private class Recording : MemoryFoldStore() {
        val writes = mutableListOf<Pair<String, Boolean>>()
        override fun setFolded(key: String, folded: Boolean) {
            writes += key to folded
            super.setFolded(key, folded)
        }
    }

    @After
    fun done() {
        FoldOverride.openAll = false
    }

    @Test
    fun aCardsArrowUnderOpenAllWritesNothingAndFoldsAsSeen() {
        val store = Recording()
        FoldOverride.openAll = true
        compose.setContent {
            CompositionLocalProvider(LocalFoldStore provides store) {
                NeonCard(Modifier.testTag("card")) {
                    SectionLabel("Carte", foldKey = "carte")
                    Text("contenu")
                }
            }
        }
        val open = height()
        compose.onNodeWithTag("fold_carte").performClick()
        compose.waitForIdle()
        assertTrue("nothing kept as folded: ${store.writes}", store.writes.none { it.second })
        assertTrue("the card folds as seen: ${height()} < $open", height() < open)
        compose.onNodeWithTag("fold_carte").performClick()
        compose.waitForIdle()
        assertEquals("the card opens again", open, height(), 0.5f)
        compose.runOnIdle { FoldOverride.openAll = false }
        compose.waitForIdle()
        assertEquals("the user's fold is untouched afterwards", open, height(), 0.5f)
        assertFalse(store.isFolded("carte"))
    }

    private fun height() = compose.onNodeWithTag("card").fetchSemanticsNode().boundsInRoot.height

    @Test
    fun aGroupsArrowUnderOpenAllWritesNothingAndFoldsAsSeen() {
        val store = Recording()
        FoldOverride.openAll = true
        compose.setContent {
            CompositionLocalProvider(LocalFoldStore provides store) {
                FoldSection("Groupe", foldKey = "groupe") { Text("dedans") }
            }
        }
        compose.onNodeWithText("dedans").assertIsDisplayed()
        compose.onNodeWithTag("fold_groupe").performClick()
        compose.waitForIdle()
        assertEquals("no write while all is open", emptyList<Pair<String, Boolean>>(), store.writes.filter { it.second })
        assertFalse("dedans hidden", compose.onNodeWithText("dedans").isDisplayed())
        compose.runOnIdle { FoldOverride.openAll = false }
        compose.waitForIdle()
        compose.onNodeWithText("dedans").assertIsDisplayed()
    }
}
