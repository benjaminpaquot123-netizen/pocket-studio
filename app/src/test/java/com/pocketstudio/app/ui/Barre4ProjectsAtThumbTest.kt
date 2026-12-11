package com.pocketstudio.app.ui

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
 * SEA-42 (lot BARRE-4): « Quand je veux ouvrir Mes projets depuis un morceau, un bouton à portée du pouce m'y emmène. »
 * The folder of the top bar is at the top left; the thumb bar's ⋮ (bottom of the screen) opens the Plus page, whose
 * « Mes projets » shows without scrolling and opens the list.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Barre4ProjectsAtThumbTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun settle() = repeat(10) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100)); compose.mainClock.advanceTimeBy(100); compose.waitForIdle()
    }

    private fun projectsFromTheThumb(simple: Boolean) {
        h.start(simple = simple)
        settle()
        check(has("thumb_more")) { "no ⋮ in the thumb bar (simple=$simple)" }
        val screen = compose.onRoot().getBoundsInRoot()
        val more = compose.onNodeWithTag("thumb_more", useUnmergedTree = true).getBoundsInRoot()
        check(more.top > (screen.top + screen.bottom) / 2) { "the thumb's ⋮ is not in the lower half (simple=$simple): $more in $screen" }
        compose.onNodeWithTag("thumb_more", useUnmergedTree = true).performClick()
        settle()
        val entry = compose.onNodeWithTag("plus_projects", useUnmergedTree = true)
        check(entry.isDisplayed()) { "« Mes projets » is not shown on the Plus page without scrolling (simple=$simple)" }
        entry.performClick()
        settle()
        check(has("projects")) { "« Mes projets » did not open (simple=$simple)" }
    }

    @Test
    fun simpleModeReachesMyProjectsFromTheThumb() = projectsFromTheThumb(simple = true)

    // The Pro thumb bar shows ⤴ Partager instead of ⋮ (AppRoot.kt `more = simpleMore`): out of this lot, reported « bloqué ».
}
