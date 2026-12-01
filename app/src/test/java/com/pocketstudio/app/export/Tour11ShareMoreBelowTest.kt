package com.pocketstudio.app.export

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 11, MISC-04 (screens review, tour 10): on « Partager », the lines under the edge (« Autres fichiers », the
 * project's .zip) only faded out: nothing said a button waited below. While more waits below, a hint says so in words
 * (« ↓ La suite »), and a touch on it brings the rest up; at the end, it goes.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
class Tour11ShareMoreBelowTest {
    @get:Rule
    val compose = createComposeRule()

    private val ui = ShareSheetUi(
        name = "Mon morceau", seconds = 158, parts = 4, checks = listOf(ShareCheck.Short(25)), projectName = "Mon morceau", lufs = -12.0,
    )

    @Test
    fun aHintSaysMoreWaitsBelow() {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxWidth().height(430.dp)) { ShareSheetContent(ui, ShareSheetActions(sendProject = {}), page = true, simple = true) }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("share_more_below", useUnmergedTree = true).assertIsDisplayed()
        assertTrue(compose.onAllNodesWithTag("share_more_below", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        compose.onNodeWithTag("share_more_below", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        assertEquals("the hint stays once the end is in sight", 0,
            compose.onAllNodesWithTag("share_more_below", useUnmergedTree = true).fetchSemanticsNodes().size)
        assertTrue(tr("La suite").isNotBlank())
    }
}
