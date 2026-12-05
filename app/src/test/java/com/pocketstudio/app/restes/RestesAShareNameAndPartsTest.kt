package com.pocketstudio.app.restes

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import com.pocketstudio.app.export.ShareSheetActions
import com.pocketstudio.app.export.ShareSheetContent
import com.pocketstudio.app.export.ShareSheetUi
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Trap N3 and T14 N16: « Le partage affiche le vrai nom et le vrai nombre de parties ». A song of 8 rows over 3 distinct
 * parts read « 3 parties » (the tester counted 8), and the line under the name quoted only « My project 1 », not the
 * « My song » the share gives it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class RestesAShareNameAndPartsTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    private fun show(lang: Lang, rows: Int, parts: Int) {
        I18n.lang = lang
        compose.setContent {
            val ui = ShareSheetUi(name = "My song", seconds = 120, parts = parts, rows = rows, checks = emptyList(), projectName = "My project 1")
            PocketStudioTheme { ShareSheetContent(ui, ShareSheetActions(), page = false, simple = false) }
        }
        compose.waitForIdle()
    }

    @Test
    fun eightRowsOverThreePartsSayBoth() {
        show(Lang.EN, rows = 8, parts = 3)
        assertTrue("the 8 rows are not said", compose.onAllNodesWithText("8 passages", substring = true).fetchSemanticsNodes().isNotEmpty())
        assertTrue("the 3 distinct parts are not said", compose.onAllNodesWithText("3 different parts", substring = true).fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun oneRowPerPartSaysThePartsAlone() {
        show(Lang.FR, rows = 3, parts = 3)
        assertTrue(compose.onAllNodesWithText("3 parties", substring = true).fetchSemanticsNodes().isNotEmpty())
        assertTrue(compose.onAllNodesWithText("passages", substring = true).fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun theRenameLineSaysTheOldAndTheNewName() {
        show(Lang.EN, rows = 1, parts = 1)
        val text = compose.onNodeWithTag("share_renames", useUnmergedTree = true).fetchSemanticsNode()
            .config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty()
        assertTrue("« $text » lacks the old name", text.contains("My project 1"))
        assertTrue("« $text » lacks the new name", text.contains("My song"))
    }
}
