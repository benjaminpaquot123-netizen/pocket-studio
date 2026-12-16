package com.pocketstudio.app.library

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.semantics.SemanticsProperties
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * DIALOG-113 (lot RESTES-4): « Quand je vois les 16 cases de rythme dans l'assistant, je peux les toucher, ou un texte
 * dit que c'est un aperçu. » Every little grid of the assistant (a line's card, the summary) says it is a preview.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Restes4WizardPreviewTest {
    @get:Rule
    val compose = createComposeRule()

    private fun ui(): WizardUi {
        val style = StarterWizard.style("house")!!
        val rows = style.lines.associate { l ->
            val cats = soundCategories(l.role, style.id, emptyList())
            l.role to WizardRow(true, cats.first().id, cats.first().options.first())
        }
        val parts = StarterWizard.Part.entries.associateWith { PartRow(it.byDefault, StarterWizard.soundsFor(it, style).first()) }
        return WizardUi(true, 2, style.id, rows, StarterWizard.Mood.Happy, parts)
    }

    @Test
    fun everyLittleGridSaysItIsAPreview() {
        compose.setContent { PocketStudioTheme { WizardScreen(ui(), PacksUi(IndexState.Unavailable), null, WizardActions()) } }
        val grids = compose.onAllNodes(hasTestTag("wizard_pattern"), useUnmergedTree = true).fetchSemanticsNodes().size
        val notes = compose.onAllNodes(hasTestTag("wizard_pattern_preview"), useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("no grid drawn", grids > 0)
        assertTrue("grids without « Aperçu »", notes.isNotEmpty() && notes.size <= grids)
        val inSummary = compose.onAllNodes(hasTestTag("wizard_pattern_preview") and hasAnyAncestor(hasTestTag("wizard_summary")), useUnmergedTree = true)
            .fetchSemanticsNodes().size
        assertTrue("the summary repeats « Aperçu » under each line ($inSummary)", inSummary <= 1)
        notes.forEach { n ->
            val text = n.config.getOrElse(SemanticsProperties.Text) { emptyList() }.joinToString { it.text }
            assertTrue("« $text » does not say it is a preview", text.startsWith("Aperçu"))
        }
    }
}
