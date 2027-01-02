package com.pocketstudio.app.instruments

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.performScrollTo
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.LibraryState
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.Preset
import com.pocketstudio.model.InstrumentChoice
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-91A (C18-rythme-291): the pads are in « Batterie » in the mode Pro, in « Rythme » in the mode Simple. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t91aPadsNameTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun simple(on: Boolean) = SettingsStore.update(app) { it.copy(simpleMode = on) }

    @After
    fun tearDown() {
        simple(false)
        SettingsStore.forgetForTests()
    }

    private fun show(ui: InstrumentUi) = compose.setContent {
        PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { InstrumentPanel(ui) } }
    }

    private fun texts(part: String, count: Int) = compose.onAllNodesWithText(part, substring = true).assertCountEquals(count)

    private val sampled get() = InstrumentUi(LibraryState.Missing, null, synthEngine = 2)

    private val kit get() = InstrumentUi(LibraryState.Ready(listOf(Preset(0, 128, 0, "Standard"))), InstrumentChoice(128, 0, "Standard", "generaluser"), bankId = "generaluser")

    @Test
    fun theSampledSoundPanelOfTheModeProNamesBatterie() {
        simple(false)
        show(sampled)
        texts("Jouer ce sample au clavier", 1)
        texts("dans Batterie.", 1)
        texts("dans Rythme", 0)
    }

    @Test
    fun control_theSampledSoundPanelOfTheModeSimpleNamesRythme() {
        simple(true)
        show(sampled)
        texts("« Jouer ce sample au clavier » dans Rythme.", 1)
        texts("Batterie", 0)
    }

    @Test
    fun theKitButtonOfTheModeProNamesBatterie() {
        simple(false)
        show(kit)
        compose.onNodeWithTag("kit_to_pads").performScrollTo().assertIsDisplayed().assertTextEquals("Mettre « Standard » sur les 16 pads de la Batterie")
    }

    @Test
    fun control_theKitButtonOfTheModeSimpleNamesRythme() {
        simple(true)
        show(kit)
        compose.onNodeWithTag("kit_to_pads").performScrollTo().assertTextEquals("Mettre « Standard » sur les 16 pads du Rythme")
    }
}
