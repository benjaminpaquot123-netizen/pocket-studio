package com.pocketstudio.app.ui

import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * TUTO-ECRANS, defect 6 (RETOURS 2026-11-14, « J'ai cliqué sur j'apprends et ensuite un grand vide »): after
 * « J'apprends », « Simple ou Pro ? » left dark bands above and below its picture, the cards pushed to the bottom.
 * The title, the text, the picture and the cards stand together (no band over 32 dp between them), the whole step
 * centred: on a phone and on a tablet.
 */
@RunWith(RobolectricTestRunner::class)
class ModeStepCenteredTest {
    @get:Rule
    val compose = createComposeRule()

    private fun together(where: String) {
        compose.setContent { PocketStudioTheme { ModeStep(choose = {}, back = {}, tuto = true) } }
        compose.waitForIdle()
        val title = compose.onNodeWithText(tr("Simple ou Pro ?")).getBoundsInRoot()
        val help = compose.onNodeWithText(tr("Tu pourras"), substring = true).getBoundsInRoot()
        val card = compose.onNodeWithTag("mode_card_simple").getBoundsInRoot()
        val last = compose.onNodeWithTag("mode_card_pro").getBoundsInRoot()
        val step = compose.onNodeWithTag("mode_step").getBoundsInRoot()
        val d = compose.density.density
        val picture = compose.onAllNodes(hasTestTag("mode_step_picture")).fetchSemanticsNodes().firstOrNull()
            ?.let { it.boundsInRoot.top / d to it.boundsInRoot.bottom / d }
        var bottom = help.bottom.value
        var hole = 0f
        if (picture != null) {
            hole = maxOf(hole, picture.first - bottom)
            bottom = picture.second
        }
        hole = maxOf(hole, card.top.value - bottom)
        assertTrue("$where an empty band of ${hole.toInt()} dp inside the step", hole <= 32f)
        val above = title.top.value - step.top.value
        val below = step.bottom.value - last.bottom.value
        assertTrue("$where ${above.toInt()} dp above the title, ${below.toInt()} dp below the cards: not centred", above <= below + 48f)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-port-xhdpi")
    fun smallPhone() = together("phone 360")

    @Test
    @Config(qualifiers = "w411dp-h914dp-port-hdpi")
    fun phone() = together("phone 411")

    @Test
    @Config(qualifiers = "w800dp-h1280dp-port-xhdpi")
    fun tablet() = together("tablet")
}
