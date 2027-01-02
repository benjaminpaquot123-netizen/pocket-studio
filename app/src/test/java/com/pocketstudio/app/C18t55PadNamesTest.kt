package com.pocketstudio.app

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.generate.GenerateActions
import com.pocketstudio.app.generate.GenerateScreen
import com.pocketstudio.app.generate.GenerateState
import com.pocketstudio.app.generate.GenerateUi
import com.pocketstudio.app.generate.ModelDownload
import com.pocketstudio.app.instruments.InstrumentPanel
import com.pocketstudio.app.instruments.InstrumentUi
import com.pocketstudio.app.rhythm.LibraryState
import com.pocketstudio.app.remix.label
import com.pocketstudio.app.ui.soloedTracks
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.PieceUse
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot C18T-55: V1-213 (a message about a pad says « du Live » or « de Batterie »; the Live's own page is in
 * [LivePadsFullScreenTest]) and C18-langues-27 (the engine's chip has the catalogue's name).
 */
// S-55-3 (REP-GEL): a Live pad is said by its page and number (« pad A1 »), no more « pad live 1 ».
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class C18t55PadNamesTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    @Test
    fun aWorkshopPieceSaysWhichPad() {
        compose.setContent { Text(PieceUse(PieceUse.PAD, pad = 4).label()) }
        compose.onNodeWithText("Pad A5 du Live").assertIsDisplayed()
    }

    @Test
    fun aGeneratedSoundSaysWhichPad() {
        val ui = GenerateUi(installed = true, download = ModelDownload.Idle, state = GenerateState.Idle, prompt = "warm pad", seconds = 8f, result = "warm pad", resultSeconds = 8.0, selectedPad = 4)
        compose.setContent { PocketStudioTheme { GenerateScreen(ui, GenerateActions()) } }
        compose.onNodeWithTag("generate_to_pad").performScrollTo().assertTextContains("Pad 5 de Batterie")
    }

    @Test
    fun aSoloedPadSaysWhichPad() {
        val p = Project()
        val ch = Mixer.padChannel(4)
        val solo = p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(solo = true) else c }))
        assertEquals(listOf("Pad 5 de Batterie"), soloedTracks(solo))
    }

    /** The catalogue has the engine's name in every language; the chip kept the bare word. */
    @Test
    fun theEngineChipUsesTheCataloguesName() {
        I18n.lang = Lang.JA
        val name = I18n.table(Lang.JA).getValue("Plaits")
        compose.setContent { PocketStudioTheme { InstrumentPanel(InstrumentUi(LibraryState.Missing, null, synthEngine = 1)) } }
        compose.onNodeWithTag("source_plaits", useUnmergedTree = false).assertTextContains(name, substring = true)
    }
}
