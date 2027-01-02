package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * L28-TUTO-2, SONS-83: « Quand le tuto me dit combien de cases il reste, je lis ce texte sans qu'un bandeau le
 * cache. » A message shown on the grid's line (« Mesure 7 → », a pad changed…) took the count's place for its
 * few seconds: the count stays beside it.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp")
class L28Tuto2GridCountTest {
    @get:Rule
    val compose = createComposeRule()

    @After fun tidy() = TutoHints.reset()

    private fun status(): String =
        compose.onNodeWithTag("tuto_grid_status", useUnmergedTree = true).fetchSemanticsNode().config
            .getOrNull(SemanticsProperties.Text)?.joinToString { it.text }.orEmpty()

    @Test fun theCountStaysWhileAMessageShows() {
        TutoHints.banner = tutoBarBanner(6, forward = true)
        compose.setContent {
            PocketStudioTheme { Box(Modifier.width(296.dp)) {
                TutoGridLine(bar = 6, bars = 8, pad = "Caisse claire", here = 4, elsewhere = null, go = {}, copy = null)
            } }
        }
        val s = status()
        assertTrue(s, s.contains("Encore 4 cases en pointillé ici") && s.contains(tutoBarBanner(6, forward = true)))
    }
}
