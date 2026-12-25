package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * REV-162 « Les étiquettes « ? » de la barre du haut s'affichent toutes sur téléphone »: on a 360 dp phone, every
 * control of the top bar that has a label (« Enregistrer » among them, at 100 % and 130 %) shows it, rather than none for want of room.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class HelpLabelsTopBarPhoneTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private val labelTag = SemanticsMatcher("a « ? » label") { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("help_label_") == true }

    private fun everyTopBarControlIsLabelled(what: String) {
        compose.onNodeWithTag("help_labels_button").performClick()
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(500)
        compose.waitForIdle()
        val shown = compose.onAllNodes(labelTag, useUnmergedTree = true).fetchSemanticsNodes()
            .filter { it.layoutInfo.isPlaced && it.boundsInRoot.width > 0f }
            .map { it.config[SemanticsProperties.TestTag].removePrefix("help_label_") }.toSet()
        val onBar = listOf("top_projects", "top_undo", "top_record", "top_more", "top_share", "top_scene").filter { tag ->
            compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().any { it.layoutInfo.isPlaced && it.boundsInRoot.width > 0f }
        }
        // On a phone the bar's ⋯ / ⤴ moved to the thumb's bar (DESIGN, principle 14): « Enregistrer » stays up there.
        assertTrue("$what: « Enregistrer » is on the bar: $onBar", "top_record" in onBar)
        val missing = onBar.filter { it !in shown }
        assertTrue("$what: the top bar's controls without a label: $missing (shown: $shown)", missing.isEmpty())
    }

    @Test
    fun theStructuresTopBarIsAllLabelled() {
        h.start()
        everyTopBarControlIsLabelled("Structure")
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp", fontScale = 1.3f)
    fun theStructuresTopBarIsAllLabelledAt130() {
        h.start()
        everyTopBarControlIsLabelled("Structure 130 %")
    }

    @Test
    fun theMixTopBarIsAllLabelled() {
        h.start()
        compose.onNodeWithTag("tab_Mix").performClick()
        compose.waitForIdle()
        everyTopBarControlIsLabelled("Mix")
    }

    @Test
    fun theSimpleModesTopBarIsAllLabelled() {
        h.start(simple = true)
        everyTopBarControlIsLabelled("Mode simple")
    }
}
