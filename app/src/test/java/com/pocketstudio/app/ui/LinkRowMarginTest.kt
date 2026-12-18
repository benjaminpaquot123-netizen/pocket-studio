package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.LinkRow
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * REV-240 « LinkRow a une marge »: when the title and the line under it take several lines, the words no longer touch
 * the top and the bottom of the row's background.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class LinkRowMarginTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aTallRowsWordsKeepAMarginAboveAndBelow() {
        val title = "Exporter le morceau entier avec toutes ses parties"
        val sub = "Un fichier par piste, rangé dans Musique, prêt à envoyer ou à ouvrir dans un autre logiciel de musique"
        compose.setContent {
            PocketStudioTheme { LinkRow(title, {}, Modifier.width(220.dp).testTag("row"), subtitle = sub) }
        }
        compose.waitForIdle()
        val row = compose.onNodeWithTag("row").fetchSemanticsNode().boundsInRoot
        val top = compose.onNodeWithText(title, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val bottom = compose.onNodeWithText(sub, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val density = compose.density.density
        assertTrue("the row grew past 56 dp (several lines): ${row.height / density} dp", row.height / density > 60f)
        assertTrue("the title touches the top: ${(top.top - row.top) / density} dp", top.top - row.top >= 6f * density - 0.5f)
        assertTrue("the last line touches the bottom: ${(row.bottom - bottom.bottom) / density} dp", row.bottom - bottom.bottom >= 6f * density - 0.5f)
    }

    /** FIX-MX (SpacesTest « Mes pistes »): a row whose words hold on one line keeps its 56 dp, no margin added. */
    @Test
    fun aShortRowStaysAt56Dp() {
        compose.setContent { PocketStudioTheme { LinkRow("Batterie", {}, Modifier.width(300.dp).testTag("row"), subtitle = "Changer le son") } }
        compose.waitForIdle()
        val h = compose.onNodeWithTag("row").fetchSemanticsNode().boundsInRoot.height / compose.density.density
        assertTrue("a one-line row grew: $h dp", h < 56.5f)
    }
}
