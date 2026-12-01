package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 10, lot T10-AIDE, G-5 and MISC-16: at 130 % the « ? » labels sat on what they name (« Tempo » on the BPM,
 * « Jouer d'une partie » on Intro, « Opnemen » on its icon) or on another control (« Je sporen » on « Klanken »),
 * and in the Mode simple the « Rythme » tab was labelled « Batterie ».
 * Acceptance: « À 130 %, chaque étiquette d'aide se lit à côté de son bouton, sans en cacher aucun » and
 * « L'aide dit "Rythme" comme le bouton qu'elle montre ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class Tour10AideHelpLabelsTest {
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

    private fun labels(): List<Pair<String, Rect>> = compose.onAllNodes(labelTag, useUnmergedTree = true).fetchSemanticsNodes()
        .filter { it.layoutInfo.isPlaced && it.boundsInRoot.width > 0f }
        .map { it.config[SemanticsProperties.TestTag].removePrefix("help_label_") to it.boundsInRoot }

    private fun boundsOf(tag: String): Rect? =
        compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.let(SemanticsNode::boundsInRoot)

    private fun Rect.overlapsBy(o: Rect, slack: Float = 1f) = left < o.right - slack && o.left < right - slack && top < o.bottom - slack && o.top < bottom - slack

    private fun labelsClear(simple: Boolean, lang: Lang) {
        h.start(simple = simple, scale = 1.3f, lang = lang)
        tap("help_labels_button")
        compose.mainClock.advanceTimeBy(500)
        compose.waitForIdle()
        val what = "${if (simple) "Simple" else "Complet"} $lang 130 %"
        val shown = labels()
        assertTrue("$what: labels shown ${shown.map { it.first }}", shown.size >= 5)
        for ((i, a) in shown.withIndex()) {
            // Never on its own control: the label is read beside what it names.
            boundsOf(a.first)?.let { own -> assertTrue("$what: « ${a.first} »'s label ${a.second} sits on its own control $own", !a.second.overlapsBy(own)) }
            for ((j, b) in shown.withIndex()) {
                if (i < j) assertTrue("$what: the labels of ${a.first} and ${b.first} overlap", !a.second.overlapsBy(b.second))
                if (i != j) boundsOf(b.first)?.let { other ->
                    val middle = other.deflate(minOf(other.width, other.height) * 0.3f)
                    assertTrue("$what: « ${a.first} »'s label sits on « ${b.first} »", !a.second.overlapsBy(middle, 0f))
                }
            }
        }
    }

    @Test fun simpleFrench() = labelsClear(simple = true, lang = Lang.FR)

    @Test fun simpleDutch() = labelsClear(simple = true, lang = Lang.NL)

    @Test fun fullFrench() = labelsClear(simple = false, lang = Lang.FR)

    @Test fun fullDutch() = labelsClear(simple = false, lang = Lang.NL)

    @Test
    fun theRhythmTabIsCalledRhythm() {
        h.start(simple = true)
        tap("help_labels_button")
        compose.mainClock.advanceTimeBy(500)
        compose.waitForIdle()
        val words = compose.onAllNodesWithTag("help_label_tab_simple_Rythme", useUnmergedTree = true).fetchSemanticsNodes().first()
            .config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }
        assertEquals(tr("Rythme"), words)
    }
}
