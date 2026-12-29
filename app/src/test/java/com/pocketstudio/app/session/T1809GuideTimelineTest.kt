package com.pocketstudio.app.session

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onFirst
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.human.BenchWindows
import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** V2-153, the whole app on a phone: « J'ouvre la ligne du temps avec le Guide : je vois au moins trois pistes sans bouton posé dessus. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class T1809GuideTimelineTest : HumanTester("t1809-guide-timeline") {
    @Before
    fun aloneOnly() = assumeTrue("not during a seat", System.getProperty("ps.human.dir").isNullOrBlank())

    private fun tap(tag: String) {
        val at = centerOf(tag) ?: throw AssertionError("« $tag » not on screen:\n" + screenLines().joinToString("\n"))
        act("touche ${at.first} ${at.second}")
    }

    private fun waitFor(tag: String) {
        val until = System.currentTimeMillis() + 60_000
        while (centerOf(tag) == null && System.currentTimeMillis() < until) act("attends 0.5")
    }

    private fun bounds(prefix: String) = compose.onAllNodes(
        SemanticsMatcher("tag from $prefix") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith(prefix) == true },
        useUnmergedTree = true,
    ).fetchSemanticsNodes(atLeastOneRootRequired = false)
        .map { BenchWindows.drawnBounds(it, ApplicationProvider.getApplicationContext<android.app.Application>().resources.displayMetrics) }
        .filter { it.height() > 0 && it.width() > 0 }

    /** The tracks shown whole (56 dp) with no zoom button at their height. */
    private fun freeTracks(): Int {
        val buttons = bounds("timeline_zoom_") + bounds("timeline_fit")
        val whole = 55 * ApplicationProvider.getApplicationContext<android.app.Application>().resources.displayMetrics.density
        return bounds("timeline_header_").count { t -> t.height() >= whole && buttons.none { it.top < t.bottom && it.bottom > t.top } }
    }

    @Test
    fun theGuidesLineLeavesThreeTracksFree() {
        begin(SeatOptions(device = "phone", font = 100, simple = false))
        waitFor("launch_new")
        tap("launch_new")
        tap("starter_wizard")
        if (centerOf("mode_card_pro") != null) tap("mode_card_pro")
        for (t in listOf("wizard_family_Techno", "wizard_style_techno", "wizard_style_choose_techno", "wizard_create_now")) tap(t)
        waitFor("tab_Structure")
        tap("tab_Structure")
        tap("structure_timeline")
        act("attends 1")
        assertTrue("the Guide is there", centerOf("guide_bar") != null)
        compose.onAllNodes(isRoot()).onFirst().captureRoboImage("screenshots/t1809-guide-replie.png")
        val folded = freeTracks()
        assertTrue("$folded tracks free of the zoom", folded >= 3)
        // Its panel open: what is left of the tracks has no button on it either.
        tap("guide_bar")
        act("attends 1")
        compose.onAllNodes(isRoot()).onFirst().captureRoboImage("screenshots/t1809-guide-ouvert.png")
        val grid = bounds("timeline_grid").single()
        assertTrue("no button on the tracks left", (bounds("timeline_zoom_") + bounds("timeline_fit")).none { it.bottom > grid.top })
    }
}
