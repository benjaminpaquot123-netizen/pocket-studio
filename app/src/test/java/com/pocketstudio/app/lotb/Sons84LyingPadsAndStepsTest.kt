package com.pocketstudio.app.lotb

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.rhythm.LiveUi
import com.pocketstudio.app.rhythm.RhythmActions
import com.pocketstudio.app.rhythm.RhythmScreen
import com.pocketstudio.app.rhythm.TransportUi
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * SONS-84 (tour 4, phone lying down, simple mode, the tutorial open): « Téléphone couché, je vois les 3 rangées de pads
 * et les pas sans faire défiler. » Beside the rail the page of an 800 × 360 phone is 720 dp wide; under the top bar, the
 * tempo line and the tutorial's panel about 190 dp are left. The third row of pads and the steps needed a scroll.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w800dp-h360dp-land-hdpi")
class Sons84LyingPadsAndStepsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun end() = TutoHints.reset()

    private fun notWhole(): List<String> {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.size(720.dp, 190.dp)) {
                    RhythmScreen(Project(), TransportUi(), { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions(), simple = true)
                }
            }
        }
        compose.waitForIdle()
        // Three rows of pads (pads 0 to 11) and both rows of the bar's sixteen steps.
        return (0 until 12).map { "pad_$it" }.plus((0 until 16).map { "step_$it" }).mapNotNull { tag ->
            val n = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().firstOrNull() ?: return@mapNotNull "$tag missing"
            val c = n.layoutInfo.coordinates
            val shown = c.boundsInWindow()
            if (shown.height < c.size.height - 1f || shown.width < c.size.width - 1f) "$tag ${shown.height}/${c.size.height}px" else null
        }
    }

    @Test
    fun lyingDownWithTheTutorialThePadsRowsAndTheStepsShowWithoutScrolling() {
        TutoHints.active = true
        val cut = notWhole()
        assertTrue("lying down, the tutorial open, these need a scroll: $cut", cut.isEmpty())
    }

    @Test
    fun lyingDownThePadsRowsAndTheStepsShowWithoutScrolling() {
        val cut = notWhole()
        assertTrue("lying down, these need a scroll: $cut", cut.isEmpty())
    }
}
