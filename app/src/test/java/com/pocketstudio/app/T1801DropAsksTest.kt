package com.pocketstudio.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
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

/** T18-01, V2-081: « Je touche « Jeter la prise » par erreur : je peux reprendre ma prise. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class T1801DropAsksTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun throwingTheTakeAwayAsksFirst() {
        var dropped = 0
        val ui = PadLiveUi(
            LivePads(), List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4,
            played = PlayedTakeUi.Done(2),
        )
        compose.setContent { PocketStudioTheme { PadLiveScreen(ui, PadLiveActions(dropTake = { dropped++ }), clockOf = { -1 }, still = true) } }
        fun tap(tag: String) {
            compose.onNodeWithTag(tag).assertIsDisplayed().performClick()
            compose.waitForIdle()
        }
        tap("padlive_take_drop")
        assertEquals("one touch threw the take away", 0, dropped)
        compose.onNodeWithTag("padlive_take_ask").assertIsDisplayed()
        tap("padlive_take_stay")
        compose.onNodeWithTag("padlive_take_brick").assertIsDisplayed()
        assertEquals(0, dropped)
        tap("padlive_take_drop")
        tap("padlive_take_drop")
        assertEquals("said twice, it goes", 1, dropped)
    }
}
