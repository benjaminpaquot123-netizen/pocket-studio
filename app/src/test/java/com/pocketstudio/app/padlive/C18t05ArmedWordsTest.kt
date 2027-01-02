package com.pocketstudio.app.padlive

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot C18T-05 (V1-229): « Enregistrer ce que je joue » armed says what to do. */
@RunWith(RobolectricTestRunner::class)
class C18t05ArmedWordsTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun armedItSaysToTouchAPad() {
        compose.setContent { PlayedButton(PlayedTakeUi.Armed, {}, Modifier) }
        compose.onNodeWithTag("padlive_played_words", useUnmergedTree = true).assertTextEquals("Touche un pad, ça part à la mesure")
    }
}
