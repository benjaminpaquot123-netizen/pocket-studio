package com.pocketstudio.app.midi

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.midi.Controllers
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs
import kotlin.math.max

/**
 * Tour 11, lot R, mo6 + mo7 (« Les rangées du rythme et du contrôleur MIDI restent dans la zone d'estompage (rien ne
 * déborde) »): on a 360 dp phone at 130 %, the MIDI controller's two rows (the legend's screens, « Apprendre une autre
 * commande ») go on past the card; each says so at its far end as every other row of the app does: faded there, with
 * the small chevron pointing to what waits. Read on the pixels.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class T11RControllerRowsFadeTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tidy() = RuntimeEnvironment.setFontScale(1f)

    private fun far(a: Color, b: Color) = max(abs(a.red - b.red), max(abs(a.green - b.green), abs(a.blue - b.blue)))

    /**
     * The row holding [tag] is faded at its right end: its last column, over its middle third, shows the card's own
     * ground (read in the card's padding just left of the row), whatever item is cut there.
     */
    private fun fadedAtItsEnd(tag: String): Boolean {
        val rowNode = compose.onNode(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange) and hasAnyDescendant(hasTestTag(tag)), useUnmergedTree = true,
        )
        val image = rowNode.captureToImage().toPixelMap()
        val row = rowNode.fetchSemanticsNode().boundsInRoot
        val cardNode = compose.onNode(hasTestTag("controller_card"))
        val card = cardNode.fetchSemanticsNode().boundsInRoot
        val ground = cardNode.captureToImage().toPixelMap()[(row.left - card.left).toInt() - 4, (row.center.y - card.top).toInt()]
        var worst = 0f
        for (y in image.height / 3 until image.height * 2 / 3) worst = max(worst, far(image[image.width - 1, y], ground))
        println("$tag: worst ${"%.3f".format(worst)} off the card's ground")
        return worst < 0.06f
    }

    @Test
    fun bothRowsSayMoreWaitsAtTheirEnd() {
        RuntimeEnvironment.setFontScale(1.3f)
        val profile = Controllers.MINILAB3
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(12.dp)) {
                    ControllerCard(ControllerCardUi(controller = ControllerInfo("Minilab3 MIDI", "USB", profile)), ControllerCardActions())
                }
            }
        }
        compose.waitForIdle()
        val problems = listOfNotNull(
            "the legend's screens".takeUnless { fadedAtItsEnd("controller_screen_${KnobScreen.Rythme.name}") },
            "« Apprendre une autre commande »".takeUnless { fadedAtItsEnd("controller_learn_fader_0") },
        )
        assertTrue("no fade at the end of: $problems", problems.isEmpty())
    }
}
