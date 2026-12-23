package com.pocketstudio.app.human

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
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

    private var dropped = 0

    private fun open() {
        val ui = PadLiveUi(
            LivePads(), List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4,
            played = PlayedTakeUi.Done(2),
        )
        compose.setContent { PocketStudioTheme { PadLiveScreen(ui, PadLiveActions(dropTake = { dropped++ }), clockOf = { -1 }, still = true) } }
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_take_sheet").assertIsDisplayed()
    }

    private fun touchBeside() {
        compose.onNodeWithContentDescription("Fermer le panneau").performTouchInput { click(androidx.compose.ui.geometry.Offset(width / 2f, 20f)) }
        compose.waitForIdle()
    }

    @Test
    fun backOnTheTakeSheetDoesNotThrowTheTakeAway() {
        open()
        Espresso.pressBack()
        compose.waitForIdle()
        assertEquals("back threw the take away without asking", 0, dropped)
        compose.onNodeWithTag("padlive_take_ask").assertIsDisplayed()
    }

    @Test
    fun touchingBesideTheTakeSheetDoesNotThrowTheTakeAway() {
        open()
        touchBeside()
        assertEquals("a touch beside threw the take away without asking", 0, dropped)
        compose.onNodeWithTag("padlive_take_ask").assertIsDisplayed()
    }

    @Test
    fun theQuestionBringsBackThePlacesOrThrowsTheTakeAway() {
        open()
        touchBeside()
        compose.onNodeWithTag("padlive_take_stay").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_take_brick").assertIsDisplayed()
        compose.onNodeWithTag("padlive_take_ask").assertDoesNotExist()
        assertEquals(0, dropped)
        // Closing again and again never throws it away: only its own button does.
        repeat(3) { Espresso.pressBack(); compose.waitForIdle() }
        repeat(2) { touchBeside() }
        assertEquals(0, dropped)
        compose.onNodeWithTag("padlive_take_drop").assertIsDisplayed().performClick()
        compose.waitForIdle()
        assertEquals(1, dropped)
    }
}
