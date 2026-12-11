package com.pocketstudio.app.onboarding

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.PacksUi
import com.pocketstudio.app.library.WizardActions
import com.pocketstudio.app.library.WizardScreen
import com.pocketstudio.app.library.WizardUi
import com.pocketstudio.app.ui.ModeStep
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot BARRE-5 (from F27-B), DIALOG-19 (dialogue, first steps with TalkBack: the back arrow, the ✕, the styles' ▶ heard « sans nom »).
 * « Quand j'utilise TalkBack au début, j'entends « Retour », « Fermer », « Écouter ce style » »: each of these buttons
 * says its name (merged as TalkBack reads it), and each style's ▶ says which style it plays, in French and in German.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class Barre5TalkBackNamesTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    private fun heard(tag: String): String {
        val n: SemanticsNode = compose.onNodeWithTag(tag).fetchSemanticsNode()
        return (n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() +
            n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }).joinToString(" ")
    }

    @Test fun theModeStepsBackSaysRetour() = modeStepBack(Lang.FR)

    @Test fun theModeStepsBackSaysRetourInGerman() = modeStepBack(Lang.DE)

    private fun modeStepBack(lang: Lang) {
        I18n.lang = lang
        compose.setContent { PocketStudioTheme { ModeStep(choose = {}, back = {}) } }
        val said = heard("mode_step_back")
        assertTrue("$lang: « $said »", said == tr("Retour") && said.isNotBlank())
    }

    @Test
    fun theAssistantsCrossAndEachStylesListenSayTheirNames() {
        I18n.lang = Lang.DE
        compose.setContent { PocketStudioTheme { WizardScreen(WizardUi(open = true), PacksUi(IndexState.Unavailable), null, WizardActions()) } }
        assertTrue(heard("wizard_close"), heard("wizard_close") == tr("Fermer"))
        val house = StarterWizard.style("house")!!
        compose.onNodeWithTag("wizard_family_House").performClickSafe()
        val said = heard("wizard_style_listen_house")
        assertTrue("the ▶ names the style it plays: « $said »", said.contains(tr("Écouter")) && said.contains(tr(house.name)))
    }

    private fun androidx.compose.ui.test.SemanticsNodeInteraction.performClickSafe() {
        performScrollTo().performClick()
        compose.waitForIdle()
    }
}
