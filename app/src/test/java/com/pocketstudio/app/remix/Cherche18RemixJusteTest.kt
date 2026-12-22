package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import com.pocketstudio.app.analysis.TunerReading
import com.pocketstudio.app.analysis.TunerView
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** CHERCHE-18, zone remix (red test, nothing repaired): the tuner's words and its colour agree. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixJusteTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aNoteShownInTuneIsNotSaidTooHigh() {
        // 4.6 cents: under the 5 cents that turn the note and its needle green.
        compose.setContent { TunerView(TunerReading(441.17, 69, 4.6), true, false) }
        compose.onAllNodesWithText("trop haut", substring = true).assertCountEquals(0)
    }
}
