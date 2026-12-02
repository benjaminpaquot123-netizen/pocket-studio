package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Mixer
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 11, G2d (seat Cb, gesture 189, screen 193): the amber « Nouvelle courbe : dessine-la ci-dessous. » over a curve just
 * made went at the first change of that curve (its kind, or a first stroke): the lit lane was found by the lane's whole
 * value, a changed curve no longer matched it; the note and the frame went and the curve rose 64 px under the finger.
 * Acceptance: « L'aide jaune au-dessus de la courbe d'automation ne disparaît pas au premier trait (rien ne bouge). »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h800dp-xxhdpi")
class T11AppFreshNoteStaysTest {
    @get:Rule
    val compose = createComposeRule()

    private fun settle() = repeat(3) { compose.mainClock.advanceTimeBy(500); compose.waitForIdle() }

    private fun exists(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun top(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().positionInRoot.y

    @Test
    fun theNoteStaysAndNothingMovesAtTheFirstChange() {
        val target = AutoTarget(AutoTarget.VOLUME, 0)
        var lanes by mutableStateOf(emptyList<AutomationLane>())
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.height(700.dp).verticalScroll(rememberScrollState())) {
                    AutomationCard(AutomationUi(lanes, 16), List(16) { Channel() }, emptyList(), AutomationActions(add = { t -> lanes = lanes + AutomationLane(t) }))
                }
            }
        }
        compose.onNodeWithTag("automation_add").performClick()
        compose.onNodeWithTag("pick_track_0").performClick()
        compose.onNodeWithTag("pick_${target.pack()}").performClick()
        settle()
        assertTrue("the new curve's note is there", exists("auto_fresh_0"))
        val before = top("auto_track_0")
        // A first stroke: one point set on the curve.
        lanes = listOf(lanes[0].copy(values = lanes[0].values.mapIndexed { i, v -> if (i == 0) 0.8f else v }))
        settle()
        assertTrue("« Nouvelle courbe » went at the first stroke", exists("auto_fresh_0"))
        assertEquals("the curve moved under the finger", before, top("auto_track_0"), 0.5f)
        // Its kind changed (« Par partie »): the same curve, still lit.
        lanes = listOf(lanes[0].copy(mode = AutomationLane.PER_SCENE))
        settle()
        assertTrue("« Nouvelle courbe » went when its kind changed", exists("auto_fresh_0"))
    }
}
