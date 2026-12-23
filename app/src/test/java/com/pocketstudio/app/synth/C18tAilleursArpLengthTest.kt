package com.pocketstudio.app.synth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import com.pocketstudio.app.rhythm.ArpUi
import com.pocketstudio.app.rhythm.PlayUi
import com.pocketstudio.model.i18n.percent
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18T-AILLEURS, point 16b: the arpeggio's « Longueur des notes » says the length set. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18tAilleursArpLengthTest {
    @get:Rule val compose = createComposeRule()

    private fun said(gate: Float, percent: Int): Int {
        compose.setContent {
            PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { PlayPanel(PlayUi(arp = ArpUi(on = true, gate = gate)), PlayActions()) } }
        }
        return compose.onAllNodesWithText(percent(percent)).fetchSemanticsNodes().size
    }

    @Test
    fun fiftyNinePercentIsNotCalledFiftyEight() = assertEquals(1, said(0.59f, 59))

    @Test
    fun controlHalfIsCalledFifty() = assertEquals(1, said(0.5f, 50))
}
