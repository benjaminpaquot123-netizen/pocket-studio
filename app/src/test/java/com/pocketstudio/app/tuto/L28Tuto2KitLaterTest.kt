package com.pocketstudio.app.tuto

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * L28-TUTO-2, TUTOA-23: « Quand je touche « Plus tard » une fois, la carte du kit se ferme. » When the kit failed to
 * load, « Plus tard » only cleared the error and the offer behind it showed the card again: a 2nd touch was needed.
 * The card now goes at the first touch, whatever its caller does next.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class L28Tuto2KitLaterTest {
    @get:Rule
    val compose = createComposeRule()

    @Test fun laterOnceClosesTheCard() {
        var touched = 0
        compose.setContent {
            PocketStudioTheme { TutoKitCard(style = "Techno", size = "12 Mo", progress = null, error = "Le kit n'a pas pu se charger", download = {}, later = { touched++ }) }
        }
        compose.onNodeWithTag("tuto_kit_later").performClick()
        compose.waitForIdle()
        compose.onAllNodesWithTag("tuto_kit").assertCountEquals(0)
        assert(touched == 1)
    }
}
