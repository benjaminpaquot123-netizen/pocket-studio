package com.pocketstudio.app.learn

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot L01, CMA-36 (« Het scherm labelen », « Podpisz ekran », the Live grid and the simple mode's song: labels on one
 * another). Acceptance: avec « Étiqueter l'écran », chaque étiquette est à côté de son bouton, lisible, sans en couvrir
 * une autre. The longer words of Dutch and Polish, on a small phone: no two labels overlap, each one is on the screen.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class L01HelpLabelsLanguagesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun tap(tag: String) {
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    private val labelTag = SemanticsMatcher("a « ? » label") { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("help_label_") == true }

    private fun Rect.overlapsBy(o: Rect, slack: Float = 1f) = left < o.right - slack && o.left < right - slack && top < o.bottom - slack && o.top < bottom - slack

    private fun assertClear(what: String) {
        compose.mainClock.advanceTimeBy(500)
        compose.waitForIdle()
        val shown = compose.onAllNodes(labelTag, useUnmergedTree = true).fetchSemanticsNodes()
            .filter { it.layoutInfo.isPlaced && it.boundsInRoot.width > 0f }
            .map { it.config[SemanticsProperties.TestTag].removePrefix("help_label_") to it.boundsInRoot }
        assertTrue("$what: labels shown ${shown.map { it.first }}", shown.size >= 3)
        val screen = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val bad = mutableListOf<String>()
        shown.forEach { (id, r) ->
            if (r.top < screen.top - 0.5f || r.bottom > screen.bottom + 0.5f || r.left < -0.5f || r.right > screen.right + 0.5f) bad += "« $id » off the screen $r"
        }
        for ((i, a) in shown.withIndex()) for ((j, b) in shown.withIndex()) if (i < j && a.second.overlapsBy(b.second)) bad += "« ${a.first} » on « ${b.first} »"
        assertTrue("$what:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    private fun simple(lang: Lang) {
        h.start(simple = true, lang = lang)
        tap("help_labels_button")
        assertClear("simple, $lang")
    }

    private fun live(lang: Lang) {
        h.start(lang = lang)
        tap("tab_Live")
        tap("help_labels_button")
        assertClear("Live, $lang")
    }

    @Test fun simpleModeInDutch() = simple(Lang.NL)

    @Test fun simpleModeInPolish() = simple(Lang.PL)

    @Test fun liveInDutch() = live(Lang.NL)

    @Test fun liveInPolish() = live(Lang.PL)
}
