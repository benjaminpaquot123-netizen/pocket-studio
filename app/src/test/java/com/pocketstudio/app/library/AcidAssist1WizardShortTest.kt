package com.pocketstudio.app.library

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot ACID-ASSIST-1, DIALOG-118: « Quand je choisis la forme « Court », le morceau créé a exactement les parties
 * annoncées, nommées dans ma langue. » « Court » promised « une intro, la montée et le moment fort » whatever the
 * style, when a rap song is Intro → Refrain → Couplet → Fin and a pop one Intro → Couplet → Pré-refrain → Refrain → Fin:
 * the choice now announces the parts of the song it makes, by the same names as the summary.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h2400dp")
class AcidAssist1WizardShortTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun reset() { I18n.lang = Lang.FR }

    private fun announcesTheShortSong(lang: Lang, styleId: String) {
        I18n.lang = lang
        val base = WizardUi(true, 0, styleId, emptyMap(), StarterWizard.Mood.Dark, emptyMap())
        val ui = base.copy(step = base.steps.indexOf(StarterWizard.Step.Mood), short = true)
        compose.setContent { PocketStudioTheme { WizardScreen(ui, PacksUi(IndexState.Unavailable), null, WizardActions()) } }
        val made = tr("Le morceau : %s", songSummary(ui.style!!, ui.plan))
        compose.onNodeWithTag("wizard_length").performScrollTo()
        compose.onNodeWithText(made, useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun aShortRapSongAnnouncesItsOwnParts() = announcesTheShortSong(Lang.FR, "trap")

    @Test
    fun aShortPopSongAnnouncesItsOwnPartsInIndonesian() = announcesTheShortSong(Lang.ID, "pop")

    @Test
    fun aShortClubSongAnnouncesItsOwnParts() = announcesTheShortSong(Lang.FR, "techno")
}
