package com.pocketstudio.app.mixer

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.hasTestTag
import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Report 0.22.1-5: the Mix's export panel, scrolled to, covered the tracks, and touching « Mix » again left it
 * there. Touching the Mix's tab while already on it brings the tracks back at the top.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class MixRetapBackToTopTest : HumanTester("mix-retap-top") {
    @Before
    fun notOnTheBench() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    private fun tap(tag: String) {
        val at = centerOf(tag)
        assertNotNull("nothing to touch: $tag\n" + screenLines().joinToString("\n"), at)
        act("touche ${at!!.first} ${at.second}")
    }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!done()) {
            assertTrue("$what never came\n" + screenLines().joinToString("\n"), System.currentTimeMillis() < until)
            act("attends 0.5")
        }
    }

    private fun node(tag: String): SemanticsNode? =
        compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).firstOrNull()

    private fun where(tag: String) = node(tag)?.let { com.pocketstudio.app.human.BenchWindows.drawnBounds(it, androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>().resources.displayMetrics).toString() } ?: "absent"

    @Test
    fun touchingMixAgainBringsTheTracksBack() {
        begin(SeatOptions(device = "phone", font = 100, simple = false))
        waitFor("the home's choices") { centerOf("launch_new") != null }
        tap("launch_new")
        tap("starter_wizard")
        if (centerOf("mode_card_pro") != null) tap("mode_card_pro")
        tap("wizard_family_Techno")
        tap("wizard_style_techno")
        tap("wizard_style_choose_techno")
        tap("wizard_create_now")
        waitFor("the song's spaces") { centerOf("tab_Mix") != null }
        tap("tab_Mix")
        waitFor("the mixer's strips") { node("strip_more_0") != null }
        // Down to the export card, as a finger does: the first strip's « ⋯ » goes out of sight.
        val m = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>().resources.displayMetrics
        val x = m.widthPixels / 2f
        repeat(12) {
            if (node("export_target")?.let { shownWhole(it) } == true) return@repeat
            act("glisse $x ${m.heightPixels * 0.7f} $x ${m.heightPixels * 0.25f}")
            act("attends 0.5")
        }
        act("attends 1")
        assertFalse("the export card is not below the strips: ${where("strip_more_0")} / ${where("export_target")}\n" + screenLines().joinToString("\n"),
            node("strip_more_0")?.let { shownWhole(it) } == true)
        tap("tab_Mix")
        act("attends 1")
        assertTrue("touching « Mix » again left the export card in front: ${where("strip_more_0")}\n" + screenLines().joinToString("\n"), node("strip_more_0")?.let { shownWhole(it) } == true)
    }
}
