package com.pocketstudio.app.guide

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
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
 * L31-GUIDE-1, SEA-43 (tour 9 seat t9-29/a #87, hi, phone360 at 200 %: « और » opened a page showing only « वापस · और »,
 * its tiles under the fold): « Quand la barre ou le panneau du Guide est ouvert, il ne cache ni un onglet (paysage), ni les
 * tuiles de « Plus », ni le bas du clavier ». Upright, the Plus page shows at least one tile whole above the Guide's line.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class L31PlusTilesSeenTest : HumanTester("l31-plus-tiles") {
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

    private fun nodes(match: (String) -> Boolean): List<SemanticsNode> =
        compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("tile") { n ->
            n.config.getOrElseNullable(SemanticsProperties.TestTag) { null }?.let(match) == true
        }, useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false)

    private fun plusSeen(lang: Lang, device: String, font: Int) {
        begin(SeatOptions(lang = lang, device = device, font = font, simple = true))
        waitFor("the home's choices") { centerOf("welcome_guided") != null || centerOf("launch_new") != null }
        if (centerOf("welcome_guided") != null) tap("welcome_guided") else { tap("launch_new"); tap("starter_wizard") }
        if (centerOf("mode_card_simple") != null) tap("mode_card_simple")
        tap("wizard_family_Techno")
        tap("wizard_style_techno")
        tap("wizard_style_choose_techno")
        if (centerOf("wizard_create_now") != null) tap("wizard_create_now")
        waitFor("the song's tabs") { centerOf("thumb_more") != null }
        tilesSeen(lang, device, font)
    }

    /** The Plus page opened with a line (the Guide's or the tuto's) at the bottom: one tile at least is whole above it. */
    private fun tilesSeen(lang: Lang, device: String, font: Int) {
        tap("thumb_more")
        waitFor("the Plus page") { nodes { it == "plus_mine" }.isNotEmpty() }
        act("attends 0.5")
        val m = ApplicationProvider.getApplicationContext<android.app.Application>().resources.displayMetrics
        val lines = listOf("guide_bar", "tuto_panel", "tuto_banner").flatMap { tag ->
            compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false)
        }
        assertTrue("no Guide's or tuto's line at the bottom: nothing to test\n" + screenLines().joinToString("\n"), lines.isNotEmpty())
        val floor = lines.minOfOrNull { BenchWindows.drawnBounds(it, m).top } ?: Float.MAX_VALUE
        val tiles = nodes { it.startsWith("plus_") || it.startsWith("tool_") }
            // REP-TUTO-6: a real tile, not the list's own frame (« plus_tiles_list » once passed for one, no tile in sight).
            .filter { val tag = it.config.getOrElseNullable(SemanticsProperties.TestTag) { null }.orEmpty(); tag != "plus_leave" && !tag.startsWith("plus_tiles") }
        val seen = tiles.filter { shownWhole(it) && it.positionInRoot.y + it.size.height <= floor + 1f }
        assertTrue("$lang $device $font %: no tile of « Plus » whole above the Guide's line (at $floor)\n" + screenLines().joinToString("\n"), seen.isNotEmpty())
        // … and a touch on it opens it.
        val tile = seen.first()
        act("touche ${(tile.positionInRoot.x + tile.size.width / 2f).toInt()} ${(tile.positionInRoot.y + tile.size.height / 2f).toInt()}")
        act("attends 0.5")
        val name = tile.config.getOrElseNullable(SemanticsProperties.TestTag) { null }
        // « Accueil » lays the home over the page.
        val opened = if (name == "plus_home") nodes { it == "launch_page" || it == "launch" }.isNotEmpty() else nodes { it == "plus_mine" }.isEmpty()
        assertTrue("$lang $device $font %: « $name » touched, the page is still there\n" + screenLines().joinToString("\n"), opened)
    }

    @Test
    fun hindiSmallPhoneAt200() = plusSeen(Lang.HI, "phone360", 200)

    /** The seat itself: the grime course (chapter 1) going on, its line down, « और » touched from the keys' tab. */
    @Test
    fun hindiSmallPhoneAt200WithTheTuto() {
        val (o, warnings) = SeatOptions.parse(mapOf("lang" to "hi", "device" to "phone360", "font" to "200", "mode" to "simple", "amenee" to "tuto:grime:1"))
        assertTrue(warnings.toString(), warnings.isEmpty())
        begin(o)
        amenee("tuto:grime:1", java.io.File.createTempFile("amenee", ".txt").apply { deleteOnExit() })
        waitFor("the song's tabs") { centerOf("thumb_more") != null }
        if (centerOf("tuto_do") != null) tap("tuto_do")
        if (centerOf("tab_simple_Clavier") != null) tap("tab_simple_Clavier")
        tilesSeen(Lang.HI, "phone360", 200)
    }
}
