package com.pocketstudio.app.session

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.ui.PartHeader
import com.pocketstudio.app.ui.PartHeaderUi
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F38-B, SEA-31: « Quand j'ouvre le choix de partie ou de position, chaque partie a un repère visuel (lettre,
 * couleur) et la liste se comprend sans tout lire. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp")
class F38BPartMarkTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun eachPartHasItsMark() {
        compose.setContent {
            PocketStudioTheme { PartHeader(PartHeaderUi("Partie : A · Intro"), parts = listOf("A · Intro", "B · Refrain", "C"), current = 0) }
        }
        compose.onNodeWithTag("part_header_pick").performClick()
        // Its letter in its own coloured mark (the timeline's colour), the name beside it.
        compose.onNodeWithTag("part_pick_mark_1", useUnmergedTree = true).assertIsDisplayed().assertTextEquals("B")
        compose.onNodeWithTag("part_pick_name_1", useUnmergedTree = true).assertTextEquals("Refrain")
        compose.onNodeWithTag("part_pick_mark_2", useUnmergedTree = true).assertTextEquals("C")
    }
}
