package com.pocketstudio.app.padlive

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.LayoutDirection
import com.pocketstudio.app.live.LiveActions
import com.pocketstudio.app.live.LivePanelTab
import com.pocketstudio.app.live.LiveScreen
import com.pocketstudio.app.live.LiveScreenUi
import com.pocketstudio.model.LiveDivision
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot C18T-17: the Live rolls in Arabic (right to left). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t17SensTest {
    @get:Rule
    val compose = createComposeRule()

    /** Live › Effets › Répéter: the roll told for a finger put on each pad. */
    private fun liveRolls(dir: LayoutDirection): List<LiveDivision?> {
        val told = ArrayList<LiveDivision?>()
        val actions = LiveActions(roll = { if (it != null) told += it })
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides dir) {
                PocketStudioTheme { LiveScreen(LiveScreenUi(Project(), LiveState.on(0), clock = 5, playing = true), actions, initialTab = LivePanelTab.Effets) }
            }
        }
        compose.onNodeWithTag("live_page_ROLLS").performClick()
        compose.waitForIdle()
        LiveDivision.ROLLS.take(3).forEach { d ->
            val at = compose.onNodeWithTag("live_roll_${d.name}", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.center
            compose.onRoot().performTouchInput { down(at); up() }
            compose.waitForIdle()
        }
        return told
    }

    /** The reference: left to right, the pad touched is the one that rolls. */
    @Test
    fun leftToRightTheRollTouchedPlays() = assertEquals(LiveDivision.ROLLS.take(3), liveRolls(LayoutDirection.Ltr))

    @Test
    fun rightToLeftTheRollTouchedPlays() = assertEquals(LiveDivision.ROLLS.take(3), liveRolls(LayoutDirection.Rtl))
}
