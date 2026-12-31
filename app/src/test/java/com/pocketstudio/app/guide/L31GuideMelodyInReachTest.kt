package com.pocketstudio.app.guide

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchWindows
import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import com.pocketstudio.model.i18n.Lang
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
 * L31-GUIDE-1, TUTOA-43 (tour 4 lotA/b #23, fr, phone at 200 %: « À toi : touche « Le son de la mélodie » » and the
 * Guide over the track list, the button not seen): « Quand le guide s'ouvre, je vois la piste et les boutons qu'il me demande
 * de toucher, à portée du pouce ». The button the card names stands whole in the panel's view, in the screen's lower half.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class L31GuideMelodyInReachTest : HumanTester("l31-guide-melody") {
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

    /** The button a card's « À toi : touche « … » » names: it opens a screen (« guide_open_… ») and stands in the step's own block. */
    private fun opened(): SemanticsNode? =
        compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("opens") { n ->
            n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.TestTag) { null }?.startsWith("guide_open_") == true
        }.and(hasAnyAncestor(hasTestTag("guide_step_block"))), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).firstOrNull()

    private fun namedButton(lang: Lang, device: String, font: Int) {
        begin(SeatOptions(lang = lang, device = device, font = font, simple = true))
        waitFor("the home's choices") { centerOf("welcome_guided") != null || centerOf("launch_new") != null }
        if (centerOf("welcome_guided") != null) tap("welcome_guided") else { tap("launch_new"); tap("starter_wizard") }
        if (centerOf("mode_card_simple") != null) tap("mode_card_simple")
        tap("wizard_family_Techno")
        tap("wizard_style_techno")
        tap("wizard_style_choose_techno")
        if (centerOf("wizard_create_now") != null) tap("wizard_create_now")
        waitFor("the Guide") { centerOf("guide_bar") != null }
        if (node("guide_panel") == null) tap("guide_bar")
        // The real Techno song opens on « Ton morceau est prêt ! », which names no button: its first choice leads to the melody's sound.
        waitFor("the ready card") { node("guide_option_drop") != null }
        repeat(6) {
            val more = listOf("guide_card_below", "guide_more_below").firstOrNull { centerOf(it) != null }
            if (node("guide_option_drop")?.let(::shownWhole) == false && more != null) tap(more)
        }
        assertTrue("the first choice not in view\n" + screenLines().joinToString("\n"), node("guide_option_drop")?.let(::shownWhole) == true)
        tap("guide_option_drop")
        waitFor("the sound card") { node("guide_card_start.sound") != null }
        waitFor("a card naming a button") { opened() != null }
        act("attends 1")
        val m = ApplicationProvider.getApplicationContext<android.app.Application>().resources.displayMetrics
        val target = opened()
        assertNotNull("no named button\n" + screenLines().joinToString("\n"), target)
        assertTrue("the card does not name the melody's sound", target!!.config[androidx.compose.ui.semantics.SemanticsProperties.TestTag] == "guide_open_melody")
        val b = BenchWindows.drawnBounds(target, m)
        val floor = node("guide_more_below")?.let { BenchWindows.drawnBounds(it, m).top }
            ?: BenchWindows.drawnBounds(node("guide_panel")!!, m).bottom
        assertTrue(
            "$lang $device $font %: the named button not in the panel's view ($b, its size ${target.size}, the panel's floor at $floor)\n" +
                screenLines().joinToString("\n"),
            shownWhole(target) && b.height >= target.size.height - 1f && b.bottom <= floor + 1f,
        )
        val h = m.heightPixels.toFloat()
        assertTrue("$lang $device $font %: the named button out of the thumb's reach ($b on a screen $h high)", b.top >= h * 0.4f)
    }

    @Test
    fun frenchPhoneAt200() = namedButton(Lang.FR, "phone", 200)
}
