package com.pocketstudio.app.instruments

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.MultiInstruments
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot C18T-76A (C18-rythme-55): the button that stops an instrument's excerpt says so. */
@RunWith(RobolectricTestRunner::class)
class C18t76aEcouteTest {
    @get:Rule
    val compose = createComposeRule()

    private val entry = MultiInstruments.KNOWN.first()

    private fun said(previewing: Boolean): String {
        compose.setContent {
            PocketStudioTheme { RealInstruments(RealInstrumentsUi(listOf(RealInstrumentItem(entry, RealState.Ready(), previewing = previewing)))) }
        }
        return compose.onNodeWithTag("real_play_${entry.pack}").fetchSemanticsNode().config[SemanticsProperties.ContentDescription].joinToString(" ")
    }

    @Test
    fun theStopOfAnInstrumentsPreviewSaysStop() = assertEquals("Arrêter", said(previewing = true))

    @Test
    fun control_theListeningButtonSaysListen() = assertEquals("Écouter", said(previewing = false))
}
