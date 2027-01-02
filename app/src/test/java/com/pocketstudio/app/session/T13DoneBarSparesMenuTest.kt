package com.pocketstudio.app.session

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.After
import com.pocketstudio.app.ui.doneBarMs
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 13, T13-toast (« Après un changement dans la feuille d'une partie, je touche aussitôt ⋮ d'une autre partie : sa
 * feuille s'ouvre et mon changement reste. »): « Fait : … Annuler » sat over the parts' « ⋮ » column, so a finger meant
 * for the next part's « ⋮ » hit « Annuler » and undid the change. Its « Annuler » now stays clear of every « ⋮ ».
 * Lot CŒUR-R3: since C09 the line lies over the top bar, never over the page, so « Annuler » may share the ⋮ column's
 * x as long as it is off every ⋮ itself. This replaces the old check « undo.right <= m.left || undo.left >= m.right »
 * (x alone, made when the line floated over the page's bottom, where any x in the column met a ⋮ as the list scrolls).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
@com.pocketstudio.app.GardeTransverse
class T13DoneBarSparesMenuTest : HumanTester("t13-done-bar-menu") {
    // Lot BARRE-1, DIALOG-79: the line now goes after 2.5 s, and closing the part sheet here (a bench touch settles a
    // second) takes longer than that; these gestures keep the six seconds the line had, its own time is Barre1DoneBarQuickTest's.
    private var appLine = 0L

    @Before
    fun theLineStaysForTheGestures() { appLine = doneBarMs; doneBarMs = 6000L }

    @After
    fun theLineBack() { doneBarMs = appLine }

    @Before
    fun notOnTheBench() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    private fun tap(tag: String) {
        val at = reachTag(tag)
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

    @Test fun annulerStaysOffThePartsMenus() {
        begin(SeatOptions(lang = Lang.FR, device = "phone", font = 100, simple = true))
        waitFor("the home's choices") { centerOf("welcome_guided") != null || centerOf("launch_new") != null }
        if (centerOf("welcome_guided") != null) tap("welcome_guided") else { tap("launch_new"); tap("starter_wizard") }
        if (centerOf("mode_card_simple") != null) tap("mode_card_simple")
        for (t in listOf("wizard_family_Techno", "wizard_style_techno", "wizard_style_choose_techno", "wizard_create_now")) {
            if (reachTag(t) != null) tap(t)
        }
        waitFor("the song's tabs") { centerOf("tab_simple_Morceau") != null }
        tap("tab_simple_Morceau")
        centerOf("guide_later")?.let { act("touche ${it.first} ${it.second}") }
        act("attends 1")
        tap("part_menu_0")
        waitFor("the part's sheet") { centerOf("part_longer") != null }
        tap("part_longer")
        // Lot SESSION-SYNTH, P-g7: the sheet stays open after a choice, saying what it did; « Fermer » closes it.
        waitFor("the sheet saying what it did") { centerOf("part_sheet_done") != null }
        tap("part_sheet_close")
        waitFor("the sheet closing") { centerOf("part_sheet") == null }
        val undo = compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.TestTag, "done_undo"), useUnmergedTree = true)
            .fetchSemanticsNodes().single().boundsInRoot
        val menus = compose.onAllNodes(SemanticsMatcher("a part's ⋮") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("part_menu_") == true })
            .fetchSemanticsNodes().map { it.boundsInRoot }
        assertTrue("no part's ⋮ on the page", menus.isNotEmpty())
        menus.forEach { m ->
            assertTrue("« Annuler » ($undo) lies over a part's ⋮ ($m): a finger for the next ⋮ undoes the change",
                !undo.overlaps(m))
        }
        // The line stays over the top bar, above the page and its list of parts (C09): no ⋮ scrolls under it.
        val bar = compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.TestTag, "top_bar"), useUnmergedTree = true)
            .fetchSemanticsNodes().single().boundsInRoot
        assertTrue("« Annuler » ($undo) goes down past the top bar ($bar), over the parts' list", undo.bottom <= bar.bottom + 1f)
    }
}
