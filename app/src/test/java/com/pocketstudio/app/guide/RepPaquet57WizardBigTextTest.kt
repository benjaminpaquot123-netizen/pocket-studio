package com.pocketstudio.app.guide

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.hasTestTag
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchWindows
import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Lot REP-PAQUET-57, third pass: « En texte 200 %, petit téléphone compris, avec « Mon premier morceau », on voit une tuile de
 * style et on la touche sans tomber sur un autre bouton ; la phrase du Guide reste lisible en entier. » The phrase stood in the
 * fixed header and pushed the styles off the screen. Played with a finger that only touches what it sees.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class RepPaquet57WizardBigTextTest : HumanTester("rep-paquet-57-wizard") {
    @Before
    fun notOnTheBench() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    private val metrics get() = ApplicationProvider.getApplicationContext<android.app.Application>().resources.displayMetrics

    private fun node(tag: String): SemanticsNode? =
        compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).firstOrNull()

    private fun tap(tag: String) {
        val at = centerOf(tag)
        assertNotNull("nothing to touch: $tag\n" + screenLines().joinToString("\n"), at)
        assertTrue("$tag is off the screen: $at on ${metrics.widthPixels} x ${metrics.heightPixels}", at!!.second < metrics.heightPixels)
        act("touche ${at.first} ${at.second}")
    }

    private fun look(name: String) {
        System.getProperty("ps.look.dir")?.takeIf { it.isNotBlank() }?.let { shot(File(it, "$name.png")) }
    }

    private fun styleSeenAndTouched(lang: Lang, device: String) {
        begin(SeatOptions(lang = lang, device = device, font = 200, simple = true))
        val until = System.currentTimeMillis() + 60_000
        while (centerOf("welcome_guided") == null && centerOf("launch_new") == null) {
            assertTrue("the home's choices never came", System.currentTimeMillis() < until)
            act("attends 0.5")
        }
        if (centerOf("welcome_guided") != null) tap("welcome_guided") else { tap("launch_new"); tap("starter_wizard") }
        if (centerOf("mode_card_simple") != null) tap("mode_card_simple")
        look("$device-1")
        val phrase = node("wizard_with_guide")
        assertTrue("the Guide's phrase is not read whole", phrase != null && shownWhole(phrase))
        tap("wizard_family_Techno")
        look("$device-2")
        val tile = node("wizard_style_techno")
        assertNotNull("the style's tile is not there\n" + screenLines().joinToString("\n"), tile)
        val seen = BenchWindows.drawnBounds(tile!!, metrics)
        assertEquals("the style's tile is not seen whole ($seen)", tile.size.height.toFloat(), seen.height, 1f)
        tap("wizard_style_techno")
        look("$device-3")
        val choose = node("wizard_style_choose_techno")
        assertTrue("the touch did not open the style's tile\n" + screenLines().joinToString("\n"), choose != null && shownWhole(choose))
    }

    @Test
    fun frenchPhoneAt200() = styleSeenAndTouched(Lang.FR, "phone")

    @Test
    fun hindiSmallPhoneAt200() = styleSeenAndTouched(Lang.HI, "phone360")
}
