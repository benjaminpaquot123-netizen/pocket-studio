package com.pocketstudio.app.analysis

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot C18T-10, C18-remix-43: the tuner's words and its colour agree. */
@RunWith(RobolectricTestRunner::class)
class C18t10JusteTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aNoteShownInTuneIsNotSaidTooHigh() {
        // 4.6 cents: under the 5 cents that turn the note and its needle green.
        compose.setContent { TunerView(TunerReading(441.17, 69, 4.6), true, false) }
        compose.onAllNodesWithText("trop haut", substring = true).assertCountEquals(0)
    }

    @Test
    fun aNoteShownInTuneSaysSoOnBothSides() {
        compose.setContent { TunerView(TunerReading(438.83, 69, -4.6), true, false) }
        compose.onAllNodesWithText("juste", substring = true).assertCountEquals(1)
        compose.onAllNodesWithText("trop bas", substring = true).assertCountEquals(0)
    }

    @Test
    fun aNoteOutOfTuneIsStillSaidSo() {
        compose.setContent { TunerView(TunerReading(441.3, 69, 5.1), true, false) }
        compose.onAllNodesWithText("trop haut", substring = true).assertCountEquals(1)
    }
}
