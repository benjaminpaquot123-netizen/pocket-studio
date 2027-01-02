package com.pocketstudio.app.coquille

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * SEA-42 Pro (lot COQUILLE-6): « En mode Pro, quand je veux ouvrir Mes projets depuis un morceau, un bouton à portée du
 * pouce m'y emmène. » The Pro thumb bar keeps ⤴ Partager; the button in the lower half is the thumb bar's « Morceaux ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Coquille6ProjectsAtThumbProTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun settle() = repeat(10) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100)); compose.mainClock.advanceTimeBy(100); compose.waitForIdle()
    }

    @Test
    fun proModeReachesMyProjectsFromTheThumb() {
        h.start(simple = false)
        settle()
        check(has("thumb_bar")) { "no thumb bar in Pro" }
        check(has("thumb_projects")) { "no « Morceaux » in the Pro thumb bar" }
        check(has("thumb_share")) { "the Pro thumb bar lost ⤴ Partager" }
        val screen = compose.onRoot().getBoundsInRoot()
        val button = compose.onNodeWithTag("thumb_projects", useUnmergedTree = true)
        val at = button.getBoundsInRoot()
        check(at.top > (screen.top + screen.bottom) / 2) { "« Morceaux » is not in the lower half: $at in $screen" }
        check(button.isDisplayed())
        button.performClick()
        settle()
        check(has("projects")) { "« Mes projets » did not open" }
    }
}
