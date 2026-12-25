package com.pocketstudio.app.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.licenses.LicensesScreen
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** REP-BARRES, T18-LICENCES: « Dans les Réglages, « Licences » ouvre la liste des logiciels libres de l'appli. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepBarresLicensesTest {
    @get:Rule val compose = createComposeRule()

    @After fun back() { I18n.lang = Lang.FR }

    @Test
    fun licencesInTheSettingsOpenTheListAndComeBack() {
        compose.setContent { PocketStudioTheme { SettingsScreen(AppSettings(), "1", SettingsActions()) } }
        compose.onNodeWithText("Licences").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Oboe").assertIsDisplayed()
        compose.onNodeWithContentDescription("Retour").performClick()
        compose.waitForIdle()
        assertTrue("back on the settings", compose.onAllNodesWithText("Oboe").fetchSemanticsNodes().isEmpty())
        compose.onNodeWithTag("open_licenses").assertIsDisplayed()
    }

    @Test
    fun theListSpeaksTheAppsLanguage() {
        I18n.lang = Lang.DE
        compose.setContent { PocketStudioTheme { LicensesScreen(onBack = {}) } }
        compose.onNodeWithText("Lizenzen").assertIsDisplayed()
    }
}
