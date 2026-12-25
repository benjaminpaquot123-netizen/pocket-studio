package com.pocketstudio.app.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 11, R204 (RETOURS 204: « J'ai cliqué sur j'apprends et ensuite un grand vide »): « Après « J'apprends », je ne
 * vois jamais d'écran vide avant « Simple ou Pro ? ». » On a tall screen (tablet upright) the two modes' picture
 * stayed 260 dp high and left a 400 dp dark band above the cards: the same check as [ModeStepNoGapTest], taller.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w800dp-h1280dp-port-xhdpi")
class Tour11ModeStepTallTest {
    @get:Rule
    val compose = createComposeRule()

    private fun noHole(fontScale: Float, tuto: Boolean) {
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale)) {
                PocketStudioTheme { ModeStep(choose = {}, back = {}, tuto = tuto) }
            }
        }
        compose.waitForIdle()
        val where = "(${fontScale * 100} %, tuto=$tuto)"
        val title = compose.onNodeWithText(tr("Simple ou Pro ?")).getBoundsInRoot()
        val help = compose.onNodeWithText(tr("Tu pourras"), substring = true).getBoundsInRoot()
        val titleToHelp = help.top.value - title.bottom.value
        assertTrue("$where help text ${titleToHelp.toInt()} dp below the title: a hole", titleToHelp in 0f..48f)
        // What is drawn between the help text and the first card (a picture of the two modes) counts as filled.
        val card = compose.onNodeWithTag("mode_card_simple").getBoundsInRoot()
        val filled = compose.onAllNodesWithTagOrNull("mode_step_picture")
        var bottom = help.bottom.value
        var hole = 0f
        if (filled != null) {
            hole = maxOf(hole, filled.first - bottom)
            bottom = filled.second
        }
        hole = maxOf(hole, card.top.value - bottom)
        assertTrue("$where an empty band of ${hole.toInt()} dp above the cards", hole <= 160f)
        // Nor a dark screen above the title: the step starts in the screen's top quarter.
        assertTrue("$where the title ${title.top.value.toInt()} dp down the screen", title.top.value <= 320f)
    }

    private fun androidx.compose.ui.test.junit4.ComposeContentTestRule.onAllNodesWithTagOrNull(tag: String): Pair<Float, Float>? {
        val nodes = onAllNodes(androidx.compose.ui.test.hasTestTag(tag)).fetchSemanticsNodes()
        val n = nodes.firstOrNull() ?: return null
        return n.boundsInRoot.top / density.density to n.boundsInRoot.bottom / density.density
    }

    @Test
    fun noHoleBelowTheTitle() = noHole(1f, tuto = false)

    @Test
    fun noHoleBelowTheTitleForTheTutorial() = noHole(1f, tuto = true)

    @Test
    fun noHoleBelowTheTitleAtBigText() = noHole(1.3f, tuto = true)
}
