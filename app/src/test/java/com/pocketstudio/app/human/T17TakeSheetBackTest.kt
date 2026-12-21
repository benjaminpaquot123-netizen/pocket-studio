package com.pocketstudio.app.human

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.espresso.Espresso
import com.pocketstudio.app.padlive.PadLiveActions
import com.pocketstudio.app.padlive.PadLiveScreen
import com.pocketstudio.app.padlive.PadLiveUi
import com.pocketstudio.app.padlive.PlayedTakeUi
import com.pocketstudio.model.LivePads
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 17, T17-01 (Gb #119, #125, Hb #116, #124, Ia #23, #30): « Quand je ferme « Ta prise » par le retour ou en touchant à
 * côté, ma prise est gardée ou l'appli me demande avant de la jeter. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class T17TakeSheetBackTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun backOnTheTakeSheetDoesNotThrowTheTakeAway() {
        var dropped = 0
        val ui = PadLiveUi(
            LivePads(), List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4,
            played = PlayedTakeUi.Done(2),
        )
        compose.setContent { PocketStudioTheme { PadLiveScreen(ui, PadLiveActions(dropTake = { dropped++ }), clockOf = { -1 }, still = true) } }
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_take_sheet").assertIsDisplayed()
        Espresso.pressBack()
        compose.waitForIdle()
        assertEquals("back threw the take away without asking", 0, dropped)
    }
}
