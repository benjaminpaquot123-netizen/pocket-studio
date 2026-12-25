package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * T13 P-g11 (seat compo-pro lotB, screens 132–141): one curve drawn, the mixer said « 2 réglages bougent tout seuls ».
 * « Le compte "N réglages bougent tout seuls" est juste (1 courbe = 1). » A lane opened but left empty moves nothing.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-xxhdpi")
class T13AutomationCountTest {
    @get:Rule val compose = createComposeRule()

    private fun mixer(lanes: List<AutomationLane>) {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    MixerScreen(List(5) { Channel() }, { FloatArray(NativeEngine.METERS) }, MixerActions(), automation = AutomationUi(lanes, 16))
                }
            }
        }
        compose.waitForIdle()
    }

    private fun shows(lanes: List<AutomationLane>, words: String) {
        mixer(lanes)
        assertTrue("« $words » not shown", compose.onAllNodesWithText(words).fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun oneCurveDrawnAndOneLeftEmptyCountsOne() = shows(
        listOf(
            AutomationLane(AutoTarget(AutoTarget.VOLUME, 1)).withPoint(0, 0.2f).withPoint(8, 0.9f),
            AutomationLane(AutoTarget(AutoTarget.VOLUME, 2)),
        ),
        "1 réglage bouge tout seul.",
    )

    @Test
    fun onlyEmptyLanesCountNothing() = shows(
        listOf(AutomationLane(AutoTarget(AutoTarget.VOLUME, 1))),
        "Rien ne bouge encore : fais s'ouvrir un filtre, monter un volume…",
    )

    private fun stripBadges() = compose.onAllNodesWithContentDescription("Ce qui bouge sur cette piste", useUnmergedTree = true).fetchSemanticsNodes().size

    /** Relecture: a strip's « ce qui bouge » badge counts as the card does: a lane left empty shows none. */
    @Test
    fun aStripWithOnlyAnEmptyLaneShowsNoMovingBadge() {
        mixer(listOf(AutomationLane(AutoTarget(AutoTarget.VOLUME, 1))))
        assertEquals("an empty lane showed a moving badge", 0, stripBadges())
    }

    @Test
    fun aStripWithADrawnLaneShowsItsMovingBadge() {
        mixer(listOf(AutomationLane(AutoTarget(AutoTarget.VOLUME, 1)).withPoint(0, 0.2f).withPoint(8, 0.9f)))
        assertTrue("a drawn lane showed no moving badge", stripBadges() >= 1)
    }
}
